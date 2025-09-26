package com.markgravestock.bookmark.infrastructure.persistence;

import com.markgravestock.bookmark.domain.Bookmark;
import com.markgravestock.bookmark.domain.BookmarkRepository;
import com.markgravestock.bookmark.domain.BookmarkUrl;
import com.markgravestock.bookmark.domain.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BookmarkRepositoryAdapter implements BookmarkRepository {

    private final JpaBookmarkRepository jpaRepository;

    @Override
    public Bookmark save(Bookmark bookmark) {
        BookmarkEntity entity = BookmarkEntity.fromDomain(bookmark);
        BookmarkEntity saved = jpaRepository.save(entity);
        return saved.toDomain();
    }

    @Override
    public List<Bookmark> findByUserId(UserId userId) {
        List<BookmarkEntity> entities = jpaRepository.findByUserId(userId.getValue());
        return entities.stream()
                .map(BookmarkEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Bookmark> findById(Long id) {
        return jpaRepository.findById(id)
                .map(BookmarkEntity::toDomain);
    }

    @Override
    public boolean existsByUserIdAndUrl(UserId userId, BookmarkUrl url) {
        return jpaRepository.existsByUserIdAndUrl(userId.getValue(), url.value());
    }
}