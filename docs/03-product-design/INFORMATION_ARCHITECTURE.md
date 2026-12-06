# Information Architecture

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-003 |
| Title | Information Architecture |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d`; sources and counts in [PD-001 Section 1.1](PRODUCT_VISION.md#11-source-baseline) |
| Related documents | PD-002 User Journeys; PD-004 UX Specification; PD-005 UI Design System |

---

## 2. Principles and Conventions

1. **Two applications, one product.** The Customer Storefront and the Administration Dashboard are separate navigational spaces with no links between them for customers. Staff reach the dashboard by its own address.
2. **Khmer is the default storefront language.** English is available on every storefront page, including checkout, through the language switcher (SEL-33; FR-LOC-002). The Administration Dashboard is in English and is built so that it can be localized later (SEL-34; FR-LOC-009).
3. **Release 1 only in navigation.** Later-release and deferred areas are reserved in this document (Section 7) but are not shown to users until they are delivered.
4. **Navigation follows tasks, not data structures.** Staff navigation groups the work of each role; customer navigation follows browse, buy, and follow up.
5. **Routes are design-level proposals.** They show page relationships and shareable addresses. Final routing, the language prefix strategy, and whether the dashboard has its own host are decided in Task 12.

### 2.1 Proposed Route Conventions

| Convention | Proposal | Reason |
|---|---|---|
| Language in the address | `/km/...` and `/en/...`; a visit to `/` goes to the stored language, or Khmer for a first visit | Shareable pages open in the language they were shared in; search engines can index both languages |
| Readable product and category addresses | `/km/c/{category}` and `/km/p/{product}`, with the selected SKU as a query value | Stable, shareable links; variant selection does not create separate pages |
| No order data in the address alone | Order pages require a signed-in owner or a verified guest session; the reference in the address grants nothing (FR-ACC-009) | Order references are not secrets |
| Dashboard under its own prefix | `/admin/...` | Clear separation; may become a separate host in Task 12 |
| Identifiers in dashboard addresses | Internal identifiers or order references | Staff share links between themselves |

---

## 3. Customer Storefront Sitemap

### 3.1 Release 1 Pages

| Area | Page | Proposed route (after the language prefix) | Screen | Access |
|---|---|---|---|---|
| Shop | Home | `/` | SCR-S-001 | Public |
| Shop | Product catalog (all products) | `/products` | SCR-S-002 | Public |
| Shop | Category listing | `/c/{category}` | SCR-S-002 | Public |
| Shop | Search results | `/search?q=` | SCR-S-003 | Public |
| Shop | Product details | `/p/{product}?sku=` | SCR-S-004 | Public |
| Buy | Shopping cart | `/cart` | SCR-S-005 | Public |
| Buy | Checkout: contact details | `/checkout/contact` | SCR-S-006 | Public; guest or registered |
| Buy | Checkout: delivery or pickup | `/checkout/fulfillment` | SCR-S-007 | Public; guest or registered |
| Buy | Checkout: review and place | `/checkout/review` | SCR-S-008 | Public; guest or registered |
| Buy | Order confirmation | `/checkout/confirmation` | SCR-S-009 | The session that placed the order |
| Account | Sign in | `/sign-in` | SCR-S-010 | Public |
| Account | Registration | `/register` | SCR-S-011 | Public |
| Account | Account recovery | `/account-recovery` | SCR-S-012 | Public |
| Account | Account overview and profile | `/account` | SCR-S-013 | Registered customer |
| Account | Saved addresses | `/account/addresses` | SCR-S-014 | Registered customer |
| Account | Order history | `/account/orders` | SCR-S-015 | Registered customer |
| Account | Order details and tracking | `/account/orders/{reference}` | SCR-S-016 | Order owner |
| Account | Notifications | `/account/notifications` | SCR-S-020 | Registered customer |
| Orders | Guest order access | `/track-order` | SCR-S-017 | Public; verification required |
| Orders | Guest order details | `/track-order/{reference}` | SCR-S-016 | Verified guest session |
| Orders | Cancellation request | `.../{reference}/cancel` | SCR-S-018 | Order owner or verified guest |
| Orders | Return request | `.../{reference}/return` | SCR-S-019 | Order owner or verified guest |
| Help | Contact and support | `/contact` | SCR-S-021 | Public |
| Help | Delivery information | `/help/delivery` | SCR-S-022 | Public |
| Help | Store pickup: location and hours | `/help/pickup` | SCR-S-022 | Public |
| Help | Cancellation and return policy | `/help/cancellations-and-returns` | SCR-S-022 | Public |
| Help | Privacy policy | `/help/privacy` | SCR-S-022 | Public |
| Help | Terms of sale, if the business publishes terms (FR-CHK-016) | `/help/terms` | SCR-S-022 | Public |
| Help | About the business | `/about` | SCR-S-022 | Public |
| System | Not found, temporarily unavailable, connection lost | — | SCR-S-023 | Public |

Policy and business content is the business's. Until it is approved, pages show a clearly marked placeholder in design files and are not published (FR-STO-007; UBD-20, UBD-29, UBD-32, UBD-33, UBD-40).

### 3.2 Storefront Sitemap Diagram

```mermaid
flowchart LR
    H["Home"] --> CAT["Catalog and categories"]
    H --> SR["Search results"]
    CAT --> PD["Product details"]
    SR --> PD
    PD --> CART["Cart"]
    CART --> CO1["Checkout: contact"]
    CO1 --> CO2["Checkout: delivery or pickup"]
    CO2 --> CO3["Checkout: review and place"]
    CO3 --> CONF["Order confirmation"]
    H --> ACC["Account"]
    ACC --> PROF["Profile"]
    ACC --> ADDR["Saved addresses"]
    ACC --> OH["Order history"]
    ACC --> NOTE["Notifications"]
    OH --> OD["Order details and tracking"]
    H --> TRACK["Guest order access"]
    TRACK --> OD
    OD --> CANREQ["Cancellation request"]
    OD --> RETREQ["Return request"]
    H --> AUTH["Sign in, register, recover"]
    H --> HELP["Contact and help pages"]
