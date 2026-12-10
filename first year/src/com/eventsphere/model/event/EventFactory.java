package com.eventsphere.model.event;

import java.time.LocalDateTime;

/**
 * Factory Pattern for instantiating polymorphic AbstractEvent subclasses cleanly.
 */
public final class EventFactory {

    public enum EventKind {
        MOVIE,
        DRAMA,
        CONCERT,
        TECH_CONFERENCE,
        SPORTS,
        WORKSHOP
    }

    private EventFactory() {}

    public static AbstractEvent createEvent(
            EventKind kind,
            String eventId,
            String title,
            String city,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String detailPrimary,
            String detailSecondary) {
        AbstractEvent created = switch (kind) {
            case MOVIE -> new MovieScreeningEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, "Hindi / Kannada / English", "U/A 13+");
            case DRAMA -> new DramaTheatreEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, "Hindi / English", true);
            case CONCERT -> new ConcertEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, "Live Music & Bollywood", true);
            case TECH_CONFERENCE -> new TechConferenceEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, 4, true);
            case SPORTS -> new SportsMatchEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, true);
            case WORKSHOP -> new WorkshopEvent(eventId, title, venue, dateTime, basePrice, rows, cols,
                    detailPrimary, detailSecondary, 150.0);
        };
        created.setCity(city);
        return created;
    }
}
