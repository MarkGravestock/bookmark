package com.markgravestock.bookmark;

public record CreateBookmarkRequest(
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