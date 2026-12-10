# EventSphere Studio — BookMyShow-Grade Event & Ticket Booking System (Topic #16)

A **100% Pure Java (JDK 27 Standard Library)** Event Management, Cinema, Theatre & Ticket Booking Studio inspired by BookMyShow's real-world Java architecture—built with zero external JARs or frameworks.

## Standout Architecture & Patterns

1. **BookMyShow-Inspired Concurrency & Locking:**
   - **Atomic Multi-Seat Cart Locking + TTL Reaper (`SeatLockManager`):** Hold multiple seats (`AVAILABLE -> LOCKED`) atomically with `ReentrantLock` + a daemon `ScheduledExecutorService` TTL reaper that automatically releases abandoned holds (`LOCKED -> AVAILABLE`) and notifies the waitlist.
   - **Idempotent Checkout (`IdempotencyRegistry`):** Prevents duplicate charges on repeated checkout submissions.
   - **FIFO Waitlist Queue (`WaitlistManager` via `ConcurrentLinkedQueue`):** Automatically promotes and alerts the next queued attendee when a seat is cancelled or a hold expires.
   - **Flash-Sale Stress Test (`FlashSaleSimulator`):** Launches 25 concurrent buyer threads racing for seats in real time with zero double-bookings.
2. **Classic & Modern Java Design Patterns:**
   - **Multi-level Abstract Class Hierarchy:** `AbstractEvent` -> `LivePerformanceEvent` -> `ConcertEvent`, `DramaTheatreEvent`, `TechConferenceEvent`, plus `MovieScreeningEvent` (IMAX 3D / Dolby Atmos), `SportsMatchEvent`, and `WorkshopEvent` (`super(...)` chaining, `final` template methods, `abstract` pricing, `toString()`).
   - **Event-Aware Front-vs-Back Seat Pricing (`isFrontRowPremium`):** Cinema & Theatre price front screen/stage rows as Economy and elevated back/balcony rows as Platinum; Concerts, Sports & Live Shows price front stage rows as Platinum VIP and back rows as Economy.
   - **Factory & Strategy Patterns:** `EventFactory` + pluggable `PricingStrategy` (`StandardPricingStrategy`, `DemandSurgePricingStrategy`, `EarlyBirdPricingStrategy`).
   - **Observer EventBus:** `EventBus` dispatching `BookingNotification` Java `record`s to `EmailNotificationObserver` & `SmsNotificationObserver`.
   - **Multiple Interfaces & `default` Methods:** `Registrable`, `PaymentMethod`, `Auditable`, `Refundable` implemented across `UpiPayment`, `CreditCardPayment`, and `CampusWalletPayment`.
3. **Three Execution Modes (BookMyShow Web Portal + Desktop GUI + CLI):**
   - **Warm Indian BookMyShow Web Experience (`http://127.0.0.1:8765/`):** Pure-Java `com.sun.net.httpserver.HttpServer` serving an interactive customer portal with 2-step **Safety Guidelines & Age Restrictions → Seat Map**, bespoke Base64 SVG posters, Smart Seat Recommender, Snacks/Merch Add-Ons, Printable QR E-Tickets, and an Organizer & OOP Lab tab.
   - **Java2D Swing Studio (`run.bat`):** City & search filters, multi-seat interactive stage map with live TTL countdowns, Java2D Digital E-Ticket Pass, live analytics charts, and OOP & Concurrency Lab.
   - **Console & OOP Showcase (`run-cli.bat`, `run.bat --oop-demo`):** Full terminal demo & 14-suite assertion test runner (`run-tests.bat`).

## Team

- **Mithun Gowda M** (`Mithun-gowda-M`) — 33 Java files
- **Rakshita S** (`rakshitha-205`) — 34 Java files + launchers/docs

See [TEAM_SPLIT.md](docs/TEAM_SPLIT.md) for exact module ownership.
