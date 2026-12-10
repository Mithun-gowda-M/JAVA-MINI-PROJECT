package com.eventsphere.model.participant;

import com.eventsphere.service.OopTraceLogger;

/**
 * Standard attendee with loyalty-based rewards.
 */
public class GeneralParticipant extends Participant {
    private static final long serialVersionUID = 1L;

    public GeneralParticipant(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. GeneralParticipant constructor called.");
    }

    @Override
    public double getDiscountRate(String eventType) {
        return loyaltyPoints >= 200 ? 0.05 : 0.0;
    }

    @Override
    public String getParticipantType() {
        return "General";
    }
}
