package com.eventsphere.exception;

/**
 * Thrown when an event has reached its maximum seat capacity.
 */
public class EventCapacityFullException extends EventSphereException {
    public EventCapacityFullException(String eventTitle) {
        super("Event '" + eventTitle + "' has reached full capacity. No seats remain.");
    }
}
