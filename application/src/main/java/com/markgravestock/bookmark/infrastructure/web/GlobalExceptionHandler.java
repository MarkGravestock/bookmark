package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.domain.BookmarkNotFoundException;
import com.markgravestock.bookmark.domain.DuplicateBookmarkException;
import com.markgravestock.bookmark.domain.InvalidBookmarkDataException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BOOKMARK_PROBLEM_BASE_URL = "https://bookmark-api.example.com/problems";

    @ExceptionHandler(BookmarkNotFoundException.class)
    public ProblemDetail handleBookmarkNotFoundException(BookmarkNotFoundException ex, WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            ex.getMessage()
        );

        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/bookmark-not-found"));
        problemDetail.setTitle("Bookmark Not Found");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("bookmarkId", ex.getBookmarkId());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return problemDetail;
    }

    @ExceptionHandler(DuplicateBookmarkException.class)
    public ProblemDetail handleDuplicateBookmarkException(DuplicateBookmarkException ex, WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            ex.getMessage()
        );

        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/duplicate-bookmark"));
        problemDetail.setTitle("Duplicate Bookmark");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("url", ex.getUrl());
        problemDetail.setProperty("userId", ex.getUserId());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return problemDetail;
    }

    @ExceptionHandler(InvalidBookmarkDataException.class)
    public ProblemDetail handleInvalidBookmarkDataException(InvalidBookmarkDataException ex, WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );

        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/invalid-bookmark-data"));
        problemDetail.setTitle("Invalid Bookmark Data");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("fieldName", ex.getFieldName());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return problemDetail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );

        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/validation-error"));
        problemDetail.setTitle("Validation Error");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return problemDetail;
    }

    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail handleRuntimeException(RuntimeException ex, WebRequest request) {
        var problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
        );

        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/internal-server-error"));
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        // Don't expose internal error details in production
        logger.error("Internal server error", ex);

        return problemDetail;
    }
}