package com.eventsphere.exception;

/**
 * Base checked exception for all domain-specific failures in EventSphere.
 */
public class EventSphereException extends Exception {
    public EventSphereException(String message) {
        super(message);
    }

    public EventSphereException(String message, Throwable cause) {
        super(message, cause);
    }
}
