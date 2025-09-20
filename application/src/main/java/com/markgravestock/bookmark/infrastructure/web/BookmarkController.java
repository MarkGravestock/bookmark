package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.application.BookmarkApplicationService;
import com.markgravestock.bookmark.application.CreateBookmarkCommand;
import com.markgravestock.bookmark.application.GetBookmarksQuery;
import com.markgravestock.bookmark.domain.Bookmark;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookmarkController {

    private final BookmarkApplicationService bookmarkApplicationService;

    public BookmarkController(BookmarkApplicationService bookmarkApplicationService) {
        this.bookmarkApplicationService = bookmarkApplicationService;
    }

    @PostMapping(path = "/bookmarks", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public ResponseEntity<?> create(@RequestBody CreateBookmarkRequest request) {
        try {
            CreateBookmarkCommand command = new CreateBookmarkCommand(
                request.userId(),
                request.title(),
                request.url(),
                request.description()
            );

            Bookmark saved = bookmarkApplicationService.createBookmark(command);
            BookmarkResponse response = BookmarkResponse.fromDomain(saved);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping(path = "/bookmarks", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BookmarkResponse>> getBookmarksByUserId(@RequestParam String userId) {
        return getBookmarksByUserIdInternal(userId);
    }

    @GetMapping(path = "/users/{userId}/bookmarks", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BookmarkResponse>> getUserBookmarks(@PathVariable String userId) {
        return getBookmarksByUserIdInternal(userId);
    }

    private ResponseEntity<List<BookmarkResponse>> getBookmarksByUserIdInternal(String userId) {
        try {
            GetBookmarksQuery query = new GetBookmarksQuery(userId);
            var bookmarks = bookmarkApplicationService.getBookmarksByUserId(query);
            var responses = bookmarks.stream()
                    .map(BookmarkResponse::fromDomain)
                    .toList();
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}