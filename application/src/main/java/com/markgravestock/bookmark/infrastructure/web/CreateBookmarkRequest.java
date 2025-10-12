package com.markgravestock.bookmark.infrastructure.web;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request to create a new bookmark")
public record CreateBookmarkRequest(
    @Schema(description = "Unique identifier of the user creating the bookmark", example = "user123")
    String userId,
    @Schema(description = "Title of the bookmarked page", example = "Spring Boot Documentation")
    String title,
    @Schema(description = "URL of the bookmarked page", example = "https://spring.io/projects/spring-boot")
    String url,
    @Schema(description = "Optional description of the bookmark", example = "Official Spring Boot documentation", nullable = true)
    String description
) {
}