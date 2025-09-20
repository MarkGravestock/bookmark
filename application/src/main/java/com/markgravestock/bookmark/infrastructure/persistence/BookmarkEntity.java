package com.markgravestock.bookmark.infrastructure.persistence;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkTitle;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bookmarks")
public class BookmarkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(length = 4000)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected BookmarkEntity() {
    }

    public BookmarkEntity(String userId, String title, String url, String description) {
        this.userId = userId;
        this.title = title;
        this.url = url;
        this.description = description;
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public static BookmarkEntity fromDomain(Bookmark bookmark) {
        BookmarkEntity entity = new BookmarkEntity(
            bookmark.getUserId().value(),
            bookmark.getTitle().value(),
            bookmark.getUrl().value(),
            bookmark.getDescription()
        );
        entity.id = bookmark.getId();
        entity.createdAt = bookmark.getCreatedAt();
        return entity;
    }

    public Bookmark toDomain() {
        return new Bookmark(
            id,
            new UserId(userId),
            new BookmarkTitle(title),
            new BookmarkUrl(url),
            description,
            createdAt
        );
    }

    public Long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}