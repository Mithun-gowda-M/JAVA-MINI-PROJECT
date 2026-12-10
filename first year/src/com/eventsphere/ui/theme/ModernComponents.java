package com.eventsphere.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Reusable Java2D-styled Swing primitives for rounded cards, modern buttons, and KPI pills.
 */
public final class ModernComponents {

    private ModernComponents() {}

    public static JPanel createRoundedCard(Color fillColor, Color borderColor, int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setBackground(bg);
                setForeground(fg);
                setFont(ThemePalette.FONT_SUBTITLE.deriveFont(12.5f));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(new EmptyBorder(8, 16, 8, 16));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color baseBg = getBackground() != null ? getBackground() : bg;
                Color paintBg = hovered ? baseBg.brighter() : baseBg;
                g2.setColor(paintBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setBackground(ThemePalette.BG_CANVAS);
        field.setForeground(ThemePalette.TEXT_PRIMARY);
        field.setCaretColor(ThemePalette.ACCENT_SKY);
        field.setFont(ThemePalette.FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemePalette.BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.setToolTipText(placeholder);
        return field;
    }

    public static <T> JComboBox<T> createComboBox() {
        JComboBox<T> box = new JComboBox<>();
        box.setBackground(ThemePalette.BG_CANVAS);
        box.setForeground(ThemePalette.TEXT_PRIMARY);
        box.setFont(ThemePalette.FONT_BODY);
        box.setPreferredSize(new Dimension(220, 32));
        return box;
    }

    public static JPanel createKpiChip(String title, JLabel valueLabel, Color accent) {
        JPanel card = createRoundedCard(ThemePalette.BG_ELEVATED, ThemePalette.BORDER_SUBTLE, 14);
        card.setLayout(new BorderLayout(4, 2));
        card.setBorder(new EmptyBorder(8, 14, 8, 14));

        JLabel titleLbl = new JLabel(title.toUpperCase());
        titleLbl.setFont(ThemePalette.FONT_SMALL);
        titleLbl.setForeground(ThemePalette.TEXT_MUTED);

        valueLabel.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(16f));
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
}
