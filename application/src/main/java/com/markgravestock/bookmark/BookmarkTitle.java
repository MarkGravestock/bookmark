package com.markgravestock.bookmark;

public record BookmarkTitle(String value) {

    public BookmarkTitle {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Bookmark title cannot be null or empty");
        }
    }
}