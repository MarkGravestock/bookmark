package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.UserId;

public record GetBookmarksQuery(String userId) {
    public UserId getUserIdAsValueObject() {
        return new UserId(userId);
    }
}