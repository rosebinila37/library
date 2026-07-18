package com.example.Library.services;

import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.borrower.CreateBorrowerRequest;
import com.example.Library.dto.borrower.UpdateBorrowerRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface BorrowerService {

    ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(CreateBorrowerRequest request);

    ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(Long id, UpdateBorrowerRequest request);

    ResponseEntity<ApiResponse<Void>> deleteBorrower(Long id);

    ResponseEntity<ApiResponse<BorrowerResponse>> getBorrowerById(Long id);

    ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> getAllBorrowers(Pageable pageable);

    ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> searchBorrowers(String keyword, Pageable pageable);

    ResponseEntity<ApiResponse<BorrowerResponse>> getMyProfile(String email);

    ResponseEntity<ApiResponse<BorrowerResponse>> updateMyProfile(String email, UpdateBorrowerRequest request);
}