package com.markgravestock.bookmark.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaBookmarkRepository extends JpaRepository<BookmarkEntity, Long> {
}