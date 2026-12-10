package com.eventsphere.model.event;

import com.eventsphere.service.OopTraceLogger;
import java.time.LocalDateTime;

/**
 * Intermediate abstract event class representing staged live productions.
 * Mirrors SmartAppliance -> Appliance multi-level abstraction.
 */
public abstract class LivePerformanceEvent extends AbstractEvent {
    private static final long serialVersionUID = 1L;

    protected final String stageName;
    protected final String headliner;
    protected boolean stageReady;

    protected LivePerformanceEvent(
            String eventId,
            String title,
            String venue,
            LocalDateTime dateTime,
            double basePrice,
            int rows,
            int cols,
            String stageName,
            String headliner) {
        super(eventId, title, venue, dateTime, basePrice, rows, cols);
        this.stageName = stageName;
        this.headliner = headliner;
        this.stageReady = false;
        OopTraceLogger.getInstance().log("CONSTRUCTOR",
                "2. LivePerformanceEvent constructor called (Stage: " + stageName + ").");
    }

    public void prepareStageProduction() {
        this.stageReady = true;
        OopTraceLogger.getInstance().log("STAGE",
                title + " stage '" + stageName + "' AV & lighting rig calibrated for " + headliner + ".");
    }

    public String getStageName() { return stageName; }
    public String getHeadliner() { return headliner; }
    public boolean isStageReady() { return stageReady; }
}
