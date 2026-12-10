# Team Contributions — EventSphere Studio

EventSphere was designed and built collaboratively by **Mithun Gowda M** and **Rakshitha R**.

## Module Breakdown

### Mithun Gowda M (`@Mithun-gowda-M`)

Core OOP Domain, Pricing Engine, Concurrency, CLI & Automated Tests:

- **Custom Exceptions (`com.eventsphere.exception`)**
  - `EventSphereException.java`, `EventCapacityFullException.java`, `SeatAlreadyBookedException.java`, `PaymentFailedException.java`, `InvalidPromoCodeException.java`
- **Event Inheritance & Factory (`com.eventsphere.model.event`)**
  - `AbstractEvent.java`, `LivePerformanceEvent.java`, `ConcertEvent.java`, `DramaTheatreEvent.java`, `TechConferenceEvent.java`, `SportsMatchEvent.java`, `WorkshopEvent.java`, `MovieScreeningEvent.java`, `EventFactory.java`
- **Participant Hierarchy (`com.eventsphere.model.participant`)**
  - `Participant.java`, `StudentParticipant.java`, `VipMemberParticipant.java`, `GeneralParticipant.java`
- **Dynamic Pricing Strategies (`com.eventsphere.pricing`)**
  - `PricingStrategy.java`, `StandardPricingStrategy.java`, `DemandSurgePricingStrategy.java`, `EarlyBirdPricingStrategy.java`
- **Core Services, Recommender & Concurrency (`com.eventsphere.service`)**
  - `OopTraceLogger.java`, `PromoEngine.java`, `SeatLockManager.java`, `WaitlistManager.java`, `BookingEngine.java`, `FlashSaleSimulator.java`
- **CLI, Entry & Automated Verification (`com.eventsphere.cli` & `test`)**
  - `Main.java`, `ConsoleRunner.java`, `OopShowcaseRunner.java`, `EventSphereTestSuite.java`

### Rakshitha R (`@rakshitha-205`)

Tickets, Payment Interfaces, EventBus Notifications, Web Portal & Java2D Studio UI:

- **Ticket, Seat, Lock & Add-On Models (`com.eventsphere.model.ticket`)**
  - `TicketCategory.java`, `SeatTier.java`, `SeatStatus.java`, `Seat.java`, `SeatLock.java`, `BookingStatus.java`, `Booking.java`, `PriceBreakdown.java`, `AddOnItem.java`
- **Payment, Registration & Idempotency (`com.eventsphere.payment`)**
  - `PaymentMethod.java`, `Auditable.java`, `Refundable.java`, `Registrable.java`
  - `UpiPayment.java`, `CreditCardPayment.java`, `CampusWalletPayment.java`, `IdempotencyRegistry.java`
- **Observer EventBus (`com.eventsphere.notify`)**
  - `BookingNotification.java`, `BookingObserver.java`, `EventBus.java`, `EmailNotificationObserver.java`, `SmsNotificationObserver.java`
- **Persistence, SVG Posters & BookMyShow Web Portal (`com.eventsphere.service` & `com.eventsphere.web`)**
  - `PersistenceService.java`, `HtmlTicketGenerator.java`, `WebPosterRenderer.java`, `WebPortalAssets.java`, `LiveWebKioskServer.java`
- **Java2D Swing Studio UI (`com.eventsphere.ui.*`)**
  - `ThemePalette.java`, `ModernComponents.java`, `SeatMapPanel.java`, `TicketPassDialog.java`
  - `EventCatalogPanel.java`, `AnalyticsPanel.java`, `OopInspectorPanel.java`, `EventSphereFrame.java`
- **Launchers & Documentation**
  - `run.bat`, `run-cli.bat`, `run-tests.bat`, `README.md`, `docs/CONTRIBUTIONS.md`
