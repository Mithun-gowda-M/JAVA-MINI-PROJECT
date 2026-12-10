package com.eventsphere.model.participant;

import com.eventsphere.service.OopTraceLogger;

/**
 * Student attendee eligible for academic discounts on tech conferences and workshops.
 */
public class StudentParticipant extends Participant {
    private static final long serialVersionUID = 1L;

    private final String collegeName;
    private final String studentIdCard;

    public StudentParticipant(String id, String name, String email, String phone,
                              String collegeName, String studentIdCard) {
        super(id, name, email, phone);
        this.collegeName = collegeName;
        this.studentIdCard = studentIdCard;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. StudentParticipant constructor called (" + collegeName + ").");
    }

    @Override
    public double getDiscountRate(String eventType) {
        if ("Tech Conference".equalsIgnoreCase(eventType) || "Hands-on Workshop".equalsIgnoreCase(eventType)) {
            return 0.25; // 25% academic grant discount
        }
        return 0.10; // 10% student discount on concerts/sports
    }

    @Override
    public String getParticipantType() {
        return "Student";
    }

    public String getCollegeName() { return collegeName; }
    public String getStudentIdCard() { return studentIdCard; }
}
