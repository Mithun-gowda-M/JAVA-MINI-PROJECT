package com.eventsphere.payment;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.TicketCategory;

/**
 * Registration contract implemented by events to manage participant bookings and cancellations.
 */
public interface Registrable {
    Booking registerParticipant(
            Participant participant,
            Seat seat,
            TicketCategory category,
            PaymentMethod paymentMethod,
            String promoCode) throws EventSphereException;

    boolean cancelRegistration(String bookingId) throws EventSphereException;

    default String getRegistrationPolicy() {
        return "Standard EventSphere Policy: Valid photo ID required; 100% refundable >=24h prior.";
    }
}
