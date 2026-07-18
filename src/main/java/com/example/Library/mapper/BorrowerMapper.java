package com.example.Library.mapper;

import com.example.Library.dto.borrower.BorrowerResponse;
import com.example.Library.dto.borrower.BorrowerSummaryResponse;
import com.example.Library.dto.borrower.CreateBorrowerRequest;
import com.example.Library.dto.borrower.UpdateBorrowerRequest;
import com.example.Library.dto.auth.RegisterBorrowerRequest;
import com.example.Library.entity.Borrower;
import com.example.Library.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class BorrowerMapper {

    public BorrowerResponse toResponse(Borrower borrower) {
        return BorrowerResponse.builder()
                .id(borrower.getId())
                .firstName(borrower.getFirstName())
                .lastName(borrower.getLastName())
                .email(borrower.getEmail())
                .phoneNumber(borrower.getPhoneNumber())
                .role(borrower.getRole())
                .active(borrower.isActive())
                .createdAt(borrower.getCreatedAt())
                .updatedAt(borrower.getUpdatedAt())
                .build();
    }

    public BorrowerSummaryResponse toSummary(Borrower borrower) {
        return BorrowerSummaryResponse.builder()
                .id(borrower.getId())
                .fullName(borrower.getFirstName() + " " + borrower.getLastName())
                .email(borrower.getEmail())
                .build();
    }

    public Borrower toEntity(RegisterBorrowerRequest request) {
        return Borrower.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(request.getPassword())
                .role(Role.BORROWER)
                .build();
    }

    public Borrower toEntity(CreateBorrowerRequest request) {
        return Borrower.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(request.getPassword())
                .role(request.getRole())
                .build();
    }

    public void updateEntity(Borrower borrower, UpdateBorrowerRequest request) {
        borrower.setFirstName(request.getFirstName());
        borrower.setLastName(request.getLastName());
        borrower.setPhoneNumber(request.getPhoneNumber());
    }
}