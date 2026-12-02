/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library.dao;

import cl.ucn.disc.arqsist.library.model.Book;
import com.j256.ormlite.support.ConnectionSource;

import java.sql.SQLException;
import java.util.List;

/**
 * Data access object for books.
 */
public final class BookDao extends BaseDao<Book> {

    /**
     * Creates the book DAO.
     *
     * @param connectionSource the database connection source.
     */
    public BookDao(ConnectionSource connectionSource) {
        super(connectionSource, Book.class);
    }

    /**
     * Lists a slice of the catalogue ordered by ascending ID.
     *
     * @param offset number of rows to skip.
     * @param limit maximum number of rows to return.
     * @return the requested slice.
     */
    public List<Book> listPage(long offset, int limit) {
        try {
            return dao.queryBuilder()
                    .orderBy("id", true)
                    .limit((long) limit)
                    .offset(offset)
                    .query();
        } catch (SQLException e) {
            throw new RuntimeException("Error listing books", e);
        }
    }

    /**
     * Counts the books in the catalogue.
     *
     * @return the total number of books.
     */
    public long count() {
        try {
            return dao.countOf();
        } catch (SQLException e) {
            throw new RuntimeException("Error counting books", e);
        }
    }
}