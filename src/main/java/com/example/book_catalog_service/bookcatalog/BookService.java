package com.example.book_catalog_service.bookcatalog;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {

    private long nextId = 3;

    private final List<Book> books = new ArrayList<>(List.of(
            new Book("1", "Dune", "Frank Herbert", 1965),
            new Book("2", "The Left Hand of Darkness", "Ursula K. Le Guin", 1969)
    ));

    public List<Book> findAll() {
        return List.copyOf(books);
    }

    public Optional<Book> findById(String id) {
        return books.stream()
                .filter(book -> book.id().equals(id))
                .findFirst();
    }

    public Book add(String title, String author, int publishedYear) {
        Book book = new Book(String.valueOf(nextId++),
                title,
                author,
                publishedYear
        );
        books.add(book);
        return book;
    }
}
