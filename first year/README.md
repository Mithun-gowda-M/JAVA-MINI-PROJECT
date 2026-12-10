# EventSphere (Source Folder)

This folder contains the source code, tests, and Windows launch scripts for **EventSphere**, our 1st-year Java mini project (Topic 16: *Event Management and Ticket Booking System*).

For the full project overview, architecture notes, and REST API list, see the main [`README.md`](../README.md) at the repository root.

## Running on Windows

* `run.bat` - Compiles the project and opens the Swing Desktop Studio along with the local Web Portal (`http://127.0.0.1:8765/`)
* `run-cli.bat` - Runs the interactive terminal menu (`--cli`)
* `run.bat --oop-demo` - Prints the OOP inheritance, dynamic dispatch, and interface demo in the terminal
* `run-tests.bat` - Compiles `src/` and `test/` and runs all 14 tests in `EventSphereTestSuite`

## Summary of What Is Implemented

* **Event & Participant OOP Design**: `AbstractEvent` -> `LivePerformanceEvent` -> `ConcertEvent`, `DramaTheatreEvent`, `TechConferenceEvent`, along with `MovieScreeningEvent`, `SportsMatchEvent`, `WorkshopEvent`, and `Participant` subclasses (`StudentParticipant`, `VipMemberParticipant`, `GeneralParticipant`).
* **Event-Aware Seating Pricing**: Movies and Stage Drama price front screen-side rows as `ECONOMY` and back balcony rows as `PLATINUM`; Concerts, Sports, Summits, and Workshops price front stage rows as `PLATINUM`.
* **Interfaces & Patterns**: `Registrable`, `PaymentMethod`, `Auditable`, `Refundable`, `EventFactory`, `PricingStrategy`, and `EventBus` observers.
* **Booking & Concurrency**: 90-second atomic multi-seat holds (`SeatLockManager` with `ScheduledExecutorService`), `IdempotencyRegistry`, `WaitlistManager`, and 25-thread `FlashSaleSimulator`.

## Contributors

* **Mithun Gowda M** ([@Mithun-gowda-M](https://github.com/Mithun-gowda-M))
* **Rakshitha R** ([@rakshitha-205](https://github.com/rakshitha-205))

See [`docs/CONTRIBUTIONS.md`](docs/CONTRIBUTIONS.md) for the package-level summary.
