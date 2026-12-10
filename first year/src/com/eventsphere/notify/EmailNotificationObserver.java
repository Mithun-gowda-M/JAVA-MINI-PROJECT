package com.eventsphere.notify;

import com.eventsphere.service.OopTraceLogger;

/**
 * Observer dispatching simulated email notifications on bookings and waitlist updates.
 */
public class EmailNotificationObserver implements BookingObserver {
    @Override
    public void onNotify(BookingNotification n) {
        OopTraceLogger.getInstance().log("EMAIL",
                "To [" + n.recipientName() + "] (" + n.eventTitle() + "): " + n.message());
    }
}
