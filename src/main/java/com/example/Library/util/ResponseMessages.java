package com.example.Library.util;

public final class ResponseMessages {

    private ResponseMessages() {
    }


    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String REGISTER_SUCCESS = "Borrower registered successfully";
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String TOKEN_REFRESHED = "Token refreshed successfully";
    public static final String INVALID_REFRESH_TOKEN = "Refresh token is invalid or expired";
    public static final String PASSWORD_CHANGED = "Password changed successfully";
    public static final String INCORRECT_CURRENT_PASSWORD = "Current password is incorrect";
    public static final String PASSWORD_MISMATCH = "New password and confirmation do not match";
    public static final String ACCOUNT_DEACTIVATED = "Your account has been deactivated. Please contact the administrator.";


    public static final String BORROWER_NOT_FOUND = "Borrower not found";
    public static final String BORROWER_CREATED = "Borrower created successfully";
    public static final String BORROWER_UPDATED = "Borrower updated successfully";
    public static final String BORROWER_DELETED = "Borrower deleted successfully";
    public static final String BORROWER_FETCHED = "Borrower fetched successfully";
    public static final String BORROWERS_FETCHED = "Borrowers fetched successfully";
    public static final String EMAIL_ALREADY_EXISTS = "Email is already registered";
    public static final String PHONE_ALREADY_EXISTS = "Phone number is already registered";


    public static final String BOOK_NOT_FOUND = "Book not found";
    public static final String BOOK_CREATED = "Book added successfully";
    public static final String BOOK_UPDATED = "Book updated successfully";
    public static final String BOOK_DELETED = "Book deleted successfully";
    public static final String BOOK_FETCHED = "Book fetched successfully";
    public static final String BOOKS_FETCHED = "Books fetched successfully";
    public static final String ISBN_ALREADY_EXISTS = "A book with this ISBN already exists";
    public static final String BOOK_UNAVAILABLE = "Book is currently unavailable for borrowing";


    public static final String BOOK_BORROWED = "Book Borrowed Successfully";
    public static final String BOOK_RETURNED = "Book returned successfully";
    public static final String BORROW_LIMIT_EXCEEDED =
            "You have already borrowed the maximum limit of 3 books. Please return a book before borrowing another.";
    public static final String BORROW_RECORD_NOT_FOUND = "Borrow record not found";
    public static final String BOOK_ALREADY_RETURNED = "This book has already been returned";
    public static final String BORROW_HISTORY_FETCHED = "Borrow history fetched successfully";


    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later.";
    public static final String ACCESS_DENIED = "You do not have permission to perform this action";
    public static final String AUTH_REQUIRED = "Authentication required. Please log in to access this resource.";
}