# Task 16A — Cart, Checkout, Orders, and Inventory Reservations Backend: Implementation Report

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-016A |
| Title | Task 16A Backend Implementation Report |
| Version | 1.0 |
| Status | Draft — for project owner review |
| Date | 2026-12-08 |
| Baseline | Commit `14b57d0` (Task 15A, accepted for continued development); Task 16A changes are uncommitted |
| Scope | Backend only: shopping cart, checkout, order placement and management, inventory reservations, the fulfillment settings they need (service areas, pickup location), and saved customer addresses. No frontend, payment, CI/CD, AWS, or delivery, pickup, cancellation, and return workflows |
| Related documents | [API_SPECIFICATION.md](../07-api/API_SPECIFICATION.md) Section 7C, [DATA_DICTIONARY.md](../05-database/DATA_DICTIONARY.md) Section 6.3, [DATABASE_DESIGN.md](../05-database/DATABASE_DESIGN.md) Section 9.11, [CORE_WORKFLOWS.md](../06-workflows/CORE_WORKFLOWS.md) Section 6A, [SECURITY_ARCHITECTURE.md](../04-system-architecture/SECURITY_ARCHITECTURE.md) Section 15B, [TESTING_STRATEGY.md](TESTING_STRATEGY.md) Section 9C, [PROJECT_STATUS.md](../PROJECT_STATUS.md) Section 17 |

## 1. Summary

Task 16A implements the commercial core of the backend on the Task 15A catalog and inventory:

- **Cart:** guest and customer carts, rechecked against the catalog and stock on every view; guest carts merged at sign-in; 30-day retention.
- **Checkout:** fulfillment options, a quote that writes nothing, and atomic order placement with one order per purchase attempt.
- **Orders:** immutable snapshots of lines, prices, address, and contact; separate order and payment states; history; customer and staff views; staff confirmation (SM-02 PLACED to CONFIRMED).
- **Reservations:** all-or-nothing reservation at placement under row locks taken in one global order, so stock is never oversold; release and consumption services for the later fulfillment and cancellation workflows.
- **Settings and addresses:** service areas, the pickup location, and customers' saved addresses.
- **Messages:** registered customers are emailed when an order is placed and confirmed.

There are 26 endpoints (21 from the catalogue, 5 added), six migrations, and no new dependency.

Verification passed locally: `./mvnw -B -ntp verify` exited 0 with **293 tests (90 unit, 203 integration), 0 failures, 0 skipped**. The migrations also upgraded the local development database in place, and the running backend answered its health check. Remote CI was not run (deferred by the project owner).

Owner decisions of 2026-12-08 applied here (Section 7):

- Free delivery (UBD-14).
- Staff confirmation of cash orders (UBD-56).
- 30-day carts merged at sign-in (UBD-58).
- Contact details are a name and a phone number.

## 2. Requirements Traceability

