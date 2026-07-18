package com.example.Library.controller;

import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.borrower.CreateBorrowerRequest;
import com.example.Library.dto.borrower.UpdateBorrowerRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.security.UserPrincipal;
import com.example.Library.services.BorrowerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/borrowers")

public class BorrowerController {

    private final BorrowerService borrowerService;

    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(@Valid @RequestBody CreateBorrowerRequest request) {
        return borrowerService.createBorrower(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(
            @PathVariable Long id, @Valid @RequestBody UpdateBorrowerRequest request) {
        return borrowerService.updateBorrower(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Void>> deleteBorrower(@PathVariable Long id) {
        return borrowerService.deleteBorrower(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<BorrowerResponse>> getBorrowerById(@PathVariable Long id) {
        return borrowerService.getBorrowerById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> getAllBorrowers(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return borrowerService.getAllBorrowers(pageable);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> searchBorrowers(
            @RequestParam String keyword, @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return borrowerService.searchBorrowers(keyword, pageable);
    }

    @GetMapping("/me")

    public ResponseEntity<ApiResponse<BorrowerResponse>> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return borrowerService.getMyProfile(principal.getUsername());
    }

    @PutMapping("/me")

    public ResponseEntity<ApiResponse<BorrowerResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody UpdateBorrowerRequest request) {
        return borrowerService.updateMyProfile(principal.getUsername(), request);
    }
}