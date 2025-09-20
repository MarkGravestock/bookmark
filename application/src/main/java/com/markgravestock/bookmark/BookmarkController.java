package com.markgravestock.bookmark;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class BookmarkController {

    private final BookmarkRepository repository;

    public BookmarkController(BookmarkRepository repository) {
        this.repository = repository;
    }

    @PostMapping(path = "/bookmarks", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public ResponseEntity<?> create(@RequestBody Bookmark request) {
        // Basic validation for required fields
        if (isBlank(request.getUserId()) || isBlank(request.getTitle()) || isBlank(request.getUrl())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        // URL validation
        if (!isValidHttpUrl(request.getUrl())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        Bookmark toSave = new Bookmark();
        toSave.setUserId(request.getUserId());
        toSave.setTitle(request.getTitle());
        toSave.setUrl(request.getUrl());
        toSave.setDescription(request.getDescription());
        Bookmark saved = repository.save(toSave);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean isValidHttpUrl(String url) {
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getHost() != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
