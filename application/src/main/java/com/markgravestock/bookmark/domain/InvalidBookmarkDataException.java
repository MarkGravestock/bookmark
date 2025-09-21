package com.markgravestock.bookmark.domain;

public class InvalidBookmarkDataException extends IllegalArgumentException {

    private final String fieldName;

    public InvalidBookmarkDataException(String fieldName, String message) {
        super("Invalid " + fieldName + ": " + message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}