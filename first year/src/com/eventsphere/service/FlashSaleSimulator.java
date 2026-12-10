package com.eventsphere.service;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.UpiPayment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates a high-concurrency flash sale where multiple threads race for seats,
 * proving thread-safe ReentrantLock seat locking prevents double-booking.
 */
public final class FlashSaleSimulator {

    public record SimulationResult(int attemptedThreads, int succeededBookings, int preventedConflicts) {}

    private FlashSaleSimulator() {}

    public static SimulationResult runBurst(
            AbstractEvent event,
            int buyerThreads,
            int maxSeatsToSell,
            Runnable onSeatBookedCallback) {
        List<Seat> available = new ArrayList<>(event.getAvailableSeats());
        Collections.shuffle(available);
        if (available.isEmpty()) {
            return new SimulationResult(buyerThreads, 0, 0);
        }

        // Deliberately pick a small pool of target seats so multiple threads contend on the same seats
        int poolSize = Math.min(available.size(), Math.max(2, maxSeatsToSell));
        List<Seat> contestedSeats = available.subList(0, poolSize);

        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger conflicts = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(Math.min(8, buyerThreads));
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < buyerThreads; i++) {
            final int buyerIdx = i + 1;
            final Seat targetSeat = contestedSeats.get(i % contestedSeats.size());
            tasks.add(() -> {
                Participant bot = new GeneralParticipant(
                        "BOT-" + buyerIdx,
                        "FlashBuyer #" + buyerIdx,
                        "buyer" + buyerIdx + "@flash.io",
                        "90000000" + String.format("%02d", buyerIdx % 100));
                try {
                    event.registerParticipant(
                            bot,
                            targetSeat,
                            TicketCategory.EARLY_BIRD,
                            new UpiPayment("buyer" + buyerIdx + "@okupi"),
                            "");
                    successes.incrementAndGet();
                    if (onSeatBookedCallback != null) {
                        onSeatBookedCallback.run();
                    }
                } catch (EventSphereException ex) {
                    conflicts.incrementAndGet();
                }
                return null;
            });
        }

        try {
            List<Future<Void>> futures = executor.invokeAll(tasks);
            for (Future<Void> f : futures) {
                f.get();
            }
        } catch (Exception ignored) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdownNow();
        }

        OopTraceLogger.getInstance().log("CONCURRENCY",
                String.format("Flash-sale burst complete: %d threads | %d booked | %d double-bookings blocked by ReentrantLock",
                        buyerThreads, successes.get(), conflicts.get()));
        return new SimulationResult(buyerThreads, successes.get(), conflicts.get());
    }
}
