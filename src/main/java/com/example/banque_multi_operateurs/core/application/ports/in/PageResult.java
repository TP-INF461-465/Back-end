package com.example.banque_multi_operateurs.core.application.ports.in;

import java.util.List;

/** One page of results. The first page is page 0, total counts the elements of all the pages. */
public record PageResult<T>(List<T> items, int page, int size, long total) {
}
