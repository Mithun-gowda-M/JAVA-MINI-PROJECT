package com.eventsphere.service;

import com.eventsphere.model.participant.Participant;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Thread-safe FIFO Waitlist Manager per event using ConcurrentLinkedQueue.
 * When a seat is cancelled or a temporary lock expires, the next queued attendee is notified.
 */
public class WaitlistManager implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ConcurrentHashMap<String, ConcurrentLinkedQueue<Participant>> queues = new ConcurrentHashMap<>();

    public int joinWaitlist(String eventId, Participant participant) {
        ConcurrentLinkedQueue<Participant> queue = queues.computeIfAbsent(eventId, k -> new ConcurrentLinkedQueue<>());
        boolean alreadyQueued = queue.stream().anyMatch(p -> p.getId().equalsIgnoreCase(participant.getId()));
        if (!alreadyQueued) {
            queue.offer(participant);
            OopTraceLogger.getInstance().log("WAITLIST",
                    participant.getName() + " joined FIFO waitlist for " + eventId + " (Position #" + queue.size() + ")");
        }
        return queue.size();
    }

    public Optional<Participant> pollNext(String eventId) {
        ConcurrentLinkedQueue<Participant> queue = queues.get(eventId);
        if (queue == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(queue.poll());
    }

    public List<Participant> getWaitlist(String eventId) {
        ConcurrentLinkedQueue<Participant> queue = queues.get(eventId);
        if (queue == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(queue);
    }

    public int getWaitlistCount(String eventId) {
        ConcurrentLinkedQueue<Participant> queue = queues.get(eventId);
        return queue == null ? 0 : queue.size();
    }
}
