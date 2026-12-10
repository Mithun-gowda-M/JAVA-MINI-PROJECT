package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Live music concert event with dynamic surge pricing above 70% occupancy.
 */
public class ConcertEvent extends LivePerformanceEvent {
    private static final long serialVersionUID = 1L;

    private final String genre;
    private final boolean backstageEnabled;

    public ConcertEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String stageName,
            String headliner,
            String genre,
            boolean backstageEnabled) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols, stageName, headliner);
        this.genre = genre;
        this.backstageEnabled = backstageEnabled;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "3. ConcertEvent constructor called (Genre: " + genre + ").");
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double surge = getOccupancyRate() > 0.70 ? 1.15 : 1.00;
        double backstageFee = (category == TicketCategory.BACKSTAGE_PASS && backstageEnabled) ? 450.0 : 0.0;
        double total = (basePrice * category.getPriceMultiplier() * tier.getZoneMultiplier() * surge) + backstageFee;
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Live Concert";
    }

    @Override
    public String getHighlightSummary() {
        return headliner + " • " + genre + " • Stage: " + stageName
                + (getOccupancyRate() > 0.70 ? " • High-Demand Surge Active" : "");
    }

    public String getGenre() { return genre; }
    public boolean isBackstageEnabled() { return backstageEnabled; }
}
