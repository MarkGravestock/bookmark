package com.markgravestock.bookmark.infrastructure.persistence;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkTitle;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "bookmarks")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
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

    @Column(nullable = false, updatable = false, insertable = false)
    private Instant createdAt;

    public BookmarkEntity(String userId, String title, String url, String description) {
        this.userId = userId;
        this.title = title;
        this.url = url;
        this.description = description;
    }

    public static BookmarkEntity fromDomain(Bookmark bookmark) {
        BookmarkEntity entity = new BookmarkEntity(
            bookmark.getUserId().getValue(),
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

}