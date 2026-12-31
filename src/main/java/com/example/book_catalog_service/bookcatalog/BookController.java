package com.example.book_catalog_service.bookcatalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Controller
@Validated
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @QueryMapping
    public BookPage books(
            @Argument @Min(0) int page,
            @Argument @Min(1) @Max(100) int size
    ) {
        return bookService.findBooks(page, size);
    }

    @QueryMapping
    public Book bookById(@Argument String id) {
        return bookService.findBookById(id).orElse(null);
    }

    @QueryMapping
    public List<Author> authors() {
        return bookService.findAuthors();
    }

    @QueryMapping
    public Author authorById(@Argument String id) {
        return bookService.findAuthorById(id).orElse(null);
    }

    @MutationMapping
    public Book addBook(@Argument @Valid AddBookInput input) {
        return bookService.add(input);
    }
}
