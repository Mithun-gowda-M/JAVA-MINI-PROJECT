package com.eventsphere.model.ticket;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;

/**
 * Immutable Java record representing a temporary TTL seat hold (BookMyShow-style).
 */
public record SeatLock(
        String lockToken,
        String eventId,
        String seatCode,
        String holderId,
        String holderName,
        Instant lockedAt,
        Instant expiresAt) implements Serializable {

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public long remainingSeconds() {
        long secs = Duration.between(Instant.now(), expiresAt).getSeconds();
        return Math.max(0L, secs);
    }
}