| Requirement | Implementation | Test |
|---|---|---|
| FR-CHK-001, RULE-CART-004 | Add to cart; the same SKU increases its line | `CheckoutIT.aGuestCartLivesInAnHttpOnlyCookieAndShowsAvailability` |
| FR-CHK-002, RULE-CART-005 | Change quantity (0 removes), remove, clear | same |
| FR-CHK-003, FR-CHK-004 | Every cart view rechecks purchasability, price, and stock; issues `NOT_PURCHASABLE`, `OUT_OF_STOCK`, `QUANTITY_EXCEEDS_AVAILABLE`, `PRICE_CHANGED`; nothing removed silently | `CheckoutIT.aChangedPriceIsNeverChargedWithoutReconfirmation`, `anOrderIsReservedInFullOrNotAtAll` |
| FR-CHK-005, UBD-58 | Guest cart cookie; merge at sign-in; 30-day purge | `CheckoutIT.aGuestCartIsMergedIntoTheAccountCartAtSignIn`, `cartsUnchangedForThirtyDaysArePurged` |
| RULE-CART-007 | A cart reserves nothing | `CheckoutIT.aQuoteRecalculatesWithoutWriting` |
| FR-CHK-006 | Guest checkout; saved addresses for customers | `CheckoutIT.aGuestPlacesADeliveryOrderAtomically`, `aCustomerCanOrderToASavedAddress` |
| FR-CHK-007 | Contact name and Cambodian phone, normalized to E.164 | `OrderRulesTest.contactNeedsANameAndACambodianPhone`, `CheckoutIT.placementValidatesEveryInput` |
| FR-CHK-008, FR-CHK-009, FR-DLV-001 | Service areas by province and optional districts; outside an area answers `AREA_NOT_SERVED` and pickup is offered | `FulfillmentSettingsIT.serviceAreasMatchProvincesAndOptionallyDistricts`, `CheckoutIT.placementValidatesEveryInput` |
| FR-CHK-010 to FR-CHK-012 | Options: only configured methods are available | `CheckoutIT.optionsOfferFreeDeliveryWithCashAndPickupWithPayment` |
| FR-CHK-013, FR-CHK-014 | Quote without writing | `CheckoutIT.aQuoteRecalculatesWithoutWriting` |
| FR-CHK-015 | Server-side totals; the confirmed total must match exactly, else 422 `PRICE_CHANGED` with the new quote | `CheckoutIT.aChangedPriceIsNeverChargedWithoutReconfirmation`, `OrderRulesTest.theConfirmedTotalMustMatchExactlyAndInUsd` |
| FR-CHK-017, NFR-REL-001 | One transaction: order, lines, address, payment, history, reservations, audit, outbox message | `CheckoutIT.aGuestPlacesADeliveryOrderAtomically`, `anOrderIsReservedInFullOrNotAtAll` |
| FR-CHK-018 | `Idempotency-Key` required; replay returns the same order; reuse with another body answers 422 | `CheckoutIT.theSameSubmissionCreatesOneOrder`, `concurrentDuplicateSubmissionsCreateOneOrder` |
| FR-CHK-020, UBD-22 | No discount, no tax: totals are subtotal plus delivery charge | `OrderRulesTest.totalsAreExactWithoutRounding` |
| FR-ORD-001, RULE-GST-005 | Reference of 10 random Crockford characters, shown `XXXX-XXXX-XX` | `OrderRulesTest.referencesAreTenCrockfordCharactersShownInThreeGroups` |
| FR-ORD-002, FR-ORD-009 | Line, address, contact, and price snapshots; snapshot tables cannot be updated or deleted | `CheckoutIT.orderSnapshotsAndHistoryCannotBeChangedOrDeleted`, `FlywayMigrationIT.orderSnapshotsAreAppendOnly…` |
| FR-ORD-004, RULE-ORD-014 | SM-02 transitions only; final states have no exit | `OrderRulesTest.onlyApprovedTransitionsExist`, `finalStatesHaveNoWayOut` |
| FR-ORD-005, UBD-56 | Staff confirmation with `If-Match` | `CheckoutIT.staffFindAndConfirmPlacedOrders` |
| FR-ORD-006, FR-ORD-007, FR-ORD-012 | Separate order and payment states; history | `CheckoutIT.customersSeeOnlyTheirOwnOrders`, `staffFindAndConfirmPlacedOrders` |
| FR-ORD-010 | Staff search: reference, state, customer, method, phone, placed range, sort | `CheckoutIT.staffFindAndConfirmPlacedOrders` |
| FR-ACC-006 | Saved addresses (EP-ACC-04 to EP-ACC-07) | `CustomerAddressIT` |
| FR-ACC-007, FR-STO-006 | Own orders only; others answer 404 | `CheckoutIT.customersSeeOnlyTheirOwnOrders` |
| FR-INV-015, RULE-RSV-004 | Reserve every line in full at placement or fail the placement | `CheckoutIT.anOrderIsReservedInFullOrNotAtAll` |
| FR-INV-016, NFR-INT-001 | No oversell under concurrency; deterministic lock order | `CheckoutIT.theLastUnitIsSoldOnceUnderConcurrentPlacement`, `crossingOrdersLockInOneOrderAndNeitherOversells` |
| FR-INV-017, SM-04, NFR-INT-005 | A reservation ends once: consumed or released, enforced by a trigger | `CheckoutIT.reservationsEndOnceByReleaseOrConsumption` |
| FR-INV-020 | Cash orders have no reservation expiry | `ReservationService` (no expiry job) |
| FR-INV-005, EP-INV-04 | Reservation list per SKU; the ledger check also compares balances with active reservations | `CheckoutIT.reservationsEndOnceByReleaseOrConsumption`, `ledgerConsistent()` in the concurrency tests |
| FR-PAY-001, ADR-013 | Cash on delivery for delivery, pay at pickup for pickup; payment record `AWAITING_PAYMENT`; nothing is processed | `OrderRulesTest.eachFulfillmentMethodHasItsOfflinePaymentMethod`, `CheckoutIT.aPickupOrderTakesPaymentAtPickupOnly` |
| FR-PUP-002 | One active pickup location | `FulfillmentSettingsIT.thereIsAtMostOneActivePickupLocation` |
| FR-NOT-001 | Order placed and confirmed emails for customers, queued in the order's transaction | `OrderMessagesIT` |
| NFR-SEC (abuse) | Order placement 20 per 10 minutes per source; cart changes 300 per 10 minutes per source | `CheckoutIT.placementIsRateLimitedPerSource` |

