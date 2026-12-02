/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library;

import cl.ucn.disc.arqsist.library.controller.BookController;
import cl.ucn.disc.arqsist.library.dao.BookDao;
import cl.ucn.disc.arqsist.library.db.Database;
import cl.ucn.disc.arqsist.library.model.Book;
import cl.ucn.disc.arqsist.library.service.BookService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the paginated book response through the REST controller.
 */
final class BookPaginationTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void listsBooksInIdOrderAndValidatesPageArguments() throws Exception {
        Database db = new Database("jdbc:sqlite::memory:");
        try (var connection = db.connectionSource(); var client = HttpClient.newHttpClient()) {
            BookService service = new BookService(new BookDao(connection));
            for (int i = 1; i <= 25; i++) {
                service.create(new Book("Book " + i, "Author", "%013d".formatted(i), 3));
            }

            Javalin app = Javalin.create(config -> {
                config.routes.exception(IllegalArgumentException.class, (e, ctx) ->
                        ctx.status(400).json(Map.of("error", e.getMessage())));
                new BookController(service).register(config);
            }).start("127.0.0.1", 0);

            try {
                String books = "http://127.0.0.1:" + app.port() + "/books";
                assertPage(client, books, 1, 20, ids(1, 20));
                assertPage(client, books + "?page=2&size=10", 2, 10, ids(11, 20));
                assertPage(client, books + "?page=2", 2, 20, ids(21, 25));
                assertPage(client, books + "?page=1&size=100", 1, 100, ids(1, 25));
                assertPage(client, books + "?page=2147483647&size=100", Integer.MAX_VALUE, 100, List.of());

                for (String query : List.of("page=0", "size=0", "size=101", "page=abc", "size=abc")) {
                    assertEquals(400, get(client, books + "?" + query).statusCode(), query);
                }

                HttpResponse<String> single = get(client, books + "/25");
                assertEquals(200, single.statusCode());
                assertEquals(25, JSON.readTree(single.body()).path("id").asInt());
            } finally {
                app.stop();
            }
        }
    }

    private static void assertPage(HttpClient client, String url, int page, int size,
                                   List<Integer> expectedIds) throws Exception {
        HttpResponse<String> response = get(client, url);
        assertEquals(200, response.statusCode(), url);
        JsonNode result = JSON.readTree(response.body());
        assertTrue(result.isObject(), "GET /books must return pagination metadata");
        assertEquals(page, result.path("page").asInt());
        assertEquals(size, result.path("size").asInt());
        assertEquals(25, result.path("total").asLong());

        JsonNode items = result.path("items");
        assertTrue(items.isArray());
        List<Integer> actualIds = IntStream.range(0, items.size())
                .mapToObj(i -> items.get(i).path("id").asInt())
                .toList();
        assertEquals(expectedIds, actualIds);
    }

    private static List<Integer> ids(int first, int last) {
        return IntStream.rangeClosed(first, last).boxed().toList();
    }

    private static HttpResponse<String> get(HttpClient client, String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
