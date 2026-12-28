package com.example.book_catalog_service.bookcatalog;

public record Book(
        String id,
        String title,
        String author,
        int publishedYear
) {
}