package com.example.Library.services.impl;

import com.example.Library.dto.book.BookResponse;
import com.example.Library.dto.book.CreateBookRequest;
import com.example.Library.dto.book.UpdateBookRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.entity.Book;
import com.example.Library.mapper.BookMapper;
import com.example.Library.repository.BookRepository;
import com.example.Library.services.BookService;
import com.example.Library.util.ResponseMessages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private static final Logger log = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BookResponse>> createBook(CreateBookRequest request) {
        try {
            if (bookRepository.existsByIsbn(request.getIsbn())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ResponseMessages.ISBN_ALREADY_EXISTS));
            }

            Book book = bookMapper.toEntity(request);
            Book saved = bookRepository.save(book);

            log.info("Book added: isbn={}", saved.getIsbn());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(ResponseMessages.BOOK_CREATED, bookMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error creating book", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(Long id, UpdateBookRequest request) {
        try {
            Optional<Book> bookOpt = bookRepository.findById(id);
            if (bookOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BOOK_NOT_FOUND));
            }

            Book book = bookOpt.get();
            int oldQuantity = book.getQuantity();
            int oldAvailable = book.getAvailableQuantity();

            bookMapper.updateEntity(book, request);

            int delta = request.getQuantity() - oldQuantity;
            int newAvailable = oldAvailable + delta;
            newAvailable = Math.max(0, Math.min(newAvailable, request.getQuantity()));
            book.setAvailableQuantity(newAvailable);

            Book saved = bookRepository.save(book);

            log.info("Book updated: isbn={}", saved.getIsbn());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOK_UPDATED, bookMapper.toResponse(saved)));
        } catch (Exception e) {
            log.error("Error updating book id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteBook(Long id) {
        try {
            Optional<Book> bookOpt = bookRepository.findById(id);
            if (bookOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BOOK_NOT_FOUND));
            }

            Book book = bookOpt.get();
            book.setActive(false);
            bookRepository.save(book);

            log.info("Book soft-deleted: isbn={}", book.getIsbn());
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOK_DELETED));
        } catch (Exception e) {
            log.error("Error deleting book id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(Long id) {
        try {
            Optional<Book> bookOpt = bookRepository.findById(id);
            if (bookOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(ResponseMessages.BOOK_NOT_FOUND));
            }
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOK_FETCHED, bookMapper.toResponse(bookOpt.get())));
        } catch (Exception e) {
            log.error("Error fetching book id={}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAllBooks(Pageable pageable) {
        try {
            Page<BookResponse> page = bookRepository.findByActiveTrue(pageable).map(bookMapper::toResponse);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOKS_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error listing books", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> searchBooks(String keyword, Pageable pageable) {
        try {
            Page<BookResponse> page = bookRepository.search(keyword, pageable).map(bookMapper::toResponse);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOKS_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error searching books with keyword={}", keyword, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAvailableBooks(Pageable pageable) {
        try {
            Page<BookResponse> page = bookRepository.findByActiveTrueAndAvailableQuantityGreaterThan(0, pageable)
                    .map(bookMapper::toResponse);
            return ResponseEntity.ok(ApiResponse.success(ResponseMessages.BOOKS_FETCHED, PageResponse.from(page)));
        } catch (Exception e) {
            log.error("Error listing available books", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(ResponseMessages.INTERNAL_SERVER_ERROR));
        }
    }
}