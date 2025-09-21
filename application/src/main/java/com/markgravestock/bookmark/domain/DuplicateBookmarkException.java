package com.markgravestock.bookmark.domain;

public class DuplicateBookmarkException extends RuntimeException {

    private final String url;
    private final String userId;

    public DuplicateBookmarkException(String url, String userId) {
        super("Bookmark with URL '" + url + "' already exists for user " + userId);
        this.url = url;
        this.userId = userId;
    }

    public String getUrl() {
        return url;
    }

    public String getUserId() {
        return userId;
    }
}