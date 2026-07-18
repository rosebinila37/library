package com.example.Library.repository;

import com.example.Library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {



    boolean existsByIsbn(String isbn);

    Page<Book> findByActiveTrue(Pageable pageable);

    Page<Book> findByActiveTrueAndAvailableQuantityGreaterThan(int availableQuantity, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.active = true AND ("
            + "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.category) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Book> search(@Param("keyword") String keyword, Pageable pageable);
}