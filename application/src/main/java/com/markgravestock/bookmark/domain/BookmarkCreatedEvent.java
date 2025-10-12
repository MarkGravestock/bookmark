package com.markgravestock.bookmark.domain;

import org.jmolecules.event.types.DomainEvent;
import org.springframework.modulith.events.Externalized;

/**
 * Domain event published when a bookmark is created.
 *
 * Externalized to enable downstream systems to react to bookmark creation
 * without coupling to our internal implementation.
 */
@Externalized("bookmark.created::#{id}")
public record BookmarkCreatedEvent(
    Long id,
    String url,
    String title,
    String userId
) implements DomainEvent {
}
