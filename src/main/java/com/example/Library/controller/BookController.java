package com.example.Library.controller;

import com.example.Library.dto.book.BookResponse;
import com.example.Library.dto.book.CreateBookRequest;
import com.example.Library.dto.book.UpdateBookRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import com.example.Library.services.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")

public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<BookResponse>> createBook(@Valid @RequestBody CreateBookRequest request) {
        return bookService.createBook(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable Long id, @Valid @RequestBody UpdateBookRequest request) {
        return bookService.updateBook(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long id) {
        return bookService.deleteBook(id);
    }

    @GetMapping("/{id}")

    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @GetMapping

    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAllBooks(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return bookService.getAllBooks(pageable);
    }

    @GetMapping("/search")

    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> searchBooks(
            @RequestParam String keyword, @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return bookService.searchBooks(keyword, pageable);
    }

    @GetMapping("/available")

    public ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAvailableBooks(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return bookService.getAvailableBooks(pageable);
    }
}