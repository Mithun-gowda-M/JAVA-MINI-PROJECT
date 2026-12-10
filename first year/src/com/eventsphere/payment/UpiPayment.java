package com.eventsphere.payment;

import com.eventsphere.exception.PaymentFailedException;
import java.util.UUID;

/**
 * UPI instant payment satisfying PaymentMethod, Auditable, and Refundable.
 * Mirrors InterfaceDemo.java where one pay() satisfies both PaymentMethod and Auditable.
 */
public class UpiPayment implements PaymentMethod, Auditable, Refundable {
    private final String upiId;
    private String lastTransactionId;

    public UpiPayment(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public void pay(double amount) throws PaymentFailedException {
        if (upiId == null || !upiId.contains("@")) {
            throw new PaymentFailedException("Invalid UPI ID format: " + upiId);
        }
        if (amount <= 0) {
            throw new PaymentFailedException("Amount must be positive.");
        }
        this.lastTransactionId = "UPI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        logAudit("UPI txn " + lastTransactionId + " for ₹" + String.format("%.2f", amount) + " (" + upiId + ")");
    }

    @Override
    public String getMethodName() {
        return "UPI (" + upiId + ")";
    }

    @Override
    public String getLastTransactionId() {
        return lastTransactionId;
    }

    @Override
    public boolean refund(String transactionId, double amount) {
        logAudit("Instant UPI refund issued for " + transactionId + " -> ₹" + String.format("%.2f", amount));
        return true;
    }
}
