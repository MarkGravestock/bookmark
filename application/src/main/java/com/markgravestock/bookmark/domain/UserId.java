package com.markgravestock.bookmark.domain;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record UserId(String value) {

    public UserId {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
    }
}