
/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library.controller;

import cl.ucn.disc.arqsist.library.model.Book;
import cl.ucn.disc.arqsist.library.service.BookService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

/**
 * Registers HTTP routes for the book catalogue through the service layer.
 */
public final class BookController {

    /** Service responsible for book operations. */
    private final BookService service;

    /**
     * Creates the book controller.
     *
     * @param service service responsible for book operations.
     */
    public BookController(BookService service) {
        this.service = service;
    }

    /**
     * Registers the book routes.
     *
     * @param config Javalin configuration used to register routes.
     */
    public void register(JavalinConfig config) {
        config.routes.get("/books", ctx -> {
            int page = intParam(ctx, "page", 1);
            int size = intParam(ctx, "size", 20);
            ctx.json(service.listPage(page, size));
        });

        config.routes.get("/books/{id}", ctx -> ctx.json(
                service.findById(Integer.parseInt(ctx.pathParam("id")))
        ));

        config.routes.post("/books", ctx -> ctx.json(
                service.create(ctx.bodyAsClass(Book.class))
        ));
    }

    /**
     * Reads an optional integer query parameter.
     */
    private static int intParam(Context ctx, String name, int defaultValue) {
        String value = ctx.queryParam(name);
        return value == null ? defaultValue : Integer.parseInt(value);
    }
}
