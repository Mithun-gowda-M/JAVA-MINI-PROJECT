package com.eventsphere.service;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.ConcertEvent;
import com.eventsphere.model.event.EventFactory;
import com.eventsphere.model.event.SportsMatchEvent;
import com.eventsphere.model.event.TechConferenceEvent;
import com.eventsphere.model.event.WorkshopEvent;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.participant.VipMemberParticipant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.BookingStatus;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatLock;
import com.eventsphere.model.ticket.SeatStatus;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.notify.BookingNotification;
import com.eventsphere.notify.EmailNotificationObserver;
import com.eventsphere.notify.EventBus;
import com.eventsphere.notify.SmsNotificationObserver;
import com.eventsphere.payment.IdempotencyRegistry;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Central BookMyShow-grade booking coordinator managing events, participants,
 * atomic multi-seat locking with TTL expiry, FIFO waitlists, idempotent payments,
 * Observer EventBus notifications, check-ins, and analytics.
 */
public class BookingEngine implements Serializable {
    private static final long serialVersionUID = 2L;

    private final List<AbstractEvent> events = new ArrayList<>();
    private final List<Participant> participants = new ArrayList<>();
    private final WaitlistManager waitlistManager = new WaitlistManager();
    private final IdempotencyRegistry idempotencyRegistry = new IdempotencyRegistry();

    private transient SeatLockManager lockManager;
    private transient EventBus eventBus;

    public static BookingEngine createWithSampleData() {
        BookingEngine engine = new BookingEngine();
        engine.seedSampleData();
        return engine;
    }

    public SeatLockManager getLockManager() {
        if (lockManager == null) {
            lockManager = new SeatLockManager();
        }
        return lockManager;
    }

    public EventBus getEventBus() {
        if (eventBus == null) {
            eventBus = new EventBus();
            eventBus.attach(new EmailNotificationObserver());
            eventBus.attach(new SmsNotificationObserver());
        }
        return eventBus;
    }

    public WaitlistManager getWaitlistManager() {
        return waitlistManager;
    }

    public IdempotencyRegistry getIdempotencyRegistry() {
        return idempotencyRegistry;
    }

    public void startLockReaper(Runnable onExpiredCallback) {
        getLockManager().startReaper(this::getEvents, expiredLock -> {
            OopTraceLogger.getInstance().log("TTL-REAPER",
                    "Hold expired for seat " + expiredLock.seatCode() + " on " + expiredLock.eventId() + " -> Released.");
            findEventById(expiredLock.eventId()).ifPresent(ev -> {
                getEventBus().publish(new BookingNotification(
                        Instant.now(), "LOCK_EXPIRED", ev.getEventId(), ev.getTitle(),
                        expiredLock.holderName(), "Temporary seat hold on " + expiredLock.seatCode() + " expired."));
                promoteWaitlistIfAvailable(ev, expiredLock.seatCode());
            });
            if (onExpiredCallback != null) {
                onExpiredCallback.run();
            }
        });
    }

    public void stopLockReaper() {
        getLockManager().stopReaper();
    }

