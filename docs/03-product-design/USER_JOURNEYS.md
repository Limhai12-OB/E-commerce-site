# User Journeys

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-002 |
| Title | User Journeys |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d`; sources and counts in [PD-001 Section 1.1](PRODUCT_VISION.md#11-source-baseline) |
| Related documents | PD-001 Product Vision; PD-003 Information Architecture; PD-004 UX Specification; PD-006 Prototype Specification |

---

## 2. Introduction

### 2.1 Purpose

A journey follows one persona through one goal, across screens, including what goes wrong and how they recover. Journeys sit between the use cases of UC-001, which define system behaviour, and the screens of PD-004, which define what is on screen. They do not restate use case flows. Where a use case already specifies an exception, the journey names it and gives the recovery the person experiences.

### 2.2 Conventions

- Identifiers follow `UJ-[DOMAIN]-[NNN]`. Customer domains: DIS discovery, PUR purchase, ORD orders after purchase, SPT support, LOC language, LTR later release. Staff domains: STA, CAT, INV, FUL, CAN, RET, APR approvals, SPT support, STF staff, RPT reporting, CFG configuration.
- Personas are the BA-004 hypotheses. Customer personas are not validated by research (UBD-53).
- Screens are `SCR-S-NNN` (storefront) and `SCR-A-NNN` (dashboard), specified in PD-004.
- Customer-facing status words are proposals for linguistic and business review (PD-005 Section 7).
- Functional requirements and acceptance criteria listed with each journey are derived from its use cases.
- Related administrative journeys are grouped where the brief allows: delivery assignment and dispatch (UJ-FUL-002), online allocation and transfer (UJ-INV-003), count and discrepancy (UJ-INV-005), return decision and inspection (UJ-RET-001), staff accounts and permissions (UJ-STF-001).

### 2.3 Journey Index

38 journeys: 16 customer journeys (two of them Release 2) and 22 administrative journeys.

| Journey | Title | Personas | Use cases | Release |
|---|---|---|---|---|
| [UJ-DIS-001](#uj-dis-001-first-time-visitor-discovers-products) | First-time visitor discovers products | PER-CUS-001, PER-CUS-003 | UC-SHP-001, UC-LOC-001 | R1 |
| [UJ-DIS-002](#uj-dis-002-customer-searches-for-a-specific-product) | Customer searches for a specific product | PER-CUS-001 | UC-SHP-001 | R1 |
| [UJ-DIS-003](#uj-dis-003-customer-compares-product-variants) | Customer compares product variants | PER-CUS-003 | UC-SHP-002 | R1 |
| [UJ-PUR-001](#uj-pur-001-guest-customer-places-an-order) | Guest customer places an order | PER-CUS-001 | UC-SHP-003, UC-CHK-002, UC-CHK-003 | R1 |
| [UJ-PUR-002](#uj-pur-002-registered-customer-places-an-order) | Registered customer places an order | PER-CUS-002 | UC-ACC-001, UC-ACC-002, UC-CHK-001, UC-CHK-003 | R1 |
| [UJ-PUR-003](#uj-pur-003-customer-recovers-an-interrupted-cart) | Customer recovers an interrupted cart | PER-CUS-001, PER-CUS-002 | UC-SHP-004 | R1 |
| [UJ-PUR-004](#uj-pur-004-customer-selects-home-delivery) | Customer selects home delivery | PER-CUS-001, PER-CUS-002 | UC-CHK-004, UC-ACC-003 | R1 |
| [UJ-PUR-005](#uj-pur-005-customer-selects-store-pickup) | Customer selects store pickup | PER-CUS-001 | UC-CHK-005 | R1 |
| [UJ-ORD-001](#uj-ord-001-registered-customer-tracks-an-order) | Registered customer tracks an order | PER-CUS-002 | UC-ORD-001 | R1 |
| [UJ-ORD-002](#uj-ord-002-guest-customer-securely-accesses-an-order) | Guest customer securely accesses an order | PER-CUS-001 | UC-ORD-002 | R1 |
| [UJ-ORD-003](#uj-ord-003-customer-requests-cancellation) | Customer requests cancellation | PER-CUS-001, PER-CUS-002 | UC-ORD-003 | R1 |
| [UJ-ORD-004](#uj-ord-004-customer-requests-a-return) | Customer requests a return | PER-CUS-002 | UC-ORD-004 | R1 |
| [UJ-SPT-001](#uj-spt-001-customer-contacts-support) | Customer contacts support | PER-CUS-001, PER-CUS-002, PER-CUS-003 | UC-SPT-001 | R1 |
| [UJ-LOC-001](#uj-loc-001-customer-switches-language) | Customer switches language | PER-CUS-001, PER-CUS-002, PER-CUS-003 | UC-LOC-001 | R1 |
| [UJ-LTR-001](#uj-ltr-001-registered-customer-saves-a-product-to-a-wishlist) | Registered customer saves a product to a wishlist | PER-CUS-002 | — | R2 |
| [UJ-LTR-002](#uj-ltr-002-verified-purchaser-reviews-a-product) | Verified purchaser reviews a product | PER-CUS-002, PER-CUS-003 | — | R2 |
| [UJ-STA-001](#uj-sta-001-staff-member-signs-in-and-works-within-a-session) | Staff member signs in and works within a session | PER-ADM-001, PER-ADM-002, PER-ADM-003, PER-ADM-004, PER-ADM-005, PER-ADM-006 | UC-STA-001 | R1 |
| [UJ-CAT-001](#uj-cat-001-manage-products-and-categories-then-publish) | Manage products and categories, then publish | PER-ADM-002 | UC-CAT-001 | R1 |
| [UJ-CAT-002](#uj-cat-002-manage-variants-skus-and-prices) | Manage variants, SKUs, and prices | PER-ADM-002 | UC-CAT-002 | R1 |
| [UJ-CAT-003](#uj-cat-003-maintain-bilingual-content-and-images) | Maintain bilingual content and images | PER-ADM-002 | UC-CAT-003 | R1 |
| [UJ-INV-001](#uj-inv-001-set-up-the-initial-catalog-and-opening-inventory) | Set up the initial catalog and opening inventory | PER-ADM-002, PER-ADM-003, PER-ADM-001 | UC-MIG-001 | R1 |
| [UJ-INV-002](#uj-inv-002-receive-goods) | Receive goods | PER-ADM-003 | UC-INV-001 | R1 |
| [UJ-INV-003](#uj-inv-003-allocate-and-transfer-online-inventory) | Allocate and transfer online inventory | PER-ADM-003, PER-CND-001 | UC-INV-002 | R1 |
| [UJ-INV-004](#uj-inv-004-adjust-stock) | Adjust stock | PER-ADM-003, PER-ADM-001 | UC-INV-003 | R1 |
| [UJ-INV-005](#uj-inv-005-count-stock-and-resolve-a-discrepancy) | Count stock and resolve a discrepancy | PER-ADM-003, PER-ADM-004, PER-ADM-001 | UC-INV-004, UC-INV-005 | R1 |
| [UJ-FUL-001](#uj-ful-001-prepare-an-order) | Prepare an order | PER-ADM-004 | UC-FUL-001 | R1 |
| [UJ-FUL-002](#uj-ful-002-assign-and-dispatch-a-delivery-then-confirm-it) | Assign and dispatch a delivery, then confirm it | PER-ADM-004, PER-CND-002 | UC-FUL-002, UC-FUL-003, UC-FUL-004 | R1 |
| [UJ-FUL-003](#uj-ful-003-handle-a-failed-delivery) | Handle a failed delivery | PER-ADM-004, PER-ADM-003 | UC-FUL-005 | R1 |
| [UJ-FUL-004](#uj-ful-004-prepare-a-pickup-order-and-mark-it-ready) | Prepare a pickup order and mark it ready | PER-ADM-004, PER-CND-001 | UC-FUL-006 | R1 |
| [UJ-FUL-005](#uj-ful-005-verify-a-pickup-code-and-hand-over) | Verify a pickup code and hand over | PER-CND-001, PER-ADM-004 | UC-FUL-007 | R1 |
| [UJ-FUL-006](#uj-ful-006-review-uncollected-pickup-orders) | Review uncollected pickup orders | PER-ADM-004, PER-ADM-006 | UC-FUL-008 | R1 |
| [UJ-CAN-001](#uj-can-001-review-a-cancellation-request) | Review a cancellation request | PER-ADM-004 | UC-CAN-001 | R1 |
| [UJ-RET-001](#uj-ret-001-decide-a-return-then-inspect-and-classify-the-goods) | Decide a return, then inspect and classify the goods | PER-ADM-004, PER-ADM-006, PER-ADM-003 | UC-RET-001, UC-RET-002 | R1 |
| [UJ-APR-001](#uj-apr-001-request-approve-and-execute-a-sensitive-operation) | Request, approve, and execute a sensitive operation | PER-ADM-001, PER-ADM-002, PER-ADM-003 | UC-STA-004 | R1 |
| [UJ-SPT-002](#uj-spt-002-staff-handle-a-customer-inquiry) | Staff handle a customer inquiry | PER-ADM-006 | UC-SPT-002 | R1 |
| [UJ-STF-001](#uj-stf-001-manage-staff-accounts-and-permissions) | Manage staff accounts and permissions | PER-ADM-002, PER-ADM-001 | UC-STA-002, UC-STA-003 | R1 |
| [UJ-RPT-001](#uj-rpt-001-use-operational-reports-and-the-audit-log) | Use operational reports and the audit log | PER-ADM-001, PER-ADM-004, PER-ADM-003 | UC-ADM-001, UC-ADM-002 | R1 |
| [UJ-CFG-001](#uj-cfg-001-maintain-business-settings-and-follow-alerts) | Maintain business settings and follow alerts | PER-ADM-002 | UC-ADM-003 | R1 |

---

## 3. Customer Journeys — Discovery

### UJ-DIS-001 First-time visitor discovers products

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-003 |
| Use cases | UC-SHP-001, UC-LOC-001 |
| Screens | SCR-S-001, SCR-S-002, SCR-S-004 |
| Functional requirements | FR-LOC-001 to FR-LOC-005, FR-STO-001 to FR-STO-003, FR-STO-005 |
| Acceptance criteria | AC-CAT-007, AC-LOC-001 to AC-LOC-004, AC-PER-001 |
| Release | Release 1 |
| Objective | Understand what the business sells and find a product worth a closer look |
| Entry point | Home page from a shared link, a search engine, or the business's own channels; usually on a phone |

| # | User action | System response |
|---|---|---|
| 1 | Opens the storefront | Home page in Khmer, the default language, with an English option in the header |
| 2 | Scans categories | Category entry points configured by the business (UBD-31) |
| 3 | Opens a category | Product grid with name, image, price in USD, and availability for each product |
| 4 | Narrows or sorts the list | Filters by category and maintained characteristics; sort order changes; result count updates |
| 5 | Opens a product | Product details page |

- **Decision points:** Read in Khmer or switch to English; browse by category or search.
- **Friction points:** Unfamiliar business; category names the business has not finalized; slow mobile connection on image-heavy pages (TGT-08, TGT-09 are proposed targets).
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| A category has no published products | Empty state names the category and links to all categories and search |
| Connection drops while loading | Page shows a connection-lost state with Retry; content already loaded stays visible |
| Content is missing in the chosen language | The missing text is marked as not available in this language, with a link to view in the other language; nothing is machine-translated (FR-LOC-004) |

- **Successful outcome:** The visitor reaches a product page that answers what it is, how much it costs, and whether it can be bought now.

### UJ-DIS-002 Customer searches for a specific product

| Field | Detail |
|---|---|
| Personas | PER-CUS-001 |
| Use cases | UC-SHP-001 |
| Screens | SCR-S-001, SCR-S-003, SCR-S-004 |
| Functional requirements | FR-STO-001 to FR-STO-003, FR-STO-005 |
| Acceptance criteria | AC-CAT-007, AC-PER-001 |
| Release | Release 1 |
| Objective | Reach a known product in as few steps as possible |
| Entry point | Search field in the header on any page; on phones, the search icon opens a full-width field |

| # | User action | System response |
|---|---|---|
| 1 | Types a term in Khmer or English | Search runs on submit; results show the term and result count |
| 2 | Refines with filters or sort | Results update; filters stay visible as removable chips |
| 3 | Opens a result | Product details page; Back returns to the same results and scroll position |

- **Decision points:** Refine or start a new search; open a result or browse a suggested category.
- **Friction points:** Khmer spelling variation and word segmentation; product names known only in one language.
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| No results | Empty state repeats the term, suggests checking spelling or trying the other language, and offers category links. No invented suggestions |
| Search unavailable | Error state with Retry and category navigation as an alternative |

- **Successful outcome:** The customer finds the product, or learns quickly that it is not offered.

### UJ-DIS-003 Customer compares product variants

| Field | Detail |
|---|---|
| Personas | PER-CUS-003 |
| Use cases | UC-SHP-002 |
| Screens | SCR-S-004, SCR-S-022 |
| Functional requirements | FR-CAT-010, FR-LOC-003, FR-STO-004, FR-STO-005 |
| Acceptance criteria | AC-CAT-006, AC-PER-004 |
| Release | Release 1 |
| Objective | Be confident which variant to buy before adding it to the cart |
| Entry point | Product details page |

| # | User action | System response |
|---|---|---|
| 1 | Views the gallery and description | Images with text alternatives; description in the chosen language |
| 2 | Selects a value for each variant attribute | Price, SKU-specific images, and availability update for the selected combination |
| 3 | Sees an unavailable combination | Option stays visible, marked Out of stock or Unavailable; Add to cart is disabled with the reason |
| 4 | Checks delivery, pickup, and return policies | Links open the published policy pages in the chosen language |

- **Decision points:** Which variant; whether availability and policies are acceptable.
- **Friction points:** Variant attributes not differentiated in content; policies not yet published (SCR-S-022 placeholders).
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| Selected variant goes out of stock while viewing | On Add to cart, the server's answer is shown; the customer may choose another variant |
| Product withdrawn while viewing | Next action returns Unavailable with a link to the category |

- **Successful outcome:** The customer selects a purchasable variant knowing its price and availability. Comparing across different products is not a Release 1 feature.

---

## 4. Customer Journeys — Purchase

### UJ-PUR-001 Guest customer places an order

| Field | Detail |
|---|---|
| Personas | PER-CUS-001 |
| Use cases | UC-SHP-003, UC-CHK-002, UC-CHK-003 |
| Screens | SCR-S-005, SCR-S-006, SCR-S-007, SCR-S-008, SCR-S-009 |
| Functional requirements | FR-ACC-008, FR-CHK-001 to FR-CHK-003, FR-CHK-006, FR-CHK-007, FR-CHK-013, FR-CHK-015 to FR-CHK-019, FR-INV-015, FR-INV-016, FR-NOT-001, FR-NOT-010, FR-ORD-001 to FR-ORD-003 |
| Acceptance criteria | AC-ACC-006, AC-AVL-002, AC-AVL-003, AC-CHK-001, AC-INV-001 to AC-INV-004, AC-LOC-008, AC-NOT-001 to AC-NOT-003, AC-ORD-001 to AC-ORD-003, AC-PER-002, AC-PER-005 |
| Release | Release 1 |
| Objective | Buy without creating an account and know the order went through |
| Entry point | Cart, then Checkout; guest checkout is offered alongside sign-in, not behind it |

```mermaid
flowchart TD
    A["Cart"] --> B{"Signed in?"}
    B -->|"No"| C["Choose: Continue as guest or Sign in"]
    B -->|"Yes"| D["Contact details prefilled"]
    C -->|"Guest"| E["Contact details"]
    C -->|"Sign in"| D
    E --> F["Delivery or pickup"]
    D --> F
    F --> G{"Delivery address in service area?"}
    G -->|"No"| H["Explain area; offer pickup"]
    H --> F
    G -->|"Yes or pickup"| I["Review and place order"]
    I --> J{"Placement result"}
    J -->|"Placed"| K["Order confirmation with reference"]
    J -->|"Price changed"| L["Show new total; confirm again"]
    L --> I
    J -->|"Insufficient stock"| M["Show line and available quantity; edit cart"]
    M --> A
    J -->|"Unknown, connection lost"| N["Check order status with the same submission"]
    N --> K
    N --> I
