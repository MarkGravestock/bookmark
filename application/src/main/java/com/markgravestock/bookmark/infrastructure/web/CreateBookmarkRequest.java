package com.markgravestock.bookmark.infrastructure.web;

public record CreateBookmarkRequest(
    String userId,
    String title,
    String url,
    String description
) {
}