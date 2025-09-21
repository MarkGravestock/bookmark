package com.markgravestock.bookmark.domain;

import java.time.Instant;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
@Getter
@RequiredArgsConstructor
public class Bookmark {
    @Identity
    private final Long id;
    private final UserId userId;
    private final BookmarkTitle title;
    private final BookmarkUrl url;
    private final String description;
    private final Instant createdAt;

    public static Bookmark create(UserId userId, BookmarkTitle title, BookmarkUrl url, String description) {
        return new Bookmark(null, userId, title, url, description, Instant.now());
    }

}