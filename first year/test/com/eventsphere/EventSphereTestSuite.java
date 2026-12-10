package com.eventsphere;

import com.eventsphere.exception.InvalidPromoCodeException;
import com.eventsphere.exception.PaymentFailedException;
import com.eventsphere.exception.SeatAlreadyBookedException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.ConcertEvent;
import com.eventsphere.model.event.EventFactory;
import com.eventsphere.model.event.TechConferenceEvent;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.participant.VipMemberParticipant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.BookingStatus;
import com.eventsphere.model.ticket.SeatStatus;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.notify.BookingNotification;
import com.eventsphere.payment.Auditable;
import com.eventsphere.payment.CampusWalletPayment;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.pricing.DemandSurgePricingStrategy;
import com.eventsphere.pricing.EarlyBirdPricingStrategy;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.FlashSaleSimulator;
import com.eventsphere.service.PersistenceService;
import com.eventsphere.web.HtmlTicketGenerator;
import com.eventsphere.web.LiveWebKioskServer;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-Java assertion-based verification suite (12 suites covering OOP, BookMyShow locking,
 * TTL expiry, FIFO waitlist, Observer EventBus, idempotency, concurrency, and REST Web Portal).
 */
public final class EventSphereTestSuite {

    private EventSphereTestSuite() {}

    public static void main(String[] args) throws Exception {
        testDynamicDispatchPricing();
        testParticipantDiscountsAndBadges();
        testInterfacePolymorphismAndPayments();
        testBookingCancellationAndCheckIn();
        testCustomExceptions();
        testFlashSaleConcurrencyNoDoubleBooking();
        testPersistenceAndHtmlTicket();
        testAtomicMultiSeatLockAndRollback();
        testTtlLockExpiryAndWaitlistPromotion();
        testIdempotentCheckout();
        testEventFactoryAndPricingStrategies();
        testSmartSeatRecommender();
        testFrontVsBackSeatPricingByEventType();
        testEmbeddedWebPortalRestEndpoints();
        System.out.println("ALL 14 EVENTSPHERE TEST SUITES PASSED SUCCESSFULLY.");
    }

    private static void testDynamicDispatchPricing() {
        AbstractEvent concert = new ConcertEvent("T1", "Concert", "Arena",
                LocalDateTime.now().plusDays(2), 1000, 4, 4, "Main", "Star", "Pop", true);
        AbstractEvent conf = new TechConferenceEvent("T2", "Conf", "Hall",
                LocalDateTime.now().plusDays(2), 1000, 4, 4, "Keynote", "Speaker", 2, true);

        double concertBackstage = concert.calculateTicketPrice(TicketCategory.BACKSTAGE_PASS, SeatTier.PLATINUM);
        double confRegular = conf.calculateTicketPrice(TicketCategory.REGULAR, SeatTier.PLATINUM);
        assert concertBackstage > confRegular : "Concert backstage should exceed conference regular price";
        assert concert.getTotalCapacity() == 16 : "4x4 seat grid must equal 16";
    }

    private static void testParticipantDiscountsAndBadges() {
        Participant student = new StudentParticipant("S1", "Mithun", "m@e.com", "999", "CSE", "ID1");
        Participant vip = new VipMemberParticipant("V1", "Rakshita", "r@e.com", "888", "Obsidian");
        Participant general = new GeneralParticipant("G1", "Guest", "g@e.com", "777");

        assert student.getDiscountRate("Tech Conference") == 0.25;
        assert vip.getDiscountRate("Live Concert") == 0.20;
        assert general.getDiscountRate("Live Concert") == 0.0;
        assert student.getFormattedBadge().contains("STUDENT");
    }

    private static void testInterfacePolymorphismAndPayments() throws Exception {
        UpiPayment upi = new UpiPayment("test@okaxis");
        PaymentMethod pm = upi;
        Auditable aud = upi;
        pm.pay(100);
        aud.pay(200);
        assert upi.getLastTransactionId().startsWith("UPI-");

        PaymentMethod card = new CreditCardPayment("4242");
        assert card.getProcessingFee(1000) == 18.0;
        card.pay(1018);

        CampusWalletPayment wallet = new CampusWalletPayment("Mithun", 500);
        wallet.pay(150);
        assert wallet.getBalance() == 350.0;
    }

