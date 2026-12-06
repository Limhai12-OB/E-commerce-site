# Functional Requirements

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | FR-001 |
| Document title | Functional Requirements |
| Project | Commercial E-commerce Platform |
| Version | 1.1 |
| Phase | Software Requirements Engineering |
| Status | Draft — Pending Requirements Review |
| Parent document | SRS-001 Software Requirements Specification, Version 1.1 |
| Related documents | NFR-001 Version 1.1, UC-001 Version 1.0, AC-001 Version 1.0 |
| Business baseline | Consolidated Phase 01 documentation; formal Business Owner approval pending |
| Repository baseline | Commit `87f3a38042f86b6e757304531823060d25bfe11a` (`main` and `origin/main`) |
| Date | 2026-12-06 |
| Approval status | Pending |
| Consolidation | SRS-001 Section 30 (Task 10) |
| Next planned document | Combined Product and UX/UI Design (Task 11) |

### 1.1 Sources Verified

| Document | ID | Version | Status | Lines |
|---|---|---|---|---|
| `docs/01-business-analysis/BUSINESS_OVERVIEW.md` | BA-001 | 1.2 | Consolidated Planning Baseline — Pending Formal Business Approval | 1269 |
| `docs/01-business-analysis/BUSINESS_REQUIREMENTS.md` | BA-002 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 2226 |
| `docs/01-business-analysis/STAKEHOLDERS.md` | BA-003 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 1412 |
| `docs/01-business-analysis/USER_PERSONAS.md` | BA-004 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 1360 |
| `docs/01-business-analysis/BUSINESS_RULES.md` | BA-005 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 3242 |
| `docs/02-requirements/SRS.md` | SRS-001 | 1.0 | Draft — Pending Requirements Review | 2172 |

The requirement, rule, and decision identifiers cited here were read from these files, not from earlier completion reports. The counts agree with SRS-001 Section 1.2: 180 business requirements, 331 business rules, 63 business decisions, and 356 SRS requirements (314 functional and 42 non-functional). Version 1.1 was consolidated against SRS-001 Version 1.1 and NFR-001 Version 1.1 (SRS-001 Section 30); the source counts are unchanged.

---

## 2. Introduction

### 2.1 Purpose

This document turns the functional requirements of SRS-001 into behaviour precise enough to design, build, and test. It states what the software must do, for whom, under which conditions, and with which outcome. It does not decide how: architecture, database design, interfaces, and screens come later.

### 2.2 Approach

- **Grouped, not expanded.** SRS requirements that describe one behaviour are combined into one functional requirement. An SRS requirement is split only where its parts need different validation or authorization. 314 functional SRS requirements are served by 219 functional requirements.
- **Referenced, not repeated.** Business rules, state models, and decisions are cited by identifier. The rule text stays in BA-005; the lifecycle states stay in BA-005 Section 32.
- **Compact where simple, expanded where critical.** Straightforward requirements are one table row. The twelve operations in Section 7 are specified step by step.
- **Maturity preserved.** A functional requirement takes the least mature status of the SRS requirements it serves (order: Established, Derived, Selected, Proposed, Conditional, Deferred), its highest priority, and its release. Nothing is promoted.
- **No invented values.** Where a business value is undecided, the requirement says so and assumes no default.

### 2.3 What This Document Does Not Contain

Non-functional requirements (Task 09), use cases, acceptance criteria (Task 11), architecture, database schemas, entity-relationship diagrams, API definitions, screen designs, and any implementation. Payment providers, currency policies, delivery pricing, return periods, tax, and invoicing are not decided here.

---

## 3. Conventions

### 3.1 Requirement Rows

| Column | Content |
|---|---|
| ID | `FR-[MODULE]-NNN`, numbered from 001 in each module without gaps |
| Requirement | **Title.** The required behaviour, as one "The system shall" statement, followed in italics by inputs, validation, outputs, and exceptions where they add information |
| Sources | SRS requirements served; business requirements and business rules inherited from them; business acceptance criteria (BAC) that apply |
| Actors and authorization | Who performs it, and the permission group (Section 5.2) or customer access condition required |
| Priority, release, maturity | Derived from the SRS sources (Section 2.2); "payment-dependent" marks requirements that cannot be finalized until payment or currency decisions are made |
| Dependencies | Open business decisions inherited from the sources, and related functional requirements or operations |
| Verification | The observable condition that shows the requirement is met |

### 3.2 Actors

| Code | Actor |
|---|---|
| VI | Visitor (any customer, STK-09) |
| CU | Registered customer (STK-09) |
| GU | Guest customer (STK-09) |
| BO | Business Owner (STK-01) |
| AD | Administrator (STK-02) |
| CA | Authorized catalog administrator (within STK-02; UBD-50) |
| IM | Inventory Manager (STK-03) |
| OM | Order Manager (STK-04) |
| AC | Accountant (STK-05) |
| CS | Customer Support Representative (STK-06) |
| DP | Delivery Personnel (STK-07), through staff records |
| SS | Store Staff (STK-10; UBD-47) |
| ST | Any authorized staff member |
| SY | System |

### 3.3 Customer Access Conditions

| Condition | Meaning |
|---|---|
| Public | Any visitor, signed in or not |
| Account holder | A customer signed in to the account concerned (FR-ACC-003) |
| Verified guest | A guest who has passed guest order verification for the order concerned (OP-10) |

---

## 4. Module Overview

