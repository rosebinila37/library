package com.example.Library.mapper;

import com.example.Library.dto.book.BookResponse;
import com.example.Library.dto.book.BookSummaryResponse;
import com.example.Library.dto.book.CreateBookRequest;
import com.example.Library.dto.book.UpdateBookRequest;
import com.example.Library.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .category(book.getCategory())
                .publishedYear(book.getPublishedYear())
                .quantity(book.getQuantity())
                .availableQuantity(book.getAvailableQuantity())
                .description(book.getDescription())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

    public BookSummaryResponse toSummary(Book book) {
        return BookSummaryResponse.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .build();
    }

    public Book toEntity(CreateBookRequest request) {
        return Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .author(request.getAuthor())
                .publisher(request.getPublisher())
                .category(request.getCategory())
                .publishedYear(request.getPublishedYear())
                .quantity(request.getQuantity())
                .availableQuantity(request.getQuantity())
                .description(request.getDescription())
                .build();
    }

    public void updateEntity(Book book, UpdateBookRequest request) {
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setCategory(request.getCategory());
        book.setPublishedYear(request.getPublishedYear());
        book.setQuantity(request.getQuantity());
        book.setDescription(request.getDescription());
    }
}