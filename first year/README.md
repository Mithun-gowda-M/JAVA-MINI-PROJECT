# EventSphere Studio — BookMyShow-Grade Event & Ticket Booking System (Topic #16)

A **100% Pure Java (JDK 27 Standard Library)** Event Management, Cinema, Theatre & Ticket Booking Studio inspired by BookMyShow, PVR, and INOX—built with zero external JARs or frameworks.

> For the complete plain-English walkthrough, architecture diagrams, class/method guide, and team contribution details, see the root [`README.md`](../README.md).

## Quick Launch Commands (Windows)

- **Web Portal + Desktop Studio:** Double-click `run.bat` (opens `http://127.0.0.1:8765/` + Desktop Studio).
- **Interactive Terminal Mode:** Double-click `run-cli.bat`.
- **OOP Showcase Demo:** Run `run.bat --oop-demo`.
- **14 Automated Test Suites:** Double-click `run-tests.bat`.

## Key Highlights

- **2-Step Customer Flow:** Event Info, Timings, Age Restriction & Safety Guidelines popup before Seat Selection.
- **Event-Aware Seat Pricing (`isFrontRowPremium`):** Cinema & Theatre price elevated back/balcony rows as Platinum and front screen rows as Economy; Concerts & Sports price front stage rows as Platinum VIP and back rows as Economy.
- **BookMyShow Concurrency Engine:** Atomic multi-seat locking with 90s TTL auto-expiry reaper (`SeatLockManager`), idempotent checkout (`IdempotencyRegistry`), FIFO waitlist (`WaitlistManager`), `EventBus` observers, and 25-thread flash-sale stress testing.
- **3 Interfaces + Multi-Level Abstract Hierarchy:** `Registrable`, `PaymentMethod`, `Auditable`, `Refundable`, `AbstractEvent -> LivePerformanceEvent -> ConcertEvent / DramaTheatreEvent / TechConferenceEvent`, `MovieScreeningEvent`, `SportsMatchEvent`, `WorkshopEvent`, and `Participant` subclasses.

## Team Contributions

- **Mithun Gowda M** (`@Mithun-gowda-M`) — Event & Participant OOP hierarchies, Pricing Strategies, Exception handling, `BookingEngine`, Seat Locking, Waitlist, Flash-Sale Simulator, CLI, and Automated Test Suite.
- **Rakshitha R** (`@rakshitha-205`) — Ticket & Add-on models, Payment & Registration interfaces, `EventBus` notifications, Persistence, BookMyShow-style Web Portal + SVG Posters + QR E-Tickets, Java2D Swing Studio UI, and launchers.

See [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md) for the full module breakdown.
