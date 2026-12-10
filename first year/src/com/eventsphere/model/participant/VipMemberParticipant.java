package com.eventsphere.model.participant;

import com.eventsphere.service.OopTraceLogger;

/**
 * VIP Pass Member receiving flat privilege discounts and priority lounge perks.
 */
public class VipMemberParticipant extends Participant {
    private static final long serialVersionUID = 1L;

    private final String membershipTier; // Gold / Obsidian

    public VipMemberParticipant(String id, String name, String email, String phone, String membershipTier) {
        super(id, name, email, phone);
        this.membershipTier = membershipTier;
        this.loyaltyPoints = 250;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. VipMemberParticipant constructor called (Tier: " + membershipTier + ").");
    }

    @Override
    public double getDiscountRate(String eventType) {
        return "Obsidian".equalsIgnoreCase(membershipTier) ? 0.20 : 0.15;
    }

    @Override
    public String getParticipantType() {
        return "VIP " + membershipTier;
    }

    public String getMembershipTier() { return membershipTier; }
}
