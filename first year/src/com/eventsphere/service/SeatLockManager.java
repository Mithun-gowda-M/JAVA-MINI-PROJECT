package com.eventsphere.service;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.exception.SeatAlreadyBookedException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatLock;
import com.eventsphere.model.ticket.SeatStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * BookMyShow-inspired Atomic Multi-Seat Lock Manager with TTL auto-expiry reaper.
 * Guarantees all-or-nothing seat holds and automatically releases abandoned carts.
 */
public class SeatLockManager {
    public static final long DEFAULT_TTL_SECONDS = 90L;

    private final ConcurrentHashMap<String, SeatLock> activeLocks = new ConcurrentHashMap<>();
    private ScheduledExecutorService reaperExecutor;

    private static String key(String eventId, String seatCode) {
        return eventId + "::" + seatCode.toUpperCase();
    }

    /**
     * Atomically locks all requested seats or none at all (equivalent to Redis Lua script locking).
     */
    public List<SeatLock> lockSeats(
            AbstractEvent event,
            List<String> seatCodes,
            String holderId,
            String holderName,
            long ttlSeconds) throws EventSphereException {
        if (event == null || seatCodes == null || seatCodes.isEmpty()) {
            throw new EventSphereException("Select at least one seat to hold.");
        }

        ReentrantLock lock = event.getEventLock();
        lock.lock();
        try {
            List<Seat> resolvedSeats = new ArrayList<>();
            for (String code : seatCodes) {
                Seat seat = event.findSeatByCode(code);
                if (seat == null) {
                    throw new EventSphereException("Seat '" + code + "' does not exist in " + event.getTitle());
                }
                purgeIfExpiredSingle(event, seat);
                if (seat.getStatus() == SeatStatus.BOOKED) {
                    throw new SeatAlreadyBookedException(seat.getCode(), event.getTitle());
                }
                if (seat.getStatus() == SeatStatus.LOCKED && !holderId.equals(seat.getBookedByParticipantId())) {
                    throw new SeatAlreadyBookedException(seat.getCode(), event.getTitle());
                }
                resolvedSeats.add(seat);
            }

            Instant now = Instant.now();
            Instant expiresAt = now.plusSeconds(Math.max(1L, ttlSeconds));
            List<SeatLock> created = new ArrayList<>();

            for (Seat seat : resolvedSeats) {
                seat.setStatus(SeatStatus.LOCKED);
                seat.setBookedByParticipantId(holderId);
                String token = "LCK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                SeatLock seatLock = new SeatLock(token, event.getEventId(), seat.getCode(), holderId, holderName, now, expiresAt);
                activeLocks.put(key(event.getEventId(), seat.getCode()), seatLock);
                created.add(seatLock);
            }

            OopTraceLogger.getInstance().log("SEAT-LOCK",
                    holderName + " atomically held " + seatCodes + " on " + event.getTitle() + " (TTL " + ttlSeconds + "s)");
            return created;
        } finally {
            lock.unlock();
        }
    }

    public void clearLockAfterBooking(String eventId, String seatCode) {
        activeLocks.remove(key(eventId, seatCode));
    }

    public boolean releaseLock(AbstractEvent event, String seatCode, String holderId) {
        ReentrantLock lock = event.getEventLock();
        lock.lock();
        try {
            Seat seat = event.findSeatByCode(seatCode);
            String k = key(event.getEventId(), seatCode);
            SeatLock existing = activeLocks.get(k);
            if (seat != null && seat.getStatus() == SeatStatus.LOCKED
                    && (existing == null || holderId == null || holderId.equals(existing.holderId()))) {
                seat.release();
                activeLocks.remove(k);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public Optional<SeatLock> getLock(String eventId, String seatCode) {
        SeatLock sl = activeLocks.get(key(eventId, seatCode));
        if (sl != null && sl.isExpired()) {
            return Optional.empty();
        }
        return Optional.ofNullable(sl);
    }

    public int purgeExpiredLocks(Collection<AbstractEvent> events, Consumer<SeatLock> onExpired) {
        int releasedCount = 0;
        for (Map.Entry<String, SeatLock> entry : activeLocks.entrySet()) {
            SeatLock seatLock = entry.getValue();
            if (!seatLock.isExpired()) {
                continue;
            }
            for (AbstractEvent ev : events) {
                if (ev.getEventId().equals(seatLock.eventId())) {
                    ReentrantLock lock = ev.getEventLock();
                    lock.lock();
                    try {
                        Seat seat = ev.findSeatByCode(seatLock.seatCode());
                        if (seat != null && seat.getStatus() == SeatStatus.LOCKED) {
                            seat.release();
                            releasedCount++;
                        }
                        activeLocks.remove(entry.getKey());
                    } finally {
                        lock.unlock();
                    }
                    if (onExpired != null) {
                        onExpired.accept(seatLock);
                    }
                    break;
                }
            }
        }
        return releasedCount;
    }

    private void purgeIfExpiredSingle(AbstractEvent event, Seat seat) {
        if (seat.getStatus() == SeatStatus.LOCKED) {
            SeatLock sl = activeLocks.get(key(event.getEventId(), seat.getCode()));
            if (sl != null && sl.isExpired()) {
                seat.release();
                activeLocks.remove(key(event.getEventId(), seat.getCode()));
            }
        }
    }

    public synchronized void startReaper(Supplier<Collection<AbstractEvent>> eventsSupplier, Consumer<SeatLock> onExpired) {
        if (reaperExecutor != null && !reaperExecutor.isShutdown()) {
            return;
        }
        reaperExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "EventSphere-TTL-Reaper");
            t.setDaemon(true);
            return t;
        });
        reaperExecutor.scheduleAtFixedRate(() -> {
            try {
                purgeExpiredLocks(eventsSupplier.get(), onExpired);
            } catch (Exception ignored) {}
        }, 1, 1, TimeUnit.SECONDS);
    }

    public synchronized void stopReaper() {
        if (reaperExecutor != null) {
            reaperExecutor.shutdownNow();
            reaperExecutor = null;
        }
    }

    public List<SeatLock> getActiveLocksForEvent(String eventId) {
        List<SeatLock> list = new ArrayList<>();
        for (SeatLock sl : activeLocks.values()) {
            if (sl.eventId().equals(eventId) && !sl.isExpired()) {
                list.add(sl);
            }
        }
        return list;
    }
}
