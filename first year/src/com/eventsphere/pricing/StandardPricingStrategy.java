package com.eventsphere.pricing;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;

/**
 * Standard base pricing strategy without demand surge.
 */
public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public String getStrategyName() {
        return "Standard Pricing";
    }

    @Override
    public double computePrice(AbstractEvent event, TicketCategory category, SeatTier tier) {
        double raw = event.getBasePrice() * category.getPriceMultiplier() * tier.getZoneMultiplier();
        return Math.round(raw * 100.0) / 100.0;
    }
}
