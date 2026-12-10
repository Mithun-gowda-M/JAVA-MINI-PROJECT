package com.eventsphere.ui;

import com.eventsphere.model.ticket.Booking;
import com.eventsphere.ui.theme.ModernComponents;
import com.eventsphere.ui.theme.ThemePalette;
import com.eventsphere.web.HtmlTicketGenerator;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;

/**
 * Java2D-rendered Digital E-Ticket Pass modal with embedded QR matrix & HTML export.
 */
public class TicketPassDialog extends JDialog {

    public TicketPassDialog(JFrame owner, Booking booking) {
        super(owner, "EventSphere Digital E-Ticket — " + booking.getBookingId(), true);
        setSize(700, 390);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(ThemePalette.BG_CANVAS);
        setLayout(new BorderLayout(12, 12));

        JPanel ticketCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int x = 18, y = 16, w = getWidth() - 36, h = getHeight() - 28;
                int stubX = x + w - 195;

                // Card body
                g2.setColor(ThemePalette.BG_SURFACE);
                g2.fillRoundRect(x, y, w, h, 22, 22);
                g2.setColor(ThemePalette.BORDER_SUBTLE);
                g2.drawRoundRect(x, y, w, h, 22, 22);

                // Dashed tear line
                g2.setColor(ThemePalette.BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{6, 6}, 0));
                g2.drawLine(stubX, y + 14, stubX, y + h - 14);
                g2.setStroke(new BasicStroke(1f));

                // Left ticket details
                g2.setColor(ThemePalette.ACCENT_SKY);
                g2.fillRoundRect(x + 24, y + 22, 130, 22, 12, 12);
                g2.setColor(ThemePalette.BG_CANVAS);
                g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
                g2.drawString(booking.getEventType().toUpperCase(), x + 34, y + 37);

                g2.setColor(ThemePalette.TEXT_PRIMARY);
                g2.setFont(ThemePalette.FONT_TITLE);
                g2.drawString(booking.getEventTitle(), x + 24, y + 72);

                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.setFont(ThemePalette.FONT_BODY);
                g2.drawString(booking.getVenue() + "  •  " + booking.getFormattedTime(), x + 24, y + 96);

                drawField(g2, x + 24, y + 132, "ATTENDEE", booking.getParticipantName() + " (" + booking.getParticipantType() + ")");
                drawField(g2, x + 250, y + 132, "SEAT & ZONE", booking.getSeatCode() + " • " + booking.getSeatTier().getLabel());
                drawField(g2, x + 24, y + 184, "TICKET TIER", booking.getTicketCategory().getDisplayName());
                drawField(g2, x + 250, y + 184, "PAYMENT", booking.getPaymentMethodName());
                drawField(g2, x + 24, y + 236, "BOOKING ID", booking.getBookingId() + " (" + booking.getStatus() + ")");
                drawField(g2, x + 250, y + 236, "TOTAL PAID", String.format("₹%.2f (Saved ₹%.2f)", booking.getFinalAmount(), booking.getDiscountAmount()));

                // Right QR stub
                boolean[][] qr = HtmlTicketGenerator.buildQrMatrix(booking.getBookingId() + "|" + booking.getCheckInToken());
                int cell = 8;
                int qrSize = qr.length * cell;
                int qx = stubX + (195 - qrSize) / 2;
                int qy = y + 34;

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(qx - 10, qy - 10, qrSize + 20, qrSize + 20, 12, 12);
                g2.setColor(ThemePalette.BG_CANVAS);
                for (int r = 0; r < qr.length; r++) {
                    for (int c = 0; c < qr.length; c++) {
                        if (qr[r][c]) {
                            g2.fillRect(qx + c * cell, qy + r * cell, cell, cell);
                        }
                    }
                }

                g2.setColor(ThemePalette.ACCENT_SKY);
                g2.setFont(ThemePalette.FONT_MONO.deriveFont(Font.BOLD, 13f));
                g2.drawString(booking.getCheckInToken(), stubX + 42, qy + qrSize + 36);

                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.setFont(ThemePalette.FONT_SMALL);
                g2.drawString("GATE VERIFICATION PASS", stubX + 28, qy + qrSize + 56);

                g2.dispose();
            }

            private void drawField(Graphics2D g2, int fx, int fy, String label, String value) {
                g2.setColor(ThemePalette.TEXT_MUTED);
                g2.setFont(ThemePalette.FONT_SMALL);
                g2.drawString(label, fx, fy);
                g2.setColor(ThemePalette.TEXT_PRIMARY);
                g2.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(13f));
                g2.drawString(value, fx, fy + 18);
            }
        };
        ticketCanvas.setOpaque(false);
        ticketCanvas.setPreferredSize(new Dimension(680, 300));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 12, 8, 12));

        JButton exportBtn = ModernComponents.createButton("Export & Open HTML Pass", ThemePalette.ACCENT_SKY, ThemePalette.BG_CANVAS);
        exportBtn.addActionListener(e -> {
            try {
                File htmlFile = HtmlTicketGenerator.generatePass(booking);
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(htmlFile.toURI());
                } else {
                    JOptionPane.showMessageDialog(this, "Saved HTML pass to: " + htmlFile.getAbsolutePath());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not export HTML pass: " + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton closeBtn = ModernComponents.createButton("Close", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_PRIMARY);
        closeBtn.addActionListener(e -> dispose());

        footer.add(exportBtn);
        footer.add(closeBtn);

        add(ticketCanvas, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }
}
