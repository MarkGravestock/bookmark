package com.markgravestock.bookmark.domain;

import java.time.Instant;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public class Bookmark {
    @Identity
    private final Long id;
    private final UserId userId;
    private final BookmarkTitle title;
    private final BookmarkUrl url;
    private final String description;
    private final Instant createdAt;

    public Bookmark(Long id, UserId userId, BookmarkTitle title, BookmarkUrl url, String description, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.url = url;
        this.description = description;
        this.createdAt = createdAt;
    }

    public static Bookmark create(UserId userId, BookmarkTitle title, BookmarkUrl url, String description) {
        return new Bookmark(null, userId, title, url, description, Instant.now());
    }

    public Long getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public BookmarkTitle getTitle() {
        return title;
    }

    public BookmarkUrl getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}