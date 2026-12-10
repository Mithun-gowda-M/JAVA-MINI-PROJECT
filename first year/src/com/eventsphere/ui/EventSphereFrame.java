package com.eventsphere.ui;

import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.PersistenceService;
import com.eventsphere.ui.theme.ModernComponents;
import com.eventsphere.ui.theme.ThemePalette;
import com.eventsphere.web.LiveWebKioskServer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;

/**
 * Main EventSphere Studio desktop frame featuring custom pill navigation
 * and auto-launched BookMyShow-grade Web Experience on localhost.
 */
public class EventSphereFrame extends JFrame {
    private static final Color BOOKMYSHOW_ROSE = new Color(248, 68, 100);

    private final BookingEngine engine;
    private final LiveWebKioskServer webKioskServer;

    private final JLabel kpiRevenueLbl = new JLabel("₹0.00");
    private final JLabel kpiTicketsLbl = new JLabel("0");
    private final JLabel kpiEventsLbl = new JLabel("0");
    private final JButton webBtn = ModernComponents.createButton("Open BookMyShow Web UI", BOOKMYSHOW_ROSE, Color.WHITE);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);

    private JButton navBookBtn;
    private JButton navAnalyticsBtn;
    private JButton navOopBtn;

    private EventCatalogPanel catalogPanel;
    private AnalyticsPanel analyticsPanel;
    private OopInspectorPanel oopInspectorPanel;

    public EventSphereFrame(BookingEngine engine, boolean autoOpenBrowser) {
        super("EventSphere Studio — BookMyShow-Grade Pure Java System");
        this.engine = engine;
        this.webKioskServer = new LiveWebKioskServer(engine, 8765);
        this.webKioskServer.setOnCheckInCallback(() -> SwingUtilities.invokeLater(this::refreshAll));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 800);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(ThemePalette.BG_CANVAS);
        setLayout(new BorderLayout(0, 6));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildWorkspace(), BorderLayout.CENTER);

        engine.startLockReaper(() -> SwingUtilities.invokeLater(this::refreshAll));
        startWebExperience(autoOpenBrowser);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                engine.stopLockReaper();
                webKioskServer.stop();
                try {
                    PersistenceService.save(engine);
                } catch (Exception ignored) {}
            }
        });

        refreshAll();
    }

    private JPanel buildHeader() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(ThemePalette.BG_SURFACE);
        outer.setBorder(new EmptyBorder(12, 20, 10, 20));

        JPanel brand = new JPanel(new BorderLayout(2, 2));
        brand.setOpaque(false);
        JLabel title = new JLabel("EVENTSPHERE");
        title.setFont(ThemePalette.FONT_TITLE.deriveFont(Font.BOLD, 21f));
        title.setForeground(BOOKMYSHOW_ROSE);
        JLabel sub = new JLabel("Pure Java 27 • BookMyShow / PVR Architecture • Atomic TTL Locks");
        sub.setFont(ThemePalette.FONT_SMALL);
        sub.setForeground(ThemePalette.TEXT_MUTED);
        brand.add(title, BorderLayout.NORTH);
        brand.add(sub, BorderLayout.SOUTH);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightGroup.setOpaque(false);
        rightGroup.add(ModernComponents.createKpiChip("Revenue", kpiRevenueLbl, ThemePalette.ACCENT_EMERALD));
        rightGroup.add(ModernComponents.createKpiChip("Passes", kpiTicketsLbl, ThemePalette.ACCENT_SKY));
        rightGroup.add(ModernComponents.createKpiChip("Shows", kpiEventsLbl, ThemePalette.ACCENT_AMBER));

        webBtn.addActionListener(e -> openWebPortalInBrowser());
        JButton saveBtn = ModernComponents.createButton("Save Session", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_PRIMARY);
        saveBtn.addActionListener(e -> saveSession());

        rightGroup.add(webBtn);
        rightGroup.add(saveBtn);

        JPanel topBar = new JPanel(new BorderLayout(16, 8));
        topBar.setOpaque(false);
        topBar.add(brand, BorderLayout.WEST);
        topBar.add(rightGroup, BorderLayout.EAST);

        // Custom pill navigation replacing dated Swing JTabbedPane
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        navBar.setOpaque(false);
        navBookBtn = ModernComponents.createButton("Book & Auditorium Map", BOOKMYSHOW_ROSE, Color.WHITE);
        navAnalyticsBtn = ModernComponents.createButton("Analytics & Gate Check-In", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_MUTED);
        navOopBtn = ModernComponents.createButton("OOP & Concurrency Lab", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_MUTED);

        navBookBtn.addActionListener(e -> switchView("BOOK"));
        navAnalyticsBtn.addActionListener(e -> switchView("ANALYTICS"));
        navOopBtn.addActionListener(e -> switchView("OOP"));

        navBar.add(navBookBtn);
        navBar.add(navAnalyticsBtn);
        navBar.add(navOopBtn);

        outer.add(topBar, BorderLayout.NORTH);
        outer.add(navBar, BorderLayout.SOUTH);
        return outer;
    }

    private JPanel buildWorkspace() {
        cardContainer.setOpaque(false);
        catalogPanel = new EventCatalogPanel(engine, this::refreshAll);
        analyticsPanel = new AnalyticsPanel(engine, this::refreshAll);
        oopInspectorPanel = new OopInspectorPanel(engine, this::refreshAll);

        cardContainer.add(catalogPanel, "BOOK");
        cardContainer.add(analyticsPanel, "ANALYTICS");
        cardContainer.add(oopInspectorPanel, "OOP");
        return cardContainer;
    }

    private void switchView(String name) {
        cardLayout.show(cardContainer, name);
        styleNav(navBookBtn, "BOOK".equals(name));
        styleNav(navAnalyticsBtn, "ANALYTICS".equals(name));
        styleNav(navOopBtn, "OOP".equals(name));
    }

    private void styleNav(JButton btn, boolean active) {
        btn.setBackground(active ? BOOKMYSHOW_ROSE : ThemePalette.BG_ELEVATED);
        btn.setForeground(active ? Color.WHITE : ThemePalette.TEXT_MUTED);
        btn.repaint();
    }

    private void startWebExperience(boolean openBrowser) {
        try {
            int port = webKioskServer.start();
            webBtn.setText("Open Web Portal (:" + port + ")");
            if (openBrowser) {
                openWebPortalInBrowser();
            }
        } catch (Exception ex) {
            webBtn.setText("Web Server Error");
        }
    }

    private void openWebPortalInBrowser() {
        try {
            if (!webKioskServer.isRunning()) {
                webKioskServer.start();
            }
            String url = "http://127.0.0.1:" + webKioskServer.getPort() + "/";
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(this, "Open in browser: " + url);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Web Portal error: " + ex.getMessage(),
                    "Portal Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSession() {
        try {
            PersistenceService.save(engine);
            JOptionPane.showMessageDialog(this,
                    "Saved session to data/eventsphere.dat and exported data/bookings_report.csv!",
                    "Session Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshAll() {
        kpiRevenueLbl.setText(String.format("₹%.2f", engine.getTotalRevenue()));
        kpiTicketsLbl.setText(String.valueOf(engine.getTotalActiveBookings()));
        kpiEventsLbl.setText(String.valueOf(engine.getEvents().size()));
        if (catalogPanel != null) catalogPanel.refreshData();
        if (analyticsPanel != null) analyticsPanel.refreshData();
    }
}
