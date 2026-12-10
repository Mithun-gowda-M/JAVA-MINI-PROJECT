package com.eventsphere.exception;

/**
 * Thrown when an invalid or expired promotional code is applied.
 */
public class InvalidPromoCodeException extends EventSphereException {
    public InvalidPromoCodeException(String code) {
        super("Promo code '" + code + "' is invalid or not applicable.");
    }
}
