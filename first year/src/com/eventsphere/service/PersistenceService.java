package com.eventsphere.service;

import com.eventsphere.model.ticket.Booking;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Handles pure-Java serialization and CSV report export for EventSphere state.
 */
public final class PersistenceService {
    private static final String DEFAULT_DATA_PATH = "data/eventsphere.dat";
    private static final String DEFAULT_CSV_PATH = "data/bookings_report.csv";

    private PersistenceService() {}

    public static void save(BookingEngine engine) throws IOException {
        saveTo(engine, new File(DEFAULT_DATA_PATH));
    }

    public static void saveTo(BookingEngine engine, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(target))) {
            oos.writeObject(engine);
        }
        exportCsv(engine.getAllBookings(), new File(DEFAULT_CSV_PATH));
        OopTraceLogger.getInstance().log("STORAGE", "State saved to " + target.getPath() + " & CSV exported.");
    }

    public static BookingEngine loadOrCreateSample() {
        File file = new File(DEFAULT_DATA_PATH);
        if (!file.exists()) {
            return BookingEngine.createWithSampleData();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof BookingEngine engine) {
                OopTraceLogger.getInstance().log("STORAGE", "Restored saved session from " + file.getPath());
                return engine;
            }
        } catch (Exception ex) {
            OopTraceLogger.getInstance().log("STORAGE",
                    "Could not read saved data (" + ex.getMessage() + "); loading fresh sample catalog.");
        }
        return BookingEngine.createWithSampleData();
    }

    public static void exportCsv(List<Booking> bookings, File csvFile) throws IOException {
        File parent = csvFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile, StandardCharsets.UTF_8))) {
            writer.write("BookingID,EventTitle,EventType,Participant,Seat,Category,FinalAmount,PaymentMethod,Status,CheckInToken");
            writer.newLine();
            for (Booking b : bookings) {
                writer.write(String.format("%s,\"%s\",\"%s\",\"%s\",%s,%s,%.2f,\"%s\",%s,%s",
                        b.getBookingId(),
                        b.getEventTitle().replace("\"", "'"),
                        b.getEventType(),
                        b.getParticipantName().replace("\"", "'"),
                        b.getSeatCode(),
                        b.getTicketCategory().getDisplayName(),
                        b.getFinalAmount(),
                        b.getPaymentMethodName().replace("\"", "'"),
                        b.getStatus(),
                        b.getCheckInToken()));
                writer.newLine();
            }
        }
    }
}
