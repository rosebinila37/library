package com.example.Library.services;

import com.example.Library.dto.borrowrecord.BorrowBookRequest;
import com.example.Library.dto.borrowrecord.BorrowRecordResponse;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface BorrowRecordService {

    ResponseEntity<ApiResponse<BorrowRecordResponse>> borrowBook(String borrowerEmail, BorrowBookRequest request);

    ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(String borrowerEmail, Long recordId);

    ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getMyBorrowHistory(String borrowerEmail, Pageable pageable);

    ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getAllBorrowRecords(Pageable pageable);

    ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getBorrowRecordsByBorrower(Long borrowerId, Pageable pageable);
}