# EventSphere - Event Management and Ticket Booking System

EventSphere is our 1st-year Java mini project (Topic 16: *Event Management and Ticket Booking System*). It is written entirely in core Java (JDK 27 standard library) without any external libraries, Spring Boot, or database servers.

We wanted to model how real Indian ticketing platforms like BookMyShow, PVR, and INOX handle events, seat layouts, temporary seat holds, and payments, while still keeping every object-oriented concept from our Java coursework front and center.

## What the Application Does

You can use the project in three ways from the same codebase:

1. **Web Portal (`http://127.0.0.1:8765/`)**: Served locally using Java's built-in `com.sun.net.httpserver.HttpServer`. Customers can filter shows by city (`Bengaluru`, `Mumbai`, `Delhi NCR`) or category, view event details and safety guidelines, pick seats on an interactive map, hold seats for 90 seconds, add snack combos or promo codes, pay, and download a printable QR ticket.
2. **Desktop Studio (Java Swing + Java2D)**: A desktop window (`EventSphereFrame`) with a custom-drawn seat map, live revenue and occupancy bar charts, a gate check-in scanner, and an OOP & Concurrency Inspector tab.
3. **Terminal Mode & OOP Demo**: An interactive console menu (`--cli`) and a standalone OOP showcase (`--oop-demo`) that prints constructor chaining, dynamic method dispatch, and interface polymorphism in the terminal.

## Key Features

* **Two-Step Booking Flow**: Clicking any event opens an event preview modal first with show timings, age restrictions, dress code, items to carry, and venue safety rules before loading the seat map.
* **Event-Based Seat Pricing**:
  * For **Movies** (`MovieScreeningEvent`) and **Stage Drama** (`DramaTheatreEvent`), front rows closest to the screen or stage are priced as `ECONOMY`, while elevated back/balcony rows are `PLATINUM`.
  * For **Live Concerts**, **Sports Matches**, **Tech Summits**, and **Workshops**, front rows near the stage are `PLATINUM`, and back rows are `ECONOMY`.
* **Smart Seat Picker**: `BookingEngine.recommendBestSeats()` scans the seating grid to suggest contiguous seats near the best viewing rows for 1 to 4 people.
* **90-Second Seat Hold (TTL Lock)**: `SeatLockManager` lets a user lock multiple seats atomically using `ReentrantLock`. A background `ScheduledExecutorService` thread checks every second and releases expired locks if checkout is abandoned.
* **Waitlist & Notifications**: When seats are cancelled or holds expire, `WaitlistManager` (`ConcurrentLinkedQueue`) moves the next queued attendee up and `EventBus` notifies `EmailNotificationObserver` and `SmsNotificationObserver`.
* **Idempotent Checkout & Flash-Sale Simulation**: `IdempotencyRegistry` stops duplicate payment submissions from double-booking seats. `FlashSaleSimulator` spawns 25 concurrent buyer threads to verify that `ReentrantLock` prevents double-booking.
* **Session Persistence & Exports**: Saves application state to `data/eventsphere.dat`, exports bookings to `data/bookings_report.csv`, and generates standalone printable HTML passes with SVG QR codes in `tickets/`.

## Project Structure

```text
java mini project/
├── README.md
└── first year/
    ├── run.bat                     # Compiles and opens Desktop Studio + Web Portal
    ├── run-cli.bat                 # Launches terminal menu mode
    ├── run-tests.bat               # Compiles and runs all 14 test suites
    ├── docs/
    │   └── CONTRIBUTIONS.md
    ├── src/com/eventsphere/
    │   ├── cli/                    # Main, ConsoleRunner, OopShowcaseRunner
    │   ├── exception/              # Custom checked exceptions
    │   ├── model/
    │   │   ├── event/              # AbstractEvent, LivePerformanceEvent, subclasses, EventFactory
    │   │   ├── participant/        # Participant, Student, VIP, General
    │   │   └── ticket/             # Seat, SeatTier, SeatLock, Booking, TicketCategory, AddOnItem
    │   ├── notify/                 # EventBus, BookingObserver, Email & SMS observers
    │   ├── payment/                # PaymentMethod, Auditable, Refundable, Registrable, IdempotencyRegistry
    │   ├── pricing/                # PricingStrategy, Standard, DemandSurge, EarlyBird
    │   ├── service/                # BookingEngine, SeatLockManager, WaitlistManager, PromoEngine, PersistenceService, FlashSaleSimulator, OopTraceLogger
    │   ├── ui/                     # EventSphereFrame, EventCatalogPanel, SeatMapPanel, AnalyticsPanel, OopInspectorPanel, TicketPassDialog
    │   └── web/                    # LiveWebKioskServer, WebPortalAssets, WebPosterRenderer, HtmlTicketGenerator
    └── test/com/eventsphere/
        └── EventSphereTestSuite.java
```

## Java & OOP Concepts Applied

