# Product Vision

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | PD-001 |
| Title | Product Vision |
| Version | 1.0 |
| Status | Draft — Pending Product Design Review |
| Phase | Product Design — Task 11, Combined Product and UX/UI Design |
| Date | 2026-12-06 |
| Repository baseline | Commit `9b0625a799a0a2a64e2fcb0d2dc8437f3bb0b39d` (`main` and `origin/main`), before the Task 11 documents were added |
| Product design set | PD-001 Product Vision; [PD-002 User Journeys](USER_JOURNEYS.md); [PD-003 Information Architecture](INFORMATION_ARCHITECTURE.md); [PD-004 UX Specification](UX_SPECIFICATION.md); [PD-005 UI Design System](UI_DESIGN_SYSTEM.md); [PD-006 Prototype Specification](PROTOTYPE_SPECIFICATION.md) |
| Next planned task | Task 12 — Combined Technical System Design |

### 1.1 Source Baseline

All ten source documents were read for this task. The counts below were taken from the documents themselves, not from earlier reports, and agree with the figures the previous review reported.

| Source | Identifier | Version | Status | Verified count |
|---|---|---|---|---|
| `docs/01-business-analysis/BUSINESS_OVERVIEW.md` (Business Overview) | BA-001 | 1.2 | Consolidated Planning Baseline — Pending Formal Business Approval | 63 business decisions (UBD) in the register |
| `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` (Business Requirements) | BA-002 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 180 business requirements; 43 business acceptance criteria |
| `docs/01-business-analysis/STAKEHOLDERS.md` (Stakeholders) | BA-003 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 16 stakeholders |
| `docs/01-business-analysis/USER_PERSONAS.md` (User Personas) | BA-004 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 11 personas |
| `docs/01-business-analysis/BUSINESS_RULES.md` (Business Rules) | BA-005 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 331 business rules; 8 state models |
| `docs/02-requirements/SRS.md` (Software Requirements Specification) | SRS-001 | 1.1 | Draft — Pending Requirements Review | 356 software requirements |
| `docs/02-requirements/FUNCTIONAL_REQUIREMENTS.md` (Functional Requirements) | FR-001 | 1.1 | Draft — Pending Requirements Review | 220 functional requirements |
| `docs/02-requirements/NON_FUNCTIONAL_REQUIREMENTS.md` (Non-Functional Requirements) | NFR-001 | 1.1 | Draft — Pending Requirements Review | 187 non-functional requirements; 33 proposed targets |
| `docs/02-requirements/USE_CASES.md` (Use Cases) | UC-001 | 1.0 | Draft — Pending Requirements Review | 46 use cases; 5 deferred payment boundaries |
| `docs/02-requirements/ACCEPTANCE_CRITERIA.md` (Acceptance Criteria) | AC-001 | 1.0 | Draft — Pending Requirements Review | 183 acceptance criteria |

The requirements baseline is conditionally accepted for design. Formal Business Owner approval of the Business Analysis and Requirements documents is still pending. Nothing in the product design set records or implies that approval.

### 1.2 How the Six Documents Divide the Work

| Document | Answers | Does not repeat |
|---|---|---|
| PD-001 Product Vision | Why the product exists, for whom, and which principles decide trade-offs | Screens, journeys, visual values |
| PD-002 User Journeys | How each persona moves through a task, where it can fail, and how they recover | Screen layouts, component details |
| PD-003 Information Architecture | Where every page lives, how people navigate, and which staff see which areas | Screen contents |
| PD-004 UX Specification | What each screen contains and how it behaves in every state | Colours, type sizes, component anatomy |
| PD-005 UI Design System | Tokens, typography, layout, components, status presentation, accessibility rules | Screen-specific content |
| PD-006 Prototype Specification | Visual composition of priority screens, prototype flows, design tool handoff, traceability, readiness, and validation | Behaviour already specified in PD-004 |

---

## 2. Product Purpose

The platform gives an existing Cambodian retail business an online sales channel for its physical products, run by its own staff, from its own single inventory location. Customers browse, buy, and follow their orders on a **Customer Storefront**. Staff run the catalog, the online stock, fulfillment, and the exceptions on an **Administration Dashboard**.

It is a single-vendor platform. It is not a marketplace, has no seller portal, no native mobile application, no point-of-sale system, and no dedicated delivery application (BA-001; SRS-001 Section 2).

## 3. Business Objectives

The product design serves the eight business objectives of BA-001 without adding to them.

| Objective | What the design must make possible |
|---|---|
| OBJ-01 Launch a commercial online sales channel | A complete purchase path from discovery to confirmation, on a phone, without an account |
| OBJ-02 Support local buying preferences | Khmer first, English always available; home delivery in Phnom Penh or store pickup; payment options shown only once approved |
| OBJ-03 Protect inventory accuracy | Staff screens that make sellable, reserved, and available stock impossible to confuse, and every stock change traceable |
| OBJ-04 Protect financial accuracy | No price, charge, or total shown that the business has not set; financial screens held back until the financial decisions are made |
| OBJ-05 Run fulfillment reliably | Clear worklists for preparation, dispatch, pickup, and failures, with each consequence stated before staff confirm |
| OBJ-06 Control and account for staff activity | Permission-aware navigation, reasons for sensitive actions, visible approvals, and a readable audit log |
| OBJ-07 Give the business visibility | An operational overview of counts that need action, not decorative charts or invented indicators |
| OBJ-08 Build for staged growth | Navigation and components that accept later-release features without rework, but do not show them early |

