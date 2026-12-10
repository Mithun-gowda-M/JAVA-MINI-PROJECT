package com.eventsphere.payment;

import com.eventsphere.exception.PaymentFailedException;
import com.eventsphere.service.OopTraceLogger;
import java.util.UUID;

/**
 * Credit Card payment overriding default confirmation with reward point logic.
 */
public class CreditCardPayment implements PaymentMethod, Auditable, Refundable {
    private final String cardLast4;
    private String lastTransactionId;

    public CreditCardPayment(String cardLast4) {
        this.cardLast4 = cardLast4;
    }

    @Override
    public void pay(double amount) throws PaymentFailedException {
        if (cardLast4 == null || !cardLast4.matches("\\d{4}")) {
            throw new PaymentFailedException("Card last 4 digits must be numeric.");
        }
        if (amount <= 0) {
            throw new PaymentFailedException("Invalid card charge amount.");
        }
        this.lastTransactionId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        logAudit("Card ****" + cardLast4 + " charged ₹" + String.format("%.2f", amount) + " [" + lastTransactionId + "]");
    }

    @Override
    public double getProcessingFee(double amount) {
        return Math.round(amount * 0.018 * 100.0) / 100.0; // 1.8% gateway fee
    }

    @Override
    public void printConfirmation(double amount) {
        int rewards = (int) Math.max(1, amount / 50);
        OopTraceLogger.getInstance().log("PAYMENT",
                String.format("Card ending in %s charged ₹%.2f. +%d Reward Points earned!",
                        cardLast4, amount, rewards));
    }

    @Override
    public String getMethodName() {
        return "Credit Card (****" + cardLast4 + ")";
    }

    @Override
    public String getLastTransactionId() {
        return lastTransactionId;
    }

    @Override
    public boolean refund(String transactionId, double amount) {
        logAudit("Card reversal queued for " + transactionId + " -> ₹" + String.format("%.2f", amount));
        return true;
    }
}
