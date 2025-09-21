package com.markgravestock.bookmark.domain;

import lombok.Getter;

@Getter
public class InvalidBookmarkDataException extends IllegalArgumentException {

    private final String fieldName;

    public InvalidBookmarkDataException(String fieldName, String message) {
        super("Invalid " + fieldName + ": " + message);
        this.fieldName = fieldName;
    }
}