# Use Cases

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | UC-001 |
| Document title | Use Cases |
| Project | Commercial E-commerce Platform |
| Version | 1.0 |
| Phase | Software Requirements Engineering — Task 10, Requirements Finalization |
| Status | Draft — Pending Requirements Review |
| Parent documents | SRS-001 Version 1.1, FR-001 Version 1.1, NFR-001 Version 1.1 |
| Related document | AC-001 Acceptance Criteria, Version 1.0 |
| Repository baseline | Commit `b2a7fbb2dc561b53bd930a419e066fb7215c9ddd` (`main` and `origin/main`), before the Task 10 changes |
| Date | 2026-12-06 |
| Approval status | Pending; nothing in this document has been approved |
| Next planned task | Task 11 — Combined Product and UX/UI Design |

### 1.1 Sources Verified

The documents below were read after the Task 10 consolidation changes (SRS-001 Section 30). Business Analysis documents were not changed.

| Document | ID | Version | Lines |
|---|---|---|---|
| `docs/01-business-analysis/BUSINESS_OVERVIEW.md` | BA-001 | 1.2 | 1269 |
| `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` | BA-002 | 1.1 | 2226 |
| `docs/01-business-analysis/STAKEHOLDERS.md` | BA-003 | 1.1 | 1412 |
| `docs/01-business-analysis/USER_PERSONAS.md` | BA-004 | 1.1 | 1360 |
| `docs/01-business-analysis/BUSINESS_RULES.md` | BA-005 | 1.1 | 3242 |
| `docs/02-requirements/SRS.md` | SRS-001 | 1.1 | 2292 |
| `docs/02-requirements/FUNCTIONAL_REQUIREMENTS.md` | FR-001 | 1.1 | 1297 |
| `docs/02-requirements/NON_FUNCTIONAL_REQUIREMENTS.md` | NFR-001 | 1.1 | 933 |

Counts verified: 180 business requirements, 331 business rules, 63 business decisions, 43 business acceptance criteria, 356 SRS requirements, 220 functional requirements (219 before FR-INV-024 was added in Version 1.1), 187 non-functional requirements, 33 proposed engineering targets.

---

## 2. Introduction

### 2.1 Purpose

This document describes how customers and staff use the Release 1 platform, as a bridge between the functional requirements and product design. It does not restate FR-001: each use case names the requirements it exercises and describes the flow, the alternatives, and the failures that design must handle.

### 2.2 Approach

- **Grouped.** Simple maintenance operations are grouped into one use case; critical operations get full flows.
- **Derived fields.** Authorization, SRS requirements, business requirements, business rules, release, maturity, and decision dependencies are derived from the cited functional and non-functional requirements, not restated by hand.
- **Maturity.** A use case takes the weakest maturity of its functional requirements, in the order Established, Derived, Selected, Proposed, Conditional, Deferred; the requirement causing it is named.
- **Financial capabilities.** Payment, currency, refund, tax, and invoicing are described only as boundaries (Section 6).
- **Diagrams.** None are used; the step lists were judged sufficient, and FR-001 Section 7 already details the critical operations.
- **Actors.** Business roles from BA-003; who holds each role is undecided (UBD-27, UBD-43).

---

## 3. Use Case Overview

46 use cases and 5 deferred boundaries: 18 customer use cases, 28 administrative use cases, 10 critical. By maturity: 19 Conditional, 17 Proposed, 8 Selected, 1 Derived, 1 Established. All target Release 1.

