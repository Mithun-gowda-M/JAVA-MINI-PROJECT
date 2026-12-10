package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * BookMyShow-inspired Cinema / Multiplex Movie Screening event.
 * Supports screen format (IMAX 3D / Dolby Atmos / 4DX), language, and dynamic demand surge.
 */
public class MovieScreeningEvent extends AbstractEvent {
    private static final long serialVersionUID = 1L;

    private final String screenName;
    private final String format; // IMAX 3D, Dolby Atmos, 2D
    private final String language;
    private final String certificate; // U/A, U, A

    public MovieScreeningEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String screenName,
            String format,
            String language,
            String certificate) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols);
        this.screenName = screenName;
        this.format = format;
        this.language = language;
        this.certificate = certificate;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. MovieScreeningEvent constructor called (" + format + " • " + language + ").");
    }

    @Override
    protected boolean isFrontRowPremium() {
        return false; // Cinema: front screen rows are Economy, back/upper rows are Platinum Recliner
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double strategyPrice = getPricingStrategy().computePrice(this, category, tier);
        double formatSurcharge = ("IMAX 3D".equalsIgnoreCase(format) || "4DX".equalsIgnoreCase(format)) ? 140.0 : 0.0;
        return Math.round((strategyPrice + formatSurcharge) * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Movie Screening";
    }

    @Override
    public String getHighlightSummary() {
        return format + " • " + language + " (" + certificate + ") • " + screenName;
    }

    public String getScreenName() { return screenName; }
    public String getFormat() { return format; }
    public String getLanguage() { return language; }
    public String getCertificate() { return certificate; }
}
