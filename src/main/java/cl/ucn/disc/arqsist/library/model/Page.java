/*
 * Copyright (c) 2026. Arquitectura de Sistemas, DISC, UCN, Antofagasta.
 */

package cl.ucn.disc.arqsist.library.model;

import java.util.List;

/**
 * A page of results and the size of the full result set.
 *
 * @param items the items returned on this page.
 * @param page the one-based page number.
 * @param size the requested page size.
 * @param total the number of items across all pages.
 * @param <T> the item type.
 */
public record Page<T>(List<T> items, int page, int size, long total) {
}
