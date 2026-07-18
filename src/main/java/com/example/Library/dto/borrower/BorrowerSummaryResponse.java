package com.example.Library.dto.borrower;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowerSummaryResponse {

    private Long id;
    private String fullName;
    private String email;
}