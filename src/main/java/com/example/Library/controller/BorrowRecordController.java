package com.example.Library.controller;

import com.example.Library.dto.borrowrecord.BorrowBookRequest;
import com.example.Library.dto.borrowrecord.BorrowRecordResponse;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.security.UserPrincipal;
import com.example.Library.services.BorrowRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/borrow-records")

public class BorrowRecordController {

    private final BorrowRecordService borrowRecordService;

    public BorrowRecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    @PostMapping
    @PreAuthorize("hasRole('BORROWER')")

    public ResponseEntity<ApiResponse<BorrowRecordResponse>> borrowBook(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody BorrowBookRequest request) {
        return borrowRecordService.borrowBook(principal.getUsername(), request);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasRole('BORROWER')")

    public ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return borrowRecordService.returnBook(principal.getUsername(), id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('BORROWER')")

    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getMyBorrowHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return borrowRecordService.getMyBorrowHistory(principal.getUsername(), pageable);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getAllBorrowRecords(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return borrowRecordService.getAllBorrowRecords(pageable);
    }

    @GetMapping("/borrower/{borrowerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "View a specific borrower's borrow history (admin only)")
    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getBorrowRecordsByBorrower(
            @PathVariable Long borrowerId, @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return borrowRecordService.getBorrowRecordsByBorrower(borrowerId, pageable);
    }
}