    public void seedSampleData() {
        events.clear();
        participants.clear();

        LocalDateTime now = LocalDateTime.now();

        AbstractEvent movie = EventFactory.createEvent(
                EventFactory.EventKind.MOVIE,
                "EV-100", "RRR: Grand IMAX Fan Celebration", "Bengaluru", "PVR INOX Luxe, Orion Mall",
                now.plusDays(2).withHour(19).withMinute(30),
                420.0, 6, 8, "Audi 1 (IMAX)", "IMAX 3D");
        movie.setAgeRestriction("U/A 13+ (Under 13 with Adult)");
        movie.setTimingsNote("Doors Open: 7:00 PM • Show Starts: 7:30 PM • Interval: 15 min • Ends: 10:35 PM");
        movie.setDressCode("Casual / Comfortable • AC Auditorium");
        movie.setCarryItems("Valid Photo ID (Aadhaar/College ID), Digital QR E-Ticket");
        movie.setProhibitedItems("No outside food or water bottles, No camera recording / flash, Keep phones on silent");

        AbstractEvent drama = EventFactory.createEvent(
                EventFactory.EventKind.DRAMA,
                "EV-101", "Mughal-e-Azam: Grand Stage Musical", "Mumbai", "NCPA Jamshed Bhabha Theatre",
                now.plusDays(5).withHour(18).withMinute(30),
                650.0, 6, 8, "Royal Velvet Stage", "Feroz Abbas Khan");
        drama.setAgeRestriction("All Ages (6+ Recommended for Theatre)");
        drama.setTimingsNote("Gates Open: 5:45 PM • Curtain Rises: 6:30 PM • Duration: 2h 30m (1 Intermission)");
        drama.setDressCode("Smart Ethnic / Semi-Formal");
        drama.setCarryItems("E-Ticket QR Pass, Govt/College Photo ID, Light Shawl");
        drama.setProhibitedItems("Late entry restricted during acts, No photography/video, No outside snacks");

        ConcertEvent concert = new ConcertEvent(
                "EV-102", "Arijit & Sufi Soul Live Night", "Palace Grounds Open Arena",
                now.plusDays(10).withHour(19).withMinute(0),
                1100.0, 6, 8, "Main Festive Stage", "Arijit & Ensemble",
                "Bollywood & Sufi Live", true);
        concert.setCity("Bengaluru");
        concert.setAgeRestriction("12+ (Under 16 accompanied by Guardian)");
        concert.setTimingsNote("Entry Gates: 5:30 PM • Opening Act: 6:30 PM • Headliner: 7:30 PM – 10:15 PM");
        concert.setDressCode("Festive Casual • Comfortable Footwear");
        concert.setCarryItems("Original Photo ID, Wristband / QR Pass, Power Bank");
        concert.setProhibitedItems("No backpacks/helmets, No outside bottles/alcohol, No laser pointers or selfie sticks");
        concert.prepareStageProduction();

        TechConferenceEvent conf = new TechConferenceEvent(
                "EV-103", "India Creators & Tech Utsav 2026", "Jio World Convention Centre",
                now.plusDays(6).withHour(9).withMinute(30),
                750.0, 6, 8, "Main Keynote Auditorium", "Founders & Java Architects Panel",
                4, true);
        conf.setCity("Mumbai");
        conf.setAgeRestriction("16+ (Students & Professionals)");
        conf.setTimingsNote("Registration & Kit Pickup: 8:30 AM • Keynote: 9:30 AM – 5:30 PM");
        conf.setDressCode("Smart Casual / College ID Lanyard");
        conf.setCarryItems("College/Work ID Card, Laptop/Charger (Optional), QR Pass");
        conf.setProhibitedItems("No unauthorized flyers/promotions, Badge mandatory in all tracks");
        conf.prepareStageProduction();

        SportsMatchEvent sports = new SportsMatchEvent(
                "EV-104", "Bengaluru vs Delhi T20 Floodlit Derby", "M. Chinnaswamy Stadium",
                now.plusDays(14).withHour(19).withMinute(30),
                850.0, 6, 8, "Bengaluru Royals", "Delhi Titans", true);
        sports.setCity("Delhi NCR");
        sports.setAgeRestriction("All Ages Welcome (Kids above 3 yrs require ticket)");
        sports.setTimingsNote("Stadium Gates: 5:30 PM • Toss: 7:00 PM • First Ball: 7:30 PM");
        sports.setDressCode("Team Jersey / Festive Sports Casual");
        sports.setCarryItems("Valid Photo ID, E-Ticket QR, Sunscreen/Cap");
        sports.setProhibitedItems("No coins, power banks, umbrellas, helmets, water bottles, or flags with sticks");

        WorkshopEvent workshop = new WorkshopEvent(
                "EV-105", "Weekend Pottery, Art & App Design Mela", "Indiranagar Creative Courtyard",
                now.plusDays(4).withHour(10).withMinute(30),
                450.0, 5, 6, "Ananya & Prof. Arvind Rao", "Beginner Friendly", 150.0);
        workshop.setCity("Bengaluru");
        workshop.setAgeRestriction("10+ (Family & Student Friendly)");
        workshop.setTimingsNote("Check-in: 10:00 AM • Hands-on Session: 10:30 AM – 1:30 PM (Materials Included)");
        workshop.setDressCode("Casual Clothes You Can Craft In");
        workshop.setCarryItems("QR E-Ticket, Water Flask (Refill Station Available)");
        workshop.setProhibitedItems("Handle studio tools safely; follow mentor instructions");

        events.add(movie);
        events.add(drama);
        events.add(concert);
        events.add(conf);
        events.add(sports);
        events.add(workshop);

        Participant mithun = new StudentParticipant(
                "P-001", "Mithun Gowda", "mithun@campus.edu", "9876543210",
                "School of Computing", "1FY-CS-042");
        Participant rakshita = new VipMemberParticipant(
                "P-002", "Rakshita S", "rakshita@campus.edu", "9876501234",
                "Obsidian");
        Participant arjun = new GeneralParticipant(
                "P-003", "Arjun Nair", "arjun@mail.com", "9123456780");

        participants.add(mithun);
        participants.add(rakshita);
        participants.add(arjun);

        try {
            bookSeat(movie, mithun, "E4", TicketCategory.REGULAR, new UpiPayment("mithun@okaxis"), "JAVA10");
            bookSeat(drama, rakshita, "F3", TicketCategory.VIP, new UpiPayment("rakshita@okicici"), "");
            bookSeat(concert, mithun, "A3", TicketCategory.REGULAR, new UpiPayment("mithun@okaxis"), "CAMPUS20");
            bookSeat(sports, arjun, "B4", TicketCategory.EARLY_BIRD, new UpiPayment("arjun@upi"), "JAVA10");
            bookSeat(workshop, mithun, "A1", TicketCategory.REGULAR, new UpiPayment("mithun@okaxis"), "");
        } catch (EventSphereException ignored) {
            // Seed bookings are best-effort
        }
    }

