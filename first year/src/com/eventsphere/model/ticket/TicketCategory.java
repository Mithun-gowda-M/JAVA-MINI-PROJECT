package com.eventsphere.model.ticket;

/**
 * Ticket tier categories with pricing multipliers and perks.
 */
public enum TicketCategory {
    EARLY_BIRD("Early Bird", 0.85, "Discounted advance entry"),
    REGULAR("Regular Pass", 1.00, "Standard venue admission"),
    VIP("VIP Pass", 1.65, "Priority entry + VIP lounge access"),
    BACKSTAGE_PASS("Backstage All-Access", 2.40, "Meet & greet + backstage tour + front zone");

    private final String displayName;
    private final double priceMultiplier;
    private final String perks;

    TicketCategory(String displayName, double priceMultiplier, String perks) {
        this.displayName = displayName;
        this.priceMultiplier = priceMultiplier;
        this.perks = perks;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public String getPerks() {
        return perks;
    }

    @Override
    public String toString() {
        return displayName + " (" + String.format("%.2fx", priceMultiplier) + ")";
    }
}
