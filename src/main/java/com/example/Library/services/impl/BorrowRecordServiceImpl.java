package com.example.Library.services.impl;

import com.example.Library.dto.borrowrecord.BorrowBookRequest;
import com.example.Library.dto.borrowrecord.BorrowRecordResponse;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.entity.Book;
import com.example.Library.entity.Borrower;
import com.example.Library.entity.BorrowRecord;
import com.example.Library.entity.BorrowStatus;
import com.example.Library.mapper.BorrowRecordMapper;
import com.example.Library.repository.BookRepository;
import com.example.Library.repository.BorrowRecordRepository;
import com.example.Library.repository.BorrowerRepository;
import com.example.Library.services.BorrowRecordService;
import com.example.Library.util.ResponseMessages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    private static final Logger log = LoggerFactory.getLogger(BorrowRecordServiceImpl.class);

    private static final int MAX_ACTIVE_BORROWS = 3;
    private static final int BORROW_PERIOD_DAYS = 14;

    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowerRepository borrowerRepository;
    private final BookRepository bookRepository;
    private final BorrowRecordMapper borrowRecordMapper;

    public BorrowRecordServiceImpl(BorrowRecordRepository borrowRecordRepository, BorrowerRepository borrowerRepository,
                                    BookRepository bookRepository, BorrowRecordMapper borrowRecordMapper) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.borrowerRepository = borrowerRepository;
        this.bookRepository = bookRepository;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> borrowBook(String borrowerEmail, BorrowBookRequest request) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(borrowerEmail);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Optional<Book> bookOpt = bookRepository.findById(request.getBookId());
            if (bookOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BOOK_NOT_FOUND));
            }

            Borrower borrower = borrowerOpt.get();
            Book book = bookOpt.get();

            if (!book.isActive() || book.getAvailableQuantity() <= 0) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.BOOK_UNAVAILABLE));
            }

            long activeBorrows = borrowRecordRepository.countByBorrowerIdAndStatus(borrower.getId(), BorrowStatus.BORROWED);
            if (activeBorrows >= MAX_ACTIVE_BORROWS) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.BORROW_LIMIT_EXCEEDED));
            }

            BorrowRecord record = BorrowRecord.builder()
                    .borrower(borrower)
                    .book(book)
                    .borrowDate(LocalDate.now())
                    .dueDate(LocalDate.now().plusDays(BORROW_PERIOD_DAYS))
                    .status(BorrowStatus.BORROWED)
                    .build();

            book.setAvailableQuantity(book.getAvailableQuantity() - 1);
            bookRepository.save(book);
            BorrowRecord saved = borrowRecordRepository.save(record);

            log.info("Book borrowed: borrower={}, bookId={}", borrowerEmail, book.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(ResponseMessages.BOOK_BORROWED, borrowRecordMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error borrowing book for {}", borrowerEmail, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(String borrowerEmail, Long recordId) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(borrowerEmail);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Optional<BorrowRecord> recordOpt =
                    borrowRecordRepository.findByIdAndBorrowerId(recordId, borrowerOpt.get().getId());
            if (recordOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROW_RECORD_NOT_FOUND));
            }

            BorrowRecord record = recordOpt.get();
            if (record.getStatus() == BorrowStatus.RETURNED) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.BOOK_ALREADY_RETURNED));
            }

            record.setStatus(BorrowStatus.RETURNED);
            record.setReturnDate(LocalDate.now());

            Book book = record.getBook();
            book.setAvailableQuantity(Math.min(book.getQuantity(), book.getAvailableQuantity() + 1));
            bookRepository.save(book);

            BorrowRecord saved = borrowRecordRepository.save(record);

            log.info("Book returned: borrower={}, recordId={}", borrowerEmail, recordId);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOK_RETURNED, borrowRecordMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error returning book for {}, recordId={}", borrowerEmail, recordId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getMyBorrowHistory(String borrowerEmail, Pageable pageable) {
        try {
            Optional<Borrower> borrowerOpt = borrowerRepository.findByEmail(borrowerEmail);
            if (borrowerOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Page<BorrowRecordResponse> page = borrowRecordRepository.findByBorrowerId(borrowerOpt.get().getId(), pageable)
                    .map(this::markOverdueIfNeeded)
                    .map(borrowRecordMapper::toResponse);

            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROW_HISTORY_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error fetching borrow history for {}", borrowerEmail, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getAllBorrowRecords(Pageable pageable) {
        try {
            Page<BorrowRecordResponse> page = borrowRecordRepository.findAll(pageable)
                    .map(this::markOverdueIfNeeded)
                    .map(borrowRecordMapper::toResponse);

            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROW_HISTORY_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error fetching all borrow records", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BorrowRecordResponse>>> getBorrowRecordsByBorrower(Long borrowerId, Pageable pageable) {
        try {
            if (!borrowerRepository.existsById(borrowerId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BORROWER_NOT_FOUND));
            }

            Page<BorrowRecordResponse> page = borrowRecordRepository.findByBorrowerId(borrowerId, pageable)
                    .map(this::markOverdueIfNeeded)
                    .map(borrowRecordMapper::toResponse);

            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BORROW_HISTORY_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error fetching borrow records for borrowerId={}", borrowerId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    private BorrowRecord markOverdueIfNeeded(BorrowRecord record) {
        if (record.getStatus() == BorrowStatus.BORROWED && record.getDueDate().isBefore(LocalDate.now())) {
            record.setStatus(BorrowStatus.OVERDUE);
            borrowRecordRepository.save(record);
        }
        return record;
    }
}