package com.eventsphere.notify;

/**
 * Observer contract for booking, TTL lock expiry, and waitlist promotion alerts.
 */
@FunctionalInterface
public interface BookingObserver {
    void onNotify(BookingNotification notification);
}
