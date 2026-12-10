package com.eventsphere.exception;

/**
 * Thrown when a payment gateway rejects or fails to process a transaction.
 */
public class PaymentFailedException extends EventSphereException {
    public PaymentFailedException(String reason) {
        super("Payment processing failed: " + reason);
    }
}