## 3. Migrations

All migrations are new; no applied migration was changed.

| Version | Module | Content |
|---|---|---|
| `V202612081100` | configuration | `service_area` (code, bilingual name, definition with provinces and optional districts, active, version); `pickup_location` (bilingual name, address, collection hours; at most one active, by a partial unique index) |
| `V202612081110` | identity | `customer_address` (recipient, +855 phone check, address lines, default flag with one default per customer, version) |
| `V202612081115` | identity | Adds `ORDER_PLACEMENT_SOURCE` and `CART_CHANGE_SOURCE` to the `request_throttle` scope check (drop and re-add of the constraint) |
| `V202612081120` | cart | `cart` (exactly one owner: customer or guest token HMAC; locale; last activity) and `cart_item` (one line per SKU, quantity 1 to 999, price last seen) |
| `V202612081130` | ordering | `customer_order`, `order_line`, `order_address`, `order_payment`, `order_lifecycle_event` with state, amount, and consistency checks; the lifecycle event table is append-only by trigger |
| `V202612081140` | inventory | `inventory_reservation` with a guard trigger: no deletion, no change after a final state, only state and end fields may change |

`afterMigrate__grants.sql` revokes `UPDATE`, `DELETE`, and `TRUNCATE` on `order_line`, `order_address`, and `order_lifecycle_event`, and `DELETE` and `TRUNCATE` on `customer_order`, `order_payment`, and `inventory_reservation`, from the runtime role.

The upgrade was verified three ways:

- From Task 13, Milestone 1, and Task 15A schemas (`DatabaseUpgradeIT`, three tests).
- On a clean install (`FlywayMigrationIT`).
- On the local development database, which moved from `202612070910` to `202612081140` in one run.

## 4. Module Boundaries

Spring Modulith verifies every dependency (`ModularityTest`, 3 tests, passed).

| Module | New public API | Depends on |
|---|---|---|
| `cart` | `Carts` (resolve owner and merge, read, lock for checkout, remove ordered lines), `CartOwner` | shared, identity, configuration, catalog, inventory |
| `ordering` | `OrderPlaced`, `OrderConfirmed` (events), `OrderQuery` (summary for later modules) | shared, audit, access, identity, configuration, catalog, inventory, cart |
| `inventory` | `InventoryReservations` (reserve, release, consume, list), `StockAvailability` | unchanged |
| `configuration` | `FulfillmentConfiguration` (areas, area matching, pickup location, delivery charge) | unchanged |
| `identity` | `CustomerDirectory` (saved address, contact for messages), `RequestLimits` | unchanged |
| `catalog` | `CatalogQuery.display` and `SkuDisplay` (slug, option labels, image) | unchanged |
| `notification` | `OrderMessages` listener (internal) | unchanged (already allowed `ordering`) |
| `shared` | `CambodianPhones`, `CambodianAddress`; lock failures map to 503 `TRY_AGAIN` | — |

