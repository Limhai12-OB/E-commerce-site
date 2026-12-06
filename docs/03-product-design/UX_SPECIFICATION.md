# UX Specification

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-004 |
| Title | UX Specification |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d`; sources and counts in [PD-001 Section 1.1](PRODUCT_VISION.md#11-source-baseline) |
| Related documents | PD-002 User Journeys; PD-003 Information Architecture; PD-005 UI Design System; PD-006 Prototype Specification |

---

## 2. Introduction

### 2.1 Scope

This document specifies what each screen contains and how it behaves. Visual values (colour, type, spacing, component anatomy) are in PD-005. Visual composition of the priority screens is in PD-006. Behaviour required by the requirements baseline is referenced, not restated.

60 screens are specified: 26 storefront screens (`SCR-S-NNN`) and 34 administration screens (`SCR-A-NNN`). Simple screens use a compact specification. Critical screens, those that carry a critical operation of UC-001, have a full specification.

### 2.2 Readiness Codes

| Code | Meaning |
|---|---|
| Ready for visual design | Behaviour and content are defined by the baseline |
| Ready for visual design; business content shown as placeholders | Layout and behaviour are defined; the business supplies names, categories, policies, or contact details |
| Conditional | Layout is defined; part of the behaviour waits for a named business decision or proposed amendment |
| Deferred | Waits for the payment, currency, refund, tax, or invoicing decisions (SEL-42) |
| Later release | Release 2 or later; not designed in detail |

### 2.3 Priority Groups

P0 is essential for initial design and implementation, P1 is required for Release 1 operations, P2 is conditional or later release. These are design execution priorities and do not replace business requirement priorities. Counts: 34 P0, 18 P1, 8 P2.

---

## 3. Cross-Cutting Behaviour

These rules apply to every screen. Screen specifications mention them only where a screen differs.

### 3.1 States

| State | Storefront | Dashboard |
|---|---|---|
| Loading | Skeletons in the shape of the content for lists and product pages; the page frame and header render first. Buttons that submit show a progress label and are disabled until the answer arrives | Table and panel skeletons; filters and the page header stay usable |
| Empty | Says what is empty, why if known, and the next useful action. Never a blank area | Says what is empty and offers the action that fills it, if the person may take it |
| Error | Says what happened, whether anything changed, and what to do. Technical details are never shown to customers (NFR-SEC-024) | Same, with a reference code staff can give to support |
| Success | Confirms what changed, in the place where the person is looking. Consequential results stay on screen; minor saves use a toast | Toast for saves; persistent banner for consequential results such as dispatch or collection |
| No permission | Not applicable | "You do not have access to this page." No data, no hint of what exists |
| Offline or connection lost | Banner: the connection was lost; entered values are kept; Retry. For order placement, see Section 3.4 | Same |

### 3.2 Forms and Validation

1. Labels are always visible above fields. Placeholders are examples, never labels.
2. Required fields are marked "Required" in text; optional fields are marked "Optional". No asterisk-only convention.
3. Validation runs on submit and, after the first submit, when a field loses focus. It never runs while the person is typing their first value.
4. On submit with errors: an error summary at the top lists each error as a link to its field; focus moves to the summary; each field shows its message under it (NFR-ACC-004).
5. Messages say what to do: "Enter a phone number, for example 012 345 678" rather than "Invalid input". The example is illustrative.
6. Entered values are kept after an error, a language switch, or a lost connection (NFR-USA-004). Passwords are the only exception after a failed sign-in.
7. Phone numbers and addresses accept the forms used in Cambodia (FR-LOC-008). The address form does not force a postcode or a Western structure.
8. The server's answer is authoritative. Client-side checks only help the person; they never decide.

### 3.3 Consequential Actions

Consequential staff actions (NFR-USA-006) use a confirmation dialog that states:

- what will happen, in one sentence;
- the effect on stock, order state, and the customer, listed;
- what cannot be undone;
- a reason field where a rule requires one (FR-STA-011);
- a primary button that names the action ("Confirm dispatch", not "OK").

Consequential actions are: dispatch, delivery confirmation, failed delivery recording, collection confirmation, cancellation, return decisions, inspection classification, stock adjustment requests, approvals and executions, allocation transfers, publication, withdrawal, archival, price changes, account disabling, role changes, and setting changes.

### 3.4 Duplicate Prevention and Unstable Connections

1. Every submitting button is disabled while its request is in progress and shows a progress label (NFR-USA-005).
2. Order placement carries a single submission identity. If the connection drops, the review page shows "Checking whether your order was placed" and asks the server with the same identity. The customer sees either the confirmation or the reason the order was not placed; never a second order (FR-CHK-018, FR-CHK-019, NFR-REL-003).
3. Receiving, dispatch, collection, and executions behave the same way: repeating them returns the first result.

### 3.5 Prices, Totals, and Currency

1. Prices are held in USD (FR-CAT-011). The storefront shows USD prices.
2. KHR presentation is conditional. Whether KHR is shown, how it is rounded, and from which rate are not decided (UBD-54, UBD-07 to UBD-09). The price component reserves a secondary line for a KHR amount; it is hidden until the decision is made.
3. No payable total is shown unless every component is determined. If the delivery charge is not determined, the review step shows "Delivery charge: not yet available" and the order cannot be placed for delivery (FR-CHK-014). Pickup remains possible.
4. Tax treatment is not decided (UBD-22). Totals carry no tax line until it is. Nothing states that prices include or exclude tax.
5. No discounts, coupons, or struck-through prices exist in Release 1 (FR-CHK-020).

### 3.6 Placeholders for Business Content

Where content is the business's and not yet decided, design files use a visibly marked placeholder such as "[Business name]", "[Category name]", "[Pickup address]", "[Collection hours]", "[Policy text pending approval]". Placeholders are never presented as real values and are never published.

### 3.7 Dates and Times

Dates and times are shown in Cambodia's time zone in the format of the selected language (NFR-LOC-007). Relative times ("2 hours ago") are paired with the exact time in a tooltip or second line for staff.

---

## 4. Khmer and English Design Requirements

### 4.1 Storefront

| Topic | Specification |
|---|---|
| Default | Khmer for a first visit (SEL-33). A stored choice, from an earlier visit or the customer's account, takes precedence |
| Switcher | In the header on every page and in the mobile drawer and footer. Shows ខ្មែរ and English, each in its own script, with the current one marked by text and a check icon. Switching keeps the page, scroll position where possible, the cart, and entered checkout values (FR-LOC-002). The switch is a link or button with `lang` set on each name (NFR-ACC-009) |
| Persistence | Kept across pages, checkout, and visits; stored with each order and in a registered customer's account (NFR-LOC-004) |
| Navigation | All navigation labels, category names, and breadcrumbs come from localized content; category names come from the business in both languages |
| Bilingual content | Product names, descriptions, image text alternatives, policies, and contact information come from the business in both languages (FR-LOC-003) |
| Missing translation | Not substituted with the other language or a machine translation unless the business approves it (FR-LOC-004). Publication requires the configured minimum in both languages (FR-CAT-007), so missing content on published products should be rare. If an optional field is missing, it is omitted. If required content is missing, a notice says "This information is not available in Khmer" with a link to view the page in English |
| Typography | Khmer and English use different fonts and metrics (PD-005 Section 3). Khmer text has larger line height and never uses letter spacing or all-caps styles |
| Text wrapping | Khmer has no spaces between words. Text wraps at word boundaries supplied by the content or by line-breaking support; it is never truncated mid-cluster. Product names may wrap to two lines on cards; the full name is always on the product page |
| Text expansion | Layouts allow labels and buttons to grow by at least 50 percent and wrap to two lines without overlap (NFR-LOC-006). Buttons never have fixed widths |
| Form labels and validation | Labels, hints, and error messages exist in both languages and are shown in the selected language (FR-LOC-005) |
| Notifications | Sent and shown in the language stored with the order (FR-NOT-009) |
| Language markup | Each page declares its language; mixed-language fragments carry their own language attribute (NFR-ACC-007) |
| Numerals | Whether prices and quantities use Khmer or Western digits in the Khmer interface is a linguistic and business decision. The design uses Western digits as a proposal. Order references, pickup codes, and phone numbers always use Western digits so they can be read aloud and typed |
| Terminology | No official Khmer business terminology is invented here. Khmer strings in design files are illustrative and marked for linguistic review |

### 4.2 Administration Dashboard

The Administration Dashboard is in English in Release 1 (SEL-34). It is designed ready for localization: every label is externalized text (NFR-LOC-008), layouts allow text expansion, and dates use a locale-aware format. Product content fields are edited in both languages side by side, and Khmer text in the dashboard uses the Khmer font stack so staff see it as customers will.

---

## 5. Screen Inventory

### 5.1 Customer Storefront

| Screen | Name | Priority | Readiness | Use cases | Journeys |
|---|---|---|---|---|---|
| [SCR-S-001](#scr-s-001-home) | Home | P0 | Ready for visual design (UBD-31, UBD-37) | UC-SHP-001, UC-LOC-001 | UJ-DIS-001, UJ-DIS-002, UJ-LOC-001 |
| [SCR-S-002](#scr-s-002-category-listing-and-catalog) | Category listing and catalog | P0 | Ready for visual design (UBD-31) | UC-SHP-001 | UJ-DIS-001 |
| [SCR-S-003](#scr-s-003-search-results) | Search results | P0 | Ready for visual design | UC-SHP-001 | UJ-DIS-002 |
| [SCR-S-004](#scr-s-004-product-details) | Product details | P0 | Conditional (UBD-54, UBD-63, FR-INV-024) | UC-SHP-002 | UJ-DIS-001, UJ-DIS-002, UJ-DIS-003, UJ-LOC-001 |
| [SCR-S-005](#scr-s-005-shopping-cart) | Shopping cart | P0 | Conditional (UBD-58) | UC-SHP-003, UC-SHP-004 | UJ-PUR-001, UJ-PUR-002, UJ-PUR-003 |
| [SCR-S-006](#scr-s-006-checkout-contact-details) | Checkout: contact details | P0 | Ready for visual design | UC-CHK-001, UC-CHK-002 | UJ-PUR-001, UJ-PUR-002 |
| [SCR-S-007](#scr-s-007-checkout-delivery-or-pickup) | Checkout: delivery or pickup | P0 | Conditional (UBD-13, UBD-14, UBD-32, UBD-33, UBD-63) | UC-CHK-004, UC-CHK-005 | UJ-PUR-001, UJ-PUR-002, UJ-PUR-004, UJ-PUR-005 |
| [SCR-S-008](#scr-s-008-checkout-review-and-place-order) | Checkout: review and place order | P0 | Conditional (UBD-11, UBD-14, UBD-22, UBD-29, UBD-54) | UC-CHK-003 | UJ-PUR-001, UJ-PUR-002, UJ-LOC-001 |
| [SCR-S-009](#scr-s-009-order-confirmation) | Order confirmation | P0 | Ready for visual design | UC-CHK-003 | UJ-PUR-001, UJ-PUR-002 |
| [SCR-S-010](#scr-s-010-sign-in) | Sign in | P0 | Ready for visual design | UC-ACC-002 | UJ-PUR-002 |
| [SCR-S-011](#scr-s-011-registration) | Registration | P0 | Conditional (UBD-25) | UC-ACC-001 | UJ-PUR-002 |
| [SCR-S-012](#scr-s-012-account-recovery) | Account recovery | P1 | Conditional (UBD-25) | UC-ACC-002 | — |
| [SCR-S-013](#scr-s-013-account-overview-and-profile) | Account overview and profile | P0 | Ready for visual design | UC-ACC-003 | UJ-ORD-001 |
| [SCR-S-014](#scr-s-014-saved-addresses) | Saved addresses | P1 | Ready for visual design | UC-ACC-003 | UJ-PUR-004 |
| [SCR-S-015](#scr-s-015-order-history) | Order history | P0 | Ready for visual design | UC-ORD-001 | UJ-ORD-001 |
| [SCR-S-016](#scr-s-016-order-details-and-tracking) | Order details and tracking | P0 | Ready for visual design | UC-ORD-001, UC-ORD-002 | UJ-ORD-001, UJ-ORD-002, UJ-ORD-003, UJ-ORD-004 |
| [SCR-S-017](#scr-s-017-guest-order-access) | Guest order access | P0 | Conditional (UBD-25) | UC-ORD-002 | UJ-ORD-002 |
| [SCR-S-018](#scr-s-018-cancellation-request) | Cancellation request | P1 | Ready for visual design | UC-ORD-003 | UJ-ORD-003 |
| [SCR-S-019](#scr-s-019-return-request) | Return request | P1 | Conditional (UBD-20) | UC-ORD-004 | UJ-ORD-004 |
| [SCR-S-020](#scr-s-020-notifications) | Notifications | P1 | Ready for visual design | UC-ORD-001 | UJ-ORD-001 |
| [SCR-S-021](#scr-s-021-contact-and-support) | Contact and support | P0 | Ready for visual design (UBD-26) | UC-SPT-001 | UJ-SPT-001 |
| [SCR-S-022](#scr-s-022-information-and-policy-pages) | Information and policy pages | P1 | Ready for visual design (UBD-20, UBD-29, UBD-32, UBD-33, UBD-40) | UC-CHK-005 | UJ-DIS-003, UJ-PUR-005, UJ-SPT-001 |
| [SCR-S-023](#scr-s-023-system-pages-not-found-unavailable-connection-lost) | System pages: not found, unavailable, connection lost | P1 | Ready for visual design | UC-SHP-004 | UJ-PUR-003 |
| [SCR-S-024](#scr-s-024-online-payment-step-and-payment-result) | Online payment step and payment result | P2 | Deferred (UBD-10, UBD-11, UBD-15, UBD-57) | UC-PAY-001 | — |
| [SCR-S-025](#scr-s-025-wishlist) | Wishlist | P2 | Later release (UBD-38) | — | UJ-LTR-001 |
| [SCR-S-026](#scr-s-026-product-ratings-and-reviews) | Product ratings and reviews | P2 | Later release (UBD-38, UBD-62) | — | UJ-LTR-002 |

### 5.2 Administration Dashboard

| Screen | Name | Priority | Readiness | Use cases | Journeys |
|---|---|---|---|---|---|
| [SCR-A-001](#scr-a-001-staff-sign-in) | Staff sign-in | P0 | Conditional (UBD-25) | UC-STA-001 | UJ-STA-001 |
| [SCR-A-002](#scr-a-002-dashboard-overview) | Dashboard overview | P0 | Ready for visual design | UC-ADM-001 | UJ-STA-001, UJ-FUL-006, UJ-RPT-001, UJ-CFG-001 |
| [SCR-A-003](#scr-a-003-product-list) | Product list | P0 | Ready for visual design | UC-CAT-001 | UJ-CAT-001, UJ-CAT-003 |
| [SCR-A-004](#scr-a-004-product-editor) | Product editor | P0 | Conditional (UBD-41, UBD-06) | UC-CAT-001, UC-CAT-002, UC-CAT-003 | UJ-CAT-001, UJ-CAT-002, UJ-CAT-003 |
| [SCR-A-005](#scr-a-005-category-management) | Category management | P0 | Ready for visual design | UC-CAT-001 | UJ-CAT-001 |
| [SCR-A-006](#scr-a-006-inventory-overview) | Inventory overview | P0 | Ready for visual design | UC-INV-002 | UJ-INV-003 |
| [SCR-A-007](#scr-a-007-sku-stock-record-and-movement-history) | SKU stock record and movement history | P0 | Ready for visual design | UC-INV-002, UC-INV-004 | UJ-INV-002 |
| [SCR-A-008](#scr-a-008-goods-receiving) | Goods receiving | P0 | Ready for visual design | UC-INV-001 | UJ-INV-002 |
| [SCR-A-009](#scr-a-009-online-allocation-transfers) | Online allocation transfers | P0 | Conditional (UBD-61) | UC-INV-002 | UJ-INV-003 |
| [SCR-A-010](#scr-a-010-stock-adjustments) | Stock adjustments | P0 | Conditional (UBD-45) | UC-INV-003 | UJ-INV-004, UJ-INV-005, UJ-APR-001 |
| [SCR-A-011](#scr-a-011-physical-count-and-discrepancy) | Physical count and discrepancy | P1 | Conditional (UBD-45, BA-A05) | UC-INV-004, UC-INV-005 | UJ-INV-005 |
| [SCR-A-012](#scr-a-012-order-list) | Order list | P0 | Ready for visual design | UC-FUL-001, UC-SPT-002 | UJ-FUL-001 |
| [SCR-A-013](#scr-a-013-order-details) | Order details | P0 | Ready for visual design | UC-FUL-001, UC-CAN-001, UC-SPT-002 | UJ-INV-005, UJ-FUL-001, UJ-FUL-002, UJ-CAN-001, UJ-SPT-002 |
| [SCR-A-014](#scr-a-014-delivery-management) | Delivery management | P0 | Conditional (UBD-12, UBD-19) | UC-FUL-001, UC-FUL-002, UC-FUL-003, UC-FUL-004, UC-FUL-005 | UJ-FUL-001, UJ-FUL-002, UJ-FUL-003 |
| [SCR-A-015](#scr-a-015-delivery-parties) | Delivery parties | P1 | Conditional (UBD-12) | UC-FUL-002 | UJ-FUL-002 |
| [SCR-A-016](#scr-a-016-pickup-management) | Pickup management | P0 | Conditional (UBD-47, BA-A04) | UC-FUL-006, UC-FUL-007, UC-FUL-008 | UJ-FUL-004, UJ-FUL-005, UJ-FUL-006 |
| [SCR-A-017](#scr-a-017-cancellation-requests) | Cancellation requests | P1 | Ready for visual design | UC-CAN-001 | UJ-CAN-001 |
| [SCR-A-018](#scr-a-018-return-requests) | Return requests | P1 | Conditional (UBD-20, UBD-27) | UC-RET-001 | UJ-RET-001 |
| [SCR-A-019](#scr-a-019-returned-goods-receipt-and-inspection) | Returned goods receipt and inspection | P0 | Ready for visual design | UC-RET-002 | UJ-FUL-003, UJ-RET-001 |
| [SCR-A-020](#scr-a-020-approval-requests) | Approval requests | P0 | Conditional (UBD-27, UBD-43, UBD-45, BA-A01, BA-A02) | UC-STA-004 | UJ-INV-001, UJ-INV-004, UJ-INV-005, UJ-APR-001, UJ-STF-001 |
| [SCR-A-021](#scr-a-021-customers) | Customers | P1 | Ready for visual design | UC-SPT-002, UC-ACC-003 | UJ-SPT-002 |
| [SCR-A-022](#scr-a-022-customer-inquiries) | Customer inquiries | P1 | Ready for visual design | UC-SPT-002 | UJ-SPT-002 |
| [SCR-A-023](#scr-a-023-notification-log) | Notification log | P1 | Conditional (UBD-25) | UC-ADM-003 | UJ-CFG-001 |
| [SCR-A-024](#scr-a-024-operational-reports) | Operational reports | P1 | Ready for visual design | UC-ADM-001 | UJ-RPT-001 |
| [SCR-A-025](#scr-a-025-staff-accounts) | Staff accounts | P0 | Ready for visual design | UC-STA-002 | UJ-STF-001 |
| [SCR-A-026](#scr-a-026-roles-and-permissions) | Roles and permissions | P1 | Conditional (UBD-27, UBD-43) | UC-STA-003 | UJ-APR-001, UJ-STF-001 |
| [SCR-A-027](#scr-a-027-audit-log) | Audit log | P0 | Ready for visual design | UC-ADM-002 | UJ-RPT-001 |
| [SCR-A-028](#scr-a-028-business-settings) | Business settings | P1 | Ready for visual design (UBD-13, UBD-14, UBD-26, UBD-32, UBD-33, UBD-63) | UC-ADM-003 | UJ-CFG-001 |
| [SCR-A-029](#scr-a-029-initial-catalog-import-and-opening-stock) | Initial catalog import and opening stock | P1 | Conditional (UBD-03, UBD-05, UBD-61) | UC-MIG-001 | UJ-INV-001 |
| [SCR-A-030](#scr-a-030-payments-and-offline-payment-records) | Payments and offline payment records | P2 | Deferred (UBD-11, UBD-19, UBD-46) | UC-PAY-002 | — |
| [SCR-A-031](#scr-a-031-refunds) | Refunds | P2 | Deferred (UBD-21, UBD-44) | UC-PAY-003 | — |
| [SCR-A-032](#scr-a-032-financial-reports-and-reconciliation) | Financial reports and reconciliation | P2 | Deferred (UBD-46, UBD-59, UBD-22, UBD-23) | UC-PAY-005 | — |
| [SCR-A-033](#scr-a-033-exchange-rates) | Exchange rates | P2 | Deferred (UBD-07, UBD-08, UBD-09) | UC-PAY-004 | — |
| [SCR-A-034](#scr-a-034-suppliers-and-purchase-orders) | Suppliers and purchase orders | P2 | Later release (UBD-39) | — | — |

---

## 6. Storefront Screens — Discovery

### SCR-S-001 Home

| Field | Specification |
|---|---|
| Purpose | Orient a visitor and lead them to products |
| Primary users | All customer personas; first-time visitors (UJ-DIS-001) |
| Entry points | Direct visit, shared links, business identity link in the header |
| Required information | Business identity placeholder; category entry points; a selection of published products; short business information: delivery area, pickup option, contact |
| Layout regions | Header; search (prominent on mobile, under the header); category entry points as a grid of tiles or a scrollable row; product discovery sections; business information band; footer |
| Product discovery sections | Release 1 has no featured-product or merchandising requirement. The proposal uses only data the baseline supports: one section per top-level category showing published products from it. A configurable featured selection is a design option that needs a new requirement and a business owner for the content; it is not a Release 1 dependency and no promotion system is assumed (BR-SAL-012 is Release 2) |
| Product cards | Image, name in the selected language, USD price ("from" the lowest SKU price when SKUs differ), availability label. Out-of-stock products stay visible (SEL-23) |
| Main actions | Open a category; search; open a product |
| Secondary actions | Switch language; track an order; contact |
| Loading | Header and search first; category tiles and product sections as skeletons |
| Empty | If no products are published, the home page shows categories and business information only; no empty product rows |
| Error | Sections that fail show a compact error with Retry; the rest of the page stays usable |
| Responsive | Phones: one-column sections, category row scrolls horizontally with visible overflow cue; tablets: two to three product columns; desktop: four columns |
| Accessibility | One `h1` (business name placeholder); each section has a heading; horizontal scrolling rows are also reachable by keyboard and show all items on a "See all" page |
| Content not invented | No banners, campaign claims, testimonials, or ratings. Hero imagery only if the business supplies it |
| Related use cases | UC-SHP-001, UC-LOC-001 |
| Related requirements | FR-LOC-001 to FR-LOC-003, FR-STO-001, FR-STO-002, FR-STO-005; NFR-PER-003, NFR-USA-001 |
| Related acceptance criteria | AC-CAT-007, AC-LOC-001 to AC-LOC-004, AC-PER-001 |
| Related journeys | UJ-DIS-001, UJ-DIS-002, UJ-LOC-001 |
| Release and readiness | Release 1; P0; Ready for visual design; business content shown as placeholders; depends on UBD-31, UBD-37 |

### SCR-S-002 Category listing and catalog

| Field | Specification |
|---|---|
| Purpose | Browse published products in a category or the whole catalog |
| Primary users | PER-CUS-003, PER-CUS-001 |
| Entry points | Category navigation, home tiles, breadcrumbs |
| Required information | Category name and optional description; subcategory links; product grid; result count; active filters |
| Layout regions | Breadcrumbs; heading and count; filter and sort bar; product grid; pagination |
| Filters | Category and subcategory; characteristics the business maintains on products (FR-STO-003); availability: "Show only available" toggle. No price slider is assumed; a price range filter is a design option once catalog size is known |
| Sorting | Proposed options: Relevance or default order set by the business, Newest, Price low to high, Price high to low, Name. Sort options are a design matter (FR-STO-003) and stay configurable |
| Pagination | Numbered pages with Previous and Next, and a page size suited to the device. Proposed over infinite scrolling: it keeps the footer reachable, gives shareable positions, and works with assistive technology. "Load more" is an acceptable alternative if it keeps the address in step |
| Mobile filters | "Filter and sort" button opens a full-height dialog with filters, a live result count, Apply and Clear all. Active filters appear as removable chips under the heading |
| Main actions | Open a product; apply filters; change sort |
| Loading | Grid skeleton; filters remain usable; the count updates when results arrive |
| Empty | "No products match these filters" with Clear all; for an empty category: "No products in this category yet" with a link to all categories |
| Error | Retry; other navigation stays usable |
| Responsive | 2 columns on phones, 3 on tablets, 4 on desktop; filters in a left column from 1024 px |
| Accessibility | Result count announced politely after changes; filter controls are native checkboxes and radio buttons; focus is not moved on filter change |
| Related use cases | UC-SHP-001 |
| Related requirements | FR-CAT-010, FR-STO-001, FR-STO-003, FR-STO-005; NFR-PER-003, NFR-SCL-002, NFR-USA-007 |
| Related acceptance criteria | AC-CAT-007, AC-PER-001 |
| Related journeys | UJ-DIS-001 |
| Release and readiness | Release 1; P0; Ready for visual design; business content shown as placeholders; depends on UBD-31 |

### SCR-S-003 Search results

| Field | Specification |
|---|---|
| Purpose | Show products matching a term in Khmer or English |
| Entry points | Header search |
| Required information | The term; result count; results as product cards; filters and sort as SCR-S-002 |
| Validation | Empty submissions are ignored; very long terms are cut to a maximum length set in Task 12 |
| Empty | "No results for [term]". Suggestions: check spelling, try the other language, browse categories. No invented suggestions or "did you mean" unless search supports it |
| Error | "Search is not available right now." Retry and category links |
| Search implementation | Not decided here. Matching, Khmer segmentation, and ranking are Task 12 decisions; TGT-02 is the proposed response target |
| Accessibility | Results heading includes the term; count announced |
| Related use cases | UC-SHP-001 |
| Related requirements | FR-STO-002, FR-STO-003, FR-STO-005; NFR-LOC-001, NFR-PER-001 |
| Related acceptance criteria | AC-CAT-007, AC-PER-001 |
| Related journeys | UJ-DIS-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-004 Product details

| Field | Specification |
|---|---|
| Purpose | Let a customer decide whether and which variant to buy |
| Primary users | PER-CUS-003, PER-CUS-001 |
| Entry points | Product cards, search results, shared links |
| Required information | Image gallery; name; description; variant attributes and values; price of the selected SKU; availability of the selected SKU; quantity; delivery and pickup information; links to policies |
| Layout regions | Breadcrumbs; gallery; purchase panel (name, price, availability, variant selectors, quantity, Add to cart); delivery and pickup summary; description and specifications; policy links |
| Image gallery | Main image with thumbnails; swipe on touch; zoom in a dialog; every image has a text alternative in the selected language (FR-CAT-008). Images change with the selected variant if the business supplies variant images |
| Variant selection | One control per attribute. Values are buttons for short sets and a select for long ones. Each value shows availability: unavailable values stay visible, marked "Out of stock" or "Unavailable", and remain selectable so the customer can see the price and state, but Add to cart is disabled. The address updates with the selected SKU |
| Price presentation | USD price of the selected SKU. A KHR line is reserved and hidden until currency presentation is decided (FR-LOC-007). Before a variant is chosen, show "from" the lowest price if SKU prices differ |
| Availability indicator | Derived from available online stock only (FR-STO-005): In stock; Low stock, only if the business sets a level for the SKU (FR-INV-006); Out of stock; Unavailable for a SKU on sales hold if FR-INV-024 is approved. Always text and icon, never colour alone. No exact quantities are shown to customers unless the business decides otherwise |
| Quantity selection | Stepper from 1; the maximum is checked by the server at cart and checkout, not promised here |
| Add to cart | Adds the selected SKU and quantity; success shows a confirmation with "View cart" and keeps the customer on the page. Refusals state why (out of stock, unavailable, withdrawn) |
| Delivery or pickup information | "Home delivery in [service area]"; "Pickup at [pickup location]"; configured estimates if they exist (FR-CHK-011); charges are not shown here unless delivery pricing is decided |
| Reviews and wishlist | Not shown in Release 1 (Release 2, UBD-38). No rating stars or placeholders |
| Loading | Gallery and purchase panel skeletons |
| Error | Product not found or withdrawn: "This product is no longer available" with category link (HTTP not found semantics) |
| Responsive | Phones: gallery first, then name, price, availability, variants, quantity; a sticky bottom bar with price and Add to cart appears once the main button scrolls out of view. Desktop: gallery left, purchase panel right, sticky within the viewport |
| Accessibility | Variant controls are grouped with a legend naming the attribute; availability changes announced politely; the sticky bar does not cover focused elements |
| Related use cases | UC-SHP-002 |
| Related requirements | FR-CAT-010, FR-CHK-001, FR-LOC-003, FR-LOC-004, FR-LOC-007, FR-STO-004, FR-STO-005; NFR-ACC-005, NFR-PER-004, NFR-USA-007 |
| Related acceptance criteria | AC-CAT-006, AC-PER-004 |
| Related journeys | UJ-DIS-001, UJ-DIS-002, UJ-DIS-003, UJ-LOC-001 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-54, UBD-63, FR-INV-024 |

---

## 7. Storefront Screens — Cart and Checkout

### SCR-S-005 Shopping cart

| Field | Specification |
|---|---|
| Purpose | Review intended purchases before checkout |
| Entry points | Header cart button; confirmation after Add to cart |
| Required information | For each line: image, product name, selected variant values, SKU price, quantity, line total, availability check result; cart subtotal; notice that items are not reserved |
| Layout regions | Heading with item count; line list; summary panel (subtotal; delivery charge "calculated at checkout"; Checkout button); continue shopping link |
| Quantity controls | Stepper per line; changes save immediately with progress on the line; the server may lower the quantity to what is available and says so |
| Remove | Remove button per line with an Undo toast for a few seconds |
| Price summary | Subtotal only. No total, no charges, no tax line (Section 3.5) |
| Availability changes | Lines rechecked on open and before checkout (FR-CHK-003). A changed line shows a notice on the line: "Price changed from [old] to [new]", "Only [n] available", "Out of stock", or "No longer available". Checkout is blocked only by lines that cannot be bought, and the summary says which |
| Not guaranteed | Text under the summary: "Items in your cart are not reserved. Prices and availability are confirmed when you place your order." |
| Main actions | Checkout |
| Secondary actions | Change quantity; remove; continue shopping |
| Empty | "Your cart is empty" with links to categories and search |
| Interrupted cart recovery | A returning customer sees the restored cart with any changes flagged (FR-CHK-004). If the retention period is over, the empty state explains it once (UBD-58) |
| Error | Line update failed: the line shows the last confirmed quantity and Retry |
| Responsive | Phones: lines stacked, summary below with a sticky Checkout bar; desktop: two columns |
| Accessibility | Each line is a list item with its name in the remove button's accessible name ("Remove [product], [variant]"); changes announced politely |
| Related use cases | UC-SHP-003, UC-SHP-004 |
| Related requirements | FR-CHK-001 to FR-CHK-005, FR-CHK-020; NFR-USA-004, NFR-USA-009 |
| Related acceptance criteria | AC-CHK-004, AC-CHK-008, AC-INV-004 |
| Related journeys | UJ-PUR-001, UJ-PUR-002, UJ-PUR-003 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-58 |

### SCR-S-006 Checkout: contact details

| Field | Specification |
|---|---|
| Purpose | Collect the contact details needed for the order |
| Entry points | Cart → Checkout |
| Required information | Guest or sign-in choice (when not signed in); full name; phone; email; which of these are required is set by the business, and the form shows only what is required or useful (NFR-PRV-001) |
| Layout regions | Step indicator (1 Contact, 2 Delivery or pickup, 3 Review); guest and sign-in choice as two equal options; form; order summary (collapsed on phones); Continue |
| Validation | Section 3.2; Cambodian phone formats accepted |
| Main actions | Continue |
| Secondary actions | Sign in; back to cart |
| Error | Field errors with summary; values kept |
| Success | Moves to step 2 with focus on its heading |
| Accessibility | Step indicator announces "Step 1 of 3"; autocomplete attributes on contact fields |
| Related use cases | UC-CHK-001, UC-CHK-002 |
| Related requirements | FR-ACC-008, FR-CHK-006, FR-CHK-007, FR-LOC-005, FR-LOC-008; NFR-ACC-004, NFR-PRV-001, NFR-USA-004 |
| Related acceptance criteria | AC-ACC-003, AC-CHK-001 to AC-CHK-003, AC-CHK-009, AC-CHK-010, AC-LOC-008 |
| Related journeys | UJ-PUR-001, UJ-PUR-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-007 Checkout: delivery or pickup

| Field | Specification |
|---|---|
| Purpose | Choose how the order reaches the customer |
| Required information | Two options: Home delivery and Store pickup, each with a one-line explanation; for delivery: address, service area result, estimate if configured, charge if determined; for pickup: location, collection hours, readiness estimate if configured |
| Layout regions | Step indicator; fulfillment method as large radio cards; address form or saved address list (delivery) or pickup details (pickup); summary; Continue |
| Address | Saved addresses for registered customers with Use this address; new address form with Cambodian fields: house and street, village or area, commune (sangkat), district (khan), city or province, landmark or directions note, recipient phone. Field set to be confirmed with the business and linguistic review |
| Service area | Checked when the address is complete. Outside: "We deliver only within [service area] for now." with a Choose pickup instead button. How the area is defined is not decided (UBD-13) |
| Fulfillment estimate | Shown as an estimate ("Usually [estimate]") only if staff configured it (FR-CHK-011). If none is configured, no estimate line appears |
| Unresolved delivery pricing | If no delivery pricing is approved, the delivery option shows "Delivery charge not yet available" and Continue is disabled for delivery with that reason. Pickup stays available (FR-CHK-014, NFR-CFG-002) |
| Pickup location | Shown from settings (FR-PUP-002). If not configured, the pickup option shows "Pickup details not available yet" and is disabled |
| Main actions | Continue |
| Validation | Address fields; service area; method required |
| Error | Service area check unavailable: Retry; the customer may choose pickup |
| Responsive | Radio cards stacked on phones, side by side from 600 px |
| Accessibility | Radio cards are a native radio group; disabled options remain focusable via their explanation text, not as disabled controls |
| Related use cases | UC-CHK-004, UC-CHK-005 |
| Related requirements | FR-ACC-006, FR-CHK-008 to FR-CHK-011, FR-CHK-014; NFR-CFG-002, NFR-LOC-007 |
| Related acceptance criteria | AC-CHK-005 to AC-CHK-007, AC-PUP-001 |
| Related journeys | UJ-PUR-001, UJ-PUR-002, UJ-PUR-004, UJ-PUR-005 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-13, UBD-14, UBD-32, UBD-33, UBD-63 |

### SCR-S-008 Checkout: review and place order

| Field | Specification |
|---|---|
| Purpose | Let the customer confirm exactly what they are buying and place the order once |
| Required information | Lines with variants, quantities, prices, line totals; contact details; fulfillment method with address or pickup details; estimate if configured; subtotal; delivery charge if determined; total and currency; payment method selection only once approved; terms acceptance where required; edit links for each section |
| Layout regions | Step indicator; sections with Edit links; payment section (conditional); terms (conditional); totals; Place order |
| Payment selection | Conditional on UBD-11 and FR-CHK-012. Shows only methods approved for the chosen fulfillment method. Until any method is approved, the section is a placeholder in design and the order cannot be placed in production. No provider names or logos are assumed |
| Totals | Every component shown with its currency. If any component is not determined, no total is shown and Place order is disabled with the reason (Section 3.5). The placed order's amounts match what is shown (FR-CHK-013) |
| Terms acceptance | A checkbox and links, only where approved policies or law require it (FR-CHK-016) |
| Place order | Single primary button labelled "Place order" with the total in its accessible description. Disabled during submission with progress text |
| Changed prices | Server rejects with new values: the review shows "The price of [product] changed from [old] to [new]. Review your order and place it again." The changed lines are highlighted; totals recalculated |
| Insufficient inventory | "Only [n] of [product] are available now." Options: change quantity here or return to cart. No order and no reservation exist |
| Duplicate submission | Prevented by Section 3.4; a repeat returns the existing order's confirmation |
| Interrupted checkout | After a connection loss: "Checking whether your order was placed" then confirmation or a clear "Your order was not placed" with the reason (FR-CHK-019) |
| External payment dependency failure | Deferred with online payment (SCR-S-024). The pattern: the order is not confirmed until payment is verified; the customer is told the status within the proposed limit (TGT-33); no charge without an order |
| Loading | Totals skeleton while revalidating |
| Success | Confirmation page |
| Responsive | Phones: sections stacked, sticky bar with total and Place order; desktop: summary column right |
| Accessibility | Errors from the server are announced and focus moves to the first affected line |
| Related use cases | UC-CHK-003 |
| Related requirements | FR-CHK-012, FR-CHK-013, FR-CHK-015 to FR-CHK-019, FR-LOC-007; NFR-REL-002, NFR-REL-003, NFR-USA-005, NFR-USA-008 |
| Related acceptance criteria | AC-ACC-006, AC-AVL-002, AC-AVL-003, AC-INV-001 to AC-INV-003, AC-NOT-001 to AC-NOT-003, AC-ORD-001 to AC-ORD-003, AC-PER-002, AC-PER-005 |
| Related journeys | UJ-PUR-001, UJ-PUR-002, UJ-LOC-001 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-11, UBD-14, UBD-22, UBD-29, UBD-54 |

### SCR-S-009 Order confirmation

| Field | Specification |
|---|---|
| Purpose | Confirm the order unmistakably and say what happens next |
| Required information | "Order placed" heading; order reference in large type; summary; fulfillment method and next step ("We will tell you when your order is ready for pickup" or "We will tell you when it is on its way"); how to find the order later: account link for registered customers, guest order access instructions for guests; contact |
| Main actions | View order (registered); Continue shopping |
| Secondary actions | Copy order reference |
| States | Shown only to the session that placed the order. Reloading keeps it within that session; later the order is reached through the account or guest access |
| Accessibility | Focus on the heading; the reference is selectable text, not an image |
| Related use cases | UC-CHK-003 |
| Related requirements | FR-NOT-001, FR-ORD-001, FR-ORD-003; NFR-REL-004 |
| Related acceptance criteria | AC-ACC-006, AC-AVL-002, AC-AVL-003, AC-INV-001 to AC-INV-003, AC-NOT-001 to AC-NOT-003, AC-ORD-001 to AC-ORD-003, AC-PER-002, AC-PER-005 |
| Related journeys | UJ-PUR-001, UJ-PUR-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

---

## 8. Storefront Screens — Account

### SCR-S-010 Sign in

| Field | Specification |
|---|---|
| Purpose | Let a registered customer sign in |
| Required information | Email; password with Show password; Forgot password link; Create account link; Continue as guest link when coming from checkout |
| Validation and errors | One neutral message for any failed sign-in: "The email or password is not correct." No statement about whether the email is registered (NFR-SEC-004). Rate limits produce "Too many attempts. Try again in [time]." |
| Success | Returns to the page the customer came from, including the checkout step |
| Accessibility | Password managers supported (autocomplete attributes, paste allowed); no cognitive tests (NFR-ACC-013) |
| Related use cases | UC-ACC-002 |
| Related requirements | FR-ACC-003; NFR-ACC-013, NFR-SEC-004, NFR-SEC-005 |
| Related acceptance criteria | AC-SEC-004 to AC-SEC-006, AC-SEC-018 |
| Related journeys | UJ-PUR-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-011 Registration

| Field | Specification |
|---|---|
| Purpose | Create a customer account |
| Required information | Email; password with rules shown before typing; name; phone if the business requires it; privacy notice link |
| Duplicate email | Neutral response for existing addresses: the same success screen; a notice goes to the address holder (FR-ACC-001). Exact wording is an open point (UC-001 Section 9) |
| Contact verification | Only if the business's policy requires it (FR-ACC-002); design includes an optional verification step, hidden by default |
| Password rules | Customer minimum proposed at 8 characters; 15 offered as an option (TGT-21, subject to approval). Rules are listed, met rules are ticked, with text not only colour |
| Related use cases | UC-ACC-001 |
| Related requirements | FR-ACC-001, FR-ACC-002; NFR-ACC-004, NFR-SEC-002, NFR-SEC-004 |
| Related acceptance criteria | AC-SEC-001 to AC-SEC-003 |
| Related journeys | UJ-PUR-002 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-25 |

### SCR-S-012 Account recovery

| Field | Specification |
|---|---|
| Purpose | Let a customer regain access |
| Flow | Enter email → neutral message ("If an account exists, we have sent instructions") → verify through the recovery channel → set a new password → signed out everywhere else (NFR-SEC-006) |
| Conditional | Channel and form of verification wait for UBD-25; the screens are channel-neutral (code entry or link landing) |
| Errors | Expired or used token: explanation and Request again |
| Related use cases | UC-ACC-002 |
| Related requirements | FR-ACC-004, FR-ACC-011; NFR-SEC-004, NFR-SEC-006 |
| Related acceptance criteria | AC-SEC-004 to AC-SEC-006, AC-SEC-018 |
| Related journeys | — |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-25 |

### SCR-S-013 Account overview and profile

| Field | Specification |
|---|---|
| Purpose | Central place for a registered customer |
| Layout regions | Account navigation (Overview, Orders, Addresses, Notifications, Sign out); recent orders (up to three); profile details with Edit; language preference; Close account in a separate section |
| Profile editing | Name, phone, language preference. Email change follows verification once the channel is decided |
| Account closure | Explains that orders are kept and the account can no longer be used; requires password re-entry; confirmation dialog (FR-ACC-013). What happens to the email address later is not decided (NFR-PRV-006); the screen does not promise reuse |
| Responsive | Account navigation becomes a horizontal tab row on phones |
| Related use cases | UC-ACC-003 |
| Related requirements | FR-ACC-005, FR-ACC-013; NFR-PRV-005, NFR-PRV-007 |
| Related acceptance criteria | AC-PRV-002 to AC-PRV-004 |
| Related journeys | UJ-ORD-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-014 Saved addresses

| Field | Specification |
|---|---|
| Purpose | Maintain delivery addresses |
| Behaviour | List with default marked; Add, Edit, Delete, Set as default. Editing an address does not change orders already placed (FR-ORD-002) |
| Empty | "No saved addresses." Add address |
| Related use cases | UC-ACC-003 |
| Related requirements | FR-ACC-006, FR-LOC-008; NFR-ACC-004 |
| Related acceptance criteria | AC-PRV-002 to AC-PRV-004 |
| Related journeys | UJ-PUR-004 |
| Release and readiness | Release 1; P1; Ready for visual design |

---

## 9. Storefront Screens — Orders and Support

### SCR-S-015 Order history

| Field | Specification |
|---|---|
| Purpose | Find a past or current order |
| Required information | Per order: reference, date placed, number of items, total, order status, fulfillment status; payment status where it applies |
| Behaviour | Newest first; paginated; a filter for Current and Past |
| Empty | "You have no orders yet." Guest orders placed before registering are not shown and the page says so with a link to guest order access (FR-ACC-012) |
| Related use cases | UC-ORD-001 |
| Related requirements | FR-ACC-007, FR-STO-006; NFR-USA-007 |
| Related acceptance criteria | AC-LOC-005, AC-NOT-004, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-SEC-009 |
| Related journeys | UJ-ORD-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-016 Order details and tracking

| Field | Specification |
|---|---|
| Purpose | Show everything about one order and the actions available now |
| Primary users | Registered owner; verified guest (same screen, different access) |
| Required information | Reference and date; three separate status panels: Order, Payment (where applicable), Delivery or Pickup (FR-ORD-006, FR-STO-006); timeline of state changes with dates and times; lines as ordered (snapshot prices, variant values); totals as placed; address or pickup location and hours; pickup code once the order is ready for pickup; request statuses (cancellation, return) |
| Status presentation | Customer-facing labels from PD-005 Section 7.2, each with a one-line explanation, for example "Ready for pickup: bring your pickup code to [pickup location]". Internal states such as Assigned are not shown to customers |
| Main actions | Request cancellation (only while allowed: before dispatch or collection, FR-RET-001); Request a return (only for delivered or collected orders); Contact support about this order |
| Secondary actions | Copy reference; view policies |
| Pickup code | Shown in large, spaced characters with a Copy button. For guests, shown only within verified access (NFR-SEC-034) |
| Empty | Not applicable |
| Error | Not found or no access: the same message for both ("We could not find this order"), so existence is not revealed |
| Responsive | Status panels stacked on phones; three columns from 1024 px |
| Accessibility | Each status panel has a heading; status conveyed by text and icon (NFR-ACC-008); timeline is an ordered list |
| Related use cases | UC-ORD-001, UC-ORD-002 |
| Related requirements | FR-ACC-007, FR-ACC-009, FR-ORD-006 to FR-ORD-008, FR-STO-006; NFR-ACC-008, NFR-LOC-007, NFR-USA-007 |
| Related acceptance criteria | AC-LOC-005, AC-NOT-004, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-SEC-009, AC-SEC-014 to AC-SEC-016 |
| Related journeys | UJ-ORD-001, UJ-ORD-002, UJ-ORD-003, UJ-ORD-004 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-S-017 Guest order access

| Field | Specification |
|---|---|
| Purpose | Let a guest prove they may see an order |
| Primary users | Guest customers (PER-CUS-001) |
| Entry points | Track order link in the header, footer, and confirmation |
| Step 1: Identify | Fields: order reference and the contact detail used for the order. Submit: "Send verification code" |
| Neutral response | Always: "If these details match an order, we have sent a verification code to the contact detail you entered." Nothing about the order is shown until the code is verified (FR-ACC-009, NFR-SEC-004) |
| Step 2: Verify | Code entry field (single field, numeric keyboard where the code is numeric, paste allowed); Verify; Send a new code (enabled after a short wait) |
| Invalid code | "That code is not correct. Check it and try again." Limits apply (TGT-18 proposed); the remaining count is not displayed |
| Expired code | "This code has expired. Send a new code." |
| Too many attempts | "Too many attempts. Try again later or contact us." with the support link |
| Authorized display | SCR-S-016 within the verified session; a banner shows that access ends after a period of inactivity, with Sign out of this order |
| Conditional | Channel not selected (UBD-25). The design is channel-neutral: "a code sent to the contact detail you entered" |
| Accessibility | No requirement to remember or transcribe beyond the code entry WCAG 2.2 allows; autocomplete for one-time codes; errors announced |
| Related use cases | UC-ORD-002 |
| Related requirements | FR-ACC-009, FR-ACC-011; NFR-ACC-013, NFR-SEC-004, NFR-SEC-033 |
| Related acceptance criteria | AC-SEC-014 to AC-SEC-016 |
| Related journeys | UJ-ORD-002 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-25 |

### SCR-S-018 Cancellation request

| Field | Specification |
|---|---|
| Purpose | Ask the business to cancel an order |
| Behaviour | Explanation: staff review each request; the order continues until they decide; nothing changes yet (FR-RET-002). Optional reason. Submit. Status "Cancellation requested" on the order |
| Refusal | After dispatch or collection: "This order has already been [dispatched or collected], so it can no longer be cancelled." Link to return request where applicable (FR-RET-003) |
| Paid orders | "If you have already paid, the business will contact you about the payment." No refund method or time is stated (FR-RET-006 deferred) |
| Related use cases | UC-ORD-003 |
| Related requirements | FR-ACC-010, FR-RET-001 to FR-RET-003; NFR-USA-005 |
| Related acceptance criteria | AC-CAN-002, AC-CAN-003 |
| Related journeys | UJ-ORD-003 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-S-019 Return request

| Field | Specification |
|---|---|
| Purpose | Ask to return goods |
| Behaviour | Select lines and quantities (up to supplied minus already returned); reason; submit; status "Return requested" |
| Conditional | Eligibility conditions and period are not decided (UBD-20). No period is displayed or enforced. The policy link points to the published policy once approved |
| Not a refund | Text: "A return request does not start a refund by itself." (FR-RET-011) |
| Related use cases | UC-ORD-004 |
| Related requirements | FR-ACC-010, FR-RET-007, FR-RET-011; NFR-USA-004 |
| Related acceptance criteria | AC-RET-001 |
| Related journeys | UJ-ORD-004 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-20 |

### SCR-S-020 Notifications

| Field | Specification |
|---|---|
| Purpose | Show the registered customer's order notifications |
| Behaviour | List, newest first, unread marked by text and a dot; each links to its order; Mark all as read |
| Empty | "No notifications yet." |
| Related use cases | UC-ORD-001 |
| Related requirements | FR-NOT-003 to FR-NOT-005, FR-NOT-007, FR-NOT-009, FR-NOT-010; NFR-LOC-005 |
| Related acceptance criteria | AC-LOC-005, AC-NOT-004, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-SEC-009 |
| Related journeys | UJ-ORD-001 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-S-021 Contact and support

| Field | Specification |
|---|---|
| Purpose | Let a customer reach the business |
| Required information | Configured contact channels (FR-SPT-002) as placeholders until set; contact form: name, contact detail, optional order reference, message |
| Behaviour | No live chat. Naming an order reveals nothing about it. Abuse protection may ask the sender to wait; an accessible alternative is always available (NFR-SEC-023) |
| Success | "We have received your message." with what happens next, without promising a response time unless the business sets one |
| Related use cases | UC-SPT-001 |
| Related requirements | FR-SPT-001, FR-SPT-002; NFR-ACC-004, NFR-SEC-023 |
| Related acceptance criteria | AC-SPT-001, AC-SPT-003 |
| Related journeys | UJ-SPT-001 |
| Release and readiness | Release 1; P0; Ready for visual design; business content shown as placeholders; depends on UBD-26 |

### SCR-S-022 Information and policy pages

| Field | Specification |
|---|---|
| Purpose | Publish delivery information, pickup location and hours, cancellation and return policy, privacy policy, terms if required, and business information |
| Behaviour | Readable long-form layout with a table of contents for long pages; last-updated date; both languages |
| Conditional | Content is the business's and several policies are undecided (UBD-20, UBD-29, UBD-40). Design files use marked placeholders; pages are not published until approved (FR-STO-007) |
| Related use cases | UC-CHK-005 |
| Related requirements | FR-DLV-001, FR-LOC-003, FR-PUP-002, FR-STO-007; NFR-LOC-003 |
| Related acceptance criteria | AC-CHK-007, AC-PUP-001 |
| Related journeys | UJ-DIS-003, UJ-PUR-005, UJ-SPT-001 |
| Release and readiness | Release 1; P1; Ready for visual design; business content shown as placeholders; depends on UBD-20, UBD-29, UBD-32, UBD-33, UBD-40 |

### SCR-S-023 System pages: not found, unavailable, connection lost

| Field | Specification |
|---|---|
| Not found | "We could not find this page." Search and categories |
| Temporarily unavailable | Planned maintenance notice with expected return time if announced (NFR-AVL-003); the cart is not lost |
| Connection lost | Inline banner pattern (Section 3.1); a full page only if nothing has loaded |
| Accessibility | Pages have a heading and a way forward; no technical details |
| Related use cases | UC-SHP-004 |
| Related requirements | FR-CHK-019; NFR-AVL-003, NFR-AVL-004, NFR-SEC-024, NFR-USA-008 |
| Related acceptance criteria | AC-CHK-004, AC-CHK-008 |
| Related journeys | UJ-PUR-003 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-S-024 Online payment step and payment result

Deferred. The step sits between review and confirmation. Provider, flow, and timing wait for UBD-11, UBD-10, UBD-15, and UBD-57. Design principles that already apply: no payment instrument data is collected by the platform (NFR-SEC-035); the order shows "Awaiting payment" until verification; failure offers retry within the reservation period (15 minutes, selected conditionally, SEL-08); the customer is told whether the order is confirmed.

| Related use cases | UC-PAY-001 |
| Related requirements | FR-PAY-002, FR-PAY-007, FR-PAY-008; NFR-PER-006, NFR-SEC-035 |
| Related acceptance criteria | AC-INV-017, AC-INV-018, AC-PAY-001, AC-PAY-004, AC-PAY-007 |
| Related journeys | — |
| Release and readiness | Release 1, deferred; P2; Deferred; depends on UBD-10, UBD-11, UBD-15, UBD-57 |

### SCR-S-025 Wishlist

Later release (Release 2). Not designed for Release 1. Space is reserved in the account navigation and on product cards (PD-003 Section 7).

| Related use cases | None in UC-001 (later release) |
| Related requirements | FR-CAT-013 |
| Related acceptance criteria | None defined (later release) |
| Related journeys | UJ-LTR-001 |
| Release and readiness | Release 2; P2; Later release; depends on UBD-38 |

### SCR-S-026 Product ratings and reviews

Later release (Release 2). Reviews by registered customers with a verified purchase (UBD-38); moderation and limits wait for UBD-62. No ratings or review counts appear anywhere in Release 1.

| Related use cases | None in UC-001 (later release) |
| Related requirements | FR-CAT-012 |
| Related acceptance criteria | None defined (later release) |
| Related journeys | UJ-LTR-002 |
| Release and readiness | Release 2; P2; Later release; depends on UBD-38, UBD-62 |

---

## 10. Administration Screens — Access and Overview

### SCR-A-001 Staff sign-in

| Field | Specification |
|---|---|
| Purpose | Authenticate staff |
| Required information | Email or username; password; second factor step when required |
| Behaviour | Neutral failure message; sign-in limits (TGT-17); second factor proposed for staff with sensitive permissions (NFR-SEC-008), method not decided; a warning a short time before inactivity expiry, with Stay signed in (TGT-16 proposed) |
| Password rules | Staff minimum proposed at 15 characters while passwords are the only factor (TGT-21, subject to approval) |
| Responsive | Works on phones for approvals on the move |
| Related use cases | UC-STA-001 |
| Related requirements | FR-ADM-001, FR-STA-001; NFR-ACC-013, NFR-SEC-008, NFR-SEC-011 |
| Related acceptance criteria | AC-LOC-006, AC-SEC-007, AC-SEC-017 |
| Related journeys | UJ-STA-001 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-25 |

### SCR-A-002 Dashboard overview

| Field | Specification |
|---|---|
| Purpose | Show what needs action now |
| Primary users | Business Owner, Order Manager; others see the counts their permissions allow |
| Required information | Counts, each linking to its filtered worklist (FR-ADM-002): orders by state; orders awaiting preparation; delivery orders prepared and awaiting assignment or dispatch; failed deliveries awaiting review; pickup orders ready and awaiting collection, with the longest waiting time; cancellation requests awaiting decision; return requests awaiting decision; order exceptions open; low-stock SKUs (only those with a level set); open inventory discrepancies; approval requests awaiting the viewer; failed notifications; recent activity (last actions by staff, from the audit record, for those permitted) |
| Layout regions | Page heading with date and time of the data; "Needs action" row of count tiles; "Orders today" row; "Inventory" row; Recent activity list |
| Financial metrics | Not shown. Payments awaiting action appear only where payment applies; revenue and sales figures are deferred (FR-ADM-007) |
| Charts | None in Release 1. Counts with links are more useful than decorative charts; trend charts can be added with advanced reporting (BR-RPT-010) |
| Empty | Tiles show 0 with "Nothing waiting"; no fabricated sample data |
| Loading | Tile skeletons; each tile loads independently |
| Error | A failed tile shows "Not available" with Retry; others stay |
| Permissions | Tiles shown only for areas the person can open |
| Responsive | Tiles in a 4-column grid on desktop, 2 on tablet, 1 on phone; Needs action first |
| Related use cases | UC-ADM-001 |
| Related requirements | FR-ADM-002, FR-ADM-003, FR-INV-006, FR-LOC-009, FR-PUP-009; NFR-PER-005 |
| Related acceptance criteria | AC-INV-015, AC-RPT-001 to AC-RPT-005 |
| Related journeys | UJ-STA-001, UJ-FUL-006, UJ-RPT-001, UJ-CFG-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

---

## 11. Administration Screens — Catalog

### SCR-A-003 Product list

| Field | Specification |
|---|---|
| Purpose | Find and manage products |
| Required information | Image thumbnail; name (English and Khmer); category; product state (Draft, Published, Withdrawn, Archived); number of SKUs; content completeness (Khmer, English); last updated |
| Filters | State; category; missing Khmer content; missing English content; has no image |
| Actions | New product; open; row actions per state: Publish, Withdraw, Archive (each with confirmation) |
| Bulk actions | None in Release 1. Publication needs a per-product checklist |
| Empty | "No products yet." New product; Initial import before launch |
| Related use cases | UC-CAT-001 |
| Related requirements | FR-CAT-001, FR-CAT-003, FR-CAT-006, FR-LOC-006; NFR-SCL-002 |
| Related acceptance criteria | AC-CAT-002, AC-CAT-003 |
| Related journeys | UJ-CAT-001, UJ-CAT-003 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-004 Product editor

| Field | Specification |
|---|---|
| Purpose | Create and maintain a product, its variants, SKUs, prices, images, and bilingual content |
| Primary users | Administrator and the catalog administrator authority (UBD-50) |
| Layout regions | Header: product name, state badge, Save, Publish or Withdraw, more actions; section tabs or anchored sections: Details, Content (Khmer and English), Images, Variants and SKUs, Prices, Categories, Publication checklist; right column on desktop: checklist and history |
| Details and content | Khmer and English fields side by side on desktop, tabbed on smaller screens; each language shows completeness. Khmer fields use the Khmer font stack |
| Images | Upload with size and type limits shown in advance (TGT-29 proposed); reorder by drag and by Move up or down buttons; text alternatives in both languages required; removing the last image of a published product is refused |
| Variants and SKUs | Define attributes and values; a grid of SKUs with SKU code, values, USD price, status. SKU codes unique (FR-CAT-004). Correction of an existing SKU code is a separate controlled action with a reason (FR-CAT-005) |
| Prices | USD price per SKU; changing it needs PG-PRC; the confirmation shows previous and new prices and that the change applies to orders placed afterwards (FR-CAT-011) |
| Publication | Checklist: at least one category; at least one image; the configured minimum information in Khmer and English (shows "Minimum not configured" until UBD-41 is decided, and in that case only the fixed conditions apply); a USD price for each purchasable SKU. Publish is enabled when all are met |
| Lifecycle | Draft → Published → Withdrawn → Published or Archived (SM-01). Archive only when no SKU has reserved stock or open orders; Archived is final. Deletion only for drafts without history |
| Validation | Inline per field; checklist mirrors server rules |
| Unsaved changes | Leaving with unsaved changes opens a dialog: Save, Discard, Cancel. A banner shows "Unsaved changes" while editing |
| Concurrent edits | If someone else saved meanwhile, Save is refused with "This product was changed by [name] at [time]. Reload to see their changes." |
| Responsive | Usable on tablets; on phones, view and small edits only are expected |
| Related use cases | UC-CAT-001, UC-CAT-002, UC-CAT-003 |
| Related requirements | FR-CAT-003 to FR-CAT-009, FR-CAT-011, FR-LOC-006, FR-LOC-010; NFR-SEC-021, NFR-USA-004, NFR-USA-006 |
| Related acceptance criteria | AC-CAT-001 to AC-CAT-005, AC-SEC-020 |
| Related journeys | UJ-CAT-001, UJ-CAT-002, UJ-CAT-003 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-41, UBD-06 |

### SCR-A-005 Category management

| Field | Specification |
|---|---|
| Purpose | Maintain the category structure |
| Behaviour | Tree with names in both languages; add, rename, reorder (drag and buttons), move; a category with products cannot be removed until its products are moved |
| Validation | Both language names required |
| Related use cases | UC-CAT-001 |
| Related requirements | FR-CAT-002, FR-LOC-006; NFR-LOC-003 |
| Related acceptance criteria | AC-CAT-002, AC-CAT-003 |
| Related journeys | UJ-CAT-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

---

## 12. Administration Screens — Inventory

### SCR-A-006 Inventory overview

| Field | Specification |
|---|---|
| Purpose | Show the online stock position of every SKU |
| Required information | Per SKU: product name, variant values, SKU code; **Sellable**; **Reserved**; **Available**; Damaged; Returned awaiting inspection; low-stock level if set; flags: low stock, open discrepancy, sales hold (if approved) |
| Quantity definitions | Shown in the table header help and on every inventory screen: Sellable — units in the online allocation that can be sold; Reserved — units held for placed orders, still in sellable stock; **Available = Sellable − Reserved**, never stored and never edited; Damaged and Returned awaiting inspection are held apart and never sold (FR-INV-002) |
| Visual distinction | Available is the emphasized column. Reserved is shown with a lock icon and "held for orders". Sellable never appears without Reserved next to it |
| Filters | Low stock; open discrepancy; on hold; category; product state |
| Actions | Open SKU record; Receive goods; New transfer; New adjustment request; Record count |
| Reserved stock rule | No action on this screen changes Reserved directly. Transfers out and adjustments that would take reserved units are refused (FR-INV-007, FR-INV-011) |
| Physical stock | Physical retail stock and over-the-counter sales are outside the platform. Counts on this screen are counts of the online allocation (FR-INV-012) |
| Sales hold | Shown only if FR-INV-024 is approved. Until then the design shows the hold flag and actions marked "Proposed — pending approval (BA-A05)" in design files only |
| Responsive | Tables on desktop and tablet; on phones each SKU becomes a card with Available prominent |
| Related use cases | UC-INV-002 |
| Related requirements | FR-INV-001, FR-INV-002, FR-INV-005, FR-INV-006, FR-INV-024; NFR-INT-001, NFR-USA-007 |
| Related acceptance criteria | AC-INV-005, AC-INV-006 |
| Related journeys | UJ-INV-003 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-007 SKU stock record and movement history

| Field | Specification |
|---|---|
| Purpose | Explain every quantity of one SKU |
| Required information | Current quantities (as SCR-A-006); movement history: date and time, movement type (receipt, transfer in, transfer out, reservation, release, deduction at handover, adjustment, return receipt, inspection result, damaged), quantity change per quantity column, reference (order, receipt, request), staff member, reason |
| Behaviour | Filter by type and period; export is a report function (SCR-A-024). Movements cannot be edited or deleted (NFR-INT-016) |
| Related use cases | UC-INV-002, UC-INV-004 |
| Related requirements | FR-INV-003 to FR-INV-005; NFR-INT-007, NFR-INT-016 |
| Related acceptance criteria | AC-INV-005, AC-INV-006, AC-INV-011 |
| Related journeys | UJ-INV-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-008 Goods receiving

| Field | Specification |
|---|---|
| Purpose | Record goods received into the online allocation |
| Required information | Source (free text in Release 1; supplier records are Release 2); date; lines: SKU, quantity stated by the source, counted quantity, damaged quantity, note |
| Effect summary | Before confirming: per SKU, Sellable +[counted − damaged], Damaged +[damaged]; differences from stated quantities highlighted as receiving discrepancies (FR-SUP-004), which change nothing beyond the counted quantity |
| Main actions | Confirm receipt (consequential); Save draft |
| Duplicate prevention | Confirmed once; repeating returns the same receipt (FR-SUP-005) |
| History | Receipt list with filter by period and source |
| Related use cases | UC-INV-001 |
| Related requirements | FR-SUP-001 to FR-SUP-005; NFR-REL-002, NFR-USA-005 |
| Related acceptance criteria | AC-RCV-001 to AC-RCV-003 |
| Related journeys | UJ-INV-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-009 Online allocation transfers

| Field | Specification |
|---|---|
| Purpose | Move units between store stock and the online allocation |
| Required information | SKU; direction (Into online allocation, Out of online allocation); quantity; reason; requester; who carried it out |
| Effect summary | Into: Sellable +n, Available +n. Out: Sellable −n, Available −n; the maximum is Available, never Reserved units |
| Approval | Sensitive only where configured (FR-INV-008); then it goes to the Approvals inbox |
| Conditional | Initial allocation quantities and who may request and approve transfers are open (UBD-61) |
| Related use cases | UC-INV-002 |
| Related requirements | FR-INV-007, FR-INV-008; NFR-INT-008, NFR-USA-006 |
| Related acceptance criteria | AC-INV-005, AC-INV-006 |
| Related journeys | UJ-INV-003 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-61 |

### SCR-A-010 Stock adjustments

| Field | Specification |
|---|---|
| Purpose | Request and execute corrections to online stock under independent approval |
| Required information | SKU; quantity column affected (sellable or damaged); change; reason (required); evidence note; state of the request: Pending approval, Approved awaiting execution, Rejected, Executed, Blocked by reservations |
| Request | Inventory Manager submits; the request is visible in the Approvals inbox of eligible approvers |
| Approval and execution | The requester cannot approve; the approver cannot execute (FR-STA-007). The screen shows who requested, who approved, and who executed. For the person not allowed to take the next step, the button is replaced by text: "Waiting for approval by another person" |
| Blocked by reservations | An approved reduction that would leave Sellable below Reserved is not applied. The screen lists the affected orders, now order exceptions, and shows "Will apply when these orders are resolved" (FR-INV-011) |
| Priority note | Approval of stock adjustments is treated as Must Have as an engineering safeguard; the business priority of BR-SEC-002 stays Should Have until amendment BA-A01 is approved |
| Conditional | Who approves adjustments is not decided (UBD-45) |
| Related use cases | UC-INV-003 |
| Related requirements | FR-INV-009 to FR-INV-011, FR-INV-013, FR-STA-011; NFR-SEC-017, NFR-USA-006 |
| Related acceptance criteria | AC-INV-007, AC-INV-008, AC-INV-013, AC-INV-014 |
| Related journeys | UJ-INV-004, UJ-INV-005, UJ-APR-001 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-45 |

### SCR-A-011 Physical count and discrepancy

| Field | Specification |
|---|---|
| Purpose | Record counts and resolve differences |
| Required information | SKU; recorded Sellable; Reserved; counted quantity; difference; shortfall against reservations; affected orders; discrepancy state (Open, Resolved); linked adjustment request |
| Behaviour | Recording a count changes nothing. The difference is shown with its consequence. Example (illustrative, SRS-001 Section 30.3): recorded Sellable 20, Reserved 15, counted 10 — difference −10, shortfall 5 units against reservations; the system releases no reservation and cancels no order; affected orders appear as exceptions for the Order Manager |
| Sales hold | If FR-INV-024 is approved: Place on sales hold and Lift hold, each with a reason; while on hold, no new reservations and the storefront shows Unavailable. Existing reservations are unchanged. Shown as proposed, pending approval (BA-A05) |
| Resolution | Request adjustment for the difference (SCR-A-010); the discrepancy closes when the adjustment is applied |
| Related use cases | UC-INV-004, UC-INV-005 |
| Related requirements | FR-INV-011, FR-INV-012, FR-INV-024, FR-ORD-011; NFR-INT-009, NFR-INT-010 |
| Related acceptance criteria | AC-INV-009 to AC-INV-011, AC-ORD-009 |
| Related journeys | UJ-INV-005 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-45, BA-A05 |

---

## 13. Administration Screens — Orders and Fulfillment

### SCR-A-012 Order list

| Field | Specification |
|---|---|
| Purpose | Find and work through orders |
| Columns | Reference; placed at; customer name (restricted fields per permission); fulfillment method; order state; payment state (where applicable); fulfillment state; total; flags: exception, cancellation requested, return requested |
| Search and filters | Reference, customer contact (PG-SUP, PG-CUS); order state; fulfillment method and state; payment state; flags; period |
| Saved views | Proposed quick filters: Needs preparation, Ready to dispatch, Failed deliveries, Awaiting collection, Exceptions |
| Row action | Open order |
| Related use cases | UC-FUL-001, UC-SPT-002 |
| Related requirements | FR-DLV-012, FR-ORD-010, FR-ORD-012; NFR-PER-001, NFR-SCL-002 |
| Related acceptance criteria | AC-DLV-009, AC-ORD-005, AC-ORD-008, AC-ORD-010, AC-PER-003, AC-PRV-001, AC-SPT-002 |
| Related journeys | UJ-FUL-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-013 Order details

| Field | Specification |
|---|---|
| Purpose | Give staff the complete picture of one order and only the actions allowed now |
| Layout regions | Header: reference, placed at, flags; **state panels side by side**: Order (SM-02), Payment (SM-03, where applicable), Reservation (SM-04, per line), Delivery (SM-05) or Pickup (SM-06), Return (SM-07, if any); next-action bar; lines (snapshot of product, variant, SKU, price, quantity); customer and contact (restricted); address or pickup details; history timeline (every state change with who and when); exceptions; requests |
| Separate states | Order, payment, reservation, and fulfillment states are never merged into one status (FR-ORD-006). Each panel uses the staff state names of BA-005 Section 32 |
| Available actions | Computed from the current states and the viewer's permissions: Prepare; Assign; Dispatch; Record delivered; Record failed attempt; Mark ready; Verify pickup code; Decide cancellation request; Cancel order (staff decision, with reason, before handover or after a failed delivery); Raise or resolve exception; Record return request on behalf of the customer. Actions not allowed now are not shown |
| Payment state | Read-only, where payment applies; financial actions are deferred |
| Order changes | Lines, quantities, method, and address cannot be edited (FR-ORD-009); the screen says so in help text |
| Exceptions | Exception panel with reason, assigned staff member, and Resolve with a recorded action (FR-ORD-011) |
| Personal data | Visible only to permitted staff; access is recorded (NFR-PRV-003) |
| Responsive | Desktop: state panels in a row, details below; tablet: two columns; phone: stacked, next-action bar sticky |
| Related use cases | UC-FUL-001, UC-CAN-001, UC-SPT-002 |
| Related requirements | FR-ORD-002, FR-ORD-004, FR-ORD-006, FR-ORD-007, FR-ORD-009, FR-ORD-011, FR-ORD-012, FR-RET-004, FR-STA-009; NFR-PRV-003, NFR-USA-006, NFR-USA-007 |
| Related acceptance criteria | AC-CAN-001, AC-CAN-004 to AC-CAN-006, AC-DLV-009, AC-INV-012, AC-NOT-005, AC-ORD-005, AC-ORD-008, AC-ORD-010, AC-PER-003, AC-PRV-001, AC-SPT-002 |
| Related journeys | UJ-INV-005, UJ-FUL-001, UJ-FUL-002, UJ-CAN-001, UJ-SPT-002 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-014 Delivery management

| Field | Specification |
|---|---|
| Purpose | Run delivery orders from preparation to completion |
| Layout | Worklist tabs by delivery state with counts: Awaiting preparation, Prepared, Assigned, Out for delivery, Failed, Delivered, Returned to business, Cancelled |
| Preparation | Pick checklist per order; Mark prepared |
| Manual assignment | Choose a delivery party from the maintained list (SCR-A-015); no automatic assignment, no GPS tracking |
| Dispatch confirmation | Allowed only for Confirmed, Prepared, Assigned, and, for online payment, Paid orders (FR-DLV-005). The dialog states: "Stock for these items will be deducted now and their reservations consumed. The customer will no longer be able to request cancellation." Lists SKUs and quantities |
| Delivery confirmation | Record delivered on the delivery party's report; for cash on delivery, recording collection is payment-dependent (FR-DLV-007) |
| Failed delivery | Record attempt with reason (required); the order enters Failed and appears for review. Review offers Reschedule (back to Out for delivery, within limits the business approves; none assumed, UBD-19) or Cancel order |
| Returned package | When goods come back: Record goods received; they go to Returned awaiting inspection, never back to sellable stock automatically (FR-DLV-010) |
| Race with cancellation | If a cancellation is approved while dispatch is being confirmed, only one succeeds; the other sees the updated state (NFR-REL-006) |
| Related use cases | UC-FUL-001, UC-FUL-002, UC-FUL-003, UC-FUL-004, UC-FUL-005 |
| Related requirements | FR-DLV-002, FR-DLV-003, FR-DLV-005 to FR-DLV-010, FR-DLV-012; NFR-REL-006, NFR-USA-006 |
| Related acceptance criteria | AC-DLV-001 to AC-DLV-009, AC-ORD-005, AC-ORD-010 |
| Related journeys | UJ-FUL-001, UJ-FUL-002, UJ-FUL-003 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-12, UBD-19 |

### SCR-A-015 Delivery parties

| Field | Specification |
|---|---|
| Purpose | Maintain the own delivery staff and third-party providers available for assignment |
| Behaviour | List; add; edit; deactivate. Delivery parties do not need platform accounts (FR-DLV-004). Providers are not selected (UBD-12) |
| Related use cases | UC-FUL-002 |
| Related requirements | FR-DLV-004 |
| Related acceptance criteria | AC-DLV-001 |
| Related journeys | UJ-FUL-002 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-12 |

### SCR-A-016 Pickup management

| Field | Specification |
|---|---|
| Purpose | Prepare pickup orders, hand them over safely, and follow up uncollected orders |
| Layout | Tabs: Awaiting preparation; Ready for pickup (Awaiting collection), sorted by waiting time; Collected; Returned to stock; Cancelled. A prominent Verify code action is always available at the top |
| Preparation and ready | Pick checklist; Mark ready for pickup only when all items are set aside (RULE-PUP-004); the customer is notified |
| Code verification | Enter or scan the code, or open the order and enter the code. Result panel: order summary, lines, payment state. Collection is confirmed only after the code matches, payment is established (online Paid or payment at pickup recorded, FR-PUP-007), and staff confirm |
| Invalid code | "This code does not match this order." Attempt recorded; after repeated failures the order is flagged for review (TGT-20 proposed) |
| Duplicate collection prevention | A code for an already collected order shows "Already collected on [date] by [staff member]" and no action |
| Collection confirmation | Dialog: "Stock will be deducted and reservations consumed. This cannot be undone." |
| Uncollected visibility | Ready orders listed with waiting time, longest first (FR-PUP-009). There is no automatic collection deadline and no automatic cancellation (FR-PUP-010). An optional waiting level can highlight orders only if the business sets one; it is unset by default |
| Reminder actions | Send reminder; records who sent it and when (FR-PUP-011). Whether the first reminder moves the order to Uncollected is to be defined (BA-A04) |
| Manual review | Review: Keep waiting (with a note) or Cancel order, which releases reservations and moves it to Returned to stock (FR-PUP-012) |
| Who hands over | Store Staff or Order Manager; Store Staff responsibilities are not decided (UBD-47); collection by another person is not decided (BA-A06) |
| Responsive | Designed for a counter tablet or phone: large code field, large result text, single primary action |
| Related use cases | UC-FUL-006, UC-FUL-007, UC-FUL-008 |
| Related requirements | FR-PUP-001, FR-PUP-003 to FR-PUP-012; NFR-REL-006, NFR-SEC-034, NFR-USA-006 |
| Related acceptance criteria | AC-PUP-001 to AC-PUP-008 |
| Related journeys | UJ-FUL-004, UJ-FUL-005, UJ-FUL-006 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-47, BA-A04 |

---

## 14. Administration Screens — Cancellations and Returns

### SCR-A-017 Cancellation requests

| Field | Specification |
|---|---|
| Purpose | Decide customer cancellation requests |
| Request list | Reference; requested at; requested by (customer, guest, or staff on behalf); order state; fulfillment state; payment state; reason |
| Request details | Order summary; whether dispatch or collection has happened; effects of approval: order Cancelled, reservations released, customer notified |
| Approve | Confirmation dialog listing effects; only possible before handover |
| Reject | Reason required; the customer is notified with it |
| History | Decision, decider, time, reason on the order timeline |
| Paid orders | Refund follow-up deferred (FR-RET-006); a notice states that refund handling is not yet available in the platform |
| Related use cases | UC-CAN-001 |
| Related requirements | FR-RET-004 to FR-RET-006, FR-STA-011; NFR-REL-006 |
| Related acceptance criteria | AC-CAN-001, AC-CAN-004 to AC-CAN-006, AC-INV-012, AC-NOT-005 |
| Related journeys | UJ-CAN-001 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-A-018 Return requests

| Field | Specification |
|---|---|
| Purpose | Decide return requests |
| Request details | Lines and quantities requested; reason; order delivery or collection date; previous returns |
| Review, approve, reject | Approve or reject with a reason against the approved policy (FR-RET-008). No eligibility period is applied until one is approved (UBD-20). Who decides is not decided (UBD-27) |
| History | Return and refund history per order (FR-RET-012); refund entries appear when refunds exist |
| Related use cases | UC-RET-001 |
| Related requirements | FR-RET-007, FR-RET-008, FR-RET-012; NFR-USA-006 |
| Related acceptance criteria | AC-RET-001, AC-RET-004, AC-RET-005 |
| Related journeys | UJ-RET-001 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-20, UBD-27 |

### SCR-A-019 Returned goods receipt and inspection

| Field | Specification |
|---|---|
| Purpose | Receive returned goods and classify each unit before any stock is restored |
| Sources | Approved returns; packages back from failed deliveries |
| Receipt | Record goods received: units go to Returned awaiting inspection (FR-RET-009, FR-INV-014) |
| Inspection | Per unit: condition note (required); classification Sellable or Damaged (FR-RET-010) |
| Effect summary | Sellable: Returned awaiting inspection −1, Sellable +1. Damaged: Returned awaiting inspection −1, Damaged +1. Confirm |
| History | Inspection records with inspector and time |
| Related use cases | UC-RET-002 |
| Related requirements | FR-DLV-010, FR-INV-013, FR-INV-014, FR-RET-009, FR-RET-010; NFR-INT-006, NFR-USA-006 |
| Related acceptance criteria | AC-RET-002, AC-RET-003 |
| Related journeys | UJ-FUL-003, UJ-RET-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

---

## 15. Administration Screens — Staff, Approvals, Support, and Oversight

### SCR-A-020 Approval requests

| Field | Specification |
|---|---|
| Purpose | Make independent approval visible and safe |
| Tabs | Awaiting my decision; My requests; Approved awaiting execution; History |
| Request card | Operation type (stock adjustment, access change, opening stock, transfer where configured; refunds when they exist); requester; time; reason; effect summary; current state |
| Decision | Approve or Reject with a reason. The requester cannot approve: for them the actions are replaced with "You requested this. Another person must approve it." The approver cannot execute: execution is offered to other permitted staff only |
| Oversight arrangement | If the Business Owner configured an oversight arrangement (FR-STA-008), requests decided under it are labelled "Under oversight arrangement" and listed for the Business Owner's review. Its scope is proposed in BA-A02; no emergency bypass exists |
| Approval history | Every request with requester, approver, executor, times, and reasons |
| Conditional | Who holds approval authority is not decided (UBD-27, UBD-43, UBD-45) |
| Related use cases | UC-STA-004 |
| Related requirements | FR-INV-010, FR-STA-003, FR-STA-007, FR-STA-008, FR-STA-011; NFR-OBS-009, NFR-SEC-016, NFR-SEC-017 |
| Related acceptance criteria | AC-AUD-003, AC-SEC-010, AC-SEC-013 |
| Related journeys | UJ-INV-001, UJ-INV-004, UJ-INV-005, UJ-APR-001, UJ-STF-001 |
| Release and readiness | Release 1; P0; Conditional; depends on UBD-27, UBD-43, UBD-45, BA-A01, BA-A02 |

### SCR-A-021 Customers

| Field | Specification |
|---|---|
| Purpose | Find customers and correct their details for support |
| Behaviour | Search by name, email, phone; customer record: contact details, account state, orders; Correct details with audit of previous and new values; Close account. Guest orders are not merged into accounts (FR-ACC-012) |
| Restrictions | Visible only with PG-CUS or PG-SUP; access is recorded |
| Related use cases | UC-SPT-002, UC-ACC-003 |
| Related requirements | FR-ACC-005, FR-ACC-012, FR-ACC-013, FR-ADM-004, FR-STA-009; NFR-PRV-003, NFR-PRV-007 |
| Related acceptance criteria | AC-ORD-008, AC-PER-003, AC-PRV-001 to AC-PRV-004, AC-SPT-002 |
| Related journeys | UJ-SPT-002 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-A-022 Customer inquiries

| Field | Specification |
|---|---|
| Purpose | Answer inquiries from the contact form |
| Behaviour | Queue with Open, Answered, Closed; inquiry detail with linked order if named; record a cancellation or return request on the customer's behalf; notes |
| Related use cases | UC-SPT-002 |
| Related requirements | FR-RET-007, FR-SPT-003; NFR-PRV-003 |
| Related acceptance criteria | AC-ORD-008, AC-PER-003, AC-PRV-001, AC-SPT-002 |
| Related journeys | UJ-SPT-002 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-A-023 Notification log

| Field | Specification |
|---|---|
| Purpose | Show notifications that could not be sent |
| Behaviour | List of failed notifications with order, type, channel, time, and error category; Retry as the approved policy allows (no retry policy assumed). Channels other than in-app are not decided (UBD-25) |
| Related use cases | UC-ADM-003 |
| Related requirements | FR-NOT-008, FR-NOT-012, FR-NOT-013; NFR-REL-011 |
| Related acceptance criteria | AC-CFG-001, AC-CFG-002 |
| Related journeys | UJ-CFG-001 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-25 |

### SCR-A-024 Operational reports

| Field | Specification |
|---|---|
| Purpose | Period reports for operations |
| Reports | Orders; inventory and stock movements; fulfillment; cancellations and returns (FR-ADM-006); performance summary for the Business Owner (FR-ADM-008) |
| Behaviour | Choose report and period → run → table with totals and export. Long reports run without blocking other work (NFR-PER-005) |
| Deferred | Sales, payment, and refund reports (FR-ADM-007) appear with the Finance group |
| Related use cases | UC-ADM-001 |
| Related requirements | FR-ADM-006, FR-ADM-008, FR-ADM-010; NFR-PER-005 |
| Related acceptance criteria | AC-INV-015, AC-RPT-001 to AC-RPT-005 |
| Related journeys | UJ-RPT-001 |
| Release and readiness | Release 1; P1; Ready for visual design |

### SCR-A-025 Staff accounts

| Field | Specification |
|---|---|
| Purpose | Manage individual staff accounts |
| Behaviour | List with name, roles, state (Active, Disabled), last sign-in; account detail; Create; Disable (ends sessions, NFR-SEC-012); Assign roles opens a request that needs approval by the appointed person (FR-STA-003) |
| Self-change | A staff member cannot change their own roles |
| Related use cases | UC-STA-002 |
| Related requirements | FR-STA-001, FR-STA-002, FR-STA-004; NFR-SEC-012 |
| Related acceptance criteria | AC-SEC-012 |
| Related journeys | UJ-STF-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-026 Roles and permissions

| Field | Specification |
|---|---|
| Purpose | See and configure which permission groups each role grants and which operations are sensitive |
| Permission visibility | Matrix view: roles by permission groups, read-only for most staff; a staff member's effective permissions shown on their account |
| Changes | Widening a role's permissions or marking an operation non-sensitive goes to approval (FR-STA-005) |
| Conditional | Initial content follows FR-001 Section 6.2; staffing is not decided (UBD-27, UBD-43) |
| Related use cases | UC-STA-003 |
| Related requirements | FR-STA-003 to FR-STA-006; NFR-SEC-013, NFR-SEC-016 |
| Related acceptance criteria | AC-SEC-008, AC-SEC-011 |
| Related journeys | UJ-APR-001, UJ-STF-001 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-27, UBD-43 |

### SCR-A-027 Audit log

| Field | Specification |
|---|---|
| Purpose | Review who did what |
| Behaviour | Filter by period, person, action type, and record; each entry shows time, person, action, record, previous and new values where recorded, and reason; entries cannot be edited (NFR-OBS-010). Reviewers do not review their own actions; their own entries are marked |
| Related use cases | UC-ADM-002 |
| Related requirements | FR-ADM-009, FR-STA-010, FR-STA-012; NFR-OBS-010, NFR-OBS-011 |
| Related acceptance criteria | AC-AUD-001, AC-AUD-002, AC-AUD-004 |
| Related journeys | UJ-RPT-001 |
| Release and readiness | Release 1; P0; Ready for visual design |

### SCR-A-028 Business settings

| Field | Specification |
|---|---|
| Purpose | Maintain business information and operating values without a software release |
| Sections | Business information (name placeholder, contact channels); Delivery (service area, delivery pricing when decided, estimates); Pickup (location details, collection hours, readiness estimate, optional waiting level); Customer policies (links to published pages); Notifications (when channels are decided); Data retention (when decided) |
| Undecided values | Shown as "Not set" with the consequence: "Delivery checkout is unavailable until delivery pricing is set." No default values (NFR-CFG-002) |
| Validation and audit | Each change validated and recorded with previous and new values (NFR-CFG-003). Technical configuration is not on this screen (NFR-CFG-004) |
| Related use cases | UC-ADM-003 |
| Related requirements | FR-ADM-005, FR-ADM-011, FR-DLV-001, FR-DLV-014, FR-PUP-002, FR-SPT-002; NFR-CFG-001 to NFR-CFG-004 |
| Related acceptance criteria | AC-CFG-001, AC-CFG-002 |
| Related journeys | UJ-CFG-001 |
| Release and readiness | Release 1; P1; Ready for visual design; business content shown as placeholders; depends on UBD-13, UBD-14, UBD-26, UBD-32, UBD-33, UBD-63 |

### SCR-A-029 Initial catalog import and opening stock

| Field | Specification |
|---|---|
| Purpose | Load verified products and opening stock before launch |
| Steps | Upload or enter products → validation report (errors per row) → duplicate review → counted and recorded quantities per SKU, with differences → initial online allocation → submit for approval → migration verification report |
| Rules | The approver is not the importer (FR-MIG-006); no existing electronic source is assumed (FR-MIG-008) |
| Related use cases | UC-MIG-001 |
| Related requirements | FR-MIG-001 to FR-MIG-007, FR-MIG-009; NFR-REL-013 |
| Related acceptance criteria | AC-LCH-005, AC-MIG-001 to AC-MIG-006 |
| Related journeys | UJ-INV-001 |
| Release and readiness | Release 1; P1; Conditional; depends on UBD-03, UBD-05, UBD-61 |

### SCR-A-030 Payments and offline payment records

Deferred. Release 1 shows payment state read-only on orders where it applies. Recording cash collected on delivery or at pickup (FR-PAY-011) and cash handover (FR-PAY-012) wait for the payment decisions (UBD-11, UBD-19, UBD-46).

| Related use cases | UC-PAY-002 |
| Related requirements | FR-DLV-011, FR-PAY-011, FR-PAY-012, FR-PAY-029; NFR-INT-015 |
| Related acceptance criteria | AC-INV-016, AC-PAY-006, AC-PAY-012 |
| Related journeys | — |
| Release and readiness | Release 1, deferred; P2; Deferred; depends on UBD-11, UBD-19, UBD-46 |

### SCR-A-031 Refunds

Deferred. Request, approval by a different person, execution by a third, and completion (FR-PAY-018 to FR-PAY-022) follow the approval pattern of SCR-A-020 once the refund policy is decided (UBD-21, UBD-44).

| Related use cases | UC-PAY-003 |
| Related requirements | FR-PAY-018 to FR-PAY-022; NFR-INT-014 |
| Related acceptance criteria | AC-PAY-002, AC-PAY-003, AC-PAY-009 |
| Related journeys | — |
| Release and readiness | Release 1, deferred; P2; Deferred; depends on UBD-21, UBD-44 |

### SCR-A-032 Financial reports and reconciliation

Deferred until payment, reporting currency, tax, and invoicing are decided (UBD-46, UBD-59, UBD-22, UBD-23).

| Related use cases | UC-PAY-005 |
| Related requirements | FR-ADM-007, FR-PAY-013, FR-PAY-015 to FR-PAY-017; NFR-INT-013 |
| Related acceptance criteria | AC-PAY-010, AC-PAY-011 |
| Related journeys | — |
| Release and readiness | Release 1, deferred; P2; Deferred; depends on UBD-46, UBD-59, UBD-22, UBD-23 |

### SCR-A-033 Exchange rates

Deferred until the rate source, frequency, and rounding are decided (UBD-07 to UBD-09).

| Related use cases | UC-PAY-004 |
| Related requirements | FR-PAY-024, FR-PAY-025 |
| Related acceptance criteria | AC-LOC-007, AC-PAY-005, AC-PAY-008 |
| Related journeys | — |
| Release and readiness | Release 1, deferred; P2; Deferred; depends on UBD-07, UBD-08, UBD-09 |

### SCR-A-034 Suppliers and purchase orders

Later release (Release 2). In Release 1 the source of a receipt is recorded as text (FR-SUP-003).

| Related use cases | None in UC-001 (later release) |
| Related requirements | FR-SUP-006 |
| Related acceptance criteria | None defined (later release) |
| Related journeys | — |
| Release and readiness | Release 2; P2; Later release; depends on UBD-39 |

---

## 16. Administrative Data Tables

All dashboard lists use one table pattern. PD-005 CMP-32 defines its anatomy.

| Function | Specification |
|---|---|
| Search | One search field per table, searching the fields named in its placeholder; submit on Enter or after a short pause; the term stays visible |
| Filters | Filter bar with the most used filters visible and More filters in a panel; active filters as removable chips; Clear all |
| Sorting | Sortable columns marked; one sort at a time; the sort state announced and reflected in the column header |
| Pagination | Page size choice (proposed 25, 50, 100); total count; Previous, Next, and page numbers. Server-side for all lists (NFR-SCL-002) |
| Column visibility | Optional per table for wide tables; the choice is remembered per staff member. Identity columns cannot be hidden |
| Row actions | Primary action by clicking the row's identifier link; other actions in a row menu. Destructive or consequential row actions open the confirmation pattern |
| Selection | Checkbox column only on tables that have bulk actions |
| Bulk actions | Only where every item is processed under the same rules as a single action and no approval is bypassed. Release 1 proposals: export selected rows; send reminders to selected uncollected pickup orders. Not allowed in bulk: publication, dispatch, collection, cancellation, adjustments, approvals, executions |
| Empty results | Distinguishes "No records yet" from "No records match these filters" (with Clear filters) |
| Loading | Skeleton rows; filters stay usable; previous results kept faded while refreshing |
| Error recovery | Inline error above the table with Retry; filters and page kept |
| Density | Default row height for dashboard tables 44 px; compact option 36 px on desktop only |
| Responsive | Below 768 px tables become card lists showing the identity, state, and the key figure; horizontal scrolling of a full table is allowed only with a visible cue and a sticky first column |

---

## 17. Open Design Points

| No. | Point | Decision needed from | Affects |
|---|---|---|---|
| 1 | Neutral duplicate-registration wording and the notice to the address holder (UC-001 Section 9) | Product design review; linguistic review | SCR-S-011 |
| 2 | Verification challenge presentation and expiry for guests and account recovery | UBD-25 channel decision | SCR-S-012, SCR-S-017 |
| 3 | Waiting time and the optional waiting level for uncollected pickups | Business Owner (value); BA-A04 | SCR-A-016 |
| 4 | Sales hold presentation to staff and customers | BA-A05 approval | SCR-S-004, SCR-A-006, SCR-A-011 |
| 5 | Status vocabulary in Khmer and English | Linguistic review; business review | PD-005 Section 7 |
| 6 | Confirmation summaries for consequential staff actions | Product design review | Section 3.3 |
| 7 | Home page product sections and any featured selection | Business Owner (content ownership, UBD-50) | SCR-S-001 |
| 8 | Address fields for Cambodian addresses | Business; linguistic review | SCR-S-007, SCR-S-014 |
| 9 | Khmer or Western digits in the Khmer interface | Linguistic and business review | All storefront screens |

---

## 18. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
