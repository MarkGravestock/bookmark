package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.BookmarkTitle;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;

public record CreateBookmarkCommand(
    String userId,
    String title,
    String url,
    String description
) {
    public UserId getUserIdAsValueObject() {
        return new UserId(userId);
    }

    public BookmarkTitle getTitleAsValueObject() {
        return new BookmarkTitle(title);
    }

    public BookmarkUrl getUrlAsValueObject() {
        return new BookmarkUrl(url);
    }
}