```

| # | User action | System response |
|---|---|---|
| 1 | Chooses Continue as guest | Contact step: name, phone, email as the business requires; Cambodian formats accepted |
| 2 | Chooses delivery or pickup | Address and service area, or pickup location; the configured estimate is shown if one exists |
| 3 | Reviews the order | Lines, quantities, prices, delivery charge if determined, total and currency; terms if required |
| 4 | Places the order once | Single submission; the button shows progress and cannot submit twice |
| 5 | Sees confirmation | Order reference, summary, what happens next, and how to look the order up later |

- **Decision points:** Guest or sign in; delivery or pickup; accept a changed price or go back.
- **Friction points:** Delivery pricing undecided (UBD-14) blocks a delivery total; payment methods undecided (UBD-11); terms not yet published (UBD-29).
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| Invalid contact details | Field-level messages in the chosen language; entered values kept (NFR-USA-004) |
| Address outside Phnom Penh service area | Explained in plain language; pickup offered; no order created |
| Delivery charge not determined | The delivery total is not shown and the order cannot be placed for delivery; pickup remains possible (FR-CHK-014) |
| Price or availability changed | New values shown; customer confirms again or edits the cart |
| Connection lost after submitting | Repeating the submission returns the same order, never a second one; the customer sees whether the order was placed (FR-CHK-018, FR-CHK-019) |

- **Successful outcome:** One order, a reference, and a confirmation in the chosen language.

### UJ-PUR-002 Registered customer places an order

| Field | Detail |
|---|---|
| Personas | PER-CUS-002 |
| Use cases | UC-ACC-001, UC-ACC-002, UC-CHK-001, UC-CHK-003 |
| Screens | SCR-S-011, SCR-S-010, SCR-S-005, SCR-S-006, SCR-S-007, SCR-S-008, SCR-S-009 |
| Functional requirements | FR-ACC-001 to FR-ACC-004, FR-ACC-011, FR-CHK-006 to FR-CHK-008, FR-CHK-013, FR-CHK-015 to FR-CHK-019, FR-INV-015, FR-INV-016, FR-NOT-001, FR-NOT-010, FR-ORD-001 to FR-ORD-003 |
| Acceptance criteria | AC-ACC-003, AC-ACC-006, AC-AVL-002, AC-AVL-003, AC-CHK-002, AC-CHK-003, AC-CHK-009, AC-CHK-010, AC-INV-001 to AC-INV-003, AC-NOT-001 to AC-NOT-003, AC-ORD-001 to AC-ORD-003, AC-PER-002, AC-PER-005, AC-SEC-001 to AC-SEC-006, AC-SEC-018 |
| Release | Release 1 |
| Objective | Buy again quickly with saved details |
| Entry point | Signed in before or during checkout |

| # | User action | System response |
|---|---|---|
| 1 | Registers once, or signs in from the header or at checkout | Registration asks for email and password; the response is neutral if the email is already registered (FR-ACC-001). After sign-in the customer returns to the step they left; the cart is kept, subject to the sign-in merge rule once approved (FR-CHK-005) |
| 2 | Confirms contact details | Prefilled from the profile; editable for this order only |
| 3 | Chooses a saved address or adds one | Saved addresses listed with the default first; a new one may be saved |
| 4 | Reviews and places the order | As UJ-PUR-001 steps 3 to 5; the order appears in Order history |

- **Decision points:** Use a saved address or a new one; save the new one.
- **Friction points:** Forgotten password (account recovery, SCR-S-012); session expiry after inactivity (TGT-15 proposed); contact verification at registration only if the business requires it (FR-ACC-002).
- **Failures and recovery:** As UJ-PUR-001, plus: session expired during checkout — sign in again and return to the same step with entered values kept where safe.
- **Successful outcome:** Order placed with fewer inputs; visible in the account.

### UJ-PUR-003 Customer recovers an interrupted cart

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-002 |
| Use cases | UC-SHP-004 |
| Screens | SCR-S-005, SCR-S-023 |
| Functional requirements | FR-CHK-003 to FR-CHK-005 |
| Acceptance criteria | AC-CHK-004, AC-CHK-008 |
| Release | Release 1 |
| Objective | Continue a purchase after leaving the storefront |
| Entry point | Returning to the storefront on the same device, or signing in |

| # | User action | System response |
|---|---|---|
| 1 | Returns and opens the cart | Cart restored within the retention period the business approves (UBD-58) |
| 2 | Reviews the cart | Each line rechecked: price, purchasability, stock; changes are flagged on the line |
| 3 | Resolves flagged lines | Remove, reduce quantity, or accept the new price |

- **Friction points:** The cart does not reserve stock; customers may expect it to. The cart says so in plain words.
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| Retention period over | Empty cart with a short explanation and a link to continue shopping |
| Product withdrawn | Line marked Unavailable and excluded from checkout until removed |

- **Successful outcome:** The customer continues with current prices and availability, never with stale ones.

### UJ-PUR-004 Customer selects home delivery

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-002 |
| Use cases | UC-CHK-004, UC-ACC-003 |
| Screens | SCR-S-007, SCR-S-014 |
| Functional requirements | FR-ACC-005, FR-ACC-006, FR-ACC-013, FR-ADM-004, FR-CHK-008, FR-CHK-009, FR-CHK-011, FR-CHK-014 |
| Acceptance criteria | AC-CHK-005, AC-CHK-006, AC-PRV-002 to AC-PRV-004 |
| Release | Release 1 |
| Objective | Have the order delivered to an address in the service area |
| Entry point | Checkout step 2 |

| # | User action | System response |
|---|---|---|
| 1 | Chooses Home delivery | Address form, or saved addresses for registered customers, who maintain them in their account (SCR-S-014) |
| 2 | Enters or selects an address | Service area checked against the area the business maintains, initially Phnom Penh |
| 3 | Reviews the estimate and charge | Estimate shown only if configured (FR-CHK-011); charge shown only if determined (FR-CHK-014) |

- **Friction points:** How the service area is defined is not decided (UBD-13); Cambodian address formats vary (FR-LOC-008).
- **Failures and recovery:** Outside the area → explanation and pickup option. Charge undecided → delivery cannot be completed; pickup offered.
- **Successful outcome:** A delivery order with a confirmed address, a stated estimate, and a determined charge.

### UJ-PUR-005 Customer selects store pickup

| Field | Detail |
|---|---|
| Personas | PER-CUS-001 |
| Use cases | UC-CHK-005 |
| Screens | SCR-S-007, SCR-S-022 |
| Functional requirements | FR-CHK-008, FR-CHK-010, FR-CHK-011, FR-PUP-002 |
| Acceptance criteria | AC-CHK-007, AC-PUP-001 |
| Release | Release 1 |
| Objective | Collect the order at the store |
| Entry point | Checkout step 2 |

| # | User action | System response |
|---|---|---|
| 1 | Chooses Store pickup | Pickup location details and collection hours as maintained by staff (FR-PUP-002) |
| 2 | Reviews the readiness estimate | Shown only if configured |
| 3 | Places the order | Confirmation explains that a pickup code will be issued and when the order is ready |

- **Friction points:** Pickup location and hours not yet decided (UBD-32, UBD-33); placeholders until set.
- **Failures and recovery:** Location details missing → the option is shown as not available until staff configure it; no invented address.
- **Successful outcome:** A pickup order; the customer knows to wait for the Ready for pickup notice and code.

---

## 5. Customer Journeys — After Purchase

### UJ-ORD-001 Registered customer tracks an order

| Field | Detail |
|---|---|
| Personas | PER-CUS-002 |
| Use cases | UC-ORD-001 |
| Screens | SCR-S-013, SCR-S-015, SCR-S-016, SCR-S-020 |
| Functional requirements | FR-ACC-007, FR-NOT-007, FR-ORD-006, FR-STO-006 |
| Acceptance criteria | AC-LOC-005, AC-NOT-004, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-SEC-009 |
| Release | Release 1 |
| Objective | Know where an order stands |
| Entry point | Account → Orders; an in-app notification; a link in an external notification once channels are chosen |

| # | User action | System response |
|---|---|---|
| 1 | Opens Orders | Orders newest first, each with order, payment, and fulfillment status shown separately |
| 2 | Opens an order | Status panels, timeline of changes, lines as ordered, address or pickup details, available actions |
| 3 | Reads notifications | Notifications list in the account, newest first, each linking to its order |

- **Friction points:** Three separate statuses can confuse; plain words and a short explanation per status reduce this.
- **Failures and recovery:** Order not found in the list (for example, a guest order placed before registering) → explanation that guest orders stay separate (FR-ACC-012) and a link to guest order access.
- **Successful outcome:** The customer understands the current state and the next expected step.

### UJ-ORD-002 Guest customer securely accesses an order

| Field | Detail |
|---|---|
| Personas | PER-CUS-001 |
| Use cases | UC-ORD-002 |
| Screens | SCR-S-017, SCR-S-016 |
| Functional requirements | FR-ACC-009 to FR-ACC-012 |
| Acceptance criteria | AC-SEC-014 to AC-SEC-016 |
| Release | Release 1 |
| Objective | See or act on a guest order without an account |
| Entry point | Track order link in the header or footer; the link in the confirmation |

```mermaid
flowchart TD
    A["Enter order reference and contact detail"] --> B["Request verification"]
    B --> C["Neutral message: if details match, a code has been sent"]
    C --> D["Enter verification code"]
    D --> E{"Code valid and not expired?"}
    E -->|"Yes"| F["Order details for a limited time"]
    E -->|"Wrong code"| G["Error; attempts are limited"]
    G --> D
    E -->|"Expired"| H["Ask for a new code"]
    H --> B
    G -->|"Too many attempts"| I["Wait message; try again later"]
