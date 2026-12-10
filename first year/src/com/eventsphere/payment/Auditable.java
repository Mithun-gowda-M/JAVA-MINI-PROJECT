package com.eventsphere.payment;

import com.eventsphere.exception.PaymentFailedException;
import com.eventsphere.service.OopTraceLogger;

/**
 * Audit contract intentionally sharing pay(double) signature with PaymentMethod
 * to demonstrate multiple-interface satisfaction in Java.
 */
public interface Auditable {
    void pay(double amount) throws PaymentFailedException;

    default void logAudit(String detail) {
        OopTraceLogger.getInstance().log("AUDIT", "[AUDIT] " + detail);
    }
}