| Module | Title | Requirements | Established | Derived | Selected | Proposed | Conditional | Deferred | Release 2 | SRS requirements served |
|---|---|---|---|---|---|---|---|---|---|---|
| 01 | [Authentication and Customer Accounts](#61-module-01--authentication-and-customer-accounts) | 13 | 3 | 0 | 2 | 4 | 4 | 0 | 0 | 18 |
| 02 | [Staff Management and Authorization](#62-module-02--staff-management-and-authorization) | 12 | 2 | 3 | 3 | 2 | 2 | 0 | 0 | 20 |
| 03 | [Product Catalog](#63-module-03--product-catalog) | 13 | 5 | 0 | 2 | 5 | 1 | 0 | 2 | 23 |
| 04 | [Inventory Management](#64-module-04--inventory-management) | 24 | 5 | 7 | 6 | 4 | 2 | 0 | 0 | 36 |
| 05 | [Supplier and Goods Receiving](#65-module-05--supplier-and-goods-receiving) | 6 | 2 | 1 | 0 | 3 | 0 | 0 | 1 | 6 |
| 06 | [Customer Storefront](#66-module-06--customer-storefront) | 7 | 4 | 0 | 2 | 1 | 0 | 0 | 0 | 12 |
| 07 | [Shopping Cart and Checkout](#67-module-07--shopping-cart-and-checkout) | 20 | 4 | 5 | 3 | 3 | 5 | 0 | 0 | 32 |
| 08 | [Order Management](#68-module-08--order-management) | 12 | 5 | 4 | 0 | 1 | 2 | 0 | 0 | 21 |
| 09 | [Home Delivery](#69-module-09--home-delivery) | 14 | 2 | 0 | 6 | 2 | 4 | 0 | 1 | 19 |
| 10 | [Store Pickup](#610-module-10--store-pickup) | 12 | 3 | 1 | 6 | 0 | 2 | 0 | 0 | 16 |
| 11 | [Cancellation and Returns](#611-module-11--cancellation-and-returns) | 12 | 1 | 1 | 7 | 1 | 2 | 0 | 0 | 16 |
| 12 | [Customer Support](#612-module-12--customer-support) | 3 | 1 | 0 | 2 | 0 | 0 | 0 | 0 | 3 |
| 13 | [Notifications](#613-module-13--notifications) | 13 | 7 | 1 | 1 | 2 | 2 | 0 | 0 | 16 |
| 14 | [Administration and Reporting](#614-module-14--administration-and-reporting) | 11 | 2 | 0 | 0 | 8 | 1 | 0 | 0 | 20 |
| 15 | [Localization and Configuration](#615-module-15--localization-and-configuration) | 10 | 3 | 0 | 3 | 3 | 1 | 0 | 0 | 14 |
| 16 | [Data Migration and Operational Setup](#616-module-16--data-migration-and-operational-setup) | 9 | 0 | 0 | 7 | 0 | 2 | 0 | 0 | 11 |
| 17 | [Payment and Currency Boundaries](#617-module-17--payment-and-currency-boundaries) | 29 | 6 | 7 | 0 | 0 | 8 | 8 | 0 | 45 |
| | **Total** | **220** | **55** | **30** | **50** | **39** | **38** | **8** | **4** | **317** |

By priority: 185 Must Have, 31 Should Have, 4 Could Have. By release: 216 Release 1, 4 Release 2. 50 are payment-dependent.

---

## 5. Cross-Module Foundations

### 5.1 Behaviour Common to All Modules

These apply to every functional requirement and are not repeated in each row.

- **Authority on the server.** Prices, stock, permissions, and state transitions are decided by the system, never by what a browser sends (SRS-NFR-004).
- **Separate lifecycles.** Order, payment, reservation, delivery or pickup, return, and refund each follow their own BA-005 state model (SM-02 to SM-08). No requirement here adds, removes, or merges a state.
- **All or nothing.** Every operation either completes with all its records or leaves no partial effect (SRS-NFR-015).
- **Same request, same result.** Repeating a request that already took effect produces no second effect (Section 8).
- **Attribution.** Every staff action is recorded against the individual who took it (FR-STA-001, FR-STA-010).
- **Language.** Customer-facing text and messages follow the customer's selected language (Module 15).
- **Outcome feedback.** Each user action reports its result in plain language; rejected input keeps what was validly entered (SRS-NFR-026, SRS-NFR-027).

### 5.2 Business Permission Groups

Permissions are stated at business level. Which roles receive which groups is configured by the business (FR-STA-005); the final technical permission matrix is a design task. The holders shown are BA-003 proposals, not assignments.

| Group | Business permission | Proposed holder (BA-003) | Control | Used by |
|---|---|---|---|---|
| PG-CAT | Catalog and bilingual content maintenance | Administrator; catalog administrator authority (UBD-50) | Audited | FR-CAT-002 to FR-CAT-009, FR-LOC-006 |
| PG-PRC | Price and exchange-rate changes | Administrator; Accountant for the rate (proposed) | Audited with previous and new values | FR-CAT-011, FR-PAY-024 |
| PG-INV | Inventory operations: view, receive, count, returned goods receipt and inspection | Inventory Manager | Audited | FR-INV-004 to FR-INV-006, FR-INV-012 to FR-INV-014, FR-SUP-001 to FR-SUP-006, FR-DLV-010, FR-RET-009, FR-RET-010 |
| PG-ADJ | Stock adjustment request, approval, execution | Inventory Manager requests and executes; approver other than the executor (UBD-45) | Sensitive: separated | FR-INV-009 to FR-INV-012 |
| PG-TRF | Allocation transfer request and recording | Store Staff or Inventory Manager request; Inventory Manager records (SOD-08) | Sensitive when configured | FR-INV-007, FR-INV-008 |
| PG-ORD | Order administration and exceptions | Order Manager | Audited | FR-ORD-010 to FR-ORD-012 |
| PG-FUL | Delivery and pickup preparation, assignment, dispatch, outcomes, reminders | Order Manager | Audited | FR-DLV-002 to FR-DLV-009, FR-DLV-011, FR-DLV-012, FR-PUP-003, FR-PUP-004, FR-PUP-008, FR-PUP-009, FR-PUP-011 |
| PG-PUP | Pickup handover: code verification, collection confirmation | Store Staff (UBD-47) or Order Manager | Audited | FR-PUP-006, FR-PUP-007 |
| PG-CAN | Cancellation decisions | Order Manager | Reason required | FR-PUP-012, FR-RET-004 |
| PG-RET | Return decisions | Not decided (UBD-27) | Reason required | FR-RET-008, FR-RET-012 |
| PG-PAY | Payment viewing, offline payment and cash handover records | Accountant; collectors record their own collections | Audited | FR-STA-009, FR-DLV-011, FR-PAY-011, FR-PAY-012, FR-PAY-029 |
| PG-REF | Refund request, approval, execution | Requested by support or Order Manager; approved by Business Owner or delegate (UBD-44); executed by Accountant | Sensitive: three different people | FR-PAY-018, FR-PAY-019, FR-PAY-021, FR-PAY-022, FR-PAY-029 |
| PG-FIN | Reconciliation and financial records | Accountant (UBD-46) | Not by the collector of the cash, where configured | FR-STA-009, FR-PAY-013, FR-PAY-015 to FR-PAY-017 |
| PG-SUP | Customer support: inquiries, order lookup, requests on a customer's behalf | Customer Support Representative | Audited | FR-ORD-010, FR-RET-007, FR-RET-012, FR-SPT-003, FR-NOT-013 |
| PG-CUS | Customer personal information: view and correct | Customer Support Representative; Administrator | Restricted; corrections audited | FR-ACC-005, FR-ACC-013, FR-STA-009, FR-ADM-004, FR-ADM-011 |
| PG-STF | Staff account administration | Administrator | Cannot approve access (FR-STA-003) | FR-STA-002 to FR-STA-005 |
| PG-ACC | Approval of granted or widened access | Business Owner or appointee (UBD-43) | Sensitive: approver not the requester | FR-STA-003, FR-STA-005 |
| PG-SET | Business settings: service area, locations, hours, estimates, contact channels | Administrator | Audited | FR-DLV-001, FR-DLV-014, FR-PUP-002, FR-SPT-002, FR-ADM-005 |
| PG-RPT | Report access, per report | As configured per report | — | FR-ADM-002, FR-ADM-006 to FR-ADM-008, FR-ADM-010 |
| PG-AUD | Audit record review | Business Owner or appointed reviewer | Reviewer does not review own actions | FR-ADM-009 |
| PG-MIG | Catalog import, opening stock entry and approval | Administrator and Inventory Manager enter; approver other than the importer | Sensitive: approval recorded | FR-MIG-001 to FR-MIG-007, FR-MIG-009 |

---

## 6. Functional Requirements

### 6.1 Module 01 — Authentication and Customer Accounts

Registration uses an email address and a password (SEL-30). Guests can buy without an account and reach their order only through verified contact (SEL-29). Protocols, token formats, and identity providers are design decisions.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-ACC-001 | **Customer registration.** The system shall create a customer account from an email address and a password chosen by the customer, and shall create no second account for an email address already held by any account. *Inputs: email address, password, the name and contact details needed for orders. Validation: email address well formed; password meets NFR-SEC-002. Output: an account in the customer's name. Exception (Version 1.1): an attempt with an address already held is answered without confirming to the requester that an account exists (NFR-SEC-004); the proposed treatment is a neutral "check your email" response with a notice sent to the address holder. The response wording and the notice are user-experience decisions for Task 11 and depend on UBD-25 (SRS-001 Section 30, finding 05).* | SRS-CUS-001, SRS-CUS-002, SRS-CUS-021; BR-CUS-001, BR-CUS-003, BR-CUS-005; rules: RULE-CUS-001, RULE-CUS-002, RULE-CUS-010, RULE-GST-002; BAC-04, BAC-05, BAC-32 | Visitor. Public | Must Have, R1, Selected — Pending Formal Business Approval | UBD-25, UBD-29 | A second registration with the same email address creates no account and its response does not reveal that the address is registered; a new account can sign in. |
| FR-ACC-002 | **Contact verification at registration.** The system shall require verification of the contact detail given at registration when, and only when, the business's approved policy requires it. *Until the policy is approved, the account is usable without verification. Uses FR-ACC-011.* | SRS-CUS-003; BR-CUS-001; rules: RULE-CUS-003; BAC-05 | Visitor. Public | Must Have, R1, Conditional | UBD-25, FR-ACC-011 | With verification configured as required, an unverified account cannot place an order through the account. |
| FR-ACC-003 | **Sign-in and sign-out.** The system shall give access to a customer account only after the holder signs in with its email address and password, and shall end that access when the holder signs out. *Exception: a failed sign-in is refused without disclosing account or order information, recorded as a security event (SRS-NFR-009), and subject to attempt limits (SRS-NFR-008).* | SRS-CUS-004; BR-CUS-001, BR-SEC-003; rules: RULE-CUS-001, RULE-CUS-004; BAC-05, BAC-32 | Registered customer. Account holder | Must Have, R1, Established Baseline | — | Wrong password refused; signed-out session can no longer read account data. |
| FR-ACC-004 | **Account recovery.** The system shall restore access to an account only to a person who proves control of a contact detail recorded on that account. *Processing: verification through FR-ACC-011, then a new password is set. Exception: a recovery request for an unknown address reveals nothing about whether an account exists.* | SRS-CUS-005, SRS-INT-003; BR-CUS-001, BR-CUS-008; rules: RULE-CUS-005, RULE-GST-006; BAC-05, BAC-06 | Registered customer. Proven control of a recorded contact detail | Must Have, R1, Conditional | UBD-25, FR-ACC-011 | Recovery succeeds only after verification; earlier password no longer works. |
| FR-ACC-005 | **Profile maintenance.** The system shall let a signed-in customer correct their own personal details without changing any order already placed, and shall record corrections made by staff on their behalf. *Validation: Cambodian contact formats (FR-LOC-008). Postcondition: order snapshots unchanged (FR-ORD-002).* | SRS-CUS-006, SRS-DAT-007; BR-ADM-007, BR-CUS-010; rules: RULE-CUS-007, RULE-DAT-004; BAC-05, BAC-28 | Registered customer, Customer Support Representative. Account holder; PG-CUS for staff corrections | Should Have, R1, Proposed | UBD-29, FR-ORD-002 | After a profile change, earlier orders still show the original details; staff corrections appear in the audit record. |
| FR-ACC-006 | **Saved addresses.** The system shall let a signed-in customer add, change, and remove delivery addresses that belong only to that account. *Validation: address format (FR-LOC-008). The delivery service area is checked at checkout (FR-CHK-009), not when an address is saved.* | SRS-CUS-007; BR-CUS-006; rules: RULE-CUS-006; BAC-05 | Registered customer. Account holder | Must Have, R1, Proposed | UBD-13, FR-CHK-009 | Another customer cannot see or use the address; an order keeps the address as given (FR-ORD-002). |
| FR-ACC-007 | **Registered customer order access.** The system shall show a signed-in customer their own orders, and no others, with each order's order, payment, and fulfillment states shown separately. *Output: order list and order detail. Exception: a request for another customer's order is refused and recorded (SRS-NFR-009).* | SRS-CUS-008, SRS-SEC-014; BR-CUS-004, BR-ORD-004, BR-SEC-010; rules: RULE-CUS-008, RULE-GST-004, RULE-ORD-009; BAC-05, BAC-06, BAC-13 | Registered customer. Account holder | Must Have, R1, Established Baseline | FR-ORD-006 | A customer sees only orders placed through their account; a guessed order reference of another customer is refused. |
| FR-ACC-008 | **Guest purchasing.** The system shall let a customer place an order without an account, recording the contact details given for that order only. *No account is created. The order is reachable later only through FR-ACC-009.* | SRS-CUS-009; BR-CUS-002, BR-SAL-003; rules: RULE-GST-001, RULE-GST-003; BAC-04 | Guest customer. Public | Must Have, R1, Established Baseline | FR-CHK-006 | A guest order is placed and no account exists afterwards. |
| FR-ACC-009 | **Secure guest order access.** The system shall disclose or act on a guest order only after the person gives the order reference and proves control of a contact detail recorded on that order. *Expanded in OP-10. An order reference, or an order reference with a contact detail, never grants access by itself.* | SRS-CUS-010, SRS-CUS-011, SRS-SEC-014; BR-CUS-008, BR-SEC-010; rules: RULE-CUS-008, RULE-GST-004 to RULE-GST-006; BAC-06 | Guest customer. Verified guest | Must Have, R1, Selected — Pending Formal Business Approval | UBD-25, FR-ACC-011, OP-10 | Reference plus contact detail without verification shows nothing; after verification only that order is shown. |
| FR-ACC-010 | **Guest requests.** The system shall let a verified guest request cancellation or return of their order on the same terms as a registered customer. *Uses FR-RET-001 and FR-RET-007 after FR-ACC-009.* | SRS-CUS-012; BR-CUS-008; rules: RULE-GST-003, RULE-GST-008; BAC-06 | Guest customer. Verified guest | Must Have, R1, Proposed | FR-ACC-009, FR-RET-001, FR-RET-007 | A verified guest submits a cancellation request; an unverified person cannot. |
| FR-ACC-011 | **Contact verification mechanism.** The system shall verify a person's control of a contact detail through a secure mechanism shared by guest order access and account recovery. *The channel and form of verification depend on the notification channel decision. Repeated failures are limited (SRS-NFR-008).* | SRS-INT-003; BR-CUS-001, BR-CUS-008; rules: RULE-CUS-005, RULE-GST-006; BAC-05, BAC-06 | Guest customer, Registered customer. Public | Must Have, R1, Conditional | UBD-25 | Verification succeeds only for the person able to receive at the recorded contact detail. |
| FR-ACC-012 | **Guest orders stay separate.** The system shall not attach a guest order to a registered account unless the business approves a policy for it. *Registering with the same email address does not attach earlier guest orders.* | SRS-CUS-013; BR-CUS-002; rules: RULE-GST-010; BAC-04 | System | Must Have, R1, Conditional | UBD-58 | After registration with a guest's address, the earlier guest order is not visible in the account. |
| FR-ACC-013 | **Account closure.** The system shall let a customer account be closed so that it can no longer be signed in to, without deleting the orders, payments, or refunds made through it. *Whether a closed account's email address may be registered again is not decided (Section 12.2, finding 3; SRS-001 Section 30, finding 07); until it is, the address stays reserved (NFR-PRV-006). Reduction of personal data follows FR-ADM-011.* | SRS-CUS-014; BR-CUS-005; rules: RULE-CUS-009; BAC-32 | Registered customer, Administrator. Account holder; PG-CUS | Must Have, R1, Proposed | UBD-29, FR-ADM-011 | A closed account cannot sign in; its orders remain retrievable by authorized staff. |

### 6.2 Module 02 — Staff Management and Authorization

One person may hold several roles (SEL-02); separation of request, approval, and execution applies to people, not roles (SEL-10). No staff assignments or approval thresholds are defined here.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-STA-001 | **Individual staff accounts.** The system shall require every staff member to sign in to the Administration Dashboard under their own account, shall support no shared staff accounts, and shall end inactive staff sessions. *The inactivity period is proposed in NFR-SEC-011 (TGT-16), pending approval.* | SRS-SEC-001, SRS-SEC-015; BR-ADM-001, BR-ADM-008, BR-SEC-001; rules: RULE-AUT-002; BAC-23 | Any authorized staff member. Staff account | Must Have, R1, Derived | UBD-52 | Every recorded staff action names one individual; an inactive session is ended. |
| FR-STA-002 | **Staff account lifecycle.** The system shall let authorized administrators create, activate, deactivate, and reactivate staff accounts, keeping a deactivated account's history attributable. *A deactivated account cannot sign in and its open sessions end. Accounts are never deleted while referenced by records.* | SRS-SEC-002; BR-ADM-008; rules: RULE-AUT-003, RULE-AUT-004; BAC-23 | Administrator. PG-STF | Must Have, R1, Established Baseline | UBD-27, UBD-43, FR-STA-003 | A deactivated staff member cannot sign in; their past actions still show their name. |
| FR-STA-003 | **Access approval.** The system shall grant a role or widen a staff member's access only after approval by the person the business appoints, recorded with the change, and shall not let the authority to administer accounts approve access, refunds, or adjustments, or set prices. *Uses FR-STA-007. An administrator cannot approve their own access.* | SRS-SEC-006, SRS-SEC-011; BR-ADM-008, BR-SEC-001, BR-SEC-005; rules: RULE-AUT-003, RULE-AUT-008; BAC-23 | Administrator, Business Owner. PG-STF to request; PG-ACC to approve | Must Have, R1, Conditional | UBD-27, UBD-43, FR-STA-007 | A role assignment without recorded approval has no effect. |
| FR-STA-004 | **Roles and multiple roles.** The system shall let a staff member hold several roles and shall grant them the union of those roles' permissions, subject to FR-STA-007. *No fixed assignment of people to roles is built in.* | SRS-SEC-003, SRS-SEC-004; BR-SEC-001, BR-SEC-002; rules: RULE-AUT-001, RULE-AUT-006; BAC-23, BAC-40 | Administrator. PG-STF | Must Have, R1, Selected — Pending Formal Business Approval | UBD-27, FR-STA-005 | A person holding two roles can perform each role's operations but cannot approve their own sensitive request. |
| FR-STA-005 | **Configurable roles and sensitive operations.** The system shall let the business configure which roles exist, which permission groups each grants, and which operations are sensitive. *Initial content follows Section 6.2 and BA-005 DT-12; values are business decisions.* | SRS-SEC-005; BR-ADM-008, BR-SEC-001; rules: RULE-AUT-012, RULE-FIN-008, RULE-PUP-011, RULE-REF-003; BAC-23 | Administrator, Business Owner. PG-STF with PG-ACC approval | Must Have, R1, Conditional | UBD-27, UBD-43, UBD-44, UBD-46, UBD-47 | A change to a role's permissions takes effect only after approval and is audited. |
| FR-STA-006 | **Permission enforcement.** The system shall perform an administrative operation only for a staff member whose roles grant it, enforced by the system and not by the screen, and shall refuse and record any other attempt. *Applies to every Administration Dashboard operation.* | SRS-SEC-003, SRS-SEC-010, SRS-NFR-004; BR-SAL-005, BR-SEC-001, BR-SEC-005, BR-SEC-008, BR-SEC-009; rules: RULE-AUT-001, RULE-AUT-005, RULE-AUT-011, RULE-PAY-003, RULE-PRI-002; BAC-07, BAC-23 | Any authorized staff member. Per operation | Must Have, R1, Derived | UBD-27 | A direct attempt at an operation outside the staff member's roles is refused and appears in the security record. |
| FR-STA-007 | **Sensitive operation approval and separation.** The system shall carry out each sensitive operation as a recorded request, approval, and execution, and shall prevent the requester from approving and the approver from executing, whatever roles they hold. *Expanded in OP-09.* | SRS-SEC-007, SRS-SEC-008; BR-SEC-002, BR-SEC-005; rules: RULE-AUD-004, RULE-AUT-005, RULE-AUT-006, RULE-AUT-015, RULE-REF-002; BAC-23, BAC-40 | Any authorized staff member, Business Owner. As configured for the operation | Must Have (engineering safeguard; business priority of BR-SEC-002 remains Should Have pending amendment BA-A01, SRS-001 Section 30), R1, Selected — Pending Formal Business Approval | UBD-27, UBD-44, OP-09 | The same person cannot both request and approve, or approve and execute, one operation. |
| FR-STA-008 | **Business Owner oversight arrangement.** The system shall let a sensitive operation proceed without full separation only under an oversight arrangement approved and configured by the Business Owner, and shall record and report each use. *For very small staffing (BA-003 Section 16.4). Each use appears for the Business Owner's review.* | SRS-SEC-009; BR-SEC-002; rules: RULE-AUT-007; BAC-40 | Business Owner. Business Owner only | Should Have, R1, Selected — Pending Formal Business Approval | UBD-27, UBD-43, FR-STA-007 | A use of the arrangement appears in the oversight report with who acted. |
| FR-STA-009 | **Restricted personal and financial information.** The system shall show customer personal information and financial records only to staff whose roles grant access to them. | SRS-SEC-012; BR-SEC-003, BR-SEC-004; rules: RULE-AUT-010; BAC-32 | Any authorized staff member. PG-CUS; PG-PAY; PG-FIN | Must Have, R1, Established Baseline | UBD-27 | A staff member without the permission cannot see a customer's contact details or payment records. |
| FR-STA-010 | **Administrative audit record.** The system shall record each audited administrative action with who performed it, what was done, the record affected, when, the previous and resulting values, and a reason where FR-STA-011 requires one, and shall prevent staff from altering or deleting the record. *Audited actions: at least those in Section 6.2 marked as audited, and order-caused stock changes (attributed to the order).* | SRS-SEC-016, SRS-SEC-017, SRS-SEC-019, SRS-SEC-020; BR-INV-013, BR-SEC-006, BR-SEC-007; rules: RULE-AUD-001, RULE-AUD-002, RULE-AUD-005, RULE-AUD-009, RULE-INV-018; BAC-21, BAC-24 | System | Must Have, R1, Proposed | — | Changing a price creates an audit entry with old and new values; no staff role can edit or delete it. |
| FR-STA-011 | **Reasons for sensitive actions.** The system shall refuse a stock adjustment, a cancellation by staff, a refund request, or a price change outside the normal course without a stated reason. | SRS-SEC-018; BR-SEC-005; rules: RULE-AUD-003; BAC-23 | Any authorized staff member | Must Have, R1, Proposed | — | Each listed action submitted without a reason is refused. |
| FR-STA-012 | **Audit records limit exposure.** The system shall keep in audit records no more personal or payment information than is needed to identify the action. | SRS-SEC-021; BR-SEC-003; rules: RULE-AUD-006; BAC-32 | System | Must Have, R1, Derived | UBD-29 | Audit entries identify customers by reference, not by full contact details. |

**Audited actions.** At least: staff account and role changes, access approvals, price and exchange-rate changes, business settings changes, stock adjustments and their approvals, allocation transfers, opening stock approval, staff cancellations, return and refund decisions, refund execution, offline payment and cash handover records, SKU corrections, and uses of the oversight arrangement. The business may add others (FR-STA-005). This list defines "important administrative actions" in SRS-SEC-016 for review.

### 6.3 Module 03 — Product Catalog

Categories are configurable (SEL-21); every sellable product or variant has a unique SKU (SEL-06); out-of-stock products stay visible (SEL-23); reviews and the wishlist keep their Release 2 placement (SEL-22, UBD-38). No product categories are defined by this document.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-CAT-001 | **Single product record.** The system shall hold one authoritative record for each product and its SKUs, used by both the Customer Storefront and the Administration Dashboard. | SRS-CAT-010; BR-CAT-001; rules: RULE-CAT-001; BAC-01 | System | Must Have, R1, Established Baseline | — | A change saved in the dashboard is what the storefront shows. |
| FR-CAT-002 | **Category maintenance.** The system shall let authorized staff create, rename, and retire categories, with no fixed category list. *A retired category cannot receive new products; a product must keep at least one active category to stay published (FR-CAT-006).* | SRS-CAT-011; BR-ADM-002, BR-CAT-002; rules: RULE-CAT-002; BAC-01 | Authorized catalog administrator. PG-CAT | Must Have, R1, Established Baseline | UBD-31 | Staff create a category and assign products; no category is predefined by the software. |
| FR-CAT-003 | **Product creation and modification.** The system shall let authorized staff create and change products, including Khmer and English names and descriptions, categories, images, variants, and the characteristics the business maintains. *Changes to a placed order's lines never follow (FR-ORD-002).* | SRS-ADM-002, SRS-CAT-010; BR-ADM-002, BR-CAT-001; rules: RULE-CAT-001, RULE-PRI-004; BAC-01 | Authorized catalog administrator, Administrator. PG-CAT | Must Have, R1, Established Baseline | UBD-27, FR-ORD-002 | A product is created in Draft and its changes are audited. |
| FR-CAT-004 | **Variants and unique SKUs.** The system shall represent every sellable product or variant as a SKU belonging to exactly one product, and shall reject a SKU identifier already used by any item, including an archived one, and a variant whose characteristics duplicate another variant of the same product. *A product without variants has one SKU. SKU format is a business decision.* | SRS-CAT-013, SRS-CAT-014, SRS-CAT-015; BR-CAT-003, BR-CAT-004; rules: RULE-DAT-001, RULE-SKU-001 to RULE-SKU-006, RULE-SKU-009; BAC-01, BAC-29 | Authorized catalog administrator, Administrator. PG-CAT | Must Have, R1, Selected — Pending Formal Business Approval | UBD-06, UBD-31 | Duplicate SKU and duplicate variant combinations are refused. |
| FR-CAT-005 | **Controlled SKU correction.** The system shall allow the identifier of a SKU with orders or stock movements to change only through an authorized, recorded correction, leaving existing records with the identifier they had. | SRS-CAT-021; BR-CAT-004, BR-SEC-007; rules: RULE-SKU-010, RULE-SKU-012; BAC-24, BAC-29 | Administrator. PG-CAT; audited | Must Have, R1, Proposed | UBD-06 | After correction, old orders show the old identifier and new records the new one. |
| FR-CAT-006 | **Product lifecycle and publication.** The system shall move each product only through the states of SM-01, and shall publish a product only when it has at least one category, at least one image, the minimum information of FR-CAT-007, and a USD price for each purchasable SKU. *Withdrawn items are neither visible nor purchasable; placed orders are unaffected. Prohibited transitions of SM-01 are refused.* | SRS-CAT-022, SRS-CAT-012, SRS-CAT-017; BR-CAT-002, BR-CAT-007; rules: RULE-CAT-002, RULE-CAT-003, RULE-CAT-008, RULE-CAT-010; BAC-01 | Authorized catalog administrator, Administrator. PG-CAT | Must Have, R1, Proposed | UBD-31, UBD-41, FR-CAT-007 | Publishing a product without a category or image is refused; withdrawing hides it without altering orders. |
| FR-CAT-007 | **Minimum information before publication.** The system shall prevent publication until the minimum information the business configures is present in both Khmer and English. *The minimum content is undecided; the software makes it configurable and assumes no default.* | SRS-CAT-018; BR-CAT-007, BR-CAT-008; rules: RULE-CAT-005, RULE-CAT-007, RULE-LOC-004; BAC-01, BAC-02 | Authorized catalog administrator. PG-CAT | Must Have, R1, Conditional | UBD-31, UBD-41, UBD-50, FR-LOC-006 | With an English description missing, publication is refused and the gap is shown. |
| FR-CAT-008 | **Product images.** The system shall let authorized staff add, order, replace, and remove product images with Khmer and English text alternatives, and shall store and serve them to the storefront and dashboard. *Removing the last image of a published product is refused.* | SRS-CAT-016, SRS-INT-004, SRS-NFR-035; BR-ADM-002, BR-CAT-006, BR-CAT-008, BR-CUS-015; rules: RULE-CAT-006, RULE-LOC-003; BAC-01, BAC-02, BAC-29, BAC-43 | Authorized catalog administrator. PG-CAT | Must Have, R1, Proposed | UBD-41, UBD-50 | Images appear in the set order; the last image of a published product cannot be removed. |
| FR-CAT-009 | **Archival instead of deletion.** The system shall archive, and not delete, a product or SKU referenced by any order, stock movement, payment, or refund, shall refuse to archive a SKU with active reservations or open orders, and shall keep archived items readable in historical records. *A Draft product without history may be deleted (SM-01).* | SRS-CAT-019, SRS-CAT-020; BR-CAT-001, BR-CAT-007, BR-ORD-006; rules: RULE-CAT-009, RULE-CAT-010, RULE-SKU-011; BAC-01, BAC-14 | Administrator. PG-CAT | Must Have, R1, Proposed | — | Deleting a SKU with an order is refused; archiving it is allowed only when no order is open. |
| FR-CAT-010 | **SKU purchasability.** The system shall treat a SKU as purchasable only while it is published, active, priced in USD, and has available online stock, and shall derive customer-facing availability only from available online stock. *Purchasability is a condition, not a product state (BA-005 DT-02).* | SRS-CAT-009, SRS-CAT-007; BR-CAT-005, BR-CAT-011, BR-INV-003, BR-SAL-006; rules: RULE-CART-002, RULE-CAT-004, RULE-CAT-011, RULE-CAT-012, RULE-INV-003, RULE-PRI-003; BAC-01, BAC-08, BAC-35 | System | Must Have, R1, Established Baseline | FR-INV-002 | A SKU with zero available online stock cannot be added to a cart even if physical retail stock exists. |
| FR-CAT-011 | **USD prices and price changes.** The system shall hold a non-negative USD price for each SKU, allow only authorized staff to change it, record who changed it, when, and the previous and new prices, and apply the change only to orders placed afterwards. | SRS-CUR-001, SRS-CUR-002, SRS-CUR-003; BR-ADM-002, BR-CUR-001, BR-ORD-007, BR-SAL-005, BR-SEC-005, BR-SEC-007; rules: RULE-PRI-001, RULE-PRI-003 to RULE-PRI-005, RULE-SKU-007; BAC-01, BAC-03, BAC-07, BAC-14, BAC-23, BAC-24 | Administrator. PG-PRC; audited | Must Have, R1, Established Baseline, payment-dependent | UBD-27 | An open cart shows the new price; an order placed before the change keeps the old one. |
| FR-CAT-012 | **Verified-purchase reviews.** The system shall accept a product rating or review only from a signed-in customer with a delivered or collected order containing that product. *Release 2; moderation and display rules undecided.* | SRS-CUS-015; BR-CUS-012; rules: RULE-CUS-011 | Registered customer. Account holder | Could Have, R2, Selected — Pending Formal Business Approval | UBD-38, UBD-62 | A customer without such an order cannot submit a review. |
| FR-CAT-013 | **Wishlist.** The system shall let a signed-in customer save products to a wishlist and return to them. *Release 2. A wishlist reserves nothing.* | SRS-CUS-016; BR-CUS-011; rules: — | Registered customer. Account holder | Could Have, R2, Proposed | UBD-38 | A saved product appears in the customer's wishlist in a later session. |

### 6.4 Module 04 — Inventory Management

The platform maintains only the online allocation; physical retail stock stays outside it (BA-005 Section 12.2). **Available online stock = sellable online stock − reserved online stock.** Reservation happens at order placement (SEL-07); deduction at dispatch or confirmed collection, once (SEL-09).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-INV-001 | **Single inventory location.** The system shall record all stock offered online against one identified inventory location in Release 1. *The location is an explicit attribute so that more can be added later (SRS-NFR-019).* | SRS-INV-001, SRS-NFR-019; BR-INV-001; rules: RULE-INV-001; BAC-08 | System | Must Have, R1, Proposed | UBD-32 | Every stock record names the location. |
| FR-INV-002 | **Online allocation quantities.** The system shall maintain for each SKU its sellable, reserved, damaged, and returned-awaiting-inspection online quantities, shall derive available online stock as sellable less reserved without storing it, and shall reject any operation that would make a quantity negative or make reserved exceed sellable. *Physical retail stock and over-the-counter sales are outside the platform (BA-005 Section 12.2).* | SRS-INV-002, SRS-INV-003, SRS-INV-004, SRS-INV-005; BR-INV-003, BR-INV-005, BR-INV-009, BR-INV-010, BR-INV-014; rules: RULE-INV-003 to RULE-INV-006, RULE-INV-012, RULE-INV-013, RULE-INV-021; BAC-08, BAC-21, BAC-30 | System | Must Have, R1, Selected — Pending Formal Business Approval | UBD-20, UBD-47, UBD-61 | Available equals sellable minus reserved after every operation; no operation leaves a negative quantity. |
| FR-INV-003 | **Stock movement history.** The system shall record every change to a maintained quantity as a stock movement giving the SKU, quantity, quantity category, change, reason, time, and the staff member or order that caused it, and shall correct a mistake only by a further movement. *Movements cannot be altered or deleted.* | SRS-INV-009, SRS-INV-010, SRS-DAT-002; BR-INV-006, BR-INV-013, BR-ORD-006, BR-PAY-011; rules: RULE-AUD-009, RULE-DAT-002, RULE-INV-007, RULE-INV-009, RULE-INV-010, RULE-INV-018; BAC-14, BAC-21, BAC-26 | System | Must Have, R1, Derived | — | Each operation in Section 7 produces the stated movements; an attempt to edit a movement is refused. |
| FR-INV-004 | **Quantities agree with movements.** The system shall keep each maintained quantity equal to its approved opening quantity plus and minus all later movements, and shall let authorized staff check that agreement for any SKU. *A disagreement is an integrity failure to be reported (SRS-NFR-039).* | SRS-INV-011; BR-INV-002, BR-INV-006; rules: RULE-INV-008; BAC-21, BAC-22 | Inventory Manager. PG-INV | Must Have, R1, Derived | FR-MIG-006 | For any SKU, replaying movements from the opening count gives the current quantities. |
| FR-INV-005 | **Stock visibility.** The system shall show authorized staff, for each SKU, its sellable, reserved, available, damaged, and returned-awaiting-inspection online quantities and its movements. | SRS-INV-020, SRS-ADM-003; BR-ADM-003, BR-INV-003; rules: RULE-INV-006, RULE-INV-015, RULE-INV-023; BAC-08, BAC-21 | Inventory Manager, Order Manager. PG-INV | Must Have, R1, Established Baseline | UBD-45, UBD-61 | The five quantities shown match the movement history. |
| FR-INV-006 | **Low-stock visibility.** The system shall show authorized staff the SKUs whose available online stock is at or below a level set for each SKU by the business. *No default level; a SKU without a level is not flagged.* | SRS-INV-019; BR-INV-011; rules: RULE-INV-020; BAC-27 | Inventory Manager. PG-INV | Should Have, R1, Proposed | — | A SKU falls into the list when available stock reaches its set level. |
| FR-INV-007 | **Allocation transfer.** The system shall change the online allocation only by an allocation transfer recording the SKU, quantity, direction, reason, requester, and the person who carried it out, and shall reject a transfer out that would take reserved units. *Expanded in OP-08.* | SRS-INV-006, SRS-INV-007; BR-INV-016; rules: RULE-INV-023, RULE-INV-024; BAC-30 | Inventory Manager, Store Staff. PG-TRF | Must Have, R1, Selected — Pending Formal Business Approval | UBD-61, OP-08 | A transfer out larger than available online stock is refused. |
| FR-INV-008 | **Allocation transfer authority.** The system shall allow allocation transfers to be requested and recorded only by staff authorized for them, and shall require a second person's approval when the business configures transfers as a sensitive operation. *Whether approval is needed is undecided (BA-003 SOD-08).* | SRS-INV-008; BR-INV-016, BR-SEC-005; rules: RULE-AUT-005, RULE-INV-023; BAC-23, BAC-30 | Inventory Manager, Store Staff, Business Owner. PG-TRF | Must Have, R1, Conditional | UBD-27, UBD-61, FR-STA-007 | A staff member without the permission cannot record a transfer. |
| FR-INV-009 | **Stock adjustment request.** The system shall let authorized staff request a stock adjustment to a quantity of a SKU, with its reason, and shall refuse a request without a reason. *Adjustments correct counts and record loss, damage found, or errors. They are not used for receiving, transfers, or returns, which have their own operations.* | SRS-INV-015; BR-INV-008, BR-SEC-009; rules: RULE-AUD-003, RULE-INV-015; BAC-21, BAC-23 | Inventory Manager. PG-ADJ | Must Have, R1, Established Baseline | UBD-45 | A request without a reason is refused; a request changes no quantity. |
| FR-INV-010 | **Stock adjustment approval and execution.** The system shall apply a stock adjustment only after approval by a person other than its executor, under FR-STA-007, and then as one stock movement. *Expanded in OP-09. Rejected requests change nothing.* | SRS-INV-016; BR-INV-008, BR-SEC-002; rules: RULE-AUT-006, RULE-INV-017; BAC-21, BAC-40 | Inventory Manager, Business Owner. PG-ADJ | Must Have, R1, Selected — Pending Formal Business Approval | UBD-27, UBD-45, FR-STA-007, OP-09 | An adjustment approved and executed by the same person is refused. |
| FR-INV-011 | **Adjustments that break reservations.** The system shall, when an approved reduction would leave sellable below reserved online stock, not apply the reduction, identify the orders whose reservations can no longer be met, and record them as order exceptions for staff to resolve. *The reduction is applied once the affected reservations are resolved, for example by cancellation (OP-03). This reconciles SRS-INV-005 with SRS-INV-017 (Section 12.2, finding 4); SRS-INV-017 was reworded to match in SRS-001 Version 1.1.* | SRS-INV-017, SRS-INV-005; BR-INV-005, BR-INV-008; rules: RULE-INV-004, RULE-INV-005, RULE-INV-016, RULE-ORD-015; BAC-08, BAC-21 | Inventory Manager, Order Manager. PG-ADJ | Must Have, R1, Derived | FR-ORD-011 | A reduction below reserved stock changes no quantity and produces exceptions naming the affected orders. |
| FR-INV-012 | **Physical count and discrepancy.** The system shall let authorized staff record a physical count of the online allocation for a SKU, show its difference from the recorded quantity, and correct the difference only through a stock adjustment. *Recording a count changes no quantity. While the discrepancy is open, authorized staff may place the SKU on sales hold (FR-INV-024, proposed). Consolidated behaviour: SRS-001 Section 30.3.* | SRS-INV-018; BR-INV-012; rules: RULE-INV-015, RULE-INV-019; BAC-22 | Inventory Manager. PG-INV; correction via PG-ADJ | Must Have, R1, Proposed | UBD-45, UBD-61, FR-INV-009 | A count differing from the record shows the difference and leaves quantities unchanged until an adjustment is approved. |
| FR-INV-013 | **Damaged stock.** The system shall hold damaged units outside sellable and available online stock and change damaged quantities only by recorded movements. *Sources of damaged stock: receiving (FR-SUP-002), inspection (FR-RET-010), adjustment (FR-INV-010).* | SRS-INV-012; BR-INV-009; rules: RULE-INV-012; BAC-21 | Inventory Manager. PG-INV | Must Have, R1, Established Baseline | — | Units recorded damaged never appear as available. |
| FR-INV-014 | **Returned goods held for inspection.** The system shall hold returned or recovered goods as returned awaiting inspection, outside sellable and available stock, and shall move them only through a recorded staff classification and never automatically. *Expanded in OP-07.* | SRS-INV-013, SRS-INV-014; BR-INV-010, BR-RET-005, BR-RET-006; rules: RULE-INV-013, RULE-INV-014, RULE-RET-006; BAC-21, BAC-39 | Inventory Manager. PG-INV | Must Have, R1, Established Baseline | UBD-20, OP-07 | Returned units stay unavailable until classified. |
| FR-INV-015 | **Reservation at order placement.** The system shall reserve every line of an order in full from available online stock in the same operation that creates the order, creating no order and no reservation if any line cannot be reserved in full, and shall reserve nothing for a cart. *Expanded in OP-01.* | SRS-INV-021, SRS-INV-022, SRS-INV-024; BR-INV-004, BR-INV-005, BR-SAL-013; rules: RULE-CART-007, RULE-CHK-014, RULE-RSV-001 to RULE-RSV-004; BAC-08, BAC-09, BAC-37 | System | Must Have, R1, Derived | UBD-56, OP-01 | Placement with one short line creates no order and leaves all quantities unchanged. |
| FR-INV-016 | **Competing reservations.** The system shall grant reservations to competing orders only while units are available, so that the total reserved for a SKU never exceeds its sellable online stock however close together the orders arrive. *Expanded in OP-02 and Section 8.* | SRS-INV-023; BR-INV-005; rules: RULE-INV-002, RULE-RSV-005; BAC-08 | System | Must Have, R1, Derived | OP-02 | With one unit left and two simultaneous placements, exactly one order is created. |
| FR-INV-017 | **Reservation ends once.** The system shall end each reservation exactly once, by consumption or by release, and shall reject any further attempt to end it. *Consumed and Released are terminal (SM-04).* | SRS-INV-025; BR-INV-004; rules: RULE-RSV-006; BAC-09 | System | Must Have, R1, Derived | — | A second release or a release after consumption changes nothing and is recorded as refused. |
| FR-INV-018 | **Release on cancellation.** The system shall release the reservations of an order cancelled before handover, making the units available again. *Part of OP-03.* | SRS-INV-026; BR-INV-004, BR-ORD-005; rules: RULE-CAN-003, RULE-CAN-010, RULE-RSV-007; BAC-09, BAC-18 | System | Must Have, R1, Established Baseline | OP-03 | After cancellation, available stock rises by the reserved quantity. |
| FR-INV-019 | **Release on unpaid expiry.** The system shall release the reservations of an order to be paid online that expires unpaid, and shall not release a reservation solely because a payment attempt failed while the order remains open. *Period: 15 minutes, selected conditionally on provider compatibility (FR-PAY-010).* | SRS-INV-027, SRS-INV-032; BR-INV-004, BR-PAY-009; rules: RULE-RSV-008 to RULE-RSV-010; BAC-09, BAC-12 | System | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-15, FR-PAY-010 | A failed attempt leaves the reservation active; expiry releases it once. |
| FR-INV-020 | **Offline-payment reservations.** The system shall reserve stock for cash-on-delivery and pay-at-pickup orders as for online-paid orders and shall not apply the online expiry period to them. *No holding period applies to accepted cash orders (UBD-15).* | SRS-INV-028; BR-INV-004; rules: RULE-RSV-009, RULE-RSV-013; BAC-09 | System | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-11, UBD-15 | A cash-on-delivery order keeps its reservation beyond the online expiry period. |
| FR-INV-021 | **Deduction at handover.** The system shall deduct an order line's units from sellable online stock and consume its reservation in one event, at dispatch for delivery and at confirmed collection for pickup, and only once per line, including when goods that did not come back are sent again. *Part of OP-04 and OP-05.* | SRS-INV-029, SRS-INV-030; BR-FUL-012, BR-INV-017; rules: RULE-RSV-011, RULE-RSV-012, RULE-RSV-016; BAC-17, BAC-38 | System | Must Have, R1, Selected — Pending Formal Business Approval | UBD-19, OP-04, OP-05 | Repeating a dispatch or collection confirmation changes no quantity. |
| FR-INV-022 | **Uncollected pickup reservations.** The system shall keep the reservation of an uncollected pickup order until authorized staff resolve the order, and shall not release it automatically. | SRS-INV-031; BR-FUL-013; rules: RULE-RSV-014; BAC-17 | System | Must Have, R1, Selected — Pending Formal Business Approval | FR-PUP-012 | A ready order uncollected for any length of time still holds its reservation. |
| FR-INV-023 | **Late payment does not oversell.** The system shall not restore an expired order unless all its lines can be reserved again, and shall never create an oversold order because a payment was verified after its reservation ended. *Handling of the money follows FR-PAY-014 (deferred).* | SRS-INV-033; BR-INV-005, BR-PAY-004; rules: RULE-INV-002, RULE-RSV-015; BAC-08, BAC-12 | System | Must Have, R1, Derived, payment-dependent | UBD-15, UBD-57, FR-PAY-014 | A payment verified after expiry, with stock gone, creates no reservation and raises a financial exception. |
| FR-INV-024 | **Sales hold during discrepancy.** The system shall let authorized staff place a SKU on sales hold, during which no new reservation is created for it and the storefront shows it as unavailable, and shall let them lift the hold, recording who did each and why. *Proposed operational control requiring Business Owner approval (SRS-001 Section 30, finding 03). Existing reservations are unchanged; the system does not choose which customers' orders are affected.* | SRS-INV-018, SRS-INV-017; BR-INV-008, BR-INV-012; rules: RULE-INV-016, RULE-INV-019; BAC-08, BAC-22 | Inventory Manager. PG-ADJ | Should Have (proposed control; SRS sources Must Have), R1, Proposed | UBD-45, FR-INV-012, NFR-INT-010 | A held SKU accepts no new order and shows as unavailable; existing reservations are unchanged; placing and lifting the hold appear in the audit record. |

**Worked examples.** One SKU, starting with sellable 10, reserved 0, available 10.

| Step | Event | Sellable | Reserved | Available | Returned awaiting inspection | Damaged | Requirement |
|---|---|---|---|---|---|---|---|
| 1 | Order A placed for 3 | 10 | 3 | 7 | 0 | 0 | FR-INV-015 |
| 2 | Order B placed for 2 | 10 | 5 | 5 | 0 | 0 | FR-INV-015 |
| 3 | Order B cancelled before handover | 10 | 3 | 7 | 0 | 0 | FR-INV-018 |
| 4 | Order A dispatched | 7 | 0 | 7 | 0 | 0 | FR-INV-021 |
| 5 | Order A dispatch recorded again | 7 | 0 | 7 | 0 | 0 | FR-INV-017 |
| 6 | Order A delivery fails; order cancelled; goods come back | 7 | 0 | 7 | 3 | 0 | FR-DLV-010 |
| 7 | Inspection: 2 sellable, 1 damaged | 9 | 0 | 9 | 0 | 1 | FR-RET-010 |
| 8 | Order C placed for 10 | refused | 0 | 9 | 0 | 1 | FR-INV-015 |

At step 8 no order is created, because 10 exceeds the 9 available.

### 6.5 Module 05 — Supplier and Goods Receiving

Release 1 records receipts without purchase orders (SRS-SUP-001). Supplier records and purchasing belong to Release 2 (BR-SUP-001).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-SUP-001 | **Goods receipt without purchase orders.** The system shall let authorized staff record goods received into the online allocation without a purchase order existing in the platform. *Purchase orders are not part of Release 1.* | SRS-SUP-001; BR-INV-007, BR-SUP-002; rules: RULE-SUP-001; BAC-20 | Inventory Manager. PG-INV | Must Have, R1, Established Baseline | — | A receipt can be recorded with no purchase order. |
| FR-SUP-002 | **Verified receipt quantities.** The system shall add received goods to sellable online stock only after staff record the counted quantity and condition, adding units found damaged to damaged stock. | SRS-SUP-002; BR-INV-007; rules: RULE-INV-011, RULE-SUP-003; BAC-20 | Inventory Manager. PG-INV | Must Have, R1, Established Baseline | — | Counted good units become sellable; damaged units become damaged stock. |
| FR-SUP-003 | **Goods receipt record and history.** The system shall record for every receipt what was received, how many, its source, when, and who received it, and shall let authorized staff view receipt history. *In Release 1 the source is recorded on the receipt; supplier records are Release 2 (FR-SUP-006).* | SRS-SUP-003; BR-INV-007, BR-SUP-003; rules: RULE-SUP-002; BAC-20 | Inventory Manager, Accountant. PG-INV | Should Have, R1, Proposed | — | Each receipt shows source, receiver, and time. |
| FR-SUP-004 | **Receiving discrepancies.** The system shall record with the receipt any difference between the counted quantity and the quantity the supplier stated. *The discrepancy does not change stock beyond the counted quantity.* | SRS-SUP-004; BR-INV-007; rules: RULE-SUP-004; BAC-20 | Inventory Manager. PG-INV | Must Have, R1, Proposed | — | A short delivery shows the stated and counted quantities and their difference. |
| FR-SUP-005 | **Receipt takes effect once.** The system shall increase stock once for one receipt and correct a receipt only by a further recorded entry. *Resubmitting a saved receipt creates no second increase.* | SRS-SUP-005; BR-INV-007; rules: RULE-SUP-005, RULE-SUP-006; BAC-20 | Inventory Manager. PG-INV | Must Have, R1, Derived | — | Submitting the same receipt twice increases stock once. |
| FR-SUP-006 | **Supplier records.** The system shall let authorized staff maintain supplier records. *Release 2, with purchasing records.* | SRS-SUP-006; BR-SUP-001; rules: RULE-SUP-007 | Inventory Manager. PG-INV | Should Have, R2, Proposed | — | A supplier can be recorded and chosen on a receipt. |

### 6.6 Module 06 — Customer Storefront

Mobile-first (SRS-NFR-025), Khmer by default, bilingual. No screens or layouts are defined.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-STO-001 | **Category browsing.** The system shall let any visitor browse published products by category. *Only published products appear (FR-CAT-006).* | SRS-CAT-001; BR-CAT-002, BR-SAL-001; rules: RULE-CAT-002; BAC-01, BAC-07 | Visitor. Public | Must Have, R1, Established Baseline | UBD-31 | Withdrawn and Draft products never appear. |
| FR-STO-002 | **Product search.** The system shall let a visitor search published products by text in Khmer or English, whichever the storefront is showing. *Matching rules are a design matter; Khmer text is handled under FR-LOC-010.* | SRS-CAT-002; BR-CAT-009; rules: RULE-LOC-001; BAC-01 | Visitor. Public | Should Have, R1, Established Baseline | UBD-41 | A Khmer search term finds products with that term in their Khmer content. |
| FR-STO-003 | **Filtering and sorting.** The system shall let a visitor narrow listings by category and maintained characteristics and change the order of listings. *Sort options are a design matter.* | SRS-CAT-003, SRS-CAT-004; BR-CAT-009; rules: RULE-SKU-005; BAC-01 | Visitor. Public | Should Have, R1, Proposed | UBD-31 | Filtering by a characteristic shows only matching products. |
| FR-STO-004 | **Product details and variant selection.** The system shall present each published product's information, images, variants, and the price and availability of each variant, and shall require a variant to be chosen before a product with variants can be added to a cart. | SRS-CAT-005, SRS-CAT-006; BR-CAT-001, BR-CAT-003, BR-CAT-005, BR-CAT-006, BR-CAT-008; rules: RULE-CART-003, RULE-CAT-006, RULE-CAT-007, RULE-CAT-011, RULE-SKU-007, RULE-SKU-008; BAC-01, BAC-02, BAC-29 | Visitor. Public | Must Have, R1, Established Baseline | UBD-41, UBD-50 | Adding a product with variants without choosing one is refused. |
| FR-STO-005 | **Availability indicators.** The system shall show availability derived only from available online stock, and shall keep a published product with no available stock visible with an out-of-stock indicator. | SRS-CAT-007, SRS-CAT-008; BR-CAT-005, BR-CAT-011, BR-INV-003; rules: RULE-CAT-011, RULE-CAT-012, RULE-INV-003; BAC-01, BAC-08, BAC-35 | Visitor. Public | Must Have, R1, Selected — Pending Formal Business Approval | FR-CAT-010 | A sold-out product remains visible, marked out of stock, and cannot be added. |
| FR-STO-006 | **Order tracking.** The system shall show the customer the current order, payment, and fulfillment states of their order separately, and the progress of its delivery or pickup. *Access through FR-ACC-007 or FR-ACC-009.* | SRS-ORD-012, SRS-FUL-009, SRS-FUL-031; BR-FUL-006, BR-FUL-008, BR-ORD-004; rules: RULE-DLV-007, RULE-ORD-009, RULE-PUP-004, RULE-PUP-009; BAC-13, BAC-15, BAC-16 | Registered customer, Guest customer. Account holder; verified guest | Must Have, R1, Established Baseline | UBD-12 | A dispatched cash-on-delivery order shows confirmed, awaiting payment, out for delivery. |
| FR-STO-007 | **Published customer policies.** The system shall publish the delivery, cancellation, return, and privacy policies in Khmer and English. *Content is the business's; several policies are undecided.* | SRS-CUS-020; BR-CUS-014; rules: RULE-CUS-012, RULE-LOC-003; BAC-33 | Visitor. Public | Must Have, R1, Selected — Pending Formal Business Approval | UBD-14, UBD-20, UBD-29, UBD-50 | Each policy is reachable in both languages before launch. |

### 6.7 Module 07 — Shopping Cart and Checkout

A cart reserves nothing and guarantees no price, stock, rate, or delivery charge (SEL-37). Authoritative validation and reservation happen at placement (OP-01).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-CHK-001 | **Add to cart.** The system shall let a visitor add a purchasable SKU to a cart with a quantity of at least one, increasing an existing line for the same SKU. *Adding reserves nothing (FR-INV-015). Validation: FR-CAT-010.* | SRS-SAL-001, SRS-SAL-002; BR-SAL-002; rules: RULE-CART-001 to RULE-CART-005; BAC-07 | Visitor. Public | Must Have, R1, Proposed | UBD-31 | Adding the same SKU twice gives one line with the summed quantity. |
| FR-CHK-002 | **Update and remove cart lines.** The system shall let a visitor change a line's quantity or remove it, treating zero as removal, and shall not accept a quantity above available online stock at that moment. *The check does not hold stock.* | SRS-SAL-003, SRS-SAL-004; BR-SAL-002, BR-SAL-006; rules: RULE-CART-005, RULE-CART-006; BAC-07, BAC-08 | Visitor. Public | Must Have, R1, Proposed | UBD-31 | A quantity above available stock is refused with the available quantity stated. |
| FR-CHK-003 | **Cart reflects current conditions.** The system shall show each cart line at the current price and purchasability, with the currency of every amount, mark lines that can no longer be bought, and exclude them from checkout. | SRS-SAL-005, SRS-SAL-009; BR-CUR-007, BR-SAL-005, BR-SAL-008, BR-SAL-013; rules: RULE-CART-008, RULE-CART-009, RULE-CUR-010, RULE-PRI-006; BAC-07, BAC-26, BAC-37 | Visitor. Public | Must Have, R1, Derived | UBD-54 | After a price change the cart shows the new price; a withdrawn SKU is marked and excluded. |
| FR-CHK-004 | **Cart persistence and recovery.** The system shall keep a cart across interrupted sessions and, when the cart is resumed or checked out, recheck price, purchasability, stock, exchange rate, and delivery charge without honouring earlier values. *Expanded in OP-11.* | SRS-SAL-006, SRS-SAL-007; BR-SAL-005, BR-SAL-006, BR-SAL-013; rules: RULE-CART-007, RULE-CART-010, RULE-CART-011; BAC-07, BAC-08, BAC-37 | Visitor. Public | Should Have, R1, Selected — Pending Formal Business Approval | UBD-58, OP-11 | A resumed cart shows current prices; nothing was held for it. |
| FR-CHK-005 | **Cart retention and sign-in merge.** The system shall apply the cart retention period and the guest-cart sign-in behaviour the business approves. *No period or merge rule is assumed until decided.* | SRS-SAL-008; BR-SAL-013; rules: RULE-CART-011; BAC-37 | Visitor. Public | Should Have, R1, Conditional | UBD-58 | Configured retention is applied once decided. |
| FR-CHK-006 | **Guest and registered checkout.** The system shall let a customer check out as a guest or signed in, offering a signed-in customer their saved details. | SRS-SAL-010, SRS-CUS-009; BR-CUS-002, BR-SAL-003, BR-SAL-004; rules: RULE-CHK-001, RULE-GST-001, RULE-GST-003; BAC-04, BAC-05 | Registered customer, Guest customer. Public; account holder | Must Have, R1, Established Baseline | — | Both routes reach order confirmation. |
| FR-CHK-007 | **Customer information at checkout.** The system shall require the contact details needed to fulfill and support the order, in forms used in Cambodia, and shall collect no personal information beyond what the order needs. *Which contact detail is mandatory depends on the notification channel.* | SRS-SAL-011, SRS-CUS-021, SRS-LOC-011; BR-CUS-003, BR-CUS-005, BR-LOC-007; rules: RULE-CHK-002, RULE-CUS-010, RULE-GST-002, RULE-LOC-010; BAC-04, BAC-10, BAC-32 | Registered customer, Guest customer | Must Have, R1, Proposed | UBD-13, UBD-25, UBD-29 | An order without the required contact detail is not placed. |
| FR-CHK-008 | **Fulfillment method selection.** The system shall require exactly one fulfillment method, home delivery or in-store pickup, for each order. | SRS-SAL-012; BR-SAL-009; rules: RULE-CHK-006; BAC-10 | Registered customer, Guest customer | Must Have, R1, Established Baseline | — | An order cannot be placed without, or with both, methods. |
| FR-CHK-009 | **Delivery address and service area.** The system shall require a delivery address for a delivery order and place it only for an address within the service area the business configures, initially Phnom Penh. *Exception: address outside the area is refused with pickup offered as an alternative.* | SRS-SAL-013; BR-FUL-001, BR-SAL-009; rules: RULE-CHK-003, RULE-CHK-004, RULE-DLV-002; BAC-10, BAC-15 | Registered customer, Guest customer | Must Have, R1, Selected — Pending Formal Business Approval | UBD-13, FR-DLV-001 | An address outside the configured area cannot be used for delivery. |
| FR-CHK-010 | **Pickup location.** The system shall require a pickup order to identify its pickup location. *One location in Release 1 (FR-INV-001); details undecided.* | SRS-SAL-014; BR-FUL-002, BR-SAL-009; rules: RULE-CHK-005, RULE-PUP-002; BAC-10, BAC-16 | Registered customer, Guest customer | Must Have, R1, Conditional | UBD-32, FR-PUP-002 | A pickup order records its location. |
| FR-CHK-011 | **Fulfillment estimate.** The system shall show before confirmation the delivery or pickup estimate configured by staff, presented as an estimate. *No estimate is invented; if none is configured, none is shown.* | SRS-SAL-015; BR-FUL-015; rules: RULE-DLV-015, RULE-PUP-012; BAC-41 | Registered customer, Guest customer | Should Have, R1, Selected — Pending Formal Business Approval | UBD-33, UBD-63, FR-DLV-014 | The configured estimate appears, labelled as an estimate. |
| FR-CHK-012 | **Payment methods by fulfillment method.** The system shall offer only the payment methods approved for the chosen fulfillment method and refuse any other combination. *Payment-dependent (Module 17).* | SRS-SAL-016; BR-SAL-010; rules: RULE-CHK-007, RULE-PAY-001; BAC-11 | Registered customer, Guest customer | Must Have, R1, Conditional, payment-dependent | UBD-11, FR-PAY-001 | Cash on delivery is not offered for pickup. |
| FR-CHK-013 | **Order total presentation.** The system shall show before confirmation the full amount to pay, its components, and its currency, and shall place an order whose amounts match exactly what was shown. *Tax treatment and currency presentation are undecided.* | SRS-SAL-019; BR-CUR-005, BR-SAL-008; rules: RULE-CHK-009, RULE-CUR-014, RULE-PRI-009 to RULE-PRI-011; BAC-03, BAC-07 | Registered customer, Guest customer | Must Have, R1, Established Baseline | UBD-14, UBD-22, UBD-54, FR-CHK-014 | The placed order's total equals the confirmed total. |
| FR-CHK-014 | **Delivery charge.** The system shall determine and show the delivery charge by the delivery pricing the business approves, and shall not treat an undecided charge as zero. *Until pricing is decided, delivery checkout cannot be finalized.* | SRS-SAL-020; BR-SAL-008; rules: RULE-CHK-010, RULE-PRI-012; BAC-07 | Registered customer, Guest customer | Must Have, R1, Conditional | UBD-14 | With no pricing configured, a delivery order cannot be confirmed with a zero charge. |
| FR-CHK-015 | **Authoritative validation at placement.** The system shall verify each price, purchasability, and charge against current recorded values at the moment of placement, ignore any amount supplied by the customer's device, and require the customer to confirm a changed total before placing the order. *Part of OP-01.* | SRS-SAL-017, SRS-SAL-018; BR-SAL-005, BR-SAL-008; rules: RULE-CHK-008, RULE-PRI-002, RULE-PRI-007, RULE-PRI-008; BAC-07 | System | Must Have, R1, Derived | OP-01 | A tampered price is ignored; a changed total requires reconfirmation. |
| FR-CHK-016 | **Terms acceptance.** The system shall require acceptance of terms or policies before placement where approved policies or law require it. | SRS-SAL-025; BR-CUS-014; rules: RULE-CHK-012; BAC-33 | Registered customer, Guest customer | Must Have, R1, Conditional | UBD-29 | When required, placement without acceptance is refused. |
| FR-CHK-017 | **Order submission.** The system shall place an order only on the customer's explicit confirmation after the validation of FR-CHK-015, and create it with its reservations in one operation. *Expanded in OP-01.* | SRS-SAL-021, SRS-ORD-001; BR-ORD-001, BR-SAL-001; rules: RULE-CHK-008, RULE-CHK-015, RULE-ORD-002; BAC-07, BAC-13 | Registered customer, Guest customer | Must Have, R1, Established Baseline | OP-01 | No order exists before explicit confirmation. |
| FR-CHK-018 | **Duplicate submission prevention.** The system shall create at most one order from one purchase attempt however many times it is submitted, returning the existing order to repeated submissions. *Part of OP-01 and Section 8.* | SRS-SAL-022, SRS-NFR-014; BR-PAY-007, BR-SAL-011; rules: RULE-CHK-011, RULE-NOT-006, RULE-ORD-002, RULE-PAY-009, RULE-SUP-006; BAC-12 | System | Must Have, R1, Derived | OP-01 | Submitting the same attempt twice yields one order reference. |
| FR-CHK-019 | **Interrupted or failed checkout.** The system shall leave no order, reservation, or charge from a checkout that is interrupted before confirmation or cannot be completed, and shall tell the customer why an order could not be placed. *Includes unavailability of an external service.* | SRS-SAL-023, SRS-SAL-024, SRS-INT-005; BR-NOT-008, BR-PAY-004, BR-SAL-001, BR-SAL-006; rules: RULE-CHK-013, RULE-CHK-014, RULE-NOT-007; BAC-07, BAC-08, BAC-12, BAC-17 | System | Must Have, R1, Derived | — | After an interrupted checkout, stock and orders are unchanged. |
| FR-CHK-020 | **No discounts in Release 1.** The system shall charge each SKU at its current price with no discount in Release 1. *Promotions belong to a later release.* | SRS-SAL-026; BR-SAL-005, BR-SAL-012; rules: RULE-PRM-001; BAC-07 | System | Must Have, R1, Derived | — | No discount can be applied to an order. |

### 6.8 Module 08 — Order Management

Order states follow SM-02. Payment, reservation, fulfillment, return, and refund states are separate (FR-ORD-006).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-ORD-001 | **Order creation and unique reference.** The system shall create each order with a unique reference, never reused, that customers and staff can quote. *Created only by FR-CHK-017.* | SRS-ORD-002, SRS-DAT-001; BR-CAT-004, BR-ORD-002, BR-PAY-005, BR-SAL-007; rules: RULE-DAT-001, RULE-ORD-001, RULE-PAY-005; BAC-07, BAC-13, BAC-26, BAC-29 | System | Must Have, R1, Derived | FR-CHK-017 | No two orders share a reference, including cancelled and expired orders. |
| FR-ORD-002 | **Order snapshots.** The system shall keep with each order, as they were at placement, each line's product name, SKU, unit price, and quantity, and the order's currency, exchange rate applied, language, contact details, address, and total with its components, unaffected by later changes to the catalog, prices, rate, or profile. | SRS-ORD-003, SRS-ORD-004, SRS-ORD-005, SRS-ORD-006; BR-CUR-006, BR-ORD-007; rules: RULE-CUR-007, RULE-CUR-011, RULE-CUS-007, RULE-LOC-007, RULE-ORD-004 to RULE-ORD-007, RULE-PRI-005, RULE-PRI-014, RULE-SKU-012; BAC-14 | System | Must Have, R1, Derived, payment-dependent | UBD-10 | Renaming a product or changing a price leaves placed orders unchanged. |
| FR-ORD-003 | **Order confirmation outcome.** The system shall show the customer, immediately after placement, a confirmation with the order reference and the order's states. *The notification is separate (FR-NOT-001).* | SRS-ORD-007; BR-SAL-007; rules: RULE-NOT-001; BAC-07 | Registered customer, Guest customer | Must Have, R1, Established Baseline | UBD-25 | Placement ends on a page showing the order reference. |
| FR-ORD-004 | **Order lifecycle.** The system shall move each order only through the states and transitions of SM-02 and shall refuse any other transition, including any change to a Completed, Cancelled, or Expired order. *Later returns and refunds are recorded against the order without changing its state.* | SRS-ORD-008, SRS-ORD-014; BR-ORD-003; rules: RULE-ORD-008, RULE-ORD-014; BAC-13 | System | Must Have, R1, Derived | UBD-56 | Placed to In fulfillment directly is refused; a Completed order cannot be cancelled. |
| FR-ORD-005 | **Confirmation rule.** The system shall confirm an order to be paid online when its payment is verified, and a cash-on-delivery or pay-at-pickup order when it is placed. *Whether offline orders need a check before confirmation is undecided.* | SRS-ORD-009; BR-ORD-003, BR-PAY-004; rules: RULE-ORD-003; BAC-12, BAC-13 | System | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-56, FR-PAY-003 | A cash-on-delivery order is Confirmed at placement with payment Awaiting payment. |
| FR-ORD-006 | **Independent lifecycles.** The system shall hold the order, payment, reservation, fulfillment, return, and refund states separately, change each only by its own events, and show the order, payment, and fulfillment states separately to customers and staff. *No combined status is stored or derived (BA-005 Section 32.0).* | SRS-ORD-010, SRS-ORD-012; BR-ORD-004, BR-PAY-006; rules: RULE-ORD-009, RULE-REF-008; BAC-13 | System | Must Have, R1, Established Baseline, payment-dependent | UBD-11 | A paid order awaiting preparation shows Paid and Awaiting preparation as separate states. |
| FR-ORD-007 | **State change history.** The system shall record for every order, payment, and fulfillment state change when it happened and the person or event that caused it. | SRS-ORD-011; BR-ORD-003, BR-SEC-006; rules: RULE-AUD-001, RULE-ORD-010; BAC-13, BAC-24 | System | Must Have, R1, Derived | — | Each order shows a complete, time-ordered history of its state changes. |
| FR-ORD-008 | **Order completion.** The system shall mark an order Completed only when delivery or collection is confirmed and payment has been received. | SRS-ORD-013; BR-ORD-009; rules: RULE-ORD-012; BAC-16 | System | Must Have, R1, Established Baseline | — | A delivered cash-on-delivery order without recorded collection is not Completed. |
| FR-ORD-009 | **No modification and full fulfillment.** The system shall not allow the lines, quantities, fulfillment method, or address of a placed order to be edited, and shall fulfill orders only in full, until the business approves policies for modification and partial fulfillment. *A customer needing a change cancels and reorders, subject to FR-RET-001.* | SRS-ORD-015, SRS-INV-034; BR-ORD-003, BR-ORD-008; rules: RULE-ORD-011, RULE-ORD-016, RULE-RSV-017; BAC-13, BAC-15 | Order Manager | Must Have, R1, Conditional | UBD-56 | Editing a placed order's quantity is refused; dispatch covers all lines. |
| FR-ORD-010 | **Order retention and search.** The system shall keep every order in every state and let authorized staff find orders by reference, customer, date, and state. | SRS-ORD-016, SRS-ORD-017; BR-ADM-004, BR-ORD-006; rules: RULE-ORD-013; BAC-13, BAC-14 | Order Manager, Customer Support Representative. PG-ORD; PG-SUP | Must Have, R1, Established Baseline | UBD-29 | An expired order from any earlier date can be found by its reference. |
| FR-ORD-011 | **Order exceptions.** The system shall let an order that cannot proceed normally be flagged as an exception, assigned to responsible staff, and resolved with a record of the action taken. *Raised automatically by FR-INV-011 and FR-PAY-014, or by staff.* | SRS-ORD-018; BR-ORD-010; rules: RULE-ORD-015; BAC-17 | Order Manager. PG-ORD | Should Have, R1, Proposed | UBD-19 | A flagged order appears in the exceptions list until resolved, with its resolution recorded. |
| FR-ORD-012 | **Routing and order administration.** The system shall route each confirmed order to the delivery or pickup lifecycle of its chosen method and let authorized staff progress it only through permitted transitions. | SRS-ORD-019, SRS-ADM-004; BR-ADM-004, BR-ORD-008; rules: RULE-ORD-008, RULE-ORD-016; BAC-13, BAC-15 | Order Manager. PG-ORD | Must Have, R1, Established Baseline | UBD-56 | A confirmed pickup order appears only in the pickup preparation list. |

### 6.9 Module 09 — Home Delivery

Delivery covers Phnom Penh initially; assignment is manual to own staff or third-party providers (SEL-11, SEL-12, SEL-14). Delivery pricing is undecided (SEL-13, UBD-14). No provider, pricing, automatic assignment, tracking, or delivery application is assumed.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-DLV-001 | **Delivery service and area.** The system shall support home delivery within the service area, and let authorized staff maintain that area, initially Phnom Penh. *How the area is defined is undecided. Changes are audited.* | SRS-FUL-001, SRS-FUL-002; BR-ADM-009, BR-FUL-001; rules: RULE-AUT-013, RULE-DLV-001, RULE-DLV-002; BAC-15, BAC-24 | Administrator. PG-SET | Must Have, R1, Selected — Pending Formal Business Approval | UBD-12, UBD-13, UBD-27 | A changed area applies to orders placed afterwards only. |
| FR-DLV-002 | **Delivery preparation.** The system shall list confirmed delivery orders awaiting preparation and record an order as Prepared only when all its items are picked, with an optional packed record. *Packing is recorded only where the business uses it.* | SRS-FUL-003, SRS-FUL-004; BR-FUL-003, BR-FUL-004; rules: RULE-DLV-003, RULE-DLV-004; BAC-15 | Order Manager. PG-FUL | Must Have, R1, Proposed | — | An order cannot be marked Prepared with an unpicked line. |
| FR-DLV-003 | **Manual delivery assignment.** The system shall let authorized staff assign each prepared delivery order manually to one delivery party, own delivery staff or a third-party provider, and change the assignment before dispatch. *No automatic assignment, tracking, or delivery application in Release 1.* | SRS-FUL-005; BR-FUL-005; rules: RULE-DLV-005; BAC-15 | Order Manager. PG-FUL | Must Have, R1, Selected — Pending Formal Business Approval | UBD-12, FR-DLV-004 | Dispatch is refused for an unassigned order. |
| FR-DLV-004 | **Delivery parties.** The system shall let authorized staff maintain the business's own delivery staff and third-party providers available for assignment, without requiring them to hold platform accounts. *Providers are not selected.* | SRS-FUL-006; BR-FUL-001, BR-FUL-005; rules: RULE-DLV-005, RULE-DLV-014; BAC-15 | Order Manager, Administrator. PG-FUL | Must Have, R1, Conditional | UBD-12, UBD-19 | A delivery party without a platform account can be assigned. |
| FR-DLV-005 | **Dispatch and deduction.** The system shall record dispatch only for an order that is Confirmed, Prepared, Assigned, and, if paid online, Paid, and at that moment deduct its units and consume its reservations once. *Expanded in OP-04.* | SRS-FUL-007, SRS-FUL-008; BR-FUL-005, BR-INV-017, BR-PAY-004; rules: RULE-DLV-006, RULE-PAY-017, RULE-RSV-011; BAC-12, BAC-15, BAC-38 | Order Manager. PG-FUL | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-11, OP-04 | Dispatch of an unpaid online order is refused; a repeated dispatch changes nothing. |
| FR-DLV-006 | **Delivery progress.** The system shall record each delivery's progress through the states of SM-05 and show it to authorized staff and the customer. | SRS-FUL-009; BR-FUL-006; rules: RULE-DLV-007; BAC-15 | Order Manager. PG-FUL | Should Have, R1, Established Baseline | UBD-12 | The customer sees Out for delivery after dispatch. |
| FR-DLV-007 | **Delivery confirmation.** The system shall record an order as Delivered only when authorized staff confirm it and, for cash on delivery, the collection of the amount due is recorded. *Collection recording is payment-dependent (FR-PAY-012).* | SRS-FUL-010, SRS-FUL-011; BR-FUL-007, BR-PAY-002; rules: RULE-DLV-008, RULE-DLV-009, RULE-PAY-014; BAC-11, BAC-15 | Order Manager. PG-FUL | Must Have, R1, Conditional | UBD-12, UBD-19, FR-PAY-012 | A cash-on-delivery order without recorded collection cannot be confirmed delivered. |
| FR-DLV-008 | **Failed delivery and review.** The system shall record a failed delivery attempt with its reason and require authorized staff to review it and either reschedule the delivery or cancel the order. *Expanded in OP-06.* | SRS-FUL-012, SRS-FUL-013; BR-FUL-012; rules: RULE-CAN-007, RULE-DLV-011; BAC-17 | Order Manager. PG-FUL | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-19, UBD-21, OP-06 | A failed attempt without a reason is refused; it stays in the review list until decided. |
| FR-DLV-009 | **Rescheduling limits.** The system shall apply to rescheduled deliveries the attempt limits and cost treatment the business approves. *None assumed until decided.* | SRS-FUL-014; BR-FUL-012; rules: RULE-DLV-012; BAC-17 | Order Manager. PG-FUL | Must Have, R1, Conditional | UBD-19 | Once a limit is configured, a further attempt beyond it is refused. |
| FR-DLV-010 | **Returned packages.** The system shall record goods that come back from a failed delivery by a movement into returned awaiting inspection and never restore them to sellable stock automatically. *Part of OP-06; inspection under OP-07.* | SRS-FUL-015; BR-FUL-012, BR-INV-010; rules: RULE-DLV-013, RULE-RSV-016; BAC-17, BAC-21 | Inventory Manager. PG-INV | Must Have, R1, Selected — Pending Formal Business Approval | UBD-19, OP-07 | Returned goods appear as returned awaiting inspection, not available. |
| FR-DLV-011 | **Delivery party reports.** The system shall let authorized staff record a delivery party's report of the outcome and of cash collected, in the form the approved delivery arrangement defines. | SRS-FUL-016; BR-FUL-007, BR-PAY-012; rules: RULE-DLV-010, RULE-DLV-014; BAC-15, BAC-26 | Order Manager, Accountant. PG-FUL; PG-PAY | Must Have, R1, Conditional | UBD-12, UBD-19 | A recorded report names the party, outcome, and amount. |
| FR-DLV-012 | **Fulfillment administration.** The system shall give authorized staff lists of delivery and pickup orders by fulfillment state, from awaiting preparation to completion. | SRS-ADM-006; BR-ADM-006; rules: RULE-DLV-005, RULE-PUP-009; BAC-15 | Order Manager. PG-FUL | Must Have, R1, Established Baseline | UBD-12 | Each order appears in exactly one fulfillment list. |
| FR-DLV-013 | **Delivery provider integration.** The system shall exchange bookings and tracking with third-party delivery providers where the business decides to integrate them. *Release 2.* | SRS-INT-006; BR-FUL-014; rules: — | System | Could Have, R2, Proposed | UBD-12 | Integration is not part of Release 1. |
| FR-DLV-014 | **Fulfillment estimates.** The system shall let authorized staff maintain the delivery and pickup readiness estimates shown at checkout. *No values are assumed.* | SRS-SAL-015; BR-FUL-015; rules: RULE-DLV-015, RULE-PUP-012; BAC-41 | Administrator. PG-SET | Should Have, R1, Selected — Pending Formal Business Approval | UBD-33, UBD-63 | A changed estimate appears at checkout for later orders. |

### 6.10 Module 10 — Store Pickup

Each pickup order has a unique code (SEL-16). No automatic collection deadline applies (SEL-17); the customer is notified and authorized staff then review uncollected orders (SEL-18).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-PUP-001 | **Pickup orders.** The system shall support in-store pickup of orders at the pickup location. | SRS-FUL-017; BR-FUL-002; rules: RULE-PUP-001, RULE-PUP-002; BAC-16 | System | Must Have, R1, Established Baseline | UBD-32 | A pickup order follows SM-06. |
| FR-PUP-002 | **Pickup location information.** The system shall let authorized staff maintain the pickup location details and collection hours shown to customers. *Details undecided.* | SRS-FUL-018; BR-FUL-002, BR-NOT-005; rules: RULE-PUP-002, RULE-PUP-005; BAC-16 | Administrator. PG-SET | Must Have, R1, Conditional | UBD-25, UBD-32, UBD-33 | Changed hours appear to customers and in ready-for-pickup messages. |
| FR-PUP-003 | **Pickup preparation.** The system shall list confirmed pickup orders awaiting preparation and let staff record items as set aside. | SRS-FUL-019; BR-FUL-008; rules: RULE-PUP-003; BAC-16 | Order Manager, Store Staff. PG-FUL | Must Have, R1, Established Baseline | UBD-47 | Set-aside lines are recorded per order. |
| FR-PUP-004 | **Ready for pickup.** The system shall mark an order Ready for pickup only when all its items are set aside and, for an online-paid order, its payment is Paid. *Triggers FR-NOT-005.* | SRS-FUL-020; BR-FUL-008; rules: RULE-PAY-017, RULE-PUP-004; BAC-16 | Order Manager, Store Staff. PG-FUL | Must Have, R1, Derived, payment-dependent | UBD-11, FR-NOT-005 | An order with an item not set aside cannot be marked ready. |
| FR-PUP-005 | **Pickup code.** The system shall issue each pickup order a unique pickup code, give it to the customer, and not let the code give access to any account, personal information, or other order. *Code format is a design matter.* | SRS-FUL-021, SRS-FUL-023; BR-FUL-010, BR-SEC-010; rules: RULE-PUP-007, RULE-PUP-013; BAC-06, BAC-16 | System | Must Have, R1, Selected — Pending Formal Business Approval | — | No two open orders share a code; the code alone opens nothing in the storefront. |
| FR-PUP-006 | **Code verification and collection.** The system shall confirm collection only after authorized staff verify the pickup code against the order, and shall then deduct the units and consume the reservations once, rejecting a code for an order already collected. *Expanded in OP-05.* | SRS-FUL-022, SRS-FUL-024, SRS-FUL-026; BR-FUL-010, BR-FUL-011, BR-INV-017; rules: RULE-PUP-006, RULE-PUP-007, RULE-PUP-009, RULE-RSV-011; BAC-16, BAC-38 | Store Staff, Order Manager. PG-PUP | Must Have, R1, Selected — Pending Formal Business Approval | UBD-47, OP-05 | A second collection of the same order is refused and changes no stock. |
| FR-PUP-007 | **Payment before handover.** The system shall not confirm collection until online payment is Paid or the payment at pickup is recorded. *Payment-dependent.* | SRS-FUL-025; BR-FUL-011, BR-PAY-003; rules: RULE-PAY-015, RULE-PUP-008; BAC-11, BAC-16 | Store Staff. PG-PUP | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-47, FR-PAY-012 | Collection of an unpaid pay-at-pickup order is refused until payment is recorded. |
| FR-PUP-008 | **Pickup progress.** The system shall record each pickup order's progress through the states of SM-06 and show it to staff and the customer. | SRS-FUL-031; BR-FUL-008, BR-ORD-004; rules: RULE-PUP-004, RULE-PUP-009; BAC-13, BAC-16 | Order Manager. PG-FUL | Must Have, R1, Established Baseline | — | The customer sees Ready for pickup once marked. |
| FR-PUP-009 | **Uncollected order visibility.** The system shall list ready pickup orders not yet collected, with how long each has waited, ordered by waiting time. *Visibility only; no threshold triggers any action. Staff alerts follow FR-ADM-003. Version 1.1: a configurable waiting level may highlight orders for review and raise an FR-ADM-003 alert; it is unset by default, its value needs Business Owner approval, and it never cancels an order or releases a reservation (SRS-001 Section 30, finding 08).* | SRS-FUL-027; BR-FUL-013; rules: RULE-PUP-010; BAC-17 | Order Manager. PG-FUL | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-21, FR-ADM-003 | An order ready for any time is listed with its waiting time. |
| FR-PUP-010 | **No automatic pickup cancellation.** The system shall not cancel an uncollected pickup order automatically or on any time threshold. | SRS-FUL-028; BR-FUL-013; rules: RULE-PUP-010, RULE-RSV-014; BAC-17 | System | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-21 | No elapsed time alone changes an uncollected order's state. |
| FR-PUP-011 | **Uncollected reminders.** The system shall let authorized staff send an uncollected-order reminder and record that it was sent and by whom. *Whether the first reminder moves the order to Uncollected (SM-06) needs clarification (Section 12.2, finding 2; proposed amendment BA-A04).* | SRS-FUL-029; BR-FUL-013; rules: RULE-PUP-010; BAC-17 | Order Manager, Customer Support Representative. PG-FUL | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-21, UBD-25, FR-NOT-008 | Each reminder appears in the order history with sender and time. |
| FR-PUP-012 | **Uncollected order review.** The system shall let authorized staff review an uncollected order and record their decision, including cancellation that releases its reservation and moves it to Returned to stock. | SRS-FUL-030, SRS-INV-031; BR-FUL-013; rules: RULE-PUP-010, RULE-RSV-014; BAC-17 | Order Manager. PG-CAN | Must Have, R1, Selected — Pending Formal Business Approval, payment-dependent | UBD-21, FR-RET-004 | Cancelling after review releases the reservation once. |

### 6.11 Module 11 — Cancellation and Returns

Customers may request cancellation before dispatch or collection; staff decide (SEL-25). Basic returns with inspection are in Release 1 (SEL-26). No return period (SEL-27), fee, or refund deadline is assumed.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-RET-001 | **Cancellation request.** The system shall let a customer or verified guest request cancellation of their order until it is dispatched or collected. *Expanded in OP-03.* | SRS-ORD-020, SRS-CUS-012; BR-CUS-008, BR-ORD-011; rules: RULE-CAN-002, RULE-GST-003, RULE-GST-008; BAC-06, BAC-18 | Registered customer, Guest customer. Account holder; verified guest | Must Have, R1, Proposed | OP-03 | A request can be submitted while the order is Confirmed. |
| FR-RET-002 | **A request changes nothing.** The system shall leave the order, its reservations, and its payment unchanged by a cancellation request until authorized staff approve it. | SRS-ORD-021; BR-ORD-011; rules: RULE-CAN-011; BAC-18 | System | Should Have, R1, Selected — Pending Formal Business Approval | — | A pending request leaves stock and states unchanged. |
| FR-RET-003 | **No request after handover.** The system shall refuse a cancellation request for an order already dispatched or collected and direct the customer to the return route. | SRS-ORD-022; BR-ORD-005, BR-ORD-011; rules: RULE-CAN-006, RULE-CAN-007; BAC-18 | System | Should Have, R1, Selected — Pending Formal Business Approval | UBD-19, UBD-20, FR-RET-007 | A request on an Out for delivery order is refused with return guidance. |
| FR-RET-004 | **Cancellation decision.** The system shall let authorized staff approve or reject a cancellation request, or cancel an order on their own decision before handover or after a failed delivery, recording who decided, when, and why. *Expanded in OP-03 and OP-06. A customer request applies only before handover (FR-RET-003); cancelling after a failed delivery is a staff resolution of the failed delivery that restores no stock (FR-RET-005, FR-DLV-010).* | SRS-ORD-023; BR-ORD-005; rules: RULE-CAN-001, RULE-CAN-002, RULE-CAN-008; BAC-18 | Order Manager. PG-CAN | Must Have, R1, Selected — Pending Formal Business Approval | OP-03 | A decision without a reason is refused. |
| FR-RET-005 | **Effects of cancellation.** The system shall, on cancellation before handover, release the order's reservations and mark its fulfillment Cancelled; and, on cancellation after a failed delivery, leave the consumed reservation unchanged and handle the goods by FR-DLV-010. | SRS-ORD-024, SRS-INV-026; BR-INV-004, BR-ORD-005; rules: RULE-CAN-003, RULE-CAN-010, RULE-RSV-007; BAC-09, BAC-18 | System | Must Have, R1, Selected — Pending Formal Business Approval | OP-03, OP-06 | Before handover, available stock rises; after a failed delivery, stock changes only through inspection. |
| FR-RET-006 | **Cancelling a paid order.** The system shall raise a refund request for the amount paid when a paid order is cancelled, without paying any money through the cancellation. *Refund execution is deferred (Module 17).* | SRS-ORD-025; BR-ORD-005, BR-PAY-008; rules: RULE-CAN-004, RULE-CAN-005; BAC-18, BAC-19 | System | Must Have, R1, Conditional, payment-dependent | UBD-21, UBD-44, FR-PAY-019 | Cancelling a paid order creates one refund request in Requested. |
| FR-RET-007 | **Return request.** The system shall let a customer, a verified guest, or staff on the customer's behalf record a return request against a delivered or collected order, for no more units of a line than were supplied and not already returned. | SRS-RET-001, SRS-RET-002; BR-RET-001; rules: RULE-RET-001, RULE-RET-004; BAC-39 | Registered customer, Guest customer, Customer Support Representative. Account holder; verified guest; PG-SUP | Should Have, R1, Selected — Pending Formal Business Approval | UBD-20 | A request for more units than supplied is refused. |
| FR-RET-008 | **Return decision and eligibility.** The system shall let authorized staff approve or reject a return request with a reason, assessed against the eligibility conditions and period the business approves, and apply no eligibility period until one is approved. *No return window is assumed.* | SRS-RET-003, SRS-RET-004; BR-RET-002; rules: RULE-RET-002, RULE-RET-003; BAC-33 | Order Manager, Customer Support Representative. PG-RET | Must Have, R1, Conditional, payment-dependent | UBD-20, UBD-21, UBD-27 | With no period configured, no request is refused for lateness. |
| FR-RET-009 | **Returned goods receipt.** The system shall record receipt of returned goods by a movement into returned awaiting inspection. | SRS-RET-005; BR-INV-010, BR-RET-006; rules: RULE-INV-013, RULE-RET-006; BAC-21 | Inventory Manager. PG-INV | Must Have, R1, Established Baseline | UBD-20 | Received units appear as returned awaiting inspection. |
| FR-RET-010 | **Inspection and classification.** The system shall require each returned unit to be inspected, its condition recorded, and classified as sellable or damaged before any stock is restored, and then move it accordingly. *Expanded in OP-07.* | SRS-RET-006; BR-RET-005; rules: RULE-INV-014, RULE-RET-005, RULE-RET-006; BAC-39 | Inventory Manager. PG-INV | Should Have, R1, Selected — Pending Formal Business Approval | UBD-20, OP-07 | Units without a classification are never available. |
| FR-RET-011 | **A return is not a refund.** The system shall not create or pay a refund as a result of accepting or receiving a return; staff raise any refund separately. | SRS-RET-007; BR-PAY-008, BR-RET-002; rules: RULE-RET-007; BAC-19, BAC-33 | System | Must Have, R1, Derived, payment-dependent | UBD-21, FR-PAY-019 | Approving a return creates no refund. |
| FR-RET-012 | **Return and refund history.** The system shall keep for each order and customer the history of its returns and refunds and the stage each has reached. | SRS-RET-008; BR-RET-007; rules: RULE-REF-014, RULE-RET-008; BAC-19 | Customer Support Representative, Order Manager. PG-SUP; PG-RET | Should Have, R1, Selected — Pending Formal Business Approval | — | An order shows each return and refund with its current state. |

### 6.12 Module 12 — Customer Support

A contact form and configurable contact channels; no live chat or external ticketing platform (SEL-31).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-SPT-001 | **Contact form.** The system shall provide a contact form through which a customer can send an inquiry, optionally naming an order. *Naming an order discloses nothing about it.* | SRS-CUS-017; BR-CUS-009; rules: RULE-CUS-013; BAC-28 | Visitor. Public | Must Have, R1, Selected — Pending Formal Business Approval | — | A submitted inquiry appears for support staff. |
| FR-SPT-002 | **Contact channels.** The system shall publish the business contact channels configured by authorized staff, without a live chat facility. | SRS-CUS-018; BR-CUS-009; rules: RULE-CUS-013; BAC-28 | Administrator. PG-SET | Must Have, R1, Selected — Pending Formal Business Approval | — | Configured channels appear in both languages. |
| FR-SPT-003 | **Inquiry handling.** The system shall let authorized support staff find an inquiry with its related customer and order, record actions taken and the outcome, and close it. *No external ticketing platform.* | SRS-CUS-019; BR-ADM-007, BR-CUS-009; rules: RULE-AUT-010, RULE-CUS-013; BAC-28 | Customer Support Representative. PG-SUP | Must Have, R1, Established Baseline | UBD-27 | Each inquiry shows its actions and outcome. |

### 6.13 Module 13 — Notifications

Registered customers see notifications in their account; external channels are configured by the business and not selected here (SEL-32, UBD-25).

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-NOT-001 | **Order confirmation notification.** The system shall notify the customer when their order is placed. | SRS-NOT-001; BR-NOT-001; rules: RULE-NOT-001; BAC-25 | System | Must Have, R1, Established Baseline | UBD-25, FR-NOT-008 | One notification is sent per order placement. |
| FR-NOT-002 | **Payment confirmation notification.** The system shall notify the customer when a payment for their order is confirmed. | SRS-NOT-002; BR-NOT-002; rules: RULE-NOT-002; BAC-25 | System | Should Have, R1, Established Baseline | UBD-25 | Recorded payment triggers one notification. |
| FR-NOT-003 | **Order status notifications.** The system shall notify the customer when their order is confirmed, cancelled (with the reason), or expires, and on the delivery and pickup events of FR-NOT-004 and FR-NOT-005. *This defines the "significant changes" of SRS-NOT-003 for review.* | SRS-NOT-003, SRS-ORD-026; BR-NOT-003, BR-NOT-006; rules: RULE-CAN-009, RULE-NOT-004; BAC-18, BAC-25 | System | Must Have, R1, Established Baseline | UBD-25 | Cancellation sends one notification with the reason. |
| FR-NOT-004 | **Delivery notifications.** The system shall notify the customer when the order is out for delivery and when it is delivered. | SRS-NOT-004; BR-NOT-004; rules: RULE-NOT-005; BAC-25 | System | Should Have, R1, Established Baseline | UBD-12, UBD-25 | Dispatch and confirmed delivery each send one notification. |
| FR-NOT-005 | **Ready-for-pickup notification.** The system shall notify the customer when a pickup order is ready, stating where and when to collect and how to present the pickup code. | SRS-NOT-005; BR-FUL-009, BR-NOT-005; rules: RULE-PUP-005; BAC-16 | System | Must Have, R1, Established Baseline | UBD-25, UBD-33 | The message contains location, hours, and code instructions. |
| FR-NOT-006 | **Refund notification.** The system shall notify the customer when a refund is completed. | SRS-NOT-006; BR-NOT-007; rules: RULE-REF-013; BAC-19 | System | Must Have, R1, Established Baseline | UBD-25 | A completed refund sends one notification. |
| FR-NOT-007 | **In-app notifications.** The system shall show a signed-in customer their order notifications in their account. | SRS-NOT-007; BR-NOT-009; rules: RULE-NOT-010; BAC-25 | Registered customer. Account holder | Should Have, R1, Selected — Pending Formal Business Approval | UBD-25 | Notifications appear in the account for registered customers. |
| FR-NOT-008 | **External notifications.** The system shall send customer notifications to guests and registered customers through the external channels the business configures. *Channels and providers are not selected.* | SRS-NOT-008, SRS-INT-002; BR-CUS-007, BR-NOT-009; rules: RULE-GST-007, RULE-NOT-010; BAC-25 | System | Should Have, R1, Conditional | UBD-25 | With a channel configured, a guest receives the order notification. |
| FR-NOT-009 | **Notification language.** The system shall send each notification in the language kept with the order or chosen by the customer. | SRS-NOT-009; BR-CUS-007, BR-LOC-008; rules: RULE-LOC-006, RULE-LOC-007; BAC-25 | System | Must Have, R1, Established Baseline | UBD-25 | A Khmer order receives Khmer notifications. |
| FR-NOT-010 | **Notification content.** The system shall include in a notification no more personal or payment information than its purpose needs, and send order messages only about the order concerned, never marketing. | SRS-NOT-013, SRS-NOT-014; BR-CUS-005, BR-SEC-003; rules: RULE-NOT-009, RULE-NOT-012; BAC-32 | System | Must Have, R1, Proposed | UBD-29 | Notifications contain no full payment details. |
| FR-NOT-011 | **One notification per event.** The system shall send one customer notification for a business event even if the event is processed more than once. | SRS-NOT-010; BR-NOT-003; rules: RULE-NOT-006; BAC-25 | System | Should Have, R1, Proposed | — | Repeated processing of a dispatch sends one message. |
| FR-NOT-012 | **Notification failure independence.** The system shall not reverse or alter an order, payment, or refund because a notification failed. | SRS-NOT-011; BR-NOT-001, BR-NOT-008; rules: RULE-NOT-007; BAC-17, BAC-25 | System | Must Have, R1, Derived | — | A failed message leaves the order confirmed. |
| FR-NOT-013 | **Failed notifications visible.** The system shall record each notification that could not be sent, show it to staff, and retry it as the approved policy specifies. *No retry policy is assumed.* | SRS-NOT-012; BR-NOT-008; rules: RULE-NOT-008; BAC-17 | Customer Support Representative, Order Manager. PG-SUP | Should Have, R1, Conditional | UBD-25 | A failed notification appears in the staff list. |

### 6.14 Module 14 — Administration and Reporting

Reports describe recorded facts. No financial KPI or dashboard layout is defined. Reconciliation reports are in Module 17.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-ADM-001 | **Administration Dashboard access.** The system shall provide one Administration Dashboard, separate from the storefront, usable only by signed-in staff. | SRS-ADM-001; BR-ADM-001; rules: RULE-AUT-001; BAC-23 | Any authorized staff member. Staff account | Must Have, R1, Established Baseline | UBD-27, FR-STA-001 | Storefront accounts cannot open the dashboard. |
| FR-ADM-002 | **Operational overview.** The system shall show the Business Owner and managers current counts of orders by state, low stock, payments awaiting action, uncollected pickups, failed deliveries, open exceptions, and pending approvals. *Content proposed for review; no KPIs.* | SRS-ADM-009; BR-ADM-010; rules: —; BAC-27 | Business Owner, Order Manager. PG-RPT | Should Have, R1, Proposed | — | Each count links to the matching list. |
| FR-ADM-003 | **Staff alerts.** The system shall alert responsible staff to order exceptions, failed notifications, failed deliveries, uncollected pickups, and pending approvals. *Alert channel undecided; alerts are visible in the dashboard.* | SRS-ADM-011; BR-NOT-008; rules: RULE-NOT-008, RULE-NOT-011; BAC-17 | Any authorized staff member. Per related permission | Should Have, R1, Proposed | UBD-25 | A new failed delivery appears as an alert to fulfillment staff. |
| FR-ADM-004 | **Customer administration.** The system shall let authorized staff find and view the customer records needed for support and record corrections to personal information. *Access restricted by FR-STA-009.* | SRS-ADM-007; BR-ADM-007; rules: RULE-AUT-010, RULE-DAT-004; BAC-28 | Customer Support Representative. PG-CUS | Should Have, R1, Proposed | UBD-27, UBD-29 | Corrections show who made them. |
| FR-ADM-005 | **Business settings.** The system shall let authorized staff maintain business information and operating values, recording each change and who made it. *No default value is assumed for an undecided policy.* | SRS-ADM-008, SRS-NFR-020; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015; rules: RULE-AUT-013; BAC-01, BAC-24, BAC-28, BAC-41 | Administrator. PG-SET | Must Have, R1, Proposed | UBD-27 | Every settings change is audited. |
| FR-ADM-006 | **Operational reports.** The system shall provide order, inventory, stock movement, fulfillment, and cancellation and return reports for a chosen period. | SRS-RPT-002, SRS-RPT-004, SRS-RPT-005, SRS-RPT-007, SRS-RPT-008; BR-INV-016, BR-RPT-002, BR-RPT-004 to BR-RPT-007; rules: RULE-CAN-008, RULE-DLV-011, RULE-INV-006, RULE-INV-007, RULE-INV-023, RULE-ORD-009, RULE-PUP-010, RULE-RET-008; BAC-27, BAC-30 | Order Manager, Inventory Manager, Business Owner. PG-RPT | Should Have, R1, Proposed, payment-dependent | UBD-19, UBD-21, UBD-61 | Report totals agree with underlying records. |
| FR-ADM-007 | **Sales, payment, and refund reports.** The system shall report sales, payments by method and currency, and refunds with reasons for a chosen period, stating the currency of every figure. *Financial figure definitions depend on the financial reporting decision.* | SRS-RPT-001, SRS-RPT-003, SRS-RPT-006; BR-RPT-001, BR-RPT-003, BR-RPT-006; rules: RULE-CUR-017, RULE-FIN-005, RULE-REF-014; BAC-27 | Accountant, Business Owner. PG-RPT | Must Have, R1, Proposed, payment-dependent | UBD-59 | No report adds USD and KHR without stating the conversion. |
| FR-ADM-008 | **Performance summary.** The system shall give the Business Owner a summary of the online business over a chosen period without predefined targets. *Proposed content (Version 1.1, for review): number of orders, order value per currency, cancellations, returns, and average time from placement to handover, over the chosen period (Section 12.2, finding 6).* | SRS-RPT-009; BR-RPT-008; rules: —; BAC-27 | Business Owner. PG-RPT | Should Have, R1, Proposed | UBD-34 | The summary is available to the Business Owner only. |
| FR-ADM-009 | **Audit review.** The system shall let appointed reviewers view the audit record by period, person, and action type. | SRS-RPT-011; BR-SEC-006; rules: RULE-AUD-007, RULE-AUT-014; BAC-24 | Business Owner. PG-AUD | Must Have, R1, Proposed | UBD-27 | A reviewer can filter audit entries by staff member. |
| FR-ADM-010 | **Report access.** The system shall show each report only to staff whose role grants it. | SRS-RPT-012; BR-SEC-004; rules: RULE-AUT-010; BAC-32 | Any authorized staff member. PG-RPT | Must Have, R1, Established Baseline | UBD-27 | A staff member without access cannot open the report. |
| FR-ADM-011 | **Retention and personal data reduction.** The system shall keep business and audit records for the periods the approved retention policy sets and be able to reduce a customer's personal information while keeping transaction records. *No retention period is assumed.* | SRS-SEC-022, SRS-DAT-005, SRS-DAT-006; BR-CUS-005, BR-ORD-006, BR-SEC-006; rules: RULE-AUD-008, RULE-DAT-003, RULE-DAT-007, RULE-GST-009; BAC-14, BAC-24, BAC-32 | Administrator. PG-CUS | Must Have, R1, Conditional | UBD-29 | Applied once the policy is approved. |

### 6.15 Module 15 — Localization and Configuration

Khmer by default with English (SEL-33); English dashboard prepared for later localization (SEL-34). No automatic translation. Business settings are in FR-ADM-005.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-LOC-001 | **Khmer and English storefront.** The system shall make every storefront function usable in Khmer and in English and present Khmer to a first-time visitor. | SRS-LOC-001, SRS-LOC-002, SRS-LOC-003; BR-LOC-001 to BR-LOC-003; rules: RULE-LOC-001, RULE-LOC-008; BAC-02 | Visitor. Public | Must Have, R1, Established Baseline | — | A first visit shows Khmer; a full purchase is possible in each language. |
| FR-LOC-002 | **Language switching.** The system shall let a visitor switch language at any time, keep the choice through checkout, and not alter the cart or any order. | SRS-LOC-004, SRS-NFR-042; BR-CUS-015, BR-LOC-003; rules: RULE-LOC-002; BAC-02, BAC-43 | Visitor. Public | Must Have, R1, Selected — Pending Formal Business Approval | — | Switching language keeps the cart unchanged. |
| FR-LOC-003 | **Bilingual published content.** The system shall present business-published content, including products, policies, and contact information, in the selected language. | SRS-LOC-005; BR-LOC-004; rules: RULE-LOC-003; BAC-02 | Visitor. Public | Must Have, R1, Established Baseline | UBD-50 | Content appears in the selected language. |
| FR-LOC-004 | **No silent substitution.** The system shall not replace missing content in one language with the other or with automatic translation unless the business approves it. | SRS-LOC-007; BR-LOC-004; rules: RULE-LOC-005; BAC-02 | System | Must Have, R1, Proposed | UBD-50 | A missing Khmer description is not filled by English text. |
| FR-LOC-005 | **Localized messages.** The system shall present validation, error, and status messages in the selected language. | SRS-LOC-006; BR-LOC-004, BR-LOC-008; rules: RULE-LOC-003, RULE-LOC-006; BAC-02, BAC-25 | Visitor. Public | Must Have, R1, Established Baseline | UBD-25, UBD-50 | Errors appear in Khmer when Khmer is selected. |
| FR-LOC-006 | **Bilingual content maintenance.** The system shall let an authorized catalog administrator maintain Khmer and English content and show where either is missing. | SRS-LOC-008; BR-CAT-008, BR-LOC-004; rules: RULE-LOC-004, RULE-LOC-012; BAC-02 | Authorized catalog administrator. PG-CAT | Must Have, R1, Selected — Pending Formal Business Approval | UBD-41, UBD-50 | A list shows content missing in one language. |
| FR-LOC-007 | **Currency presentation.** The system shall present USD and KHR amounts in the formats and rounding the business approves. | SRS-LOC-010; BR-LOC-005; rules: RULE-LOC-009; BAC-03 | System | Must Have, R1, Conditional, payment-dependent | UBD-09, UBD-54 | Applied once formats are approved. |
| FR-LOC-008 | **Cambodian contact and address formats.** The system shall accept phone numbers and addresses in the forms used in Cambodia. | SRS-LOC-011; BR-LOC-007; rules: RULE-LOC-010; BAC-10 | Visitor. Public | Must Have, R1, Proposed | UBD-13 | Local phone forms are accepted. |
| FR-LOC-009 | **English dashboard, ready for localization.** The system shall present the Administration Dashboard in English with text kept separate from behaviour so that another language can be added. | SRS-LOC-012, SRS-LOC-013; BR-LOC-009; rules: RULE-LOC-011; BAC-36 | Any authorized staff member | Should Have, R1, Selected — Pending Formal Business Approval | — | Dashboard text can be replaced without changing behaviour. |
| FR-LOC-010 | **Khmer Unicode text.** The system shall accept, store, search, and display Khmer Unicode text in all customer-facing content, inputs, and notifications. *Legibility is a non-functional matter.* | SRS-LOC-009; BR-LOC-006; rules: RULE-LOC-013; BAC-02 | System | Must Have, R1, Proposed | — | Khmer entered by staff appears unchanged to customers. |

### 6.16 Module 16 — Data Migration and Operational Setup

The business keeps paper or manual records (SEL-39). Expanded in OP-12.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-MIG-001 | **Initial catalog setup.** The system shall let authorized staff enter or import verified products, categories, variants, SKUs, and prices before launch. *Expanded in OP-12.* | SRS-MIG-001; BR-MIG-001, BR-MIG-004; rules: RULE-DAT-005; BAC-29 | Authorized catalog administrator, Administrator. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-03, OP-12 | The catalog can be loaded without an existing electronic source. |
| FR-MIG-002 | **Import validation.** The system shall validate imported records for required information, SKU uniqueness, valid USD prices, and both languages, and report invalid records without loading them. | SRS-MIG-002; BR-MIG-004; rules: RULE-DAT-005, RULE-LOC-004, RULE-PRI-003, RULE-SKU-002; BAC-29 | Authorized catalog administrator. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-03, UBD-06, UBD-41 | An invalid record is reported and not loaded. |
| FR-MIG-003 | **Duplicate detection.** The system shall detect duplicate products or SKUs within an import and against existing records. | SRS-MIG-003; BR-CAT-004, BR-MIG-004; rules: RULE-SKU-002; BAC-29 | Authorized catalog administrator. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-06 | A duplicate SKU is reported. |
| FR-MIG-004 | **Opening count.** The system shall let authorized staff record, per SKU, the counted quantity and the quantity in existing records, showing differences before opening stock is approved. | SRS-MIG-004, SRS-MIG-005; BR-MIG-002, BR-MIG-005, BR-MIG-006; rules: RULE-INV-008, RULE-INV-022; BAC-22 | Inventory Manager. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-61, OP-12 | Differences are listed before approval. |
| FR-MIG-005 | **Initial online allocation.** The system shall record the initial online allocation of each SKU in the quantities the business decides. | SRS-MIG-006; BR-MIG-006; rules: RULE-INV-025; BAC-22 | Inventory Manager. PG-MIG | Must Have, R1, Conditional | UBD-61, OP-12 | Allocation is recorded as opening movements. |
| FR-MIG-006 | **Opening stock approval.** The system shall apply opening stock only after an authorized person other than the importer approves it, recording both. | SRS-MIG-007; BR-MIG-006; rules: RULE-AUD-004, RULE-INV-022; BAC-22 | Inventory Manager, Business Owner. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-27, UBD-61, FR-STA-007 | Opening stock is not sellable before approval. |
| FR-MIG-007 | **Migration verification report.** The system shall produce a report of the loaded catalog and opening stock by SKU for business verification before launch. | SRS-MIG-008; BR-MIG-004, BR-MIG-012; rules: RULE-DAT-005; BAC-29, BAC-31 | Business Owner. PG-MIG | Must Have, R1, Selected — Pending Formal Business Approval | UBD-03 | The report lists every loaded SKU. |
| FR-MIG-008 | **No existing electronic source.** The system shall not require an existing electronic inventory or sales system. | SRS-MIG-009; BR-MIG-002; rules: RULE-INV-021; BAC-22 | System | Must Have, R1, Selected — Pending Formal Business Approval | UBD-47, UBD-61 | Setup completes from manual entry alone. |
| FR-MIG-009 | **Historical and customer data.** The system shall import historical or existing customer records only if the business decides to, after validation. | SRS-MIG-010, SRS-MIG-011; BR-MIG-003, BR-MIG-011; rules: RULE-CUS-010, RULE-DAT-006 | Administrator. PG-MIG | Could Have, R1, Conditional | UBD-04, UBD-29 | Nothing is imported without a decision. |

### 6.17 Module 17 — Payment and Currency Boundaries

Payment and currency policies are deferred (SEL-42). This module states only established capabilities, safety requirements, and dependencies. No gateway, instrument, rate source, rounding rule, settlement currency, refund mechanism, or tax policy is selected. USD price maintenance is FR-CAT-011.

| ID | Requirement | Sources | Actors and authorization | Priority, release, maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|
| FR-PAY-001 | **Approved payment methods.** The system shall accept payment only by online payment, cash on delivery for delivery orders, or payment at pickup for pickup orders. | SRS-PAY-001; BR-PAY-001 to BR-PAY-003; rules: RULE-PAY-001; BAC-11 | System | Must Have, R1, Established Baseline, payment-dependent | UBD-11 | Other methods are refused. |
| FR-PAY-002 | **Online payment.** The system shall let a customer pay online through the provider the business selects, over an authenticated and encrypted interface. *Deferred.* | SRS-PAY-002, SRS-INT-001; BR-PAY-001, BR-PAY-004, BR-RET-004; rules: RULE-PAY-001, RULE-PAY-002, RULE-PAY-019; BAC-11, BAC-12, BAC-19 | Registered customer, Guest customer | Must Have, R1, Deferred, payment-dependent | UBD-10, UBD-11 | Deferred until a provider is selected. |
| FR-PAY-003 | **Payment verification and records.** The system shall treat an online payment as successful only after verifying it against the provider's authoritative record, and record every attempt and outcome against its order with a unique transaction identifier. | SRS-PAY-003, SRS-PAY-004; BR-PAY-004, BR-PAY-005; rules: RULE-PAY-002 to RULE-PAY-005; BAC-12, BAC-26 | System | Must Have, R1, Established Baseline, payment-dependent | UBD-11 | A customer-side success report alone does not mark payment Paid. |
| FR-PAY-004 | **Amount and currency check.** The system shall accept a payment as paying an order only when its verified amount and currency equal the amount due and the order currency. | SRS-PAY-005; BR-CUR-007, BR-PAY-004; rules: RULE-PAY-006; BAC-12, BAC-26 | System | Must Have, R1, Conditional, payment-dependent | UBD-10 | An underpayment does not mark the order Paid. |
| FR-PAY-005 | **Payment lifecycle.** The system shall manage each order's payment through the states of SM-03 and refuse prohibited transitions. | SRS-PAY-006; BR-PAY-006; rules: RULE-ORD-009, RULE-PAY-012; BAC-13 | System | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-15 | Paid without verification or recorded collection is refused. |
| FR-PAY-006 | **No duplicate charge or duplicate effect.** The system shall prevent charging a customer twice for the same order and apply a confirmation received more than once only once. | SRS-PAY-007, SRS-PAY-008; BR-PAY-007; rules: RULE-PAY-008, RULE-PAY-009; BAC-12 | System | Must Have, R1, Derived, payment-dependent | UBD-11 | A repeated confirmation leaves one Paid record. |
| FR-PAY-007 | **Failed or abandoned payment.** The system shall not treat an order as paid when an online payment fails or is abandoned, and shall tell the customer what they can do. | SRS-PAY-009; BR-PAY-009; rules: RULE-NOT-003, RULE-PAY-010; BAC-12 | System | Must Have, R1, Derived, payment-dependent | UBD-15, UBD-25 | A failed attempt leaves payment Failed and the order Placed. |
| FR-PAY-008 | **Payment retry.** The system shall let a customer retry payment for the same open unpaid order without creating a second order. *Deferred.* | SRS-PAY-010; BR-PAY-009; rules: RULE-PAY-011; BAC-12 | Registered customer, Guest customer | Must Have, R1, Deferred, payment-dependent | UBD-11, UBD-15 | Deferred until a provider is selected. |
| FR-PAY-009 | **Unpaid expiry.** The system shall expire an online order still unpaid at the end of the reservation period, 15 minutes as selected, provided the provider can work within it. | SRS-PAY-011; BR-PAY-009; rules: RULE-PAY-013, RULE-RSV-009; BAC-12 | System | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-15, FR-INV-019 | An unpaid order expires and releases stock once. |
| FR-PAY-010 | **Pending payments block release.** The system shall not prepare or release an online-paid order while its payment is pending or unverified. | SRS-PAY-012; BR-PAY-004; rules: RULE-PAY-012, RULE-PAY-017; BAC-12 | System | Must Have, R1, Derived, payment-dependent | — | Preparation is refused while payment is Pending verification. |
| FR-PAY-011 | **Offline payment recording.** The system shall let the person who collected cash on delivery or payment at pickup record it against the order. | SRS-PAY-013; BR-ADM-005, BR-PAY-012; rules: RULE-PAY-014, RULE-PAY-016; BAC-26 | Delivery Personnel, Store Staff, Order Manager. PG-PAY | Must Have, R1, Conditional, payment-dependent | UBD-19, UBD-47 | A recorded collection marks payment Paid once. |
| FR-PAY-012 | **Cash handover.** The system shall let authorized staff record the handover of collected cash and who received it. | SRS-PAY-014; BR-PAY-012; rules: RULE-DLV-010, RULE-FIN-003; BAC-26 | Accountant. PG-PAY | Must Have, R1, Conditional, payment-dependent | UBD-19, UBD-46 | Handover records show collector and receiver. |
| FR-PAY-013 | **Payment exceptions.** The system shall record late, over-, under-, or reversed payments as financial exceptions resolved under the approved procedure. *Deferred.* | SRS-PAY-015; BR-PAY-004, BR-PAY-010; rules: RULE-PAY-007, RULE-PAY-018, RULE-RSV-015; BAC-12, BAC-26 | Accountant. PG-FIN | Must Have, R1, Deferred, payment-dependent | UBD-11, UBD-15, UBD-57 | Deferred until the procedure is approved. |
| FR-PAY-014 | **Financial traceability.** The system shall make every payment and refund traceable to its order, time, method, currency, and recorder, and keep order value, collected, settled, refunded, and outstanding amounts as distinct, consistent figures. | SRS-PAY-016, SRS-PAY-021, SRS-DAT-003; BR-CUR-008, BR-PAY-010, BR-PAY-011; rules: RULE-DAT-008, RULE-FIN-005, RULE-FIN-007, RULE-PAY-020, RULE-PRI-015, RULE-REF-004; BAC-07, BAC-26 | System | Must Have, R1, Derived, payment-dependent | UBD-59 | Totals equal their components; paid less refunded equals net received. |
| FR-PAY-015 | **Reconciliation.** The system shall let the Accountant match payments and refunds against orders, compare cash collected with cash handed over, record unmatched items as new entries, and prevent a person from reconciling cash they collected where configured. | SRS-PAY-017, SRS-PAY-018, SRS-PAY-019, SRS-RPT-010, SRS-SEC-013; BR-PAY-010, BR-PAY-012, BR-RPT-009, BR-SEC-004; rules: RULE-AUT-009, RULE-FIN-001 to RULE-FIN-004, RULE-FIN-010, RULE-FIN-011; BAC-26, BAC-32 | Accountant. PG-FIN | Must Have, R1, Conditional, payment-dependent | UBD-10, UBD-19, UBD-23, UBD-46 | Reconciliation never edits an order, payment, or refund. |
| FR-PAY-016 | **Settlement and fees.** The system shall record provider settlements and fees separately from customer payments. *Deferred.* | SRS-PAY-020; BR-PAY-010; rules: RULE-CUR-016, RULE-FIN-006; BAC-26 | Accountant. PG-FIN | Must Have, R1, Deferred, payment-dependent | UBD-10, UBD-11 | Deferred until a provider is selected. |
| FR-PAY-017 | **Tax and invoices.** The system shall record taxes and issue invoices or receipts as approved requirements specify. *Deferred.* | SRS-PAY-022; BR-SAL-008; rules: RULE-FIN-009, RULE-PRI-013; BAC-07 | Accountant. PG-FIN | Must Have, R1, Deferred, payment-dependent | UBD-22, UBD-23 | Deferred until tax and invoicing are decided. |
| FR-PAY-018 | **Refund request.** The system shall let authorized staff raise a refund request against an order and payment, with requester and reason. | SRS-RET-009; BR-PAY-008; rules: RULE-REF-004, RULE-REF-014; BAC-19 | Customer Support Representative, Order Manager. PG-REF | Must Have, R1, Established Baseline, payment-dependent | UBD-21 | A request without a reason is refused. |
| FR-PAY-019 | **Refund approval and execution.** The system shall approve a refund only by an authorized person other than its requester, within the refundable amount, and execute it only by a person other than its approver, recording it against the original order and payment. *Expanded in OP-09.* | SRS-RET-010, SRS-RET-011; BR-RET-003, BR-RET-004, BR-SEC-008; rules: RULE-REF-001, RULE-REF-002, RULE-REF-004, RULE-REF-005; BAC-19, BAC-23 | Business Owner, Accountant. PG-REF | Must Have, R1, Established Baseline, payment-dependent | UBD-11, UBD-21, UBD-27, UBD-44, FR-STA-007, OP-09 | Self-approval and approver execution are refused. |
| FR-PAY-020 | **Refundable amount and duplicates.** The system shall calculate the refundable amount as paid less refunds completed, approved, or in process, refuse a refund above it, and flag a second request for the same amount and reason before approval. | SRS-RET-012, SRS-RET-013; BR-PAY-008, BR-RET-008; rules: RULE-PRI-015, RULE-REF-005, RULE-REF-006, RULE-REF-010; BAC-19 | System | Must Have, R1, Derived, payment-dependent | — | A refund above the refundable amount is refused. |
| FR-PAY-021 | **Refund completion.** The system shall mark a refund Completed only on confirmation that the money was returned, and treat a failed refund as still owed without a second approval. | SRS-RET-014; BR-RET-004; rules: RULE-REF-008, RULE-REF-009; BAC-19 | Accountant. PG-REF | Must Have, R1, Conditional, payment-dependent | UBD-11, UBD-21 | A failed refund returns to execution without new approval. |
| FR-PAY-022 | **Refund method rules.** The system shall apply the refund method, currency, timing, partial refund, and delivery-charge treatment the business approves. *Deferred.* | SRS-RET-015; BR-PAY-008, BR-RET-004; rules: RULE-CUR-015, RULE-REF-007, RULE-REF-011, RULE-REF-012; BAC-19 | Accountant. PG-REF | Must Have, R1, Deferred, payment-dependent | UBD-11, UBD-14, UBD-21 | Deferred. |
| FR-PAY-023 | **Currencies and KHR derivation.** The system shall record every amount with its currency, support only USD and KHR, derive every KHR amount from USD at the rate in force, and show or charge no KHR amount without a valid rate. | SRS-CUR-004, SRS-CUR-005, SRS-CUR-007, SRS-CUR-010; BR-CUR-002, BR-CUR-003, BR-CUR-005, BR-CUR-007; rules: RULE-CUR-001, RULE-CUR-002, RULE-CUR-006, RULE-CUR-010; BAC-03, BAC-26 | System | Must Have, R1, Derived, payment-dependent | UBD-09 | With no rate in force, no KHR amount is shown. |
| FR-PAY-024 | **Exchange rate control.** The system shall hold one exchange rate in force, greater than zero, changed only by authorized staff and recorded. | SRS-CUR-006; BR-CUR-003, BR-SEC-007; rules: RULE-CUR-003, RULE-CUR-004, RULE-CUR-006; BAC-03, BAC-24 | Accountant, Administrator. PG-PRC | Must Have, R1, Conditional, payment-dependent | UBD-07, UBD-08, UBD-27 | A zero or negative rate is refused; changes are audited. |
| FR-PAY-025 | **Rate source and rounding.** The system shall obtain the rate from the approved source and frequency and apply the approved conversion and rounding consistently. *Deferred.* | SRS-CUR-008, SRS-CUR-009; BR-CUR-003, BR-CUR-004, BR-CUR-009; rules: RULE-CUR-005, RULE-CUR-008, RULE-CUR-009; BAC-03 | System | Must Have, R1, Deferred, payment-dependent | UBD-07, UBD-08, UBD-09 | Deferred. |
| FR-PAY-026 | **Exact arithmetic and preserved rates.** The system shall calculate money exactly and keep the rate applied with each order and converted payment or refund. | SRS-CUR-011, SRS-CUR-012; BR-CUR-006, BR-CUR-008, BR-ORD-007; rules: RULE-CUR-007, RULE-CUR-013, RULE-PRI-016; BAC-07, BAC-14 | System | Must Have, R1, Established Baseline, payment-dependent | — | Recalculating a past order gives the same amounts. |
| FR-PAY-027 | **Transaction currency.** The system shall fix each order's currency at placement and accept payments only in currencies approved for the method. *Deferred.* | SRS-CUR-013; BR-CUR-005, BR-CUR-007; rules: RULE-CUR-011, RULE-CUR-012, RULE-CUR-018; BAC-03, BAC-26 | System | Must Have, R1, Deferred, payment-dependent | UBD-10, UBD-11, UBD-54 | Deferred. |
| FR-PAY-028 | **Currencies not mixed in reports.** The system shall state the currency of every reported figure and not add amounts in different currencies without stating the conversion. | SRS-CUR-014; BR-CUR-007, BR-RPT-003; rules: RULE-CUR-017; BAC-26, BAC-27 | System | Must Have, R1, Derived, payment-dependent | UBD-59 | Mixed-currency totals state their rate. |
| FR-PAY-029 | **Payment administration.** The system shall let authorized staff view payments, record offline payments, and manage refunds within their authority. | SRS-ADM-005; BR-ADM-005; rules: RULE-PAY-016, RULE-REF-001; BAC-26 | Accountant. PG-PAY; PG-REF | Must Have, R1, Established Baseline | UBD-19, UBD-44, UBD-47 | Each action is limited to the staff member's permissions. |

---

## 7. Critical Cross-Module Operations

Each operation names the requirements it coordinates. Unresolved dependencies are those of the related requirements.

### OP-01 Customer Order Placement and Inventory Reservation

| Aspect | Specification |
|---|---|
| Trigger | The customer confirms the order at the end of checkout. |
| Actors | Customer (registered or guest); System. |
| Preconditions | The cart has at least one line; one fulfillment method is chosen; required contact details are complete; for delivery, the address is inside the service area and the delivery charge can be determined (FR-CHK-014); the payment method is allowed for the fulfillment method (conditional, FR-CHK-012); terms are accepted where required. |
| Sequence | 1. Receive the confirmation together with the identity of the purchase attempt.<br>2. If that attempt has already produced an order, return the existing order and stop. Nothing else happens.<br>3. For each line, check purchasability, current USD price, and that the quantity does not exceed available online stock (FR-CAT-010, FR-CHK-015).<br>4. Recalculate the total from recorded values. If any amount differs from what the customer confirmed, stop without effect, show the new total, and ask for confirmation again (FR-CHK-015).<br>5. As one indivisible operation: create the order with its unique reference and snapshots (FR-ORD-001, FR-ORD-002); reserve every line in full (FR-INV-015); record each reservation as a movement attributed to the order (FR-INV-003); create the payment record in Awaiting payment; set the order to Placed for online payment, or Confirmed for cash on delivery or pay at pickup (FR-ORD-005).<br>6. If any line cannot be reserved in full at that moment, create nothing and tell the customer which lines are short.<br>7. After the operation succeeds, show the confirmation (FR-ORD-003) and send the notification (FR-NOT-001). A failed notification does not affect the order (FR-NOT-012).<br>8. An order to be paid online then waits for payment (Module 17). The selected 15-minute period applies only if the payment provider can work within it (SEL-08, FR-PAY-009). |
| Validation | Prices and amounts come only from recorded values; amounts sent by the customer's device are ignored. Quantity checks use available online stock, never physical retail stock. |
| Authorization | Any customer; a guest needs no account. No staff action is involved. |
| Successful outcome | Exactly one order exists with a unique reference; every line has an Active reservation; available online stock of each SKU fell by the ordered quantity; sellable online stock is unchanged. |
| Failure outcome | No order, no reservation, no payment record, and no charge exist; the cart is kept; the customer is told why. |
| Data integrity | Order, reservations, and movements are created together or not at all. Total reserved never exceeds sellable stock (OP-02). The cart itself never reserved anything. |
| Related requirements | FR-INV-015, FR-INV-016, FR-CHK-012 to FR-CHK-019, FR-ORD-001, FR-ORD-002, FR-ORD-005, FR-NOT-001, FR-PAY-009 |
| Unresolved dependencies | UBD-10, UBD-11, UBD-14, UBD-15, UBD-22, UBD-25, UBD-29, UBD-54, UBD-56 |

### OP-02 Concurrent Purchase of Limited Stock

| Aspect | Specification |
|---|---|
| Trigger | Two or more customers confirm orders that need the same SKU when available online stock cannot satisfy all of them. |
| Actors | Customers; System. |
| Preconditions | As OP-01 for each order. |
| Sequence | 1. Each placement runs OP-01 independently.<br>2. The system decides reservations so that each placement sees the result of every placement decided before it; no two placements can both take the same unit.<br>3. Placements are served while units remain available. A placement that would exceed available stock fails under OP-01 step 6. |
| Validation | Available online stock at the moment of each reservation decision. |
| Authorization | Not applicable. |
| Successful outcome | The total reserved for the SKU never exceeds its sellable online stock. With one unit left and two simultaneous placements for one unit each, exactly one order is created. |
| Failure outcome | The losing placement creates nothing and the customer is told the item is no longer available in that quantity. The outcome does not depend on which customer added the item to a cart first. |
| Data integrity | No negative available stock; no partial order. The mechanism that guarantees this is an architecture decision. |
| Related requirements | FR-INV-002, FR-INV-015, FR-INV-016, FR-CHK-019 |
| Unresolved dependencies | UBD-20, UBD-47, UBD-56, UBD-61 |

### OP-03 Cancellation Before Fulfillment Handover

| Aspect | Specification |
|---|---|
| Trigger | A customer or verified guest requests cancellation, or authorized staff decide to cancel, before dispatch or collection. |
| Actors | Customer or verified guest; Order Manager or other staff with PG-CAN; System. |
| Preconditions | The order is Placed, Confirmed, or In fulfillment, and its delivery has not been dispatched nor its pickup collected. |
| Sequence | 1. The customer submits a request (FR-RET-001). The request is recorded and changes nothing else (FR-RET-002).<br>2. Staff review the request and approve or reject it with a reason (FR-RET-004). Staff may also cancel on their own decision with a reason.<br>3. On approval the system checks again that the order has not been dispatched or collected. If it has, the cancellation is refused and the request is closed with the return route offered (FR-RET-003).<br>4. As one operation: set the order to Cancelled; set the delivery or pickup lifecycle to Cancelled; release every Active reservation (FR-INV-018); record the release movements attributed to the order; set an unpaid payment to Not required.<br>5. If the order was paid, raise one refund request for the amount paid (FR-RET-006). No money moves.<br>6. Notify the customer with the reason (FR-NOT-003). |
| Validation | Order state, handover state, and payment state at the moment of the decision. A rejected request leaves everything unchanged. |
| Authorization | Request: the account holder or verified guest. Decision: PG-CAN. The refund that follows uses PG-REF under separation (OP-09). |
| Successful outcome | Reservations are Released once; available stock rises by the reserved quantity; no stock deduction occurred, so none is reversed. |
| Failure outcome | If dispatch or collection happened first, the cancellation is refused and nothing changes. A second cancellation of a Cancelled order is refused. |
| Data integrity | Cancellation and dispatch of the same order cannot both succeed: whichever is decided first prevails, and the other is refused (Section 8, CI-05). |
| Related requirements | FR-ACC-010, FR-INV-017, FR-INV-018, FR-RET-001 to FR-RET-006, FR-NOT-003 |
| Unresolved dependencies | UBD-19, UBD-20, UBD-21, UBD-25, UBD-44 |

### OP-04 Delivery Dispatch and Reservation Consumption

| Aspect | Specification |
|---|---|
| Trigger | Authorized staff record that a delivery order has left the business with its delivery party. |
| Actors | Order Manager or staff with PG-FUL; System. |
| Preconditions | The order is Confirmed and In fulfillment; delivery is Prepared and Assigned (FR-DLV-002, FR-DLV-003); for online payment, payment is Paid (FR-PAY-010); no approved cancellation exists. |
| Sequence | 1. Staff record dispatch.<br>2. The system checks the preconditions at that moment.<br>3. As one operation: set delivery to Out for delivery; for each line, deduct the units from sellable online stock and set the reservation to Consumed (FR-INV-021); record the deduction movements attributed to the order.<br>4. Notify the customer (FR-NOT-004). |
| Validation | Preconditions above; each reservation must be Active. |
| Authorization | PG-FUL. |
| Successful outcome | Sellable stock fell by the order quantity; reserved stock fell by the same amount; available stock is unchanged by dispatch; reservations are Consumed. |
| Failure outcome | If a precondition fails, nothing changes and staff are told which one. A repeated dispatch of the same order changes nothing (Section 8, CI-03). |
| Data integrity | Deduction happens once per line, at dispatch only. Customer cancellation requests are refused from this point (FR-RET-003). |
| Related requirements | FR-INV-017, FR-INV-021, FR-DLV-005, FR-RET-003, FR-NOT-004, FR-PAY-010 |
| Unresolved dependencies | UBD-11, UBD-12, UBD-19, UBD-20, UBD-25 |

### OP-05 Store Pickup Verification and Collection

| Aspect | Specification |
|---|---|
| Trigger | The customer arrives to collect a pickup order. |
| Actors | Customer or the person presenting the code; Store Staff or staff with PG-PUP; System. |
| Preconditions | Pickup is Ready for pickup or Uncollected; payment is Paid, or payment at pickup is recorded during this operation (FR-PUP-007). |
| Sequence | 1. Staff find the order and enter or check the pickup code presented (FR-PUP-006).<br>2. If the code does not match the order, collection is refused; the attempt is recorded.<br>3. For pay at pickup, staff record the payment collected (FR-PAY-011) before confirming.<br>4. Staff confirm collection. As one operation: set pickup to Collected; deduct the units and set reservations to Consumed (FR-INV-021); record the movements.<br>5. The order becomes Completed when FR-ORD-008 is met. |
| Validation | Code matches this order; order not already collected; payment established. |
| Authorization | PG-PUP. Whether someone other than the customer may collect with the code is undecided (SEL-16). |
| Successful outcome | One collection; stock deducted once; the code can no longer be used. |
| Failure outcome | Wrong code, unpaid order, or already collected: nothing changes. |
| Data integrity | A repeated confirmation is refused and changes nothing (Section 8, CI-04). The code grants nothing else (FR-PUP-005). |
| Related requirements | FR-INV-021, FR-ORD-008, FR-PUP-004 to FR-PUP-007, FR-PAY-011 |
| Unresolved dependencies | UBD-11, UBD-19, UBD-47 |

### OP-06 Failed Delivery and Rescheduling

| Aspect | Specification |
|---|---|
| Trigger | A delivery party reports that a delivery attempt did not succeed. |
| Actors | Delivery party (report only); Order Manager or staff with PG-FUL; Inventory Manager; System. |
| Preconditions | Delivery is Out for delivery. Stock was deducted at dispatch. |
| Sequence | 1. Staff record the failed attempt with its reason (FR-DLV-008). Delivery becomes Failed; the order appears for review.<br>2. Staff decide: reschedule or cancel.<br>3. Reschedule: delivery returns to Out for delivery when the same goods are sent again. No further deduction occurs (FR-INV-021). Attempt limits apply once approved (FR-DLV-009).<br>4. Cancel: the order becomes Cancelled (FR-RET-004). The reservation stays Consumed; nothing is released. When the goods come back, they are recorded as returned awaiting inspection (FR-DLV-010) and inspected under OP-07. A paid order raises a refund request (FR-RET-006).<br>5. Notify the customer of the outcome. |
| Validation | A failure needs a reason. A cancellation needs a reason. |
| Authorization | PG-FUL for recording and rescheduling; PG-CAN for cancellation; PG-INV for receipt of returned goods. |
| Successful outcome | Redelivery causes no second deduction; returned goods are not sellable until inspected. |
| Failure outcome | A failure without a reason is refused. Returned goods are never restored automatically. |
| Data integrity | Failed delivery never restores sellable stock by itself. Financial consequences of a failed delivery are undecided. |
| Related requirements | FR-INV-014, FR-INV-021, FR-DLV-008 to FR-DLV-010, FR-RET-004 to FR-RET-006 |
| Unresolved dependencies | UBD-19, UBD-20, UBD-21, UBD-44 |

### OP-07 Returned Goods Inspection and Stock Restoration

| Aspect | Specification |
|---|---|
| Trigger | Goods come back from a customer return or a failed delivery. |
| Actors | Inventory Manager or staff with PG-INV; System. |
| Preconditions | For a customer return, the return request is Approved (FR-RET-008). |
| Sequence | 1. Record receipt by a movement into returned awaiting inspection (FR-RET-009 or FR-DLV-010). The return becomes Goods received.<br>2. Inspect each unit and record its condition (FR-RET-010).<br>3. Classify each unit as sellable or damaged. As one operation: move sellable units into sellable online stock and damaged units into damaged stock, each by a movement; the return becomes Assessed.<br>4. Any refund is raised separately (FR-RET-011). |
| Validation | Classified units cannot exceed units received; each unit is classified once. |
| Authorization | PG-INV. |
| Successful outcome | Sellable and damaged quantities change only by the classified units; returned awaiting inspection falls to zero for that return. |
| Failure outcome | Without classification, units stay unavailable. |
| Data integrity | No automatic restoration; no reservation is involved, because the original reservation was consumed at handover. |
| Related requirements | FR-INV-013, FR-INV-014, FR-DLV-010, FR-RET-007 to FR-RET-011 |
| Unresolved dependencies | UBD-19, UBD-20, UBD-21, UBD-27 |

### OP-08 Online Inventory Allocation Transfer

| Aspect | Specification |
|---|---|
| Trigger | Stock needs to move between the physical retail allocation and the online allocation. |
| Actors | Store Staff or Inventory Manager (request); Inventory Manager (record); a second approver where configured. |
| Preconditions | The SKU exists and is not archived. |
| Sequence | 1. Staff request the transfer with SKU, quantity, direction, and reason.<br>2. If transfers are configured as sensitive, approval follows FR-STA-007.<br>3. The person carrying it out records it. For a transfer out of the online allocation, the system checks that the quantity does not exceed available online stock.<br>4. As one operation, sellable online stock changes by the quantity, recorded as a movement. |
| Validation | Quantity positive; transfer out not more than available online stock. |
| Authorization | PG-TRF; approval as configured (SOD-08). |
| Successful outcome | Sellable online stock changes by exactly the quantity; reservations are untouched. |
| Failure outcome | A transfer that would take reserved units is refused and changes nothing. |
| Data integrity | The physical retail allocation is not recorded in the platform; only the transfer is. |
| Related requirements | FR-STA-007, FR-INV-003, FR-INV-007, FR-INV-008 |
| Unresolved dependencies | UBD-27, UBD-44, UBD-61 |

### OP-09 Sensitive Operation Approval and Execution

| Aspect | Specification |
|---|---|
| Trigger | A staff member requests an operation the business has configured as sensitive: refund, stock adjustment, access change, opening stock, and others as configured. |
| Actors | Requester; Approver; Executor; Business Owner (oversight). |
| Preconditions | The operation type is configured as sensitive (FR-STA-005). |
| Sequence | 1. The requester records the request with its reason. Nothing changes.<br>2. An approver who is not the requester approves or rejects it with a reason.<br>3. An executor who is not the approver carries it out. For a refund, the executor also differs from the requester.<br>4. Each step is recorded with person and time (FR-STA-010).<br>5. Where full separation is impossible, the operation may proceed only under an oversight arrangement configured by the Business Owner, and each use is recorded and reported (FR-STA-008). |
| Validation | The system compares the people at each step, whatever roles they hold. |
| Authorization | Requester, approver, and executor each need the relevant permission group. |
| Successful outcome | The operation takes effect once, after approval. |
| Failure outcome | Self-approval or approver execution is refused. A rejected request changes nothing. |
| Data integrity | Holding several roles never lets one person complete two steps that must be separate. |
| Related requirements | FR-STA-003, FR-STA-007, FR-STA-008, FR-STA-010, FR-INV-010, FR-MIG-006, FR-PAY-019 |
| Unresolved dependencies | UBD-11, UBD-21, UBD-27, UBD-43, UBD-44, UBD-45, UBD-61 |

### OP-10 Secure Guest Order Access

| Aspect | Specification |
|---|---|
| Trigger | A guest wants to view or act on their order. |
| Actors | Guest; System. |
| Preconditions | The order was placed as a guest order. |
| Sequence | 1. The guest enters the order reference and a contact detail recorded on the order.<br>2. The system sends a verification challenge to that contact detail (FR-ACC-011) without confirming whether the reference exists.<br>3. The guest completes the challenge.<br>4. The system grants access to that one order for a limited session. |
| Validation | Reference and contact detail match the same order; the challenge is completed by the holder of the contact detail. |
| Authorization | Verified guest only. |
| Successful outcome | The guest sees and acts on only that order. |
| Failure outcome | Unmatched or unverified attempts disclose nothing; repeated failures are limited. |
| Data integrity | The reference alone, or with a contact detail, never grants access. |
| Related requirements | FR-ACC-009 to FR-ACC-011, FR-RET-001, FR-RET-007 |
| Unresolved dependencies | UBD-20, UBD-25 |

### OP-11 Cart Recovery and Price Revalidation

| Aspect | Specification |
|---|---|
| Trigger | A customer returns to a saved cart. |
| Actors | Customer; System. |
| Preconditions | A saved cart exists. |
| Sequence | 1. Load the cart lines.<br>2. Re-evaluate each line's price, purchasability, and quantity against current values.<br>3. Mark lines that can no longer be bought and exclude them from checkout.<br>4. Show current prices and totals. |
| Validation | Current recorded prices; available online stock. |
| Authorization | The cart owner. |
| Successful outcome | The cart shows current conditions; nothing earlier is honoured. |
| Failure outcome | Unavailable lines are excluded; the customer can remove or adjust them. |
| Data integrity | The cart never held stock or prices. |
| Related requirements | FR-INV-015, FR-CHK-003 to FR-CHK-005 |
| Unresolved dependencies | UBD-54, UBD-56, UBD-58 |

### OP-12 Initial Inventory Setup and Verification

| Aspect | Specification |
|---|---|
| Trigger | Preparation for launch. |
| Actors | Catalog administrator; Inventory Manager; approver; Business Owner. |
| Preconditions | Catalog entered or imported and validated (FR-MIG-001 to FR-MIG-003). |
| Sequence | 1. Count physical stock for each SKU.<br>2. Record the count and the existing record quantity; review differences (FR-MIG-004).<br>3. Record the initial online allocation (FR-MIG-005).<br>4. Approve opening stock by a person other than the importer (FR-MIG-006). Opening movements are created.<br>5. Produce the verification report (FR-MIG-007). |
| Validation | Each SKU exists; quantities non-negative; approval recorded. |
| Authorization | PG-MIG; approval separated. |
| Successful outcome | Every SKU has opening movements; quantities agree with the approved count. |
| Failure outcome | Unapproved stock is not sellable. |
| Data integrity | Opening movements are the first entries in each SKU's history. |
| Related requirements | FR-INV-004, FR-MIG-001 to FR-MIG-007 |
| Unresolved dependencies | UBD-03, UBD-06, UBD-27, UBD-41, UBD-61 |

---

## 8. Concurrency and Data Integrity

The required business outcome is stated; the mechanism is left to architecture and database design.

| ID | Situation | Required outcome | Requirements |
|---|---|---|---|
| CI-01 | Several customers try to reserve the same stock | Reservations are granted only while units are available; total reserved never exceeds sellable; the others fail with no partial order | FR-INV-016, OP-02 |
| CI-02 | The same order submission arrives more than once | One order; later submissions return the same order reference and cause no further reservation or charge | FR-CHK-018 |
| CI-03 | Dispatch is confirmed more than once | One deduction and one consumption; later confirmations change nothing | FR-DLV-005, FR-INV-021 |
| CI-04 | Pickup collection is confirmed more than once | One collection and one deduction; later confirmations are refused | FR-PUP-006 |
| CI-05 | Cancellation and dispatch or collection are decided at nearly the same time | Exactly one succeeds. If handover was recorded first, the cancellation is refused; if cancellation was recorded first, handover is refused | OP-03, OP-04, OP-05 |
| CI-06 | Two stock adjustments, or an adjustment and an order, affect the same SKU at once | Each is applied to the result of the other; no quantity goes negative; reserved never exceeds sellable | FR-INV-002, FR-INV-011 |
| CI-07 | An external notification or payment confirmation is received or processed more than once | One customer notification per event; one payment effect | FR-NOT-011, FR-PAY-006 |
| CI-08 | An operation is interrupted or fails part-way | No partial records; the operation can be repeated safely | FR-CHK-019, SRS-NFR-015 |
| CI-09 | A payment is verified after its order expired and its stock was sold | No reservation is restored and no oversold order is created; the payment becomes a financial exception | FR-INV-023, FR-PAY-013 |

---

## 9. Payment and Currency Dependencies

The behaviours below cannot be finalized until the deferred payment and currency decisions are made. Everything else in this document can proceed.

| Area | Behaviour waiting on decisions | Decisions | Requirements |
|---|---|---|---|
| Checkout | Methods offered per fulfillment method; currency of the order; delivery charge | UBD-11, UBD-10, UBD-14, UBD-54 | FR-CHK-012, FR-CHK-013, FR-CHK-014, FR-PAY-027 |
| Order | Confirmation of online-paid orders; expiry period; retry; late payment | UBD-11, UBD-15, UBD-57 | FR-ORD-005, FR-PAY-008, FR-PAY-009, FR-PAY-013 |
| Fulfillment | Cash handover; cash on delivery confirmation; payment before pickup | UBD-19, UBD-46, UBD-47 | FR-DLV-007, FR-PAY-011, FR-PAY-012, FR-PUP-007 |
| Cancellation | Refund of a paid cancelled order | UBD-21, UBD-44 | FR-RET-006, FR-PAY-019 |
| Refund | Method, currency, timing, partial refunds, delivery charge | UBD-21 | FR-PAY-021, FR-PAY-022 |
| Currency | Rate source, frequency, rounding, presentation | UBD-07, UBD-08, UBD-09, UBD-54 | FR-PAY-025, FR-LOC-007 |
| Finance | Reconciliation, settlement, fees, tax, invoicing, financial reports | UBD-10, UBD-22, UBD-23, UBD-46, UBD-59 | FR-PAY-015, FR-PAY-016, FR-PAY-017, FR-ADM-007 |

Requirements marked payment-dependent: FR-CAT-011, FR-INV-019, FR-INV-020, FR-INV-023, FR-CHK-012, FR-ORD-002, FR-ORD-005, FR-ORD-006, FR-DLV-005, FR-DLV-008, FR-PUP-004, FR-PUP-007, FR-PUP-009 to FR-PUP-012, FR-RET-006, FR-RET-008, FR-RET-011, FR-ADM-006, FR-ADM-007, FR-LOC-007, FR-PAY-001 to FR-PAY-028 (50). Of these, 8 are Deferred and 15 Conditional; the others state safety obligations that hold whatever is decided.

---

## 10. Traceability

### 10.1 Summary

| Measure | Count |
|---|---|
| Functional SRS requirements (all except SRS-NFR) | 314 |
| — Covered | 245 |
| — Partially covered | 4 |
| — Conditional | 48 |
| — Deferred | 10 |
| — Later release | 4 |
| — Requires clarification | 0 |
| — Non-functional or outside this document's scope | 3 |
| Non-functional SRS requirements cited for context, not counted as coverage | 6 |
| Business requirements reached through SRS to a functional requirement | 165 of the 170 that SRS-001 covers (180 in BA-002). Not reached: BR-ADM-011 Responsive Administration Dashboard (only SRS-ADM-010); BR-CUS-015 Accessibility Target (only SRS-NFR-031, SRS-NFR-032, SRS-NFR-033, SRS-NFR-034, SRS-NFR-035, SRS-NFR-036, SRS-NFR-037, SRS-NFR-041, SRS-NFR-042); BR-CUS-016 Mobile-First Responsive Storefront (only SRS-NFR-025); BR-MIG-008 Staff Onboarding (only SRS-NFR-024); BR-MIG-010 Post-Launch Operational Support (only SRS-NFR-024, SRS-NFR-030). All are non-functional and belong to Task 09 |
| Business rules inherited by functional requirements | 322 of the 322 cited in SRS-001 (331 in BA-005) |
| Business acceptance criteria referenced | 41 of 43 |

The chain is business requirement → SRS requirement → functional requirement. Each functional requirement row lists the SRS requirements it serves and the business requirements, business rules, and acceptance criteria inherited from them. Dispositions follow each SRS requirement's own maturity and release, so merging never makes a firm obligation look conditional.

### 10.2 SRS Requirement Coverage

| SRS requirement | Business requirements | Functional requirements | Disposition |
|---|---|---|---|
| SRS-CAT-001 Category browsing | BR-CAT-002, BR-SAL-001 | FR-STO-001 | Covered |
| SRS-CAT-002 Product search | BR-CAT-009 | FR-STO-002 | Covered |
| SRS-CAT-003 Product filtering | BR-CAT-009 | FR-STO-003 | Covered |
| SRS-CAT-004 Product sorting | BR-CAT-009 | FR-STO-003 | Covered |
| SRS-CAT-005 Product details | BR-CAT-001, BR-CAT-005, BR-CAT-006, BR-CAT-008 | FR-STO-004 | Covered |
| SRS-CAT-006 Variant selection | BR-CAT-003 | FR-STO-004 | Covered |
| SRS-CAT-007 Availability from online stock | BR-CAT-005, BR-INV-003 | FR-CAT-010, FR-STO-005 | Covered |
| SRS-CAT-008 Out-of-stock indicator | BR-CAT-011 | FR-STO-005 | Covered |
| SRS-CAT-009 Purchase eligibility | BR-CAT-005, BR-CAT-011, BR-SAL-006 | FR-CAT-010 | Covered |
| SRS-CUS-015 Verified-purchase reviews | BR-CUS-012 | FR-CAT-012 | Later release |
| SRS-CUS-016 Wishlist | BR-CUS-011 | FR-CAT-013 | Later release |
| SRS-CAT-010 Single product record | BR-CAT-001 | FR-CAT-001, FR-CAT-003 | Covered |
| SRS-CAT-011 Category maintenance | BR-CAT-002, BR-ADM-002 | FR-CAT-002 | Covered |
| SRS-CAT-012 Category before publication | BR-CAT-002 | FR-CAT-006 | Covered |
| SRS-CAT-013 SKU for every sellable item | BR-CAT-003, BR-CAT-004 | FR-CAT-004 | Covered |
| SRS-CAT-014 SKU uniqueness | BR-CAT-004 | FR-CAT-004 | Covered |
| SRS-CAT-015 Unique variant combinations | BR-CAT-003 | FR-CAT-004 | Covered |
| SRS-CAT-016 Product images | BR-CAT-006, BR-ADM-002 | FR-CAT-008 | Covered |
| SRS-CAT-017 Publication and withdrawal | BR-CAT-007 | FR-CAT-006 | Covered |
| SRS-CAT-018 Minimum information before publication | BR-CAT-007, BR-CAT-008 | FR-CAT-007 | Conditional |
| SRS-CAT-019 Archival instead of deletion | BR-CAT-001, BR-ORD-006 | FR-CAT-009 | Covered |
| SRS-CAT-020 Archival guard | BR-CAT-007 | FR-CAT-009 | Covered |
| SRS-CAT-021 Controlled SKU correction | BR-CAT-004, BR-SEC-007 | FR-CAT-005 | Covered |
| SRS-CAT-022 Product lifecycle | BR-CAT-007 | FR-CAT-006 | Covered |
| SRS-CUS-001 Registration | BR-CUS-001 | FR-ACC-001 | Covered |
| SRS-CUS-002 One account per email address | BR-CUS-001 | FR-ACC-001 | Covered |
| SRS-CUS-003 Contact verification at registration | BR-CUS-001 | FR-ACC-002 | Conditional |
| SRS-CUS-004 Sign-in | BR-CUS-001, BR-SEC-003 | FR-ACC-003 | Covered |
| SRS-CUS-005 Account recovery | BR-CUS-001 | FR-ACC-004 | Conditional |
| SRS-CUS-006 Profile maintenance | BR-CUS-010 | FR-ACC-005 | Covered |
| SRS-CUS-007 Saved addresses | BR-CUS-006 | FR-ACC-006 | Covered |
| SRS-CUS-008 Registered order history | BR-CUS-004, BR-ORD-004 | FR-ACC-007 | Covered |
| SRS-CUS-009 Guest purchasing | BR-CUS-002, BR-SAL-003 | FR-ACC-008, FR-CHK-006 | Covered |
| SRS-CUS-010 Guest order verification | BR-CUS-008, BR-SEC-010 | FR-ACC-009 | Covered |
| SRS-CUS-011 Order reference alone is insufficient | BR-CUS-008, BR-SEC-010 | FR-ACC-009 | Covered |
| SRS-CUS-012 Guest requests | BR-CUS-008 | FR-ACC-010, FR-RET-001 | Covered |
| SRS-CUS-013 Guest orders stay separate | BR-CUS-002 | FR-ACC-012 | Conditional |
| SRS-CUS-014 Account closure | BR-CUS-005 | FR-ACC-013 | Covered |
| SRS-CUS-020 Published customer policies | BR-CUS-014 | FR-STO-007 | Covered |
| SRS-CUS-021 Necessary personal information only | BR-CUS-005, BR-CUS-003 | FR-ACC-001, FR-CHK-007 | Covered |
| SRS-SAL-001 Add to cart | BR-SAL-002 | FR-CHK-001 | Covered |
| SRS-SAL-002 One line per SKU | BR-SAL-002 | FR-CHK-001 | Covered |
| SRS-SAL-003 Update and remove cart lines | BR-SAL-002 | FR-CHK-002 | Covered |
| SRS-SAL-004 Quantity against availability | BR-SAL-002, BR-SAL-006 | FR-CHK-002 | Covered |
| SRS-SAL-005 Cart reflects current conditions | BR-SAL-005, BR-SAL-013 | FR-CHK-003 | Covered |
| SRS-SAL-006 Cart persistence | BR-SAL-013 | FR-CHK-004 | Covered |
| SRS-SAL-007 Persisted cart guarantees nothing | BR-SAL-013, BR-SAL-005, BR-SAL-006 | FR-CHK-004 | Covered |
| SRS-SAL-008 Cart retention and sign-in merge | BR-SAL-013 | FR-CHK-005 | Conditional |
| SRS-SAL-009 Cart amounts state their currency | BR-SAL-008, BR-CUR-007 | FR-CHK-003 | Covered |
| SRS-SAL-010 Guest and registered checkout | BR-SAL-003, BR-SAL-004 | FR-CHK-006 | Covered |
| SRS-SAL-011 Contact details at checkout | BR-CUS-003, BR-LOC-007 | FR-CHK-007 | Covered |
| SRS-SAL-012 Fulfillment method selection | BR-SAL-009 | FR-CHK-008 | Covered |
| SRS-SAL-013 Delivery address and service area | BR-SAL-009, BR-FUL-001 | FR-CHK-009 | Covered |
| SRS-SAL-014 Pickup location | BR-SAL-009, BR-FUL-002 | FR-CHK-010 | Conditional |
| SRS-SAL-015 Fulfillment estimate before confirmation | BR-FUL-015 | FR-CHK-011, FR-DLV-014 | Covered |
| SRS-SAL-016 Payment methods by fulfillment method | BR-SAL-010 | FR-CHK-012 | Conditional |
| SRS-SAL-017 Price verification at placement | BR-SAL-005 | FR-CHK-015 | Covered |
| SRS-SAL-018 Changed total confirmation | BR-SAL-005, BR-SAL-008 | FR-CHK-015 | Covered |
| SRS-SAL-019 Order total presentation | BR-SAL-008, BR-CUR-005 | FR-CHK-013 | Covered |
| SRS-SAL-020 Undecided delivery charge | BR-SAL-008 | FR-CHK-014 | Conditional |
| SRS-SAL-021 Explicit confirmation | BR-SAL-001, BR-ORD-001 | FR-CHK-017 | Covered |
| SRS-SAL-022 One attempt, one order | BR-SAL-011 | FR-CHK-018 | Covered |
| SRS-SAL-023 Interrupted checkout | BR-SAL-001 | FR-CHK-019 | Covered |
| SRS-SAL-024 Failed checkout | BR-SAL-001, BR-SAL-006 | FR-CHK-019 | Covered |
| SRS-SAL-025 Terms acceptance | BR-CUS-014 | FR-CHK-016 | Conditional |
| SRS-SAL-026 No discounts in Release 1 | BR-SAL-012, BR-SAL-005 | FR-CHK-020 | Covered |
| SRS-INV-001 Single inventory location | BR-INV-001 | FR-INV-001 | Covered |
| SRS-INV-002 Online allocation record | BR-INV-014 | FR-INV-002 | Covered |
| SRS-INV-003 Online quantity categories | BR-INV-003, BR-INV-009, BR-INV-010, BR-INV-014 | FR-INV-002 | Covered |
| SRS-INV-004 Derived available stock | BR-INV-003 | FR-INV-002 | Covered |
| SRS-INV-005 Non-negative quantities | BR-INV-005 | FR-INV-002, FR-INV-011 | Partially covered. Applied with FR-INV-011 (Section 12.2, finding 4). |
| SRS-INV-006 Allocation transfers | BR-INV-016 | FR-INV-007 | Covered |
| SRS-INV-007 Transfers respect reservations | BR-INV-016 | FR-INV-007 | Covered |
| SRS-INV-008 Transfer authority | BR-INV-016, BR-SEC-005 | FR-INV-008 | Conditional |
| SRS-INV-009 Stock movements | BR-INV-006, BR-INV-013 | FR-INV-003 | Covered |
| SRS-INV-010 Immutable movements | BR-INV-006 | FR-INV-003 | Covered |
| SRS-INV-011 Quantities agree with movements | BR-INV-002, BR-INV-006 | FR-INV-004 | Covered |
| SRS-INV-012 Damaged stock | BR-INV-009 | FR-INV-013 | Covered |
| SRS-INV-013 Returned stock held apart | BR-INV-010, BR-RET-006 | FR-INV-014 | Covered |
| SRS-INV-014 Restoration only by decision | BR-INV-010, BR-RET-005 | FR-INV-014 | Covered |
| SRS-INV-015 Stock adjustments | BR-INV-008, BR-SEC-009 | FR-INV-009 | Covered |
| SRS-INV-016 Adjustment approval | BR-INV-008, BR-SEC-002 | FR-INV-010 | Covered |
| SRS-INV-017 Adjustments that break reservations | BR-INV-008 | FR-INV-011, FR-INV-024 | Covered |
| SRS-INV-018 Reconciliation by count | BR-INV-012 | FR-INV-012, FR-INV-024 | Covered |
| SRS-INV-019 Low-stock visibility | BR-INV-011 | FR-INV-006 | Covered |
| SRS-INV-020 Stock visibility | BR-ADM-003, BR-INV-003 | FR-INV-005 | Covered |
| SRS-INV-021 Reservation at order placement | BR-INV-004 | FR-INV-015 | Covered |
| SRS-INV-022 Whole lines only | BR-INV-004, BR-INV-005 | FR-INV-015 | Covered |
| SRS-INV-023 Competing orders | BR-INV-005 | FR-INV-016 | Covered |
| SRS-INV-024 A cart reserves nothing | BR-INV-004, BR-SAL-013 | FR-INV-015 | Covered |
| SRS-INV-025 A reservation ends once | BR-INV-004 | FR-INV-017 | Covered |
| SRS-INV-026 Release on cancellation | BR-INV-004, BR-ORD-005 | FR-INV-018, FR-RET-005 | Covered |
| SRS-INV-027 Release on expiry | BR-INV-004, BR-PAY-009 | FR-INV-019 | Conditional |
| SRS-INV-028 Offline-payment orders | BR-INV-004 | FR-INV-020 | Covered |
| SRS-INV-029 Deduction at handover | BR-INV-017 | FR-INV-021 | Covered |
| SRS-INV-030 No double deduction | BR-INV-017, BR-FUL-012 | FR-INV-021 | Covered |
| SRS-INV-031 Uncollected pickup reservations | BR-FUL-013 | FR-INV-022, FR-PUP-012 | Covered |
| SRS-INV-032 Failed payment keeps the reservation | BR-PAY-009 | FR-INV-019 | Conditional |
| SRS-INV-033 No oversold order from late payment | BR-INV-005, BR-PAY-004 | FR-INV-023 | Covered |
| SRS-INV-034 Full fulfillment only | BR-ORD-008 | FR-ORD-009 | Conditional |
| SRS-ORD-001 Order creation | BR-ORD-001 | FR-CHK-017 | Covered |
| SRS-ORD-002 Unique order reference | BR-ORD-002, BR-SAL-007 | FR-ORD-001 | Covered |
| SRS-ORD-003 Order line snapshot | BR-ORD-007 | FR-ORD-002 | Covered |
| SRS-ORD-004 Order amounts snapshot | BR-ORD-007, BR-CUR-006 | FR-ORD-002 | Covered |
| SRS-ORD-005 Contact and address snapshot | BR-ORD-007 | FR-ORD-002 | Covered |
| SRS-ORD-006 Catalog changes do not alter orders | BR-ORD-007 | FR-ORD-002 | Covered |
| SRS-ORD-007 Order confirmation outcome | BR-SAL-007 | FR-ORD-003 | Covered |
| SRS-ORD-008 Order lifecycle | BR-ORD-003 | FR-ORD-004 | Covered |
| SRS-ORD-009 Order confirmation rule | BR-ORD-003, BR-PAY-004 | FR-ORD-005 | Conditional |
| SRS-ORD-010 Independent lifecycles | BR-PAY-006, BR-ORD-004 | FR-ORD-006 | Covered |
| SRS-ORD-011 State change history | BR-ORD-003, BR-SEC-006 | FR-ORD-007 | Covered |
| SRS-ORD-012 Order status visibility | BR-ORD-004 | FR-STO-006, FR-ORD-006 | Covered |
| SRS-ORD-013 Order completion | BR-ORD-009 | FR-ORD-008 | Covered |
| SRS-ORD-014 Final states | BR-ORD-003 | FR-ORD-004 | Covered |
| SRS-ORD-015 No modification of placed orders | BR-ORD-003 | FR-ORD-009 | Conditional |
| SRS-ORD-016 Order retention and retrieval | BR-ORD-006 | FR-ORD-010 | Covered |
| SRS-ORD-017 Administrative order search | BR-ADM-004 | FR-ORD-010 | Covered |
| SRS-ORD-018 Order exceptions | BR-ORD-010 | FR-ORD-011 | Covered |
| SRS-ORD-019 Fulfillment by chosen method | BR-ORD-008 | FR-ORD-012 | Covered |
| SRS-FUL-001 Delivery orders | BR-FUL-001 | FR-DLV-001 | Covered |
| SRS-FUL-002 Service area maintenance | BR-FUL-001, BR-ADM-009 | FR-DLV-001 | Covered |
| SRS-FUL-003 Delivery preparation | BR-FUL-003 | FR-DLV-002 | Covered |
| SRS-FUL-004 Packing status | BR-FUL-004 | FR-DLV-002 | Covered |
| SRS-FUL-005 Manual delivery assignment | BR-FUL-005 | FR-DLV-003 | Covered |
| SRS-FUL-006 Delivery parties | BR-FUL-005, BR-FUL-001 | FR-DLV-004 | Conditional |
| SRS-FUL-007 Dispatch eligibility | BR-FUL-005, BR-PAY-004 | FR-DLV-005 | Covered |
| SRS-FUL-008 Dispatch records the deduction | BR-INV-017 | FR-DLV-005 | Covered |
| SRS-FUL-009 Delivery progress | BR-FUL-006 | FR-STO-006, FR-DLV-006 | Covered |
| SRS-FUL-010 Delivery confirmation | BR-FUL-007 | FR-DLV-007 | Covered |
| SRS-FUL-011 Cash-on-delivery handover | BR-PAY-002, BR-FUL-007 | FR-DLV-007 | Conditional |
| SRS-FUL-012 Failed delivery recording | BR-FUL-012 | FR-DLV-008 | Covered |
| SRS-FUL-013 Failed delivery review | BR-FUL-012 | FR-DLV-008 | Covered |
| SRS-FUL-014 Rescheduling limits | BR-FUL-012 | FR-DLV-009 | Conditional |
| SRS-FUL-015 Returned packages | BR-FUL-012, BR-INV-010 | FR-DLV-010 | Covered |
| SRS-FUL-016 Delivery party reporting | BR-FUL-007, BR-PAY-012 | FR-DLV-011 | Conditional |
| SRS-FUL-017 Pickup orders | BR-FUL-002 | FR-PUP-001 | Covered |
| SRS-FUL-018 Pickup location information | BR-FUL-002, BR-NOT-005 | FR-PUP-002 | Conditional |
| SRS-FUL-019 Pickup preparation | BR-FUL-008 | FR-PUP-003 | Covered |
| SRS-FUL-020 Ready for pickup | BR-FUL-008 | FR-PUP-004 | Covered |
| SRS-FUL-021 Pickup code issue | BR-FUL-010 | FR-PUP-005 | Covered |
| SRS-FUL-022 Pickup code verification | BR-FUL-010 | FR-PUP-006 | Covered |
| SRS-FUL-023 Pickup code scope | BR-FUL-010, BR-SEC-010 | FR-PUP-005 | Covered |
| SRS-FUL-024 Single use of a pickup code | BR-FUL-010 | FR-PUP-006 | Covered |
| SRS-FUL-025 Payment before handover | BR-PAY-003, BR-FUL-011 | FR-PUP-007 | Conditional |
| SRS-FUL-026 Collection confirmation | BR-FUL-011, BR-INV-017 | FR-PUP-006 | Covered |
| SRS-FUL-027 Uncollected orders visibility | BR-FUL-013 | FR-PUP-009 | Covered |
| SRS-FUL-028 No automatic pickup cancellation | BR-FUL-013 | FR-PUP-010 | Covered |
| SRS-FUL-029 Uncollected reminders | BR-FUL-013 | FR-PUP-011 | Covered |
| SRS-FUL-030 Uncollected order review | BR-FUL-013 | FR-PUP-012 | Covered |
| SRS-FUL-031 Pickup progress | BR-FUL-008, BR-ORD-004 | FR-STO-006, FR-PUP-008 | Covered |
| SRS-ORD-020 Customer cancellation request | BR-ORD-011 | FR-RET-001 | Covered |
| SRS-ORD-021 A request changes nothing | BR-ORD-011 | FR-RET-002 | Covered |
| SRS-ORD-022 No request after dispatch | BR-ORD-011, BR-ORD-005 | FR-RET-003 | Covered |
| SRS-ORD-023 Staff cancellation review | BR-ORD-005 | FR-RET-004 | Covered |
| SRS-ORD-024 Effects of cancellation | BR-ORD-005 | FR-RET-005 | Covered |
| SRS-ORD-025 Cancelling a paid order | BR-ORD-005, BR-PAY-008 | FR-RET-006 | Conditional |
| SRS-ORD-026 Cancellation notification | BR-NOT-006 | FR-NOT-003 | Covered |
| SRS-RET-001 Return request recording | BR-RET-001 | FR-RET-007 | Covered |
| SRS-RET-002 Return quantity limits | BR-RET-001 | FR-RET-007 | Covered |
| SRS-RET-003 Return decision | BR-RET-002 | FR-RET-008 | Conditional |
| SRS-RET-004 Return eligibility rules | BR-RET-002 | FR-RET-008 | Conditional |
| SRS-RET-005 Returned goods receipt | BR-RET-006, BR-INV-010 | FR-RET-009 | Covered |
| SRS-RET-006 Inspection and classification | BR-RET-005 | FR-RET-010 | Covered |
| SRS-RET-007 A return is not a refund | BR-RET-002, BR-PAY-008 | FR-RET-011 | Covered |
| SRS-RET-008 Return and refund history | BR-RET-007 | FR-RET-012 | Covered |
| SRS-RET-009 Refund request | BR-PAY-008 | FR-PAY-018 | Covered |
| SRS-RET-010 Refund approval | BR-RET-003, BR-SEC-008 | FR-PAY-019 | Covered |
| SRS-RET-011 Refund execution | BR-RET-004 | FR-PAY-019 | Covered |
| SRS-RET-012 Refundable amount | BR-RET-008, BR-PAY-008 | FR-PAY-020 | Covered |
| SRS-RET-013 Duplicate refund requests | BR-RET-008 | FR-PAY-020 | Covered |
| SRS-RET-014 Refund completion | BR-RET-004 | FR-PAY-021 | Conditional |
| SRS-RET-015 Refund method, currency, and amount rules | BR-PAY-008, BR-RET-004 | FR-PAY-022 | Deferred |
| SRS-PAY-001 Approved payment methods | BR-PAY-001 to BR-PAY-003 | FR-PAY-001 | Covered |
| SRS-PAY-002 Online payment capability | BR-PAY-001 | FR-PAY-002 | Deferred |
| SRS-PAY-003 Payment verification | BR-PAY-004 | FR-PAY-003 | Covered |
| SRS-PAY-004 Payment attempt records | BR-PAY-005 | FR-PAY-003 | Covered |
| SRS-PAY-005 Amount and currency check | BR-PAY-004, BR-CUR-007 | FR-PAY-004 | Conditional |
| SRS-PAY-006 Payment lifecycle | BR-PAY-006 | FR-PAY-005 | Conditional |
| SRS-PAY-007 No duplicate charge | BR-PAY-007 | FR-PAY-006 | Covered |
| SRS-PAY-008 Duplicate confirmations | BR-PAY-007 | FR-PAY-006 | Covered |
| SRS-PAY-009 Failed or abandoned payment | BR-PAY-009 | FR-PAY-007 | Covered |
| SRS-PAY-010 Payment retry | BR-PAY-009 | FR-PAY-008 | Deferred |
| SRS-PAY-011 Payment expiry | BR-PAY-009 | FR-PAY-009 | Conditional |
| SRS-PAY-012 Pending payments hold release | BR-PAY-004 | FR-PAY-010 | Covered |
| SRS-PAY-013 Offline payment recording | BR-PAY-012, BR-ADM-005 | FR-PAY-011 | Conditional |
| SRS-PAY-014 Cash handover recording | BR-PAY-012 | FR-PAY-012 | Conditional |
| SRS-PAY-015 Payments outside the normal course | BR-PAY-004, BR-PAY-010 | FR-PAY-013 | Deferred |
| SRS-PAY-016 Financial traceability | BR-PAY-011 | FR-PAY-014 | Covered |
| SRS-PAY-017 Payment reconciliation | BR-PAY-010, BR-RPT-009 | FR-PAY-015 | Conditional |
| SRS-PAY-018 Reconciliation does not rewrite records | BR-PAY-010 | FR-PAY-015 | Covered |
| SRS-PAY-019 Cash collected against handed over | BR-PAY-012, BR-PAY-010 | FR-PAY-015 | Conditional |
| SRS-PAY-020 Settlement and provider fees | BR-PAY-010 | FR-PAY-016 | Deferred |
| SRS-PAY-021 Distinct financial figures | BR-PAY-010, BR-PAY-011 | FR-PAY-014 | Covered |
| SRS-PAY-022 Tax and invoice records | BR-SAL-008 | FR-PAY-017 | Deferred |
| SRS-CUR-001 USD price per SKU | BR-CUR-001, BR-ADM-002 | FR-CAT-011 | Covered |
| SRS-CUR-002 Price change control | BR-SEC-005, BR-SEC-007 | FR-CAT-011 | Covered |
| SRS-CUR-003 Prices not retroactive | BR-SAL-005, BR-ORD-007 | FR-CAT-011 | Covered |
| SRS-CUR-004 Supported currencies | BR-CUR-007, BR-CUR-005 | FR-PAY-023 | Covered |
| SRS-CUR-005 KHR derived from USD | BR-CUR-002 | FR-PAY-023 | Covered |
| SRS-CUR-006 One controlled rate | BR-CUR-003, BR-SEC-007 | FR-PAY-024 | Conditional |
| SRS-CUR-007 No KHR without a valid rate | BR-CUR-003 | FR-PAY-023 | Covered |
| SRS-CUR-008 Rate source and frequency | BR-CUR-003 | FR-PAY-025 | Deferred |
| SRS-CUR-009 Consistent conversion and rounding | BR-CUR-004, BR-CUR-009 | FR-PAY-025 | Deferred |
| SRS-CUR-010 Currency stated with every amount | BR-CUR-007 | FR-PAY-023 | Covered |
| SRS-CUR-011 Exact monetary arithmetic | BR-CUR-008 | FR-PAY-026 | Covered |
| SRS-CUR-012 Rate preserved with transactions | BR-CUR-006, BR-ORD-007 | FR-PAY-026 | Covered |
| SRS-CUR-013 Transaction and payment currency | BR-CUR-005, BR-CUR-007 | FR-PAY-027 | Deferred |
| SRS-CUR-014 Currencies not mixed in reports | BR-CUR-007, BR-RPT-003 | FR-PAY-028 | Covered |
| SRS-SUP-001 Receiving without purchase orders | BR-SUP-002, BR-INV-007 | FR-SUP-001 | Covered |
| SRS-SUP-002 Verified receipt | BR-INV-007 | FR-SUP-002 | Covered |
| SRS-SUP-003 Receipt record | BR-SUP-003, BR-INV-007 | FR-SUP-003 | Covered |
| SRS-SUP-004 Receiving discrepancies | BR-INV-007 | FR-SUP-004 | Covered |
| SRS-SUP-005 Receipt takes effect once | BR-INV-007 | FR-SUP-005 | Covered |
| SRS-SUP-006 Supplier records | BR-SUP-001 | FR-SUP-006 | Later release |
| SRS-ADM-001 Single administration application | BR-ADM-001 | FR-ADM-001 | Covered |
| SRS-ADM-002 Product administration | BR-ADM-002 | FR-CAT-003 | Covered |
| SRS-ADM-003 Inventory administration | BR-ADM-003 | FR-INV-005 | Covered |
| SRS-ADM-004 Order administration | BR-ADM-004 | FR-ORD-012 | Covered |
| SRS-ADM-005 Payment administration | BR-ADM-005 | FR-PAY-029 | Covered |
| SRS-ADM-006 Fulfillment administration | BR-ADM-006 | FR-DLV-012 | Covered |
| SRS-ADM-007 Customer administration | BR-ADM-007 | FR-ADM-004 | Covered |
| SRS-ADM-008 Business settings | BR-ADM-009 | FR-ADM-005 | Covered |
| SRS-ADM-009 Operational overview | BR-ADM-010 | FR-ADM-002 | Covered |
| SRS-ADM-010 Responsive dashboard | BR-ADM-011 | — | Non-functional or outside this document's scope. Non-functional: responsive presentation (Task 09). |
| SRS-ADM-011 Staff alerts | BR-NOT-008 | FR-ADM-003 | Covered |
| SRS-CUS-017 Contact form | BR-CUS-009 | FR-SPT-001 | Covered |
| SRS-CUS-018 Configurable contact channels | BR-CUS-009 | FR-SPT-002 | Covered |
| SRS-CUS-019 Inquiry handling | BR-CUS-009, BR-ADM-007 | FR-SPT-003 | Covered |
| SRS-NOT-001 Order confirmation notification | BR-NOT-001 | FR-NOT-001 | Covered |
| SRS-NOT-002 Payment confirmation notification | BR-NOT-002 | FR-NOT-002 | Covered |
| SRS-NOT-003 Order status notifications | BR-NOT-003 | FR-NOT-003 | Covered |
| SRS-NOT-004 Delivery notifications | BR-NOT-004 | FR-NOT-004 | Covered |
| SRS-NOT-005 Ready-for-pickup notification | BR-FUL-009, BR-NOT-005 | FR-NOT-005 | Covered |
| SRS-NOT-006 Refund notification | BR-NOT-007 | FR-NOT-006 | Covered |
| SRS-NOT-007 In-app notifications | BR-NOT-009 | FR-NOT-007 | Covered |
| SRS-NOT-008 External notifications | BR-NOT-009, BR-CUS-007 | FR-NOT-008 | Conditional |
| SRS-NOT-009 Notification language | BR-LOC-008, BR-CUS-007 | FR-NOT-009 | Covered |
| SRS-NOT-010 One notification per event | BR-NOT-003 | FR-NOT-011 | Covered |
| SRS-NOT-011 Notification failure independence | BR-NOT-008, BR-NOT-001 | FR-NOT-012 | Covered |
| SRS-NOT-012 Failed notifications visible | BR-NOT-008 | FR-NOT-013 | Conditional |
| SRS-NOT-013 Notification content minimization | BR-SEC-003 | FR-NOT-010 | Covered |
| SRS-NOT-014 Transactional and marketing separation | BR-CUS-005 | FR-NOT-010 | Covered |
| SRS-INT-001 Payment provider interface | BR-PAY-001, BR-PAY-004, BR-RET-004 | FR-PAY-002 | Deferred |
| SRS-INT-002 Notification channel interface | BR-NOT-009, BR-CUS-007 | FR-NOT-008 | Conditional |
| SRS-INT-003 Contact verification mechanism | BR-CUS-008, BR-CUS-001 | FR-ACC-004, FR-ACC-011 | Conditional |
| SRS-INT-004 Media storage | BR-CAT-006 | FR-CAT-008 | Partially covered. Image maintenance and serving here; storage is an architecture decision. |
| SRS-INT-005 External service failure | BR-NOT-008, BR-PAY-004 | FR-CHK-019 | Covered |
| SRS-INT-006 Delivery provider integration | BR-FUL-014 | FR-DLV-013 | Later release |
| SRS-INT-007 No mandatory special hardware | BR-ADM-001 | — | Non-functional or outside this document's scope. Constraint, not behaviour: no special hardware (Task 09). |
| SRS-DAT-001 Unique identifiers | BR-ORD-002, BR-CAT-004, BR-PAY-005 | FR-ORD-001 | Covered |
| SRS-DAT-002 Preserved transaction history | BR-ORD-006, BR-INV-006, BR-PAY-011 | FR-INV-003 | Covered |
| SRS-DAT-003 Consistent financial figures | BR-CUR-008, BR-PAY-011 | FR-PAY-014 | Covered |
| SRS-DAT-004 Related records | BR-PAY-005, BR-INV-006 | — | Non-functional or outside this document's scope. Information integrity carried to database design. |
| SRS-DAT-005 Personal information retention | BR-CUS-005 | FR-ADM-011 | Conditional |
| SRS-DAT-006 Record retention | BR-ORD-006 | FR-ADM-011 | Conditional |
| SRS-DAT-007 Recorded personal data corrections | BR-CUS-010, BR-ADM-007 | FR-ACC-005 | Covered |
| SRS-SEC-001 Individual staff accounts | BR-ADM-008, BR-SEC-001 | FR-STA-001 | Covered |
| SRS-SEC-002 Staff account management | BR-ADM-008 | FR-STA-002 | Covered |
| SRS-SEC-003 Role-based permissions | BR-SEC-001 | FR-STA-004, FR-STA-006 | Covered |
| SRS-SEC-004 Multiple roles per person | BR-SEC-001, BR-SEC-002 | FR-STA-004 | Covered |
| SRS-SEC-005 Configurable role assignments | BR-SEC-001, BR-ADM-008 | FR-STA-005 | Conditional |
| SRS-SEC-006 Access approval | BR-ADM-008, BR-SEC-005 | FR-STA-003 | Conditional |
| SRS-SEC-007 Sensitive operation workflow | BR-SEC-002, BR-SEC-005 | FR-STA-007 | Covered |
| SRS-SEC-008 No self-approval | BR-SEC-002 | FR-STA-007 | Covered |
| SRS-SEC-009 Oversight arrangement | BR-SEC-002 | FR-STA-008 | Covered |
| SRS-SEC-010 Unauthorized attempts | BR-SEC-005, BR-SEC-009, BR-SEC-008 | FR-STA-006 | Covered |
| SRS-SEC-011 Administering accounts is not approving | BR-ADM-008, BR-SEC-001 | FR-STA-003 | Covered |
| SRS-SEC-012 Restricted financial and personal data | BR-SEC-003, BR-SEC-004 | FR-STA-009 | Covered |
| SRS-SEC-013 Reconciliation separate from collection | BR-SEC-004 | FR-PAY-015 | Conditional |
| SRS-SEC-014 Customer order access | BR-SEC-010 | FR-ACC-007, FR-ACC-009 | Covered |
| SRS-SEC-015 Staff authentication | BR-ADM-001, BR-SEC-001 | FR-STA-001 | Partially covered. Inactivity period is a non-functional value. |
| SRS-LOC-001 Khmer storefront | BR-LOC-001 | FR-LOC-001 | Covered |
| SRS-LOC-002 English storefront | BR-LOC-002 | FR-LOC-001 | Covered |
| SRS-LOC-003 Khmer by default | BR-LOC-003 | FR-LOC-001 | Covered |
| SRS-LOC-004 Language switching | BR-LOC-003 | FR-LOC-002 | Covered |
| SRS-LOC-005 Bilingual published content | BR-LOC-004 | FR-LOC-003 | Covered |
| SRS-LOC-006 Localized system messages | BR-LOC-004, BR-LOC-008 | FR-LOC-005 | Covered |
| SRS-LOC-007 No silent substitution | BR-LOC-004 | FR-LOC-004 | Covered |
| SRS-LOC-008 Bilingual content maintenance | BR-CAT-008, BR-LOC-004 | FR-LOC-006 | Covered |
| SRS-LOC-009 Khmer text rendering | BR-LOC-006 | FR-LOC-010 | Partially covered. Text handling here; legibility belongs to non-functional requirements. |
| SRS-LOC-010 Currency presentation | BR-LOC-005 | FR-LOC-007 | Conditional |
| SRS-LOC-011 Cambodian contact and address formats | BR-LOC-007 | FR-CHK-007, FR-LOC-008 | Covered |
| SRS-LOC-012 English dashboard | BR-LOC-009 | FR-LOC-009 | Covered |
| SRS-LOC-013 Dashboard localization readiness | BR-LOC-009 | FR-LOC-009 | Covered |
| SRS-MIG-001 Initial product setup | BR-MIG-001, BR-MIG-004 | FR-MIG-001 | Covered |
| SRS-MIG-002 Import validation | BR-MIG-004 | FR-MIG-002 | Covered |
| SRS-MIG-003 Duplicate detection | BR-MIG-004, BR-CAT-004 | FR-MIG-003 | Covered |
| SRS-MIG-004 Opening stock recording | BR-MIG-006 | FR-MIG-004 | Covered |
| SRS-MIG-005 Count against existing records | BR-MIG-005, BR-MIG-002 | FR-MIG-004 | Covered |
| SRS-MIG-006 Initial online allocation | BR-MIG-006 | FR-MIG-005 | Conditional |
| SRS-MIG-007 Opening stock approval | BR-MIG-006 | FR-MIG-006 | Covered |
| SRS-MIG-008 Migration verification report | BR-MIG-004, BR-MIG-012 | FR-MIG-007 | Covered |
| SRS-MIG-009 No existing electronic system | BR-MIG-002 | FR-MIG-008 | Covered |
| SRS-MIG-010 Historical data import | BR-MIG-011 | FR-MIG-009 | Conditional |
| SRS-MIG-011 Existing customer records | BR-MIG-003 | FR-MIG-009 | Conditional |
| SRS-RPT-001 Sales report | BR-RPT-001 | FR-ADM-007 | Covered |
| SRS-RPT-002 Order report | BR-RPT-002 | FR-ADM-006 | Covered |
| SRS-RPT-003 Payment report | BR-RPT-003 | FR-ADM-007 | Covered |
| SRS-RPT-004 Inventory report | BR-RPT-004 | FR-ADM-006 | Covered |
| SRS-RPT-005 Stock movement report | BR-RPT-005, BR-INV-016 | FR-ADM-006 | Covered |
| SRS-RPT-006 Refund report | BR-RPT-006 | FR-ADM-007 | Covered |
| SRS-RPT-007 Fulfillment report | BR-RPT-007 | FR-ADM-006 | Covered |
| SRS-RPT-008 Cancellation and return report | BR-RPT-002, BR-RPT-006 | FR-ADM-006 | Covered |
| SRS-RPT-009 Performance summary | BR-RPT-008 | FR-ADM-008 | Covered |
| SRS-RPT-010 Reconciliation reports | BR-RPT-009 | FR-PAY-015 | Conditional |
| SRS-RPT-011 Administrative activity report | BR-SEC-006 | FR-ADM-009 | Covered |
| SRS-RPT-012 Report access | BR-SEC-004 | FR-ADM-010 | Covered |
| SRS-SEC-016 Audit record of administrative actions | BR-SEC-006, BR-SEC-007 | FR-STA-010 | Covered |
| SRS-SEC-017 Values before and after | BR-SEC-006, BR-SEC-007 | FR-STA-010 | Covered |
| SRS-SEC-018 Reasons for sensitive actions | BR-SEC-005 | FR-STA-011 | Covered |
| SRS-SEC-019 Tamper-resistant audit record | BR-SEC-006 | FR-STA-010 | Covered |
| SRS-SEC-020 Order-caused changes | BR-INV-013 | FR-STA-010 | Covered |
| SRS-SEC-021 Audit records limit exposure | BR-SEC-003 | FR-STA-012 | Covered |
| SRS-SEC-022 Audit retention | BR-SEC-006 | FR-ADM-011 | Conditional |

### 10.3 Business Acceptance References

The criteria below are carried to the functional requirements that will demonstrate them, as a starting point for acceptance criteria (Task 11).

| Criterion | Functional requirements |
|---|---|
| BAC-01 Customers can browse categories, search, and view products with their variants, images, and availability. Auth… | FR-CAT-001 to FR-CAT-004, FR-CAT-006 to FR-CAT-011, FR-STO-001 to FR-STO-005, FR-ADM-005 |
| BAC-02 Customers can use the storefront in Khmer and in English, switch between them, and read correctly displayed Kh… | FR-CAT-007, FR-CAT-008, FR-STO-004, FR-LOC-001 to FR-LOC-006, FR-LOC-010 |
| BAC-03 Customers see prices in USD and KHR. Every KHR price is the USD price converted at the business's controlled r… | FR-CAT-011, FR-CHK-013, FR-LOC-007, FR-PAY-023 to FR-PAY-025, FR-PAY-027 |
| BAC-04 Customers can place an order without creating an account. | FR-ACC-001, FR-ACC-008, FR-ACC-012, FR-CHK-006, FR-CHK-007 |
| BAC-05 Registered customers can register with an email address and password, sign in, recover access, check out with… | FR-ACC-001 to FR-ACC-007, FR-ACC-011, FR-CHK-006 |
| BAC-06 A guest can look up their own order with the order reference after proving control of the contact detail used… | FR-ACC-004, FR-ACC-007, FR-ACC-009 to FR-ACC-011, FR-PUP-005, FR-RET-001 |
| BAC-07 Before confirming, the customer sees an itemized total and its currency, and the confirmed order matches it ex… | FR-STA-006, FR-CAT-011, FR-STO-001, FR-CHK-001 to FR-CHK-004, FR-CHK-013 to FR-CHK-015, FR-CHK-017, FR-CHK-019, FR-CHK-020, FR-ORD-001, FR-ORD-003, FR-PAY-014, FR-PAY-017, FR-PAY-026 |
| BAC-08 Orders cannot reserve more stock than is available. | FR-CAT-010, FR-INV-001, FR-INV-002, FR-INV-005, FR-INV-011, FR-INV-015, FR-INV-016, FR-INV-023, FR-STO-005, FR-CHK-002, FR-CHK-004, FR-CHK-019 |
| BAC-09 Cancelled and expired orders release the stock they reserved. An accepted cash-on-delivery or pay-at-pickup or… | FR-INV-015, FR-INV-017 to FR-INV-020, FR-RET-005 |
| BAC-10 Customers can choose home delivery or in-store pickup and give contact and address details in the forms used i… | FR-CHK-007 to FR-CHK-010, FR-LOC-008 |
| BAC-11 Delivery orders can be paid online or in cash on delivery. Pickup orders can be paid online or at pickup. | FR-CHK-012, FR-DLV-007, FR-PUP-007, FR-PAY-001, FR-PAY-002 |
| BAC-12 An online payment counts as paid only once verified. A failed payment does not produce a paid order. Repeating… | FR-INV-019, FR-INV-023, FR-CHK-018, FR-CHK-019, FR-ORD-005, FR-DLV-005, FR-PAY-002 to FR-PAY-004, FR-PAY-006 to FR-PAY-010, FR-PAY-013 |
| BAC-13 Every order has a unique reference, and its order, payment, and fulfillment states can be seen separately by s… | FR-ACC-007, FR-STO-006, FR-CHK-017, FR-ORD-001, FR-ORD-004 to FR-ORD-007, FR-ORD-009, FR-ORD-010, FR-ORD-012, FR-PUP-008, FR-PAY-005 |
| BAC-14 Past orders keep the product details, price, currency, and exchange rate that applied when they were placed. | FR-CAT-009, FR-CAT-011, FR-INV-003, FR-ORD-002, FR-ORD-010, FR-ADM-011, FR-PAY-026 |
| BAC-15 Staff can take a delivery order through preparation, packing, manual assignment to the business's own delivery… | FR-STO-006, FR-CHK-009, FR-ORD-009, FR-ORD-012, FR-DLV-001 to FR-DLV-007, FR-DLV-011, FR-DLV-012 |
| BAC-16 Staff can mark a pickup order ready. The customer is notified and receives a unique pickup code. Staff verify… | FR-STO-006, FR-CHK-010, FR-ORD-008, FR-PUP-001 to FR-PUP-008, FR-NOT-005 |
| BAC-17 Failed deliveries, uncollected pickup orders, and other exceptions can be recorded, reviewed by staff, and clo… | FR-INV-021, FR-INV-022, FR-CHK-019, FR-ORD-011, FR-DLV-008 to FR-DLV-010, FR-PUP-009 to FR-PUP-012, FR-NOT-012, FR-NOT-013, FR-ADM-003 |
| BAC-18 A customer can ask to cancel before dispatch or collection. Authorized staff review the request and can cancel… | FR-INV-018, FR-RET-001 to FR-RET-006, FR-NOT-003 |
| BAC-19 Authorized staff can approve and record a refund. The person who approves a refund is not the person who execu… | FR-RET-006, FR-RET-011, FR-RET-012, FR-NOT-006, FR-PAY-002, FR-PAY-018 to FR-PAY-022 |
| BAC-20 Staff can receive goods into stock with a traceable record of what was received, from where, and by whom. | FR-SUP-001 to FR-SUP-005 |
| BAC-21 Staff can adjust stock with a stated reason. Every stock change is traceable to a person or an order. Damaged… | FR-STA-010, FR-INV-002 to FR-INV-005, FR-INV-009 to FR-INV-011, FR-INV-013, FR-INV-014, FR-DLV-010, FR-RET-009 |
| BAC-22 Initial inventory has been counted, verified, and approved as opening stock, and the opening online allocation… | FR-INV-004, FR-INV-012, FR-MIG-004 to FR-MIG-006, FR-MIG-008 |
| BAC-23 Staff can use only the functions of their role. Unauthorized staff cannot perform restricted operations such a… | FR-STA-001 to FR-STA-007, FR-STA-011, FR-CAT-011, FR-INV-008, FR-INV-009, FR-ADM-001, FR-PAY-019 |
| BAC-24 Important administrative actions are recorded with who did what and when, and staff cannot alter the record. | FR-STA-010, FR-CAT-005, FR-CAT-011, FR-ORD-007, FR-DLV-001, FR-ADM-005, FR-ADM-009, FR-ADM-011, FR-PAY-024 |
| BAC-25 Customers receive order notifications, including confirmation, payment confirmation where applicable, and stat… | FR-NOT-001 to FR-NOT-004, FR-NOT-007 to FR-NOT-009, FR-NOT-011, FR-NOT-012, FR-LOC-005 |
| BAC-26 Online payments, cash on delivery, payments at pickup, and refunds can be reconciled against orders for a chos… | FR-INV-003, FR-CHK-003, FR-ORD-001, FR-DLV-011, FR-PAY-003, FR-PAY-004, FR-PAY-011 to FR-PAY-016, FR-PAY-023, FR-PAY-027 to FR-PAY-029 |
| BAC-27 Essential reports on sales, orders, payments, inventory, stock movements, refunds, and fulfillment are availab… | FR-INV-006, FR-ADM-002, FR-ADM-006 to FR-ADM-008, FR-PAY-028 |
| BAC-28 Customers can send an enquiry through the contact form and can see the business's contact channels. Support st… | FR-ACC-005, FR-SPT-001 to FR-SPT-003, FR-ADM-004, FR-ADM-005 |
| BAC-29 Product data has been validated before launch. Every product on sale has a unique SKU, a USD price, a category… | FR-CAT-004, FR-CAT-005, FR-CAT-008, FR-STO-004, FR-ORD-001, FR-MIG-001 to FR-MIG-003, FR-MIG-007 |
| BAC-30 Online stock is held as a separate allocation. A sale in the physical store changes no online quantity. Stock… | FR-INV-002, FR-INV-007, FR-INV-008, FR-ADM-006 |
| BAC-31 Staff are trained and assigned to roles, working procedures are agreed, business acceptance testing is complet… | FR-MIG-007 |
| BAC-32 Customer personal information and financial information are visible only to the customer concerned and to staf… | FR-ACC-001, FR-ACC-003, FR-ACC-013, FR-STA-009, FR-STA-012, FR-CHK-007, FR-NOT-010, FR-ADM-010, FR-ADM-011, FR-PAY-015 |
| BAC-33 The policies customers rely on are approved and published before launch: delivery, cancellation, return, and p… | FR-STO-007, FR-CHK-016, FR-RET-008, FR-RET-011 |
| BAC-34 Support arrangements for the period after launch are in place. | — |
| BAC-35 A product with no available stock stays visible with an out-of-stock indicator and cannot be ordered. | FR-CAT-010, FR-STO-005 |
| BAC-36 Staff can carry out their tasks in the Administration Dashboard in English. | FR-LOC-009 |
| BAC-37 A cart survives an interrupted session. At checkout, prices and stock are checked again, and a kept cart has h… | FR-INV-015, FR-CHK-003 to FR-CHK-005 |
| BAC-38 Stock is deducted once, at delivery dispatch or confirmed pickup collection, and the reservation is consumed a… | FR-INV-021, FR-DLV-005, FR-PUP-006 |
| BAC-39 Staff can record a return request, approve or reject it, receive and inspect the goods, classify them, and tra… | FR-INV-014, FR-RET-007, FR-RET-010 |
| BAC-40 A sensitive operation records who requested, approved, and executed it. The approver is not the executor, and… | FR-STA-004, FR-STA-007, FR-STA-008, FR-INV-010 |
| BAC-41 Before confirming an order, the customer sees the estimated delivery or pickup readiness time set by staff, de… | FR-CHK-011, FR-DLV-014, FR-ADM-005 |
| BAC-42 A purchase can be completed on a phone, a tablet, and a desktop computer. The Administration Dashboard adapts… | — |
| BAC-43 The storefront and the dashboard have been tested against WCAG 2.2 AA as the target, including keyboard naviga… | FR-CAT-008, FR-LOC-002 |

---

## 11. Implementation Readiness

### 11.1 Readiness by Module

| Module | Readiness | Requirements | Upstream modules | Business decisions open | Architecture decisions | Database design needed | External integrations | Testing considerations |
|---|---|---|---|---|---|---|---|---|
| 01 Authentication and Customer Accounts | **Conditionally ready** | 13 (4 conditional, 0 deferred) | STA (audit), LOC | UBD-13, UBD-25, UBD-29, UBD-58 | Session and credential handling; contact verification mechanism | Customer, address, order ownership | Notification channel for verification (UBD-25) | Guest access abuse cases; enumeration; recovery |
| 02 Staff Management and Authorization | **Conditionally ready** | 12 (2 conditional, 0 deferred) | Platform foundation | UBD-27, UBD-29, UBD-43, UBD-44, UBD-46, UBD-47, UBD-52 | Authorization model enforced by the system; audit store | Staff, roles, permission groups, sensitive requests | None | Separation across multiple roles; refused attempts |
| 03 Product Catalog | **Conditionally ready** | 13 (1 conditional, 0 deferred) | STA, LOC | UBD-06, UBD-27, UBD-31, UBD-38, UBD-41, UBD-50, UBD-62 | Media storage | Product, SKU, category, images, prices | Media storage | Publication rules; SKU uniqueness; archival guards |
| 04 Inventory Management | **Conditionally ready** | 23 (2 conditional, 0 deferred) | CAT, STA | UBD-11, UBD-15, UBD-19, UBD-20, UBD-27, UBD-32, UBD-45, UBD-47, UBD-56, UBD-57, UBD-61 | Concurrency control for reservations | Quantities, movements, reservations | None | Concurrent reservation; once-only deduction; replay of movements |
| 05 Supplier and Goods Receiving | **Ready for design** | 6 (0 conditional, 0 deferred) | INV | None | None beyond INV | Receipts and discrepancies | None | Duplicate receipt; damaged on arrival |
| 06 Customer Storefront | **Ready for design** | 7 (0 conditional, 0 deferred) | CAT, INV, LOC | UBD-12, UBD-14, UBD-20, UBD-29, UBD-31, UBD-41, UBD-50 | Search approach | None beyond CAT | None | Khmer search; availability from online stock only |
| 07 Shopping Cart and Checkout | **Conditionally ready** | 20 (5 conditional, 0 deferred) | STO, INV, ACC | UBD-11, UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-31, UBD-32, UBD-33, UBD-54, UBD-58, UBD-63 | Idempotent submission; atomic placement | Cart, purchase attempt | Payment provider (deferred) | Duplicate submission; price tampering; changed total |
| 08 Order Management | **Conditionally ready** | 12 (2 conditional, 0 deferred) | CHK, INV | UBD-10, UBD-11, UBD-19, UBD-25, UBD-29, UBD-56 | State handling across lifecycles | Order, lines, snapshots, history | None | Prohibited transitions; snapshot stability |
| 09 Home Delivery | **Conditionally ready** | 14 (4 conditional, 0 deferred) | ORD, INV | UBD-11, UBD-12, UBD-13, UBD-19, UBD-21, UBD-27, UBD-33, UBD-63 | None beyond ORD | Delivery records, parties, attempts | None in Release 1 | Dispatch preconditions; failed delivery; redelivery without second deduction |
| 10 Store Pickup | **Conditionally ready** | 12 (2 conditional, 0 deferred) | ORD, INV | UBD-11, UBD-21, UBD-25, UBD-32, UBD-33, UBD-47 | Pickup code generation | Pickup code, collection records | None | Wrong code; repeat collection; no automatic cancellation |
| 11 Cancellation and Returns | **Conditionally ready** | 12 (2 conditional, 0 deferred) | ORD, INV, DLV, PUP | UBD-19, UBD-20, UBD-21, UBD-27, UBD-44 | None beyond ORD | Requests, returns, inspection | None | Race with dispatch; inspection before restoration |
| 12 Customer Support | **Ready for design** | 3 (0 conditional, 0 deferred) | ACC, ORD | UBD-27 | None | Inquiries | None | Order lookup restricted to authorized staff |
| 13 Notifications | **Conditionally ready** | 13 (2 conditional, 0 deferred) | ORD | UBD-12, UBD-25, UBD-29, UBD-33 | Outbound messaging with failure handling | Notification records | Notification providers (UBD-25) | One message per event; failure does not reverse |
| 14 Administration and Reporting | **Conditionally ready** | 11 (1 conditional, 0 deferred) | All operational modules | UBD-19, UBD-21, UBD-25, UBD-27, UBD-29, UBD-34, UBD-59, UBD-61 | Reporting without delaying orders | Read models for reports | None | Report totals against records; access per report |
| 15 Localization and Configuration | **Conditionally ready** | 10 (1 conditional, 0 deferred) | Platform foundation | UBD-09, UBD-13, UBD-25, UBD-41, UBD-50, UBD-54 | Text resources separate from behaviour | Bilingual content fields | None | Khmer rendering on target devices; no substitution |
| 16 Data Migration and Operational Setup | **Conditionally ready** | 9 (2 conditional, 0 deferred) | CAT, INV, STA | UBD-03, UBD-04, UBD-06, UBD-27, UBD-29, UBD-41, UBD-47, UBD-61 | Import mechanism | Opening movements, import results | None | Invalid and duplicate records; approval separation |
| 17 Payment and Currency Boundaries | **Blocked for online payment, settlement, tax, and invoicing; conditionally ready for payment safety, offline recording, and refunds** | 29 (8 conditional, 8 deferred) | ORD, DLV, PUP, RET | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-14, UBD-15, UBD-19, UBD-21, UBD-22, UBD-23, UBD-25, UBD-27, UBD-44, UBD-46, UBD-47, UBD-54, UBD-57, UBD-59 | Payment integration; financial records | Payments, refunds, rates | Payment provider (deferred) | Duplicate confirmations; refundable amount; deferred items untestable until decided |

"Ready for design" means no requirement in the module waits on an open decision that changes its behaviour; decisions listed for such modules only affect configured values. Formal business approval is still required for all modules.

### 11.2 Proposed Implementation Order

A proposed sequence, not a schedule.

| Step | Scope | Modules | Reason |
|---|---|---|---|
| 1 | Platform foundation | Module 15 (configuration, language), FR-ADM-001, FR-ADM-005, FR-STA-010 | Settings, languages, and the audit record are used by everything else |
| 2 | Authentication and authorization | Modules 01 and 02 | Every staff operation needs permissions and separation |
| 3 | Product catalog | Module 03; Module 16 catalog setup | Products and SKUs precede stock |
| 4 | Inventory management | Modules 04 and 05; Module 16 opening stock | Stock precedes selling |
| 5 | Customer commerce | Modules 06 and 07 | Needs catalog and inventory |
| 6 | Orders | Module 08 | Needs checkout and reservation |
| 7 | Fulfillment | Modules 09 and 10 | Needs orders |
| 8 | Commercial operations | Modules 11 to 14 | Needs orders and fulfillment |
| 9 | Deferred financial integrations | Module 17, deferred parts | Needs payment and currency decisions |

**Dependencies that change this order.**

- Payment-safety rules (FR-PAY-003 to FR-PAY-007, FR-PAY-014) and offline payment recording are built with checkout, orders, and fulfillment, not at step 9.
- The sensitive operation workflow (FR-STA-007) must exist before stock adjustments, refunds, and opening stock approval.
- The notification channel decision (UBD-25) gates guest order access and account recovery (FR-ACC-011). If it is late, guest access moves after step 5.
- Once a payment provider is chosen, online payment may need to move before step 7, because online-paid orders cannot be confirmed or dispatched without it.

---

## 12. Review Findings and Source Inconsistencies

### 12.1 Previous SRS Review Findings

| Finding | Verified against the sources | Treatment in this document |
|---|---|---|
| 01 Sensitive operation approval priority | Confirmed. BR-SEC-002 is Should Have; SRS-SEC-007 is Should Have and SRS-SEC-008 is Should Have. Must Have requirements depend on them: FR-STA-003, FR-INV-008, FR-INV-010, FR-MIG-006, FR-PAY-019. | FR-STA-007 keeps Should Have from its sources and is marked "Must Have recommended". The recommendation is not applied to any parent requirement and is not approved. |
| 02 Requirement quality | Reviewed for ambiguity, missing validation, compound obligations, unverifiable outcomes, and contradictions. | Items listed in Section 12.2; each functional requirement has one statement and an observable verification. |
| 03 Business acceptance traceability | 41 of 43 criteria apply to functional requirements. Not applied: BAC-34 (Support arrangements for the period after launch are in place.…); BAC-42 (A purchase can be completed on a phone, a tablet, and a desktop comput…). | Listed per requirement and in Section 10.3, ready for Task 11. BAC-34 is operational and BAC-42 is non-functional (Task 09). |
| 04 Pickup reservation visibility | Confirmed: SRS-FUL-027 to SRS-FUL-030 and SRS-INV-031 are Selected — Pending Formal Business Approval; staff alerts (SRS-ADM-011) are Proposed. | FR-PUP-009 to FR-PUP-012 and FR-INV-022 keep these maturities. Waiting time is shown; no threshold triggers any action; FR-ADM-003 alerts are Proposed. |
| 05 Diagram validation | No Mermaid diagram is added by this document. | Decision tables and step lists are used instead; nothing needed rendering. |

### 12.2 Source Inconsistencies and Requirement Quality

None of the source documents was changed. Each item is reported for review.

| No. | Type | Finding | Treatment |
|---|---|---|---|
| 1 | Gap between sources | SM-02 allows an order to be Cancelled after a failed delivery, but SRS-ORD-024 and SRS-INV-026 describe cancellation effects only before handover. | FR-RET-004 and FR-RET-005 specify cancellation after a failed delivery: the reservation stays Consumed and returned goods go through inspection (OP-06). SRS-ORD-024 should be extended. |
| 2 | Undefined trigger | SM-06 enters Uncollected when the order "has not been collected and the customer is notified", with no deadline (SEL-17, SEL-18). Without a time threshold the moment is undefined. | FR-PUP-011 proposes that the first uncollected reminder sent by staff marks the order Uncollected. Needs business confirmation. |
| 3 | Missing rule | SRS-CUS-002 does not say whether the email address of a closed account (SRS-CUS-014) may be registered again. | FR-ACC-001 refuses any address held by an account; the closed-account case needs a decision. |
| 4 | Contradiction | SRS-INV-005 rejects any operation leaving reserved above sellable, while SRS-INV-017 describes an approved reduction that does so. | FR-INV-011 reconciles them: the reduction is not applied until the affected orders are resolved. SRS-INV-017 should be reworded. |
| 5 | Ambiguity | SRS-NOT-003 ("significant changes") and SRS-SEC-016 ("important administrative actions") do not define their scope. | FR-NOT-003 lists the events; Section 6.2 lists the audited actions. Both are proposals for review. |
| 6 | Unverifiable | SRS-RPT-009 (performance summary) and SRS-ADM-009 (operational overview) have no defined content. | FR-ADM-002 proposes content; FR-ADM-008 content still needs definition. |
| 7 | Wording | SRS-ORD-024 requires the system to "record that no stock deduction is reversed", which is not an observable record. SRS-FUL-020 says payment must be "verified or recorded as the release condition requires", which is ambiguous. | FR-RET-005 states the stock outcome instead; FR-PUP-004 requires payment Paid, consistent with SRS-PAY-012. |
| 8 | Missing value | SRS-SEC-015 requires inactive staff sessions to end but no period is set. | Left to non-functional requirements (Task 09). |
| 9 | Brief and baseline differ | The Task 08 brief lists supplier information among established Release 1 receiving capabilities. Supplier records are Release 2 (SRS-SUP-006, BR-SUP-001). | Release 2 kept (FR-SUP-006); FR-SUP-003 records the source on each receipt. |
| 10 | Compound requirement | SRS-CUS-004 combines sign-in with restriction of account access; SRS-FUL-013 combines review with two outcomes. | Each is one functional requirement with explicit outcomes; no correction needed beyond review. |

### 12.3 Consolidation Status (Version 1.1)

Task 10 reviewed the findings above with SRS-001 and NFR-001. The full record is SRS-001 Section 30.

| Item | Status in Version 1.1 |
|---|---|
| 12.1 finding 01 | FR-STA-007 set to Must Have as an engineering safeguard; BR-SEC-002 business priority unchanged, amendment BA-A01 proposed |
| 12.1 finding 03 | BAC-34 is an operational launch condition and BAC-42 a non-functional condition; both have acceptance criteria in AC-001 |
| 12.1 finding 04 | Optional waiting level added to FR-PUP-009 as a proposal; no automatic action |
| 12.2 item 1 | Resolved: SRS-ORD-024 reworded; FR-RET-004 clarified |
| 12.2 item 2 | Open: Uncollected trigger, amendment BA-A04 proposed |
| 12.2 item 3 | Open: closed-account address stays reserved; decision proposed as amendment BA-A03 |
| 12.2 item 4 | Resolved: SRS-INV-017 reworded; FR-INV-024 sales hold added as a proposed control |
| 12.2 item 5 | Resolved by reference: SRS-NOT-003 cites FR-NOT-003; SRS-SEC-016 cites NFR-OBS-009 |
| 12.2 item 6 | FR-ADM-008 content proposed for review |
| 12.2 item 7 | Resolved for SRS-ORD-024; SRS-FUL-020 wording remains for review |
| 12.2 item 8 | Proposed in NFR-SEC-011 (TGT-16), pending approval |
| 12.2 items 9 and 10 | No change |
| Editorial | References to a non-existent "Section 21" in FR-ACC-013, FR-INV-011, FR-PUP-011, and FR-ADM-008 corrected to Section 12.2 |

---

## 13. Validation Performed

| Check | Result |
|---|---|
| Baseline | `HEAD` and `origin/main` are `87f3a38` |
| Functional requirement identifiers | 219 unique; each module numbered from 001 without gaps |
| Statement form | All 219 are one sentence beginning "The system shall"; 40 add a second "shall" for the refusal or limit that belongs to the same behaviour |
| Source references | Every functional requirement names at least one SRS requirement; all 317 cited exist in SRS-001 |
| Identifiers in the document | BR 170 cited, 0 undefined; RULE 322 cited, 0 undefined; UBD 41 cited, 0 undefined; SEL 28 cited, 0 undefined; STK 9 cited, 0 undefined; SM 8 cited, 0 undefined; DT 2 cited, 0 undefined; BI 0 cited, 0 undefined; EXC 0 cited, 0 undefined; VS 0 cited, 0 undefined; BAC 43 cited, 0 undefined; SOD 1 cited, 0 undefined; OBJ 0 cited, 0 undefined; SRS 337 cited, 0 undefined; FR 219 cited, 0 undefined; OP 12 cited, 0 undefined; PG 21 cited, 0 undefined; CI 9 cited, 0 undefined |
| Maturity, priority, release | Derived from sources by rule (Section 2.2); 0 requirements mix releases |
| SRS coverage | 314 of 314 functional SRS requirements have a disposition |
| Permission groups | Every authorization cites a defined group or customer access condition |
| Provider, technology, and mechanism terms | None found (payment and messaging providers, database and locking terms, endpoints) |
| Invented numbers | Only the selected 15-minute period appears (3 occurrences) |
| Structure | 14 numbered sections; 48 tables with consistent columns; links resolve; no Mermaid diagrams |

**Semantic review.** The critical points of the task brief were checked by reading: reservation at placement and not in the cart; deduction once at dispatch or collection; no double deduction on redelivery; no automatic restoration of returned or failed-delivery goods; inspection before restoration; manual delivery assignment; unique pickup code; no automatic pickup deadline or cancellation; staff review of cancellation requests; guest access only with verified contact; separation of request, approval, and execution across multiple roles; payment, currency, delivery pricing, return period, tax, and invoicing left undecided. This review was by the author alone.

**Limitations.** Automated checks confirm identifiers, references, structure, and derived fields, not meaning. No stakeholder has reviewed this document.

**Version 1.1.** The table above records the Version 1.0 checks. Version 1.1 was checked by the Task 10 cross-document validation reported in AC-001 Section 11: 220 unique functional requirement identifiers with no gaps; every SRS, NFR, UC, and AC reference resolves; priorities, releases, and maturities agree with the derivation rule except the stated overrides (FR-STA-007 engineering safeguard, FR-INV-024 proposed control).

---

## 14. Approval and Revision History

### 14.1 Approval

| Role | Name | Decision | Date |
|---|---|---|---|
| Business Owner (STK-01) | Pending | Pending | Pending |
| Requirements review | Pending | Pending | Pending |

### 14.2 Revision History

| Version | Date | Author | Summary |
|---|---|---|---|
| 1.0 | 2026-12-06 | Software Requirements Engineering | Initial version: 219 functional requirements in 17 modules, 12 critical operations, 9 concurrency outcomes; traces all 314 functional SRS requirements. No requirement is approved. |
| 1.1 | 2026-12-06 | Software Requirements Engineering | Task 10 consolidation: FR-INV-024 sales hold added as a proposed control (220 requirements); FR-STA-007 Must Have as an engineering safeguard; FR-ACC-001 neutral duplicate-registration response; clarifications to FR-STA-001, FR-INV-011, FR-INV-012, FR-ACC-013, FR-PUP-009, FR-PUP-011, FR-RET-004, FR-ADM-008; stale section references corrected; Section 12.3 added. No identifier renumbered. Nothing approved. |
