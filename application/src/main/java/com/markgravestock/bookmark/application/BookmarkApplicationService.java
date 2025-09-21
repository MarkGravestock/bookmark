package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import org.jmolecules.architecture.onion.classical.ApplicationServiceRing;
import org.springframework.stereotype.Service;

import java.util.List;

@ApplicationServiceRing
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

    public List<Bookmark> getBookmarksByUserId(GetBookmarksQuery query) {
        return bookmarkRepository.findByUserId(query.getUserIdAsValueObject());
    }
}