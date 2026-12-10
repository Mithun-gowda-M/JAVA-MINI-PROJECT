# Project Contributions

EventSphere was built by **Mithun Gowda M** and **Rakshitha R** for our 1st-year Java mini project.

## Mithun Gowda M ([@Mithun-gowda-M](https://github.com/Mithun-gowda-M))

* **`com.eventsphere.exception`**: Custom checked exceptions (`EventSphereException`, `EventCapacityFullException`, `SeatAlreadyBookedException`, `PaymentFailedException`, `InvalidPromoCodeException`).
* **`com.eventsphere.model.event`**: `AbstractEvent`, `LivePerformanceEvent`, `ConcertEvent`, `DramaTheatreEvent`, `TechConferenceEvent`, `SportsMatchEvent`, `WorkshopEvent`, `MovieScreeningEvent`, and `EventFactory`.
* **`com.eventsphere.model.participant`**: `Participant`, `StudentParticipant`, `VipMemberParticipant`, and `GeneralParticipant`.
* **`com.eventsphere.pricing`**: `PricingStrategy`, `StandardPricingStrategy`, `DemandSurgePricingStrategy`, and `EarlyBirdPricingStrategy`.
* **`com.eventsphere.service`**: `BookingEngine`, `SeatLockManager`, `WaitlistManager`, `PromoEngine`, `FlashSaleSimulator`, and `OopTraceLogger`.
* **`com.eventsphere.cli` & `test`**: `Main`, `ConsoleRunner`, `OopShowcaseRunner`, and `EventSphereTestSuite`.

## Rakshitha R ([@rakshitha-205](https://github.com/rakshitha-205))

* **`com.eventsphere.model.ticket`**: `TicketCategory`, `SeatTier`, `SeatStatus`, `Seat`, `SeatLock`, `BookingStatus`, `Booking`, `PriceBreakdown`, and `AddOnItem`.
* **`com.eventsphere.payment`**: `PaymentMethod`, `Auditable`, `Refundable`, `Registrable`, `UpiPayment`, `CreditCardPayment`, `CampusWalletPayment`, and `IdempotencyRegistry`.
* **`com.eventsphere.notify`**: `BookingNotification`, `BookingObserver`, `EventBus`, `EmailNotificationObserver`, and `SmsNotificationObserver`.
* **`com.eventsphere.service` & `com.eventsphere.web`**: `PersistenceService`, `HtmlTicketGenerator`, `WebPosterRenderer`, `WebPortalAssets`, and `LiveWebKioskServer`.
* **`com.eventsphere.ui`**: `EventSphereFrame`, `EventCatalogPanel`, `SeatMapPanel`, `TicketPassDialog`, `AnalyticsPanel`, `OopInspectorPanel`, `ModernComponents`, and `ThemePalette`.
* **Scripts & Docs**: `run.bat`, `run-cli.bat`, `run-tests.bat`, `README.md`, and `docs/CONTRIBUTIONS.md`.
