package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.BookmarkTitle;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;

public record CreateBookmarkCommand(
    UserId userId,
    BookmarkTitle title,
    BookmarkUrl url,
    String description
) {
}