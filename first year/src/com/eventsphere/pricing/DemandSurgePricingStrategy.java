package com.eventsphere.pricing;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;

/**
 * BookMyShow-inspired dynamic demand surge strategy: scales price as venue occupancy rises.
 */
public class DemandSurgePricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "Dynamic Demand Surge";
    }

    @Override
    public double computePrice(AbstractEvent event, TicketCategory category, SeatTier tier) {
        double occ = event.getOccupancyRate();
        double surge = occ >= 0.75 ? 1.25 : (occ >= 0.50 ? 1.12 : 1.00);
        double raw = event.getBasePrice() * category.getPriceMultiplier() * tier.getZoneMultiplier() * surge;
        return Math.round(raw * 100.0) / 100.0;
    }
}