Ordering never reads inventory tables: it calls `InventoryReservations`. The reservation table has no foreign key to orders because the two belong to different modules; it holds the order and line identifiers.

## 5. Endpoint Inventory

| # | Method | Path | Catalogue | Access |
|---|---|---|---|---|
| 1 | GET | `/api/v1/store/cart` | EP-CRT-01 | Visitor (session or cart cookie) |
| 2 | POST | `/api/v1/store/cart/items` | EP-CRT-02 | Visitor |
| 3 | PATCH | `/api/v1/store/cart/items/{id}` | EP-CRT-03 | Cart owner |
| 4 | DELETE | `/api/v1/store/cart/items/{id}` | EP-CRT-04 | Cart owner |
| 5 | DELETE | `/api/v1/store/cart` | Added | Cart owner |
| 6 | GET | `/api/v1/store/checkout/options` | EP-CHK-01 | Visitor |
| 7 | POST | `/api/v1/store/checkout/quotes` | EP-CHK-02 | Cart owner |
| 8 | POST | `/api/v1/store/orders` | EP-CHK-03 | Cart owner; `Idempotency-Key` |
| 9 | GET | `/api/v1/store/orders` | EP-ORD-01 | Customer |
| 10 | GET | `/api/v1/store/orders/{reference}` | EP-ORD-02 | Customer, owner (404 otherwise) |
| 11 | GET | `/api/v1/store/orders/{reference}/history` | Added | Customer, owner |
| 12 | GET | `/api/v1/admin/orders` | EP-ORD-05 | `ORDER_VIEW` |
| 13 | GET | `/api/v1/admin/orders/{reference}` | EP-ORD-06 | `ORDER_VIEW` |
| 14 | GET | `/api/v1/admin/orders/{reference}/history` | Added | `ORDER_VIEW` |
| 15 | POST | `/api/v1/admin/orders/{reference}/confirmation` | EP-ORD-07 | `ORDER_MANAGE`; `If-Match` |
| 16 | GET | `/api/v1/admin/service-areas` | EP-CFG-03 | `SETTINGS_MANAGE` |
| 17 | POST | `/api/v1/admin/service-areas` | EP-CFG-04 | `SETTINGS_MANAGE` |
| 18 | PUT | `/api/v1/admin/service-areas/{id}` | EP-CFG-05 | `SETTINGS_MANAGE`; `If-Match` |
| 19 | GET | `/api/v1/admin/pickup-locations` | Added | `SETTINGS_MANAGE` |
| 20 | POST | `/api/v1/admin/pickup-locations` | EP-CFG-06 | `SETTINGS_MANAGE` |
| 21 | PUT | `/api/v1/admin/pickup-locations/{id}` | EP-CFG-07 | `SETTINGS_MANAGE`; `If-Match` |
| 22 | GET | `/api/v1/store/account/addresses` | EP-ACC-04 | Customer |
| 23 | POST | `/api/v1/store/account/addresses` | EP-ACC-05 | Customer |
| 24 | PUT | `/api/v1/store/account/addresses/{id}` | EP-ACC-06 | Customer, owner; `If-Match` |
| 25 | DELETE | `/api/v1/store/account/addresses/{id}` | EP-ACC-07 | Customer, owner |
| 26 | GET | `/api/v1/admin/inventory/{skuId}/reservations` | Added (completes EP-INV-02) | `INVENTORY_VIEW` |

## 6. Permission Changes

None. The existing permissions cover every endpoint:

- `ORDER_VIEW`: held by the Order Manager and Customer Support reference roles.
- `ORDER_MANAGE`: held by the Order Manager reference role only.
- `SETTINGS_MANAGE` (Administrator) and `INVENTORY_VIEW`: unchanged holders.

The Business Owner and Administrator reference roles hold no order permission (BA-003, proposed). An owner who wants to see orders needs an order role assigned through the existing access-approval flow; no role was changed here.

Customer access needs the customer session authority. Guests are identified by the cart cookie only.

## 7. Policy Decisions

### 7.1 Owner Decisions (2026-12-08)

