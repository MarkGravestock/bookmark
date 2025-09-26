package com.markgravestock.bookmark.domain;

import java.net.URI;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record BookmarkUrl(String value) {

    public BookmarkUrl {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidBookmarkDataException("url", "cannot be null or empty");
        }
        if (!isValidHttpUrl(value)) {
            throw new InvalidBookmarkDataException("url", "invalid format: " + value);
        }
    }

    private static boolean isValidHttpUrl(String url) {
        try {
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getHost() != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

  public static BookmarkUrl of(String url) {
    return new BookmarkUrl(url);
  }
}