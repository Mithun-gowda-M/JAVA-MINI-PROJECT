package com.eventsphere.payment;

/**
 * Refund capability interface for eligible payment channels.
 */
public interface Refundable {
    boolean refund(String transactionId, double amount);

    default boolean isEligibleForRefund(long hoursBeforeEvent) {
        return hoursBeforeEvent >= 24;
    }
}
