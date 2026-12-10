package com.eventsphere.pricing;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;

/**
 * Promotional early-bird strategy discounting low-occupancy shows.
 */
public class EarlyBirdPricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "Early-Bird Promo";
    }

    @Override
    public double computePrice(AbstractEvent event, TicketCategory category, SeatTier tier) {
        double discount = event.getOccupancyRate() < 0.30 ? 0.90 : 1.00;
        double raw = event.getBasePrice() * category.getPriceMultiplier() * tier.getZoneMultiplier() * discount;
        return Math.round(raw * 100.0) / 100.0;
    }
}
