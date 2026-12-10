package com.eventsphere.payment;

import com.eventsphere.exception.PaymentFailedException;
import java.util.UUID;

/**
 * Campus Wallet payment with balance tracking and zero gateway fee.
 */
public class CampusWalletPayment implements PaymentMethod, Auditable {
    private final String walletOwner;
    private double balance;
    private String lastTransactionId;

    public CampusWalletPayment(String walletOwner, double initialBalance) {
        this.walletOwner = walletOwner;
        this.balance = initialBalance;
    }

    @Override
    public void pay(double amount) throws PaymentFailedException {
        if (amount > balance) {
            throw new PaymentFailedException(
                    String.format("Insufficient CampusWallet balance (₹%.2f available, ₹%.2f needed).",
                            balance, amount));
        }
        balance -= amount;
        this.lastTransactionId = "CW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        logAudit("CampusWallet (" + walletOwner + ") debited ₹" + String.format("%.2f", amount)
                + " | Remaining: ₹" + String.format("%.2f", balance));
    }

    @Override
    public String getMethodName() {
        return "Campus Wallet (" + walletOwner + ")";
    }

    @Override
    public String getLastTransactionId() {
        return lastTransactionId;
    }

    public double getBalance() {
        return balance;
    }

    public void topUp(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
}
