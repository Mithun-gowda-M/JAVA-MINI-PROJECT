package com.eventsphere.ui;

import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatLock;
import com.eventsphere.model.ticket.SeatStatus;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.service.SeatLockManager;
import com.eventsphere.ui.theme.ThemePalette;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Interactive Java2D venue stage & multi-seat map canvas.
 * Supports multi-seat cart toggling, hover price tooltips, and live TTL hold overlays.
 */
public class SeatMapPanel extends JPanel {
    private AbstractEvent event;
    private SeatLockManager lockManager;
    private TicketCategory previewCategory = TicketCategory.REGULAR;
    private final Set<String> selectedSeatCodes = new LinkedHashSet<>();
    private Seat hoveredSeat;
    private Consumer<List<String>> onSelectionChanged;
    private Consumer<Seat> onBookedSeatClicked;
    private final Map<Seat, Rectangle> seatBounds = new HashMap<>();

    public SeatMapPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(520, 390));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Seat hit = hitTest(e.getX(), e.getY());
                if (hit != hoveredSeat) {
                    hoveredSeat = hit;
                    if (hit != null && event != null) {
                        double price = event.calculateTicketPrice(previewCategory, hit.getTier());
                        String ttlHint = "";
                        if (hit.getStatus() == SeatStatus.LOCKED && lockManager != null) {
                            Optional<SeatLock> lk = lockManager.getLock(event.getEventId(), hit.getCode());
                            ttlHint = lk.map(l -> " • Held by " + l.holderName() + " (" + l.remainingSeconds() + "s)")
                                        .orElse(" • Locked");
                        }
                        setToolTipText(String.format("%s (%s) • %s • ₹%.2f%s",
                                hit.getCode(), hit.getTier().getLabel(), hit.getStatus(), price, ttlHint));
                    } else {
                        setToolTipText(null);
                    }
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                Seat hit = hitTest(e.getX(), e.getY());
                if (hit == null) return;
                if (hit.getStatus() == SeatStatus.BOOKED) {
                    if (onBookedSeatClicked != null) {
                        onBookedSeatClicked.accept(hit);
                    }
                    return;
                }
                if (selectedSeatCodes.contains(hit.getCode())) {
                    selectedSeatCodes.remove(hit.getCode());
                } else {
                    selectedSeatCodes.add(hit.getCode());
                }
                if (onSelectionChanged != null) {
                    onSelectionChanged.accept(getSelectedSeatCodes());
                }
                repaint();
            }
        };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
    }

    public void setLockManager(SeatLockManager lockManager) {
        this.lockManager = lockManager;
    }

    public void setEvent(AbstractEvent event) {
        boolean sameEvent = this.event != null && event != null && this.event.getEventId().equals(event.getEventId());
        this.event = event;
        if (!sameEvent) {
            this.selectedSeatCodes.clear();
        } else {
            selectedSeatCodes.removeIf(code -> {
                Seat s = event.findSeatByCode(code);
                return s == null || s.getStatus() == SeatStatus.BOOKED;
            });
        }
        this.hoveredSeat = null;
        repaint();
    }

    public void clearSelection() {
        selectedSeatCodes.clear();
        if (onSelectionChanged != null) {
            onSelectionChanged.accept(getSelectedSeatCodes());
        }
        repaint();
    }

    public List<String> getSelectedSeatCodes() {
        return new ArrayList<>(selectedSeatCodes);
    }

    public void setPreviewCategory(TicketCategory category) {
        this.previewCategory = category;
        repaint();
    }

    public void setOnSelectionChanged(Consumer<List<String>> onSelectionChanged) {
        this.onSelectionChanged = onSelectionChanged;
    }

    public void setOnBookedSeatClicked(Consumer<Seat> onBookedSeatClicked) {
        this.onBookedSeatClicked = onBookedSeatClicked;
    }

    private Seat hitTest(int x, int y) {
        for (Map.Entry<Seat, Rectangle> entry : seatBounds.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        seatBounds.clear();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Curved glowing PVR/INOX cinema screen / stage arc
        int stageW = Math.min(w - 70, 440);
        int stageX = (w - stageW) / 2;
        GradientPaint gp = new GradientPaint(stageX, 16, ThemePalette.ACCENT_SKY,
                stageX + stageW, 24, new Color(248, 68, 100));
        g2.setPaint(gp);
        g2.fillArc(stageX, 12, stageW, 28, 15, 150);
        g2.setColor(ThemePalette.TEXT_MUTED);
        g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD, 10f));
        String stageText = event == null ? "ALL EYES THIS WAY PLEASE"
                : (event.hasFrontRowPremium()
                        ? "LIVE STAGE THIS WAY  •  FRONT ROWS = PLATINUM VIP"
                        : "SCREEN / STAGE THIS WAY  •  BACK BALCONY = PLATINUM");
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(stageText, (w - fm.stringWidth(stageText)) / 2, 42);

        if (event == null) {
            g2.dispose();
            return;
        }

        Seat[][] grid = event.getSeatGrid();
        int rows = event.getRows();
        int cols = event.getCols();
        int aisleAfterCol = cols / 2;
        int aisleGap = 18;

        int topOffset = 58;
        int bottomLegend = 42;
        int availH = Math.max(120, h - topOffset - bottomLegend);
        int availW = Math.max(200, w - 85 - aisleGap);

        int cellW = Math.min(50, (availW - (cols - 1) * 7) / cols);
        int cellH = Math.min(38, (availH - (rows - 1) * 8) / rows);
        int gridW = cols * cellW + (cols - 1) * 7 + aisleGap;
        int startX = (w - gridW) / 2;

        for (int r = 0; r < rows; r++) {
            int y = topOffset + r * (cellH + 8);
            g2.setColor(ThemePalette.TEXT_MUTED);
            g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD));
            g2.drawString(String.valueOf((char) ('A' + r)), startX - 20, y + cellH / 2 + 4);

            for (int c = 0; c < cols; c++) {
                Seat seat = grid[r][c];
                int extraAisle = (c >= aisleAfterCol) ? aisleGap : 0;
                int x = startX + c * (cellW + 7) + extraAisle;
                Rectangle rect = new Rectangle(x, y, cellW, cellH);
                seatBounds.put(seat, rect);

                Color fill = resolveSeatColor(seat);
                g2.setColor(fill);
                // Armchair seat silhouette: backrest + rounded base
                g2.fillRoundRect(x + 2, y, cellW - 4, cellH - 4, 10, 10);
                g2.setColor(fill.darker());
                g2.fillRoundRect(x, y + cellH - 8, cellW, 7, 5, 5);

                if (selectedSeatCodes.contains(seat.getCode())) {
                    g2.setColor(Color.WHITE);
                    g2.drawRoundRect(x - 1, y - 1, cellW + 2, cellH + 2, 11, 11);
                } else if (seat == hoveredSeat) {
                    g2.setColor(ThemePalette.ACCENT_SKY);
                    g2.drawRoundRect(x, y, cellW, cellH, 10, 10);
                }

                g2.setColor(seat.getStatus() == SeatStatus.BOOKED ? ThemePalette.TEXT_MUTED : ThemePalette.BG_CANVAS);
                g2.setFont(ThemePalette.FONT_SMALL.deriveFont(Font.BOLD, 10.5f));
                FontMetrics sfm = g2.getFontMetrics();
                String code = seat.getCode();
                if (seat.getStatus() == SeatStatus.LOCKED && lockManager != null) {
                    long ttl = lockManager.getLock(event.getEventId(), code).map(SeatLock::remainingSeconds).orElse(0L);
                    g2.drawString(code, x + (cellW - sfm.stringWidth(code)) / 2, y + cellH / 2 - 1);
                    String ttlStr = ttl + "s";
                    g2.setFont(ThemePalette.FONT_SMALL.deriveFont(9f));
                    g2.drawString(ttlStr, x + (cellW - g2.getFontMetrics().stringWidth(ttlStr)) / 2, y + cellH - 5);
                } else {
                    g2.drawString(code, x + (cellW - sfm.stringWidth(code)) / 2, y + (cellH + sfm.getAscent()) / 2 - 2);
                }
            }
        }

        int ly = h - 22;
        int lx = 18;
        lx = drawLegendItem(g2, lx, ly, ThemePalette.ACCENT_AMBER, "Platinum");
        lx = drawLegendItem(g2, lx, ly, ThemePalette.ACCENT_SKY, "Gold");
        lx = drawLegendItem(g2, lx, ly, ThemePalette.ACCENT_VIOLET, "Silver");
        lx = drawLegendItem(g2, lx, ly, ThemePalette.ACCENT_EMERALD, "Economy");
        lx = drawLegendItem(g2, lx, ly, new Color(251, 146, 60), "Held (TTL)");
        drawLegendItem(g2, lx, ly, new Color(51, 65, 85), "Booked");

        g2.dispose();
    }

    private int drawLegendItem(Graphics2D g2, int x, int y, Color color, String label) {
        g2.setColor(color);
        g2.fillRoundRect(x, y - 10, 11, 11, 4, 4);
        g2.setColor(ThemePalette.TEXT_MUTED);
        g2.setFont(ThemePalette.FONT_SMALL);
        g2.drawString(label, x + 15, y);
        return x + 24 + g2.getFontMetrics().stringWidth(label);
    }

    private Color resolveSeatColor(Seat seat) {
        if (seat.getStatus() == SeatStatus.BOOKED) {
            return new Color(51, 65, 85);
        }
        if (seat.getStatus() == SeatStatus.LOCKED) {
            return new Color(251, 146, 60);
        }
        SeatTier tier = seat.getTier();
        return switch (tier) {
            case PLATINUM -> ThemePalette.ACCENT_AMBER;
            case GOLD -> ThemePalette.ACCENT_SKY;
            case SILVER -> ThemePalette.ACCENT_VIOLET;
            case ECONOMY -> ThemePalette.ACCENT_EMERALD;
        };
    }
}
