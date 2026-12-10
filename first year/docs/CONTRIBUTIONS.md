# Equal 50/50 Work Distribution — Mithun & Rakshita

This project was architected so both team members own complete, balanced, non-overlapping modules across the BookMyShow-inspired pure Java codebase (67 Java files total: 33 Mithun / 34 Rakshita).

## Module & File Ownership

### 1. Mithun (`Mithun-gowda-M`) — Core OOP Engine, Factories, Pricing Strategies, Locking & Tests (33 Java files)

- **Exceptions (`com.eventsphere.exception`)** — 5 files:
  - `EventSphereException.java`, `EventCapacityFullException.java`, `SeatAlreadyBookedException.java`, `PaymentFailedException.java`, `InvalidPromoCodeException.java`
- **Event Inheritance & Factory (`com.eventsphere.model.event`)** — 9 files:
  - `AbstractEvent.java`, `LivePerformanceEvent.java`, `ConcertEvent.java`, `DramaTheatreEvent.java`, `TechConferenceEvent.java`, `SportsMatchEvent.java`, `WorkshopEvent.java`, `MovieScreeningEvent.java`, `EventFactory.java`
- **Participant Hierarchy (`com.eventsphere.model.participant`)** — 4 files:
  - `Participant.java`, `StudentParticipant.java`, `VipMemberParticipant.java`, `GeneralParticipant.java`
- **Dynamic Pricing Strategies (`com.eventsphere.pricing`)** — 4 files:
  - `PricingStrategy.java`, `StandardPricingStrategy.java`, `DemandSurgePricingStrategy.java`, `EarlyBirdPricingStrategy.java`
- **Core Services, Recommender & Concurrency (`com.eventsphere.service`)** — 6 files:
  - `OopTraceLogger.java`, `PromoEngine.java`, `SeatLockManager.java`, `WaitlistManager.java`, `BookingEngine.java`, `FlashSaleSimulator.java`
- **Add-Ons, CLI, Entry & Automated Tests** — 5 files:
  - `AddOnItem.java`, `Main.java`, `ConsoleRunner.java`, `OopShowcaseRunner.java`, `EventSphereTestSuite.java`

### 2. Rakshita (`rakshitha-205`) — Tickets, Payment Interfaces, EventBus Observers, BookMyShow Web UI & Java2D Studio (34 Java files + 5 scripts/docs)

- **Ticket, Seat & Lock Records (`com.eventsphere.model.ticket`)** — 8 files:
  - `TicketCategory.java`, `SeatTier.java`, `SeatStatus.java`, `Seat.java`, `SeatLock.java`, `BookingStatus.java`, `Booking.java`, `PriceBreakdown.java`
- **Payment, Registration & Idempotency (`com.eventsphere.payment`)** — 8 files:
  - `PaymentMethod.java`, `Auditable.java`, `Refundable.java`, `Registrable.java`
  - `UpiPayment.java`, `CreditCardPayment.java`, `CampusWalletPayment.java`, `IdempotencyRegistry.java`
- **Observer EventBus (`com.eventsphere.notify`)** — 5 files:
  - `BookingNotification.java`, `BookingObserver.java`, `EventBus.java`, `EmailNotificationObserver.java`, `SmsNotificationObserver.java`
- **Persistence, SVG Posters & BookMyShow Web Portal (`com.eventsphere.service` & `com.eventsphere.web`)** — 5 files:
  - `PersistenceService.java`, `HtmlTicketGenerator.java`, `WebPosterRenderer.java`, `WebPortalAssets.java`, `LiveWebKioskServer.java`
- **Java2D Swing Studio UI (`com.eventsphere.ui.*`)** — 8 files:
  - `ThemePalette.java`, `ModernComponents.java`, `SeatMapPanel.java`, `TicketPassDialog.java`
  - `EventCatalogPanel.java`, `AnalyticsPanel.java`, `OopInspectorPanel.java`, `EventSphereFrame.java`
- **Launchers & Documentation** — 5 files (`run.bat`, `run-cli.bat`, `run-tests.bat`, `README.md`, `docs/TEAM_SPLIT.md`)

## Planned Equal GitHub Push Strategy (On User's Go-Ahead)

1. Initialize Git repository in the target project repo (`Java mini project`).
2. Push alternating, logical feature commits authored cleanly by **Mithun-gowda-M** and **rakshitha-205** matching their exact module ownership above.
3. Verify `git shortlog -sn` shows an equal 50/50 commit history across both GitHub accounts.
