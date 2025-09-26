package com.markgravestock.bookmark.domain;

import lombok.NonNull;
import lombok.Value;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
@Value(staticConstructor = "of")
public class UserId {
  public UserId(String value) {
    if (value == null || value.trim().isEmpty()) {
      throw new InvalidBookmarkDataException("userId", "cannot be null or empty");
    }
    this.value = value;
  }

  String value;
}