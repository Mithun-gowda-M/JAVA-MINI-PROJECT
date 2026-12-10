package com.eventsphere.notify;

import com.eventsphere.service.OopTraceLogger;

/**
 * Observer dispatching simulated SMS / Push notifications for urgent seat releases.
 */
public class SmsNotificationObserver implements BookingObserver {
    @Override
    public void onNotify(BookingNotification n) {
        if ("WAITLIST_PROMOTED".equals(n.kind()) || "LOCK_EXPIRED".equals(n.kind()) || "BOOKING_CONFIRMED".equals(n.kind())) {
            OopTraceLogger.getInstance().log("SMS-PUSH",
                    "[" + n.kind() + "] " + n.recipientName() + " -> " + n.message());
        }
    }
}
