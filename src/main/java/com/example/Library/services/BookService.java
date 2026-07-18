package com.example.Library.services;

import com.example.Library.dto.book.BookResponse;
import com.example.Library.dto.book.CreateBookRequest;
import com.example.Library.dto.book.UpdateBookRequest;
import com.example.Library.dto.common.ApiResponse;
import com.example.Library.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

public interface BookService {

    ResponseEntity<ApiResponse<BookResponse>> createBook(CreateBookRequest request);

    ResponseEntity<ApiResponse<BookResponse>> updateBook(Long id, UpdateBookRequest request);

    ResponseEntity<ApiResponse<Void>> deleteBook(Long id);

    ResponseEntity<ApiResponse<BookResponse>> getBookById(Long id);

    ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAllBooks(Pageable pageable);

    ResponseEntity<ApiResponse<PageResponse<BookResponse>>> searchBooks(String keyword, Pageable pageable);

    ResponseEntity<ApiResponse<PageResponse<BookResponse>>> getAvailableBooks(Pageable pageable);
}