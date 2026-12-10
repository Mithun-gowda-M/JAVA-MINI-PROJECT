package com.eventsphere.ui;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.EventFactory;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.participant.VipMemberParticipant;
import com.eventsphere.model.ticket.Booking;
import com.eventsphere.model.ticket.Seat;
import com.eventsphere.model.ticket.SeatLock;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.CampusWalletPayment;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.SeatLockManager;
import com.eventsphere.ui.theme.ModernComponents;
import com.eventsphere.ui.theme.ThemePalette;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * BookMyShow-grade booking studio tab: City & search filters, EventFactory creation,
 * multi-seat cart with atomic TTL locking, FIFO waitlist, and idempotent checkout.
 */
public class EventCatalogPanel extends JPanel {
    private final BookingEngine engine;
    private final Runnable onDataChanged;

    private final DefaultListModel<AbstractEvent> eventListModel = new DefaultListModel<>();
    private final JList<AbstractEvent> eventList = new JList<>(eventListModel);
    private final SeatMapPanel seatMapPanel = new SeatMapPanel();

    private final JComboBox<String> cityFilterBox = ModernComponents.createComboBox();
    private final JTextField searchField = ModernComponents.createTextField("Search movies, concerts, sports...");

    private final JLabel eventTitleLbl = new JLabel("Select an Event");
    private final JLabel eventMetaLbl = new JLabel("");
    private final JLabel selectedSeatLbl = new JLabel("Click seats to build your cart");
    private final JLabel liveQuoteLbl = new JLabel("Total Quote: —");
    private final JLabel lockStatusLbl = new JLabel("Hold Status: No active holds");

    private final JComboBox<Participant> participantBox = ModernComponents.createComboBox();
    private final JComboBox<TicketCategory> categoryBox = ModernComponents.createComboBox();
    private final JComboBox<String> paymentBox = ModernComponents.createComboBox();
    private final JTextField paymentDetailField = ModernComponents.createTextField("UPI ID / Card 4 digits / Wallet");
    private final JTextField promoField = ModernComponents.createTextField("Optional promo: CAMPUS20, EARLY15, JAVA10, VIP25");

    private String currentIdempotencyKey = UUID.randomUUID().toString();

    public EventCatalogPanel(BookingEngine engine, Runnable onDataChanged) {
        this.engine = engine;
        this.onDataChanged = onDataChanged;
        this.seatMapPanel.setLockManager(engine.getLockManager());

        setOpaque(false);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildEventListCard(), BorderLayout.WEST);
        add(buildSeatMapCard(), BorderLayout.CENTER);
        add(buildCheckoutCard(), BorderLayout.EAST);

        // Live 1-second UI countdown refresh for active TTL seat locks
        new Timer(1000, e -> {
            AbstractEvent ev = eventList.getSelectedValue();
            if (ev != null) {
                List<SeatLock> locks = engine.getLockManager().getActiveLocksForEvent(ev.getEventId());
                if (!locks.isEmpty()) {
                    long maxTtl = locks.stream().mapToLong(SeatLock::remainingSeconds).max().orElse(0L);
                    lockStatusLbl.setText("Active Hold: " + locks.size() + " seat(s) • " + maxTtl + "s left");
                    lockStatusLbl.setForeground(ThemePalette.ACCENT_AMBER);
                    seatMapPanel.repaint();
                } else {
                    lockStatusLbl.setText("Waitlist: " + engine.getWaitlistManager().getWaitlistCount(ev.getEventId()) + " queued");
                    lockStatusLbl.setForeground(ThemePalette.TEXT_MUTED);
                }
            }
        }).start();

