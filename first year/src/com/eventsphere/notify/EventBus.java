package com.eventsphere.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe Observer publisher (EventBus) decoupling domain actions from notifications.
 */
public class EventBus {
    private final List<BookingObserver> observers = new CopyOnWriteArrayList<>();
    private final List<BookingNotification> history = new CopyOnWriteArrayList<>();

    public void attach(BookingObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(BookingObserver observer) {
        observers.remove(observer);
    }

    public void publish(BookingNotification notification) {
        history.add(notification);
        if (history.size() > 200) {
            history.remove(0);
        }
        for (BookingObserver observer : observers) {
            observer.onNotify(notification);
        }
    }

    public List<BookingNotification> getRecentNotifications() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }
}