| Item | Decision | Effect |
|---|---|---|
| UBD-14 Delivery charge | Free delivery for now | The delivery charge is USD 0.00 with basis `FREE_DELIVERY`; it is a decision, not a missing value. The `delivery.pricing` setting stays read-only and is described as this decision. A later charge needs a new decision and change |
| UBD-56 Order confirmation | Staff confirm | Cash-on-delivery and pay-at-pickup orders stay `PLACED` until a user with `ORDER_MANAGE` confirms them (EP-ORD-07) |
| UBD-58 Cart retention | 30 days, merge at sign-in | Carts unchanged for 30 days are deleted by a daily job; a guest cart is merged into the account cart at the next cart or checkout request after sign-in (same SKU: quantities added, at most 999), then deleted |
| Contact details | Name and phone | Both required; no email is collected at checkout |

### 7.2 Approved Requirements Applied

- Guest checkout (FR-CHK-006).
- Reservation at placement, all or nothing (FR-INV-015, RULE-RSV-004).
- No expiry for cash orders (FR-INV-020).
- USD only (UBD-10); no tax (UBD-22); no discounts (FR-CHK-020).
- Offline payment methods per FR-PAY-001.

### 7.3 Open Questions (not decided; nothing invented)

| Item | Current behaviour |
|---|---|
| UBD-13 Service areas | No area is created by a migration. Delivery is unavailable (`NOT_CONFIGURED`) until staff add one |
| UBD-32 Pickup location details | No location is created. Pickup is unavailable until staff add one |
| UBD-25 SMS or messaging channel | Guests receive no message; they see the reference on the confirmation page. Guest order lookup (EP-GST) needs this channel and is not built |
| UBD-29 Terms acceptance | `termsRequired` is false; an accepted flag is stored if sent |
| UBD-63 Delivery estimate | `estimate` is null |
| UBD-19 Offline payment recording | EP-ORD-11 not built; payment stays `AWAITING_PAYMENT` |
| Technical limits | Quantity 1 to 999 per line, 100 lines per cart, 20 saved addresses: overflow and abuse guards, not business rules |

## 8. Transaction Boundaries

| Operation | Transaction | Notes |
|---|---|---|
| Cart change | One per request | The cart row is locked first (`FOR UPDATE`) |
| Sign-in merge | Inside the first cart or checkout request after sign-in | Locks the guest cart, then the customer cart |
| Quote | Read-only | Writes nothing, reserves nothing |
| Placement | One transaction | Idempotency record, then: lock cart; reprice; insert order, lines, address, payment, history; reserve; audit; remove ordered cart lines; publish `OrderPlaced` (the outbox message is written by a synchronous listener in the same transaction). `lock_timeout` 5 seconds |
| Confirmation | One transaction | Order row locked; version checked; state, history, audit, and event together |
| Reservation release and consume | `MANDATORY`: always inside the caller's transaction | For the later fulfillment and cancellation workflows |

Retryable failures (lock timeout, deadlock, serialization failure) roll back and answer 503 `TRY_AGAIN` with `Retry-After: 1`. Because the idempotency record rolls back with them, the client resubmits with the same key and gets one order.

## 9. Concurrency Strategy

- **No oversell.** `inventory_balance` rows are locked with `SELECT … FOR UPDATE` before availability is checked, and the check and the reservation happen in the same transaction. Availability is `sellable − reserved`, and 0 while a sales hold is open.
- **Deterministic lock order.** Every multi-SKU operation locks balances sorted by SKU identifier text (the Task 15A `StockLedger.LOCK_ORDER`), so two orders with the same SKUs in opposite order queue instead of deadlocking (`crossingOrdersLockInOneOrderAndNeitherOversells`).
- **Duplicate submissions.** The idempotency record is inserted first. A concurrent duplicate waits on its unique key and then replays the committed result (`concurrentDuplicateSubmissionsCreateOneOrder`).
- **Same cart, different keys.** The cart row lock serializes them. The second placement finds the ordered lines gone and answers 404 `CART_NOT_FOUND`.
- **Several instances.** All coordination is in PostgreSQL (row locks, unique keys, the throttle table). Nothing depends on memory in one instance. The cart purge is a single `DELETE`, safe if several instances run it at once.
- **Reference collisions.** `ON CONFLICT DO NOTHING` with a new reference, up to 5 attempts. The transaction stays usable, which a failed insert would not allow.

