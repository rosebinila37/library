package com.example.Library.repository;

import com.example.Library.entity.BorrowRecord;
import com.example.Library.entity.BorrowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    long countByBorrowerIdAndStatus(Long borrowerId, BorrowStatus status);


    Page<BorrowRecord> findByBorrowerId(Long borrowerId, Pageable pageable);

    Optional<BorrowRecord> findByIdAndBorrowerId(Long id, Long borrowerId);


}
