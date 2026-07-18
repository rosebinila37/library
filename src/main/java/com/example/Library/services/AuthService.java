package com.example.Library.services;

import com.example.Library.dto.auth.ChangePasswordRequest;
import com.example.Library.dto.auth.JwtResponse;
import com.example.Library.dto.auth.LoginRequest;
import com.example.Library.dto.auth.RefreshTokenRequest;
import com.example.Library.dto.auth.RegisterBorrowerRequest;
import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.common.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AuthService {

    ResponseEntity<ApiResponse<BorrowerResponse>> register(RegisterBorrowerRequest request);

    ResponseEntity<ApiResponse<JwtResponse>> login(LoginRequest request);

    ResponseEntity<ApiResponse<JwtResponse>> refreshToken(RefreshTokenRequest request);

    ResponseEntity<ApiResponse<Void>> changePassword(String email, ChangePasswordRequest request);
}