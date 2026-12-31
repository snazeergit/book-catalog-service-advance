package com.example.book_catalog_service.bookcatalog;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BookDataInitializer implements CommandLineRunner {
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public BookDataInitializer(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (bookRepository.count() > 0) {
            return;
        }

        Author frankHerbert = authorRepository.save(new Author("Frank Herbert"));
        Author ursulaLeGuin = authorRepository.save(new Author("Ursula K. Le Guin"));
        bookRepository.save(new Book("Dune", 1965, frankHerbert));
        bookRepository.save(new Book("The Left Hand of Darkness", 1969, ursulaLeGuin));
    }
}
