package com.markgravestock.bookmark.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

@Repository
public interface BookmarkRepository {
    Bookmark save(Bookmark bookmark);
    List<Bookmark> findByUserId(UserId userId);
    Optional<Bookmark> findById(Long id);
    boolean existsByUserIdAndUrl(UserId userId, BookmarkUrl url);
}