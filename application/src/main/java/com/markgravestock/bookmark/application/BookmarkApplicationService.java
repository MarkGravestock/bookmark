package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkNotFoundException;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import com.markgravestock.bookmark.domain.DuplicateBookmarkException;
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
        var userId = command.getUserIdAsValueObject();
        var url = command.getUrlAsValueObject();

        if (bookmarkRepository.existsByUserIdAndUrl(userId, url)) {
            throw new DuplicateBookmarkException(url.value(), userId.value());
        }

        Bookmark bookmark = Bookmark.create(
            userId,
            command.getTitleAsValueObject(),
            url,
            command.description()
        );

        return bookmarkRepository.save(bookmark);
    }

    public List<Bookmark> getBookmarksByUserId(GetBookmarksQuery query) {
        return bookmarkRepository.findByUserId(query.getUserIdAsValueObject());
    }

    public Bookmark getBookmarkById(Long id) {
        return bookmarkRepository.findById(id)
            .orElseThrow(() -> new BookmarkNotFoundException(id));
    }
}