## 4. Customer Problems

These are the persona hypotheses of BA-004. No customer research has been carried out (UBD-53); each problem is to be validated.

| Persona | Problem to solve, as hypothesized | Design response |
|---|---|---|
| PER-CUS-001 Quick Purchase Customer | Being made to register; charges appearing at the end; long forms; not knowing whether the order went through; finding a guest order again | Guest checkout as an equal path; every known charge shown before confirmation, with no invented charge; short, labelled forms; an unmistakable confirmation with the order reference; guest order access by reference and verified contact |
| PER-CUS-002 Returning Customer | Re-entering details; out-of-date addresses; following orders; asking to cancel or return | Saved addresses; order history with separate order, payment, and fulfillment states; in-app notifications; cancellation and return requests from the order page |
| PER-CUS-003 Product Research and Comparison Customer | Thin product information; unclear variant differences; content in one language only; uncertainty about the final price and availability | Complete bilingual product pages; explicit variant selectors with per-variant availability and price; out-of-stock products visible but not purchasable; published policies one tap away |

## 5. Staff Operational Problems

| Persona | Operational problem | Design response |
|---|---|---|
| PER-ADM-001 Business Owner | Needs to see what needs attention, approve sensitive operations, and review what staff did, possibly from a phone | An overview of counts needing action; an approval inbox; an audit log filtered by person, period, and action |
| PER-ADM-002 Platform Administrator | Maintains the catalog in two languages, staff accounts, and settings; must not grant themselves access | A product editor that shows missing Khmer or English content before publication; staff and role screens where access changes go to another person for approval |
| PER-ADM-003 Inventory Manager | Receives goods, moves stock between the store and the online allocation, counts, adjusts, and inspects returns; must never oversell | One inventory vocabulary throughout; each movement form states its effect on each quantity; adjustments go to approval; discrepancies are visible until resolved |
| PER-ADM-004 Order Manager | Moves orders through preparation, delivery, and pickup; decides cancellations; resolves exceptions | Worklists by fulfillment state; an order page with separate state panels and only the actions allowed now; consequences stated before dispatch, collection, and cancellation |
| PER-ADM-005 Accountant | Records and reconciles money; executes approved refunds | Financial screens are conditional or deferred until the payment, refund, tax, and invoicing decisions are made (SEL-42) |
| PER-ADM-006 Customer Support Representative | Answers inquiries, finds orders, records requests on a customer's behalf, sees failed notifications | Order and customer search with restricted personal data, inquiry queue, and a notification log |
| PER-CND-001 Store and Pickup Staff; PER-CND-002 Delivery Personnel | Conditional personas; whether they use the dashboard is not decided (UBD-47, UBD-12) | The pickup counter screen works on a tablet or phone if they are given access; delivery parties need no platform account (FR-DLV-004) |

## 6. Value Proposition

**For customers in Cambodia** who want a product from this retailer, the storefront offers the store's own catalog in Khmer or English, with honest availability, a known total before confirming, and the choice of delivery in Phnom Penh or pickup at the store, without having to create an account.

**For the retailer's staff**, the dashboard offers one place to run online sales in which stock cannot be oversold, every sensitive action is approved by someone else and recorded, and nothing happens to an order that a person did not decide.

## 7. Target Audiences

| Interface | Audience | Primary device assumption | Language |
|---|---|---|---|
| Customer Storefront | Visitors, guest customers, registered customers (STK-09) | Phone first (SEL-35); tablet and desktop fully supported | Khmer by default; English at any point (SEL-33) |
| Administration Dashboard | Business Owner, Administrator, Inventory Manager, Order Manager, Accountant, Customer Support Representative (STK-01 to STK-06); Store Staff (STK-10) if given access | Desktop or laptop for most work; tablet or phone for approvals and the pickup counter (UBD-52 open) | English initially, ready for localization (SEL-34) |

## 8. Customer Experience Principles

