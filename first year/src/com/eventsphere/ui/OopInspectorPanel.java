package com.eventsphere.ui;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.ConcertEvent;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.Auditable;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.FlashSaleSimulator;
import com.eventsphere.service.OopTraceLogger;
import com.eventsphere.ui.theme.ModernComponents;
import com.eventsphere.ui.theme.ThemePalette;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDateTime;

/**
 * Interactive OOP Architecture Visualizer, Polymorphism Demo Runner,
 * Flash-Sale Thread Contention Simulator, and Live Runtime Trace Console.
 */
public class OopInspectorPanel extends JPanel {
    private final BookingEngine engine;
    private final Runnable onDataChanged;
    private final JTextArea logArea = new JTextArea();

    public OopInspectorPanel(BookingEngine engine, Runnable onDataChanged) {
        this.engine = engine;
        this.onDataChanged = onDataChanged;
        setOpaque(false);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildDiagramCard(), BorderLayout.WEST);
        add(buildTraceCard(), BorderLayout.CENTER);

        for (String line : OopTraceLogger.getInstance().getEntries()) {
            logArea.append(line + "\n");
        }
        OopTraceLogger.getInstance().addListener(msg -> SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }));
    }

    private JPanel buildDiagramCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(8, 8));
        card.setPreferredSize(new Dimension(470, 0));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Java OOP Class & Interface Architecture");
        title.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(15f));
        title.setForeground(ThemePalette.TEXT_PRIMARY);

        JPanel diagram = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Event Hierarchy
                drawNode(g2, 20, 14, 175, 36, ThemePalette.ACCENT_VIOLET, "<<interface>> Registrable");
                drawArrow(g2, 108, 50, 108, 72);
                drawNode(g2, 15, 72, 185, 42, ThemePalette.ACCENT_SKY, "<<abstract>> AbstractEvent");
                drawArrow(g2, 108, 114, 108, 140);
                drawArrow(g2, 150, 114, 285, 140);
                drawArrow(g2, 170, 114, 345, 200);

                drawNode(g2, 10, 140, 195, 40, ThemePalette.ACCENT_SKY, "<<abstract>> LivePerformance");
                drawArrow(g2, 65, 180, 65, 206);
                drawArrow(g2, 145, 180, 155, 206);

                drawNode(g2, 6, 206, 112, 34, ThemePalette.ACCENT_EMERALD, "ConcertEvent");
                drawNode(g2, 126, 206, 124, 34, ThemePalette.ACCENT_EMERALD, "TechConference");

                drawNode(g2, 232, 140, 195, 36, ThemePalette.ACCENT_EMERALD, "SportsMatchEvent");
                drawNode(g2, 260, 206, 165, 34, ThemePalette.ACCENT_EMERALD, "WorkshopEvent");

                // Payment & Auditable Interfaces
                drawNode(g2, 15, 280, 130, 34, ThemePalette.ACCENT_VIOLET, "<<int>> PaymentMethod");
                drawNode(g2, 160, 280, 120, 34, ThemePalette.ACCENT_VIOLET, "<<int>> Auditable");
                drawNode(g2, 295, 280, 125, 34, ThemePalette.ACCENT_VIOLET, "<<int>> Refundable");

                drawArrow(g2, 80, 314, 80, 340);
                drawArrow(g2, 220, 314, 210, 340);
                drawArrow(g2, 355, 314, 340, 340);

                drawNode(g2, 15, 340, 125, 34, ThemePalette.ACCENT_AMBER, "UpiPayment");
                drawNode(g2, 150, 340, 132, 34, ThemePalette.ACCENT_AMBER, "CreditCardPayment");
                drawNode(g2, 292, 340, 135, 34, ThemePalette.ACCENT_AMBER, "CampusWalletPay");

                // Participant Hierarchy
                drawNode(g2, 15, 405, 185, 36, ThemePalette.ACCENT_SKY, "<<abstract>> Participant");
                drawNode(g2, 220, 405, 205, 36, ThemePalette.ACCENT_EMERALD, "Student / VIP / General");
                drawArrow(g2, 220, 423, 200, 423);

                g2.dispose();
            }

            private void drawNode(Graphics2D g2, int x, int y, int w, int h, Color accent, String label) {
                g2.setColor(ThemePalette.BG_CANVAS);
                g2.fillRoundRect(x, y, w, h, 10, 10);
                g2.setColor(accent);
                g2.drawRoundRect(x, y, w, h, 10, 10);
                g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD, 11f));
                g2.setColor(ThemePalette.TEXT_PRIMARY);
                int textW = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, x + Math.max(6, (w - textW) / 2), y + h / 2 + 4);
            }

            private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
                g2.setColor(ThemePalette.BORDER_SUBTLE);
                g2.drawLine(x1, y1, x2, y2);
            }
        };
        diagram.setOpaque(false);

        card.add(title, BorderLayout.NORTH);
        card.add(diagram, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTraceCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);

        JButton oopDemoBtn = ModernComponents.createButton("Run Polymorphism & Interface Demo", ThemePalette.ACCENT_SKY, ThemePalette.BG_CANVAS);
        oopDemoBtn.addActionListener(e -> runOopShowcase());

        JButton flashBtn = ModernComponents.createButton("Flash-Sale Burst (20 Threads)", ThemePalette.ACCENT_AMBER, ThemePalette.BG_CANVAS);
        flashBtn.addActionListener(e -> runFlashSaleDemo());

        JButton clearBtn = ModernComponents.createButton("Clear Log", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_MUTED);
        clearBtn.addActionListener(e -> {
            OopTraceLogger.getInstance().clear();
            logArea.setText("");
        });

        top.add(oopDemoBtn);
        top.add(flashBtn);
        top.add(clearBtn);

        logArea.setEditable(false);
        logArea.setBackground(ThemePalette.BG_CANVAS);
        logArea.setForeground(ThemePalette.ACCENT_EMERALD);
        logArea.setFont(ThemePalette.FONT_MONO);
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_SUBTLE));

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void runOopShowcase() {
        OopTraceLogger log = OopTraceLogger.getInstance();
        log.log("DEMO", "=== Live OOP Showcase: Abstract Chaining + Interface Polymorphism ===");

        // 1. Multi-level constructor chaining: AbstractEvent -> LivePerformanceEvent -> ConcertEvent
        AbstractEvent polyEvent = new ConcertEvent(
                "DEMO-99", "OOP Resonance Concert", "Main Stage",
                LocalDateTime.now().plusDays(5), 1000.0, 4, 4,
                "Center Dome", "Polymorphism Live", "Synth", true);
        log.log("DEMO", "toString() override -> " + polyEvent);

        // 2. Participant polymorphism & final badge template
        Participant student = new StudentParticipant(
                "P-DEMO", "Rakshita & Mithun Team", "team@campus.edu", "9999999999",
                "1st Year CSE", "CS-101");
        log.log("DEMO", "Final badge method -> " + student.getFormattedBadge());
        log.log("DEMO", "Dynamic dispatch price (VIP, Platinum) -> ₹"
                + polyEvent.calculateTicketPrice(TicketCategory.VIP, SeatTier.PLATINUM));

        // 3. Interface polymorphism mirroring InterfaceDemo.java
        try {
            UpiPayment rawUpi = new UpiPayment("eventsphere@okbank");
            PaymentMethod asPayment = rawUpi;
            Auditable asAuditable = rawUpi;
            rawUpi.pay(250.0);
            asPayment.pay(450.0);
            asAuditable.pay(600.0);
            asPayment.printConfirmation(450.0);

            PaymentMethod card = new CreditCardPayment("4242");
            card.pay(1205.0);
            card.printConfirmation(1205.0);
        } catch (Exception ex) {
            log.log("ERROR", ex.getMessage());
        }
    }

    private void runFlashSaleDemo() {
        AbstractEvent target = engine.getEvents().stream()
                .filter(ev -> !ev.getAvailableSeats().isEmpty())
                .findFirst()
                .orElse(null);
        if (target == null) {
            JOptionPane.showMessageDialog(this, "All events are completely sold out!");
            return;
        }
        new Thread(() -> {
            FlashSaleSimulator.SimulationResult res = FlashSaleSimulator.runBurst(
                    target, 20, 5, () -> SwingUtilities.invokeLater(onDataChanged));
            SwingUtilities.invokeLater(() -> {
                onDataChanged.run();
                JOptionPane.showMessageDialog(this,
                        String.format("Flash-Sale Simulation on '%s'\nThreads Launched: %d\nSeats Booked: %d\nDouble-Bookings Blocked by ReentrantLock: %d",
                                target.getTitle(), res.attemptedThreads(), res.succeededBookings(), res.preventedConflicts()),
                        "Concurrency Test Complete", JOptionPane.INFORMATION_MESSAGE);
            });
        }, "FlashSale-Worker").start();
    }
}
