package com.eventsphere.web;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.EventFactory;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.participant.VipMemberParticipant;
import com.eventsphere.model.ticket.AddOnItem;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatLock;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.CampusWalletPayment;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.FlashSaleSimulator;
import com.eventsphere.service.OopTraceLogger;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pure-JDK embedded HTTP server serving the BookMyShow/PVR-grade EventSphere Web Experience
 * and JSON REST endpoints with zero third-party frameworks.
 */
public class LiveWebKioskServer {
    private final BookingEngine engine;
    private HttpServer server;
    private ExecutorService executor;
    private int port;
    private Runnable onStateChangedCallback;

    public LiveWebKioskServer(BookingEngine engine, int preferredPort) {
        this.engine = engine;
        this.port = preferredPort;
    }

    public void setOnCheckInCallback(Runnable callback) {
        this.onStateChangedCallback = callback;
    }

    public synchronized int start() throws IOException {
        if (server != null) {
            return port;
        }
        IOException lastError = null;
        for (int candidate = port; candidate < port + 15; candidate++) {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", candidate), 0);
                port = candidate;
                break;
            } catch (IOException ex) {
                lastError = ex;
            }
        }
        if (server == null) {
            throw lastError != null ? lastError : new IOException("Unable to bind HTTP port.");
        }

        server.createContext("/", this::handleHome);
        server.createContext("/verify", this::handleVerify);
        server.createContext("/api/events/create", this::handleApiCreateEvent);
        server.createContext("/api/events", this::handleApiEvents);
        server.createContext("/api/participants/create", this::handleApiCreateParticipant);
        server.createContext("/api/seats", this::handleApiSeats);
        server.createContext("/api/recommend", this::handleApiRecommend);
        server.createContext("/api/lock", this::handleApiLock);
        server.createContext("/api/book", this::handleApiBook);
        server.createContext("/api/cancel", this::handleApiCancel);
        server.createContext("/api/waitlist", this::handleApiWaitlist);
        server.createContext("/api/flash-sale", this::handleApiFlashSale);
        server.createContext("/api/trace", this::handleApiTrace);
        server.createContext("/api/bookings", this::handleApiBookings);
        server.createContext("/api/ticket-html", this::handleApiTicketHtml);

