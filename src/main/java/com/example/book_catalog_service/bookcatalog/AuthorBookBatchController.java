package com.example.book_catalog_service.bookcatalog;

import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class AuthorBookBatchController {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public AuthorBookBatchController(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @BatchMapping(typeName = "Author", field = "books")
    @Transactional(readOnly = true)
    public Map<Author, List<Book>> books(List<Author> authors) {
        List<Long> authorIds = authors.stream().map(Author::getId).toList();
        Map<Long, List<Book>> booksByAuthorId = bookRepository.findByAuthor_IdIn(authorIds)
                .stream()
                .collect(Collectors.groupingBy(book -> book.getAuthor().getId()));

        return authors.stream().collect(Collectors.toMap(
                author -> author,
                author -> new ArrayList<>(booksByAuthorId.getOrDefault(author.getId(), List.of()))
        ));
    }

    @BatchMapping(typeName = "Book", field = "author")
    @Transactional(readOnly = true)
    public Map<Book, Author> authors(List<Book> books) {
        List<Long> authorIds = books.stream()
                .map(book -> book.getAuthor().getId())
                .distinct()
                .toList();
        Map<Long, Author> authorsById = authorRepository.findAllById(authorIds)
                .stream()
                .collect(Collectors.toMap(Author::getId, author -> author));

        return books.stream().collect(Collectors.toMap(
                book -> book,
                book -> authorsById.get(book.getAuthor().getId())
        ));
    }
}
