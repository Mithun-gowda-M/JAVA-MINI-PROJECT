package com.eventsphere.exception;

/**
 * Thrown when a participant attempts to book a seat that is already locked or booked.
 */
public class SeatAlreadyBookedException extends EventSphereException {
    public SeatAlreadyBookedException(String seatCode, String eventTitle) {
        super("Seat " + seatCode + " is already reserved or booked for '" + eventTitle + "'.");
    }
}
