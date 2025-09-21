package com.markgravestock.bookmark.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaBookmarkRepository extends JpaRepository<BookmarkEntity, Long> {
    List<BookmarkEntity> findByUserId(String userId);
    boolean existsByUserIdAndUrl(String userId, String url);
}