# EventSphere — Event Management & Ticket Booking System (Pure Java 27)

> **1st-Year Java Mini Project (Topic #16)** — Built from scratch using **100% Pure Java (JDK 27 Standard Library only)** with zero external frameworks, JARs, or databases. Inspired by how real-world Indian booking platforms like **BookMyShow**, **PVR**, and **INOX** work under the hood.

---

## What Is This Project? (Simple Explanation)

Imagine booking a ticket on **BookMyShow** or **PVR** for a movie, a music concert, a stage play, a cricket match, or a college workshop. **EventSphere** is a complete ticket-booking and event-management platform built in **pure Java** that lets you:

1. **Browse Shows by City & Category** (`Bengaluru`, `Mumbai`, `Delhi NCR`) — Movies, Drama & Theatre, Live Music Concerts, Cricket/Sports, Tech Summits, and Hands-On Workshops.
2. **Read Timings, Age Restrictions & Venue Safety Guidelines First** — Before picking any seat, a popup explains when gates open, age rating (`U/A 13+`, `All Ages`, etc.), dress code, what ID to carry, and what items are not allowed.
3. **Pick Seats on an Interactive Auditorium / Stage Map** —
   - **Smart Real-World Pricing:** For **Movies & Stage Drama**, front seats near the screen/stage are **Economy** (cheaper) while elevated back/balcony seats are **Platinum** (best full view). For **Concerts, Sports & Live Shows**, front seats closest to the singer/stage are **Platinum VIP** (most expensive) while back seats are **Economy**.
   - **Smart Seat Recommender:** Click *2 Best Seats* or *4 Family Pack* and Java automatically finds the best contiguous seats together.
   - **90-Second Seat Hold (Lock Timer):** Holding seats locks them for 90 seconds so no one else can grab your seats while you pay; if you don't finish paying in time, Java automatically releases them.
4. **Add Snacks/Merch, Apply Promo Codes & Pay** — Add Popcorn/Cold Brew combos, apply promo codes (`CAMPUS20`, `EARLY15`, `JAVA10`, `VIP25`), and pay via **UPI**, **Credit Card**, or **Campus Wallet**.
5. **Get a Digital QR E-Ticket & Printable Pass** — Generates a boarding-pass style ticket with a QR matrix and Gate Check-In token (`CHK-...`) that can be scanned/verified at the venue gate.
6. **Waitlist, Live Analytics & Flash-Sale Stress Test** — If a show is busy, join the FIFO waitlist; organizers can view live occupancy charts, create new shows, and run a **25-buyer concurrent rush test** proving two people can never double-book the same seat.

---

## How Everything Connects (Architecture Diagram)

```mermaid
flowchart TB
    UI["3 Ways to Use EventSphere"] --> WEB["Web Portal (http://127.0.0.1:8765)<br/>LiveWebKioskServer + WebPortalAssets"]
    UI --> DESK["Desktop Studio (Java2D Swing)<br/>EventSphereFrame + SeatMapPanel"]
    UI --> CLI["Terminal Console & OOP Demo<br/>ConsoleRunner + OopShowcaseRunner"]

    WEB --> ENGINE["BookingEngine (Central Coordinator)"]
    DESK --> ENGINE
    CLI --> ENGINE

    ENGINE --> EVENTS["Event Hierarchy (AbstractEvent)<br/>Movie, Drama, Concert, Sports, Tech, Workshop"]
    ENGINE --> PARTS["Participant Hierarchy (Participant)<br/>Student, VIP Member, General"]
    ENGINE --> LOCKS["SeatLockManager (90s TTL Reaper)"]
    ENGINE --> WAIT["WaitlistManager (FIFO Queue)"]
    ENGINE --> PAY["Payment & Registration Interfaces<br/>PaymentMethod, Auditable, Refundable, Registrable"]
    ENGINE --> BUS["EventBus (Observer Alerts)<br/>Email & SMS Notifications"]
    ENGINE --> STORE["PersistenceService & HtmlTicketGenerator<br/>Saves .dat, .csv & Printable QR HTML Passes"]
```

---

## Booking Lifecycle (Step-by-Step)

```mermaid
sequenceDiagram
    actor User as Customer
    participant Web as Web Portal / Studio UI
    participant Engine as BookingEngine
    participant Lock as SeatLockManager (90s TTL)
    participant Pay as PaymentMethod & Auditable
    participant Bus as EventBus & Waitlist

    User->>Web: 1. Click Show Card
    Web-->>User: 2. Show Timings, Age Rating & Safety Guidelines
    User->>Web: 3. Accept Guidelines & Open Seat Map
    User->>Web: 4. Pick Seats (or Smart Auto-Pick) & Click Hold
    Web->>Engine: holdSeats(event, seats, participant, 90s)
    Engine->>Lock: Atomically lock seats via ReentrantLock
    User->>Web: 5. Choose Snacks, Promo & Pay (UPI / Card / Wallet)
    Web->>Engine: bookSeats(..., idempotencyKey)
    Engine->>Pay: pay(amount) + logAudit() + printConfirmation()
    Engine->>Bus: Publish BOOKING_CONFIRMED notification
    Engine-->>User: 6. Digital QR E-Ticket + Gate Token (CHK-...)
```

---

## Core Java OOP & Design Concepts Used

This project directly fulfills **Topic #16 (*Event Management and Ticket Booking System*)** and demonstrates every major 1st-year and intermediate Java concept:

| Concept | Where It Is Implemented | What It Does in Plain Words |
| :--- | :--- | :--- |
| **Multi-Level Abstract Classes** | `AbstractEvent` → `LivePerformanceEvent` → `ConcertEvent`, `DramaTheatreEvent`, `TechConferenceEvent` | Shares common seat grids, venue, and booking logic in parent classes while forcing each event type to define its own pricing and summary. |
| **Constructor Chaining (`super`)** | All `AbstractEvent` and `Participant` subclasses | Step-by-step initialization (`1. AbstractEvent` → `2. LivePerformanceEvent` → `3. ConcertEvent`), logged live in `OopTraceLogger`. |
| **`final` Template Methods** | `initializeSeatGrid()`, `validateBookingEligibility()`, `Participant.getFormattedBadge()` | Locks core security/grid rules so subclasses cannot accidentally bypass capacity or badge checks. |
| **Dynamic Method Dispatch** | `calculateTicketPrice()`, `isFrontRowPremium()`, `getDiscountRate()`, `toString()` | Java automatically runs the right pricing & seating-direction logic at runtime depending on whether the object is a Movie, Drama, Concert, or Sports match. |
| **Multiple Interfaces & `default` Methods** | `PaymentMethod`, `Auditable`, `Refundable`, `Registrable` | `UpiPayment`, `CreditCardPayment`, and `CampusWalletPayment` share payment/audit contracts; `CreditCardPayment` overrides `default printConfirmation()` to award reward points. |
| **Factory Pattern** | `EventFactory.createEvent(EventKind, ...)` | Cleanly creates any event type (`MOVIE`, `DRAMA`, `CONCERT`, `TECH_CONFERENCE`, `SPORTS`, `WORKSHOP`) from one central place. |
| **Strategy Pattern** | `PricingStrategy` (`StandardPricingStrategy`, `DemandSurgePricingStrategy`, `EarlyBirdPricingStrategy`) | Lets an event swap pricing formulas dynamically based on seat demand. |
| **Observer Pattern (EventBus)** | `EventBus`, `BookingObserver`, `EmailNotificationObserver`, `SmsNotificationObserver` | Automatically sends simulated Email/SMS alerts whenever tickets are booked, locks expire, or a waitlisted user gets promoted. |
| **Concurrency & Thread Safety** | `ReentrantLock`, `ScheduledExecutorService`, `ConcurrentLinkedQueue`, `ExecutorService` | Guarantees zero double-bookings during a 25-thread flash sale and automatically expires abandoned 90s seat holds in the background. |
| **Idempotency & Records** | `IdempotencyRegistry`, `SeatLock`, `PriceBreakdown`, `BookingNotification` | Uses Java `record` types for immutable data and prevents duplicate charges if a payment request is submitted twice. |
| **Custom Checked Exceptions** | `EventCapacityFullException`, `SeatAlreadyBookedException`, `PaymentFailedException`, `InvalidPromoCodeException` | Gives clear, structured error handling for sold-out shows, taken seats, invalid UPI/card inputs, and bad promo codes. |
| **Pure-Java Web Server & Java2D UI** | `com.sun.net.httpserver.HttpServer`, `javax.swing`, `java.awt.Graphics2D` | Serves the full BookMyShow-style Web Portal with REST APIs and renders the Desktop Studio, seat canvas, charts, and QR codes with zero external libraries. |

---

## Complete Codebase Guide (Packages, Classes & Key Methods)

All source code lives inside `first year/`:

### 1. Event Models & Factory (`com.eventsphere.model.event`)

- **`AbstractEvent`**: Root abstract class implementing `Registrable` and `Serializable`.
  - Key methods: `initializeSeatGrid()`, `isFrontRowPremium()`, `validateBookingEligibility()`, `calculateTicketPrice()`, `calculateDiscountedTotal()`, `registerParticipant()`, `cancelRegistration()`, `findSeatByCode()`, `getOccupancyRate()`, `getTotalRevenue()`.
- **`LivePerformanceEvent`**: Intermediate abstract class for staged productions (`prepareStageProduction()`).
- **`MovieScreeningEvent`**: Cinema screening (`IMAX 3D` / `Dolby Atmos`); overrides `isFrontRowPremium() -> false` so back rows are Platinum Recliner and front screen rows are Economy.
- **`DramaTheatreEvent`**: Stage play / musical (`Mughal-e-Azam`); overrides `isFrontRowPremium() -> false` so elevated balcony rows are Platinum.
- **`ConcertEvent`**: Live music event with `isFrontRowPremium() -> true`, dynamic surge above 70% occupancy, and backstage pass fee.
- **`TechConferenceEvent`**: Multi-track summit with optional developer swag kit fee.
- **`SportsMatchEvent`**: Stadium fixture with championship derby multiplier.
- **`WorkshopEvent`**: Hands-on lab/craft workshop with materials fee.
- **`EventFactory`**: Factory class with `createEvent(EventKind, ...)` to instantiate any event subclass cleanly.

### 2. Participant Models (`com.eventsphere.model.participant`)

- **`Participant`**: Abstract attendee base class with `final getFormattedBadge()`, `abstract getDiscountRate(eventType)`, and `addLoyaltyPoints()`.
- **`StudentParticipant`**: 25% academic discount on Tech Conferences/Workshops and 10% on other shows.
- **`VipMemberParticipant`**: 20% discount for Obsidian tier (15% otherwise) + priority lounge perks.
- **`GeneralParticipant`**: Standard customer earning loyalty points (5% discount once 200+ points are earned).

### 3. Tickets, Seats & Pricing (`com.eventsphere.model.ticket` & `com.eventsphere.pricing`)

- **`Seat`**, **`SeatTier`** (`PLATINUM`, `GOLD`, `SILVER`, `ECONOMY`), **`SeatStatus`** (`AVAILABLE`, `LOCKED`, `BOOKED`).
- **`TicketCategory`** (`EARLY_BIRD`, `REGULAR`, `VIP`, `BACKSTAGE_PASS`), **`AddOnItem`** (Popcorn Combo, Loaded Nachos, VIP Lounge, Event Tee).
- **`Booking`**, **`BookingStatus`** (`CONFIRMED`, `CHECKED_IN`, `CANCELLED`), **`SeatLock`** (`record` tracking hold TTL), **`PriceBreakdown`** (`record`).
- **`PricingStrategy`** + **`StandardPricingStrategy`**, **`DemandSurgePricingStrategy`**, **`EarlyBirdPricingStrategy`**: `computePrice(event, category, tier)`.

### 4. Payments, Exceptions & Notifications (`com.eventsphere.payment`, `exception`, `notify`)

- **Interfaces**: `PaymentMethod` (`pay`, `getProcessingFee`, `default printConfirmation`), `Auditable` (`pay`, `default logAudit`), `Refundable` (`refund`, `default isEligibleForRefund`), `Registrable` (`registerParticipant`, `cancelRegistration`, `default getRegistrationPolicy`).
- **Implementations**: `UpiPayment`, `CreditCardPayment`, `CampusWalletPayment`, `IdempotencyRegistry` (`lookup`, `record`).
- **Exceptions**: `EventSphereException` (base), `EventCapacityFullException`, `SeatAlreadyBookedException`, `PaymentFailedException`, `InvalidPromoCodeException`.
- **Notifications**: `EventBus` (`attach`, `publish`), `BookingObserver`, `BookingNotification` (`record`), `EmailNotificationObserver`, `SmsNotificationObserver`.

### 5. Core Engine, Concurrency & Persistence (`com.eventsphere.service`)

- **`BookingEngine`**: Central hub with `seedSampleData()`, `holdSeats()`, `bookSeat()`, `bookSeats()` (atomic multi-seat + idempotency), `cancelBooking()`, `checkIn()`, `recommendBestSeats()`, `filterEvents()`, `getRevenueByEventType()`.
- **`SeatLockManager`**: Atomic `lockSeats()`, `releaseLock()`, `purgeExpiredLocks()`, and `startReaper()` daemon background thread.
- **`WaitlistManager`**: FIFO `ConcurrentLinkedQueue` per event (`joinWaitlist()`, `pollNext()`).
- **`PromoEngine`**: Validates codes `CAMPUS20` (20%), `EARLY15` (15%), `JAVA10` (10%), `VIP25` (25%).
- **`FlashSaleSimulator`**: `runBurst()` launches 25 concurrent threads racing for seats to prove thread-safe locking.
- **`PersistenceService`**: Saves/restores `data/eventsphere.dat` and exports `data/bookings_report.csv`.
- **`OopTraceLogger`**: Captures live constructor chaining, dynamic dispatch, audit, and concurrency logs.

### 6. Web Portal, Desktop Studio, CLI & Tests (`web`, `ui`, `cli`, `test`)

- **Web Portal (`com.eventsphere.web`)**:
  - `LiveWebKioskServer`: Pure-Java `HttpServer` serving the UI and REST APIs (`/api/events`, `/api/events/create`, `/api/participants/create`, `/api/seats`, `/api/recommend`, `/api/lock`, `/api/book`, `/api/cancel`, `/api/waitlist`, `/api/flash-sale`, `/api/trace`, `/api/bookings`, `/api/ticket-html`, `/verify`).
  - `WebPortalAssets`: Warm Indian BookMyShow-style HTML/CSS/JS frontend (2-step Safety Guidelines → Seat Map → Snacks & Pay → QR Ticket).
  - `WebPosterRenderer`: Base64-encoded custom SVG illustrations for Movies, Drama, Concerts, Sports, Summits, and Workshops.
  - `HtmlTicketGenerator`: `generatePass()` & `buildDeterministicQrSvg()` creating standalone printable HTML tickets.
- **Desktop Studio (`com.eventsphere.ui`)**: `EventSphereFrame`, `EventCatalogPanel`, `SeatMapPanel`, `TicketPassDialog`, `AnalyticsPanel`, `OopInspectorPanel`, `ModernComponents`, `ThemePalette`.
- **CLI & Entry (`com.eventsphere.cli`)**: `Main`, `ConsoleRunner` (`--cli`), `OopShowcaseRunner` (`--oop-demo`).
- **Tests (`test/com/eventsphere/EventSphereTestSuite.java`)**: 14 assertion-based end-to-end tests.

---

## How to Run on Windows (JDK 17+ / JDK 27)

1. Open the **`first year`** folder.
2. Choose any mode:
   - **Full BookMyShow Web Portal + Desktop Studio (Recommended):** Double-click `run.bat` (starts server at `http://127.0.0.1:8765/` and opens your browser + Desktop Studio).
   - **Terminal Menu Mode:** Double-click `run-cli.bat` (or run `run.bat --cli`).
   - **OOP Concept Demo Only:** Run `run.bat --oop-demo` in terminal to see constructor chaining, dynamic dispatch, and interface polymorphism printed step-by-step.
   - **Run All 14 Automated Tests:** Double-click `run-tests.bat` (compiles `src` + `test` and runs `java -ea com.eventsphere.EventSphereTestSuite`).

---

## Team & Equal 50/50 Contribution

Built collaboratively with an equal 50/50 module & commit split between:

- **Mithun Gowda M** (`@Mithun-gowda-M`) — Core OOP hierarchies (`event`, `participant`), `pricing` strategies, `exception` classes, `BookingEngine`, `SeatLockManager`, `WaitlistManager`, `FlashSaleSimulator`, CLI, and `EventSphereTestSuite`.
- **Rakshita R** (`@rakshitha-205`) — `ticket` & `AddOnItem` models, `payment` interfaces & `IdempotencyRegistry`, `notify` Observer `EventBus`, `PersistenceService`, BookMyShow-style `web` portal + SVG posters + QR E-tickets, Java2D `ui` studio, launcher scripts, and documentation.

See [`first year/README.md`](first%20year/README.md) and [`first year/docs/TEAM_SPLIT.md`](first%20year/docs/TEAM_SPLIT.md) for the full file-by-file breakdown.