```

---

## 4. Storefront Navigation

### 4.1 Global Elements

| Element | Desktop (1024 px and wider) | Mobile (below 600 px) | Notes |
|---|---|---|---|
| Header | Business identity placeholder, category menu, search field, language switcher, Track order, account, cart with item count | Menu button, business identity placeholder, search button, cart with count | Header stays visible on scroll on mobile in a compact form; on checkout pages it is reduced (Section 4.3) |
| Category navigation | Horizontal top-level categories with a panel for subcategories, opened by click or keyboard, not hover alone | In the menu drawer as an expandable list | Categories are configured by the business (UBD-31); the design does not assume a number or names |
| Search access | Field always visible in the header | Search button opens a full-width field with the keyboard raised | Submit to results; no autocomplete assumed in Release 1 |
| Cart access | Cart button with item count; opens the cart page | Same | No mini-cart drawer in Release 1: one cart view keeps rechecking rules in one place |
| Account access | Sign in link, or the account menu when signed in (Orders, Addresses, Notifications, Sign out) | In the menu drawer | Unread notification count shown on the account entry |
| Language switcher | Header control showing both language names in their own script: ខ្មែរ and English | In the header next to the menu button, and at the top of the menu drawer | Keeps the current page; no flag icons |
| Breadcrumbs | Category and product pages: Home › Category › Subcategory › Product | Shortened to a single Back-to-category link | Not shown on checkout or account pages |
| Footer | Help pages, contact channels, Track order, language switcher, legal pages | Same, stacked in collapsible groups | Business details appear only once configured |

### 4.2 Mobile Navigation and Bottom Navigation

**Recommendation: no bottom navigation bar in Release 1.**

| Consideration | Assessment |
|---|---|
| Destinations | The frequent customer destinations are few: categories, search, cart, account. All fit in the mobile header |
| Screen space | Small phones (320 to 374 px) lose 56 px or more to a bottom bar. Product pages need that space for the sticky Add to cart bar, and checkout for its action bar |
| Conflicting bars | A bottom bar and a sticky action bar compete for the thumb zone and confuse the primary action |
| Evidence | No customer research exists (UBD-53). A bottom bar can be tested in the usability evaluation (NFR-USA-010) and added later without restructuring |

Mobile navigation uses a header with a menu drawer. The drawer holds categories, account links, Track order, help pages, and the language switcher. It is a modal dialog: focus moves into it and returns to the menu button when closed (NFR-ACC-011).

### 4.3 Checkout Navigation

Checkout uses a reduced header: business identity placeholder (link back to the cart, with a confirmation if leaving would lose entered values), the step indicator, the language switcher, and a help link. Category navigation and search are removed to keep focus on the purchase. The footer keeps the policy links.

### 4.4 Checkout Navigation Flow

```mermaid
flowchart TD
    CART["Cart"] -->|"Checkout"| GATE{"Signed in?"}
    GATE -->|"Yes"| C1["Step 1 Contact, prefilled"]
    GATE -->|"No"| CHOICE["Continue as guest or Sign in"]
    CHOICE -->|"Guest"| C1
    CHOICE -->|"Sign in"| SIGN["Sign in"]
    SIGN --> C1
    C1 --> C2["Step 2 Delivery or pickup"]
    C2 --> C3["Step 3 Review and place"]
    C3 -->|"Placed"| CONF["Confirmation"]
    C3 -->|"Change"| C1
    C3 -->|"Change"| C2
    C3 -->|"Refused with reason"| CART
    CONF --> ORD["Order details, account or guest access"]
