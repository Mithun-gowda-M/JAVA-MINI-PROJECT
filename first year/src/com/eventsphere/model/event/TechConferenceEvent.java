package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Multi-track technology conference with optional developer swag kit surcharge.
 */
public class TechConferenceEvent extends LivePerformanceEvent {
    private static final long serialVersionUID = 1L;

    private final int trackCount;
    private final boolean includesSwagKit;

    public TechConferenceEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String stageName,
            String keynoteSpeaker,
            int trackCount,
            boolean includesSwagKit) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols, stageName, keynoteSpeaker);
        this.trackCount = trackCount;
        this.includesSwagKit = includesSwagKit;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "3. TechConferenceEvent constructor called (" + trackCount + " tracks).");
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double kitFee = includesSwagKit ? 250.0 : 0.0;
        double total = (basePrice * category.getPriceMultiplier() * tier.getZoneMultiplier()) + kitFee;
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Tech Conference";
    }

    @Override
    public String getHighlightSummary() {
        return "Keynote: " + headliner + " • " + trackCount + " Tracks"
                + (includesSwagKit ? " • Dev Swag Kit Included" : "");
    }

    public int getTrackCount() { return trackCount; }
    public boolean isIncludesSwagKit() { return includesSwagKit; }
}
