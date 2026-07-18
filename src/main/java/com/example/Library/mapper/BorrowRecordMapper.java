package com.example.Library.mapper;

import com.example.Library.dto.borrowrecord.BorrowRecordResponse;
import com.example.Library.entity.BorrowRecord;
import org.springframework.stereotype.Component;

@Component
public class BorrowRecordMapper {

    private final BorrowerMapper borrowerMapper;
    private final BookMapper bookMapper;

    public BorrowRecordMapper(BorrowerMapper borrowerMapper, BookMapper bookMapper) {
        this.borrowerMapper = borrowerMapper;
        this.bookMapper = bookMapper;
    }

    public BorrowRecordResponse toResponse(BorrowRecord record) {
        return BorrowRecordResponse.builder()
                .id(record.getId())
                .borrowDate(record.getBorrowDate())
                .dueDate(record.getDueDate())
                .returnDate(record.getReturnDate())
                .status(record.getStatus())
                .borrower(borrowerMapper.toSummary(record.getBorrower()))
                .book(bookMapper.toSummary(record.getBook()))
                .build();
    }
}