package com.example.Library.controller;

import com.example.Library.dto.auth.ChangePasswordRequest;
import com.example.Library.dto.auth.JwtResponse;
import com.example.Library.dto.auth.LoginRequest;
import com.example.Library.dto.auth.RefreshTokenRequest;
import com.example.Library.dto.auth.RegisterBorrowerRequest;
import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.security.UserPrincipal;
import com.example.Library.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")

    public ResponseEntity<ApiResponse<BorrowerResponse>> register(@Valid @RequestBody RegisterBorrowerRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")

    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh-token")

    public ResponseEntity<ApiResponse<JwtResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }

    @PostMapping("/change-password")

    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        return authService.changePassword(principal.getUsername(), request);
    }
}