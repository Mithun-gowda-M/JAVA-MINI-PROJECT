package com.eventsphere.model.ticket;

/**
 * BookMyShow / PVR-style optional snack, beverage, and VIP merch add-ons.
 */
public enum AddOnItem {
    NONE("No Add-On", 0.0, "Ticket only"),
    POPCORN_COMBO("Caramel Popcorn + Cold Brew", 240.0, "PVR Gourmet Tub + 350ml Cold Brew"),
    NACHO_SUPREME("Loaded Nachos + Soda", 210.0, "Jalapeño Cheese Nachos + Beverage"),
    VIP_LOUNGE("VIP Lounge & Fast-Track Entry", 350.0, "Dedicated lounge + priority lane"),
    EVENT_HOODIE("Limited Edition Event Tee", 499.0, "Official EventSphere cotton tee");

    private final String label;
    private final double price;
    private final String description;

    AddOnItem(String label, double price, String description) {
        this.label = label;
        this.price = price;
        this.description = description;
    }

    public String getLabel() { return label; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
}