        refreshData();
    }

    private JPanel buildEventListCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(10, 10));
        card.setPreferredSize(new Dimension(300, 0));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel header = new JLabel("Shows & Events");
        header.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(15f));
        header.setForeground(ThemePalette.TEXT_PRIMARY);

        JButton addEventBtn = ModernComponents.createButton("+ New Show", ThemePalette.ACCENT_SKY, ThemePalette.BG_CANVAS);
        addEventBtn.addActionListener(e -> openNewEventDialog());

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(header, BorderLayout.WEST);
        topRow.add(addEventBtn, BorderLayout.EAST);

        cityFilterBox.addActionListener(e -> applyFilters());
        searchField.addActionListener(e -> applyFilters());
        JButton searchBtn = ModernComponents.createButton("Go", ThemePalette.BG_ELEVATED, ThemePalette.ACCENT_SKY);
        searchBtn.addActionListener(e -> applyFilters());

        JPanel filterPanel = new JPanel(new BorderLayout(6, 6));
        filterPanel.setOpaque(false);
        filterPanel.add(cityFilterBox, BorderLayout.NORTH);
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        filterPanel.add(searchRow, BorderLayout.SOUTH);

        JPanel northWrap = new JPanel(new BorderLayout(0, 8));
        northWrap.setOpaque(false);
        northWrap.add(topRow, BorderLayout.NORTH);
        northWrap.add(filterPanel, BorderLayout.SOUTH);

        eventList.setBackground(ThemePalette.BG_CANVAS);
        eventList.setForeground(ThemePalette.TEXT_PRIMARY);
        eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                AbstractEvent ev = (AbstractEvent) value;
                JPanel item = new JPanel(new BorderLayout(4, 3));
                item.setBorder(new EmptyBorder(8, 10, 8, 10));
                item.setBackground(isSelected ? ThemePalette.BG_ELEVATED : ThemePalette.BG_SURFACE);

                JLabel title = new JLabel(ev.getTitle());
                title.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(13f));
                title.setForeground(isSelected ? ThemePalette.ACCENT_SKY : ThemePalette.TEXT_PRIMARY);

                JLabel sub = new JLabel(String.format("%s • %s • %d/%d • ₹%.0f",
                        ev.getEventType(), ev.getCity(), ev.getBookedCount(), ev.getTotalCapacity(), ev.getBasePrice()));
                sub.setFont(ThemePalette.FONT_SMALL);
                sub.setForeground(ThemePalette.TEXT_MUTED);

                item.add(title, BorderLayout.NORTH);
                item.add(sub, BorderLayout.SOUTH);
                return item;
            }
        });
        eventList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onEventSelected(eventList.getSelectedValue());
            }
        });

        JScrollPane scroll = new JScrollPane(eventList);
        scroll.setBorder(BorderFactory.createLineBorder(ThemePalette.BORDER_SUBTLE));
        scroll.getViewport().setBackground(ThemePalette.BG_CANVAS);

        card.add(northWrap, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSeatMapCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        eventTitleLbl.setFont(ThemePalette.FONT_TITLE.deriveFont(18f));
        eventTitleLbl.setForeground(ThemePalette.TEXT_PRIMARY);

        eventMetaLbl.setFont(ThemePalette.FONT_BODY);
        eventMetaLbl.setForeground(ThemePalette.TEXT_MUTED);

        JPanel head = new JPanel(new GridLayout(2, 1, 2, 2));
        head.setOpaque(false);
        head.add(eventTitleLbl);
        head.add(eventMetaLbl);

        seatMapPanel.setOnSelectionChanged(codes -> {
            currentIdempotencyKey = UUID.randomUUID().toString();
            if (codes.isEmpty()) {
                selectedSeatLbl.setText("Click seats to build your cart");
                selectedSeatLbl.setForeground(ThemePalette.ACCENT_SKY);
            } else {
                selectedSeatLbl.setText("Cart (" + codes.size() + "): " + String.join(", ", codes));
                selectedSeatLbl.setForeground(ThemePalette.ACCENT_EMERALD);
            }
            updateLiveQuote();
        });

        seatMapPanel.setOnBookedSeatClicked(seat -> {
            selectedSeatLbl.setText("Seat " + seat.getCode() + " is BOOKED (ID: " + seat.getBookingId() + ")");
            selectedSeatLbl.setForeground(ThemePalette.ACCENT_CORAL);
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottomBar.setOpaque(false);
        JButton holdBtn = ModernComponents.createButton("Hold Selected (90s TTL)", ThemePalette.ACCENT_AMBER, ThemePalette.BG_CANVAS);
        holdBtn.addActionListener(e -> holdSelectedSeats());
        JButton waitlistBtn = ModernComponents.createButton("Join FIFO Waitlist", ThemePalette.BG_ELEVATED, ThemePalette.ACCENT_SKY);
        waitlistBtn.addActionListener(e -> joinWaitlist());
        lockStatusLbl.setFont(ThemePalette.FONT_SMALL);
        lockStatusLbl.setForeground(ThemePalette.TEXT_MUTED);
        bottomBar.add(holdBtn);
        bottomBar.add(waitlistBtn);
        bottomBar.add(lockStatusLbl);

        card.add(head, BorderLayout.NORTH);
        card.add(seatMapPanel, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildCheckoutCard() {
        JPanel card = ModernComponents.createRoundedCard(ThemePalette.BG_SURFACE, ThemePalette.BORDER_SUBTLE, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(315, 0));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("Multi-Seat Checkout");
        title.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(15f));
        title.setForeground(ThemePalette.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        selectedSeatLbl.setFont(ThemePalette.FONT_BODY.deriveFont(Font.BOLD));
        selectedSeatLbl.setForeground(ThemePalette.ACCENT_SKY);
        selectedSeatLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (TicketCategory tc : TicketCategory.values()) {
            categoryBox.addItem(tc);
        }
        categoryBox.setSelectedItem(TicketCategory.REGULAR);
        categoryBox.addActionListener(e -> {
            seatMapPanel.setPreviewCategory((TicketCategory) categoryBox.getSelectedItem());
            updateLiveQuote();
        });

        paymentBox.addItem("UPI Instant (0% fee)");
        paymentBox.addItem("Credit Card (1.8% fee + Rewards)");
        paymentBox.addItem("Campus Wallet (₹5000 balance)");
        paymentDetailField.setText("mithun@okaxis");
        paymentBox.addActionListener(e -> {
            int idx = paymentBox.getSelectedIndex();
            if (idx == 0) paymentDetailField.setText("mithun@okaxis");
            else if (idx == 1) paymentDetailField.setText("4242");
            else paymentDetailField.setText("CampusAccount");
            updateLiveQuote();
        });

        participantBox.addActionListener(e -> updateLiveQuote());

        JButton addParticipantBtn = ModernComponents.createButton("+ Add Participant", ThemePalette.BG_ELEVATED, ThemePalette.ACCENT_SKY);
        addParticipantBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addParticipantBtn.addActionListener(e -> openNewParticipantDialog());

        JButton applyPromoBtn = ModernComponents.createButton("Recalculate Cart Quote", ThemePalette.BG_ELEVATED, ThemePalette.TEXT_PRIMARY);
        applyPromoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        applyPromoBtn.addActionListener(e -> updateLiveQuote());

        liveQuoteLbl.setFont(ThemePalette.FONT_SUBTITLE.deriveFont(14.5f));
        liveQuoteLbl.setForeground(ThemePalette.ACCENT_EMERALD);
        liveQuoteLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton bookBtn = ModernComponents.createButton("Confirm & Issue Passes", ThemePalette.ACCENT_EMERALD, ThemePalette.BG_CANVAS);
        bookBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        bookBtn.addActionListener(e -> executeBooking());

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(selectedSeatLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(makeLabel("Participant"));
        card.add(participantBox);
        card.add(Box.createVerticalStrut(6));
        card.add(addParticipantBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Ticket Category"));
        card.add(categoryBox);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Payment Channel (Interface)"));
        card.add(paymentBox);
        card.add(Box.createVerticalStrut(6));
        card.add(makeLabel("UPI ID / Card Last 4 / Wallet Owner"));
        card.add(paymentDetailField);
        card.add(Box.createVerticalStrut(10));
        card.add(makeLabel("Promo Code (CAMPUS20 / EARLY15 / JAVA10 / VIP25)"));
        card.add(promoField);
        card.add(Box.createVerticalStrut(8));
        card.add(applyPromoBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(liveQuoteLbl);
        card.add(Box.createVerticalGlue());
        card.add(bookBtn);

        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(ThemePalette.FONT_SMALL);
        lbl.setForeground(ThemePalette.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void onEventSelected(AbstractEvent ev) {
        if (ev == null) return;
        eventTitleLbl.setText(ev.getTitle() + "  [" + ev.getCity() + "]");
        eventMetaLbl.setText(ev.getEventType() + "  •  " + ev.getFormattedDate() + "  •  " + ev.getHighlightSummary());
        seatMapPanel.setEvent(ev);
        selectedSeatLbl.setText("Click seats to build your cart");
        selectedSeatLbl.setForeground(ThemePalette.ACCENT_SKY);
        updateLiveQuote();
    }

    private void updateLiveQuote() {
        AbstractEvent ev = eventList.getSelectedValue();
        List<String> codes = seatMapPanel.getSelectedSeatCodes();
        Participant p = (Participant) participantBox.getSelectedItem();
        TicketCategory cat = (TicketCategory) categoryBox.getSelectedItem();
        if (ev == null || codes.isEmpty() || p == null || cat == null) {
            liveQuoteLbl.setText("Total Quote: Select 1+ seats");
            return;
        }
        try {
            double totalRaw = 0;
            double totalNet = 0;
            PaymentMethod pm = buildPaymentMethod();
            for (String code : codes) {
                Seat s = ev.findSeatByCode(code);
                if (s != null) {
                    totalRaw += ev.calculateTicketPrice(cat, s.getTier());
                    totalNet += ev.calculateDiscountedTotal(p, cat, s.getTier(), promoField.getText());
                }
            }
            double fee = pm.getProcessingFee(totalNet);
            liveQuoteLbl.setText(String.format("Total (%d): ₹%.2f (Saved ₹%.0f)",
                    codes.size(), totalNet + fee, Math.max(0, totalRaw - totalNet)));
            liveQuoteLbl.setForeground(ThemePalette.ACCENT_EMERALD);
        } catch (EventSphereException ex) {
            liveQuoteLbl.setText("Promo Error: " + ex.getMessage());
            liveQuoteLbl.setForeground(ThemePalette.ACCENT_CORAL);
        }
    }

    private PaymentMethod buildPaymentMethod() {
        String detail = paymentDetailField.getText().trim();
        int idx = paymentBox.getSelectedIndex();
        if (idx == 0) return new UpiPayment(detail);
        if (idx == 1) return new CreditCardPayment(detail);
        return new CampusWalletPayment(detail.isEmpty() ? "CampusUser" : detail, 8000.0);
    }

    private void holdSelectedSeats() {
        AbstractEvent ev = eventList.getSelectedValue();
        List<String> codes = seatMapPanel.getSelectedSeatCodes();
        Participant p = (Participant) participantBox.getSelectedItem();
        if (ev == null || codes.isEmpty() || p == null) {
            JOptionPane.showMessageDialog(this, "Select an event, participant, and at least one seat to hold.");
            return;
        }
        try {
            List<SeatLock> locks = engine.holdSeats(ev, codes, p, SeatLockManager.DEFAULT_TTL_SECONDS);
            seatMapPanel.repaint();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                    "Atomically locked " + locks.size() + " seat(s) for 90 seconds!\nAuto-releases via TTL Reaper if checkout is not completed.",
                    "BookMyShow TTL Seat Hold Active", JOptionPane.INFORMATION_MESSAGE);
        } catch (EventSphereException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lock Conflict", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void joinWaitlist() {
        AbstractEvent ev = eventList.getSelectedValue();
        Participant p = (Participant) participantBox.getSelectedItem();
        if (ev == null || p == null) return;
        int pos = engine.getWaitlistManager().joinWaitlist(ev.getEventId(), p);
        JOptionPane.showMessageDialog(this,
                p.getName() + " added to FIFO Waitlist for '" + ev.getTitle() + "' at position #" + pos + ".",
                "Waitlist Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void executeBooking() {
        AbstractEvent ev = eventList.getSelectedValue();
        List<String> codes = seatMapPanel.getSelectedSeatCodes();
        Participant p = (Participant) participantBox.getSelectedItem();
        TicketCategory cat = (TicketCategory) categoryBox.getSelectedItem();
        if (ev == null || codes.isEmpty() || p == null || cat == null) {
            JOptionPane.showMessageDialog(this, "Please select an event, participant, and at least one seat.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<Booking> bookings = engine.bookSeats(ev, p, codes, cat, buildPaymentMethod(), promoField.getText(), currentIdempotencyKey);
            currentIdempotencyKey = UUID.randomUUID().toString();
            seatMapPanel.clearSelection();
            refreshDataKeepingSelection(ev);
            onDataChanged.run();
            JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
            new TicketPassDialog(owner, bookings.get(0)).setVisible(true);
        } catch (EventSphereException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openNewEventDialog() {
        JComboBox<EventFactory.EventKind> typeBox = new JComboBox<>(EventFactory.EventKind.values());
        JTextField titleField = new JTextField("Grand Finale Show");
        JTextField cityField = new JTextField("Bengaluru");
        JTextField venueField = new JTextField("Orion IMAX / Central Arena");
        JTextField priceField = new JTextField("650");
        JTextField extra1Field = new JTextField("Main Stage / Audi 2");
        JTextField extra2Field = new JTextField("IMAX 3D / Headliner");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("EventKind (Factory):")); form.add(typeBox);
        form.add(new JLabel("Title:")); form.add(titleField);
        form.add(new JLabel("City:")); form.add(cityField);
        form.add(new JLabel("Venue:")); form.add(venueField);
        form.add(new JLabel("Base Price (₹):")); form.add(priceField);
        form.add(new JLabel("Detail 1 (Screen/Stage/Home/Mentor):")); form.add(extra1Field);
        form.add(new JLabel("Detail 2 (Format/Artist/Away/Level):")); form.add(extra2Field);

        int res = JOptionPane.showConfirmDialog(this, form, "Create Show via EventFactory", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double base = Double.parseDouble(priceField.getText().trim());
                String id = "EV-" + (100 + engine.getEvents().size());
                AbstractEvent created = EventFactory.createEvent(
                        (EventFactory.EventKind) typeBox.getSelectedItem(),
                        id, titleField.getText(), cityField.getText(), venueField.getText(),
                        LocalDateTime.now().plusDays(10), base, 5, 8, extra1Field.getText(), extra2Field.getText());
                engine.addEvent(created);
                refreshDataKeepingSelection(created);
                onDataChanged.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric base price.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openNewParticipantDialog() {
        String[] types = {"StudentParticipant", "VipMemberParticipant", "GeneralParticipant"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JTextField nameField = new JTextField("Ananya Sharma");
        JTextField emailField = new JTextField("ananya@campus.edu");
        JTextField phoneField = new JTextField("9876511122");
        JTextField extraField = new JTextField("CSE Dept / Gold");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Participant Type:")); form.add(typeBox);
        form.add(new JLabel("Full Name:")); form.add(nameField);
        form.add(new JLabel("Email:")); form.add(emailField);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("College / VIP Tier:")); form.add(extraField);

        int res = JOptionPane.showConfirmDialog(this, form, "Register New Participant", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String id = "P-" + String.format("%03d", engine.getParticipants().size() + 1);
            String type = (String) typeBox.getSelectedItem();
            Participant p = switch (type) {
                case "StudentParticipant" -> new StudentParticipant(id, nameField.getText(), emailField.getText(),
                        phoneField.getText(), extraField.getText(), "ID-" + id);
                case "VipMemberParticipant" -> new VipMemberParticipant(id, nameField.getText(), emailField.getText(),
                        phoneField.getText(), extraField.getText());
                default -> new GeneralParticipant(id, nameField.getText(), emailField.getText(), phoneField.getText());
            };
            engine.addParticipant(p);
            refreshParticipants();
            participantBox.setSelectedItem(p);
            onDataChanged.run();
        }
    }

    private void applyFilters() {
        String city = (String) cityFilterBox.getSelectedItem();
        String q = searchField.getText();
        AbstractEvent prev = eventList.getSelectedValue();
        eventListModel.clear();
        for (AbstractEvent ev : engine.filterEvents(city, q)) {
            eventListModel.addElement(ev);
        }
        if (prev != null && eventListModel.contains(prev)) {
            eventList.setSelectedValue(prev, true);
        } else if (!eventListModel.isEmpty()) {
            eventList.setSelectedIndex(0);
        }
    }

    public void refreshData() {
        AbstractEvent current = eventList.getSelectedValue();
        refreshDataKeepingSelection(current);
    }

    private void refreshDataKeepingSelection(AbstractEvent target) {
        String prevCity = (String) cityFilterBox.getSelectedItem();
        cityFilterBox.removeAllItems();
        for (String city : engine.getAvailableCities()) {
            cityFilterBox.addItem(city);
        }
        if (prevCity != null) {
            cityFilterBox.setSelectedItem(prevCity);
        }

        eventListModel.clear();
        for (AbstractEvent ev : engine.filterEvents((String) cityFilterBox.getSelectedItem(), searchField.getText())) {
            eventListModel.addElement(ev);
        }
        refreshParticipants();
        if (target != null && eventListModel.contains(target)) {
            eventList.setSelectedValue(target, true);
            onEventSelected(target);
        } else if (!eventListModel.isEmpty()) {
            eventList.setSelectedIndex(0);
        }
        seatMapPanel.repaint();
    }

    private void refreshParticipants() {
        Participant prev = (Participant) participantBox.getSelectedItem();
        participantBox.removeAllItems();
        for (Participant p : engine.getParticipants()) {
            participantBox.addItem(p);
        }
        if (prev != null) {
            participantBox.setSelectedItem(prev);
        }
    }
}
