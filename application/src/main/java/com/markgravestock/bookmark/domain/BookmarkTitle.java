package com.markgravestock.bookmark.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record BookmarkTitle(String value) {

    public BookmarkTitle {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidBookmarkDataException("title", "cannot be null or empty");
        }
    }

  public static BookmarkTitle of(String title) {
    return new BookmarkTitle(title);
  }
}