## 10. Reservation Semantics (SM-04)

| From | To | Trigger | Stock effect |
|---|---|---|---|
| — | ACTIVE | Order placed | `reserved + q` (movement `RESERVE`) |
| ACTIVE | CONSUMED | Dispatched or collected (`consume`; called by fulfillment later) | `sellable − q`, `reserved − q` (movement `DEDUCT`) |
| ACTIVE | RELEASED | Cancelled, expired, or uncollected and cancelled (`release`; called by cancellation later) | `reserved − q` (movement `RELEASE`) |

- A reservation ends once. A second `consume` answers 409 `RESERVATION_ENDED`, and the refusal is audited. `release` of an order with no active reservation returns an empty list, so repeats are harmless.
- The database trigger refuses any change after a final state, and any deletion, whatever the code does.
- `EP-INV-04` (ledger check) also confirms that every balance's `reserved` equals the sum of its active reservations.
- Cash orders have no expiry (FR-INV-020); no expiry job exists.

## 11. Order Lifecycle (SM-02)

| From | To | Implemented in 16A | Who |
|---|---|---|---|
| — | PLACED | Yes | Customer or guest (placement) |
| PLACED | CONFIRMED | Yes | Staff with `ORDER_MANAGE` (UBD-56) |
| PLACED | EXPIRED | Checked by the state machine; no workflow (payment expiry applies to online payment, deferred) | — |
| PLACED, CONFIRMED, IN_FULFILLMENT | CANCELLED | Checked; workflow deferred (cancellation) | — |
| CONFIRMED | IN_FULFILLMENT | Checked; workflow deferred (fulfillment) | — |
| IN_FULFILLMENT | COMPLETED | Checked; workflow deferred | — |

Any other transition is refused (409 `INVALID_STATE`). Payment (SM-03) starts as `AWAITING_PAYMENT`. Every change is recorded in `order_lifecycle_event` (append-only) with its actor type, and staff actions are also audited.

## 12. Local Verification

All commands were run on 2026-12-08 on the development machine (macOS, Docker 29.9.2, Java 21).

| Check | Command | Result |
|---|---|---|
| Compile | `./mvnw -B -ntp -q compile` | exit 0 |
| Unit and Modulith tests (subset during development) | `./mvnw -B -ntp -q test -Dtest='OrderRulesTest,CartRulesTest,CambodianAddressTest,PhonesTest,ModularityTest'` | exit 0 (9 + 2 + 2 + 11 + 3) |
| Full backend verification | `cd backend && ./mvnw -B -ntp verify` | **exit 0; unit 90 tests, integration 203 tests; 0 failures, 0 errors, 0 skipped** |
| Clean install of all 20 migrations | `FlywayMigrationIT` (in the full run) | 13 tests passed |
| Upgrade from Task 13, Milestone 1, and Task 15A | `DatabaseUpgradeIT` (in the full run) | 3 tests passed |
| Upgrade of the local development database | `scripts/dev.sh migrate` | exit 0; from `202612070910` to `202612081140` |
| Runtime health | `APP_MEDIA_ROOT=$PWD/var/media scripts/dev.sh backend`, then `curl` | `/actuator/health` 200 `UP`; `/api/v1/store/checkout/options` 200; `/api/v1/store/cart` 200; unknown SKU 404 `SKU_NOT_PURCHASABLE`; anonymous `/api/v1/store/orders` and `/api/v1/admin/orders` 401. Stopped afterwards |

New and changed test classes in the full run:

| Class | Tests |
|---|---|
| `OrderRulesTest` (new, unit) | 9 |
| `CartRulesTest` (new, unit) | 2 |
| `CambodianAddressTest` (new, unit) | 2 |
| `CheckoutIT` (new) | 24 |
| `FulfillmentSettingsIT` (new) | 4 |
| `CustomerAddressIT` (new) | 2 |
| `OrderMessagesIT` (new, with Mailpit) | 1 |
| `InventoryIT` (changed) | 14 |
| `FlywayMigrationIT` (changed) | 13 |
| `DatabaseUpgradeIT` (changed) | 3 |
| `SecurityBoundaryIT` (changed) | 10 |

