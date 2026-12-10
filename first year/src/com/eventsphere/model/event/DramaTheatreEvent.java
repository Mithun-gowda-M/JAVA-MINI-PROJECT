package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Classic Theatre / Stage Drama event (Natak / Musical Play).
 * Like Cinema, front rows near the stage footlights are Economy/Silver while
 * elevated back/Royal Balcony rows offer the full-stage view and are Platinum.
 */
public class DramaTheatreEvent extends LivePerformanceEvent {
    private static final long serialVersionUID = 1L;

    private final String language;
    private final boolean includesIntermission;

    public DramaTheatreEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String stageName,
            String directorName,
            String language,
            boolean includesIntermission) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols, stageName, directorName);
        this.language = language;
        this.includesIntermission = includesIntermission;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "3. DramaTheatreEvent constructor called (" + language + " Theatre).");
    }

    @Override
    protected boolean isFrontRowPremium() {
        return false; // Theatre/Drama: elevated balcony/back rows provide panoramic stage view
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double strategyPrice = getPricingStrategy().computePrice(this, category, tier);
        return Math.round(strategyPrice * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Drama & Theatre";
    }

    @Override
    public String getHighlightSummary() {
        return "Directed by " + headliner + " • " + language + " • " + stageName
                + (includesIntermission ? " • 15-min Intermission" : "");
    }

    public String getLanguage() { return language; }
    public boolean isIncludesIntermission() { return includesIntermission; }
}