    public List<SeatLock> holdSeats(
            AbstractEvent event,
            List<String> seatCodes,
            Participant participant,
            long ttlSeconds) throws EventSphereException {
        if (participant == null) {
            throw new EventSphereException("Participant required to hold seats.");
        }
        return getLockManager().lockSeats(event, seatCodes, participant.getId(), participant.getName(), ttlSeconds);
    }

    public Booking bookSeat(
            AbstractEvent event,
            Participant participant,
            String seatCode,
            TicketCategory category,
            PaymentMethod paymentMethod,
            String promoCode) throws EventSphereException {
        List<Booking> list = bookSeats(event, participant, List.of(seatCode), category, paymentMethod, promoCode, null);
        return list.get(0);
    }

    /**
     * Atomic multi-seat checkout with idempotency protection and Observer notification dispatch.
     */
    public List<Booking> bookSeats(
            AbstractEvent event,
            Participant participant,
            List<String> seatCodes,
            TicketCategory category,
            PaymentMethod paymentMethod,
            String promoCode,
            String idempotencyKey) throws EventSphereException {
        if (event == null) throw new EventSphereException("No event selected.");
        if (participant == null) throw new EventSphereException("No participant selected.");
        if (seatCodes == null || seatCodes.isEmpty()) throw new EventSphereException("Select at least one seat.");

        Optional<List<Booking>> cached = idempotencyRegistry.lookup(idempotencyKey);
        if (cached.isPresent()) {
            OopTraceLogger.getInstance().log("IDEMPOTENCY",
                    "Duplicate checkout prevented for key '" + idempotencyKey + "'; returning original passes.");
            return cached.get();
        }

        ReentrantLock lock = event.getEventLock();
        lock.lock();
        try {
            // Pre-validate all seats atomically before charging
            List<Seat> seats = new ArrayList<>();
            for (String code : seatCodes) {
                Seat s = event.findSeatByCode(code);
                event.validateBookingEligibility(s, participant.getId());
                seats.add(s);
            }

            List<Booking> results = new ArrayList<>();
            for (Seat s : seats) {
                Booking b = event.registerParticipant(participant, s, category, paymentMethod, promoCode);
                getLockManager().clearLockAfterBooking(event.getEventId(), s.getCode());
                results.add(b);
            }

            idempotencyRegistry.record(idempotencyKey, results);
            getEventBus().publish(new BookingNotification(
                    Instant.now(), "BOOKING_CONFIRMED", event.getEventId(), event.getTitle(),
                    participant.getName(),
                    "Confirmed " + seatCodes + " (" + results.size() + " pass(es)) via " + paymentMethod.getMethodName()));
            return results;
        } finally {
            lock.unlock();
        }
    }

    public boolean cancelBooking(String bookingId) throws EventSphereException {
        for (AbstractEvent event : events) {
            if (event.cancelRegistration(bookingId)) {
                event.getBookings().stream()
                        .filter(b -> b.getBookingId().equals(bookingId))
                        .findFirst()
                        .ifPresent(b -> promoteWaitlistIfAvailable(event, b.getSeatCode()));
                return true;
            }
        }
        throw new EventSphereException("Booking ID '" + bookingId + "' not found or already cancelled.");
    }

    private void promoteWaitlistIfAvailable(AbstractEvent event, String freedSeatCode) {
        waitlistManager.pollNext(event.getEventId()).ifPresent(nextPerson -> {
            getEventBus().publish(new BookingNotification(
                    Instant.now(), "WAITLIST_PROMOTED", event.getEventId(), event.getTitle(),
                    nextPerson.getName(),
                    "Seat " + freedSeatCode + " just opened up! Priority window granted to " + nextPerson.getName() + "."));
        });
    }

    public Optional<Booking> checkIn(String tokenOrBookingId) {
        if (tokenOrBookingId == null || tokenOrBookingId.trim().isEmpty()) {
            return Optional.empty();
        }
        String query = tokenOrBookingId.trim();
        for (AbstractEvent event : events) {
            for (Booking booking : event.getBookings()) {
                if (booking.getBookingId().equalsIgnoreCase(query)
                        || booking.getCheckInToken().equalsIgnoreCase(query)) {
                    if (booking.getStatus() == BookingStatus.CONFIRMED) {
                        booking.setStatus(BookingStatus.CHECKED_IN);
                        OopTraceLogger.getInstance().log("CHECK-IN",
                                "Verified pass " + booking.getBookingId() + " (" + booking.getParticipantName() + ")");
                    }
                    return Optional.of(booking);
                }
            }
        }
        return Optional.empty();
    }

