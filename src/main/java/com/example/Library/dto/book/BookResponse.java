package com.example.Library.dto.book;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {

    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String category;
    private Integer publishedYear;
    private Integer quantity;
    private Integer availableQuantity;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}