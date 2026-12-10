package com.eventsphere.model.ticket;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable-core ticket booking receipt with pricing breakdown, check-in token, and status.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String bookingId;
    private final String eventId;
    private final String eventTitle;
    private final String eventType;
    private final String venue;
    private final String participantId;
    private final String participantName;
    private final String participantType;
    private final String seatCode;
    private final SeatTier seatTier;
    private final TicketCategory ticketCategory;
    private final double basePrice;
    private final double discountAmount;
    private final double gatewayFee;
    private final double finalAmount;
    private final String paymentMethodName;
    private final String transactionId;
    private final LocalDateTime bookedAt;
    private final String checkInToken;
    private BookingStatus status;

    public Booking(
            String bookingId,
            String eventId,
            String eventTitle,
            String eventType,
            String venue,
            String participantId,
            String participantName,
            String participantType,
            String seatCode,
            SeatTier seatTier,
            TicketCategory ticketCategory,
            double basePrice,
            double discountAmount,
            double gatewayFee,
            double finalAmount,
            String paymentMethodName,
            String transactionId,
            LocalDateTime bookedAt,
            String checkInToken) {
        this.bookingId = bookingId;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.eventType = eventType;
        this.venue = venue;
        this.participantId = participantId;
        this.participantName = participantName;
        this.participantType = participantType;
        this.seatCode = seatCode;
        this.seatTier = seatTier;
        this.ticketCategory = ticketCategory;
        this.basePrice = basePrice;
        this.discountAmount = discountAmount;
        this.gatewayFee = gatewayFee;
        this.finalAmount = finalAmount;
        this.paymentMethodName = paymentMethodName;
        this.transactionId = transactionId;
        this.bookedAt = bookedAt;
        this.checkInToken = checkInToken;
        this.status = BookingStatus.CONFIRMED;
    }

    public String getBookingId() { return bookingId; }
    public String getEventId() { return eventId; }
    public String getEventTitle() { return eventTitle; }
    public String getEventType() { return eventType; }
    public String getVenue() { return venue; }
    public String getParticipantId() { return participantId; }
    public String getParticipantName() { return participantName; }
    public String getParticipantType() { return participantType; }
    public String getSeatCode() { return seatCode; }
    public SeatTier getSeatTier() { return seatTier; }
    public TicketCategory getTicketCategory() { return ticketCategory; }
    public double getBasePrice() { return basePrice; }
    public double getDiscountAmount() { return discountAmount; }
    public double getGatewayFee() { return gatewayFee; }
    public double getFinalAmount() { return finalAmount; }
    public String getPaymentMethodName() { return paymentMethodName; }
    public String getTransactionId() { return transactionId; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public String getFormattedTime() { return bookedAt.format(FMT); }
    public String getCheckInToken() { return checkInToken; }
    public BookingStatus getStatus() { return status; }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Booking[%s | %s | Seat %s (%s) | ₹%.2f | %s]",
                bookingId, eventTitle, seatCode, ticketCategory.getDisplayName(), finalAmount, status);
    }
}