```

| # | User action | System response |
|---|---|---|
| 1 | Enters the order reference and the contact detail used for the order | Request accepted with a neutral message that does not reveal whether the order or contact exists (NFR-SEC-004) |
| 2 | Receives and enters the verification code | Verified access for a limited time (TGT-18 proposed); channel undecided (UBD-25) |
| 3 | Views or acts on the order | Same order page as registered customers, with cancellation and return requests available on the same terms (FR-ACC-010) |

- **Friction points:** Verification channel not chosen; until it is, the screen is designed with a channel-neutral code entry.
- **Failures and recovery:**

| Failure | Recovery |
|---|---|
| Reference or contact does not match | Same neutral message as success; no code arrives; help text suggests checking the confirmation |
| Code wrong | Error message; remaining attempts are not counted down to the attacker but the limit applies |
| Code expired | Request a new code |
| Too many attempts | Wait message; contact support link |
| Verified access lapses | Asked to verify again; nothing is shown in the meantime |

- **Successful outcome:** The guest sees their order; nothing about the order is shown until verification succeeds.

### UJ-ORD-003 Customer requests cancellation

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-002 |
| Use cases | UC-ORD-003 |
| Screens | SCR-S-016, SCR-S-018 |
| Functional requirements | FR-RET-001 to FR-RET-003 |
| Acceptance criteria | AC-CAN-002, AC-CAN-003 |
| Release | Release 1 |
| Objective | Ask the business to cancel an order before it is dispatched or collected |
| Entry point | Order details: Request cancellation, shown only while a request is allowed |

| # | User action | System response |
|---|---|---|
| 1 | Chooses Request cancellation | Form with an optional reason; explains that staff review each request and that the order continues until they decide |
| 2 | Submits | Status shows Cancellation requested; the order itself is unchanged (FR-RET-002) |
| 3 | Receives the decision | Cancellation approved (order Cancelled) or not approved, with the reason |

- **Friction points:** Customers may expect immediate cancellation; the wording sets the expectation of a review.
- **Failures and recovery:** Order dispatched or collected meanwhile → request refused with an explanation and a link to the return request where eligible. A paid order's refund is deferred (FR-RET-006): the screen says that refund handling will be confirmed by the business, without promising a method or time.
- **Successful outcome:** A recorded request and a clear decision.

### UJ-ORD-004 Customer requests a return

| Field | Detail |
|---|---|
| Personas | PER-CUS-002 |
| Use cases | UC-ORD-004 |
| Screens | SCR-S-016, SCR-S-019 |
| Functional requirements | FR-RET-007 |
| Acceptance criteria | AC-RET-001 |
| Release | Release 1 |
| Objective | Ask to return goods from a delivered or collected order |
| Entry point | Order details: Request a return, shown for delivered or collected orders |

| # | User action | System response |
|---|---|---|
| 1 | Selects lines and quantities | No more than supplied and not already returned |
| 2 | Gives a reason | Free text, with reason categories if the business defines them |
| 3 | Submits | Return requested; next steps depend on the approved policy |

- **Friction points:** Return eligibility and period are undecided (UBD-20); no period is shown or enforced until approved (FR-RET-008).
- **Failures and recovery:** Quantity too high → field error; request not approved → reason shown and support link.
- **Successful outcome:** A recorded request. A return is not a refund (FR-RET-011); refund handling is deferred.

### UJ-SPT-001 Customer contacts support

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-002, PER-CUS-003 |
| Use cases | UC-SPT-001 |
| Screens | SCR-S-021, SCR-S-022 |
| Functional requirements | FR-SPT-001, FR-SPT-002 |
| Acceptance criteria | AC-SPT-001, AC-SPT-003 |
| Release | Release 1 |
| Objective | Ask a question or report a problem |
| Entry point | Contact link in the footer and account menu; Need help links on order pages |

| # | User action | System response |
|---|---|---|
| 1 | Opens Contact | Configured business contact channels and a contact form; no live chat (FR-SPT-002) |
| 2 | Writes the inquiry, optionally naming an order | Naming an order reveals nothing about it (FR-SPT-001) |
| 3 | Sends | Confirmation that the inquiry was received |

- **Failures and recovery:** Validation errors keep input; abuse protection may ask the sender to try again later (NFR-SEC-023) with an accessible alternative.
- **Successful outcome:** The inquiry reaches staff with enough detail to answer.

### UJ-LOC-001 Customer switches language

| Field | Detail |
|---|---|
| Personas | PER-CUS-001, PER-CUS-002, PER-CUS-003 |
| Use cases | UC-LOC-001 |
| Screens | SCR-S-001, SCR-S-004, SCR-S-008 |
| Functional requirements | FR-LOC-001 to FR-LOC-005 |
| Acceptance criteria | AC-LOC-001 to AC-LOC-004 |
| Release | Release 1 |
| Objective | Use the storefront in English, or return to Khmer |
| Entry point | Language switcher in the header on every page, including checkout |

| # | User action | System response |
|---|---|---|
| 1 | Chooses English or ខ្មែរ | The same page reloads in the chosen language; position, cart, and entered checkout values are kept |
| 2 | Continues | The choice persists across pages and visits and is stored with each order and, for registered customers, the account (NFR-LOC-004) |

- **Failures and recovery:** Content missing in the chosen language → marked, not substituted (FR-LOC-004).
- **Successful outcome:** The whole experience, including messages and notifications, is in the chosen language.

---

## 6. Customer Journeys — Later Release

These journeys are recorded so that navigation and components leave room for them. They are not part of Release 1 and have no Release 1 screens.

### UJ-LTR-001 Registered customer saves a product to a wishlist

| Field | Detail |
|---|---|
| Personas | PER-CUS-002 |
| Use cases | None in UC-001 (later release) |
| Screens | SCR-S-025 |
| Functional requirements | FR-CAT-013 |
| Acceptance criteria | None defined (later release) |
| Release | Release 2 (not in Release 1) |
| Objective | Keep products for later |
| Entry point | Product card or product details, Release 2 only (BR-CUS-011) |

- **Outline:** Save from the product; view and remove from Account → Wishlist; availability shown on each saved product.
- **Successful outcome:** A personal list that does not reserve stock or hold prices.

### UJ-LTR-002 Verified purchaser reviews a product

| Field | Detail |
|---|---|
| Personas | PER-CUS-002, PER-CUS-003 |
| Use cases | None in UC-001 (later release) |
| Screens | SCR-S-026 |
| Functional requirements | FR-CAT-012 |
| Acceptance criteria | None defined (later release) |
| Release | Release 2 (not in Release 1) |
| Objective | Share an opinion of a product they bought |
| Entry point | Delivered or collected order, Release 2 only (BR-CUS-012, UBD-38) |

- **Outline:** Only registered customers with a verified purchase may review; moderation and limits follow the review policy (UBD-62).
- **Successful outcome:** A published review. No ratings or reviews are shown or invented in Release 1.

---

## 7. Administrative Journeys — Access and Catalog

### UJ-STA-001 Staff member signs in and works within a session

| Field | Detail |
|---|---|
| Personas | PER-ADM-001, PER-ADM-002, PER-ADM-003, PER-ADM-004, PER-ADM-005, PER-ADM-006 |
| Use cases | UC-STA-001 |
| Screens | SCR-A-001, SCR-A-002 |
| Functional requirements | FR-ADM-001, FR-STA-001 |
| Acceptance criteria | AC-LOC-006, AC-SEC-007, AC-SEC-017 |
| Release | Release 1 |
| Objective | Start work with access to exactly the areas permitted |
| Entry point | Dashboard sign-in address |

| # | User action | System response |
|---|---|---|
| 1 | Enters staff credentials | Neutral failure message; sign-in abuse limits (TGT-17 proposed) |
| 2 | Completes the second factor if required | Required for staff holding sensitive permissions, as proposed (NFR-SEC-008); method undecided |
| 3 | Lands on the overview | Navigation shows only permitted areas |
| 4 | Works; becomes inactive | Warning before the session ends; after expiry, sign in again and return to the page (TGT-16 proposed) |

- **Failures and recovery:** Disabled account → neutral message and instruction to contact the administrator. Session expired with unsaved changes → the form warns before expiry; after expiry, nothing is lost silently.
- **Successful outcome:** Signed in with the right areas and nothing more.

### UJ-CAT-001 Manage products and categories, then publish

| Field | Detail |
|---|---|
| Personas | PER-ADM-002 |
| Use cases | UC-CAT-001 |
| Screens | SCR-A-003, SCR-A-004, SCR-A-005 |
| Functional requirements | FR-CAT-001 to FR-CAT-003, FR-CAT-006, FR-CAT-007, FR-CAT-009 |
| Acceptance criteria | AC-CAT-002, AC-CAT-003 |
| Release | Release 1 |
| Objective | Add or change a product and make it visible to customers |
| Entry point | Catalog → Products → New product, or a product row |

| # | User action | System response |
|---|---|---|
| 1 | Creates a draft | Draft saved; not visible to customers |
| 2 | Assigns categories, writes content, adds images, defines variants and SKU prices | Each section shows completeness for Khmer and English |
| 3 | Chooses Publish | Publication checklist: at least one category, one image, the configured minimum information in both languages, a USD price for each purchasable SKU (FR-CAT-006, FR-CAT-007) |
| 4 | Confirms | Product Published; storefront shows it with availability from online stock |

- **Decision points:** Publish now or keep as draft; withdraw or archive later.
- **Friction points:** The minimum information is not decided (UBD-41); the checklist shows "Not configured" rather than assuming a rule.
- **Failures and recovery:** Checklist incomplete → each missing item links to its field. Unsaved changes on leaving → confirmation dialog. Concurrent edit by another staff member → save refused with a prompt to reload and compare.
- **Successful outcome:** A complete, bilingual product published deliberately.

### UJ-CAT-002 Manage variants, SKUs, and prices

| Field | Detail |
|---|---|
| Personas | PER-ADM-002 |
| Use cases | UC-CAT-002 |
| Screens | SCR-A-004 |
| Functional requirements | FR-CAT-004, FR-CAT-005, FR-CAT-010, FR-CAT-011 |
| Acceptance criteria | AC-CAT-001, AC-CAT-004 |
| Release | Release 1 |
| Objective | Define purchasable variants with unique SKUs and USD prices |
| Entry point | Product editor → Variants and SKUs |

- **Steps:** Define attributes and values → generate or add SKUs → enter SKU codes and USD prices → save. Price changes need PG-PRC, show previous and new values, and apply only to orders placed afterwards (FR-CAT-011).
- **Failures and recovery:** Duplicate SKU → refused with the conflicting product named. Correcting a SKU code after creation → separate controlled action with a reason (FR-CAT-005).
- **Successful outcome:** Every variant the customer can choose maps to one SKU with a price.

### UJ-CAT-003 Maintain bilingual content and images

| Field | Detail |
|---|---|
| Personas | PER-ADM-002 |
| Use cases | UC-CAT-003 |
| Screens | SCR-A-003, SCR-A-004 |
| Functional requirements | FR-CAT-008, FR-LOC-006, FR-LOC-010 |
| Acceptance criteria | AC-CAT-005, AC-SEC-020 |
| Release | Release 1 |
| Objective | Keep Khmer and English content complete and accurate |
| Entry point | Product list filtered by Missing Khmer or Missing English; product editor content tabs |

- **Steps:** Filter for missing content → open the product → edit Khmer and English side by side → add image text alternatives in both languages → save.
- **Failures and recovery:** Removing the last image of a published product is refused (FR-CAT-008). Upload too large or unsupported → error before upload with the limit (TGT-29 proposed).
- **Successful outcome:** No published product lacks required content in either language.

---

## 8. Administrative Journeys — Inventory

### UJ-INV-001 Set up the initial catalog and opening inventory

| Field | Detail |
|---|---|
| Personas | PER-ADM-002, PER-ADM-003, PER-ADM-001 |
| Use cases | UC-MIG-001 |
| Screens | SCR-A-029, SCR-A-020 |
| Functional requirements | FR-MIG-001 to FR-MIG-008 |
| Acceptance criteria | AC-LCH-005, AC-MIG-001 to AC-MIG-006 |
| Release | Release 1 |
| Objective | Load verified products and opening stock before launch |
| Entry point | Setup → Initial import (available before launch only, by configuration) |

- **Steps:** Enter or import products → resolve validation errors and duplicates → record counted and recorded quantities per SKU → enter the initial online allocation → submit for approval by someone other than the importer → review the migration verification report.
- **Friction points:** No existing electronic source may exist (FR-MIG-008); allocation quantities are a business decision (UBD-61).
- **Successful outcome:** Approved opening stock and a verification report for the Business Owner (FR-MIG-007).

### UJ-INV-002 Receive goods

| Field | Detail |
|---|---|
| Personas | PER-ADM-003 |
| Use cases | UC-INV-001 |
| Screens | SCR-A-008, SCR-A-007 |
| Functional requirements | FR-SUP-001 to FR-SUP-005 |
| Acceptance criteria | AC-RCV-001 to AC-RCV-003 |
| Release | Release 1 |
| Objective | Add received goods to the online allocation accurately |
| Entry point | Inventory → Goods receiving → New receipt |

| # | User action | System response |
|---|---|---|
| 1 | Records source and stated quantities per SKU | No purchase order required (FR-SUP-001); source recorded as text in Release 1 |
| 2 | Records counted quantity and condition | Damaged units go to damaged stock, not sellable (FR-SUP-002) |
| 3 | Reviews the effect | Summary: sellable +N, damaged +M per SKU; discrepancies against stated quantities highlighted |
| 4 | Confirms | Receipt recorded once; repeated submission does not double the stock (FR-SUP-005) |

- **Successful outcome:** Stock increases by exactly the counted, undamaged quantity; history shows who received what.

### UJ-INV-003 Allocate and transfer online inventory

| Field | Detail |
|---|---|
| Personas | PER-ADM-003, PER-CND-001 |
| Use cases | UC-INV-002 |
| Screens | SCR-A-006, SCR-A-009 |
| Functional requirements | FR-INV-001, FR-INV-002, FR-INV-007, FR-INV-008, FR-MIG-005 |
| Acceptance criteria | AC-INV-005, AC-INV-006 |
| Release | Release 1 |
| Objective | Move units between store stock and the online allocation |
| Entry point | Inventory → Allocation transfers, or a SKU's stock record |

- **Steps:** Choose SKU, direction (into online or out of online), quantity, and reason → review the effect on sellable and available quantities → submit; if configured as sensitive, it goes to approval (FR-INV-008).
- **Failures and recovery:** Transfer out that would take reserved units → refused with the maximum transferable quantity (FR-INV-007).
- **Successful outcome:** The allocation changes only by a recorded transfer.

### UJ-INV-004 Adjust stock

| Field | Detail |
|---|---|
| Personas | PER-ADM-003, PER-ADM-001 |
| Use cases | UC-INV-003 |
| Screens | SCR-A-010, SCR-A-020 |
| Functional requirements | FR-INV-009 to FR-INV-011, FR-INV-013 |
| Acceptance criteria | AC-INV-007, AC-INV-008, AC-INV-013, AC-INV-014 |
| Release | Release 1 |
| Objective | Correct online stock for loss, damage, or error |
| Entry point | Inventory → Adjustments → New request, or a SKU's stock record |

- **Steps:** Inventory Manager requests with quantity and reason → approver, a different person, approves or rejects → executor, not the approver, executes → one movement recorded (FR-INV-010; UJ-APR-001).
- **Failures and recovery:** Reduction below reserved quantity → not applied; affected orders listed as exceptions (FR-INV-011).
- **Successful outcome:** An approved, recorded adjustment.

### UJ-INV-005 Count stock and resolve a discrepancy

| Field | Detail |
|---|---|
| Personas | PER-ADM-003, PER-ADM-004, PER-ADM-001 |
| Use cases | UC-INV-004, UC-INV-005 |
| Screens | SCR-A-011, SCR-A-010, SCR-A-013, SCR-A-020 |
| Functional requirements | FR-INV-004, FR-INV-005, FR-INV-009 to FR-INV-012, FR-INV-024, FR-ORD-011, FR-RET-004 |
| Acceptance criteria | AC-INV-009 to AC-INV-011, AC-ORD-009 |
| Release | Release 1 |
| Objective | Bring recorded stock into line with a physical count without harming placed orders |
| Entry point | Inventory → Counts → New count |

```mermaid
flowchart TD
    A["Record physical count"] --> B["Show difference: recorded 20, reserved 15, counted 10"]
    B --> C{"Shortfall against reservations?"}
    C -->|"No"| D["Request adjustment for the difference"]
    C -->|"Yes, 5 units short"| E["Affected orders listed as exceptions"]
    E --> F["Optional sales hold, if approved"]
    E --> G["Order Manager resolves each order with a reason"]
    G --> D
    D --> H["Approval by another person"]
    H --> I["Adjustment applied once it no longer breaks reservations"]