        executor = Executors.newFixedThreadPool(8);
        server.setExecutor(executor);
        server.start();
        OopTraceLogger.getInstance().log("WEB-PORTAL",
                "BookMyShow-grade Web Experience live at http://127.0.0.1:" + port);
        return port;
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
            OopTraceLogger.getInstance().log("WEB-PORTAL", "Web server stopped.");
        }
    }

    public boolean isRunning() {
        return server != null;
    }

    public int getPort() {
        return port;
    }

    private void notifyChange() {
        if (onStateChangedCallback != null) {
            onStateChangedCallback.run();
        }
    }

    private void handleHome(HttpExchange exchange) throws IOException {
        sendHtml(exchange, 200, WebPortalAssets.buildIndexHtml());
    }

    private void handleApiEvents(HttpExchange ex) throws IOException {
        Map<String, String> params = parseQuery(ex.getRequestURI().getRawQuery());
        String city = params.getOrDefault("city", "All Cities");
        String q = params.getOrDefault("q", "");
        List<AbstractEvent> list = engine.filterEvents(city, q);

        StringBuilder sb = new StringBuilder();
        sb.append("{\"totalRevenue\":").append(String.format("%.2f", engine.getTotalRevenue()))
          .append(",\"activeBookings\":").append(engine.getTotalActiveBookings())
          .append(",\"cities\":[");
        List<String> cities = engine.getAvailableCities();
        for (int i = 0; i < cities.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(jsonEsc(cities.get(i))).append("\"");
        }
        sb.append("],\"participants\":[");
        List<Participant> parts = engine.getParticipants();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(",");
            Participant p = parts.get(i);
            sb.append("{\"id\":\"").append(jsonEsc(p.getId()))
              .append("\",\"name\":\"").append(jsonEsc(p.getName()))
              .append("\",\"type\":\"").append(jsonEsc(p.getParticipantType())).append("\"}");
        }
        sb.append("],\"events\":[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            AbstractEvent ev = list.get(i);
            sb.append("{")
              .append("\"id\":\"").append(jsonEsc(ev.getEventId())).append("\",")
              .append("\"title\":\"").append(jsonEsc(ev.getTitle())).append("\",")
              .append("\"type\":\"").append(jsonEsc(ev.getEventType())).append("\",")
              .append("\"city\":\"").append(jsonEsc(ev.getCity())).append("\",")
              .append("\"venue\":\"").append(jsonEsc(ev.getVenue())).append("\",")
              .append("\"date\":\"").append(jsonEsc(ev.getFormattedDate())).append("\",")
              .append("\"summary\":\"").append(jsonEsc(ev.getHighlightSummary())).append("\",")
              .append("\"frontRowPremium\":").append(ev.hasFrontRowPremium()).append(",")
              .append("\"ageRestriction\":\"").append(jsonEsc(ev.getAgeRestriction())).append("\",")
              .append("\"timingsNote\":\"").append(jsonEsc(ev.getTimingsNote())).append("\",")
              .append("\"dressCode\":\"").append(jsonEsc(ev.getDressCode())).append("\",")
              .append("\"carryItems\":\"").append(jsonEsc(ev.getCarryItems())).append("\",")
              .append("\"prohibitedItems\":\"").append(jsonEsc(ev.getProhibitedItems())).append("\",")
              .append("\"poster\":\"").append(jsonEsc(WebPosterRenderer.getPosterSvgDataUri(ev.getEventType(), ev.getTitle()))).append("\",")
              .append("\"basePrice\":").append(String.format("%.2f", ev.getBasePrice())).append(",")
              .append("\"booked\":").append(ev.getBookedCount()).append(",")
              .append("\"capacity\":").append(ev.getTotalCapacity()).append(",")
              .append("\"waitlist\":").append(engine.getWaitlistManager().getWaitlistCount(ev.getEventId()))
              .append("}");
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    private void handleApiCreateEvent(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            EventFactory.EventKind kind = EventFactory.EventKind.valueOf(form.getOrDefault("kind", "CONCERT"));
            String title = form.getOrDefault("title", "Live Show");
            String city = form.getOrDefault("city", "Bengaluru");
            String venue = form.getOrDefault("venue", "Main Arena");
            double price = Double.parseDouble(form.getOrDefault("price", "750"));
            String d1 = form.getOrDefault("d1", "Main Stage");
            String d2 = form.getOrDefault("d2", "Headliner");
            String id = "EV-" + (100 + engine.getEvents().size());

            AbstractEvent created = EventFactory.createEvent(
                    kind, id, title, city, venue, LocalDateTime.now().plusDays(7), price, 6, 8, d1, d2);
            engine.addEvent(created);
            notifyChange();
            sendJson(ex, 200, "{\"ok\":true,\"id\":\"" + jsonEsc(id) + "\",\"title\":\"" + jsonEsc(title) + "\"}");
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiCreateParticipant(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            String type = form.getOrDefault("type", "GENERAL");
            String name = form.getOrDefault("name", "Guest");
            String email = form.getOrDefault("email", "guest@campus.edu");
            String extra = form.getOrDefault("extra", "CSE");
            String id = "P-" + String.format("%03d", engine.getParticipants().size() + 1);
            Participant p = switch (type) {
                case "STUDENT" -> new StudentParticipant(id, name, email, "9876543210", extra, "ID-" + id);
                case "VIP" -> new VipMemberParticipant(id, name, email, "9876543210", extra);
                default -> new GeneralParticipant(id, name, email, "9876543210");
            };
            engine.addParticipant(p);
            notifyChange();
            sendJson(ex, 200, "{\"ok\":true,\"id\":\"" + jsonEsc(id) + "\",\"name\":\"" + jsonEsc(name) + "\"}");
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiSeats(HttpExchange ex) throws IOException {
        Map<String, String> params = parseQuery(ex.getRequestURI().getRawQuery());
        String eventId = params.getOrDefault("eventId", "");
        Optional<AbstractEvent> opt = engine.findEventById(eventId);
        if (opt.isEmpty()) {
            sendJson(ex, 404, "{\"error\":\"Event not found\"}");
            return;
        }
        AbstractEvent ev = opt.get();
        StringBuilder sb = new StringBuilder();
        sb.append("{\"eventId\":\"").append(jsonEsc(ev.getEventId())).append("\",")
          .append("\"title\":\"").append(jsonEsc(ev.getTitle())).append("\",")
          .append("\"rows\":").append(ev.getRows()).append(",\"cols\":").append(ev.getCols()).append(",\"seats\":[");
        boolean first = true;
        for (Seat[] row : ev.getSeatGrid()) {
            for (Seat s : row) {
                if (!first) sb.append(",");
                first = false;
                Optional<SeatLock> lock = engine.getLockManager().getLock(ev.getEventId(), s.getCode());
                long ttl = lock.map(SeatLock::remainingSeconds).orElse(0L);
                double price = ev.calculateTicketPrice(TicketCategory.REGULAR, s.getTier());
                sb.append("{")
                  .append("\"code\":\"").append(s.getCode()).append("\",")
                  .append("\"tier\":\"").append(s.getTier().name()).append("\",")
                  .append("\"status\":\"").append(s.getStatus().name()).append("\",")
                  .append("\"price\":").append(String.format("%.2f", price)).append(",")
                  .append("\"ttl\":").append(ttl)
                  .append("}");
            }
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    private void handleApiRecommend(HttpExchange ex) throws IOException {
        Map<String, String> params = parseQuery(ex.getRequestURI().getRawQuery());
        Optional<AbstractEvent> opt = engine.findEventById(params.getOrDefault("eventId", ""));
        if (opt.isEmpty()) {
            sendJson(ex, 404, "{\"seats\":[]}");
            return;
        }
        int count = Integer.parseInt(params.getOrDefault("count", "2"));
        List<String> best = engine.recommendBestSeats(opt.get(), count);
        StringBuilder sb = new StringBuilder("{\"seats\":[");
        for (int i = 0; i < best.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(jsonEsc(best.get(i))).append("\"");
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    private void handleApiLock(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            AbstractEvent ev = engine.findEventById(form.get("eventId"))
                    .orElseThrow(() -> new EventSphereException("Event not found."));
            Participant p = resolveParticipant(form.get("participantId"));
            List<String> seats = splitCsv(form.get("seats"));
            long ttl = Long.parseLong(form.getOrDefault("ttl", "90"));
            List<SeatLock> locks = engine.holdSeats(ev, seats, p, ttl);
            notifyChange();
            sendJson(ex, 200, "{\"ok\":true,\"lockedCount\":" + locks.size() + ",\"ttl\":" + ttl + "}");
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiBook(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            AbstractEvent ev = engine.findEventById(form.get("eventId"))
                    .orElseThrow(() -> new EventSphereException("Event not found."));
            Participant p = resolveParticipant(form.get("participantId"));
            List<String> seats = splitCsv(form.get("seats"));
            TicketCategory cat = TicketCategory.valueOf(form.getOrDefault("category", "REGULAR"));
            AddOnItem addOn = AddOnItem.valueOf(form.getOrDefault("addOn", "NONE"));
            String pmType = form.getOrDefault("paymentType", "UPI");
            String detail = form.getOrDefault("paymentDetail", "web@okaxis");
            PaymentMethod pm = switch (pmType) {
                case "CARD" -> new CreditCardPayment(detail.isBlank() ? "4242" : detail);
                case "WALLET" -> new CampusWalletPayment(p.getName(), 8000.0);
                default -> new UpiPayment(detail.isBlank() ? "web@okaxis" : detail);
            };
            String promo = form.getOrDefault("promo", "");
            String idemKey = form.getOrDefault("idempotencyKey", "");

            List<Booking> bookings = engine.bookSeats(ev, p, seats, cat, pm, promo, idemKey);
            if (addOn != AddOnItem.NONE && addOn.getPrice() > 0) {
                pm.pay(addOn.getPrice());
                OopTraceLogger.getInstance().log("ADD-ON",
                        "Added " + addOn.getLabel() + " (₹" + addOn.getPrice() + ") for " + p.getName());
            }
            notifyChange();

            StringBuilder sb = new StringBuilder("{\"ok\":true,\"bookings\":[");
            for (int i = 0; i < bookings.size(); i++) {
                if (i > 0) sb.append(",");
                Booking b = bookings.get(i);
                String qrSvg = HtmlTicketGenerator.buildDeterministicQrSvg(b.getBookingId() + "|" + b.getCheckInToken());
                sb.append("{")
                  .append("\"id\":\"").append(jsonEsc(b.getBookingId())).append("\",")
                  .append("\"seat\":\"").append(jsonEsc(b.getSeatCode())).append("\",")
                  .append("\"token\":\"").append(jsonEsc(b.getCheckInToken())).append("\",")
                  .append("\"eventTitle\":\"").append(jsonEsc(b.getEventTitle())).append("\",")
                  .append("\"eventType\":\"").append(jsonEsc(b.getEventType())).append("\",")
                  .append("\"venue\":\"").append(jsonEsc(b.getVenue())).append("\",")
                  .append("\"attendee\":\"").append(jsonEsc(b.getParticipantName())).append("\",")
                  .append("\"qrSvg\":\"").append(jsonEsc(qrSvg)).append("\",")
                  .append("\"amount\":").append(String.format("%.2f", b.getFinalAmount() + (i == 0 ? addOn.getPrice() : 0.0)))
                  .append("}");
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiCancel(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            engine.cancelBooking(form.get("bookingId"));
            notifyChange();
            sendJson(ex, 200, "{\"ok\":true}");
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiWaitlist(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            AbstractEvent ev = engine.findEventById(form.get("eventId"))
                    .orElseThrow(() -> new EventSphereException("Event not found."));
            Participant p = resolveParticipant(form.get("participantId"));
            int pos = engine.getWaitlistManager().joinWaitlist(ev.getEventId(), p);
            notifyChange();
            sendJson(ex, 200, "{\"ok\":true,\"position\":" + pos + "}");
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiFlashSale(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"error\":\"POST required\"}");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        try {
            AbstractEvent ev = engine.findEventById(form.get("eventId"))
                    .orElse(engine.getEvents().get(0));
            FlashSaleSimulator.SimulationResult res = FlashSaleSimulator.runBurst(ev, 25, 5, this::notifyChange);
            notifyChange();
            sendJson(ex, 200, String.format("{\"ok\":true,\"threads\":%d,\"booked\":%d,\"blocked\":%d}",
                    res.attemptedThreads(), res.succeededBookings(), res.preventedConflicts()));
        } catch (Exception err) {
            sendJson(ex, 400, "{\"ok\":false,\"error\":\"" + jsonEsc(err.getMessage()) + "\"}");
        }
    }

    private void handleApiTrace(HttpExchange ex) throws IOException {
        List<String> entries = OopTraceLogger.getInstance().getEntries();
        int start = Math.max(0, entries.size() - 60);
        StringBuilder sb = new StringBuilder("{\"entries\":[");
        for (int i = start; i < entries.size(); i++) {
            if (i > start) sb.append(",");
            sb.append("\"").append(jsonEsc(entries.get(i))).append("\"");
        }
        sb.append("]}");
        sendJson(ex, 200, sb.toString());
    }

    private void handleApiBookings(HttpExchange ex) throws IOException {
        List<Booking> all = engine.getAllBookings();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < all.size(); i++) {
            if (i > 0) sb.append(",");
            Booking b = all.get(i);
            sb.append("{")
              .append("\"bookingId\":\"").append(jsonEsc(b.getBookingId())).append("\",")
              .append("\"token\":\"").append(jsonEsc(b.getCheckInToken())).append("\",")
              .append("\"event\":\"").append(jsonEsc(b.getEventTitle())).append("\",")
              .append("\"seat\":\"").append(jsonEsc(b.getSeatCode())).append("\",")
              .append("\"attendee\":\"").append(jsonEsc(b.getParticipantName())).append("\",")
              .append("\"amount\":").append(String.format("%.2f", b.getFinalAmount())).append(",")
              .append("\"status\":\"").append(b.getStatus().name()).append("\"")
              .append("}");
        }
        sb.append("]");
        sendJson(ex, 200, sb.toString());
    }

    private void handleApiTicketHtml(HttpExchange ex) throws IOException {
        Map<String, String> params = parseQuery(ex.getRequestURI().getRawQuery());
        String id = params.getOrDefault("bookingId", "");
        Optional<Booking> match = engine.getAllBookings().stream()
                .filter(b -> b.getBookingId().equalsIgnoreCase(id))
                .findFirst();
        if (match.isEmpty()) {
            sendHtml(ex, 404, "<h3>Ticket not found</h3>");
            return;
        }
        java.io.File file = HtmlTicketGenerator.generatePass(match.get());
        String html = java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
        sendHtml(ex, 200, html);
    }

    private void handleVerify(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
        String token = params.getOrDefault("token", "");
        Optional<Booking> match = engine.checkIn(token);
        if (match.isPresent()) {
            notifyChange();
        }
        String resultBlock = match.map(b -> """
                <h2 style="color:#34d399;">PASS VERIFIED &amp; CHECKED IN</h2>
                <p><strong>Attendee:</strong> %s (%s)</p>
                <p><strong>Event:</strong> %s</p>
                <p><strong>Seat:</strong> %s (%s)</p>
                <p><strong>Status:</strong> %s</p>
                """.formatted(esc(b.getParticipantName()), esc(b.getParticipantType()),
                esc(b.getEventTitle()), esc(b.getSeatCode()), esc(b.getTicketCategory().getDisplayName()), b.getStatus()))
                .orElse("<h2 style=\"color:#f87171;\">INVALID PASS</h2><p>No booking matched '" + esc(token) + "'.</p>");

        String html = """
                <!DOCTYPE html><html><head><meta charset="UTF-8"><title>Gate Verification</title>
                <style>body{font-family:'Segoe UI',sans-serif;background:#090b11;color:#e2e8f0;padding:40px;}
                .box{max-width:520px;margin:auto;background:#121624;border:1px solid #334155;border-radius:16px;padding:28px;}
                a{color:#f84464;}</style></head>
                <body><div class="box">%s<p><a href="/">Back to EventSphere Web Portal</a></p></div></body></html>
                """.formatted(resultBlock);
        sendHtml(exchange, 200, html);
    }

    private Participant resolveParticipant(String id) throws EventSphereException {
        return engine.findParticipantById(id)
                .orElseThrow(() -> new EventSphereException("Participant not found: " + id));
    }

    private static List<String> splitCsv(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        List<String> out = new ArrayList<>();
        for (String part : Arrays.asList(raw.split(","))) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) out.add(trimmed);
        }
        return out;
    }

    private static Map<String, String> parseFormBody(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) return map;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private void sendHtml(HttpExchange exchange, int code, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String jsonEsc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
