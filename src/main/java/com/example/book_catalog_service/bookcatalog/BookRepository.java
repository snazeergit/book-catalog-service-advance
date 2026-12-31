package com.example.book_catalog_service.bookcatalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    Page<Book> findAllByOrderByIdAsc(Pageable pageable);

    List<Book> findByAuthor_IdIn(Collection<Long> authorIds);
}
