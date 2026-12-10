package com.eventsphere.model.event;

import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Interactive hands-on workshop event with lab materials fee.
 */
public class WorkshopEvent extends AbstractEvent {
    private static final long serialVersionUID = 1L;

    private final String instructorName;
    private final String skillLevel;
    private final double labMaterialFee;

    public WorkshopEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String instructorName,
            String skillLevel,
            double labMaterialFee) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols);
        this.instructorName = instructorName;
        this.skillLevel = skillLevel;
        this.labMaterialFee = labMaterialFee;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. WorkshopEvent constructor called (Instructor: " + instructorName + ").");
    }

    @Override
    public double calculateTicketPrice(TicketCategory category, SeatTier tier) {
        double total = (basePrice * category.getPriceMultiplier() * tier.getZoneMultiplier()) + labMaterialFee;
        return Math.round(total * 100.0) / 100.0;
    }

    @Override
    public String getEventType() {
        return "Hands-on Workshop";
    }

    @Override
    public String getHighlightSummary() {
        return "Mentor: " + instructorName + " • Level: " + skillLevel + " • Lab Kit: ₹" + (int) labMaterialFee;
    }

    public String getInstructorName() { return instructorName; }
    public String getSkillLevel() { return skillLevel; }
    public double getLabMaterialFee() { return labMaterialFee; }
}
