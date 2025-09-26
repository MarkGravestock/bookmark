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
import java.util.function.Consumer;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BOOKMARK_PROBLEM_BASE_URL = "https://bookmark-api.example.com/problems";

    private static final Consumer<ProblemDetail> NO_CUSTOMIZATION = problem -> {};

    private ProblemDetail createProblemDetail(HttpStatus status, String detail, String problemType,
                                             String title, WebRequest request, Consumer<ProblemDetail> customizer) {
        var problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setType(URI.create(BOOKMARK_PROBLEM_BASE_URL + "/" + problemType));
        problemDetail.setTitle(title);
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        customizer.accept(problemDetail);

        return problemDetail;
    }

    private ProblemDetail createProblemDetail(HttpStatus status, Exception ex, String problemType,
                                             String title, WebRequest request, Consumer<ProblemDetail> customizer) {
        return createProblemDetail(status, ex.getMessage(), problemType, title, request, customizer);
    }

    @ExceptionHandler(BookmarkNotFoundException.class)
    public ProblemDetail handleBookmarkNotFoundException(BookmarkNotFoundException ex, WebRequest request) {
        return createProblemDetail(
            HttpStatus.NOT_FOUND,
            ex,
            "bookmark-not-found",
            "Bookmark Not Found",
            request,
            problem -> problem.setProperty("bookmarkId", ex.getBookmarkId())
        );
    }

    @ExceptionHandler(DuplicateBookmarkException.class)
    public ProblemDetail handleDuplicateBookmarkException(DuplicateBookmarkException ex, WebRequest request) {
        return createProblemDetail(
            HttpStatus.CONFLICT,
            ex,
            "duplicate-bookmark",
            "Duplicate Bookmark",
            request,
            problem -> {
                problem.setProperty("url", ex.getUrl());
                problem.setProperty("userId", ex.getUserId());
            }
        );
    }

    @ExceptionHandler(InvalidBookmarkDataException.class)
    public ProblemDetail handleInvalidBookmarkDataException(InvalidBookmarkDataException ex, WebRequest request) {
        return createProblemDetail(
            HttpStatus.BAD_REQUEST,
            ex,
            "invalid-bookmark-data",
            "Invalid Bookmark Data",
            request,
            problem -> problem.setProperty("fieldName", ex.getFieldName())
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        return createProblemDetail(
            HttpStatus.BAD_REQUEST,
            ex,
            "validation-error",
            "Validation Error",
            request,
            NO_CUSTOMIZATION
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail handleRuntimeException(RuntimeException ex, WebRequest request) {
        logger.error("Internal server error", ex);

        return createProblemDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred",
            "internal-server-error",
            "Internal Server Error",
            request,
            NO_CUSTOMIZATION
        );
    }
}