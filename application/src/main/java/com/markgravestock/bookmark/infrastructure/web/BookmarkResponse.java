package com.markgravestock.bookmark.infrastructure.web;

import com.markgravestock.bookmark.domain.Bookmark;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Bookmark details")
public record BookmarkResponse(
    @Schema(description = "Unique identifier of the bookmark", example = "1")
    Long id,
    @Schema(description = "Unique identifier of the user who created the bookmark", example = "user123")
    String userId,
    @Schema(description = "Title of the bookmarked page", example = "Spring Boot Documentation")
    String title,
    @Schema(description = "URL of the bookmarked page", example = "https://spring.io/projects/spring-boot")
    String url,
    @Schema(description = "Description of the bookmark", example = "Official Spring Boot documentation", nullable = true)
    String description,
    @Schema(description = "Timestamp when the bookmark was created", example = "2025-10-12T14:30:00Z")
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