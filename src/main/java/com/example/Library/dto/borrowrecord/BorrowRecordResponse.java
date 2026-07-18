package com.example.Library.dto.borrowrecord;

import com.example.Library.dto.book.BookSummaryResponse;
import com.example.Library.dto.borrower.BorrowerSummaryResponse;
import com.example.Library.entity.BorrowStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowRecordResponse {

    private Long id;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowStatus status;
    private BorrowerSummaryResponse borrower;
    private BookSummaryResponse book;
}