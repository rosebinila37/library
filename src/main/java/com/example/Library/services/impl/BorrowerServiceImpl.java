package com.example.Library.services.impl;

import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.borrower.CreateBorrowerRequest;
import com.example.Library.dto.borrower.UpdateBorrowerRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.entity.Borrower;
import com.example.Library.mapper.BorrowerMapper;
import com.example.Library.repository.BorrowerRepository;
import com.example.Library.services.BorrowerService;
import com.example.Library.util.ResponseMessages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BorrowerServiceImpl implements BorrowerService {

    private static final Logger log = LoggerFactory.getLogger(BorrowerServiceImpl.class);

    private final BorrowerRepository borrowerRepository;
    private final BorrowerMapper borrowerMapper;
    private final PasswordEncoder passwordEncoder;

    public BorrowerServiceImpl(BorrowerRepository borrowerRepository, BorrowerMapper borrowerMapper,
                                PasswordEncoder passwordEncoder) {
        this.borrowerRepository = borrowerRepository;
        this.borrowerMapper = borrowerMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowerResponse>> createBorrower(CreateBorrowerRequest request) {
        try {
            if (borrowerRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.EMAIL_ALREADY_EXISTS));
            }
            if (borrowerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.PHONE_ALREADY_EXISTS));
            }

            Borrower borrower = borrowerMapper.toEntity(request);
            borrower.setPassword(passwordEncoder.encode(request.getPassword()));
            Borrower saved = borrowerRepository.save(borrower);

            log.info("Borrower created by admin: {}", saved.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(ResponseMessages.BORROWER_CREATED, borrowerMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error creating borrower", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateBorrower(Long id, UpdateBorrowerRequest request) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findById(id);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Borrower borrower = borrowerOpt.get();
            if (!borrower.getPhoneNumber().equals(request.getPhoneNumber())
                    && borrowerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.PHONE_ALREADY_EXISTS));
            }

            borrowerMapper.updateEntity(borrower, request);
            Borrower saved = borrowerRepository.save(borrower);

            log.info("Borrower updated by admin: {}", saved.getEmail());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWER_UPDATED, borrowerMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error updating borrower id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteBorrower(Long id) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findById(id);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Borrower borrower = borrowerOpt.get();
            borrower.setActive(false);
            borrowerRepository.save(borrower);

            log.info("Borrower soft-deleted: {}", borrower.getEmail());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWER_DELETED));
        } catch (Exception e) {
            log.error("Error deleting borrower id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<BorrowerResponse>> getBorrowerById(Long id) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findById(id);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWER_FETCHED,
                    borrowerMapper.toResponse(borrowerOpt.get())));
        } catch (Exception e) {
            log.error("Error fetching borrower id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> getAllBorrowers(Pageable pageable) {
        try {
            Page<BorrowerResponse> page = borrowerRepository.findByActiveTrue(pageable).map(borrowerMapper::toResponse);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWERS_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error listing borrowers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BorrowerResponse>>> searchBorrowers(String keyword, Pageable pageable) {
        try {
            Page<BorrowerResponse> page = borrowerRepository.search(keyword, pageable).map(borrowerMapper::toResponse);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWERS_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error searching borrowers with keyword={}", keyword, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<BorrowerResponse>> getMyProfile(String email) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(email);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWER_FETCHED,
                    borrowerMapper.toResponse(borrowerOpt.get())));
        } catch (Exception e) {
            log.error("Error fetching profile for {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowerResponse>> updateMyProfile(String email, UpdateBorrowerRequest request) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(email);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Borrower borrower = borrowerOpt.get();
            if (!borrower.getPhoneNumber().equals(request.getPhoneNumber())
                    && borrowerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.PHONE_ALREADY_EXISTS));
            }

            borrowerMapper.updateEntity(borrower, request);
            Borrower saved = borrowerRepository.save(borrower);

            log.info("Borrower updated own profile: {}", email);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROWER_UPDATED, borrowerMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error updating own profile for {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }
}