```

Each step can be revisited from the step indicator once completed. Entered values are kept when moving backwards, when switching language, and after a validation error.

---

## 5. Administration Dashboard Sitemap

### 5.1 Navigation Groups

The dashboard uses a left sidebar with groups. Group names and order follow the daily work: what needs action first, then the operational areas, then oversight and administration.

| Group | Page | Proposed route | Screen | Release |
|---|---|---|---|---|
| Overview | Dashboard overview | `/admin` | SCR-A-002 | R1 |
| Orders | All orders | `/admin/orders` | SCR-A-012 | R1 |
| Orders | Order details | `/admin/orders/{reference}` | SCR-A-013 | R1 |
| Orders | Cancellation requests | `/admin/orders/cancellations` | SCR-A-017 | R1 |
| Orders | Returns | `/admin/orders/returns` | SCR-A-018 | R1 |
| Fulfillment | Delivery | `/admin/fulfillment/delivery` | SCR-A-014 | R1 |
| Fulfillment | Store pickup | `/admin/fulfillment/pickup` | SCR-A-016 | R1 |
| Fulfillment | Delivery parties | `/admin/fulfillment/delivery-parties` | SCR-A-015 | R1 |
| Inventory | Stock overview | `/admin/inventory` | SCR-A-006 | R1 |
| Inventory | SKU stock record and movements | `/admin/inventory/skus/{sku}` | SCR-A-007 | R1 |
| Inventory | Goods receiving | `/admin/inventory/receipts` | SCR-A-008 | R1 |
| Inventory | Online allocation transfers | `/admin/inventory/transfers` | SCR-A-009 | R1 |
| Inventory | Stock adjustments | `/admin/inventory/adjustments` | SCR-A-010 | R1 |
| Inventory | Counts and discrepancies | `/admin/inventory/counts` | SCR-A-011 | R1 |
| Inventory | Returned goods inspection | `/admin/inventory/inspection` | SCR-A-019 | R1 |
| Catalog | Products | `/admin/catalog/products` | SCR-A-003 | R1 |
| Catalog | Product editor, including variants and SKUs | `/admin/catalog/products/{id}` | SCR-A-004 | R1 |
| Catalog | Categories | `/admin/catalog/categories` | SCR-A-005 | R1 |
| Customers | Customers | `/admin/customers` | SCR-A-021 | R1 |
| Customers | Customer inquiries | `/admin/support/inquiries` | SCR-A-022 | R1 |
| Customers | Notification log | `/admin/support/notifications` | SCR-A-023 | R1 |
| Approvals | Approval requests | `/admin/approvals` | SCR-A-020 | R1 |
| Reports | Operational reports | `/admin/reports` | SCR-A-024 | R1 |
| Reports | Audit log | `/admin/audit` | SCR-A-027 | R1 |
| Administration | Staff accounts | `/admin/staff` | SCR-A-025 | R1 |
| Administration | Roles and permissions | `/admin/staff/roles` | SCR-A-026 | R1 |
| Administration | Business settings | `/admin/settings` | SCR-A-028 | R1 |
| Administration | Initial catalog import and opening stock | `/admin/setup` | SCR-A-029 | R1, before launch |
| Finance | Payments, Refunds, Reconciliation, Exchange rates | `/admin/finance/...` | SCR-A-030 to SCR-A-033 | Deferred |
| Purchasing | Suppliers and purchase orders | `/admin/purchasing/...` | SCR-A-034 | R2 |
| Marketing | Promotions | `/admin/promotions` | None specified | R2 |

**Financial navigation is not shown in Release 1.** The Finance group appears only when the payment, refund, currency, tax, and invoicing decisions are made and the screens are built (SEL-42). Release 1 shows payment status on orders where it applies, read-only.

**Staff notifications.** The top bar holds an alerts button with a count of the alerts for the signed-in staff member (FR-ADM-003). Alerts link to the worklist that resolves them. Customer notifications that could not be sent are in the Notification log.

### 5.2 Top Bar

| Element | Behaviour |
|---|---|
| Sidebar toggle | Collapses the sidebar to icons on desktop; opens it as a drawer on tablet and phone |
| Global search | Finds an order by reference, a product by name or SKU, or a customer by contact detail, according to permissions |
| Alerts | Count and list of the staff member's alerts |
| Approvals shortcut | Count of requests awaiting the staff member's decision; hidden if they cannot approve anything |
| Account menu | Name, roles held, sign out |
| Environment label | Shows Test or Training in non-production environments so staff do not confuse them with live data |

### 5.3 Administration Sitemap Diagram

```mermaid
flowchart LR
    OV["Overview"] --> ORD["Orders"]
    OV --> FUL["Fulfillment"]
    OV --> INV["Inventory"]
    OV --> CATG["Catalog"]
    OV --> CUS["Customers"]
    OV --> APR["Approvals"]
    OV --> REP["Reports"]
    OV --> ADM["Administration"]
    ORD --> O1["All orders"]
    ORD --> O2["Cancellation requests"]
    ORD --> O3["Returns"]
    FUL --> F1["Delivery"]
    FUL --> F2["Store pickup"]
    FUL --> F3["Delivery parties"]
    INV --> I1["Stock overview"]
    INV --> I2["Goods receiving"]
    INV --> I3["Allocation transfers"]
    INV --> I4["Adjustments"]
    INV --> I5["Counts and discrepancies"]
    INV --> I6["Returned goods inspection"]
    CATG --> C1["Products"]
    CATG --> C2["Categories"]
    CUS --> U1["Customers"]
    CUS --> U2["Inquiries"]
    CUS --> U3["Notification log"]
    REP --> R1["Operational reports"]
    REP --> R2["Audit log"]
    ADM --> A1["Staff accounts"]
    ADM --> A2["Roles and permissions"]
    ADM --> A3["Business settings"]
    ADM --> A4["Initial setup"]
