package com.eventsphere.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralized dark-slate UI palette and typography tokens for EventSphere Studio.
 */
public final class ThemePalette {
    public static final Color BG_CANVAS = new Color(11, 17, 32);
    public static final Color BG_SURFACE = new Color(17, 24, 39);
    public static final Color BG_ELEVATED = new Color(30, 41, 59);
    public static final Color BORDER_SUBTLE = new Color(51, 65, 85);

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    public static final Color ACCENT_SKY = new Color(56, 189, 248);
    public static final Color ACCENT_EMERALD = new Color(52, 211, 153);
    public static final Color ACCENT_AMBER = new Color(245, 158, 11);
    public static final Color ACCENT_VIOLET = new Color(167, 139, 250);
    public static final Color ACCENT_CORAL = new Color(248, 113, 113);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private ThemePalette() {}
}