```

The figures in the diagram are the illustrative example of SRS-001 Section 30.3.

- **Steps:** Record the count (changes nothing) → see the difference → if a shortfall affects reservations, the affected orders become exceptions; no reservation is released and no order is cancelled by the system → staff resolve orders one by one with reasons → request the adjustment → approval → apply.
- **Sales hold:** Staff may place the SKU on sales hold while the discrepancy is open, only if the proposed control FR-INV-024 is approved (BA-A05). The control is shown as pending approval in this design.
- **Successful outcome:** Recorded stock matches the count; every affected order has a recorded decision.

---

## 9. Administrative Journeys — Fulfillment

### UJ-FUL-001 Prepare an order

| Field | Detail |
|---|---|
| Personas | PER-ADM-004 |
| Use cases | UC-FUL-001 |
| Screens | SCR-A-012, SCR-A-013, SCR-A-014 |
| Functional requirements | FR-DLV-002, FR-DLV-012, FR-ORD-004, FR-ORD-012, FR-PUP-003 |
| Acceptance criteria | AC-DLV-009, AC-ORD-005, AC-ORD-010 |
| Release | Release 1 |
| Objective | Pick and pack confirmed orders |
| Entry point | Delivery or Pickup worklist → Awaiting preparation |

- **Steps:** Open the next order → pick lines (checklist) → mark Prepared (delivery) or continue to Ready for pickup (pickup).
- **Failures and recovery:** An item cannot be found → raise an order exception with a reason (FR-ORD-011); partial fulfillment is not allowed (FR-ORD-009).
- **Successful outcome:** Orders move to the next fulfillment state with a record of who prepared them.

### UJ-FUL-002 Assign and dispatch a delivery, then confirm it

| Field | Detail |
|---|---|
| Personas | PER-ADM-004, PER-CND-002 |
| Use cases | UC-FUL-002, UC-FUL-003, UC-FUL-004 |
| Screens | SCR-A-014, SCR-A-015, SCR-A-013 |
| Functional requirements | FR-DLV-003 to FR-DLV-007, FR-DLV-011, FR-INV-017, FR-INV-021, FR-NOT-004, FR-ORD-008 |
| Acceptance criteria | AC-DLV-001 to AC-DLV-004, AC-DLV-008 |
| Release | Release 1 |
| Objective | Hand prepared orders to a delivery party and record the outcome |
| Entry point | Delivery worklist → Prepared |

| # | User action | System response |
|---|---|---|
| 1 | Assigns a delivery party manually | Own delivery staff or a third-party provider from the maintained list; no automatic assignment |
| 2 | Confirms dispatch | Confirmation states: stock will be deducted now and reservations consumed; the customer can no longer request cancellation. Allowed only when Confirmed, Prepared, Assigned, and, if paid online, Paid (FR-DLV-005) |
| 3 | Records delivery on the party's report | Delivered; for cash on delivery, collection recording is payment-dependent (FR-DLV-007) |

- **Failures and recovery:** Dispatch not allowed → reason shown (for example, not yet assigned). Two staff act at once → the second sees the updated state.
- **Successful outcome:** Out for delivery, then Delivered, each recorded once.

### UJ-FUL-003 Handle a failed delivery

| Field | Detail |
|---|---|
| Personas | PER-ADM-004, PER-ADM-003 |
| Use cases | UC-FUL-005 |
| Screens | SCR-A-014, SCR-A-019 |
| Functional requirements | FR-DLV-008 to FR-DLV-010, FR-ORD-011, FR-RET-004, FR-RET-005 |
| Acceptance criteria | AC-DLV-005 to AC-DLV-007 |
| Release | Release 1 |
| Objective | Decide what happens after an unsuccessful attempt |
| Entry point | Delivery worklist → Failed; overview alert |

```mermaid
flowchart TD
    A["Record failed attempt with reason"] --> B["Order Manager reviews"]
    B --> C{"Decision"}
    C -->|"Reschedule"| D["Out for delivery again, within approved limits"]
    C -->|"Cancel order"| E["Order Cancelled; goods expected back"]
    E --> F["Goods received back: returned awaiting inspection"]
    F --> G["Inspection: sellable or damaged"]