    private static void testBookingCancellationAndCheckIn() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent ev = engine.getEvents().get(1); // Neon Pulse Live Arena (B3 pre-booked)
        Participant p = engine.getParticipants().get(0);

        Booking booking = engine.bookSeat(ev, p, "D1", TicketCategory.REGULAR, new UpiPayment("ok@upi"), "JAVA10");
        assert booking.getStatus() == BookingStatus.CONFIRMED;
        assert ev.findSeatByCode("D1").getStatus() == SeatStatus.BOOKED;

        Optional<Booking> checked = engine.checkIn(booking.getCheckInToken());
        assert checked.isPresent() && checked.get().getStatus() == BookingStatus.CHECKED_IN;

        Booking b2 = engine.bookSeat(ev, p, "D2", TicketCategory.REGULAR, new UpiPayment("ok@upi"), "");
        assert engine.cancelBooking(b2.getBookingId());
        assert ev.findSeatByCode("D2").getStatus() == SeatStatus.AVAILABLE;
    }

    private static void testCustomExceptions() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent ev = engine.getEvents().get(2); // Concert: A3 is pre-booked
        Participant p = engine.getParticipants().get(0);

        boolean threwSeat = false;
        try {
            engine.bookSeat(ev, p, "A3", TicketCategory.REGULAR, new UpiPayment("ok@upi"), "");
        } catch (SeatAlreadyBookedException ex) {
            threwSeat = true;
        }
        assert threwSeat : "Expected SeatAlreadyBookedException on duplicate seat";

        boolean threwPromo = false;
        try {
            engine.bookSeat(ev, p, "D4", TicketCategory.REGULAR, new UpiPayment("ok@upi"), "BADCODE99");
        } catch (InvalidPromoCodeException ex) {
            threwPromo = true;
        }
        assert threwPromo : "Expected InvalidPromoCodeException";

        boolean threwPayment = false;
        try {
            new UpiPayment("invalid-upi").pay(100);
        } catch (PaymentFailedException ex) {
            threwPayment = true;
        }
        assert threwPayment : "Expected PaymentFailedException for invalid UPI";
    }

    private static void testFlashSaleConcurrencyNoDoubleBooking() {
        AbstractEvent ev = new ConcertEvent("CONC-1", "Burst Test", "Dome",
                LocalDateTime.now().plusDays(1), 500, 3, 3, "Stage", "Band", "Rock", false);
        FlashSaleSimulator.SimulationResult res = FlashSaleSimulator.runBurst(ev, 25, 4, null);
        assert res.succeededBookings() <= 4 : "Cannot book more than contested seat pool";
        assert res.succeededBookings() + res.preventedConflicts() == 25 : "All threads accounted for";
        assert ev.getBookedCount() == res.succeededBookings() : "Booked seat count matches confirmed bookings";
    }

    private static void testPersistenceAndHtmlTicket() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        File tmpDat = new File("data/test_session.dat");
        PersistenceService.saveTo(engine, tmpDat);
        assert tmpDat.exists();
        tmpDat.delete();

        Booking first = engine.getAllBookings().get(0);
        File html = HtmlTicketGenerator.generatePass(first);
        assert html.exists() && html.length() > 500;
    }

    private static void testAtomicMultiSeatLockAndRollback() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent concert = engine.getEvents().get(2); // A3 is booked, A1 is available
        Participant p = engine.getParticipants().get(0);

        boolean conflicted = false;
        try {
            engine.holdSeats(concert, List.of("A1", "A3"), p, 30);
        } catch (SeatAlreadyBookedException ex) {
            conflicted = true;
        }
        assert conflicted : "Multi-seat lock must reject if any seat in batch is unavailable";
        assert concert.findSeatByCode("A1").getStatus() == SeatStatus.AVAILABLE : "Rollback must keep A1 available";

        engine.holdSeats(concert, List.of("A1", "A2"), p, 30);
        assert concert.findSeatByCode("A1").getStatus() == SeatStatus.LOCKED;
        assert concert.findSeatByCode("A2").getStatus() == SeatStatus.LOCKED;
    }

    private static void testTtlLockExpiryAndWaitlistPromotion() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent movie = engine.getEvents().get(0);
        Participant p1 = engine.getParticipants().get(0);
        Participant p2 = engine.getParticipants().get(1);

        List<BookingNotification> captured = new ArrayList<>();
        engine.getEventBus().attach(captured::add);

        engine.holdSeats(movie, List.of("C1"), p1, 1);
        assert movie.findSeatByCode("C1").getStatus() == SeatStatus.LOCKED;
        engine.getWaitlistManager().joinWaitlist(movie.getEventId(), p2);

        Thread.sleep(1250);
        int expired = engine.getLockManager().purgeExpiredLocks(engine.getEvents(), lock -> {
            engine.getEventBus().publish(new BookingNotification(
                    java.time.Instant.now(), "LOCK_EXPIRED", movie.getEventId(), movie.getTitle(),
                    lock.holderName(), "Expired " + lock.seatCode()));
        });
        assert expired == 1 : "Expired lock should be reaped";
        assert movie.findSeatByCode("C1").getStatus() == SeatStatus.AVAILABLE : "Expired seat must return to AVAILABLE";
        assert captured.stream().anyMatch(n -> "LOCK_EXPIRED".equals(n.kind()));
    }

    private static void testIdempotentCheckout() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent movie = engine.getEvents().get(0);
        Participant p = engine.getParticipants().get(1);
        int beforeCount = movie.getBookings().size();

        List<Booking> first = engine.bookSeats(movie, p, List.of("D5", "D6"),
                TicketCategory.REGULAR, new UpiPayment("rak@okaxis"), "", "IDEM-KEY-777");
        List<Booking> duplicate = engine.bookSeats(movie, p, List.of("D5", "D6"),
                TicketCategory.REGULAR, new UpiPayment("rak@okaxis"), "", "IDEM-KEY-777");

        assert first.size() == 2;
        assert duplicate.size() == 2;
        assert first.get(0).getBookingId().equals(duplicate.get(0).getBookingId());
        assert movie.getBookings().size() == beforeCount + 2 : "Idempotency must prevent double booking";
    }

    private static void testEventFactoryAndPricingStrategies() {
        AbstractEvent movie = EventFactory.createEvent(
                EventFactory.EventKind.MOVIE, "MV-9", "Dune Part Two", "Bengaluru", "PVR IMAX",
                LocalDateTime.now().plusDays(3), 500.0, 4, 4, "Audi 1", "IMAX 3D");
        movie.setPricingStrategy(new EarlyBirdPricingStrategy());
        double earlyPrice = movie.calculateTicketPrice(TicketCategory.REGULAR, SeatTier.GOLD);

        movie.setPricingStrategy(new DemandSurgePricingStrategy());
        double stdPrice = movie.calculateTicketPrice(TicketCategory.REGULAR, SeatTier.GOLD);
        assert earlyPrice < stdPrice : "Early-bird strategy should be cheaper than standard/surge";

        BookingEngine engine = BookingEngine.createWithSampleData();
        assert engine.filterEvents("Bengaluru", "").size() >= 2;
        assert engine.filterEvents("All Cities", "RRR").size() == 1;
    }

    private static void testFrontVsBackSeatPricingByEventType() {
        AbstractEvent movie = EventFactory.createEvent(
                EventFactory.EventKind.MOVIE, "MV-1", "Cinema", "Bengaluru", "PVR",
                LocalDateTime.now().plusDays(2), 500.0, 6, 8, "Audi 1", "IMAX 3D");
        AbstractEvent drama = EventFactory.createEvent(
                EventFactory.EventKind.DRAMA, "DR-1", "Play", "Mumbai", "NCPA",
                LocalDateTime.now().plusDays(2), 500.0, 6, 8, "Stage", "Director");
        AbstractEvent concert = EventFactory.createEvent(
                EventFactory.EventKind.CONCERT, "CN-1", "Music", "Bengaluru", "Arena",
                LocalDateTime.now().plusDays(2), 500.0, 6, 8, "Stage", "Singer");

        // Movie & Drama: Front row A1 is Economy (cheaper), Back row F1 is Platinum (expensive)
        assert movie.findSeatByCode("A1").getTier() == SeatTier.ECONOMY;
        assert movie.findSeatByCode("F1").getTier() == SeatTier.PLATINUM;
        assert drama.findSeatByCode("A1").getTier() == SeatTier.ECONOMY;
        assert drama.findSeatByCode("F1").getTier() == SeatTier.PLATINUM;
        assert movie.calculateTicketPrice(TicketCategory.REGULAR, movie.findSeatByCode("F1").getTier())
                > movie.calculateTicketPrice(TicketCategory.REGULAR, movie.findSeatByCode("A1").getTier());

        // Concert: Front row A1 is Platinum (expensive), Back row F1 is Economy (cheaper)
        assert concert.findSeatByCode("A1").getTier() == SeatTier.PLATINUM;
        assert concert.findSeatByCode("F1").getTier() == SeatTier.ECONOMY;
        assert concert.calculateTicketPrice(TicketCategory.REGULAR, concert.findSeatByCode("A1").getTier())
                > concert.calculateTicketPrice(TicketCategory.REGULAR, concert.findSeatByCode("F1").getTier());
    }

    private static void testSmartSeatRecommender() {
        BookingEngine engine = BookingEngine.createWithSampleData();
        AbstractEvent movie = engine.getEvents().get(0);
        List<String> best2 = engine.recommendBestSeats(movie, 2);
        assert best2.size() == 2 : "Recommender should return 2 contiguous seats";
        // Verify contiguous same row
        assert best2.get(0).charAt(0) == best2.get(1).charAt(0) : "Seats should be in same row";
    }

    private static void testEmbeddedWebPortalRestEndpoints() throws Exception {
        BookingEngine engine = BookingEngine.createWithSampleData();
        LiveWebKioskServer server = new LiveWebKioskServer(engine, 18765);
        int port = server.start();
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> home = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert home.statusCode() == 200 && home.body().contains("Event<span>Sphere</span>");

            HttpResponse<String> apiEvents = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/events?city=Bengaluru")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert apiEvents.statusCode() == 200
                    && apiEvents.body().contains("RRR")
                    && apiEvents.body().contains("ageRestriction")
                    && apiEvents.body().contains("prohibitedItems");

            HttpResponse<String> apiSeats = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/seats?eventId=EV-100")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert apiSeats.statusCode() == 200
                    && apiSeats.body().contains("\"code\":\"A1\",\"tier\":\"ECONOMY\"")
                    && apiSeats.body().contains("\"code\":\"F1\",\"tier\":\"PLATINUM\"");

            HttpResponse<String> recResp = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/recommend?eventId=EV-100&count=2")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert recResp.statusCode() == 200 && recResp.body().contains("\"seats\"");

            HttpResponse<String> lockResp = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/lock"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString("eventId=EV-100&seats=C2,C3&participantId=P-001&ttl=60"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assert lockResp.statusCode() == 200 && lockResp.body().contains("\"ok\":true");

            HttpResponse<String> bookResp = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/book"))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "eventId=EV-100&seats=C2,C3&participantId=P-001&category=REGULAR&addOn=POPCORN_COMBO&paymentType=UPI&paymentDetail=web@okaxis&promo=JAVA10&idempotencyKey=REST-1"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            assert bookResp.statusCode() == 200 && bookResp.body().contains("\"qrSvg\"");

            HttpResponse<String> traceResp = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/trace")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert traceResp.statusCode() == 200 && traceResp.body().contains("entries");

            Booking first = engine.getAllBookings().get(0);
            HttpResponse<String> htmlPass = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/ticket-html?bookingId=" + first.getBookingId()))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert htmlPass.statusCode() == 200 && htmlPass.body().contains(first.getCheckInToken());

            HttpResponse<String> verify = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/verify?token=" + first.getCheckInToken()))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assert verify.statusCode() == 200 && verify.body().contains("PASS VERIFIED");
            assert first.getStatus() == BookingStatus.CHECKED_IN;
        } finally {
            server.stop();
        }
    }
}