```

### 5.4 Order Management Navigation Flow

```mermaid
flowchart TD
    OV["Overview counts"] --> LIST["Order list filtered by state"]
    ALERT["Alert"] --> DET
    SEARCH["Global search by reference"] --> DET["Order details"]
    LIST --> DET
    DET --> PREP["Prepare"]
    PREP --> DLV["Delivery worklist"]
    PREP --> PUP["Pickup worklist"]
    DLV --> ASSIGN["Assign delivery party"]
    ASSIGN --> DISPATCH["Confirm dispatch"]
    DISPATCH --> OUTCOME["Record delivered or failed"]
    OUTCOME --> REVIEW["Failed delivery review"]
    PUP --> READY["Mark ready"]
    READY --> VERIFY["Verify code and confirm collection"]
    READY --> UNCOL["Awaiting collection review"]
    DET --> CANCEL["Cancellation decision"]
    DET --> EXC["Resolve exception"]
    DET --> RET["Return decision"]
```

---

## 6. Permission-Aware Navigation

### 6.1 Rules

1. **Hiding navigation is not an authorization control.** Every page and action is authorized on the server (NFR-SEC-013, NFR-SEC-014, NFR-SEC-015). Navigation visibility only reduces clutter.
2. A navigation item is shown if the staff member holds at least one permission group that opens a page in it. A group with no visible pages is hidden.
3. Within a visible page, actions the staff member may not perform are not shown. Where hiding would confuse, for example a requester looking at their own pending request, the action is shown disabled with the reason.
4. Direct access to a page without permission shows a "You do not have access to this page" state with no data, not a redirect to a page that could leak information.
5. One person may hold several roles (FR-STA-004). Their navigation is the union of their permissions; separation rules still apply to each sensitive operation (FR-STA-007).

### 6.2 Expected Visibility by Role

The table shows the expected starting point, derived from the permission groups in FR-001 Section 6.2 and the role descriptions in BA-003 and BA-004. It is not a technical RBAC matrix. Roles and their permission groups are configurable (FR-STA-005), and staff assignments are not decided (UBD-27, UBD-43, UBD-47).

Key: **Act** — visible, with actions; **View** — visible, read-only; **Own** — only records the person created or collected; **—** — not shown.

| Navigation area | Permission groups | Business Owner | Administrator | Inventory Manager | Order Manager | Accountant | Support | Store Staff (if given access) |
|---|---|---|---|---|---|---|---|---|
| Overview | PG-RPT | Act | View | View | Act | View | View | — |
| Orders: all orders, details | PG-ORD, PG-SUP | View | — | View | Act | View | Act | — |
| Orders: cancellation requests | PG-CAN | View | — | — | Act | — | View | — |
| Orders: returns | PG-RET | View | — | — | Act (UBD-27) | — | Act (UBD-27) | — |
| Fulfillment: delivery | PG-FUL | View | — | — | Act | — | View | — |
| Fulfillment: store pickup | PG-FUL, PG-PUP | View | — | — | Act | — | View | Act (handover only) |
| Fulfillment: delivery parties | PG-FUL | View | Act | — | Act | — | — | — |
| Inventory: stock, movements, receiving, counts, inspection | PG-INV | View | — | Act | View | View | — | — |
| Inventory: allocation transfers | PG-TRF | View | — | Act | — | — | — | Act (request) |
| Inventory: adjustments | PG-ADJ | Act (approve) | — | Act (request, execute) | — | — | — | — |
| Catalog: products, categories | PG-CAT | View | Act | View | — | — | — | — |
| Catalog: prices | PG-PRC | View | Act | — | — | View | — | — |
| Customers and inquiries | PG-CUS, PG-SUP | View | Act | — | View | — | Act | — |
| Notification log | PG-SUP | View | — | — | Act | — | Act | — |
| Approvals | PG-ACC, PG-ADJ, PG-REF, PG-MIG | Act | Own | Own | Own | Own | Own | Own |
| Reports | PG-RPT | Act | — | Act | Act | Act | — | — |
| Audit log | PG-AUD | Act | — | — | — | — | — | — |
| Staff accounts, roles | PG-STF, PG-ACC | Act (approve access) | Act (cannot approve) | — | — | — | — | — |
| Business settings | PG-SET | View | Act | — | — | — | — | — |
| Initial setup | PG-MIG | Act (approve) | Act | Act | — | — | — | — |
| Finance (deferred) | PG-PAY, PG-REF, PG-FIN | — | — | — | — | — | — | — |

"Own" under Approvals means the person sees their own requests and their status, and the approver view only if they hold the approving permission. The Accountant's access to financial areas begins when those screens exist.

---

## 7. Reserved Places for Later-Release and Deferred Pages

| Page | Interface | Where it will live | Release or condition | Source |
|---|---|---|---|---|
| Wishlist | Storefront | Account → Wishlist; save button on product cards and details | Release 2 | BR-CUS-011, FR-CAT-013, SCR-S-025 |
| Ratings and reviews | Storefront | Product details, below the description; write a review from a delivered or collected order | Release 2 | BR-CUS-012, FR-CAT-012, SCR-S-026 |
| Online payment step and result | Storefront | Between review and confirmation | Deferred (UBD-11) | FR-PAY-002, SCR-S-024 |
| Currency selector or dual-currency display | Storefront | Header or price component | Conditional (UBD-54, UBD-07 to UBD-09) | FR-LOC-007 |
| Promotions and coupon entry | Storefront and dashboard | Cart and review step; Marketing group | Release 2 (UBD-60) | BR-SAL-012 |
| Finance group | Dashboard | Sidebar group after Inventory | Deferred (SEL-42) | SCR-A-030 to SCR-A-033 |
| Suppliers and purchase orders | Dashboard | Purchasing group | Release 2 | BR-SUP-001, FR-SUP-006, SCR-A-034 |
| Advanced reporting | Dashboard | Reports group | Release 2 | BR-RPT-010 |
| Multiple locations | Both | Location selector in inventory and pickup | Release 3 | BR-INV-015 |

---

## 8. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
