package com.example.book_catalog_service.bookcatalog;

import java.util.List;

public record BookPage(
        List<Book> content,
        int page,
        int size,
        int totalElements,
        int totalPages
) {
}
