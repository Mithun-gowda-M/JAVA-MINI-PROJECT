package com.eventsphere.payment;

import com.eventsphere.exception.PaymentFailedException;
import com.eventsphere.service.OopTraceLogger;

/**
 * Core payment contract with default confirmation and gateway fee behavior.
 */
public interface PaymentMethod {
    void pay(double amount) throws PaymentFailedException;

    String getMethodName();

    String getLastTransactionId();

    default double getProcessingFee(double amount) {
        return 0.0;
    }

    default void printConfirmation(double amount) {
        OopTraceLogger.getInstance().log("PAYMENT",
                String.format("Payment of ₹%.2f processed successfully via %s.", amount, getMethodName()));
    }
}
