package com.eventsphere.pricing;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;

/**
 * Strategy pattern interface for pluggable dynamic ticket pricing algorithms.
 */
public interface PricingStrategy {
    String getStrategyName();

    double computePrice(AbstractEvent event, TicketCategory category, SeatTier tier);
}
