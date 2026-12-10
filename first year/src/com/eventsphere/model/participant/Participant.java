package com.eventsphere.model.participant;

import com.eventsphere.service.OopTraceLogger;
import java.io.Serializable;

/**
 * Abstract base class representing any event attendee.
 * Demonstrates constructor chaining, final template methods, and abstract discount calculation.
 */
public abstract class Participant implements Serializable {
    private static final long serialVersionUID = 1L;

    protected final String id;
    protected final String name;
    protected final String email;
    protected final String phone;
    protected int loyaltyPoints;

    protected Participant(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.loyaltyPoints = 0;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "1. Participant constructor called for: " + name + " (" + id + ")");
    }

    /**
     * Final method: standardized badge formatting cannot be altered by subclasses.
     */
    public final String getFormattedBadge() {
        return "[" + getParticipantType().toUpperCase() + "] " + name + " (" + id + ")";
    }

    public abstract double getDiscountRate(String eventType);

    public abstract String getParticipantType();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getLoyaltyPoints() { return loyaltyPoints; }

    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            this.loyaltyPoints += points;
        }
    }

    @Override
    public String toString() {
        return getFormattedBadge() + " | Points: " + loyaltyPoints;
    }
}