| Principle | What it means in this product | Design consequence |
|---|---|---|
| Easy product discovery | Customers reach a product by category, search, or the home page in few steps | Category navigation and search on every page; filters that work by touch |
| Clear product information | A product page answers what it is, which variant, how much, and whether it can be bought now | Variant selectors show per-variant availability and price; complete content in the chosen language |
| Trustworthy presentation | Nothing is shown that the business has not decided or does not hold | No invented prices, charges, ratings, claims, or urgency; placeholders where business content is missing |
| Transparent availability | Availability reflects available online stock only | In stock, Low stock (only if the business sets levels), Out of stock, Unavailable; always text plus icon |
| Convenient purchasing | Guest and registered checkout are equal | Guest checkout is not hidden behind sign-in; saved details shorten checkout for registered customers |
| Simple checkout | Few steps, each with one purpose; nothing lost on error | Three steps plus confirmation; input kept on error; one order however often the button is pressed |
| Accessible interaction | WCAG 2.2 AA is the design and testing target (SEL-36) | Accessible names, focus, contrast, target sizes, and error messages are part of every component |
| Reliable order tracking | Customers can always find out what is happening | Order, payment, and fulfillment states shown separately, in plain language, with a timeline |
| Khmer and English usability | Both languages are first-class | Khmer typography with its own metrics; no silent substitution of missing content |

## 9. Administrative Experience Principles

| Principle | Design consequence |
|---|---|
| Operational efficiency | Worklists grouped by the next action; search and filters on every list; dense tables on large screens |
| Accurate inventory information | Sellable, reserved, available, damaged, and returned-awaiting-inspection quantities labelled the same everywhere |
| Clear business state visibility | Each lifecycle (order, payment, reservation, fulfillment, return) has its own status, never combined |
| Prevention of staff mistakes | Only allowed actions are offered; consequences stated before confirmation; reasons required where rules require them |
| Consistent administrative interactions | One table pattern, one form pattern, one confirmation pattern across all modules |
| Permission-aware navigation | Staff see only the areas their permissions open; the server still enforces every permission |
| Safe execution of sensitive operations | Request, approval, and execution are separate steps by different people, each visible and recorded |
| Effective exception handling | Exceptions, failed deliveries, uncollected pickups, discrepancies, and failed notifications are counted on the overview and worked from queues |

## 10. Product Positioning

The storefront presents the business's own catalog and service, not a marketplace. Its strength is to be honest and local: Khmer first, a known total, real availability, delivery or pickup in Phnom Penh. Brand expression is restrained until the business name, logo, and identity are confirmed (UBD-37). No market position, competitor comparison, or marketing claim is made in this design set.

## 11. Release 1 Experience Goals

| Goal | Verification approach (not yet carried out) |
|---|---|
| A first-time visitor on a phone can find a product, choose a variant, and place an order as a guest without help | Moderated usability evaluation on phones in Khmer and English (NFR-USA-010) |
| A customer always knows the total before confirming, and the confirmed order matches it | AC-ORD-002 and related acceptance criteria |
| A customer can find out whether an order was placed after an interruption | AC-AVL-003, NFR-REL-003 |
| A guest can see their order only after verifying a contact detail | AC-SEC-014 to AC-SEC-016 |
| Staff can tell sellable, reserved, and available stock apart at a glance | Staff walkthrough of the inventory screens |
| No sensitive operation can be completed by one person alone, except under the Business Owner's configured oversight arrangement | AC-SEC-010, AC-SEC-013 |
| Every storefront and dashboard function is usable with a keyboard and a screen reader in both storefront languages | NFR-ACC-013 assessment before launch |

## 12. Future Product Direction

Later-release capabilities stay out of Release 1 screens and navigation. Their places are reserved in the information architecture (PD-003 Section 7) so they can be added without restructuring.

| Release | Capability | Source |
|---|---|---|
| Release 2 | Wishlist; product ratings and reviews by verified purchasers | BR-CUS-011, BR-CUS-012, UBD-38 |
| Release 2 | Promotions and discounts | BR-SAL-012, FR-CHK-020 |
| Release 2 | Supplier records, purchase orders, purchase cost, procurement history | BR-SUP-001, BR-SUP-004 to BR-SUP-007 |
| Release 2 | Third-party delivery provider integration; advanced reporting | BR-FUL-014, BR-RPT-010 |
| Release 3 | Multiple inventory locations; recommendations; loyalty programme | BR-INV-015, BR-CAT-010, BR-CUS-013 |
| Not decided | Online payment, currency conversion presentation, refunds, tax, and invoicing screens | SEL-42; UC-PAY-001 to UC-PAY-005 |

## 13. Success Measurement Approach

No targets or baselines are proposed here. There is no data yet, and inventing it would mislead. The approach is:

1. **Before launch:** moderated usability sessions with representative customers and each staff role, in Khmer and English, on the devices they use (NFR-USA-010; UBD-53 decides whether and how research is done). Accessibility assessment by automated checks and manual keyboard and screen reader testing (NFR-ACC-013).
2. **After launch:** the business chooses which measures matter, for example checkout completion, guest order access success, time to dispatch, uncollected pickups, and failed notifications. The operational reports (FR-ADM-006) and the overview (FR-ADM-002) supply the counts. Measures and targets are set by the Business Owner, not by this document.
3. **Continuously:** customer inquiries and staff feedback are reviewed for usability problems. Any change is traced back to the journeys in PD-002.

## 14. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Product design reviewer | — | Pending | — |
| Business Owner | — | Pending | — |

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 | 2026-12-06 | Product Design | Initial version for Task 11 |
