package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import org.springframework.stereotype.Service;

@Service
public class BookmarkApplicationService {

    private final BookmarkRepository bookmarkRepository;

    public BookmarkApplicationService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    public Bookmark createBookmark(CreateBookmarkCommand command) {
        Bookmark bookmark = Bookmark.create(
            command.getUserIdAsValueObject(),
            command.getTitleAsValueObject(),
            command.getUrlAsValueObject(),
            command.description()
        );

        return bookmarkRepository.save(bookmark);
    }
}