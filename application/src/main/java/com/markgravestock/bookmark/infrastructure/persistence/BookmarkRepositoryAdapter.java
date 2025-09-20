package com.markgravestock.bookmark.infrastructure.persistence;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import org.springframework.stereotype.Repository;

@Repository
public class BookmarkRepositoryAdapter implements BookmarkRepository {

    private final JpaBookmarkRepository jpaRepository;

    public BookmarkRepositoryAdapter(JpaBookmarkRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Bookmark save(Bookmark bookmark) {
        BookmarkEntity entity = BookmarkEntity.fromDomain(bookmark);
        BookmarkEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }
}