Changes to existing tests (none removed, weakened, or skipped):

- `InventoryIT` reserved stock by writing a `TEST_RESERVATION` movement directly. It now reserves through `InventoryReservations`, because the ledger check now compares reservations with balances.
- `FlywayMigrationIT` lists the new versions and tables, and adds a test for append-only order tables.
- `DatabaseUpgradeIT` expects 20 versions and adds an upgrade from Task 15A.
- `SecurityBoundaryIT` used `POST /api/v1/store/orders` as an example of a store path with no rule. That path now exists, so the CSRF test uses `/api/v1/store/reviews`, which still has no rule. The test's assertions are unchanged.

Frontend checks were not run: no frontend file changed.

### 12.1 Pre-existing Defect Found

`scripts/dev.sh backend` fails to start with the local profile:

```
Failed to bind properties under 'app.media.filesystem-root' to java.nio.file.Path
Value: "${APP_MEDIA_ROOT:../var/media}" (application-local.yml)
```

The relative default came with Task 15A. Task 15A's tests use the test profile, so they did not catch it. It was not changed here, to stay in scope.

- **Workaround:** set an absolute `APP_MEDIA_ROOT`, for example `APP_MEDIA_ROOT=$PWD/var/media scripts/dev.sh backend`.
- **Recommended fix:** set an absolute default in `scripts/dev.sh` (for example `export APP_MEDIA_ROOT="${APP_MEDIA_ROOT:-$ROOT/var/media}"`), or bind the property as a `String` and resolve it in code.

Production sets `APP_MEDIA_ROOT` explicitly, so it is unaffected.

## 13. Security Verification

| Control | Evidence |
|---|---|
| Object-level access (IDOR) | Other customers' orders and history answer 404; other carts' lines answer 404; saved addresses of others answer 404 and cannot be used at checkout (`customersSeeOnlyTheirOwnOrders`, `cartInputIsValidated`, `aCustomerCanOrderToASavedAddress`, `CustomerAddressIT`) |
| Price manipulation | Client totals are compared, never used; unknown request fields (`price`, `discount`, `fee`) answer 400; a lowered total answers 422 (`aChangedPriceIsNeverChargedWithoutReconfirmation`, `placementValidatesEveryInput`) |
| CSRF and origin | Cart changes without the token or from another origin answer 403 (`cartChangesNeedCsrfAndATrustedOrigin`) |
| Staff permissions | Confirmation without `ORDER_MANAGE` 403; order views without `ORDER_VIEW` 403; customer sessions get 401 on admin paths (`orderManagementNeedsOrderPermissions`) |
| Guest cart token | 256-bit random token in an `HttpOnly`, `Secure`, `SameSite=Lax`, `__Host-` cookie; only its keyed hash is stored; a forged or unknown token gets a fresh cart (`aForgedOrUnknownCartCookieGetsAFreshCart`) |
| Rate limits | Placement and cart changes per source, in PostgreSQL (`placementIsRateLimitedPerSource`) |
| Personal data | Contact details are not written to audit records or message payloads (`aGuestPlacesADeliveryOrderAtomically`, `OrderMessagesIT`); responses with personal data are `Cache-Control: no-store` |
| Immutability | Runtime role cannot update or delete snapshots and history, or delete orders and reservations; the reservation trigger and amount checks hold (`orderSnapshotsAndHistoryCannotBeChangedOrDeleted`) |

## 14. Limitations

- **Guests** cannot look up an order after leaving the confirmation page, because EP-GST needs a verification channel (UBD-25). They receive no message.
- **Pickup orders** show the current pickup location's name, address, and hours, not a snapshot of them. Only one location exists and its identifier is stored, so a later edit changes what old orders show.
- **Fulfillment state** is shown as null until the fulfillment module exists. `OrderConfirmed` is published for it, but nothing consumes it yet.
- **Customers cannot cancel orders yet.** Orders reach no final state in this task.
- **Message text in Khmer** is a draft that needs review by a fluent speaker (F-07).
- **Customer order history** shows ORDER, PAYMENT, and FULFILLMENT entries only. Reservation entries are staff-only.