```

- **Rules shown on screen:** Attempt limits and costs are not decided (UBD-19); none are assumed. Goods coming back never return to sellable stock automatically (FR-DLV-010). Cancelling after a failed delivery is a staff decision, distinct from a customer's cancellation request.
- **Successful outcome:** Every failed delivery has a recorded decision; returned goods are inspected before resale.

### UJ-FUL-004 Prepare a pickup order and mark it ready

| Field | Detail |
|---|---|
| Personas | PER-ADM-004, PER-CND-001 |
| Use cases | UC-FUL-006 |
| Screens | SCR-A-016 |
| Functional requirements | FR-NOT-005, FR-PUP-001, FR-PUP-003 to FR-PUP-005 |
| Acceptance criteria | AC-PUP-001, AC-PUP-008 |
| Release | Release 1 |
| Objective | Set aside a pickup order and tell the customer |
| Entry point | Pickup worklist → Awaiting preparation |

- **Steps:** Pick all items → Mark ready for pickup → the customer is notified and the pickup code becomes available to them (FR-PUP-004, FR-PUP-005).
- **Failures and recovery:** Not all items available → cannot be marked ready (RULE-PUP-004); raise an exception.
- **Successful outcome:** Ready for pickup, customer notified.

### UJ-FUL-005 Verify a pickup code and hand over

| Field | Detail |
|---|---|
| Personas | PER-CND-001, PER-ADM-004 |
| Use cases | UC-FUL-007 |
| Screens | SCR-A-016 |
| Functional requirements | FR-INV-017, FR-INV-021, FR-PUP-006 to FR-PUP-008 |
| Acceptance criteria | AC-PUP-002 to AC-PUP-004, AC-PUP-007 |
| Release | Release 1 |
| Objective | Hand the order to the person entitled to it, once |
| Entry point | Pickup → Verify code, at the counter |

```mermaid
flowchart TD
    A["Find order by reference or enter code"] --> B{"Code matches this order?"}
    B -->|"No"| C["Invalid code message; attempt recorded"]
    C --> D{"Too many failures?"}
    D -->|"Yes"| E["Order flagged for review"]
    D -->|"No"| A
    B -->|"Yes"| F{"Payment established?"}
    F -->|"No"| G["Record payment at pickup if approved, or stop"]
    F -->|"Yes"| H["Confirm collection"]
    H --> I["Collected: stock deducted once"]
    B -->|"Already collected"| J["Refused: shows when and by whom"]
