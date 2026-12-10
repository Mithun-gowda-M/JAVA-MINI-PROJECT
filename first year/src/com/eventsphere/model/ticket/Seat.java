package com.eventsphere.model.ticket;

import java.io.Serializable;

/**
 * Represents a single physical seat in an event's seating grid.
 */
public class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int row;
    private final int col;
    private final String code;
    private final SeatTier tier;
    private SeatStatus status;
    private String bookedByParticipantId;
    private String bookingId;

    public Seat(int row, int col, String code, SeatTier tier) {
        this.row = row;
        this.col = col;
        this.code = code;
        this.tier = tier;
        this.status = SeatStatus.AVAILABLE;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public String getCode() {
        return code;
    }

    public SeatTier getTier() {
        return tier;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public String getBookedByParticipantId() {
        return bookedByParticipantId;
    }

    public void setBookedByParticipantId(String bookedByParticipantId) {
        this.bookedByParticipantId = bookedByParticipantId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public void release() {
        this.status = SeatStatus.AVAILABLE;
        this.bookedByParticipantId = null;
        this.bookingId = null;
    }

    @Override
    public String toString() {
        return "Seat[" + code + ", tier=" + tier.getLabel() + ", status=" + status + "]";
    }
}
