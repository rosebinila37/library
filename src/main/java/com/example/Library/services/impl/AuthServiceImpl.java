package com.example.Library.services.impl;

import com.example.Library.dto.auth.ChangePasswordRequest;
import com.example.Library.dto.auth.JwtResponse;
import com.example.Library.dto.auth.LoginRequest;
import com.example.Library.dto.auth.RefreshTokenRequest;
import com.example.Library.dto.auth.RegisterBorrowerRequest;
import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.entity.Borrower;
import com.example.Library.mapper.BorrowerMapper;
import com.example.Library.repository.BorrowerRepository;
import com.example.Library.security.JwtUtil;
import com.example.Library.security.UserPrincipal;
import com.example.Library.services.AuthService;
import com.example.Library.util.ResponseMessages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final BorrowerRepository borrowerRepository;
    private final BorrowerMapper borrowerMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(BorrowerRepository borrowerRepository, BorrowerMapper borrowerMapper,
                            PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.borrowerRepository = borrowerRepository;
        this.borrowerMapper = borrowerMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowerResponse>> register(RegisterBorrowerRequest request) {
        try {
            if (borrowerRepository.existsByEmail(request.getEmail())) {
                log.warn("Registration rejected - duplicate email: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.EMAIL_ALREADY_EXISTS));
            }
            if (borrowerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                log.warn("Registration rejected - duplicate phone: {}", request.getPhoneNumber());
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.PHONE_ALREADY_EXISTS));
            }

            Borrower borrower = borrowerMapper.toEntity(request);
            borrower.setPassword(passwordEncoder.encode(request.getPassword()));
            Borrower saved = borrowerRepository.save(borrower);

            log.info("Borrower registered: {}", saved.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(ResponseMessages.REGISTER_SUCCESS, borrowerMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error during borrower registration", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<JwtResponse>> login(LoginRequest request) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(request.getEmail());
            if (borrowerOpt.isEmpty()) {
                log.warn("Login failed - no account for email: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(ResponseMessages.INVALID_CREDENTIALS));
            }

            Borrower borrower = borrowerOpt.get();

            if (!borrower.isActive()) {
                log.warn("Login failed - deactivated account: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error(ResponseMessages.ACCOUNT_DEACTIVATED));
            }

            if (!passwordEncoder.matches(request.getPassword(), borrower.getPassword())) {
                log.warn("Login failed - bad credentials: {}", request.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(ResponseMessages.INVALID_CREDENTIALS));
            }

            JwtResponse response = buildJwtResponse(borrower);
            log.info("Borrower logged in: {}", borrower.getEmail());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.LOGIN_SUCCESS, response));
        } catch (Exception e) {
            log.error("Error during login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<JwtResponse>> refreshToken(RefreshTokenRequest request) {
        try {
            String token = request.getRefreshToken();
            String email;
            try {
                email = jwtUtil.extractEmail(token);
            } catch (Exception ex) {
                log.warn("Refresh token could not be parsed: {}", ex.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(ResponseMessages.INVALID_REFRESH_TOKEN));
            }

            if (email == null || jwtUtil.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(ResponseMessages.INVALID_REFRESH_TOKEN));
            }

            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(email);
            if (borrowerOpt.isEmpty() || !borrowerOpt.get().isActive()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(ResponseMessages.INVALID_REFRESH_TOKEN));
            }

            JwtResponse response = buildJwtResponse(borrowerOpt.get());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.TOKEN_REFRESHED, response));
        } catch (Exception e) {
            log.error("Error during token refresh", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changePassword(String email, ChangePasswordRequest request) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(email);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }
            Borrower borrower = borrowerOpt.get();

            if (!passwordEncoder.matches(request.getCurrentPassword(), borrower.getPassword())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(ResponseMessages.INCORRECT_CURRENT_PASSWORD));
            }

            if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(ResponseMessages.PASSWORD_MISMATCH));
            }

            borrower.setPassword(passwordEncoder.encode(request.getNewPassword()));
            borrowerRepository.save(borrower);

            log.info("Password changed for borrower: {}", email);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.PASSWORD_CHANGED));
        } catch (Exception e) {
            log.error("Error during password change", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    private JwtResponse buildJwtResponse(Borrower borrower) {
        UserPrincipal principal = UserPrincipal.create(borrower);
        String accessToken = jwtUtil.generateAccessToken(principal);
        String refreshToken = jwtUtil.generateRefreshToken(principal);

        return JwtResponse.builder()
                .id(borrower.getId())
                .email(borrower.getEmail())
                .fullName(borrower.getFirstName() + " " + borrower.getLastName())
                .role(borrower.getRole())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresInMs(jwtUtil.getAccessTokenExpirationMs())
                .build();
    }
}