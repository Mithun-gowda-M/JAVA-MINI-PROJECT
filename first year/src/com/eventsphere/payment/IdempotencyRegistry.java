package com.eventsphere.payment;

import com.eventsphere.model.ticket.Booking;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarantees idempotent checkout operations (BookMyShow payment webhook pattern)
 * so duplicate submissions with the same idempotency key never double-charge.
 */
public class IdempotencyRegistry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ConcurrentHashMap<String, List<Booking>> processedKeys = new ConcurrentHashMap<>();

    public Optional<List<Booking>> lookup(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(processedKeys.get(idempotencyKey.trim()));
    }

    public void record(String idempotencyKey, List<Booking> bookings) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            processedKeys.put(idempotencyKey.trim(), List.copyOf(bookings));
        }
    }
}
