package com.markgravestock.bookmark.domain;

import lombok.Getter;

@Getter
public class BookmarkNotFoundException extends RuntimeException {

    private final Long bookmarkId;

    public BookmarkNotFoundException(Long bookmarkId) {
        super("Bookmark with ID " + bookmarkId + " not found");
        this.bookmarkId = bookmarkId;
    }
}