```

- **Rules shown on screen:** Collection only after code verification, payment, and confirmation (FR-PUP-006, FR-PUP-007). A second collection is refused. Whether someone other than the customer may collect is not decided (BA-A06).
- **Successful outcome:** Collected, once, with the staff member recorded.

### UJ-FUL-006 Review uncollected pickup orders

| Field | Detail |
|---|---|
| Personas | PER-ADM-004, PER-ADM-006 |
| Use cases | UC-FUL-008 |
| Screens | SCR-A-016, SCR-A-002 |
| Functional requirements | FR-ADM-003, FR-INV-022, FR-PUP-009 to FR-PUP-012 |
| Acceptance criteria | AC-PUP-005, AC-PUP-006 |
| Release | Release 1 |
| Objective | Follow up orders that are ready but not collected |
| Entry point | Pickup → Awaiting collection, ordered by waiting time; overview count |

- **Steps:** See waiting time for each order → send a reminder (recorded with who sent it) → after review, either keep waiting or cancel the order, which releases its reservation and moves it to Returned to stock (FR-PUP-012).
- **Rules shown on screen:** There is no automatic collection deadline and no automatic cancellation (FR-PUP-010). An optional waiting level may highlight orders only if the business sets one; it is unset by default (FR-PUP-009). What moves an order to Uncollected is to be defined (BA-A04).
- **Successful outcome:** Every long-waiting order has a recorded follow-up.

---

## 10. Administrative Journeys — Requests, Approvals, Support, and Oversight

### UJ-CAN-001 Review a cancellation request

| Field | Detail |
|---|---|
| Personas | PER-ADM-004 |
| Use cases | UC-CAN-001 |
| Screens | SCR-A-017, SCR-A-013 |
| Functional requirements | FR-INV-018, FR-NOT-003, FR-RET-004 to FR-RET-006 |
| Acceptance criteria | AC-CAN-001, AC-CAN-004 to AC-CAN-006, AC-INV-012, AC-NOT-005 |
| Release | Release 1 |
| Objective | Decide each customer cancellation request |
| Entry point | Orders → Cancellation requests; overview count |

- **Steps:** Open the request → see order state and whether handover has happened → approve (order Cancelled, reservations released) or reject with a reason → the customer is notified.
- **Failures and recovery:** Order dispatched or collected since the request → approval not possible; reject with the reason. Paid order → refund follow-up deferred (FR-RET-006).
- **Successful outcome:** A recorded decision, reason, and notification.

### UJ-RET-001 Decide a return, then inspect and classify the goods

| Field | Detail |
|---|---|
| Personas | PER-ADM-004, PER-ADM-006, PER-ADM-003 |
| Use cases | UC-RET-001, UC-RET-002 |
| Screens | SCR-A-018, SCR-A-019 |
| Functional requirements | FR-DLV-010, FR-INV-014, FR-RET-008 to FR-RET-012 |
| Acceptance criteria | AC-RET-001 to AC-RET-005 |
| Release | Release 1 |
| Objective | Accept or refuse a return and restore only sellable goods |
| Entry point | Orders → Returns |

- **Steps:** Review the request against the approved policy (UBD-20; no period assumed) → approve or reject with a reason → when goods arrive, record receipt (held apart) → inspect each unit → classify Sellable or Damaged → stock moves accordingly (FR-RET-010).
- **Rules shown on screen:** Who decides returns is not decided (UBD-27). A return creates no refund by itself (FR-RET-011).
- **Successful outcome:** Every returned unit is inspected and classified before any stock is restored.

### UJ-APR-001 Request, approve, and execute a sensitive operation

| Field | Detail |
|---|---|
| Personas | PER-ADM-001, PER-ADM-002, PER-ADM-003 |
| Use cases | UC-STA-004 |
| Screens | SCR-A-020, SCR-A-010, SCR-A-026 |
| Functional requirements | FR-STA-007, FR-STA-008, FR-STA-010, FR-STA-011 |
| Acceptance criteria | AC-AUD-003, AC-SEC-010, AC-SEC-013 |
| Release | Release 1 |
| Objective | Complete a sensitive operation with independent approval |
| Entry point | The operation's own screen (for example, Stock adjustments) for the request; Approvals inbox for the approver |

```mermaid
flowchart TD
    A["Requester submits with reason"] --> B["Request pending"]
    B --> C{"Approver is a different person?"}
    C -->|"No"| D["Approve action not offered; server refuses"]
    C -->|"Yes"| E{"Approve or reject"}
    E -->|"Reject with reason"| F["Request closed; nothing changes"]
    E -->|"Approve"| G["Approved, awaiting execution"]
    G --> H{"Executor is not the approver?"}
    H -->|"No"| I["Execute action not offered; server refuses"]
    H -->|"Yes"| J["Executed and recorded"]