    public void addEvent(AbstractEvent event) {
        events.add(event);
    }

    public void addParticipant(Participant participant) {
        participants.add(participant);
    }

    public Optional<AbstractEvent> findEventById(String eventId) {
        return events.stream().filter(e -> e.getEventId().equalsIgnoreCase(eventId)).findFirst();
    }

    public Optional<Participant> findParticipantById(String participantId) {
        return participants.stream().filter(p -> p.getId().equalsIgnoreCase(participantId)).findFirst();
    }

    /**
     * BookMyShow-style smart seat recommender: picks contiguous seats closest to the
     * optimal viewing/acoustic center of the venue, falling back to best scattered seats.
     */
    public List<String> recommendBestSeats(AbstractEvent event, int count) {
        if (event == null || count <= 0) return Collections.emptyList();
        Seat[][] grid = event.getSeatGrid();
        int rows = event.getRows();
        int cols = event.getCols();
        double idealRow = event.hasFrontRowPremium() ? rows * 0.25 : rows * 0.65;
        double idealCol = (cols - 1) / 2.0;

        List<String> bestRun = null;
        double bestScore = Double.MAX_VALUE;

        for (int r = 0; r < rows; r++) {
            for (int startC = 0; startC <= cols - count; startC++) {
                boolean allAvail = true;
                for (int k = 0; k < count; k++) {
                    if (grid[r][startC + k].getStatus() != SeatStatus.AVAILABLE) {
                        allAvail = false;
                        break;
                    }
                }
                if (allAvail) {
                    double runCenter = startC + (count - 1) / 2.0;
                    double score = Math.abs(r - idealRow) * 2.0 + Math.abs(runCenter - idealCol);
                    if (score < bestScore) {
                        bestScore = score;
                        bestRun = new ArrayList<>(count);
                        for (int k = 0; k < count; k++) {
                            bestRun.add(grid[r][startC + k].getCode());
                        }
                    }
                }
            }
        }

        if (bestRun != null) {
            OopTraceLogger.getInstance().log("RECOMMENDER",
                    "Smart seat engine selected contiguous block " + bestRun + " on " + event.getTitle());
            return bestRun;
        }

        List<Seat> available = new ArrayList<>(event.getAvailableSeats());
        available.sort((a, b) -> {
            double sa = Math.abs(a.getRow() - idealRow) * 2.0 + Math.abs(a.getCol() - idealCol);
            double sb = Math.abs(b.getRow() - idealRow) * 2.0 + Math.abs(b.getCol() - idealCol);
            return Double.compare(sa, sb);
        });
        List<String> fallback = new ArrayList<>();
        for (int i = 0; i < Math.min(count, available.size()); i++) {
            fallback.add(available.get(i).getCode());
        }
        return fallback;
    }

    public List<AbstractEvent> filterEvents(String city, String query) {
        List<AbstractEvent> out = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase();
        for (AbstractEvent ev : events) {
            boolean cityOk = city == null || city.isBlank() || "All Cities".equalsIgnoreCase(city)
                    || ev.getCity().equalsIgnoreCase(city);
            boolean queryOk = q.isEmpty()
                    || ev.getTitle().toLowerCase().contains(q)
                    || ev.getEventType().toLowerCase().contains(q)
                    || ev.getVenue().toLowerCase().contains(q);
            if (cityOk && queryOk) {
                out.add(ev);
            }
        }
        return out;
    }

    public List<String> getAvailableCities() {
        Set<String> cities = new LinkedHashSet<>();
        cities.add("All Cities");
        for (AbstractEvent ev : events) {
            cities.add(ev.getCity());
        }
        return new ArrayList<>(cities);
    }

    public List<AbstractEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<Participant> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public List<Booking> getAllBookings() {
        List<Booking> all = new ArrayList<>();
        for (AbstractEvent event : events) {
            all.addAll(event.getBookings());
        }
        return all;
    }

    public double getTotalRevenue() {
        return events.stream().mapToDouble(AbstractEvent::getTotalRevenue).sum();
    }

    public int getTotalActiveBookings() {
        int count = 0;
        for (Booking b : getAllBookings()) {
            if (b.getStatus() != BookingStatus.CANCELLED) {
                count++;
            }
        }
        return count;
    }

    public Map<String, Double> getRevenueByEventType() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (AbstractEvent event : events) {
            map.merge(event.getEventType(), event.getTotalRevenue(), Double::sum);
        }
        return map;
    }
}