## 15. Deferred Items

- Fulfillment: delivery and pickup workflows, pickup codes, consumption of reservations.
- Cancellation and returns: they will release reservations.
- Offline payment recording (EP-ORD-11), order exceptions (EP-ORD-08 to EP-ORD-10), and guest access (EP-GST).
- Online payment and payment expiry (deferred by the owner; ADR-013).
- CI/CD (deferred by the owner).
- The S3 media adapter and AWS infrastructure (manual deployment is the next phase).
- All frontend screens.

## 16. Frontend Integration Requirements

- **Cart identity:** browsers send cookies (`credentials: 'include'`). Never send a cart identifier to find a cart; `cartId` is only echoed back at placement.
- **CSRF:** read `XSRF-TOKEN` and send `X-XSRF-TOKEN` on every unsafe request (as in Milestone 1). Call `GET /api/v1/store/session` first if the cookie is missing.
- **Cart view** (`CartView`):
  - Each line has `id`, `skuId`, `productSlug`, `productName {km, en}`, `options [{name, value}]`, `imageId`, `quantity`, `unitPrice`, `previousUnitPrice` (only when the price changed), `lineTotal`, `availability` (`AVAILABLE`, `LIMITED`, `UNAVAILABLE`), `availableQuantity` (only when `LIMITED`), `purchasable`, and `issues`.
  - The cart has `subtotal` (purchasable lines only), `itemCount`, and `checkoutReady`.
  - Show issues on the line and never drop lines.
- **Quote first:** call `POST /checkout/quotes` with the chosen fulfillment. Show `total` and `issues`, and enable placement only when `placeable` is true.
- **Placement:**
  - Generate one `Idempotency-Key` (UUID) per purchase attempt and keep it across retries and double clicks.
  - Send the quote's `total` as `expectedTotal`.
  - On 422 `PRICE_CHANGED`, show `quote` and ask the customer to confirm again with a **new** key.
  - On 409 `INSUFFICIENT_STOCK`, show `lines[].availableQuantity`.
  - On 503 `TRY_AGAIN`, retry with the **same** key after `Retry-After`.
  - On 429, wait.
- **Delivery address:** either `address` (recipientName, recipientPhone, addressLine, commune, district, province, landmark) or `savedAddressId` (customers only). Province and district must match a service area. Pickup takes no address.
- **Payment method:** `CASH_ON_DELIVERY` for delivery, `PAY_AT_PICKUP` for pickup. No other method exists.
- **References:** show them as returned (`XXXX-XXXX-XX`). Paths accept either form.
- **Admin confirmation:** read the `ETag` from the order detail and send it as `If-Match`. On 412, reload.
- **Navigation permissions:**
  - Orders menu: `ORDER_VIEW`.
  - Confirm button: `ORDER_MANAGE`.
  - Service areas and pickup screens: `SETTINGS_MANAGE`.
  - Reservation list: `INVENTORY_VIEW`.

## 17. Deployment Considerations

- **No new configuration is required.** `app.cart.purge-cron` (default daily 03:15 Asia/Phnom_Penh) is optional. Scheduling can be switched off per instance with `app.scheduling.enabled=false`, and the purge is safe on every instance.
- **Coordination:** state lives in PostgreSQL; there is no localhost and no in-memory coordination, so instances can be added behind a load balancer.
- **Before opening the shop**, staff must create at least one service area and the pickup location. Without them, checkout offers no method. No data is seeded.
- **Migrations** run with the schema-owner role as before (`migrate` profile or `scripts/dev.sh migrate`). The upgrade is in place and keeps data.
- **Cookies:** `app.security.cookie-secure` must stay true in production. The cart cookie then uses the `__Host-` prefix and needs HTTPS.
- **Email:** order emails need the email adapter. Without it, orders are placed and no message is queued.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Initial Task 16A backend implementation report. Draft for project owner review. |
