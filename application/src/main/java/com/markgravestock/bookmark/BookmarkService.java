package com.markgravestock.bookmark;

import org.springframework.stereotype.Service;

@Service
public class BookmarkService {

    private final BookmarkRepository repository;

    public BookmarkService(BookmarkRepository repository) {
        this.repository = repository;
    }

    public Bookmark createBookmark(CreateBookmarkRequest request) {
        UserId userId = request.getUserIdAsValueObject();
        BookmarkTitle title = request.getTitleAsValueObject();
        BookmarkUrl url = request.getUrlAsValueObject();

        Bookmark bookmark = new Bookmark();
        bookmark.setUserId(userId.value());
        bookmark.setTitle(title.value());
        bookmark.setUrl(url.value());
        bookmark.setDescription(request.description());

        return repository.save(bookmark);
    }
}