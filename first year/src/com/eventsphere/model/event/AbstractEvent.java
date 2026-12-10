package com.eventsphere.model.event;

import com.eventsphere.exception.EventCapacityFullException;
import com.eventsphere.exception.EventSphereException;
import com.eventsphere.exception.SeatAlreadyBookedException;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.BookingStatus;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatStatus;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.Registrable;
import com.eventsphere.pricing.DemandSurgePricingStrategy;
import com.eventsphere.pricing.PricingStrategy;
import com.eventsphere.service.OopTraceLogger;
import com.eventsphere.service.PromoEngine;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Abstract root of the Event hierarchy.
 * Demonstrates constructor chaining, final template methods, abstract pricing,
 * Strategy pricing delegation, Object.toString() override, and Registrable contract.
 */
public abstract class AbstractEvent implements Registrable, Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    protected final String eventId;
    protected final String title;
    protected final String venue;
    protected String city = "Bengaluru";
    protected String ageRestriction = "All Ages";
    protected String timingsNote = "Gates open 30 mins prior • Duration: 2h 30m";
    protected String carryItems = "Valid Photo ID (Aadhaar / College ID), Digital QR Ticket";
    protected String prohibitedItems = "No outside food/bottles, No flash photography, No sharp objects";
    protected String dressCode = "Smart Casual / Comfortable";
    protected final LocalDateTime dateTime;
    protected final double basePrice;
    protected final int rows;
    protected final int cols;
    protected final Seat[][] seatGrid;
    protected final List<Booking> bookings = new ArrayList<>();
    protected transient PricingStrategy pricingStrategy;
    private transient ReentrantLock bookingLock;

    protected AbstractEvent(String eventId, String title, String venue,
                            LocalDateTime dateTime, double basePrice, int rows, int cols) {
        this.eventId = eventId;
        this.title = title;
        this.venue = venue;
        this.dateTime = dateTime;
        this.basePrice = basePrice;
        this.rows = rows;
        this.cols = cols;
        this.seatGrid = new Seat[rows][cols];
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "1. AbstractEvent constructor called for: " + title);
        initializeSeatGrid(rows, cols);
    }

    public final ReentrantLock getEventLock() {
        if (bookingLock == null) {
            bookingLock = new ReentrantLock();
        }
        return bookingLock;
    }

    public PricingStrategy getPricingStrategy() {
        if (pricingStrategy == null) {
            pricingStrategy = new DemandSurgePricingStrategy();
        }
        return pricingStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    /**
     * Final template method: ensures every event builds a uniform spatial seating layout.
     */
    protected final void initializeSeatGrid(int rCount, int cCount) {
        for (int r = 0; r < rCount; r++) {
            char rowLabel = (char) ('A' + r);
            SeatTier tier = resolveTierForRow(r, rCount);
            for (int c = 0; c < cCount; c++) {
                String code = rowLabel + String.valueOf(c + 1);
                seatGrid[r][c] = new Seat(r, c, code, tier);
            }
        }
    }

    /**
     * Polymorphic seating layout rule:
     * Concerts/Live shows price front rows (nearest stage) as Platinum VIP;
     * Movies/Drama Theatre price back/balcony rows as Platinum and front screen-side rows as Economy.
     */
    protected boolean isFrontRowPremium() {
        return true;
    }

    private SeatTier resolveTierForRow(int row, int totalRows) {
        double ratio = (double) row / Math.max(1, totalRows - 1);
        if (!isFrontRowPremium()) {
            ratio = 1.0 - ratio;
        }
        if (ratio <= 0.20) return SeatTier.PLATINUM;
        if (ratio <= 0.50) return SeatTier.GOLD;
        if (ratio <= 0.80) return SeatTier.SILVER;
        return SeatTier.ECONOMY;
    }

    /**
     * Final invariant check: cannot be overridden by subclasses.
     */
    public final void validateBookingEligibility(Seat seat) throws EventSphereException {
        validateBookingEligibility(seat, null);
    }

    public final void validateBookingEligibility(Seat seat, String holderId) throws EventSphereException {
        if (getBookedCount() >= getTotalCapacity()) {
            throw new EventCapacityFullException(title);
        }
        if (seat == null) {
            throw new SeatAlreadyBookedException("UNKNOWN", title);
        }
        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatAlreadyBookedException(seat.getCode(), title);
        }
        if (seat.getStatus() == SeatStatus.LOCKED) {
            boolean sameHolder = holderId != null && holderId.equals(seat.getBookedByParticipantId());
            if (!sameHolder) {
                throw new SeatAlreadyBookedException(seat.getCode(), title);
            }
        }
    }

    public abstract double calculateTicketPrice(TicketCategory category, SeatTier tier);

    public abstract String getEventType();

    public abstract String getHighlightSummary();

    public double calculateDiscountedTotal(Participant participant, TicketCategory category,
                                           SeatTier tier, String promoCode) throws EventSphereException {
        double raw = calculateTicketPrice(category, tier);
        double participantDiscount = participant.getDiscountRate(getEventType());
        double promoDiscount = PromoEngine.resolveDiscountRate(promoCode);
        double combinedRate = Math.min(0.45, participantDiscount + promoDiscount);
        return Math.round(raw * (1.0 - combinedRate) * 100.0) / 100.0;
    }

    @Override
    public Booking registerParticipant(
            Participant participant,
            Seat seat,
            TicketCategory category,
            PaymentMethod paymentMethod,
            String promoCode) throws EventSphereException {
        ReentrantLock lock = getEventLock();
        lock.lock();
        try {
            SeatStatus previousStatus = seat.getStatus();
            String previousHolder = seat.getBookedByParticipantId();
            validateBookingEligibility(seat, participant.getId());
            seat.setStatus(SeatStatus.LOCKED);

            double rawPrice = calculateTicketPrice(category, seat.getTier());
            double netPrice = calculateDiscountedTotal(participant, category, seat.getTier(), promoCode);
            double discountAmount = Math.round((rawPrice - netPrice) * 100.0) / 100.0;
            double fee = paymentMethod.getProcessingFee(netPrice);
            double finalAmount = Math.round((netPrice + fee) * 100.0) / 100.0;

            OopTraceLogger.getInstance().log("DISPATCH",
                    "Dynamic dispatch -> " + getClass().getSimpleName() + ".calculateTicketPrice() = ₹"
                            + String.format("%.2f", rawPrice));

            try {
                paymentMethod.pay(finalAmount);
                paymentMethod.printConfirmation(finalAmount);
            } catch (EventSphereException ex) {
                seat.setStatus(previousStatus);
                seat.setBookedByParticipantId(previousHolder);
                throw ex;
            }

            String bookingId = "EVT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String token = "CHK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            Booking booking = new Booking(
                    bookingId,
                    eventId,
                    title,
                    getEventType(),
                    venue,
                    participant.getId(),
                    participant.getName(),
                    participant.getParticipantType(),
                    seat.getCode(),
                    seat.getTier(),
                    category,
                    rawPrice,
                    discountAmount,
                    fee,
                    finalAmount,
                    paymentMethod.getMethodName(),
                    paymentMethod.getLastTransactionId(),
                    LocalDateTime.now(),
                    token
            );

            seat.setStatus(SeatStatus.BOOKED);
            seat.setBookedByParticipantId(participant.getId());
            seat.setBookingId(bookingId);
            participant.addLoyaltyPoints((int) Math.max(10, finalAmount / 25));
            bookings.add(booking);
            return booking;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean cancelRegistration(String bookingId) throws EventSphereException {
        ReentrantLock lock = getEventLock();
        lock.lock();
        try {
            for (Booking booking : bookings) {
                if (booking.getBookingId().equals(bookingId) && booking.getStatus() == BookingStatus.CONFIRMED) {
                    booking.setStatus(BookingStatus.CANCELLED);
                    Seat seat = findSeatByCode(booking.getSeatCode());
                    if (seat != null) {
                        seat.release();
                    }
                    OopTraceLogger.getInstance().log("BOOKING",
                            "Cancelled " + bookingId + " and released seat " + booking.getSeatCode());
                    return true;
                }
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public Seat findSeatByCode(String code) {
        if (code == null) return null;
        for (Seat[] row : seatGrid) {
            for (Seat s : row) {
                if (s.getCode().equalsIgnoreCase(code.trim())) {
                    return s;
                }
            }
        }
        return null;
    }

    public List<Seat> getAvailableSeats() {
        List<Seat> list = new ArrayList<>();
        for (Seat[] row : seatGrid) {
            for (Seat s : row) {
                if (s.getStatus() == SeatStatus.AVAILABLE) {
                    list.add(s);
                }
            }
        }
        return list;
    }

    public final int getTotalCapacity() {
        return rows * cols;
    }

    public final int getBookedCount() {
        int count = 0;
        for (Seat[] row : seatGrid) {
            for (Seat s : row) {
                if (s.getStatus() == SeatStatus.BOOKED) {
                    count++;
                }
            }
        }
        return count;
    }

    public final double getOccupancyRate() {
        return (double) getBookedCount() / Math.max(1, getTotalCapacity());
    }

    public double getTotalRevenue() {
        double sum = 0.0;
        for (Booking b : bookings) {
            if (b.getStatus() != BookingStatus.CANCELLED) {
                sum += b.getFinalAmount();
            }
        }
        return Math.round(sum * 100.0) / 100.0;
    }

    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getVenue() { return venue; }
    public String getCity() { return city == null ? "Bengaluru" : city; }
    public void setCity(String city) { this.city = city; }
    public boolean hasFrontRowPremium() { return isFrontRowPremium(); }
    public String getAgeRestriction() { return ageRestriction == null ? "All Ages" : ageRestriction; }
    public void setAgeRestriction(String ageRestriction) { this.ageRestriction = ageRestriction; }
    public String getTimingsNote() { return timingsNote == null ? "Gates open 30 mins prior" : timingsNote; }
    public void setTimingsNote(String timingsNote) { this.timingsNote = timingsNote; }
    public String getCarryItems() { return carryItems == null ? "Valid Photo ID & Digital QR Pass" : carryItems; }
    public void setCarryItems(String carryItems) { this.carryItems = carryItems; }
    public String getProhibitedItems() { return prohibitedItems == null ? "No outside food or flash cameras" : prohibitedItems; }
    public void setProhibitedItems(String prohibitedItems) { this.prohibitedItems = prohibitedItems; }
    public String getDressCode() { return dressCode == null ? "Smart Casual" : dressCode; }
    public void setDressCode(String dressCode) { this.dressCode = dressCode; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getFormattedDate() { return dateTime.format(DATE_FMT); }
    public double getBasePrice() { return basePrice; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Seat[][] getSeatGrid() { return seatGrid; }
    public List<Booking> getBookings() { return Collections.unmodifiableList(bookings); }

    @Override
    public String toString() {
        return String.format("%s[id=%s, title=%s, venue=%s, booked=%d/%d]",
                getEventType(), eventId, title, venue, getBookedCount(), getTotalCapacity());
    }
}