| Concept | Classes / Files | Purpose in the Project |
| :--- | :--- | :--- |
| Abstract Classes & Constructor Chaining | `AbstractEvent`, `LivePerformanceEvent`, `Participant` | Enforces shared fields and `super(...)` chaining across multi-level subclasses (`AbstractEvent` -> `LivePerformanceEvent` -> `ConcertEvent`). |
| `final` Methods | `initializeSeatGrid()`, `validateBookingEligibility()`, `getFormattedBadge()` | Keeps seat layout creation, capacity checks, and badge formatting consistent across all subclasses. |
| Method Overriding & Dynamic Dispatch | `calculateTicketPrice()`, `isFrontRowPremium()`, `getDiscountRate()`, `toString()` | Resolves pricing formulas, seat direction, and attendee discounts at runtime based on the concrete object type. |
| Interfaces & `default` Methods | `Registrable`, `PaymentMethod`, `Auditable`, `Refundable` | `UpiPayment`, `CreditCardPayment`, and `CampusWalletPayment` implement shared contracts; `CreditCardPayment` overrides `default printConfirmation()` for reward points. |
| Design Patterns | `EventFactory`, `PricingStrategy`, `EventBus` | Uses Factory for creating events, Strategy for swappable surge/early-bird pricing, and Observer for decoupled booking alerts. |
| Concurrency & Records | `ReentrantLock`, `ScheduledExecutorService`, `ConcurrentLinkedQueue`, `SeatLock`, `PriceBreakdown`, `BookingNotification` | Handles multi-threaded seat locks, automatic TTL expiry, FIFO waitlists, and immutable data records. |
| Custom Exceptions | `EventCapacityFullException`, `SeatAlreadyBookedException`, `PaymentFailedException`, `InvalidPromoCodeException` | Reports domain errors cleanly to both the UI and REST endpoints. |

## How the Code Connects

```mermaid
flowchart LR
    A["Web Portal / Swing UI / CLI"] --> B["BookingEngine"]
    B --> C["AbstractEvent & Subclasses"]
    B --> D["Participant & Subclasses"]
    B --> E["SeatLockManager (TTL)"]
    B --> F["WaitlistManager (FIFO)"]
    C --> G["PricingStrategy"]
    C --> H["PaymentMethod / Auditable"]
    B --> I["EventBus Observers"]
    B --> J["PersistenceService & HtmlTicketGenerator"]
```

## Web Portal Endpoints

When `LiveWebKioskServer` is running on port `8765`, it serves the frontend at `/` and exposes JSON endpoints backed directly by `BookingEngine`:

* `GET /api/events?city=...&q=...` - List and filter shows by city or keyword
* `GET /api/seats?eventId=...` - Fetch the 2D seat grid, tier prices, and lock TTLs
* `GET /api/recommend?eventId=...&count=...` - Suggest contiguous best seats
* `POST /api/lock` - Atomically lock selected seats for 90 seconds
* `POST /api/book` - Complete idempotent checkout with snacks, promo code, and payment method
* `POST /api/cancel` and `POST /api/waitlist` - Cancel bookings and join the FIFO waitlist
* `POST /api/flash-sale` - Trigger a 25-thread concurrent booking stress test
* `GET /verify?token=...` - Verify a booking ID or `CHK-...` gate token for check-in

## Running the Project Locally

### Prerequisites

* Java Development Kit (JDK 17 or higher; tested on JDK 27)
* Windows Command Prompt or PowerShell (for the `.bat` scripts)

### Quick Start (Windows)

```bash
git clone https://github.com/Mithun-gowda-M/JAVA-MINI-PROJECT.git
cd "JAVA-MINI-PROJECT/first year"
```

Run any of the batch files:

* **Web Portal + Desktop Studio:** `run.bat` (opens `http://127.0.0.1:8765/` in your browser alongside the Swing window)
* **Terminal Menu:** `run-cli.bat`
* **OOP Showcase Only:** `run.bat --oop-demo`
* **Run Automated Tests:** `run-tests.bat`

### Manual Compile & Run (Any OS)

From inside the `first year` directory:

```bash
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out com.eventsphere.cli.Main
```

To run the 14 assertion-based tests manually:

```bash
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -ea -cp out com.eventsphere.EventSphereTestSuite
```

## Sample Data for Testing

* **Promo Codes:** `CAMPUS20` (20% off), `EARLY15` (15% off), `JAVA10` (10% off), `VIP25` (25% off)
* **Sample Attendees:**
  * `Mithun Gowda` (`StudentParticipant` - 25% off Tech/Workshops, 10% off other shows)
  * `Rakshita S` (`VipMemberParticipant` - 20% Obsidian privilege discount)
  * `Arjun Nair` (`GeneralParticipant` - loyalty points)

## Contributors

* **Mithun Gowda M** ([@Mithun-gowda-M](https://github.com/Mithun-gowda-M)) - Event and participant inheritance hierarchies, pricing strategies, custom exceptions, booking engine, seat locking, waitlist, flash-sale simulator, CLI, and test suite.
* **Rakshitha R** ([@rakshitha-205](https://github.com/rakshitha-205)) - Ticket and add-on models, payment and registration interfaces, idempotency registry, EventBus observers, persistence, BookMyShow-style web portal, SVG posters, QR ticket generator, and Swing UI.

More details on individual packages are in [`first year/docs/CONTRIBUTIONS.md`](first%20year/docs/CONTRIBUTIONS.md).
