package com.eventsphere.cli;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatStatus;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.CampusWalletPayment;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.FlashSaleSimulator;
import com.eventsphere.service.OopTraceLogger;
import com.eventsphere.service.PersistenceService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interactive terminal mode for EventSphere (--cli).
 */
public class ConsoleRunner {
    private final BookingEngine engine;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleRunner(BookingEngine engine) {
        this.engine = engine;
    }

    public void start() {
        OopTraceLogger.getInstance().setMirrorToStdout(true);
        System.out.println("\n=== EVENTSPHERE CONSOLE MODE ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> listEvents();
                case "2" -> bookTicketInteractive();
                case "3" -> verifyCheckInInteractive();
                case "4" -> cancelBookingInteractive();
                case "5" -> runFlashSaleInteractive();
                case "6" -> new OopShowcaseRunner().run();
                case "7" -> {
                    try {
                        PersistenceService.save(engine);
                    } catch (Exception ex) {
                        System.out.println("Save error: " + ex.getMessage());
                    }
                }
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n[1] List Events & Seat Map  [2] Book Ticket  [3] Gate Check-In");
        System.out.println("[4] Cancel Booking          [5] Flash-Sale Concurrency Burst");
        System.out.println("[6] Run OOP Showcase        [7] Save & Export CSV   [0] Exit");
        System.out.print("Select > ");
    }

    private void listEvents() {
        List<AbstractEvent> events = engine.getEvents();
        for (int i = 0; i < events.size(); i++) {
            AbstractEvent ev = events.get(i);
            System.out.printf("%d) %s | %s | Booked: %d/%d | Base: ₹%.2f%n",
                    i + 1, ev.getTitle(), ev.getEventType(),
                    ev.getBookedCount(), ev.getTotalCapacity(), ev.getBasePrice());
        }
        System.out.print("Enter event # to inspect seat map (or Enter to skip): ");
        String line = scanner.nextLine().trim();
        if (!line.isEmpty()) {
            try {
                int idx = Integer.parseInt(line) - 1;
                if (idx >= 0 && idx < events.size()) {
                    printAsciiSeatMap(events.get(idx));
                }
            } catch (NumberFormatException ignored) {}
        }
    }

    private void printAsciiSeatMap(AbstractEvent ev) {
        System.out.println("--- STAGE (" + ev.getVenue() + ") ---");
        for (Seat[] row : ev.getSeatGrid()) {
            for (Seat s : row) {
                String mark = s.getStatus() == SeatStatus.BOOKED ? "[XX]" : "[" + s.getCode() + "]";
                System.out.print(mark + " ");
            }
            System.out.println();
        }
    }

    private void bookTicketInteractive() {
        List<AbstractEvent> events = engine.getEvents();
        for (int i = 0; i < events.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, events.get(i).getTitle());
        }
        System.out.print("Event #: ");
        int evIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        AbstractEvent ev = events.get(evIdx);
        printAsciiSeatMap(ev);

        System.out.print("Seat code (e.g. A1): ");
        String seatCode = scanner.nextLine().trim();

        List<Participant> parts = engine.getParticipants();
        for (int i = 0; i < parts.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, parts.get(i));
        }
        System.out.print("Participant #: ");
        Participant p = parts.get(Integer.parseInt(scanner.nextLine().trim()) - 1);

        System.out.print("Payment (1=UPI, 2=Card, 3=Wallet): ");
        String pmChoice = scanner.nextLine().trim();
        PaymentMethod pm = switch (pmChoice) {
            case "2" -> new CreditCardPayment("4242");
            case "3" -> new CampusWalletPayment(p.getName(), 5000.0);
            default -> new UpiPayment("user@okaxis");
        };

        System.out.print("Promo code (optional): ");
        String promo = scanner.nextLine().trim();

        try {
            Booking b = engine.bookSeat(ev, p, seatCode, TicketCategory.REGULAR, pm, promo);
            System.out.println("CONFIRMED: " + b + " | Gate Token: " + b.getCheckInToken());
        } catch (EventSphereException ex) {
            System.out.println("Booking Error: " + ex.getMessage());
        }
    }

    private void verifyCheckInInteractive() {
        System.out.print("Enter Booking ID or Gate Token: ");
        Optional<Booking> match = engine.checkIn(scanner.nextLine().trim());
        System.out.println(match.map(b -> "VERIFIED: " + b).orElse("Not found."));
    }

    private void cancelBookingInteractive() {
        System.out.print("Enter Booking ID to cancel: ");
        try {
            engine.cancelBooking(scanner.nextLine().trim());
            System.out.println("Booking cancelled and seat released.");
        } catch (EventSphereException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void runFlashSaleInteractive() {
        AbstractEvent target = engine.getEvents().get(0);
        FlashSaleSimulator.SimulationResult res = FlashSaleSimulator.runBurst(target, 20, 5, null);
        System.out.printf("Flash-Sale Result -> Threads: %d | Booked: %d | Blocked Conflicts: %d%n",
                res.attemptedThreads(), res.succeededBookings(), res.preventedConflicts());
    }
}
