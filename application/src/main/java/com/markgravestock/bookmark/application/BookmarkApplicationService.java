package com.markgravestock.bookmark.application;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkCreatedEvent;
import com.markgravestock.bookmark.domain.BookmarkNotFoundException;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import com.markgravestock.bookmark.domain.DuplicateBookmarkException;
import lombok.RequiredArgsConstructor;
import org.jmolecules.architecture.onion.classical.ApplicationServiceRing;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@ApplicationServiceRing
@Service
@RequiredArgsConstructor
public class BookmarkApplicationService {

    private final BookmarkRepository bookmarkRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Bookmark createBookmark(CreateBookmarkCommand command) {
        var userId = command.userId();
        var url = command.url();

        if (bookmarkRepository.existsByUserIdAndUrl(userId, url)) {
            throw new DuplicateBookmarkException(url.value(), userId.getValue());
        }

        var bookmark = Bookmark.create(
            userId,
            command.title(),
            url,
            command.description()
        );

        var savedBookmark = bookmarkRepository.save(bookmark);

        eventPublisher.publishEvent(new BookmarkCreatedEvent(
            savedBookmark.getId(),
            savedBookmark.getUrl().value(),
            savedBookmark.getTitle().value(),
            savedBookmark.getUserId().getValue()
        ));

        return savedBookmark;
    }

    public List<Bookmark> getBookmarksByUserId(GetBookmarksQuery query) {
        return bookmarkRepository.findByUserId(query.getUserIdAsValueObject());
    }

    public Bookmark getBookmarkById(Long id) {
        return bookmarkRepository.findById(id)
            .orElseThrow(() -> new BookmarkNotFoundException(id));
    }
}