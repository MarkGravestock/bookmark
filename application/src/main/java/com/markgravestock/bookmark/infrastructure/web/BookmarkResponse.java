package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.domain.Bookmark;
import java.time.Instant;

public record BookmarkResponse(
    Long id,
    String userId,
    String title,
    String url,
    String description,
    Instant createdAt
) {
    public static BookmarkResponse fromDomain(Bookmark bookmark) {
        return new BookmarkResponse(
            bookmark.getId(),
            bookmark.getUserId().getValue(),
            bookmark.getTitle().value(),
            bookmark.getUrl().value(),
            bookmark.getDescription(),
            bookmark.getCreatedAt()
        );
    }
}