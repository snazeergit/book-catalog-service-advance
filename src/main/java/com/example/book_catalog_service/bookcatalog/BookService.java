package com.example.book_catalog_service.bookcatalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Transactional(readOnly = true)
    public BookPage findBooks(int page, int size) {
        Page<Book> result = bookRepository.findAllByOrderByIdAsc(
                PageRequest.of(page, size, Sort.by("id").ascending())
        );
        return new BookPage(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                Math.toIntExact(result.getTotalElements()),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public Optional<Book> findBookById(String id) {
        return parseId(id).flatMap(bookRepository::findById);
    }

    @Transactional(readOnly = true)
    public List<Author> findAuthors() {
        return authorRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Author> findAuthorById(String id) {
        return parseId(id).flatMap(authorRepository::findById);
    }

    @Transactional
    public Book add(AddBookInput input) {
        String authorName = input.authorName().trim();
        Author author = authorRepository.findByNameIgnoreCase(authorName)
                .orElseGet(() -> authorRepository.save(new Author(authorName)));

        return bookRepository.save(new Book(
                input.title().trim(),
                input.publishedYear(),
                author
        ));
    }

    private Optional<Long> parseId(String id) {
        try {
            return Optional.of(Long.parseLong(id));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
