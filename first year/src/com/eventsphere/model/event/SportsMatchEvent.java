package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Stadium sports match event with derby multiplier pricing.
 */
public class SportsMatchEvent extends AbstractEvent {
    private static final long serialVersionUID = 1L;

    private final String homeTeam;
    private final String awayTeam;
    private final boolean derbyMatch;

    public SportsMatchEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String homeTeam,
            String awayTeam,
            boolean derbyMatch) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols);
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.derbyMatch = derbyMatch;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. SportsMatchEvent constructor called (" + homeTeam + " vs " + awayTeam + ").");
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double derbyFactor = derbyMatch ? 1.25 : 1.00;
        double total = basePrice * category.getPriceMultiplier() * tier.getZoneMultiplier() * derbyFactor;
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Sports Match";
    }

    @Override
    public String getHighlightSummary() {
        return homeTeam + " vs " + awayTeam + (derbyMatch ? " • Championship Derby (+25%)" : " • League Fixture");
    }

    public String getHomeTeam() { return homeTeam; }
    public String getAwayTeam() { return awayTeam; }
    public boolean isDerbyMatch() { return derbyMatch; }
}
