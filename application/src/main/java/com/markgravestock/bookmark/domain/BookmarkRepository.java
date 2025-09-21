package com.markgravestock.bookmark.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.Repository;

@Repository
public interface BookmarkRepository {
    Bookmark save(Bookmark bookmark);
    List<Bookmark> findByUserId(UserId userId);
}