```

- **Rules shown on screen:** The requester cannot approve and the approver cannot execute, whatever roles they hold (FR-STA-007). The only exception is the Business Owner's configured oversight arrangement, and each use is shown in the audit log (FR-STA-008; scope proposed in BA-A02). Approval for stock adjustments is a Must Have engineering safeguard; the business priority of BR-SEC-002 stays Should Have until amendment BA-A01 is approved.
- **Successful outcome:** Request, approval, and execution recorded by different people.

### UJ-SPT-002 Staff handle a customer inquiry

| Field | Detail |
|---|---|
| Personas | PER-ADM-006 |
| Use cases | UC-SPT-002 |
| Screens | SCR-A-022, SCR-A-021, SCR-A-013 |
| Functional requirements | FR-ORD-010, FR-SPT-003, FR-STA-009 |
| Acceptance criteria | AC-ORD-008, AC-PER-003, AC-PRV-001, AC-SPT-002 |
| Release | Release 1 |
| Objective | Answer a customer and act on their behalf where allowed |
| Entry point | Support → Inquiries; customer or order search |

- **Steps:** Open the inquiry → find the order or customer (personal data restricted to PG-CUS, PG-SUP) → answer through the configured channel → record a cancellation or return request on the customer's behalf if asked → close the inquiry.
- **Successful outcome:** The inquiry is answered and any request is recorded with the staff member's name.

### UJ-STF-001 Manage staff accounts and permissions

| Field | Detail |
|---|---|
| Personas | PER-ADM-002, PER-ADM-001 |
| Use cases | UC-STA-002, UC-STA-003 |
| Screens | SCR-A-025, SCR-A-026, SCR-A-020 |
| Functional requirements | FR-STA-002 to FR-STA-006, FR-STA-010 |
| Acceptance criteria | AC-SEC-008, AC-SEC-011, AC-SEC-012 |
| Release | Release 1 |
| Objective | Give each staff member the access their job needs |
| Entry point | Staff → Accounts; Staff → Roles and permissions |

- **Steps:** Create an individual account → assign one or more roles → granting or widening access goes to the appointed approver, not the administrator (FR-STA-003) → disabling an account ends its sessions.
- **Rules shown on screen:** One person may hold several roles; separation rules still apply per operation.
- **Successful outcome:** Access granted only after independent approval and recorded.

### UJ-RPT-001 Use operational reports and the audit log

| Field | Detail |
|---|---|
| Personas | PER-ADM-001, PER-ADM-004, PER-ADM-003 |
| Use cases | UC-ADM-001, UC-ADM-002 |
| Screens | SCR-A-002, SCR-A-024, SCR-A-027 |
| Functional requirements | FR-ADM-002, FR-ADM-006 to FR-ADM-010, FR-INV-006, FR-STA-010, FR-STA-012 |
| Acceptance criteria | AC-AUD-001, AC-AUD-002, AC-AUD-004, AC-INV-015, AC-RPT-001 to AC-RPT-005 |
| Release | Release 1 |
| Objective | See what needs attention and what happened |
| Entry point | Dashboard overview; Reports; Audit log |

- **Steps:** Read counts on the overview → open the related worklist → run an operational report for a period → review the audit log by person, period, and action type.
- **Rules shown on screen:** Financial reports are deferred. Reviewers do not review their own actions (PG-AUD).
- **Successful outcome:** Owners act on facts from the platform, not on invented indicators.

### UJ-CFG-001 Maintain business settings and follow alerts

| Field | Detail |
|---|---|
| Personas | PER-ADM-002 |
| Use cases | UC-ADM-003 |
| Screens | SCR-A-028, SCR-A-023, SCR-A-002 |
| Functional requirements | FR-ADM-003, FR-ADM-005, FR-DLV-001, FR-DLV-014, FR-NOT-013, FR-SPT-002 |
| Acceptance criteria | AC-CFG-001, AC-CFG-002 |
| Release | Release 1 |
| Objective | Keep business values current and act on alerts |
| Entry point | Settings; overview alerts; Notification log |

- **Steps:** Edit a business value (service area, pickup details, estimates, contact channels) → validation → change recorded with previous and new values → see failed notifications and alerts.
- **Rules shown on screen:** An undecided value stays empty and operations depending on it are refused; no default is assumed (NFR-CFG-002).
- **Successful outcome:** Settings changed without a software release, each change audited.

---

## 11. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