| ID | Use case | Primary actor | Critical | Maturity | Functional requirements | Acceptance criteria |
|---|---|---|---|---|---|---|
| [UC-ACC-001](#uc-acc-001-register-a-customer-account) | Register a Customer Account | Visitor | — | Conditional | 3 | 3 |
| [UC-ACC-002](#uc-acc-002-sign-in-sign-out-and-recover-access) | Sign In, Sign Out, and Recover Access | Registered customer | — | Conditional | 3 | 4 |
| [UC-ACC-003](#uc-acc-003-maintain-profile-addresses-and-account-closure) | Maintain Profile, Addresses, and Account Closure | Registered customer | — | Proposed | 4 | 3 |
| [UC-SHP-001](#uc-shp-001-browse-and-search-products) | Browse and Search Products | Customer (any visitor) | — | Proposed | 4 | 2 |
| [UC-SHP-002](#uc-shp-002-view-a-product-and-select-a-variant) | View a Product and Select a Variant | Customer (any visitor) | — | Selected | 4 | 2 |
| [UC-SHP-003](#uc-shp-003-manage-the-shopping-cart) | Manage the Shopping Cart | Customer (any visitor) | — | Proposed | 3 | 1 |
| [UC-SHP-004](#uc-shp-004-recover-an-interrupted-cart) | Recover an Interrupted Cart | Customer (any visitor) | — | Conditional | 3 | 2 |
| [UC-CHK-001](#uc-chk-001-check-out-as-a-registered-customer) | Check Out as a Registered Customer | Registered customer | — | Conditional | 5 | 5 |
| [UC-CHK-002](#uc-chk-002-check-out-as-a-guest) | Check Out as a Guest | Guest customer | — | Conditional | 5 | 2 |
| [UC-CHK-003](#uc-chk-003-place-an-order-with-inventory-reservation-critical) | Place an Order with Inventory Reservation | Registered or guest customer | Yes | Proposed | 11 | 14 |
| [UC-CHK-004](#uc-chk-004-select-home-delivery) | Select Home Delivery | Registered or guest customer | — | Conditional | 4 | 2 |
| [UC-CHK-005](#uc-chk-005-select-store-pickup) | Select Store Pickup | Registered or guest customer | — | Conditional | 4 | 2 |
| [UC-ORD-001](#uc-ord-001-track-an-order-as-a-registered-customer) | Track an Order as a Registered Customer | Registered customer | — | Selected | 4 | 6 |
| [UC-ORD-002](#uc-ord-002-access-a-guest-order-securely-critical) | Access a Guest Order Securely | Guest customer | Yes | Conditional | 4 | 3 |
| [UC-ORD-003](#uc-ord-003-request-cancellation) | Request Cancellation | Registered customer or verified guest | — | Proposed | 3 | 2 |
| [UC-ORD-004](#uc-ord-004-request-a-return) | Request a Return | Registered customer or verified guest | — | Selected | 1 | 1 |
| [UC-SPT-001](#uc-spt-001-contact-customer-support) | Contact Customer Support | Customer (any visitor) | — | Selected | 2 | 2 |
| [UC-LOC-001](#uc-loc-001-switch-storefront-language) | Switch Storefront Language | Customer (any visitor) | — | Proposed | 5 | 4 |
| [UC-STA-001](#uc-sta-001-staff-sign-in-and-session) | Staff Sign-In and Session | Any staff member | — | Derived | 2 | 3 |
| [UC-STA-002](#uc-sta-002-manage-staff-accounts) | Manage Staff Accounts | Administrator | — | Proposed | 2 | 1 |
| [UC-STA-003](#uc-sta-003-assign-roles-and-permissions) | Assign Roles and Permissions | Administrator | — | Conditional | 4 | 2 |
| [UC-STA-004](#uc-sta-004-approve-and-execute-a-sensitive-operation-critical) | Approve and Execute a Sensitive Operation | Requesting staff member | Yes | Proposed | 4 | 3 |
| [UC-CAT-001](#uc-cat-001-manage-categories-and-products) | Manage Categories and Products | Catalog administrator (authority per UBD-50) | — | Conditional | 6 | 2 |
| [UC-CAT-002](#uc-cat-002-manage-variants-skus-and-prices) | Manage Variants, SKUs, and Prices | Catalog administrator | — | Proposed | 4 | 2 |
| [UC-CAT-003](#uc-cat-003-maintain-bilingual-catalog-content-and-images) | Maintain Bilingual Catalog Content and Images | Catalog administrator | — | Proposed | 3 | 2 |
| [UC-INV-001](#uc-inv-001-receive-goods-into-stock) | Receive Goods into Stock | Inventory staff | — | Proposed | 5 | 3 |
| [UC-INV-002](#uc-inv-002-allocate-and-transfer-online-inventory) | Allocate and Transfer Online Inventory | Inventory Manager | — | Conditional | 5 | 2 |
| [UC-INV-003](#uc-inv-003-adjust-stock) | Adjust Stock | Inventory staff | — | Selected | 4 | 4 |
| [UC-INV-004](#uc-inv-004-reconcile-a-physical-count) | Reconcile a Physical Count | Inventory Manager | — | Proposed | 3 | 1 |
| [UC-INV-005](#uc-inv-005-resolve-an-inventory-discrepancy-critical) | Resolve an Inventory Discrepancy | Inventory Manager | Yes | Proposed | 7 | 3 |
| [UC-FUL-001](#uc-ful-001-prepare-an-order) | Prepare an Order | Fulfillment staff | — | Proposed | 5 | 3 |
| [UC-FUL-002](#uc-ful-002-assign-a-delivery) | Assign a Delivery | Order Manager | — | Conditional | 2 | 1 |
| [UC-FUL-003](#uc-ful-003-dispatch-a-delivery-and-deduct-stock-critical) | Dispatch a Delivery and Deduct Stock | Fulfillment staff | Yes | Selected | 5 | 3 |
| [UC-FUL-004](#uc-ful-004-confirm-delivery) | Confirm Delivery | Fulfillment staff | — | Conditional | 4 | 1 |
| [UC-FUL-005](#uc-ful-005-handle-a-failed-delivery-and-reschedule-critical) | Handle a Failed Delivery and Reschedule | Order Manager | Yes | Conditional | 6 | 3 |
| [UC-FUL-006](#uc-ful-006-prepare-a-pickup-order-and-mark-it-ready) | Prepare a Pickup Order and Mark It Ready | Fulfillment staff | — | Selected | 5 | 2 |
| [UC-FUL-007](#uc-ful-007-verify-a-pickup-code-and-hand-over-critical) | Verify a Pickup Code and Hand Over | Store staff (duties per UBD-47) | Yes | Conditional | 5 | 4 |
| [UC-FUL-008](#uc-ful-008-review-uncollected-pickup-orders) | Review Uncollected Pickup Orders | Order Manager | — | Proposed | 6 | 2 |
| [UC-CAN-001](#uc-can-001-review-and-execute-a-cancellation-critical) | Review and Execute a Cancellation | Order Manager | Yes | Conditional | 5 | 6 |
| [UC-RET-001](#uc-ret-001-decide-a-return-request) | Decide a Return Request | Returns staff | — | Conditional | 3 | 3 |
| [UC-RET-002](#uc-ret-002-inspect-and-classify-returned-goods-critical) | Inspect and Classify Returned Goods | Inventory staff | Yes | Selected | 4 | 2 |
| [UC-SPT-002](#uc-spt-002-handle-customer-inquiries) | Handle Customer Inquiries | Customer Support Representative | — | Established | 3 | 4 |
| [UC-ADM-001](#uc-adm-001-use-operational-reports) | Use Operational Reports | Business Owner or manager | — | Proposed | 6 | 6 |
| [UC-ADM-002](#uc-adm-002-review-audit-history) | Review Audit History | Business Owner or auditor | — | Proposed | 3 | 3 |
| [UC-ADM-003](#uc-adm-003-maintain-business-configuration-and-alerts) | Maintain Business Configuration and Alerts | Administrator | — | Conditional | 6 | 2 |
| [UC-MIG-001](#uc-mig-001-migrate-the-initial-catalog-and-opening-inventory-critical) | Migrate the Initial Catalog and Opening Inventory | Inventory Manager (migration) | Yes | Conditional | 8 | 7 |
| UC-PAY-001 | Pay Online | Customer or staff | — | Deferred boundary | 10 | 5 |
| UC-PAY-002 | Record an Offline Payment | Customer or staff | — | Deferred boundary | 4 | 3 |
| UC-PAY-003 | Request, Approve, and Execute a Refund | Customer or staff | — | Deferred boundary | 6 | 3 |
| UC-PAY-004 | Display Prices in USD and KHR | Customer or staff | — | Deferred boundary | 6 | 3 |
| UC-PAY-005 | Tax, Invoices, Settlement, and Reconciliation | Customer or staff | — | Deferred boundary | 4 | 2 |

---

## 4. Customer Use Cases

### UC-ACC-001 Register a Customer Account

| Field | Detail |
|---|---|
| Primary actor | Visitor |
| Supporting actors | Notification service (channel per UBD-25) |
| Objective | Create an account so that later purchases use saved details and order history. |
| Trigger | The visitor chooses to register. |
| Preconditions | The visitor is not signed in. |
| Postconditions | An account exists in the customer's name and can be signed in to; no duplicate account exists for the address. |
| Authorization | Public |
| Functional requirements | FR-ACC-001, FR-ACC-002, FR-ACC-011 |
| Non-functional requirements | NFR-SEC-001, NFR-SEC-002, NFR-SEC-004, NFR-PRV-001 |
| SRS requirements | SRS-CUS-001 to SRS-CUS-003, SRS-CUS-021, SRS-INT-003 |
| Business requirements | BR-CUS-001, BR-CUS-003, BR-CUS-005, BR-CUS-008, BR-SEC-003, BR-SEC-010 |
| Business rules | RULE-CUS-001 to RULE-CUS-003, RULE-CUS-005, RULE-CUS-010, RULE-GST-002, RULE-GST-006 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-ACC-002, FR-ACC-011) |
| Unresolved dependencies | UBD-25, UBD-29, TGT-21 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-001, AC-SEC-002, AC-SEC-003 |

**Main success scenario**

1. Visitor enters email address, password, name, and contact details.
2. System validates the address format and the password rules.
3. System verifies control of the contact detail when contact verification applies (FR-ACC-002).
4. System creates the account and confirms in the visitor's language.

**Alternative flows**

- A1 Password does not meet the rules: system explains the rule; entered data other than the password is kept.

**Exception flows**

- E1 Address already held by an account: no account is created; the response does not confirm that an account exists (FR-ACC-001 Version 1.1); wording decided in Task 11.
- E2 Verification not completed: account is not activated.

### UC-ACC-002 Sign In, Sign Out, and Recover Access

| Field | Detail |
|---|---|
| Primary actor | Registered customer |
| Supporting actors | Notification service |
| Objective | Give the account holder, and only the holder, access to the account. |
| Trigger | The customer chooses to sign in, sign out, or recover access. |
| Preconditions | An account exists. |
| Postconditions | The holder has access, or access has ended; after recovery, the earlier password no longer works and other sessions are ended. |
| Authorization | Account holder, Proven control of a recorded contact detail, Public |
| Functional requirements | FR-ACC-003, FR-ACC-004, FR-ACC-011 |
| Non-functional requirements | NFR-SEC-004, NFR-SEC-005, NFR-SEC-006, NFR-SEC-009, NFR-SEC-010, NFR-SEC-012 |
| SRS requirements | SRS-CUS-004, SRS-CUS-005, SRS-INT-003 |
| Business requirements | BR-CUS-001, BR-CUS-008, BR-SEC-003, BR-SEC-006, BR-SEC-010 |
| Business rules | RULE-CUS-001, RULE-CUS-004, RULE-CUS-005, RULE-GST-006 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-ACC-004, FR-ACC-011) |
| Unresolved dependencies | UBD-25, UBD-48, TGT-15, TGT-17, TGT-19 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-004, AC-SEC-005, AC-SEC-006, AC-SEC-018 |

**Main success scenario**

1. Customer enters email address and password.
2. System verifies them and starts a new session.
3. Customer signs out; system ends the session on the server.

**Alternative flows**

- A1 Recovery: customer requests recovery; system sends a single-use, time-limited challenge to the recorded contact detail; customer proves control and sets a new password; system ends other sessions.
- A2 Session idle beyond the limit (TGT-15): system ends it; the cart is kept.

**Exception flows**

- E1 Wrong credentials: refused without revealing whether the account exists; failure counted (TGT-17).
- E2 Recovery for an unknown address: same response as for a known one; nothing sent.
- E3 Closed account: sign-in refused.

### UC-ACC-003 Maintain Profile, Addresses, and Account Closure

| Field | Detail |
|---|---|
| Primary actor | Registered customer |
| Supporting actors | Administrator (corrections on request) |
| Objective | Keep personal details current and allow the account to be closed. |
| Trigger | The customer opens the account settings. |
| Preconditions | The customer is signed in. |
| Postconditions | Details are updated, or the account is closed with its orders kept. |
| Authorization | Account holder, PG-CUS for staff corrections, PG-CUS |
| Functional requirements | FR-ACC-005, FR-ACC-006, FR-ACC-013, FR-ADM-004 |
| Non-functional requirements | NFR-PRV-005, NFR-PRV-006, NFR-PRV-007 |
| SRS requirements | SRS-ADM-007, SRS-CUS-006, SRS-CUS-007, SRS-CUS-014, SRS-DAT-007 |
| Business requirements | BR-ADM-007, BR-CUS-001, BR-CUS-005, BR-CUS-006, BR-CUS-010 |
| Business rules | RULE-AUT-010, RULE-CUS-006, RULE-CUS-007, RULE-CUS-009, RULE-DAT-004 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-ACC-005, FR-ACC-006, FR-ACC-013, FR-ADM-004) |
| Unresolved dependencies | UBD-13, UBD-27, UBD-29 |
| Critical operation | — |
| Acceptance criteria | AC-PRV-002, AC-PRV-003, AC-PRV-004 |

**Main success scenario**

1. Customer edits name, contact details, or saved addresses.
2. System validates them in Cambodian formats and saves them.
3. Placed orders keep the details they were placed with.

**Alternative flows**

- A1 Closure: customer closes the account; system ends all sessions and blocks sign-in; orders remain for authorized staff.
- A2 Staff correction on request: recorded with previous and new values.

**Exception flows**

- E1 Invalid address or phone format: refused with the field identified.

### UC-SHP-001 Browse and Search Products

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | — |
| Objective | Find products by category, search, filter, and sort. |
| Trigger | The customer opens the storefront. |
| Preconditions | Products are published. |
| Postconditions | The customer sees matching published products with availability. |
| Authorization | Public |
| Functional requirements | FR-STO-001, FR-STO-002, FR-STO-003, FR-STO-005 |
| Non-functional requirements | NFR-PER-001, NFR-PER-003, NFR-USA-001 |
| SRS requirements | SRS-CAT-001 to SRS-CAT-004, SRS-CAT-007, SRS-CAT-008 |
| Business requirements | BR-ADM-004, BR-CAT-002, BR-CAT-005, BR-CAT-009, BR-CAT-011, BR-CUS-016, BR-INV-003, BR-SAL-001 |
| Business rules | RULE-CAT-002, RULE-CAT-011, RULE-CAT-012, RULE-INV-003, RULE-LOC-001, RULE-SKU-005 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-STO-003) |
| Unresolved dependencies | UBD-31, UBD-34, UBD-41, TGT-01, TGT-02, TGT-03, TGT-04, TGT-05, TGT-06, TGT-07, TGT-08, TGT-09 |
| Critical operation | — |
| Acceptance criteria | AC-CAT-007, AC-PER-001 |

**Main success scenario**

1. Customer opens a category or enters a search term in Khmer or English.
2. System lists published products with price and availability indicator.
3. Customer filters and sorts the list.

**Alternative flows**

- A1 No results: system says so and suggests browsing categories.

**Exception flows**

- E1 Search unavailable: browsing by category still works (NFR-AVL-004).

### UC-SHP-002 View a Product and Select a Variant

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | — |
| Objective | Choose the exact sellable variant. |
| Trigger | The customer opens a product. |
| Preconditions | The product is published. |
| Postconditions | One SKU is selected, or the customer sees that none is available. |
| Authorization | Public |
| Functional requirements | FR-STO-004, FR-STO-005, FR-CAT-010, FR-LOC-003 |
| Non-functional requirements | NFR-PER-003, NFR-ACC-005 |
| SRS requirements | SRS-CAT-005 to SRS-CAT-009, SRS-LOC-005 |
| Business requirements | BR-ADM-004, BR-CAT-001, BR-CAT-003, BR-CAT-005, BR-CAT-006, BR-CAT-008, BR-CAT-011, BR-CUS-015, BR-CUS-016, BR-INV-003, BR-LOC-004, BR-SAL-001, BR-SAL-006 |
| Business rules | RULE-CART-002, RULE-CART-003, RULE-CAT-004, RULE-CAT-006, RULE-CAT-007, RULE-CAT-011, RULE-CAT-012, RULE-INV-003, RULE-LOC-003, RULE-PRI-003, RULE-SKU-007, RULE-SKU-008 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-STO-005) |
| Unresolved dependencies | UBD-34, UBD-41, UBD-50, TGT-08, TGT-09 |
| Critical operation | — |
| Acceptance criteria | AC-CAT-006, AC-PER-004 |

**Main success scenario**

1. System shows details, images, and the variant options.
2. Customer selects options; system resolves them to one SKU and shows its price and availability.

**Alternative flows**

- A1 Selected SKU out of stock: shown with an out-of-stock indicator and cannot be added to the cart.

**Exception flows**

- E1 Combination with no SKU: cannot be selected.

### UC-SHP-003 Manage the Shopping Cart

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | — |
| Objective | Collect items to buy without holding stock. |
| Trigger | The customer adds a SKU to the cart. |
| Preconditions | A purchasable SKU is selected. |
| Postconditions | The cart holds lines with quantities; no stock is reserved. |
| Authorization | Public |
| Functional requirements | FR-CHK-001, FR-CHK-002, FR-CHK-003 |
| Non-functional requirements | NFR-USA-005 |
| SRS requirements | SRS-SAL-001 to SRS-SAL-005, SRS-SAL-009 |
| Business requirements | BR-CUR-007, BR-LOC-004, BR-PAY-007, BR-SAL-001, BR-SAL-002, BR-SAL-005, BR-SAL-006, BR-SAL-008, BR-SAL-011, BR-SAL-013 |
| Business rules | RULE-CART-001 to RULE-CART-006, RULE-CART-008, RULE-CART-009, RULE-CUR-010, RULE-PRI-006 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-CHK-001, FR-CHK-002) |
| Unresolved dependencies | UBD-31, UBD-54 |
| Critical operation | — |
| Acceptance criteria | AC-INV-004 |

**Main success scenario**

1. Customer adds a SKU with a quantity.
2. Customer changes quantities or removes lines.
3. System shows current prices and availability for each line.

**Alternative flows**

- A1 Price or availability changed since adding: system shows the change on the line.

**Exception flows**

- E1 Quantity above available stock: refused with the quantity that can be ordered.
- E2 Product unpublished or archived: line marked unavailable.

### UC-SHP-004 Recover an Interrupted Cart

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | — |
| Objective | Continue shopping after an interruption without losing the cart. |
| Trigger | The customer returns after a session ends or signs in. |
| Preconditions | A cart existed before the interruption. |
| Postconditions | The cart is restored with current prices and availability; nothing was reserved meanwhile. |
| Authorization | Public |
| Functional requirements | FR-CHK-004, FR-CHK-005, FR-CHK-003 |
| Non-functional requirements | NFR-USA-009, NFR-SEC-010 |
| SRS requirements | SRS-SAL-005 to SRS-SAL-009 |
| Business requirements | BR-CUR-007, BR-SAL-001, BR-SAL-005, BR-SAL-006, BR-SAL-008, BR-SAL-013, BR-SEC-003, BR-SEC-010 |
| Business rules | RULE-CART-007 to RULE-CART-011, RULE-CUR-010, RULE-PRI-006 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CHK-005) |
| Unresolved dependencies | UBD-54, UBD-58, TGT-15 |
| Critical operation | OP-11 |
| Acceptance criteria | AC-CHK-004, AC-CHK-008 |

**Main success scenario**

1. Customer returns on the same device or signs in.
2. System restores the cart and revalidates prices and stock.
3. System shows any changes.

**Alternative flows**

- A1 Guest cart and account cart both exist at sign-in: merged under the approved rule (UBD-58).

**Exception flows**

- E1 Retention period over: cart is empty (period per UBD-58).

### UC-CHK-001 Check Out as a Registered Customer

| Field | Detail |
|---|---|
| Primary actor | Registered customer |
| Supporting actors | — |
| Objective | Provide order details using the account. |
| Trigger | The customer starts checkout. |
| Preconditions | The customer is signed in; the cart has at least one available line. |
| Postconditions | Checkout data is ready for order placement (UC-CHK-003). |
| Authorization | Public, account holder, Registered customer, Guest customer |
| Functional requirements | FR-CHK-006, FR-CHK-007, FR-CHK-008, FR-CHK-013, FR-CHK-016 |
| Non-functional requirements | NFR-USA-004, NFR-USA-008 |
| SRS requirements | SRS-CUS-009, SRS-CUS-021, SRS-LOC-011, SRS-SAL-010 to SRS-SAL-012, SRS-SAL-019, SRS-SAL-025 |
| Business requirements | BR-CUR-005, BR-CUS-002, BR-CUS-003, BR-CUS-005, BR-CUS-014, BR-CUS-016, BR-LOC-007, BR-SAL-001, BR-SAL-003, BR-SAL-004, BR-SAL-008, BR-SAL-009 |
| Business rules | RULE-CHK-001, RULE-CHK-002, RULE-CHK-006, RULE-CHK-009, RULE-CHK-012, RULE-CUR-014, RULE-CUS-010, RULE-GST-001 to RULE-GST-003, RULE-LOC-010, RULE-PRI-009 to RULE-PRI-011 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CHK-016) |
| Unresolved dependencies | UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-54 |
| Critical operation | — |
| Acceptance criteria | AC-CHK-002, AC-CHK-003, AC-CHK-009, AC-CHK-010, AC-ACC-003 |

**Main success scenario**

1. System prefills saved contact details and addresses.
2. Customer chooses the fulfillment method (UC-CHK-004 or UC-CHK-005).
3. System shows the itemized total and its currency.
4. Customer accepts the published terms.

**Exception flows**

- E1 Required detail missing: checkout cannot continue; entered data kept.

### UC-CHK-002 Check Out as a Guest

| Field | Detail |
|---|---|
| Primary actor | Guest customer |
| Supporting actors | — |
| Objective | Buy without creating an account. |
| Trigger | The visitor starts checkout without signing in. |
| Preconditions | The cart has at least one available line. |
| Postconditions | Checkout data is ready for order placement; the order will be accessible only through guest verification. |
| Authorization | Public, account holder, Registered customer, Guest customer |
| Functional requirements | FR-ACC-008, FR-CHK-006, FR-CHK-007, FR-CHK-013, FR-CHK-016 |
| Non-functional requirements | NFR-PRV-001, NFR-USA-004 |
| SRS requirements | SRS-CUS-009, SRS-CUS-021, SRS-LOC-011, SRS-SAL-010, SRS-SAL-011, SRS-SAL-019, SRS-SAL-025 |
| Business requirements | BR-CUR-005, BR-CUS-002, BR-CUS-003, BR-CUS-005, BR-CUS-014, BR-LOC-007, BR-SAL-001, BR-SAL-003, BR-SAL-004, BR-SAL-008 |
| Business rules | RULE-CHK-001, RULE-CHK-002, RULE-CHK-009, RULE-CHK-012, RULE-CUR-014, RULE-CUS-010, RULE-GST-001 to RULE-GST-003, RULE-LOC-010, RULE-PRI-009 to RULE-PRI-011 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CHK-016) |
| Unresolved dependencies | UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-54 |
| Critical operation | — |
| Acceptance criteria | AC-CHK-001, AC-LOC-008 |

**Main success scenario**

1. Guest enters name, contact details, and address if delivery is chosen.
2. Guest chooses the fulfillment method.
3. System shows the itemized total; guest accepts the terms.

**Exception flows**

- E1 Invalid contact detail format: refused with the field identified.

### UC-CHK-003 Place an Order with Inventory Reservation (critical)

| Field | Detail |
|---|---|
| Primary actor | Registered or guest customer |
| Supporting actors | Payment provider (deferred, UBD-11) |
| Objective | Turn a validated checkout into one order whose stock is reserved, without overselling or duplication. |
| Trigger | The customer submits the order. |
| Preconditions | Checkout data is complete; terms accepted. |
| Postconditions | Exactly one order exists with a unique reference, a reservation per line, recorded snapshots, and a confirmation; or no order exists and nothing is reserved. |
| Authorization | Registered customer, Guest customer |
| Functional requirements | FR-CHK-015, FR-CHK-017, FR-CHK-018, FR-CHK-019, FR-INV-015, FR-INV-016, FR-ORD-001, FR-ORD-002, FR-ORD-003, FR-NOT-001, FR-NOT-010 |
| Non-functional requirements | NFR-REL-001, NFR-REL-002, NFR-REL-003, NFR-INT-001, NFR-INT-002, NFR-INT-003, NFR-INT-011, NFR-PER-001 |
| SRS requirements | SRS-DAT-001, SRS-INT-005, SRS-INV-021 to SRS-INV-024, SRS-NFR-014, SRS-NOT-001, SRS-NOT-013, SRS-NOT-014, SRS-ORD-001 to SRS-ORD-007, SRS-SAL-017, SRS-SAL-018, SRS-SAL-021 to SRS-SAL-024 |
| Business requirements | BR-ADM-004, BR-CAT-004, BR-CUR-006, BR-CUS-005, BR-INV-003 to BR-INV-005, BR-INV-009, BR-INV-010, BR-INV-014, BR-NOT-001, BR-NOT-008, BR-ORD-001, BR-ORD-002, BR-ORD-007, BR-PAY-004, BR-PAY-005, BR-PAY-007, BR-SAL-001, BR-SAL-005 to BR-SAL-008, BR-SAL-011, BR-SAL-013, BR-SEC-003 |
| Business rules | RULE-CART-007, RULE-CHK-008, RULE-CHK-011, RULE-CHK-013 to RULE-CHK-015, RULE-CUR-007, RULE-CUR-011, RULE-CUS-007, RULE-DAT-001, RULE-INV-002, RULE-LOC-007, RULE-NOT-001, RULE-NOT-006, RULE-NOT-007, RULE-NOT-009, RULE-NOT-012, RULE-ORD-001, RULE-ORD-002, RULE-ORD-004 to RULE-ORD-007, RULE-PAY-005, RULE-PAY-009, RULE-PRI-002, RULE-PRI-005, RULE-PRI-007, RULE-PRI-008, RULE-PRI-014, RULE-RSV-001 to RULE-RSV-005, RULE-SKU-012, RULE-SUP-006 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-NOT-010); payment-dependent through FR-ORD-002 |
| Unresolved dependencies | UBD-10, UBD-11, UBD-15, UBD-20, UBD-25, UBD-29, UBD-34, UBD-47, UBD-56, UBD-61, TGT-01, TGT-02, TGT-03, TGT-04, TGT-05, TGT-06, TGT-07 |
| Critical operation | OP-01, OP-02 |
| Acceptance criteria | AC-INV-001, AC-INV-002, AC-INV-003, AC-ORD-001, AC-ORD-002, AC-ORD-003, AC-NOT-001, AC-NOT-002, AC-NOT-003, AC-ACC-006, AC-PER-002, AC-PER-005, AC-AVL-002, AC-AVL-003 |

**Main success scenario**

1. Customer submits the order once.
2. System revalidates prices, availability, fulfillment method, and service area against current data.
3. System reserves each line from available online stock.
4. System creates the order with a unique reference, snapshots of lines, prices, rates, contact details, and address.
5. System confirms the order to the customer and sends the confirmation notification.
6. Available online stock decreases by the reserved quantity.

**Alternative flows**

- A1 Price changed since the cart: customer is shown the new total and must confirm again before placement.
- A2 Online payment selected: order remains Placed with its reservation until payment is verified or expires (deferred, UBD-11; 15-minute period conditional, SEL-08).

**Exception flows**

- E1 Insufficient stock for any line: no order and no reservation is created; customer is told which line and the quantity available.
- E2 Concurrent purchase of limited stock (WP-C): each placement succeeds completely or fails completely; successful reservations never exceed available stock; failed placements leave nothing behind.
- E3 Repeated submission (double tap, retry, two tabs): one order results; later submissions return the existing order.
- E4 Application stops during placement: after restart the order exists completely or not at all; the customer can find out which (FR-CHK-019).
- E5 Notification provider down: order is placed; the notification is kept for retry (UC-ADM-003 shows failures).

### UC-CHK-004 Select Home Delivery

| Field | Detail |
|---|---|
| Primary actor | Registered or guest customer |
| Supporting actors | — |
| Objective | Choose delivery to an address inside the service area. |
| Trigger | The customer chooses home delivery at checkout. |
| Preconditions | Delivery is offered (FR-DLV-001). |
| Postconditions | A delivery address inside the service area and the delivery charge, once defined, are part of the checkout. |
| Authorization | Registered customer, Guest customer |
| Functional requirements | FR-CHK-008, FR-CHK-009, FR-CHK-011, FR-CHK-014 |
| Non-functional requirements | NFR-CFG-002 |
| SRS requirements | SRS-SAL-012, SRS-SAL-013, SRS-SAL-015, SRS-SAL-020 |
| Business requirements | BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-001, BR-FUL-015, BR-SAL-008, BR-SAL-009 |
| Business rules | RULE-CHK-003, RULE-CHK-004, RULE-CHK-006, RULE-CHK-010, RULE-DLV-002, RULE-DLV-015, RULE-PRI-012, RULE-PUP-012 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CHK-014) |
| Unresolved dependencies | UBD-13, UBD-14, UBD-27, UBD-33, UBD-63 |
| Critical operation | — |
| Acceptance criteria | AC-CHK-005, AC-CHK-006 |

**Main success scenario**

1. Customer enters or selects an address.
2. System checks it against the configured service area (Phnom Penh initially).
3. System shows the estimated delivery time, described as an estimate, and the delivery charge.

**Exception flows**

- E1 Address outside the service area: delivery refused; pickup offered.
- E2 Delivery pricing not configured: delivery orders cannot be confirmed with an assumed charge (FR-CHK-014).

### UC-CHK-005 Select Store Pickup

| Field | Detail |
|---|---|
| Primary actor | Registered or guest customer |
| Supporting actors | — |
| Objective | Choose to collect the order at the store. |
| Trigger | The customer chooses store pickup at checkout. |
| Preconditions | Pickup is offered. |
| Postconditions | The pickup location and estimated readiness time are part of the checkout. |
| Authorization | Registered customer, Guest customer, PG-SET |
| Functional requirements | FR-CHK-008, FR-CHK-010, FR-CHK-011, FR-PUP-002 |
| Non-functional requirements | — |
| SRS requirements | SRS-FUL-018, SRS-SAL-012, SRS-SAL-014, SRS-SAL-015 |
| Business requirements | BR-FUL-002, BR-FUL-015, BR-NOT-005, BR-SAL-009 |
| Business rules | RULE-CHK-005, RULE-CHK-006, RULE-DLV-015, RULE-PUP-002, RULE-PUP-005, RULE-PUP-012 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CHK-010, FR-PUP-002) |
| Unresolved dependencies | UBD-25, UBD-32, UBD-33, UBD-63 |
| Critical operation | — |
| Acceptance criteria | AC-CHK-007, AC-PUP-001 |

**Main success scenario**

1. System shows the pickup location, opening hours, and estimated readiness time.
2. Customer confirms pickup.

### UC-ORD-001 Track an Order as a Registered Customer

| Field | Detail |
|---|---|
| Primary actor | Registered customer |
| Supporting actors | — |
| Objective | See current order, payment, and fulfillment status. |
| Trigger | The customer opens order history. |
| Preconditions | The customer is signed in. |
| Postconditions | The customer has seen their own orders only. |
| Authorization | Account holder, verified guest |
| Functional requirements | FR-ACC-007, FR-STO-006, FR-ORD-006, FR-NOT-007 |
| Non-functional requirements | NFR-SEC-015, NFR-USA-007 |
| SRS requirements | SRS-CUS-008, SRS-FUL-009, SRS-FUL-031, SRS-NOT-007, SRS-ORD-010, SRS-ORD-012, SRS-SEC-014 |
| Business requirements | BR-CAT-011, BR-CUS-004, BR-FUL-006, BR-FUL-008, BR-NOT-009, BR-ORD-004, BR-PAY-006, BR-SEC-010 |
| Business rules | RULE-CUS-008, RULE-DLV-007, RULE-GST-004, RULE-NOT-010, RULE-ORD-009, RULE-PUP-004, RULE-PUP-009, RULE-REF-008 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-NOT-007); payment-dependent through FR-ORD-006 |
| Unresolved dependencies | UBD-11, UBD-12, UBD-25 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-009, AC-ORD-004, AC-ORD-006, AC-ORD-007, AC-NOT-004, AC-LOC-005 |

**Main success scenario**

1. System lists the customer's orders.
2. Customer opens one; system shows separate order, payment, and fulfillment states and the pickup code when ready.

**Exception flows**

- E1 Request for another customer's order: refused (object-level authorization).

### UC-ORD-002 Access a Guest Order Securely (critical)

| Field | Detail |
|---|---|
| Primary actor | Guest customer |
| Supporting actors | Notification service (UBD-25) |
| Objective | Let a guest view and act on their own order without an account. |
| Trigger | The guest asks to view an order. |
| Preconditions | A guest order exists. |
| Postconditions | The verified guest sees that order only, for a limited time; nothing is disclosed to anyone else. |
| Authorization | Verified guest, Public |
| Functional requirements | FR-ACC-009, FR-ACC-010, FR-ACC-011, FR-ACC-012 |
| Non-functional requirements | NFR-SEC-004, NFR-SEC-033, NFR-OBS-005 |
| SRS requirements | SRS-CUS-010 to SRS-CUS-013, SRS-INT-003, SRS-SEC-014 |
| Business requirements | BR-CUS-001, BR-CUS-002, BR-CUS-008, BR-SEC-006, BR-SEC-010 |
| Business rules | RULE-CUS-005, RULE-CUS-008, RULE-GST-003 to RULE-GST-006, RULE-GST-008, RULE-GST-010 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-ACC-011, FR-ACC-012) |
| Unresolved dependencies | UBD-25, UBD-48, UBD-58, TGT-18 |
| Critical operation | OP-10 |
| Acceptance criteria | AC-SEC-014, AC-SEC-015, AC-SEC-016 |

**Main success scenario**

1. Guest enters the order reference and the contact detail used for the order.
2. System sends a single-use, time-limited challenge to that recorded contact detail, with the same response whether or not the order exists.
3. Guest enters the challenge.
4. System grants access to that order only for the verified period.

**Alternative flows**

- A1 Guest requests cancellation or return from the verified view (UC-ORD-003, UC-ORD-004).

**Exception flows**

- E1 Reference and contact detail do not match: same response as a match; nothing sent; nothing disclosed.
- E2 Wrong, expired, or reused challenge: refused; attempts counted (TGT-18).
- E3 Attempt or challenge limit reached: further attempts refused for the period; security event recorded.
- E4 Verified period ends: access ends.

### UC-ORD-003 Request Cancellation

| Field | Detail |
|---|---|
| Primary actor | Registered customer or verified guest |
| Supporting actors | Order Manager |
| Objective | Ask the business to cancel an order before handover. |
| Trigger | The customer asks to cancel. |
| Preconditions | The order has not been dispatched or collected. |
| Postconditions | A request is recorded for staff review; the order and its reservations are unchanged until a decision (UC-CAN-001). |
| Authorization | Account holder, verified guest |
| Functional requirements | FR-RET-001, FR-RET-002, FR-RET-003 |
| Non-functional requirements | NFR-SEC-015 |
| SRS requirements | SRS-CUS-012, SRS-ORD-020 to SRS-ORD-022 |
| Business requirements | BR-CUS-004, BR-CUS-008, BR-ORD-004, BR-ORD-005, BR-ORD-011, BR-SEC-010 |
| Business rules | RULE-CAN-002, RULE-CAN-006, RULE-CAN-007, RULE-CAN-011, RULE-GST-003, RULE-GST-008 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-RET-001) |
| Unresolved dependencies | UBD-19, UBD-20 |
| Critical operation | OP-03 |
| Acceptance criteria | AC-CAN-002, AC-CAN-003 |

**Main success scenario**

1. Customer selects the order and gives a reason.
2. System records the request and tells the customer it awaits review.

**Exception flows**

- E1 Order already dispatched or collected: refused and directed to the return route (UC-ORD-004).

### UC-ORD-004 Request a Return

| Field | Detail |
|---|---|
| Primary actor | Registered customer or verified guest |
| Supporting actors | Customer Support Representative |
| Objective | Ask to return goods received. |
| Trigger | The customer asks to return items. |
| Preconditions | Goods were delivered or collected. |
| Postconditions | A return request is recorded for staff decision (UC-RET-001). |
| Authorization | Account holder, verified guest, PG-SUP |
| Functional requirements | FR-RET-007 |
| Non-functional requirements | — |
| SRS requirements | SRS-RET-001, SRS-RET-002 |
| Business requirements | BR-RET-001 |
| Business rules | RULE-RET-001, RULE-RET-004 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-RET-007) |
| Unresolved dependencies | UBD-20 |
| Critical operation | — |
| Acceptance criteria | AC-RET-001 |

**Main success scenario**

1. Customer selects items and gives a reason.
2. System records the request; staff may also record it on the customer's behalf.

**Exception flows**

- E1 Eligibility rules not yet decided: the request is recorded and decided by staff (UBD-20).

### UC-SPT-001 Contact Customer Support

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | Customer Support Representative |
| Objective | Ask a question or report a problem. |
| Trigger | The customer opens the contact page. |
| Preconditions | — |
| Postconditions | An inquiry is recorded and visible to support staff. |
| Authorization | Public, PG-SET |
| Functional requirements | FR-SPT-001, FR-SPT-002 |
| Non-functional requirements | NFR-SEC-023, NFR-PRV-001 |
| SRS requirements | SRS-CUS-017, SRS-CUS-018 |
| Business requirements | BR-CUS-003, BR-CUS-005, BR-CUS-008, BR-CUS-009, BR-SEC-010 |
| Business rules | RULE-CUS-013 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-SPT-001, FR-SPT-002) |
| Unresolved dependencies | UBD-25, UBD-29 |
| Critical operation | — |
| Acceptance criteria | AC-SPT-001, AC-SPT-003 |

**Main success scenario**

1. System shows the contact channels.
2. Customer submits the contact form with an optional order reference.
3. System confirms receipt in the customer's language.

**Exception flows**

- E1 Excessive submissions: rate-limited (NFR-SEC-023).

### UC-LOC-001 Switch Storefront Language

| Field | Detail |
|---|---|
| Primary actor | Customer (any visitor) |
| Supporting actors | — |
| Objective | Use the storefront in Khmer or English. |
| Trigger | The customer selects a language. |
| Preconditions | — |
| Postconditions | Pages, messages, and later notifications use the selected language; the choice persists. |
| Authorization | Public |
| Functional requirements | FR-LOC-001, FR-LOC-002, FR-LOC-003, FR-LOC-004, FR-LOC-005 |
| Non-functional requirements | NFR-LOC-001, NFR-LOC-004, NFR-ACC-009 |
| SRS requirements | SRS-LOC-001 to SRS-LOC-007, SRS-NFR-042 |
| Business requirements | BR-CUS-007, BR-CUS-015, BR-LOC-001 to BR-LOC-004, BR-LOC-006, BR-LOC-008 |
| Business rules | RULE-LOC-001 to RULE-LOC-003, RULE-LOC-005, RULE-LOC-006, RULE-LOC-008 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-LOC-004) |
| Unresolved dependencies | UBD-25, UBD-50, UBD-54 |
| Critical operation | — |
| Acceptance criteria | AC-LOC-001, AC-LOC-002, AC-LOC-003, AC-LOC-004 |

**Main success scenario**

1. First visit shows Khmer by default.
2. Customer switches language; the current page reloads in that language at the same place.
3. The choice is kept across pages, checkout, and later visits, and stored with orders.

**Alternative flows**

- A1 Content missing in the chosen language: indicated, never silently substituted without notice (FR-LOC-004).

---

## 5. Administrative Use Cases

### UC-STA-001 Staff Sign-In and Session

| Field | Detail |
|---|---|
| Primary actor | Any staff member |
| Supporting actors | — |
| Objective | Give each staff member individual, time-limited access to the dashboard. |
| Trigger | Staff member opens the Administration Dashboard. |
| Preconditions | The staff account is active. |
| Postconditions | The staff member works under their own account until sign-out or expiry. |
| Authorization | Staff account |
| Functional requirements | FR-STA-001, FR-ADM-001 |
| Non-functional requirements | NFR-SEC-005, NFR-SEC-008, NFR-SEC-011, NFR-SEC-012 |
| SRS requirements | SRS-ADM-001, SRS-SEC-001, SRS-SEC-015 |
| Business requirements | BR-ADM-001, BR-ADM-008, BR-CUS-008, BR-SEC-001, BR-SEC-003, BR-SEC-005, BR-SEC-006, BR-SEC-010 |
| Business rules | RULE-AUT-001, RULE-AUT-002 |
| Release and maturity | Release 1; Derived |
| Unresolved dependencies | UBD-27, UBD-48, UBD-52, TGT-16, TGT-17 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-007, AC-SEC-017, AC-LOC-006 |

**Main success scenario**

1. Staff member signs in with their own credentials.
2. System starts a staff session and shows only permitted functions.

**Alternative flows**

- A1 Second factor, if adopted (NFR-SEC-008).

**Exception flows**

- E1 Inactivity beyond the staff limit (TGT-16): session ended.
- E2 Repeated failures: temporary block and security event (TGT-17).
- E3 Deactivated account: refused from the next request.

### UC-STA-002 Manage Staff Accounts

| Field | Detail |
|---|---|
| Primary actor | Administrator |
| Supporting actors | Business Owner |
| Objective | Create, deactivate, and maintain staff accounts. |
| Trigger | A staff member joins, changes, or leaves. |
| Preconditions | Administrator holds PG-STF. |
| Postconditions | Account state is updated and recorded in the audit record. |
| Authorization | PG-STF |
| Functional requirements | FR-STA-002, FR-STA-010 |
| Non-functional requirements | NFR-SEC-007, NFR-SEC-012 |
| SRS requirements | SRS-SEC-002, SRS-SEC-016, SRS-SEC-017, SRS-SEC-019, SRS-SEC-020 |
| Business requirements | BR-ADM-008, BR-INV-013, BR-SEC-003, BR-SEC-006, BR-SEC-007, BR-SEC-010 |
| Business rules | RULE-AUD-001, RULE-AUD-002, RULE-AUD-005, RULE-AUD-009, RULE-AUT-003, RULE-AUT-004, RULE-INV-018 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-STA-010) |
| Unresolved dependencies | UBD-27, UBD-43 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-012 |

**Main success scenario**

1. Administrator creates or deactivates an individual staff account.
2. System records the change; deactivation takes effect from the next request.

**Exception flows**

- E1 Shared account requested: not supported.

### UC-STA-003 Assign Roles and Permissions

| Field | Detail |
|---|---|
| Primary actor | Administrator |
| Supporting actors | Business Owner (approver) |
| Objective | Give staff exactly the access their duties need. |
| Trigger | Staff duties change. |
| Preconditions | Requester holds PG-STF; approver holds PG-ACC. |
| Postconditions | Roles take effect only after independent approval; the change is audited. |
| Authorization | PG-STF to request, PG-ACC to approve, PG-STF, PG-STF with PG-ACC approval |
| Functional requirements | FR-STA-003, FR-STA-004, FR-STA-005, FR-STA-006 |
| Non-functional requirements | NFR-SEC-013, NFR-SEC-014, NFR-SEC-016 |
| SRS requirements | SRS-NFR-004, SRS-SEC-003 to SRS-SEC-006, SRS-SEC-010, SRS-SEC-011 |
| Business requirements | BR-ADM-008, BR-SAL-005, BR-SEC-001, BR-SEC-002, BR-SEC-005, BR-SEC-008, BR-SEC-009 |
| Business rules | RULE-AUT-001, RULE-AUT-003, RULE-AUT-005, RULE-AUT-006, RULE-AUT-008, RULE-AUT-011, RULE-AUT-012, RULE-FIN-008, RULE-PAY-003, RULE-PRI-002, RULE-PUP-011, RULE-REF-003 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-STA-003, FR-STA-005) |
| Unresolved dependencies | UBD-27, UBD-43, UBD-44, UBD-46, UBD-47 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-008, AC-SEC-011 |

**Main success scenario**

1. Administrator requests a role assignment.
2. A different authorized person approves it.
3. System applies the role from the next request.

**Alternative flows**

- A1 One person receives several roles: allowed, but separation still applies per operation (UC-STA-004).

**Exception flows**

- E1 Requester approves own request, or grants own access: refused.
- E2 Operation with no permission rule: refused (deny by default).

### UC-STA-004 Approve and Execute a Sensitive Operation (critical)

| Field | Detail |
|---|---|
| Primary actor | Requesting staff member |
| Supporting actors | Approver; executor; Business Owner (oversight) |
| Objective | Ensure stock adjustments, allocation transfers, opening stock, refunds, price changes, and access changes need independent approval. |
| Trigger | A sensitive operation is requested. |
| Preconditions | The operation is configured as sensitive (FR-STA-005). |
| Postconditions | The operation is executed by someone other than the approver, after approval by someone other than the requester, with all three recorded; or it is refused. |
| Authorization | As configured for the operation, Business Owner only, Any authorized staff member |
| Functional requirements | FR-STA-007, FR-STA-008, FR-STA-011, FR-STA-010 |
| Non-functional requirements | NFR-SEC-017, NFR-OBS-009 |
| SRS requirements | SRS-SEC-007 to SRS-SEC-009, SRS-SEC-016 to SRS-SEC-020 |
| Business requirements | BR-INV-013, BR-SEC-002, BR-SEC-005 to BR-SEC-007 |
| Business rules | RULE-AUD-001 to RULE-AUD-005, RULE-AUD-009, RULE-AUT-005 to RULE-AUT-007, RULE-AUT-015, RULE-INV-018, RULE-REF-002 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-STA-011, FR-STA-010) |
| Unresolved dependencies | UBD-27, UBD-43, UBD-44, UBD-45 |
| Critical operation | OP-09 |
| Acceptance criteria | AC-SEC-010, AC-SEC-013, AC-AUD-003 |

**Main success scenario**

1. Requester records the operation with a reason.
2. A different person with approval authority reviews and approves it.
3. A third person, or the requester, executes it; never the approver.
4. System records requester, approver, executor, times, and reasons.

**Alternative flows**

- A1 Rejection: approver rejects with a reason; nothing changes.
- A2 Oversight arrangement configured by the Business Owner: the operation proceeds without full separation and is reported for review (FR-STA-008).

**Exception flows**

- E1 Requester tries to approve: refused, whatever roles the person holds.
- E2 Approver tries to execute: refused.
- E3 Approval and execution attempted twice or concurrently: one execution only.
- E4 No emergency bypass exists unless the business explicitly authorizes one.

### UC-CAT-001 Manage Categories and Products

| Field | Detail |
|---|---|
| Primary actor | Catalog administrator (authority per UBD-50) |
| Supporting actors | — |
| Objective | Maintain the catalog structure and product records. |
| Trigger | Products or categories change. |
| Preconditions | Staff member holds PG-CAT. |
| Postconditions | Products are created, changed, published, or archived; nothing is deleted. |
| Authorization | PG-CAT |
| Functional requirements | FR-CAT-001, FR-CAT-002, FR-CAT-003, FR-CAT-006, FR-CAT-007, FR-CAT-009 |
| Non-functional requirements | NFR-SEC-019 |
| SRS requirements | SRS-ADM-002, SRS-CAT-010 to SRS-CAT-012, SRS-CAT-017 to SRS-CAT-020, SRS-CAT-022 |
| Business requirements | BR-ADM-002, BR-CAT-001, BR-CAT-002, BR-CAT-007, BR-CAT-008, BR-ORD-006, BR-SAL-005, BR-SEC-003 |
| Business rules | RULE-CAT-001 to RULE-CAT-003, RULE-CAT-005, RULE-CAT-007 to RULE-CAT-010, RULE-LOC-004, RULE-PRI-004, RULE-SKU-011 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-CAT-007) |
| Unresolved dependencies | UBD-27, UBD-31, UBD-41, UBD-50 |
| Critical operation | — |
| Acceptance criteria | AC-CAT-002, AC-CAT-003 |

**Main success scenario**

1. Staff member maintains categories.
2. Staff member creates or edits a product.
3. System checks minimum information before publication.
4. Staff member publishes or archives the product.

**Exception flows**

- E1 Publication without minimum information: refused (UBD-41).
- E2 Deletion of a product with history: archived instead.

### UC-CAT-002 Manage Variants, SKUs, and Prices

| Field | Detail |
|---|---|
| Primary actor | Catalog administrator |
| Supporting actors | Approver for price changes |
| Objective | Give every sellable variant one unique SKU and a price. |
| Trigger | A product needs variants or a price change. |
| Preconditions | Staff member holds PG-CAT; prices need PG-PRC. |
| Postconditions | Each variant has one unique SKU; price changes are audited. |
| Authorization | PG-CAT, audited, PG-PRC |
| Functional requirements | FR-CAT-004, FR-CAT-005, FR-CAT-010, FR-CAT-011 |
| Non-functional requirements | NFR-INT-012 |
| SRS requirements | SRS-CAT-007, SRS-CAT-009, SRS-CAT-013 to SRS-CAT-015, SRS-CAT-021, SRS-CUR-001 to SRS-CUR-003 |
| Business requirements | BR-ADM-002, BR-CAT-003 to BR-CAT-005, BR-CAT-011, BR-CUR-001, BR-CUR-008, BR-INV-003, BR-INV-006, BR-ORD-002, BR-ORD-007, BR-PAY-005, BR-PAY-011, BR-SAL-005, BR-SAL-006, BR-SEC-005, BR-SEC-007 |
| Business rules | RULE-CART-002, RULE-CAT-004, RULE-CAT-011, RULE-CAT-012, RULE-DAT-001, RULE-INV-003, RULE-PRI-001, RULE-PRI-003 to RULE-PRI-005, RULE-SKU-001 to RULE-SKU-007, RULE-SKU-009, RULE-SKU-010, RULE-SKU-012 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-CAT-005); payment-dependent through FR-CAT-011 |
| Unresolved dependencies | UBD-06, UBD-27, UBD-31 |
| Critical operation | — |
| Acceptance criteria | AC-CAT-001, AC-CAT-004 |

**Main success scenario**

1. Staff member defines variant options.
2. System requires a unique SKU per sellable variant.
3. Price changes are recorded with who and when.

**Exception flows**

- E1 Duplicate SKU: refused.
- E2 SKU correction after sales: controlled and audited (FR-CAT-005).

### UC-CAT-003 Maintain Bilingual Catalog Content and Images

| Field | Detail |
|---|---|
| Primary actor | Catalog administrator |
| Supporting actors | — |
| Objective | Publish correct Khmer and English content with images. |
| Trigger | Content is created or changed. |
| Preconditions | Staff member holds PG-CAT. |
| Postconditions | Content exists in both languages; images are stored in served sizes. |
| Authorization | PG-CAT |
| Functional requirements | FR-LOC-006, FR-CAT-008, FR-LOC-010 |
| Non-functional requirements | NFR-LOC-003, NFR-SEC-021, NFR-ACC-005 |
| SRS requirements | SRS-CAT-016, SRS-INT-004, SRS-LOC-008, SRS-LOC-009, SRS-NFR-035 |
| Business requirements | BR-ADM-002, BR-CAT-006, BR-CAT-008, BR-CUS-015, BR-LOC-004, BR-LOC-006, BR-SAL-005, BR-SEC-003 |
| Business rules | RULE-CAT-006, RULE-LOC-003, RULE-LOC-004, RULE-LOC-012, RULE-LOC-013 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-CAT-008, FR-LOC-010) |
| Unresolved dependencies | UBD-41, UBD-50, TGT-29 |
| Critical operation | — |
| Acceptance criteria | AC-SEC-020, AC-CAT-005 |

**Main success scenario**

1. Staff member enters Khmer and English names, descriptions, and image text alternatives.
2. Staff member uploads images; system validates type and size.

**Exception flows**

- E1 Oversized or invalid upload: refused (TGT-29).
- E2 One language missing: shown as incomplete before publication.

### UC-INV-001 Receive Goods into Stock

| Field | Detail |
|---|---|
| Primary actor | Inventory staff |
| Supporting actors | — |
| Objective | Record goods received with a traceable record. |
| Trigger | Goods arrive. |
| Preconditions | Staff member holds PG-INV. |
| Postconditions | Sellable stock increases once by the verified quantity; the receipt is recorded. |
| Authorization | PG-INV |
| Functional requirements | FR-SUP-001, FR-SUP-002, FR-SUP-003, FR-SUP-004, FR-SUP-005 |
| Non-functional requirements | NFR-INT-008, NFR-REL-002 |
| SRS requirements | SRS-SUP-001 to SRS-SUP-005 |
| Business requirements | BR-INV-006 to BR-INV-008, BR-INV-013, BR-PAY-007, BR-SAL-011, BR-SEC-009, BR-SUP-002, BR-SUP-003 |
| Business rules | RULE-INV-011, RULE-SUP-001 to RULE-SUP-006 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-SUP-003, FR-SUP-004) |
| Unresolved dependencies | UBD-45 |
| Critical operation | — |
| Acceptance criteria | AC-RCV-001, AC-RCV-002, AC-RCV-003 |

**Main success scenario**

1. Staff member records the source and the counted quantity per SKU.
2. System records the receipt and one movement per line.

**Exception flows**

- E1 Counted quantity differs from the expected: recorded as a receiving discrepancy.
- E2 Receipt submitted twice: takes effect once.

### UC-INV-002 Allocate and Transfer Online Inventory

| Field | Detail |
|---|---|
| Primary actor | Inventory Manager |
| Supporting actors | Approver |
| Objective | Move stock between the retail and online allocations under control. |
| Trigger | The online allocation needs changing. |
| Preconditions | Requester holds PG-TRF. |
| Postconditions | The online allocation changes by an approved, recorded transfer; store sales never change online quantities. |
| Authorization | PG-TRF, PG-MIG |
| Functional requirements | FR-INV-001, FR-INV-002, FR-INV-007, FR-INV-008, FR-MIG-005 |
| Non-functional requirements | NFR-INT-001, NFR-SCL-005 |
| SRS requirements | SRS-INV-001 to SRS-INV-008, SRS-MIG-006, SRS-NFR-019 |
| Business requirements | BR-INV-001, BR-INV-003, BR-INV-005, BR-INV-009, BR-INV-010, BR-INV-014, BR-INV-016, BR-MIG-006, BR-SEC-005 |
| Business rules | RULE-AUT-005, RULE-INV-001, RULE-INV-003 to RULE-INV-006, RULE-INV-012, RULE-INV-013, RULE-INV-021, RULE-INV-023 to RULE-INV-025 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-INV-008, FR-MIG-005) |
| Unresolved dependencies | UBD-20, UBD-27, UBD-32, UBD-47, UBD-61 |
| Critical operation | OP-08 |
| Acceptance criteria | AC-INV-005, AC-INV-006 |

**Main success scenario**

1. Inventory Manager requests a transfer with a reason.
2. An authorized approver approves it (sensitive operation, UC-STA-004).
3. System records the movement and the new quantities.

**Exception flows**

- E1 Transfer out of the online allocation below reserved stock: refused.
- E2 Concurrent transfer and placement: NFR-INT-001 holds.

### UC-INV-003 Adjust Stock

| Field | Detail |
|---|---|
| Primary actor | Inventory staff |
| Supporting actors | Approver; executor |
| Objective | Correct stock for damage, loss, or count differences with a reason. |
| Trigger | A correction is needed. |
| Preconditions | Requester holds PG-ADJ. |
| Postconditions | An approved adjustment changes stock by one recorded movement; damaged stock is not sellable. |
| Authorization | PG-ADJ, PG-INV |
| Functional requirements | FR-INV-009, FR-INV-010, FR-INV-011, FR-INV-013 |
| Non-functional requirements | NFR-INT-005, NFR-INT-008, NFR-SEC-017 |
| SRS requirements | SRS-INV-005, SRS-INV-012, SRS-INV-015 to SRS-INV-017 |
| Business requirements | BR-INV-004 to BR-INV-006, BR-INV-008, BR-INV-009, BR-INV-013, BR-SEC-002, BR-SEC-005, BR-SEC-009 |
| Business rules | RULE-AUD-003, RULE-AUT-006, RULE-INV-004, RULE-INV-005, RULE-INV-012, RULE-INV-015 to RULE-INV-017, RULE-ORD-015 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-INV-010) |
| Unresolved dependencies | UBD-27, UBD-43, UBD-44, UBD-45 |
| Critical operation | — |
| Acceptance criteria | AC-INV-007, AC-INV-008, AC-INV-013, AC-INV-014 |

**Main success scenario**

1. Staff member requests an adjustment with quantity and reason.
2. A different person approves it.
3. It is executed and recorded.

**Exception flows**

- E1 Reduction would leave sellable below reserved: not applied; affected orders recorded as exceptions (FR-INV-011).
- E2 Self-approval: refused.

### UC-INV-004 Reconcile a Physical Count

| Field | Detail |
|---|---|
| Primary actor | Inventory Manager |
| Supporting actors | — |
| Objective | Compare recorded stock with the shelf. |
| Trigger | A periodic or exceptional count is made. |
| Preconditions | Staff member holds PG-INV. |
| Postconditions | The count and difference are recorded; quantities are unchanged until an adjustment. |
| Authorization | PG-INV, correction via PG-ADJ |
| Functional requirements | FR-INV-004, FR-INV-005, FR-INV-012 |
| Non-functional requirements | NFR-INT-007 |
| SRS requirements | SRS-ADM-003, SRS-INV-011, SRS-INV-018, SRS-INV-020 |
| Business requirements | BR-ADM-003, BR-INV-002, BR-INV-003, BR-INV-006, BR-INV-012, BR-INV-013 |
| Business rules | RULE-INV-006, RULE-INV-008, RULE-INV-015, RULE-INV-019, RULE-INV-023 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-INV-012) |
| Unresolved dependencies | UBD-45, UBD-61 |
| Critical operation | — |
| Acceptance criteria | AC-INV-011 |

**Main success scenario**

1. Staff member records the counted quantity per SKU.
2. System shows the difference from the record.

**Alternative flows**

- A1 No difference: count recorded as matching.

**Exception flows**

- E1 Difference found: continue with UC-INV-005.

### UC-INV-005 Resolve an Inventory Discrepancy (critical)

| Field | Detail |
|---|---|
| Primary actor | Inventory Manager |
| Supporting actors | Order Manager; approver; Business Owner |
| Objective | Handle physical stock below reservations without hiding it or choosing customers automatically. |
| Trigger | A count shows physical stock below recorded stock. |
| Preconditions | A count has been recorded (UC-INV-004). |
| Postconditions | Reservations remain intact until staff decide each affected order; the adjustment is applied only when it no longer breaks reservations; every step is audited. |
| Authorization | PG-INV, correction via PG-ADJ, PG-ADJ, PG-ORD, PG-CAN |
| Functional requirements | FR-INV-012, FR-INV-024, FR-INV-009, FR-INV-011, FR-ORD-011, FR-RET-004, FR-INV-010 |
| Non-functional requirements | NFR-INT-009, NFR-INT-010, NFR-INT-001, NFR-OBS-009 |
| SRS requirements | SRS-INV-005, SRS-INV-015 to SRS-INV-018, SRS-ORD-018, SRS-ORD-023 |
| Business requirements | BR-INV-003, BR-INV-005, BR-INV-008 to BR-INV-010, BR-INV-012 to BR-INV-014, BR-ORD-005, BR-ORD-010, BR-SEC-002, BR-SEC-006, BR-SEC-007, BR-SEC-009 |
| Business rules | RULE-AUD-003, RULE-AUT-006, RULE-CAN-001, RULE-CAN-002, RULE-CAN-008, RULE-INV-004, RULE-INV-005, RULE-INV-015 to RULE-INV-017, RULE-INV-019, RULE-ORD-015 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-INV-012, FR-INV-024, FR-ORD-011) |
| Unresolved dependencies | UBD-19, UBD-20, UBD-27, UBD-45, UBD-47, UBD-61 |
| Critical operation | — |
| Acceptance criteria | AC-INV-009, AC-INV-010, AC-ORD-009 |

**Main success scenario**

1. System shows that physical stock (10) is short of reserved stock (15) for a SKU recorded as 20 sellable.
2. Inventory Manager places the SKU on sales hold (proposed control, FR-INV-024).
3. Inventory Manager requests a reduction of 10.
4. System does not apply it and records every order holding a reservation for the SKU as an order exception.
5. Order Manager decides each order with a reason: fulfill, wait for stock, or cancel.
6. When reserved stock no longer exceeds the reduced quantity, the approved adjustment is executed.
7. The hold is lifted.

**Alternative flows**

- A1 Sales hold not approved by the business: steps run without the hold; the 5 available units remain sellable meanwhile.
- A2 Goods found: count re-recorded; no adjustment needed.

**Exception flows**

- E1 The system never cancels or chooses an order itself.
- E2 Placement concurrent with the hold: no reservation is created once the hold takes effect (NFR-INT-010).

### UC-FUL-001 Prepare an Order

| Field | Detail |
|---|---|
| Primary actor | Fulfillment staff |
| Supporting actors | — |
| Objective | Pick and pack an order for delivery or pickup. |
| Trigger | An order is ready to fulfill. |
| Preconditions | Staff member holds PG-FUL; release conditions met. |
| Postconditions | The order is packed and its fulfillment state updated. |
| Authorization | PG-ORD, PG-FUL |
| Functional requirements | FR-ORD-004, FR-ORD-012, FR-DLV-002, FR-DLV-012, FR-PUP-003 |
| Non-functional requirements | NFR-REL-005 |
| SRS requirements | SRS-ADM-004, SRS-ADM-006, SRS-FUL-003, SRS-FUL-004, SRS-FUL-019, SRS-ORD-008, SRS-ORD-014, SRS-ORD-019 |
| Business requirements | BR-ADM-004, BR-ADM-006, BR-FUL-003, BR-FUL-004, BR-FUL-008, BR-ORD-003, BR-ORD-004, BR-ORD-008, BR-PAY-006 |
| Business rules | RULE-DLV-003 to RULE-DLV-005, RULE-ORD-008, RULE-ORD-014, RULE-ORD-016, RULE-PUP-003, RULE-PUP-009 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-DLV-002) |
| Unresolved dependencies | UBD-11, UBD-12, UBD-47, UBD-56 |
| Critical operation | — |
| Acceptance criteria | AC-ORD-005, AC-ORD-010, AC-DLV-009 |

**Main success scenario**

1. Staff member opens the fulfillment queue.
2. Staff member records picking and packing.

**Exception flows**

- E1 Invalid state transition: refused with the current state.

### UC-FUL-002 Assign a Delivery

| Field | Detail |
|---|---|
| Primary actor | Order Manager |
| Supporting actors | Delivery personnel (own or third party) |
| Objective | Assign a packed delivery order to a delivery party manually. |
| Trigger | A delivery order is packed. |
| Preconditions | Staff member holds PG-FUL. |
| Postconditions | The order is assigned to one named delivery party. |
| Authorization | PG-FUL |
| Functional requirements | FR-DLV-003, FR-DLV-004 |
| Non-functional requirements | — |
| SRS requirements | SRS-FUL-005, SRS-FUL-006 |
| Business requirements | BR-FUL-001, BR-FUL-005 |
| Business rules | RULE-DLV-005, RULE-DLV-014 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-DLV-004) |
| Unresolved dependencies | UBD-12, UBD-19 |
| Critical operation | — |
| Acceptance criteria | AC-DLV-001 |

**Main success scenario**

1. Order Manager selects the order and a delivery party.
2. System records the assignment.

**Alternative flows**

- A1 Reassignment before dispatch: recorded.

### UC-FUL-003 Dispatch a Delivery and Deduct Stock (critical)

| Field | Detail |
|---|---|
| Primary actor | Fulfillment staff |
| Supporting actors | Delivery personnel |
| Objective | Hand goods to the delivery party and deduct stock exactly once. |
| Trigger | The delivery party collects the package. |
| Preconditions | The order is packed and assigned; release conditions met (payment-dependent). |
| Postconditions | The order is Out for delivery; each line is deducted once and its reservation consumed. |
| Authorization | PG-FUL |
| Functional requirements | FR-DLV-005, FR-INV-021, FR-INV-017, FR-DLV-006, FR-NOT-004 |
| Non-functional requirements | NFR-INT-004, NFR-REL-002, NFR-REL-006 |
| SRS requirements | SRS-FUL-007 to SRS-FUL-009, SRS-INV-025, SRS-INV-029, SRS-INV-030, SRS-NOT-004 |
| Business requirements | BR-FUL-005, BR-FUL-006, BR-FUL-010, BR-FUL-012, BR-INV-004, BR-INV-017, BR-NOT-004, BR-ORD-005, BR-ORD-011, BR-PAY-004, BR-PAY-007, BR-SAL-011 |
| Business rules | RULE-DLV-006, RULE-DLV-007, RULE-NOT-005, RULE-PAY-017, RULE-RSV-006, RULE-RSV-011, RULE-RSV-012, RULE-RSV-016 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-DLV-005, FR-INV-021); payment-dependent through FR-DLV-005 |
| Unresolved dependencies | UBD-11, UBD-12, UBD-19, UBD-20, UBD-25 |
| Critical operation | OP-04 |
| Acceptance criteria | AC-DLV-002, AC-DLV-003, AC-DLV-008 |

**Main success scenario**

1. Staff member confirms dispatch.
2. System deducts each line from sellable stock and consumes its reservation.
3. System notifies the customer.

**Exception flows**

- E1 Dispatch confirmed twice or by two staff at once: one deduction only.
- E2 Cancellation decided at the same moment: exactly one succeeds.
- E3 Order not in a dispatchable state: refused.

### UC-FUL-004 Confirm Delivery

| Field | Detail |
|---|---|
| Primary actor | Fulfillment staff |
| Supporting actors | Delivery personnel |
| Objective | Record that the customer received the order. |
| Trigger | The delivery party reports delivery. |
| Preconditions | The order is Out for delivery. |
| Postconditions | The order is Delivered; no further stock change. |
| Authorization | PG-FUL, PG-PAY |
| Functional requirements | FR-DLV-007, FR-DLV-011, FR-ORD-008, FR-NOT-004 |
| Non-functional requirements | NFR-INT-004 |
| SRS requirements | SRS-FUL-010, SRS-FUL-011, SRS-FUL-016, SRS-NOT-004, SRS-ORD-013 |
| Business requirements | BR-FUL-007, BR-FUL-010, BR-FUL-012, BR-INV-017, BR-NOT-004, BR-ORD-009, BR-PAY-002, BR-PAY-012 |
| Business rules | RULE-DLV-008 to RULE-DLV-010, RULE-DLV-014, RULE-NOT-005, RULE-ORD-012, RULE-PAY-014 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-DLV-007, FR-DLV-011) |
| Unresolved dependencies | UBD-12, UBD-19, UBD-25 |
| Critical operation | — |
| Acceptance criteria | AC-DLV-004 |

**Main success scenario**

1. Staff member records delivery confirmation with time and party.
2. System completes the order when its other conditions are met.

**Exception flows**

- E1 Repeated confirmation: no further effect.

### UC-FUL-005 Handle a Failed Delivery and Reschedule (critical)

| Field | Detail |
|---|---|
| Primary actor | Order Manager |
| Supporting actors | Delivery personnel; Inventory staff |
| Objective | Resolve a failed delivery without double deduction or automatic restoration. |
| Trigger | The delivery party reports a failed attempt. |
| Preconditions | The order is Out for delivery; stock already deducted. |
| Postconditions | The delivery is rescheduled with no new deduction, or the order is cancelled by staff decision with returned goods awaiting inspection. |
| Authorization | PG-FUL, PG-INV, PG-CAN, PG-ORD |
| Functional requirements | FR-DLV-008, FR-DLV-009, FR-DLV-010, FR-RET-004, FR-RET-005, FR-ORD-011 |
| Non-functional requirements | NFR-INT-006, NFR-REL-005 |
| SRS requirements | SRS-FUL-012 to SRS-FUL-015, SRS-INV-026, SRS-ORD-018, SRS-ORD-023, SRS-ORD-024 |
| Business requirements | BR-FUL-012, BR-INV-004, BR-INV-010, BR-INV-017, BR-ORD-003 to BR-ORD-005, BR-ORD-010, BR-PAY-006, BR-RET-005 |
| Business rules | RULE-CAN-001 to RULE-CAN-003, RULE-CAN-007, RULE-CAN-008, RULE-CAN-010, RULE-DLV-011 to RULE-DLV-013, RULE-ORD-015, RULE-RSV-007, RULE-RSV-016 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-DLV-009); payment-dependent through FR-DLV-008 |
| Unresolved dependencies | UBD-11, UBD-19, UBD-20, UBD-21, UBD-56 |
| Critical operation | OP-06 |
| Acceptance criteria | AC-DLV-005, AC-DLV-006, AC-DLV-007 |

**Main success scenario**

1. Staff member records the failed attempt with its reason.
2. Order Manager reviews it.
3. Order Manager reschedules; the same goods go out again with no further deduction.

**Alternative flows**

- A1 Order Manager cancels after review: the consumed reservation and deduction stay; returned goods are recorded as returned awaiting inspection (UC-RET-002).

**Exception flows**

- E1 Attempt limit reached (once configured, UBD-19): further rescheduling refused.
- E2 Failed attempt without a reason: refused.
- E3 Customer cancellation request after dispatch: refused; failed delivery resolution is a staff decision.

### UC-FUL-006 Prepare a Pickup Order and Mark It Ready

| Field | Detail |
|---|---|
| Primary actor | Fulfillment staff |
| Supporting actors | Notification service |
| Objective | Make a pickup order ready and give the customer a pickup code. |
| Trigger | A pickup order is packed. |
| Preconditions | Release conditions met. |
| Postconditions | The order is Ready for pickup; the customer has a unique code. |
| Authorization | PG-FUL |
| Functional requirements | FR-PUP-001, FR-PUP-003, FR-PUP-004, FR-PUP-005, FR-NOT-005 |
| Non-functional requirements | NFR-SEC-034 |
| SRS requirements | SRS-FUL-017, SRS-FUL-019 to SRS-FUL-021, SRS-FUL-023, SRS-NOT-005 |
| Business requirements | BR-CUS-008, BR-FUL-002, BR-FUL-008 to BR-FUL-010, BR-NOT-005, BR-SEC-010 |
| Business rules | RULE-PAY-017, RULE-PUP-001 to RULE-PUP-005, RULE-PUP-007, RULE-PUP-013 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-PUP-005); payment-dependent through FR-PUP-004 |
| Unresolved dependencies | UBD-11, UBD-25, UBD-32, UBD-33, UBD-47, TGT-20 |
| Critical operation | — |
| Acceptance criteria | AC-PUP-001, AC-PUP-008 |

**Main success scenario**

1. Staff member marks the order ready.
2. System generates a unique pickup code and notifies the customer.

**Exception flows**

- E1 Notification fails: order stays ready; code visible in the order view; failure shown to staff.

### UC-FUL-007 Verify a Pickup Code and Hand Over (critical)

| Field | Detail |
|---|---|
| Primary actor | Store staff (duties per UBD-47) |
| Supporting actors | Customer |
| Objective | Hand goods only to the holder of a valid code and deduct stock once. |
| Trigger | A customer arrives to collect. |
| Preconditions | The order is Ready for pickup; payment conditions for release are met. |
| Postconditions | The order is Collected; each line deducted once; the code is no longer valid. |
| Authorization | PG-PUP, PG-FUL |
| Functional requirements | FR-PUP-006, FR-PUP-007, FR-PUP-008, FR-INV-021, FR-INV-017 |
| Non-functional requirements | NFR-SEC-034, NFR-INT-004, NFR-REL-006 |
| SRS requirements | SRS-FUL-022, SRS-FUL-024 to SRS-FUL-026, SRS-FUL-031, SRS-INV-025, SRS-INV-029, SRS-INV-030 |
| Business requirements | BR-CUS-008, BR-FUL-005, BR-FUL-008, BR-FUL-010 to BR-FUL-012, BR-INV-004, BR-INV-017, BR-ORD-004, BR-ORD-005, BR-ORD-011, BR-PAY-003, BR-PAY-004, BR-SEC-010 |
| Business rules | RULE-PAY-015, RULE-PUP-004, RULE-PUP-006 to RULE-PUP-009, RULE-RSV-006, RULE-RSV-011, RULE-RSV-012, RULE-RSV-016 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-PUP-007); payment-dependent through FR-PUP-007 |
| Unresolved dependencies | UBD-11, UBD-19, UBD-20, UBD-47, TGT-20 |
| Critical operation | OP-05 |
| Acceptance criteria | AC-PUP-002, AC-PUP-003, AC-PUP-004, AC-PUP-007 |

**Main success scenario**

1. Staff member selects the order and enters the code presented.
2. System verifies the code against that order.
3. Staff member confirms collection.
4. System deducts stock, consumes the reservation, and invalidates the code.

**Alternative flows**

- A1 Pay-at-pickup: payment is recorded before handover (deferred details, FR-PUP-007).

**Exception flows**

- E1 Invalid code: refused; failure counted per order; after the limit the order is flagged for review (TGT-20).
- E2 Collection confirmed twice or concurrently: one collection and one deduction.
- E3 Code reused after collection or cancellation: refused and recorded.
- E4 Cancellation decided at the same moment: exactly one succeeds.

### UC-FUL-008 Review Uncollected Pickup Orders

| Field | Detail |
|---|---|
| Primary actor | Order Manager |
| Supporting actors | Customer Support Representative |
| Objective | Keep sight of waiting pickup orders and resolve them by staff decision. |
| Trigger | Pickup orders wait uncollected. |
| Preconditions | Staff member holds PG-FUL; cancellation needs PG-CAN. |
| Postconditions | Each order is still waiting, reminded, or resolved by a recorded staff decision; reservations are never released automatically. |
| Authorization | PG-FUL, PG-CAN, Per related permission |
| Functional requirements | FR-PUP-009, FR-PUP-010, FR-PUP-011, FR-PUP-012, FR-INV-022, FR-ADM-003 |
| Non-functional requirements | NFR-REL-005 |
| SRS requirements | SRS-ADM-011, SRS-FUL-027 to SRS-FUL-030, SRS-INV-031 |
| Business requirements | BR-FUL-013, BR-NOT-008, BR-ORD-003, BR-ORD-004, BR-PAY-006 |
| Business rules | RULE-NOT-008, RULE-NOT-011, RULE-PUP-010, RULE-RSV-014 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-ADM-003); payment-dependent through FR-PUP-009, FR-PUP-010, FR-PUP-011, FR-PUP-012 |
| Unresolved dependencies | UBD-11, UBD-21, UBD-25, UBD-56 |
| Critical operation | — |
| Acceptance criteria | AC-PUP-005, AC-PUP-006 |

**Main success scenario**

1. Staff member opens the list ordered by waiting time.
2. Staff member sends a reminder; system records it.
3. Order Manager reviews and records a decision.

**Alternative flows**

- A1 Optional configurable waiting level (unset by default) highlights orders and raises an alert.

**Exception flows**

- E1 The system never cancels an uncollected order or releases its reservation on its own.

### UC-CAN-001 Review and Execute a Cancellation (critical)

| Field | Detail |
|---|---|
| Primary actor | Order Manager |
| Supporting actors | Customer |
| Objective | Decide cancellation requests and cancel eligible orders before handover. |
| Trigger | A cancellation request arrives, or staff decide to cancel. |
| Preconditions | Staff member holds PG-CAN. |
| Postconditions | Approved: reservations released once and available stock restored; rejected: order unchanged; customer notified with the reason. |
| Authorization | PG-CAN |
| Functional requirements | FR-RET-004, FR-RET-005, FR-RET-006, FR-INV-018, FR-NOT-003 |
| Non-functional requirements | NFR-REL-006, NFR-INT-005, NFR-REL-002 |
| SRS requirements | SRS-INV-026, SRS-NOT-003, SRS-ORD-023 to SRS-ORD-026 |
| Business requirements | BR-FUL-005, BR-INV-004, BR-NOT-003, BR-NOT-006, BR-ORD-005, BR-ORD-011, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-SAL-011 |
| Business rules | RULE-CAN-001 to RULE-CAN-005, RULE-CAN-008 to RULE-CAN-010, RULE-NOT-004, RULE-RSV-007 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-RET-006); payment-dependent through FR-RET-006 |
| Unresolved dependencies | UBD-11, UBD-19, UBD-20, UBD-21, UBD-25, UBD-40, UBD-44 |
| Critical operation | OP-03 |
| Acceptance criteria | AC-INV-012, AC-CAN-001, AC-CAN-004, AC-CAN-005, AC-CAN-006, AC-NOT-005 |

**Main success scenario**

1. Order Manager opens the request.
2. Order Manager approves with a reason.
3. System releases each reservation once and marks fulfillment Cancelled.
4. System notifies the customer.

**Alternative flows**

- A1 Rejection with a reason: order unchanged; customer notified.
- A2 Paid order: refund follows the deferred refund process (FR-RET-006).

**Exception flows**

- E1 Order dispatched or collected meanwhile: cancellation refused; handover stands.
- E2 Decision without a reason: refused.
- E3 Approval repeated: reservations released once.

### UC-RET-001 Decide a Return Request

| Field | Detail |
|---|---|
| Primary actor | Returns staff |
| Supporting actors | Customer |
| Objective | Approve or reject a return request. |
| Trigger | A return request is recorded. |
| Preconditions | Staff member holds PG-RET. |
| Postconditions | The request is approved or rejected with a reason; approval does not by itself refund or restore stock. |
| Authorization | PG-RET, PG-SUP |
| Functional requirements | FR-RET-008, FR-RET-011, FR-RET-012 |
| Non-functional requirements | — |
| SRS requirements | SRS-RET-003, SRS-RET-004, SRS-RET-007, SRS-RET-008 |
| Business requirements | BR-PAY-008, BR-RET-002, BR-RET-007 |
| Business rules | RULE-REF-014, RULE-RET-002, RULE-RET-003, RULE-RET-007, RULE-RET-008 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-RET-008); payment-dependent through FR-RET-008, FR-RET-011 |
| Unresolved dependencies | UBD-20, UBD-21, UBD-27 |
| Critical operation | — |
| Acceptance criteria | AC-RET-001, AC-RET-004, AC-RET-005 |

**Main success scenario**

1. Staff member reviews the request against the approved eligibility rules.
2. Staff member records the decision and reason.

**Exception flows**

- E1 Eligibility rules not yet configured: decision made by staff and recorded (UBD-20).

### UC-RET-002 Inspect and Classify Returned Goods (critical)

| Field | Detail |
|---|---|
| Primary actor | Inventory staff |
| Supporting actors | Approver for restoration (if configured) |
| Objective | Restore only goods fit for sale, after inspection. |
| Trigger | Returned goods arrive (return or failed delivery). |
| Preconditions | Goods recorded as returned awaiting inspection. |
| Postconditions | Each unit is classified; only sellable units are restored by one movement; others are recorded as damaged or disposed. |
| Authorization | PG-INV |
| Functional requirements | FR-RET-009, FR-RET-010, FR-INV-014, FR-DLV-010 |
| Non-functional requirements | NFR-INT-006, NFR-INT-008 |
| SRS requirements | SRS-FUL-015, SRS-INV-013, SRS-INV-014, SRS-RET-005, SRS-RET-006 |
| Business requirements | BR-FUL-012, BR-INV-006, BR-INV-008, BR-INV-010, BR-INV-013, BR-INV-017, BR-RET-005, BR-RET-006, BR-SEC-009 |
| Business rules | RULE-DLV-013, RULE-INV-013, RULE-INV-014, RULE-RET-005, RULE-RET-006, RULE-RSV-016 |
| Release and maturity | Release 1; Selected (weakest functional requirement: FR-RET-010, FR-DLV-010) |
| Unresolved dependencies | UBD-19, UBD-20, UBD-45 |
| Critical operation | OP-07 |
| Acceptance criteria | AC-RET-002, AC-RET-003 |

**Main success scenario**

1. Staff member records receipt into returned awaiting inspection.
2. Staff member inspects and classifies each unit.
3. System restores sellable units by a recorded movement.

**Exception flows**

- E1 Restoration attempted before inspection: refused.
- E2 Classification recorded twice: one movement only.

### UC-SPT-002 Handle Customer Inquiries

| Field | Detail |
|---|---|
| Primary actor | Customer Support Representative |
| Supporting actors | — |
| Objective | Find, answer, and close customer inquiries. |
| Trigger | An inquiry is received. |
| Preconditions | Staff member holds PG-SUP. |
| Postconditions | The inquiry is answered and its status recorded. |
| Authorization | PG-SUP, PG-ORD, PG-CUS, PG-PAY, PG-FIN |
| Functional requirements | FR-SPT-003, FR-ORD-010, FR-STA-009 |
| Non-functional requirements | NFR-PRV-003 |
| SRS requirements | SRS-CUS-019, SRS-ORD-016, SRS-ORD-017, SRS-SEC-012 |
| Business requirements | BR-ADM-004, BR-ADM-007, BR-CUS-009, BR-ORD-006, BR-SEC-003, BR-SEC-004 |
| Business rules | RULE-AUT-010, RULE-CUS-013, RULE-ORD-013 |
| Release and maturity | Release 1; Established |
| Unresolved dependencies | UBD-27, UBD-29 |
| Critical operation | — |
| Acceptance criteria | AC-PRV-001, AC-ORD-008, AC-SPT-002, AC-PER-003 |

**Main success scenario**

1. Representative opens the inquiry and any linked order.
2. Representative records the reply and status.

### UC-ADM-001 Use Operational Reports

| Field | Detail |
|---|---|
| Primary actor | Business Owner or manager |
| Supporting actors | — |
| Objective | See operations and performance for a chosen period. |
| Trigger | A report is requested. |
| Preconditions | Staff member holds PG-RPT. |
| Postconditions | The report is shown to permitted staff only, without slowing sales. |
| Authorization | PG-RPT, PG-INV |
| Functional requirements | FR-ADM-002, FR-ADM-006, FR-ADM-007, FR-ADM-008, FR-ADM-010, FR-INV-006 |
| Non-functional requirements | NFR-PER-005, NFR-SEC-014 |
| SRS requirements | SRS-ADM-009, SRS-INV-019, SRS-RPT-001 to SRS-RPT-009, SRS-RPT-012 |
| Business requirements | BR-ADM-010, BR-INV-011, BR-INV-016, BR-RPT-001 to BR-RPT-008, BR-SAL-001, BR-SAL-005, BR-SEC-001, BR-SEC-004, BR-SEC-005, BR-SEC-008, BR-SEC-009 |
| Business rules | RULE-AUT-010, RULE-CAN-008, RULE-CUR-017, RULE-DLV-011, RULE-FIN-005, RULE-INV-006, RULE-INV-007, RULE-INV-020, RULE-INV-023, RULE-ORD-009, RULE-PUP-010, RULE-REF-014, RULE-RET-008 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-ADM-002, FR-ADM-006, FR-ADM-007, FR-ADM-008, FR-INV-006); payment-dependent through FR-ADM-006, FR-ADM-007 |
| Unresolved dependencies | UBD-19, UBD-21, UBD-27, UBD-34, UBD-59, UBD-61, TGT-07 |
| Critical operation | — |
| Acceptance criteria | AC-INV-015, AC-RPT-001, AC-RPT-002, AC-RPT-003, AC-RPT-004, AC-RPT-005 |

**Main success scenario**

1. Staff member chooses a report and period.
2. System produces it.

**Exception flows**

- E1 Currencies never mixed in totals (FR-PAY-028).

### UC-ADM-002 Review Audit History

| Field | Detail |
|---|---|
| Primary actor | Business Owner or auditor |
| Supporting actors | — |
| Objective | Find who did what to which record. |
| Trigger | A question about an action arises. |
| Preconditions | Staff member holds PG-AUD. |
| Postconditions | Audit entries are viewed; none can be altered. |
| Authorization | PG-AUD |
| Functional requirements | FR-ADM-009, FR-STA-010, FR-STA-012 |
| Non-functional requirements | NFR-OBS-008, NFR-OBS-009, NFR-OBS-010, NFR-OBS-011 |
| SRS requirements | SRS-RPT-011, SRS-SEC-016, SRS-SEC-017, SRS-SEC-019 to SRS-SEC-021 |
| Business requirements | BR-INV-013, BR-SEC-003, BR-SEC-006, BR-SEC-007 |
| Business rules | RULE-AUD-001, RULE-AUD-002, RULE-AUD-005 to RULE-AUD-007, RULE-AUD-009, RULE-AUT-014, RULE-INV-018 |
| Release and maturity | Release 1; Proposed (weakest functional requirement: FR-ADM-009, FR-STA-010) |
| Unresolved dependencies | UBD-27, UBD-29 |
| Critical operation | — |
| Acceptance criteria | AC-AUD-001, AC-AUD-002, AC-AUD-004 |

**Main success scenario**

1. Reviewer filters by record, person, or period.
2. System lists entries with actor, action, record, time, and values.

**Exception flows**

- E1 Attempt to alter or delete an entry: refused and detected.
- E2 Viewer without PG-AUD: refused.

### UC-ADM-003 Maintain Business Configuration and Alerts

| Field | Detail |
|---|---|
| Primary actor | Administrator |
| Supporting actors | Business Owner |
| Objective | Change business values without software changes. |
| Trigger | A business value changes. |
| Preconditions | Staff member holds PG-SET. |
| Postconditions | The value is validated, applied, and audited. |
| Authorization | PG-SET, Per related permission, PG-SUP |
| Functional requirements | FR-ADM-005, FR-ADM-003, FR-NOT-013, FR-DLV-001, FR-DLV-014, FR-SPT-002 |
| Non-functional requirements | NFR-CFG-001, NFR-CFG-002, NFR-CFG-003 |
| SRS requirements | SRS-ADM-008, SRS-ADM-011, SRS-CUS-018, SRS-FUL-001, SRS-FUL-002, SRS-NFR-020, SRS-NOT-012, SRS-SAL-015 |
| Business requirements | BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-001, BR-FUL-015, BR-NOT-008, BR-SAL-008, BR-SEC-006, BR-SEC-007 |
| Business rules | RULE-AUT-013, RULE-CUS-013, RULE-DLV-001, RULE-DLV-002, RULE-DLV-015, RULE-NOT-008, RULE-NOT-011, RULE-PUP-012 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-NOT-013) |
| Unresolved dependencies | UBD-12, UBD-13, UBD-14, UBD-25, UBD-27, UBD-33, UBD-63 |
| Critical operation | — |
| Acceptance criteria | AC-CFG-001, AC-CFG-002 |

**Main success scenario**

1. Administrator changes a setting such as service area, estimates, or contact channels.
2. System validates and records it.

**Alternative flows**

- A1 Staff alerts and failed notifications are reviewed and acted on.

**Exception flows**

- E1 Invalid value: refused.
- E2 Undecided policy left empty: dependent operations are refused, not defaulted.

### UC-MIG-001 Migrate the Initial Catalog and Opening Inventory (critical)

| Field | Detail |
|---|---|
| Primary actor | Inventory Manager (migration) |
| Supporting actors | Catalog administrator; approver; Business Owner |
| Objective | Start trading from a verified catalog and an approved opening stock. |
| Trigger | Preparation for launch. |
| Preconditions | Products and a physical count exist outside the platform; staff hold PG-MIG. |
| Postconditions | A verified catalog and approved opening stock and allocation exist, with a migration report. |
| Authorization | PG-MIG |
| Functional requirements | FR-MIG-001, FR-MIG-002, FR-MIG-003, FR-MIG-004, FR-MIG-005, FR-MIG-006, FR-MIG-007, FR-MIG-008 |
| Non-functional requirements | NFR-INT-007, NFR-INT-012, NFR-MNT-005 |
| SRS requirements | SRS-MIG-001 to SRS-MIG-009 |
| Business requirements | BR-CAT-004, BR-CUR-008, BR-INV-002, BR-INV-006, BR-INV-013, BR-MIG-001, BR-MIG-002, BR-MIG-004 to BR-MIG-006, BR-MIG-012, BR-ORD-002, BR-ORD-006, BR-PAY-005, BR-PAY-011 |
| Business rules | RULE-AUD-004, RULE-DAT-005, RULE-INV-008, RULE-INV-021, RULE-INV-022, RULE-INV-025, RULE-LOC-004, RULE-PRI-003, RULE-SKU-002 |
| Release and maturity | Release 1; Conditional (weakest functional requirement: FR-MIG-005) |
| Unresolved dependencies | UBD-03, UBD-05, UBD-06, UBD-27, UBD-41, UBD-47, UBD-61 |
| Critical operation | OP-12 |
| Acceptance criteria | AC-MIG-001, AC-MIG-002, AC-MIG-003, AC-MIG-004, AC-MIG-005, AC-MIG-006, AC-LCH-005 |

**Main success scenario**

1. Staff import or enter the catalog; system validates every record and detects duplicates.
2. Staff record the opening count per SKU.
3. A different person approves the opening stock (sensitive operation).
4. Staff set the initial online allocation.
5. System produces a verification report: records, SKUs, quantities, and differences.

**Alternative flows**

- A1 No electronic source: catalog entered manually with the same validation (FR-MIG-008).

**Exception flows**

- E1 Invalid or duplicate records: rejected with reasons; nothing partial is published.
- E2 Count not approved: no opening stock exists; nothing can be sold.
- E3 Import repeated: no duplicate records or stock.

---

## 6. Deferred Financial Boundaries

These boundaries separate what is established now from what waits for payment and currency decisions. No financial flow is finalized.

| ID | Boundary | Established now | Deferred | Functional requirements | Decisions | Acceptance criteria |
|---|---|---|---|---|---|---|
| UC-PAY-001 | Pay Online | The order stays Placed with its reservation until payment is verified; only verification makes it Paid; repeated confirmations have one effect. | Provider, instruments, verification method, and the 15-minute expiry (conditional). | FR-PAY-001, FR-PAY-002, FR-PAY-003, FR-PAY-004, FR-PAY-005, FR-PAY-006, FR-PAY-009, FR-CHK-012, FR-ORD-005, FR-NOT-002 | UBD-11, UBD-15, UBD-57 | AC-INV-017, AC-INV-018, AC-PAY-001, AC-PAY-004, AC-PAY-007 |
| UC-PAY-002 | Record an Offline Payment | Cash on delivery and pay-at-pickup payments are recorded by authorized staff; reservations are not expired automatically. | Handover procedures and reconciliation details. | FR-PAY-011, FR-PAY-012, FR-PAY-029, FR-INV-020 | UBD-46, UBD-47 | AC-INV-016, AC-PAY-006, AC-PAY-012 |
| UC-PAY-003 | Request, Approve, and Execute a Refund | Independent approval and execution; refundable amount never exceeded; one execution per refund. | Refund mechanism, method, and currency. | FR-PAY-018, FR-PAY-019, FR-PAY-020, FR-PAY-021, FR-PAY-022, FR-NOT-006 | UBD-21, UBD-44 | AC-PAY-002, AC-PAY-003, AC-PAY-009 |
| UC-PAY-004 | Display Prices in USD and KHR | USD is the base price; KHR is derived from a controlled rate; recorded rates are preserved. | Rate source, frequency, rounding, and transaction currency. | FR-PAY-023, FR-PAY-024, FR-PAY-025, FR-PAY-026, FR-PAY-027, FR-LOC-007 | UBD-07, UBD-08, UBD-09, UBD-10 | AC-LOC-007, AC-PAY-005, AC-PAY-008 |
| UC-PAY-005 | Tax, Invoices, Settlement, and Reconciliation | Financial records are traceable and never altered. | Tax, invoice content, settlement, fees, and reconciliation responsibilities. | FR-PAY-014, FR-PAY-015, FR-PAY-016, FR-PAY-017 | UBD-22, UBD-23, UBD-46, UBD-59 | AC-PAY-010, AC-PAY-011 |

---

## 7. Critical Operations

| No. | Critical operation | Use case | Detailed operation in FR-001 or SRS-001 | Key acceptance criteria |
|---|---|---|---|---|
| 1 | Order placement with inventory reservation | UC-CHK-003 | OP-01 | AC-INV-001, AC-INV-003, AC-INV-004, AC-ORD-001 |
| 2 | Concurrent purchase of limited stock | UC-CHK-003 (E2) | OP-02 | AC-INV-002 |
| 3 | Repeated order submission | UC-CHK-003 (E3) | OP-01 | AC-ORD-002 |
| 4 | Cancellation before fulfillment | UC-ORD-003, UC-CAN-001 | OP-03 | AC-CAN-001 to AC-CAN-005 |
| 5 | Dispatch and inventory deduction | UC-FUL-003 | OP-04 | AC-DLV-002, AC-DLV-003 |
| 6 | Pickup verification and collection | UC-FUL-007 | OP-05 | AC-PUP-002 to AC-PUP-005 |
| 7 | Failed delivery and rescheduling | UC-FUL-005 | OP-06 | AC-DLV-005 to AC-DLV-007 |
| 8 | Returned goods inspection | UC-RET-002 | OP-07 | AC-RET-002, AC-RET-003 |
| 9 | Physical inventory discrepancies | UC-INV-004, UC-INV-005 | SRS-001 Section 30.3 | AC-INV-008 to AC-INV-010 |
| 10 | Independent approval of sensitive operations | UC-STA-004 | OP-09 | AC-SEC-010, AC-AUD-003 |
| 11 | Secure guest order verification | UC-ORD-002 | OP-10 | AC-SEC-014 to AC-SEC-016 |
| 12 | Initial catalog and inventory migration | UC-MIG-001 | OP-12 | AC-MIG-001 to AC-MIG-005 |

---

## 8. Traceability

The chain business requirement → business rule → SRS requirement → functional or non-functional requirement → use case → acceptance criterion is carried in each use case table (Sections 4 and 5) and in each acceptance criterion (AC-001). The summary by functional module:

| FR module | Requirements | In a use case | With an acceptance criterion | Release 2 |
|---|---|---|---|---|
| ACC | 13 | 13 | 10 | 0 |
| STA | 12 | 12 | 10 | 0 |
| CAT | 13 | 11 | 7 | 2 |
| INV | 24 | 21 | 24 | 0 |
| SUP | 6 | 5 | 5 | 1 |
| STO | 7 | 6 | 5 | 0 |
| CHK | 20 | 19 | 17 | 0 |
| ORD | 12 | 10 | 10 | 0 |
| DLV | 14 | 13 | 12 | 1 |
| PUP | 12 | 12 | 10 | 0 |
| RET | 12 | 12 | 12 | 0 |
| SPT | 3 | 3 | 3 | 0 |
| NOT | 13 | 9 | 12 | 0 |
| ADM | 11 | 10 | 9 | 0 |
| LOC | 10 | 8 | 10 | 0 |
| MIG | 9 | 8 | 8 | 0 |
| PAY | 29 | 24 | 17 | 0 |
| **Total** | **220** | **196** | **181** | **4** |

20 Release 1 functional requirements are not exercised by any use case flow. They are internal rules or administrative details verified through their own verification conditions and, where listed, acceptance criteria: FR-ADM-011, FR-CHK-020, FR-INV-003, FR-INV-019, FR-INV-023, FR-LOC-008, FR-LOC-009, FR-MIG-009, FR-NOT-008, FR-NOT-009, FR-NOT-011, FR-NOT-012, FR-ORD-007, FR-ORD-009, FR-PAY-007, FR-PAY-008, FR-PAY-010, FR-PAY-013, FR-PAY-028, FR-STO-007.

---

## 9. Open Points for Product Design

1. Wording of the neutral duplicate-registration response and of the notice to the address holder (FR-ACC-001; SRS-001 Section 30, finding 05).
2. Presentation of verification challenges and their expiry for guests and account recovery, once the channel is chosen (UBD-25).
3. How waiting time and the optional waiting level are shown for uncollected pickup orders (FR-PUP-009).
4. How the sales hold appears to staff and customers, if approved (FR-INV-024).
5. Status vocabulary for the separate order, payment, and fulfillment states in Khmer and English (NFR-USA-007).
6. Confirmation summaries for consequential staff actions (NFR-USA-006).

---

## 10. Validation

See AC-001 Section 11, which reports the validation of both documents and of the three consolidated documents together.

---

## 11. Approval and Revision History

| Role | Name | Decision | Date |
|---|---|---|---|
| Business Owner (STK-01) | Pending | Pending | Pending |
| Requirements review | Pending | Pending | Pending |

| Version | Date | Author | Summary |
|---|---|---|---|
| 1.0 | 2026-12-06 | Software Requirements Engineering | Initial version: 46 use cases (10 critical) and 5 deferred financial boundaries for Release 1. Nothing approved. |
