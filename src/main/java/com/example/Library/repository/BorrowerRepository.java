package com.example.Library.repository;

import com.example.Library.entity.Borrower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    Optional<Borrower> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("SELECT b FROM Borrower b WHERE b.active = true AND ("
            + "LOWER(b.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(b.email) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR b.phoneNumber LIKE CONCAT('%', :keyword, '%'))")
    Page<Borrower> search(@Param("keyword") String keyword, Pageable pageable);

    Page<Borrower> findByActiveTrue(Pageable pageable);
}