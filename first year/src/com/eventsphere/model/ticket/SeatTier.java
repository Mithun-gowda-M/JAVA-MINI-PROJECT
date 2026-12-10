package com.eventsphere.model.ticket;

/**
 * Spatial seating zones in a venue floor plan.
 */
public enum SeatTier {
    PLATINUM("Platinum Front", 1.60, "#F59E0B"),
    GOLD("Gold Prime", 1.30, "#38BDF8"),
    SILVER("Silver Mid", 1.05, "#A78BFA"),
    ECONOMY("Economy Rear", 0.85, "#34D399");

    private final String label;
    private final double zoneMultiplier;
    private final String accentHex;

    SeatTier(String label, double zoneMultiplier, String accentHex) {
        this.label = label;
        this.zoneMultiplier = zoneMultiplier;
        this.accentHex = accentHex;
    }

    public String getLabel() {
        return label;
    }

    public double getZoneMultiplier() {
        return zoneMultiplier;
    }

    public String getAccentHex() {
        return accentHex;
    }
}
