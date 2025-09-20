package com.markgravestock.bookmark.domain;

import java.util.List;

public interface BookmarkRepository {
    Bookmark save(Bookmark bookmark);
    List<Bookmark> findByUserId(UserId userId);
}