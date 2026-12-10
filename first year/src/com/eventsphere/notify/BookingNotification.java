package com.eventsphere.notify;

import java.time.Instant;

/**
 * Immutable event payload dispatched through the EventBus Observer system.
 */
public record BookingNotification(
        Instant timestamp,
        String kind,
        String eventId,
        String eventTitle,
        String recipientName,
        String message) {}
