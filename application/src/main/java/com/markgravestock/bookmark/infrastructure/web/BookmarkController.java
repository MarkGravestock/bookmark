package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.application.BookmarkApplicationService;
import com.markgravestock.bookmark.application.CreateBookmarkCommand;
import com.markgravestock.bookmark.application.GetBookmarksQuery;
import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkTitle;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@Tag(name = "Bookmarks", description = "Bookmark management API")
@RequiredArgsConstructor
@Slf4j
public class BookmarkController {

    private final BookmarkApplicationService bookmarkApplicationService;

    @PostMapping(path = "/bookmarks", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    @Operation(summary = "Create a new bookmark", description = "Creates a new bookmark and returns its location")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Bookmark created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid bookmark data")
    })
    public ResponseEntity<Void> create(@RequestBody CreateBookmarkRequest request) {

        log.atInfo()
            .addKeyValue("operation", "create_bookmark")
            .addKeyValue("userId", request.userId())
            .addKeyValue("url", request.url())
            .addKeyValue("title", request.title())
            .log("Creating bookmark");

        CreateBookmarkCommand command = new CreateBookmarkCommand(
            UserId.of(request.userId()),
            BookmarkTitle.of(request.title()),
            BookmarkUrl.of(request.url()),
            request.description()
        );

        Bookmark saved = bookmarkApplicationService.createBookmark(command);

        log.atInfo()
            .addKeyValue("operation", "bookmark_created")
            .addKeyValue("bookmarkId", saved.getId())
            .addKeyValue("userId", saved.getUserId().getValue())
            .addKeyValue("url", saved.getUrl().value())
            .log("Bookmark created successfully");

        URI location = buildBookmarkLocationUri(saved);
        return ResponseEntity.created(location).build();
    }

    @GetMapping(path = "/users/{userId}/bookmarks", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get bookmarks for a user", description = "Retrieves all bookmarks for the specified user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bookmarks retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid user ID")
    })
    public ResponseEntity<List<BookmarkResponse>> getUserBookmarks(
            @Parameter(description = "User ID to retrieve bookmarks for", required = true)
            @PathVariable String userId) {
        GetBookmarksQuery query = new GetBookmarksQuery(userId);
        var bookmarks = bookmarkApplicationService.getBookmarksByUserId(query);
        var responses = bookmarks.stream()
                .map(BookmarkResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/bookmarks/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get bookmark by ID", description = "Retrieves a specific bookmark by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bookmark retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Bookmark not found")
    })
    public ResponseEntity<BookmarkResponse> getBookmarkById(
            @Parameter(description = "Bookmark ID", required = true)
            @PathVariable Long id) {
        var bookmark = bookmarkApplicationService.getBookmarkById(id);
        var response = BookmarkResponse.fromDomain(bookmark);
        return ResponseEntity.ok(response);
    }

    private URI buildBookmarkLocationUri(Bookmark bookmark) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(bookmark.getId())
                .toUri();
    }
}