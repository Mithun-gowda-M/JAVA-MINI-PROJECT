package com.eventsphere.ui;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.ui.theme.ModernComponents;
import com.eventsphere.ui.theme.ThemePalette;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Combined Bookings Ledger, Gate Check-In Scanner, and Java2D Live Analytics Charts.
 */
public class AnalyticsPanel extends JPanel {
    private final BookingEngine engine;
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Booking ID", "Event", "Attendee", "Seat", "Category", "Paid (₹)", "Gate Token", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable bookingsTable = new JTable(tableModel);
    private final JTextField checkInField = ModernComponents.createTextField("Enter Booking ID (EVT-...) or Gate Token (CHK-...)");
    private final JLabel checkInResultLbl = new JLabel("Ready to verify passes.");
    private final ChartCanvas chartCanvas = new ChartCanvas();

    public AnalyticsPanel(BookingEngine engine, Runnable onDataChanged) {
        this.engine = engine;
        this.onDataChanged = onDataChanged;
        setOpaque(false);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildChartsCard(), BorderLayout.NORTH);
        add(buildLedgerCard(), BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buildChartsCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(10, 10));
        card.setPreferredSize(new Dimension(0, 235));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("Live Revenue & Venue Occupancy Analytics (Java2D)");
        title.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(15f));
        title.setForeground(ThemePalette.TEXT_PRIMARY);

        card.add(title, BorderLayout.NORTH);
        card.add(chartCanvas, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLedgerCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topBar = new JPanel(new BorderLayout(12, 6));
        topBar.setOpaque(false);

        JPanel scanner = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        scanner.setOpaque(false);
        checkInField.setPreferredSize(new Dimension(250, 32));
        JButton verifyBtn = ModernComponents.createButton("Verify & Check-In", ThemePalette.ACCENT_SKY, ThemePalette.BG_CANVAS);
        verifyBtn.addActionListener(e -> performCheckIn());
        checkInResultLbl.setFont(ThemePalette.FONT_BODY);
        checkInResultLbl.setForeground(ThemePalette.TEXT_MUTED);
        scanner.add(new JLabel("Gate Scanner:") {{ setForeground(ThemePalette.TEXT_PRIMARY); setFont(ThemePalette.FONT_SUBTITLE); }});
        scanner.add(checkInField);
        scanner.add(verifyBtn);
        scanner.add(checkInResultLbl);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton viewPassBtn = ModernComponents.createButton("View Digital E-Ticket", ThemePalette.BG_ELEVATED, ThemePalette.ACCENT_SKY);
        viewPassBtn.addActionListener(e -> openSelectedPass());
        JButton cancelBtn = ModernComponents.createButton("Cancel Selected", ThemePalette.ACCENT_CORAL, ThemePalette.BG_CANVAS);
        cancelBtn.addActionListener(e -> cancelSelectedBooking());
        actions.add(viewPassBtn);
        actions.add(cancelBtn);

        topBar.add(scanner, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        bookingsTable.setBackground(ThemePalette.BG_CANVAS);
        bookingsTable.setForeground(ThemePalette.TEXT_PRIMARY);
        bookingsTable.setGridColor(ThemePalette.BORDER_SUBTLE);
        bookingsTable.setRowHeight(28);
        bookingsTable.setFont(ThemePalette.FONT_BODY);
        bookingsTable.getTableHeader().setBackground(ThemePalette.BG_ELEVATED);
        bookingsTable.getTableHeader().setForeground(ThemePalette.TEXT_PRIMARY);
        bookingsTable.getTableHeader().setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));

        JScrollPane scroll = new JScrollPane(bookingsTable);
        scroll.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_SUBTLE));
        scroll.getViewport().setBackground(ThemePalette.BG_CANVAS);

        card.add(topBar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void performCheckIn() {
        Optional<Booking> match = engine.checkIn(checkInField.getText());
        if (match.isPresent()) {
            Booking b = match.get();
            checkInResultLbl.setText("VERIFIED: " + b.getParticipantName() + " • Seat " + b.getSeatCode());
            checkInResultLbl.setForeground(ThemePalette.ACCENT_EMERALD);
            refreshData();
            onDataChanged.run();
        } else {
            checkInResultLbl.setText("INVALID TOKEN / ID");
            checkInResultLbl.setForeground(ThemePalette.ACCENT_CORAL);
        }
    }

    private Booking getSelectedBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) return null;
        String id = (String) tableModel.getValueAt(row, 0);
        return engine.getAllBookings().stream()
                .filter(b -> b.getBookingId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private void openSelectedPass() {
        Booking b = getSelectedBooking();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Select a booking row first.");
            return;
        }
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        new TicketPassDialog(owner, b).setVisible(true);
    }

    private void cancelSelectedBooking() {
        Booking b = getSelectedBooking();
        if (b == null) {
            JOptionPane.showMessageDialog(this, "Select a booking row to cancel.");
            return;
        }
        try {
            engine.cancelBooking(b.getBookingId());
            refreshData();
            onDataChanged.run();
        } catch (EventSphereException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cancel Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Booking> all = engine.getAllBookings();
        for (Booking b : all) {
            tableModel.addRow(new Object[]{
                    b.getBookingId(),
                    b.getEventTitle(),
                    b.getParticipantName(),
                    b.getSeatCode(),
                    b.getTicketCategory().getDisplayName(),
                    String.format("%.2f", b.getFinalAmount()),
                    b.getCheckInToken(),
                    b.getStatus()
            });
        }
        chartCanvas.repaint();
    }

    private class ChartCanvas extends JPanel {
        ChartCanvas() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int half = w / 2 - 20;

            // Left: Revenue by Event Type
            g2.setColor(ThemePalette.TEXT_MUTED);
            g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
            g2.drawString("REVENUE BY EVENT CATEGORY (₹)", 10, 16);

            Map<String, Double> revMap = engine.getRevenueByEventType();
            double maxRev = Math.max(1000.0, revMap.values().stream().mapToDouble(Double::doubleValue).max().orElse(1000.0));
            Color[] palette = {ThemePalette.ACCENT_SKY, ThemePalette.ACCENT_EMERALD, ThemePalette.ACCENT_AMBER, ThemePalette.ACCENT_VIOLET};
            int y = 34;
            int idx = 0;
            for (Map.Entry<String, Double> entry : revMap.entrySet()) {
                Color barColor = palette[idx++ % palette.length];
                int barMax = Math.max(100, half - 170);
                int barW = (int) ((entry.getValue() / maxRev) * barMax);

                g2.setColor(ThemePalette.TEXT_PRIMARY);
                g2.setFont(ThemePalette.FONT_BODY);
                g2.drawString(entry.getKey(), 10, y + 14);

                g2.setColor(ThemePalette.BG_CANVAS);
                g2.fillRoundRect(150, y, barMax, 18, 8, 8);
                g2.setColor(barColor);
                g2.fillRoundRect(150, y, Math.max(6, barW), 18, 8, 8);

                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.setFont(ThemePalette.FONT_SMALL);
                g2.drawString(String.format("₹%.0f", entry.getValue()), 158 + barMax, y + 14);
                y += 34;
            }

            // Right: Occupancy per Event
            int rx = w / 2 + 12;
            g2.setColor(ThemePalette.TEXT_MUTED);
            g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
            g2.drawString("EVENT SEAT OCCUPANCY (%)", rx, 16);

            int oy = 34;
            for (AbstractEvent ev : engine.getEvents()) {
                if (oy > getHeight() - 18) break;
                double pct = ev.getOccupancyRate();
                int barMax = Math.max(100, half - 185);
                int barW = (int) (pct * barMax);

                String shortName = ev.getTitle().length() > 20 ? ev.getTitle().substring(0, 18) + ".." : ev.getTitle();
                g2.setColor(ThemePalette.TEXT_PRIMARY);
                g2.setFont(ThemePalette.FONT_BODY);
                g2.drawString(shortName, rx, oy + 14);

                g2.setColor(ThemePalette.BG_CANVAS);
                g2.fillRoundRect(rx + 155, oy, barMax, 18, 8, 8);
                g2.setColor(pct > 0.7 ? ThemePalette.ACCENT_AMBER : ThemePalette.ACCENT_SKY);
                g2.fillRoundRect(rx + 155, oy, Math.max(6, barW), 18, 8, 8);

                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.setFont(ThemePalette.FONT_SMALL);
                g2.drawString(String.format("%d/%d", ev.getBookedCount(), ev.getTotalCapacity()), rx + 163 + barMax, oy + 14);
                oy += 30;
            }

            g2.dispose();
        }
    }
}
