# Software Requirements Specification

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | SRS-001 |
| Document title | Software Requirements Specification |
| Project | Commercial E-commerce Platform |
| Version | 1.1 |
| Phase | Software Requirements Engineering |
| Status | Draft — Pending Requirements Review |
| Business baseline | Consolidated Phase 01 documentation (commit `3fa9a5b70ddc7aa7e7d4692797a6895fa335f205`) |
| Approval status | Pending |
| Prepared by | Software Requirements Engineering |
| Date | 2026-12-06 |
| Source documents | BA-001 Version 1.2, BA-002 Version 1.1, BA-003 Version 1.1, BA-004 Version 1.1, BA-005 Version 1.1 |
| Guidance | ISO/IEC/IEEE 29148, used as guidance for organization and requirement quality. No conformance or certification is claimed. |
| Related documents | FR-001 Version 1.1, NFR-001 Version 1.1, UC-001 Version 1.0, AC-001 Version 1.0 |
| Consolidation | Section 30 (Task 10, requirements finalization) |
| Next planned document | Combined Product and UX/UI Design (Task 11) |

**Approval.** This specification has not been reviewed or approved. Its business sources are a consolidated planning baseline that the Business Owner has not formally approved. Nothing here authorizes implementation.

### 1.1 Identifiers Used

| Prefix | Meaning | Defined in |
|---|---|---|
| SRS-[DOMAIN]-NNN | Software requirement defined in this document | This document |
| SI-NN | Software-level invariant | Section 18.4 |
| EXH-NN | Exception handling case | Section 20 |
| SA-NN | Assumption made by this specification | Section 11 |
| SR-NN | Specification risk | Section 28 |
| BR-[CAT]-NNN | Business requirement | BA-002 Section 14 |
| BAC-NN | Business acceptance criterion | BA-002 Section 29 |
| OBJ-NN | Business objective | BA-002 Section 7 |
| UBD-NN | Business decision, status held in the authoritative register | BA-002 Section 31 |
| RULE-[DOMAIN]-NNN | Business rule | BA-005 Sections 8–31 |
| SM-NN, DT-NN, BI-NN, EXC-NN, VS-NNN | State model, decision table, cross-domain invariant, exception case, validation scenario | BA-005 Sections 32–37 |
| SEL-NN, CON-NN, ASM-NN, DEC-NN, BP-NN | Project-owner selection, constraint, assumption, confirmed decision, business principle | BA-001 |
| STK-NN, SOD-NN | Stakeholder, separation-of-duties control | BA-003 |

No business identifier has been created, changed, or reused by this document.

### 1.2 Source Baseline Verification

The repository was inspected before this document was written. `main` and `origin/main` both point to commit `3fa9a5b70ddc7aa7e7d4692797a6895fa335f205`, and no commit follows it. All five business analysis documents were reviewed: their requirement, rule, decision, state-model, invariant, exception, stakeholder, constraint, and selection content was extracted and read in full, and their narrative sections were consulted where they bear on software behaviour.

| Document | ID | Version | Status | Lines |
|---|---|---|---|---|
| `BUSINESS_OVERVIEW.md` | BA-001 | 1.2 | Consolidated Planning Baseline — Pending Formal Business Approval | 1269 |
| `BUSINESS_REQUIREMENTS.md` | BA-002 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 2226 |
| `STAKEHOLDERS.md` | BA-003 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 1412 |
| `USER_PERSONAS.md` | BA-004 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 1360 |
| `BUSINESS_RULES.md` | BA-005 | 1.1 | Consolidated Planning Baseline — Pending Formal Business Approval | 3242 |

The figures reported by the previous consolidation were recounted from the documents themselves:

| Item | Reported | Found | Agrees |
|---|---|---|---|
| Business requirements | 180 | 180 | Yes |
| Business rules | 331 | 331 | Yes |
| Business decision register entries | 63 | 63 | Yes |
| Business requirement categories | 16 | 16 | Yes |
| Business rule domains | 25 | 25 | Yes |
| Business state models | 8 | 8 | Yes |
| Decision tables | 12 | 12 | Yes |
| Cross-domain invariants | 19 | 19 | Yes |
| Exception scenarios | 21 | 21 | Yes |
| Validation scenarios | 90 | 90 | Yes |

Also found: 43 business acceptance criteria, 42 project-owner selections, 16 stakeholders, and 8 business objectives.

---

## 2. Introduction

### 2.1 Overview

The platform is a single-vendor e-commerce system for an existing retail business in Cambodia. It consists of a **Customer Storefront**, used by guest and registered customers, and an **Administration Dashboard**, used by authorized business staff. Both rest on shared business services that hold the authoritative records of products, stock, orders, payments, fulfillment, and staff activity.

This document translates the consolidated business baseline into software requirements: what the software must do, the qualities it must have, and the limits within which it must work. It does not decide how any requirement is implemented.

### 2.2 How a Requirement Is Presented

Each requirement appears once, in a table row with these elements:

| Element | Meaning |
|---|---|
| ID | `SRS-[DOMAIN]-NNN`. Stable; never renumbered or reused. The domain follows the BA-002 categories where practical. |
| Requirement | A bold title, one normative statement ("The system shall …"), and the business rationale in italics. |
| Source requirements | The BA-002 requirements the statement serves. A dash means the requirement is derived or proposed by this specification, and the rationale says why. |
| Business rules | The BA-005 rules the requirement preserves. |
| Actor | The stakeholder chiefly involved, with the BA-003 identifier. "System" means the obligation holds whoever triggers it. |
| Priority, release | MoSCoW priority and target release, taken from the source requirements (Section 2.4). |
| Maturity | The authority of the requirement (Section 2.4). |
| Dependencies | Decisions from the BA-002 register and other SRS requirements it relies on. Decisions inherited through its business rules are listed after "via rules". |
| Verification | The intended verification methods (Section 27.1). |

### 2.3 Relation to the Business Baseline

The business documents remain authoritative for business intent, rules, and decisions. This specification references them instead of repeating them. Where a business rule already states a behaviour exactly, the software requirement cites it and adds only what the software must do. Source inconsistencies found while writing this document are reported in [Section 26.7](#267-findings) and have not been corrected in the source documents.

### 2.4 Maturity, Priority, and Release

**Maturity** states how firmly a requirement is established. It is kept separate from priority.

| Maturity | Meaning | Condition applied |
|---|---|---|
| Established Baseline | Rests on a confirmed business requirement. | At least one source requirement is Confirmed. |
| Selected — Pending Formal Business Approval | Rests on a project-owner selection (SEL-NN) that awaits the Business Owner's formal approval. | A source requirement or rule is Selected, or the rationale cites the selection. |
| Derived | Follows necessarily from confirmed or selected requirements and rules, usually from a Derived business rule. | Stated in the rationale. |
| Proposed | Recommended by the business analysis or by this specification, not yet confirmed. | Not promoted beyond its source. |
| Conditional | The obligation is known, but its content depends on an open decision. | At least one dependency is not selected. |
| Deferred | Cannot be specified until a deferred decision is made. | At least one dependency is a Deferred decision. |

**Priority** uses MoSCoW. Every SRS requirement carries a priority held by at least one of its source requirements. Where this specification recommends a different priority, the requirement keeps its source priority and the recommendation is listed in [Section 24.5](#245-recommended-changes-for-review). **Release** is likewise taken from the source requirements. No business priority or release has been changed.

### 2.5 What This Document Does Not Contain

Detailed functional requirements, use cases, measurable non-functional targets, acceptance criteria, architecture, database design, interface contracts, and screen designs belong to later documents. No payment provider, payment instrument, currency policy, delivery provider, or notification channel is selected here.

---

## 3. Purpose and Objectives

### 3.1 Purpose

This specification gives engineering, design, and quality assurance teams one agreed statement of what the software must do, traceable to the business need behind each requirement, so that later documents can refine it without reopening business intent.

### 3.2 Objectives

| No. | Objective | Where addressed |
|---|---|---|
| 1 | Translate business needs into software requirements | Sections 14–23 |
| 2 | Define the system boundaries | Sections 7, 8 |
| 3 | Identify actors and external systems | Sections 8, 9 |
| 4 | Describe major software capabilities | Section 13 |
| 5 | Define high-level functional requirements | Section 14 |
| 6 | Establish high-level non-functional requirements | Section 15 |
| 7 | Identify external interface requirements | Section 16 |
| 8 | Describe information requirements | Section 17 |
| 9 | Preserve business rules and invariants | Sections 14, 18 |
| 10 | Identify dependencies and constraints | Sections 11, 12, 24 |
| 11 | Document failure and exception behaviour | Section 20 |
| 12 | Establish traceability | Section 26 |
| 13 | Identify unresolved requirements | Section 25 |
| 14 | Define release boundaries | Section 24 |
| 15 | Establish verification and validation approaches | Section 27 |
| 16 | Prepare for subsequent requirements documents | Section 29 |

### 3.3 Intended Readers

The Business Owner (STK-01) and project owner (STK-16), for confirming that the software reflects the business; the software development team (STK-13), for design and implementation; quality assurance, for test planning; and platform operations (STK-14), for operating requirements.

---

## 4. References

| Reference | Title | Version | Use in this document |
|---|---|---|---|
| BA-001 | Business Overview (`docs/01-business-analysis/BUSINESS_OVERVIEW.md`) | 1.2 | Context, constraints, selections, proposed technical direction |
| BA-002 | Business Requirements (`docs/01-business-analysis/BUSINESS_REQUIREMENTS.md`) | 1.1 | Source requirements, objectives, acceptance criteria, decision register |
| BA-003 | Stakeholder Analysis (`docs/01-business-analysis/STAKEHOLDERS.md`) | 1.1 | Actors, responsibilities, separation of duties |
| BA-004 | User Personas (`docs/01-business-analysis/USER_PERSONAS.md`) | 1.1 | User needs and hypotheses (not validated by research) |
| BA-005 | Business Rules (`docs/01-business-analysis/BUSINESS_RULES.md`) | 1.1 | Rules, state models, invariants, exceptions, scenarios |
| ISO/IEC/IEEE 29148 | Systems and software engineering — Life cycle processes — Requirements engineering | — | Guidance only |
| WCAG 2.2 | Web Content Accessibility Guidelines | 2.2 | Level AA as the selected design and testing target (SEL-36) |

---

## 5. Definitions and Terminology

The BA-005 glossary (Section 41) applies. The terms below are those this document relies on most.

| Term | Definition |
|---|---|
| Shall | Marks a mandatory software obligation. Each requirement has one. |
| The system | The platform as a whole: Customer Storefront, Administration Dashboard, and the business services behind them. |
| Online allocation | The units of a SKU set aside for sale through the platform. The only stock the platform maintains (SEL-04). |
| Physical retail allocation | Units set aside for over-the-counter sale, recorded in the store's own paper or manual records. Not maintained by the platform. |
| Sellable online stock | Online units fit for sale, including those reserved for orders. |
| Reserved online stock | Sellable online units committed to placed orders not yet handed over, cancelled, or expired. |
| Available online stock | Sellable online stock less reserved online stock. Always derived. |
| Allocation transfer | A recorded movement of units between the physical retail allocation and the online allocation. |
| Handover | Delivery dispatch or confirmed pickup collection; the event at which stock is deducted (SEL-09). |
| Dispatch | The goods of a delivery order leave the business with the delivery party. |
| Delivery party | A member of the business's own delivery staff or a third-party delivery provider. |
| Pickup code | The unique code that shows entitlement to collect one pickup order. Not a credential. |
| Guest verification | Giving the order reference and showing control of a contact detail recorded on the order through a secure mechanism (SEL-29). |
| Sensitive operation | An operation affecting prices, stock, money, or access that needs explicit authorization; carried out as request, approval, and execution by different people (SEL-10). |
| Authorized staff | A staff member whose role grants the operation in question. Role assignments are not decided (UBD-27). |
| Payment-dependent | A requirement whose content depends on a deferred payment or currency decision (SEL-42). |
| Milestone | A proposed internal grouping of Release 1 work (Section 24.3). Not a commercial release and not a schedule. |

---

## 6. Product Perspective

The platform is a new system for an established retailer that today keeps its stock in paper or manual records (SEL-03). It adds an online sales channel without replacing the store's own operations:

- **Two applications, one source of truth.** The Customer Storefront and the Administration Dashboard are separate applications over shared business services, which apply every business rule (BP-01).
- **A separate online allocation.** The platform maintains only the stock set aside for online sale. The store continues to sell over the counter from its own allocation and records those sales outside the platform. Units cross between the two only by a recorded allocation transfer (SEL-04, CON-17).
- **No point of sale.** In the physical store the platform supports online orders and pickup only (CON-15).
- **External services.** Online payment, external notifications, and contact verification rely on external providers that have not been selected. Delivery may be performed by third-party providers without a system integration in Release 1.
- **Human steps remain human.** Counting stock, packing, handing goods over, delivering, and approving policies are done by people. The software records and controls these steps; it does not perform them.

---

## 7. System Scope

### 7.1 In Scope

| Capability | Section |
|---|---|
| Product discovery: categories, search, filtering, sorting, product details, variants, availability | 14.1 |
| Product and catalog management, SKUs, images, publication, bilingual content | 14.2 |
| Customer accounts, guest purchasing, secure guest order access, published policies | 14.3 |
| Cart and checkout, including persistence, validation, fulfillment choice, estimates, and duplicate prevention | 14.4 |
| Inventory: online allocation, transfers, movements, adjustments, reconciliation, reservations, deduction | 14.5 |
| Order management and order lifecycle | 14.6 |
| Home delivery with manual assignment and staff confirmation | 14.7 |
| Store pickup with unique pickup code verification | 14.8 |
| Cancellation requests and basic returns with inspection | 14.9 |
| Payment records, verification, offline payment recording, refunds, reconciliation support | 14.10 |
| USD pricing, KHR conversion, currency integrity | 14.11 |
| Basic goods receiving without purchase orders | 14.12 |
| Administration Dashboard | 14.13 |
| Staff authorization, separation of duties, audit | 19, 23 |
| Customer support through a contact form and configured channels | 14.15 |
| Customer notifications, in-app and external | 14.16 |
| Operational reporting | 23 |
| Khmer and English localization; WCAG 2.2 AA as target | 21 |
| Catalog and opening-stock migration | 22 |

### 7.2 Out of Scope

| Excluded capability | Basis |
|---|---|
| Marketplace functions and third-party sellers | CON-01 |
| Point-of-sale functions and recording of over-the-counter sales | CON-15, SEL-04 |
| More than one inventory location in Release 1 | CON-11; BR-INV-015 is Release 3, Won't Have |
| International sale and markets outside Cambodia in Release 1 | CON-03 |
| Native mobile applications in Release 1 | ASM-05; BA-001 Section 17 |
| AI product recommendations | BR-CAT-010, Release 3, Won't Have |
| Loyalty programme | BR-CUS-013, Release 3, Won't Have |
| Promotions and discounts in Release 1 | BR-SAL-012, Release 2 |
| Live chat | SEL-31 |
| Automatic route optimization, real-time vehicle tracking, and a delivery-party application | Not in the baseline; no source requirement |
| Delivery proof by one-time code, signature, or photograph as a mandatory step | Not in the baseline; SEL-15 selects staff confirmation |
| Automatic translation of content | BR-LOC-004 |
| Automatic cancellation of uncollected pickup orders | SEL-17, SEL-18 |
| A supplier portal | BA-003 (STK-08) |

### 7.3 Conditional Scope

These capabilities are in scope, but what the software must do depends on open decisions. Their requirements are marked Conditional or Deferred.

| Capability | Requirements | Open decisions |
|---|---|---|
| Product and Catalog Management | SRS-CAT-018 | UBD-41, UBD-50 |
| Customer Accounts | SRS-CUS-003, SRS-CUS-005, SRS-CUS-013 | UBD-25, UBD-58 |
| Shopping Cart and Checkout | SRS-SAL-008, SRS-SAL-014, SRS-SAL-016, SRS-SAL-020, SRS-SAL-025 | UBD-11, UBD-14, UBD-29, UBD-32, UBD-58 |
| Inventory Management | SRS-INV-008, SRS-INV-027, SRS-INV-032, SRS-INV-034 | UBD-11, UBD-15, UBD-56, UBD-61 |
| Order Management | SRS-ORD-009, SRS-ORD-015 | UBD-11, UBD-56 |
| Home Delivery | SRS-FUL-006, SRS-FUL-011, SRS-FUL-014, SRS-FUL-016 | UBD-12, UBD-19 |
| Store Pickup | SRS-FUL-018, SRS-FUL-025 | UBD-11, UBD-32, UBD-33, UBD-47 |
| Cancellation and Returns | SRS-ORD-025, SRS-RET-003, SRS-RET-004 | UBD-20, UBD-21, UBD-27 |
| Payment Capability and Refunds | SRS-RET-014, SRS-RET-015, SRS-PAY-002, SRS-PAY-005, SRS-PAY-006, SRS-PAY-010, SRS-PAY-011, SRS-PAY-013 to SRS-PAY-015, SRS-PAY-017, SRS-PAY-019, SRS-PAY-020, SRS-PAY-022 | UBD-10, UBD-11, UBD-14, UBD-15, UBD-19, UBD-21, UBD-22, UBD-23, UBD-46, UBD-47, UBD-57 |
| Currency Management | SRS-CUR-006, SRS-CUR-008, SRS-CUR-009, SRS-CUR-013 | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-54 |
| Notifications | SRS-NOT-008, SRS-NOT-012 | UBD-25 |
| Staff Authorization and Governance | SRS-SEC-005, SRS-SEC-006, SRS-SEC-013 | UBD-27, UBD-43, UBD-46 |
| Localization | SRS-LOC-010 | UBD-09, UBD-54 |
| Data Migration and Transition | SRS-MIG-006, SRS-MIG-010, SRS-MIG-011 | UBD-04, UBD-29, UBD-61 |
| Reporting | SRS-RPT-010 | UBD-23, UBD-46 |
| Audit | SRS-SEC-022 | UBD-29 |
| Performance | SRS-NFR-011 | UBD-34 |
| Availability | SRS-NFR-017 | UBD-34, UBD-48 |
| Scalability | SRS-NFR-018 | UBD-34 |
| Backup and Recovery | SRS-NFR-028, SRS-NFR-029 | UBD-48 |
| External Interfaces | SRS-INT-001 to SRS-INT-003 | UBD-10, UBD-11, UBD-25 |
| Information Integrity | SRS-DAT-005, SRS-DAT-006 | UBD-29 |

### 7.4 Future Scope

| Business requirement | Release | Priority | SRS requirement |
|---|---|---|---|
| BR-CAT-010 AI-Powered Product Recommendations | R3 | Won't Have | None yet |
| BR-INV-015 Multiple Inventory Locations | R3 | Won't Have | None yet |
| BR-CUS-011 Wishlist | R2 | Could Have | SRS-CUS-016 |
| BR-CUS-012 Product Ratings and Reviews | R2 | Could Have | SRS-CUS-015 |
| BR-CUS-013 Customer Loyalty Programme | R3 | Won't Have | None yet |
| BR-SAL-012 Promotions and Discounts | R2 | Should Have | SRS-SAL-026 |
| BR-FUL-014 Third-Party Delivery Provider Integration | R2 | Could Have | SRS-INT-006 |
| BR-SUP-001 Supplier Information Management | R2 | Should Have | SRS-SUP-006 |
| BR-SUP-004 Supplier Product Relationships | R2 | Could Have | None yet |
| BR-SUP-005 Purchase Cost Records | R2 | Should Have | None yet |
| BR-SUP-006 Procurement History | R2 | Should Have | None yet |
| BR-SUP-007 Purchase Order Management | R2 | Should Have | None yet |
| BR-RPT-010 Advanced Business Reporting and Analytics | R2 | Could Have | None yet |

Later-release items are not designed for in Release 1 except where a requirement says so (SRS-NFR-019).

### 7.5 External Responsibilities

| Activity | Performed by | What the software does |
|---|---|---|
| Physical counting of opening stock and reconciliation counts | Inventory staff | Records counts and differences (SRS-MIG-004, SRS-MIG-005, SRS-INV-018) |
| Keeping the physical retail allocation and recording store sales | Store staff, in the store's own records | Nothing; records allocation transfers only (SRS-INV-002, SRS-INV-006) |
| Keeping online stock physically identifiable | Store and inventory staff | Nothing; how this is done is undecided (UBD-61) |
| Picking, packing, and setting goods aside | Order and store staff | Records preparation and packing (SRS-FUL-003, SRS-FUL-004, SRS-FUL-019) |
| Physical delivery and collection of cash | Delivery party | Records assignment, outcome, and cash as reported (SRS-FUL-005, SRS-FUL-016, SRS-PAY-013) |
| Handing goods to the collector at pickup | Store staff | Verifies the pickup code and records collection (SRS-FUL-022, SRS-FUL-026) |
| Inspecting returned goods | Inventory staff | Records condition and classification (SRS-RET-006) |
| Writing and translating content | Authorized catalog administrator | Holds and publishes content in both languages (SRS-LOC-008) |
| Approving business policies, launch, and role assignments | Business Owner, on the project owner's proposal | Applies the configured outcome (SRS-NFR-020, SRS-SEC-005) |
| Paying refunds and settling with providers | Accountant and payment provider | Records outcomes; mechanism deferred (SRS-RET-015, SRS-PAY-020) |
| Training staff and transition of working practices | The business | Provides staff guidance (SRS-NFR-024) |

---

## 8. System Context

### 8.1 Context Diagram

The diagram is conceptual. It shows the system boundary and the external parties that exchange information with it. It is not an architecture diagram.

```mermaid
flowchart LR
    CUST["Customers<br/>guest and registered (STK-09)"]
    STAFF["Business staff<br/>STK-01 to STK-06, STK-10"]
    OPS["Platform operations<br/>(STK-14)"]
    subgraph SYS["E-commerce platform (system boundary)"]
        SF["Customer Storefront"]
        AD["Administration Dashboard"]
        BS["Shared business services<br/>and records"]
        SF --- BS
        AD --- BS
    end
    PAYP["Payment provider<br/>(not selected, STK-11)"]
    NOTP["Notification providers<br/>(not selected)"]
    MEDIA["Media storage"]
    DLVP["Delivery parties<br/>own staff and providers (STK-07, STK-12)"]
    SUPP["Suppliers (STK-08)"]
    STORE["Store paper records<br/>(outside the platform)"]
    CUST -->|"browse, order, track, request"| SF
    STAFF -->|"operate, approve, review"| AD
    OPS -.->|"operate and monitor"| SYS
    BS <-->|"payment initiation and verification<br/>(deferred)"| PAYP
    BS -->|"external notifications"| NOTP
    NOTP -.->|"messages"| CUST
    BS <-->|"images"| MEDIA
    DLVP -.->|"outcomes reported to staff"| STAFF
    SUPP -.->|"goods and documents"| STAFF
    STORE -.->|"allocation transfers recorded by staff"| STAFF
```

Dotted lines are interactions that pass through people rather than through a system interface. Delivery parties and suppliers have no platform account or application in Release 1.

### 8.2 External Interactions

| External party | Interaction | Interface type | Status |
|---|---|---|---|
| Customers (STK-09) | Use the Customer Storefront | User interface | In scope |
| Business staff | Use the Administration Dashboard | User interface | In scope |
| Payment provider (STK-11) | Payment initiation, verification, refunds, settlement data | Software interface | Mandatory for online payment; provider not selected (UBD-11) |
| Notification providers | External customer messages | Software interface | Mandatory for external notifications; channels not selected (UBD-25) |
| Contact verification | Proof of control of a contact detail | Software interface | Mechanism not finalized (SEL-29, UBD-25) |
| Media storage | Product images | Software interface | Required; technology proposed only |
| Delivery parties (STK-07, STK-12) | Assignment and outcome, recorded by staff | Human, Release 1; optional software interface, Release 2 | UBD-12 |
| Suppliers (STK-08) | Goods and documents received by staff | Human | No interface |
| Store records | Allocation transfers recorded by staff | Human | No interface (SEL-03) |
| Legal and regulatory authorities (STK-15) | Obligations not identified | None | UBD-29 |

---

## 9. User Classes and System Actors

### 9.1 Actors

| Actor | ID | Classification | Software use | Account |
|---|---|---|---|---|
| Customer — guest | STK-09 | Business stakeholder; direct software user | Customer Storefront | None; orders reached by guest verification |
| Customer — registered | STK-09 | Business stakeholder; direct software user | Customer Storefront | Email and password (SEL-30) |
| Business Owner | STK-01 | Business stakeholder; direct software user | Dashboard: oversight, approvals, audit review | Staff account (proposed) |
| Administrator (platform administrator) | STK-02 | Business stakeholder; direct software user | Dashboard: catalog, settings, staff accounts | Staff account |
| Authorized catalog administrator | Authority held within STK-02 responsibilities; holder not decided (UBD-50) | Direct software user | Dashboard: Khmer and English content | Staff account |
| Inventory Manager | STK-03 | Business stakeholder; direct software user | Dashboard: stock, receiving, transfers, adjustments, inspection | Staff account |
| Order Manager | STK-04 | Business stakeholder; direct software user | Dashboard: orders, fulfillment, cancellations | Staff account |
| Accountant | STK-05 | Business stakeholder; direct software user | Dashboard: payments, refunds, reconciliation | Staff account (proposed); employee or adviser not known |
| Customer Support Representative | STK-06 | Business stakeholder; direct software user | Dashboard: inquiries, customer and order lookup | Staff account |
| Store Staff | STK-10 | Business stakeholder; possibly a direct software user | Dashboard: pickup handover, payment at pickup | Depends on UBD-47 |
| Delivery Personnel | STK-07 | Operational participant | None in Release 1; outcomes recorded by staff | None assumed |
| Supplier | STK-08 | External organization | None | None |
| Third-party delivery provider | STK-12 | External organization; possible external system in Release 2 | None in Release 1 | None |
| Payment provider (future selection) | STK-11 | External system and organization | Software interface | Not applicable |
| Notification providers (future selection) | No stakeholder identifier | External system | Software interface | Not applicable |
| Platform operations | STK-14 | Operational participant; technical stakeholder | Operates and monitors the system | Operational access, outside business roles |
| Software development team | STK-13 | Technical stakeholder | Builds the system | Not for business operation |
| Project owner | STK-16 | Business stakeholder | Proposes decisions (SEL-01) | None assumed |
| Legal and regulatory authorities | STK-15 | External organization | None | None |

### 9.2 Roles and People

A role is a set of permitted operations; a person is a staff account. One person may hold several roles (SEL-02). Holding several roles never lets a person approve their own request or execute what they approved (SRS-SEC-008). Who holds which role is undecided (UBD-27, UBD-43), so the software provides configurable roles rather than a fixed assignment (SRS-SEC-005). Not every stakeholder needs an account: delivery personnel, suppliers, and regulators have none.

---

## 10. Operating Environment

### 10.1 Environment Considerations

| Consideration | Requirement | Value not yet set |
|---|---|---|
| Web browsers | Customer Storefront and Administration Dashboard are web applications used in current mainstream browsers. | Supported browsers and versions |
| Devices | Storefront designed for phones first and working on tablets and desktops (SRS-NFR-025); dashboard responsive to staff devices (SRS-ADM-010). | Staff devices (UBD-52); device specifications |
| Network | Customers and staff may have unreliable mobile connections; interrupted operations must be resolvable (SRS-NFR-015, SRS-SAL-006). Recovery from network loss is to be investigated (RG-08). | Network assumptions |
| Khmer Unicode | Khmer text must display and be searchable (SRS-LOC-009, SRS-CAT-002). | Fonts and rendering approach |
| Secure communication | All communication encrypted (SRS-NFR-006). | Protocol choices |
| Production hosting | Hosted so that availability, backup, and recovery objectives can be met (SRS-NFR-017, SRS-NFR-028). | Hosting design and sizing |
| Administrative access | Protected more strongly than customer access (SRS-NFR-007). | Mechanism |

### 10.2 Proposed Technical Direction

BA-001 Section 18 records a preliminary technical direction with the status **"Proposed — not a finalized architecture decision"**. No later document approves it. It is repeated here as context only and does not constrain the requirements in this document.

| Area | Proposed in BA-001 | Status |
|---|---|---|
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA / Hibernate | Proposed |
| Frontend | Next.js, React, TypeScript | Proposed |
| Data | PostgreSQL; Redis for caching; Flyway for schema changes | Proposed |
| Files | S3-compatible object storage | Proposed |
| Delivery and hosting | Docker, AWS, GitHub Actions | Proposed |
| Testing | JUnit, Mockito, Testcontainers, Playwright | Proposed |
| Interface documentation | OpenAPI / Swagger | Proposed |
| Architectural approach | Modular monolith | Proposed |

The choices will be confirmed, changed, or rejected in architecture work. The payment provider (UBD-11) may affect them.

### 10.3 Constraints That Hold Whatever the Technology

- Business rules are enforced by the server, never by the client (SRS-NFR-004).
- Stock reservation must be correct under concurrent orders (SRS-INV-023).
- Monetary arithmetic must be exact (SRS-CUR-011).
- Records of orders, payments, refunds, and stock movements are never altered (SRS-DAT-002).

---

## 11. Assumptions and Dependencies

### 11.1 Assumptions Made by This Specification

| ID | Assumption | If it proves false |
|---|---|---|
| SA-01 | The consolidated Phase 01 baseline will be formally approved without changes that reverse a selection. | Requirements citing the reversed selection must be revised. |
| SA-02 | A payment provider can be engaged that supports verified online payments in Cambodia (BA-001 ASM-04). | Online payment requirements and the 15-minute reservation period must be revisited. |
| SA-03 | The single inventory location supplies both delivery and pickup (BA-001 ASM-11). | Pickup preparation and location requirements change (UBD-32). |
| SA-04 | Customers use web browsers on phones and computers (BA-001 ASM-05). | Native applications may be needed earlier. |
| SA-05 | Delivery parties report outcomes to staff, who record them; no delivery-party system access is needed in Release 1. | A delivery-party interface would need to be specified (UBD-12). |
| SA-06 | The business can supply Khmer and English content for each product (BA-001 ASM-12). | Products cannot be published (SRS-CAT-018). |
| SA-07 | Persona needs in BA-004 are hypotheses; no customer research has been carried out (UBD-53). | Usability requirements may change after research. |

### 11.2 Dependencies

- **Business decisions.** The open decisions in the BA-002 register and their effect on this document are set out in [Section 25](#25-deferred-and-unresolved-requirements).
- **Formal approval.** Every Selected requirement depends on the Business Owner's formal approval of the corresponding selection.
- **External providers.** Payment, notification, and contact verification requirements depend on providers not yet selected.
- **Later documents.** Measurable targets depend on the non-functional requirements document; acceptance of each requirement depends on the acceptance criteria document.

---

## 12. Business Constraints

| Constraint | Status in BA-001 | Effect on the software |
|---|---|---|
| CON-01 Single vendor | Confirmed | No seller accounts, commissions, or marketplace functions. |
| CON-02 Physical products | Confirmed | Every sellable item is stock-tracked by SKU. |
| CON-03 Cambodia | Confirmed | Local address, phone, language, and currency forms. |
| CON-04 USD and KHR | Confirmed | Two currencies only (SRS-CUR-004). |
| CON-05 Payment methods by fulfillment method | Confirmed | Payment eligibility by fulfillment method (SRS-SAL-016, SRS-PAY-001). |
| CON-06 Delivery and pickup | Confirmed | Both fulfillment lifecycles (Sections 14.7, 14.8). |
| CON-07 Staged SDLC | Confirmed | This document must be reviewed before the next phase. |
| CON-08 Essential operations not postponed | Confirmed | Financial integrity, security, and order consistency are not deferred to later milestones (Section 24.4). |
| CON-09 Cambodian law | Obligations not identified | Legal requirements are open (UBD-29). |
| CON-10 Budget, timeline, team | TBD | No schedule or cost is given. |
| CON-11 Single inventory location | Confirmed | SRS-INV-001. |
| CON-12 Khmer and English storefront | Confirmed | Section 21. |
| CON-13 USD prices, KHR converted | Confirmed | SRS-CUR-001, SRS-CUR-005. |
| CON-14 Guest and registered checkout | Confirmed | SRS-SAL-010. |
| CON-15 No point of sale | Confirmed | SRS-INV-002, SRS-INT-007. |
| CON-16 Launch capabilities DEC-18 to DEC-25 | Confirmed | Included in Release 1. |
| CON-17 Separate online allocation | Selected (SEL-04) | SRS-INV-002, SRS-INV-006. |
| CON-18 Phnom Penh delivery at launch | Selected (SEL-12) | SRS-SAL-013, SRS-FUL-002. |
| CON-19 Policies published before launch | Selected (SEL-40) | SRS-CUS-020. |
| CON-20 Launch approved by the Business Owner | Selected (SEL-41) | Outside the software (Section 26.3, BR-MIG-009). |
| CON-21 Launch blocked until payment, financial, and regulatory policies are resolved | Selected (SEL-38, SEL-42) | Section 29.3. |

---

## 13. Software Capability Overview

| Capability | Section | Requirements | Main actors |
|---|---|---|---|
| Customer Storefront: Product Discovery | [14.1](#141-customer-storefront-product-discovery) | 11 | Customer (STK-09) |
| Product and Catalog Management | [14.2](#142-product-and-catalog-management) | 13 | Administrator (STK-02), Catalog administrator (STK-02; UBD-50) |
| Customer Accounts | [14.3](#143-customer-accounts) | 16 | Customer (STK-09), Guest customer (STK-09), Administrator (STK-02) |
| Shopping Cart and Checkout | [14.4](#144-shopping-cart-and-checkout) | 26 | Customer (STK-09), System |
| Inventory Management | [14.5](#145-inventory-management) | 34 | System, Inventory Manager (STK-03), Order Manager (STK-04) |
| Order Management | [14.6](#146-order-management) | 19 | System, Order Manager (STK-04), Customer (STK-09) |
| Home Delivery | [14.7](#147-home-delivery) | 16 | Order Manager (STK-04), Administrator (STK-02), System |
| Store Pickup | [14.8](#148-store-pickup) | 15 | Order Manager (STK-04), System, Store Staff (STK-10; UBD-47) |
| Cancellation and Returns | [14.9](#149-cancellation-and-returns) | 15 | System, Customer (STK-09), Authorized staff (roles per UBD-27) |
| Payment Capability and Refunds | [14.10](#1410-payment-capability-and-refunds) | 29 | System, Accountant (STK-05), Customer (STK-09) |
| Currency Management | [14.11](#1411-currency-management) | 14 | System, Accountant (STK-05), Administrator (STK-02) |
| Supplier and Goods Receiving | [14.12](#1412-supplier-and-goods-receiving) | 6 | Inventory Manager (STK-03), System |
| Administration Dashboard | [14.13](#1413-administration-dashboard) | 11 | Authorized staff (roles per UBD-27), Order Manager (STK-04), Catalog administrator (STK-02; UBD-50) |
| Customer Support | [14.15](#1415-customer-support) | 3 | Customer (STK-09), Administrator (STK-02), Customer Support Representative (STK-06) |
| Notifications | [14.16](#1416-notifications) | 14 | System, Registered customer (STK-09), Authorized staff (roles per UBD-27) |
| Staff Authorization and Governance | [19.2](#192-requirements) | 15 | System, Administrator (STK-02), Business Owner (STK-01) |
| Localization | [21.1](#211-localization) | 13 | Customer (STK-09), Authorized staff (roles per UBD-27), System |
| Data Migration and Transition | [22.2](#222-requirements) | 11 | Catalog administrator (STK-02; UBD-50), Inventory Manager (STK-03), Business Owner (STK-01) |
| Reporting | [23.1](#231-reporting) | 12 | Business Owner (STK-01), Order Manager (STK-04), Accountant (STK-05) |
| Audit | [23.2](#232-audit) | 7 | System, Authorized staff (roles per UBD-27), Platform operations (STK-14) |
| Security | [15.1](#151-security) | 10 | System, Platform operations (STK-14) |
| Performance | [15.2](#152-performance) | 2 | System |
| Reliability | [15.3](#153-reliability) | 4 | System |
| Availability | [15.4](#154-availability) | 1 | Platform operations (STK-14) |
| Scalability | [15.5](#155-scalability) | 2 | System |
| Maintainability | [15.6](#156-maintainability) | 5 | System, Administrator (STK-02), Platform operations (STK-14) |
| Usability | [15.7](#157-usability) | 3 | Customer (STK-09) |
| Backup and Recovery | [15.10](#1510-backup-and-recovery) | 3 | Platform operations (STK-14) |
| Observability | [15.11](#1511-observability) | 3 | Platform operations (STK-14), System |
| External Interfaces | [16.2](#162-software-interfaces) | 7 | System |
| Information Integrity | [17.2](#172-information-integrity-requirements) | 7 | System, Platform operations (STK-14), Customer Support Representative (STK-06) |
| Accessibility | [21.2](#212-accessibility) | 9 | Customer (STK-09), Authorized staff (roles per UBD-27), Catalog administrator (STK-02; UBD-50) |
| **Total** | | **356** | |

Cross-cutting requirements (security, reliability, information integrity, interfaces) are in Sections 15–17 and apply to every capability.

---

## 14. High-Level Functional Requirements

Requirements are grouped by business capability. Each table follows the format of [Section 2.2](#22-how-a-requirement-is-presented). Requirements that recur across capabilities appear once, in the section named in the capability overview. Throughout, "authorized staff" means staff whose role grants the operation (Section 19).

### 14.1 Customer Storefront: Product Discovery

The storefront lets customers find products and decide what to buy. Page layouts and components are left to design. Wishlist and product reviews are Release 2 (BR-CUS-011, BR-CUS-012; UBD-38).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-CAT-001 | **Category browsing.** The system shall let customers browse published products by category. *Rationale: Customers navigate a multi-category range (SEL-21).* | BR-CAT-002, BR-SAL-001 | RULE-CAT-002 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-31 | FT |
| SRS-CAT-002 | **Product search.** The system shall let customers search published products by text entered in Khmer or English, whichever language the storefront is showing. *Rationale: Customers may search in either language (BA-004 Section 20); matching behaviour is left to detailed requirements.* | BR-CAT-009 | RULE-LOC-001 | Customer (STK-09) | Should Have, R1 | Established Baseline | UBD-41 | FT |
| SRS-CAT-003 | **Product filtering.** The system shall let customers narrow product listings by category and by the product characteristics the business maintains. *Rationale: Customers must be able to narrow results.* | BR-CAT-009 | RULE-SKU-005 | Customer (STK-09) | Should Have, R1 | Established Baseline | UBD-31 | FT |
| SRS-CAT-004 | **Product sorting.** The system shall let customers change the order in which product listings are presented. *Rationale: Proposed decomposition of narrowing results; the sort options are left to detailed requirements.* | BR-CAT-009 | — | Customer (STK-09) | Should Have, R1 | Proposed | — | FT |
| SRS-CAT-005 | **Product details.** The system shall present, for each published product, its customer-facing information, its images, its variants, and the price and availability of each variant. *Rationale: Customers decide from complete product information.* | BR-CAT-001, BR-CAT-005, BR-CAT-006, BR-CAT-008 | RULE-CAT-006, RULE-CAT-007, RULE-CAT-011 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-41; via rules: UBD-50 | FT |
| SRS-CAT-006 | **Variant selection.** The system shall require a customer to choose a variant before a product with variants can be added to a cart, and shall present the price and availability of the chosen variant. *Rationale: Each variant is priced and stocked separately.* | BR-CAT-003 | RULE-SKU-007, RULE-SKU-008, RULE-CART-003 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-CAT-007 | **Availability from online stock.** The system shall derive the availability shown to customers only from the available online stock of each SKU. *Rationale: Availability rests on the business's own stock record.* | BR-CAT-005, BR-INV-003 | RULE-CAT-011, RULE-INV-003 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-CAT-008 | **Out-of-stock indicator.** The system shall keep a published product whose SKUs have no available online stock visible to customers with an out-of-stock indicator. *Rationale: Selected visibility policy (SEL-23).* | BR-CAT-011 | RULE-CAT-012 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-CAT-009 | **Purchase eligibility.** The system shall prevent a SKU from being added to a cart or ordered unless it is published, active, priced in USD, and has available online stock. *Rationale: Unavailable products must not be purchasable.* | BR-CAT-005, BR-CAT-011, BR-SAL-006 | RULE-CAT-004, RULE-CAT-012, RULE-CART-002, RULE-PRI-003 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-CUS-015 | **Verified-purchase reviews.** The system shall accept a product rating or review only from an authenticated registered customer who has a delivered or collected order containing that product. *Rationale: Selected review policy (SEL-22); release placement is Release 2.* | BR-CUS-012 | RULE-CUS-011 | Customer (STK-09) | Could Have, R2 | Selected — Pending Formal Business Approval | UBD-38, UBD-62 | FT |
| SRS-CUS-016 | **Wishlist.** The system shall let a registered customer save products to a wishlist and return to them later. *Rationale: Release 2 consideration (UBD-38).* | BR-CUS-011 | — | Customer (STK-09) | Could Have, R2 | Proposed | UBD-38 | FT |

### 14.2 Product and Catalog Management

Categories are configurable and none is assumed (SEL-21). Product attribute structures are left to detailed requirements and database design.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-CAT-010 | **Single product record.** The system shall hold one authoritative record for each product, used by both the Customer Storefront and the Administration Dashboard. *Rationale: Conflicting product records cause wrong prices and descriptions.* | BR-CAT-001 | RULE-CAT-001 | Administrator (STK-02) | Must Have, R1 | Established Baseline | — | IN, FT |
| SRS-CAT-011 | **Category maintenance.** The system shall let authorized staff create, rename, and retire product categories without a fixed category list. *Rationale: Categories are configurable and decided later (SEL-21).* | BR-CAT-002, BR-ADM-002 | RULE-CAT-002 | Administrator (STK-02) | Must Have, R1 | Established Baseline | UBD-31 | FT |
| SRS-CAT-012 | **Category before publication.** The system shall prevent publication of a product that is not assigned to at least one category. *Rationale: Every published product must be reachable by browsing.* | BR-CAT-002 | RULE-CAT-002 | Administrator (STK-02) | Must Have, R1 | Derived | UBD-31 | FT |
| SRS-CAT-013 | **SKU for every sellable item.** The system shall represent every sellable product or variant as a SKU that belongs to exactly one product, and a product without variants as a single SKU. *Rationale: Stock, price, and order lines attach to a SKU (SEL-06).* | BR-CAT-003, BR-CAT-004 | RULE-SKU-001, RULE-SKU-003, RULE-SKU-004, RULE-SKU-006 | Administrator (STK-02) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-06 | FT, IN |
| SRS-CAT-014 | **SKU uniqueness.** The system shall reject a SKU identifier that is already assigned to another item, including an archived item. *Rationale: SKUs are unique and not reused.* | BR-CAT-004 | RULE-SKU-002, RULE-SKU-009, RULE-DAT-001 | Administrator (STK-02) | Must Have, R1 | Established Baseline | UBD-06 | FT, DI |
| SRS-CAT-015 | **Unique variant combinations.** The system shall reject a variant whose distinguishing characteristics duplicate those of another variant of the same product. *Rationale: Variants must be distinguishable.* | BR-CAT-003 | RULE-SKU-005 | Administrator (STK-02) | Must Have, R1 | Derived | UBD-31 | FT |
| SRS-CAT-016 | **Product images.** The system shall let authorized staff add, order, and remove product images, and shall prevent publication of a product without at least one image. *Rationale: Products are presented with images.* | BR-CAT-006, BR-ADM-002 | RULE-CAT-006 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Proposed | UBD-41, SRS-INT-004 | FT |
| SRS-CAT-017 | **Publication and withdrawal.** The system shall let authorized staff publish and withdraw products and SKUs; a withdrawn item shall be neither visible nor purchasable, and orders already placed for it shall be unaffected. *Rationale: Staff control what customers see and when.* | BR-CAT-007 | RULE-CAT-003, RULE-CAT-008 | Administrator (STK-02) | Must Have, R1 | Proposed | — | FT |
| SRS-CAT-018 | **Minimum information before publication.** The system shall prevent publication of a product until the minimum information the business configures is present in Khmer and in English. *Rationale: The minimum information has not been decided; the check is configurable.* | BR-CAT-007, BR-CAT-008 | RULE-CAT-005, RULE-CAT-007, RULE-LOC-004 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Conditional | UBD-41, UBD-50; via rules: UBD-31 | FT |
| SRS-CAT-019 | **Archival instead of deletion.** The system shall archive, and shall not permanently delete, any product or SKU referenced by an order, stock movement, payment, or refund, and shall keep archived items readable wherever historical records refer to them. *Rationale: Historical records must stay interpretable.* | BR-CAT-001, BR-ORD-006 | RULE-CAT-009, RULE-CAT-010 | Administrator (STK-02) | Must Have, R1 | Derived | — | FT, DI |
| SRS-CAT-020 | **Archival guard.** The system shall prevent archiving a SKU that has active reservations or orders that are neither completed nor cancelled. *Rationale: Open orders still depend on the SKU.* | BR-CAT-007 | RULE-SKU-011 | Administrator (STK-02) | Must Have, R1 | Proposed | — | FT |
| SRS-CAT-021 | **Controlled SKU correction.** The system shall allow the SKU identifier of an item with orders or stock movements to be changed only by an authorized, recorded correction, and shall keep the identifier as it was on existing records. *Rationale: Historical records keep the SKU as sold.* | BR-CAT-004, BR-SEC-007 | RULE-SKU-010, RULE-SKU-012 | Administrator (STK-02) | Must Have, R1 | Proposed | UBD-06 | FT, DI |
| SRS-CAT-022 | **Product lifecycle.** The system shall manage each product through the Draft, Published, Withdrawn, and Archived states of SM-01 and shall reject the transitions SM-01 prohibits. *Rationale: Preserves the business product lifecycle.* | BR-CAT-007 | RULE-CAT-003, RULE-CAT-008, RULE-CAT-010 | Administrator (STK-02) | Must Have, R1 | Proposed | UBD-41 | FT |

### 14.3 Customer Accounts

Registration is by email address and password (SEL-30). Guest orders are reached only through guest verification (SEL-29); the mechanism is not finalized, and token formats, authentication protocols, and identity providers are not chosen.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-CUS-001 | **Registration.** The system shall let a customer create an account identified by an email address and protected by a password. *Rationale: Selected registration method (SEL-30).* | BR-CUS-001 | RULE-CUS-001, RULE-CUS-002 | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-25 | FT |
| SRS-CUS-002 | **One account per email address.** The system shall reject registration with an email address already used by another account. *Rationale: Each account has its own identifier.* | BR-CUS-001 | RULE-CUS-002 | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-CUS-003 | **Contact verification at registration.** The system shall verify a customer's contact detail at registration where the business's approved policy requires it. *Rationale: Whether and how contact details are verified depends on the channels.* | BR-CUS-001 | RULE-CUS-003 | Customer (STK-09) | Must Have, R1 | Conditional | UBD-25 | FT, IT |
| SRS-CUS-004 | **Sign-in.** The system shall let a registered customer sign in with their email address and password and shall give access to an account only to its authenticated holder. *Rationale: Only the account holder uses the account.* | BR-CUS-001, BR-SEC-003 | RULE-CUS-001, RULE-CUS-004 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT, ST |
| SRS-CUS-005 | **Account recovery.** The system shall restore access to an account only to a person who shows control of a contact detail recorded on that account. *Rationale: Recovery must not hand an account to someone else.* | BR-CUS-001 | RULE-CUS-005 | Customer (STK-09) | Must Have, R1 | Conditional | UBD-25 | FT, ST |
| SRS-CUS-006 | **Profile maintenance.** The system shall let a registered customer update their own details, without altering any order already placed. *Rationale: Customers keep their details current.* | BR-CUS-010 | RULE-CUS-007 | Customer (STK-09) | Should Have, R1 | Derived | — | FT |
| SRS-CUS-007 | **Saved addresses.** The system shall let a registered customer save delivery addresses that belong to that account only. *Rationale: Registered customers save addresses.* | BR-CUS-006 | RULE-CUS-006 | Customer (STK-09) | Must Have, R1 | Proposed | UBD-13 | FT |
| SRS-CUS-008 | **Registered order history.** The system shall show a registered customer their own orders, and nobody else's, with the separate order, payment, and fulfillment states of each. *Rationale: Customers see their past orders.* | BR-CUS-004, BR-ORD-004 | RULE-CUS-008, RULE-ORD-009 | Customer (STK-09) | Should Have, R1 | Established Baseline | — | FT, ST |
| SRS-CUS-009 | **Guest purchasing.** The system shall let a customer place an order without creating an account. *Rationale: Guest checkout is confirmed (CON-14).* | BR-CUS-002, BR-SAL-003 | RULE-GST-001, RULE-GST-003 | Guest customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-CUS-010 | **Guest order verification.** The system shall disclose or act on a guest order only after the guest gives the order reference and shows control of a contact detail recorded on that order through a secure verification mechanism. *Rationale: Selected guest verification (SEL-29).* | BR-CUS-008, BR-SEC-010 | RULE-GST-004, RULE-GST-006, RULE-GST-005 | Guest customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-25, SRS-INT-003 | ST, FT |
| SRS-CUS-011 | **Order reference alone is insufficient.** The system shall not disclose order information on presentation of an order reference, or of an order reference and contact detail without verification of control. *Rationale: Knowledge alone must not grant access.* | BR-CUS-008, BR-SEC-010 | RULE-GST-005 | Guest customer (STK-09) | Must Have, R1 | Derived | — | ST |
| SRS-CUS-012 | **Guest requests.** The system shall let a verified guest request cancellation or return of their order on the same terms as a registered customer. *Rationale: Guest orders are full orders.* | BR-CUS-008 | RULE-GST-008, RULE-GST-003 | Guest customer (STK-09) | Must Have, R1 | Proposed | — | FT |
| SRS-CUS-013 | **Guest orders stay separate.** The system shall not attach a guest order to a registered account unless the business approves a policy for it. *Rationale: Guest-to-account linking is undecided.* | BR-CUS-002 | RULE-GST-010 | Guest customer (STK-09) | Must Have, R1 | Conditional | UBD-58 | FT |
| SRS-CUS-014 | **Account closure.** The system shall let a customer account be closed without deleting the orders, payments, or refunds made through it. *Rationale: Transaction records outlive accounts.* | BR-CUS-005 | RULE-CUS-009 | Customer (STK-09) | Must Have, R1 | Proposed | UBD-29 | FT, DI |
| SRS-CUS-020 | **Published customer policies.** The system shall publish the delivery, cancellation, return, and privacy policies in Khmer and English to customers. *Rationale: Policies must be published before launch (SEL-40).* | BR-CUS-014 | RULE-CUS-012, RULE-LOC-003 | Administrator (STK-02) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-14, UBD-20, UBD-29; via rules: UBD-50 | IN, BAT |
| SRS-CUS-021 | **Necessary personal information only.** The system shall collect from customers only the personal information needed for the order, account, or inquiry concerned. *Rationale: Data minimization.* | BR-CUS-005, BR-CUS-003 | RULE-CUS-010, RULE-GST-002 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-29; via rules: UBD-25 | IN, ST |

### 14.4 Shopping Cart and Checkout

Four quantities must not be confused: the quantity in a cart, available online stock, reserved online stock, and the confirmed order quantity. A cart reserves nothing and guarantees nothing (SEL-37). Stock is reserved only when an order is placed (Section 14.5). Payment-dependent checkout behaviour and the delivery charge remain conditional.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-SAL-001 | **Add to cart.** The system shall let a customer add an eligible SKU to a cart with a quantity of at least one. *Rationale: Customers collect products before buying.* | BR-SAL-002 | RULE-CART-001, RULE-CART-002, RULE-CART-005 | Customer (STK-09) | Must Have, R1 | Established Baseline | via rules: UBD-31 | FT |
| SRS-SAL-002 | **One line per SKU.** The system shall increase the quantity of an existing cart line when the same SKU is added again. *Rationale: Proposed cart behaviour.* | BR-SAL-002 | RULE-CART-004, RULE-CART-003 | Customer (STK-09) | Must Have, R1 | Proposed | — | FT |
| SRS-SAL-003 | **Update and remove cart lines.** The system shall let a customer change the quantity of a cart line and remove it, treating a quantity of zero as removal. *Rationale: Customers manage their cart.* | BR-SAL-002 | RULE-CART-005 | Customer (STK-09) | Must Have, R1 | Proposed | via rules: UBD-31 | FT |
| SRS-SAL-004 | **Quantity against availability.** The system shall not accept a cart quantity greater than the available online stock at the time the quantity is set. *Rationale: Avoids carts that cannot be ordered.* | BR-SAL-002, BR-SAL-006 | RULE-CART-006 | Customer (STK-09) | Must Have, R1 | Proposed | — | FT |
| SRS-SAL-005 | **Cart reflects current conditions.** The system shall show each cart line at the current price and purchase eligibility, mark a line that can no longer be bought, and exclude it from checkout. *Rationale: A cart guarantees nothing (SEL-37).* | BR-SAL-005, BR-SAL-013 | RULE-CART-008, RULE-PRI-006 | Customer (STK-09) | Must Have, R1 | Derived | — | FT |
| SRS-SAL-006 | **Cart persistence.** The system shall keep a customer's cart across interrupted sessions so that the customer can resume. *Rationale: Selected cart persistence (SEL-37).* | BR-SAL-013 | RULE-CART-010, RULE-CART-011 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | UBD-58 | FT |
| SRS-SAL-007 | **Persisted cart guarantees nothing.** The system shall recheck price, eligibility, stock, exchange rate, and delivery charge for a persisted cart at checkout and shall not honour earlier values. *Rationale: Persistence guarantees no stock or price (SEL-37).* | BR-SAL-013, BR-SAL-005, BR-SAL-006 | RULE-CART-010, RULE-CART-007 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-58 | FT |
| SRS-SAL-008 | **Cart retention and sign-in merge.** The system shall apply the cart retention period and the guest-cart sign-in behaviour that the business approves. *Rationale: Retention period and merge behaviour are undecided.* | BR-SAL-013 | RULE-CART-011 | Customer (STK-09) | Should Have, R1 | Conditional | UBD-58 | FT |
| SRS-SAL-009 | **Cart amounts state their currency.** The system shall state the currency of every amount shown in a cart. *Rationale: Every amount has a currency.* | BR-SAL-008, BR-CUR-007 | RULE-CART-009, RULE-CUR-010 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-54 | FT |
| SRS-SAL-010 | **Guest and registered checkout.** The system shall let a customer check out as a guest or with a registered account, using saved details for a registered customer. *Rationale: Both checkout types are confirmed.* | BR-SAL-003, BR-SAL-004 | RULE-CHK-001 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-SAL-011 | **Contact details at checkout.** The system shall not place an order without the contact details needed to fulfill and support it, in formats used in Cambodia. *Rationale: Orders must be fulfillable and supportable.* | BR-CUS-003, BR-LOC-007 | RULE-CHK-002, RULE-LOC-010 | Customer (STK-09) | Must Have, R1 | Proposed | UBD-25, UBD-13 | FT |
| SRS-SAL-012 | **Fulfillment method selection.** The system shall require the customer to choose exactly one fulfillment method, home delivery or in-store pickup, for each order. *Rationale: One method per order.* | BR-SAL-009 | RULE-CHK-006 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-SAL-013 | **Delivery address and service area.** The system shall require a delivery address for a delivery order and shall place it only for an address within the delivery service area the business configures, initially Phnom Penh. *Rationale: Selected initial coverage (SEL-12).* | BR-SAL-009, BR-FUL-001 | RULE-CHK-003, RULE-CHK-004, RULE-DLV-002 | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-13 | FT |
| SRS-SAL-014 | **Pickup location.** The system shall require a pickup order to identify the pickup location at which the customer will collect. *Rationale: Pickup orders need a location.* | BR-SAL-009, BR-FUL-002 | RULE-CHK-005, RULE-PUP-002 | Customer (STK-09) | Must Have, R1 | Conditional | UBD-32 | FT |
| SRS-SAL-015 | **Fulfillment estimate before confirmation.** The system shall show, before confirmation, the estimated delivery or pickup readiness time or date that authorized staff configure, presented as an estimate. *Rationale: Selected estimate display (SEL-20).* | BR-FUL-015 | RULE-DLV-015, RULE-PUP-012 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | UBD-63; via rules: UBD-33 | FT |
| SRS-SAL-016 | **Payment methods by fulfillment method.** The system shall offer only the payment methods approved for the chosen fulfillment method and shall not place an order with any other combination. *Rationale: DT-01 eligibility; the online payment method itself is deferred.* | BR-SAL-010 | RULE-CHK-007, RULE-PAY-001 | Customer (STK-09) | Must Have, R1 | Conditional · payment-dependent | UBD-11 | FT |
| SRS-SAL-017 | **Price verification at placement.** The system shall verify every price against the business's current recorded price at the moment of placement and shall not accept a price supplied by the customer's device. *Rationale: The business's price is authoritative.* | BR-SAL-005 | RULE-PRI-002, RULE-PRI-007, RULE-CHK-008 | System | Must Have, R1 | Established Baseline | — | FT, ST |
| SRS-SAL-018 | **Changed total confirmation.** The system shall not place an order whose price, charge, or total has changed since the customer last saw it until the customer has seen and confirmed the new total. *Rationale: Customers pay only what they agreed.* | BR-SAL-005, BR-SAL-008 | RULE-PRI-008 | Customer (STK-09) | Must Have, R1 | Derived | — | FT |
| SRS-SAL-019 | **Order total presentation.** The system shall show before confirmation the full amount to pay, its components, and its currency, and shall place an order matching it exactly. *Rationale: Transparent totals.* | BR-SAL-008, BR-CUR-005 | RULE-CHK-009, RULE-CUR-014, RULE-PRI-009, RULE-PRI-010, RULE-PRI-011 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-22; via rules: UBD-14, UBD-54 | FT |
| SRS-SAL-020 | **Undecided delivery charge.** The system shall determine and show the delivery charge before confirmation by the delivery pricing the business approves, and shall not treat an undecided charge as zero. *Rationale: Delivery pricing is undecided (SEL-13).* | BR-SAL-008 | RULE-CHK-010, RULE-PRI-012 | Customer (STK-09) | Must Have, R1 | Conditional | UBD-14 | FT |
| SRS-SAL-021 | **Explicit confirmation.** The system shall place an order only on the customer's explicit confirmation. *Rationale: No order without consent.* | BR-SAL-001, BR-ORD-001 | RULE-CHK-015 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-SAL-022 | **One attempt, one order.** The system shall create at most one order from one purchase attempt, however many times it is submitted. *Rationale: Duplicate submission must not duplicate effects.* | BR-SAL-011 | RULE-CHK-011, RULE-ORD-002 | System | Must Have, R1 | Derived | — | FT, DI |
| SRS-SAL-023 | **Interrupted checkout.** The system shall create no order, reservation, or charge for a checkout interrupted before the customer confirms. *Rationale: Interruption leaves nothing behind.* | BR-SAL-001 | RULE-CHK-013 | System | Must Have, R1 | Derived | — | FT |
| SRS-SAL-024 | **Failed checkout.** The system shall, when an order cannot be placed, tell the customer why and leave no partial order, reservation, or charge. *Rationale: Failure must be clear and clean.* | BR-SAL-001, BR-SAL-006 | RULE-CHK-014 | Customer (STK-09) | Must Have, R1 | Derived | — | FT |
| SRS-SAL-025 | **Terms acceptance.** The system shall require acceptance of terms or policies before placement where legal requirements or approved policies require it. *Rationale: Legal obligations are unresolved.* | BR-CUS-014 | RULE-CHK-012 | Customer (STK-09) | Must Have, R1 | Conditional | UBD-29 | IN, FT |
| SRS-SAL-026 | **No discounts in Release 1.** The system shall charge the current price of each SKU without applying any discount in Release 1. *Rationale: Promotions are planned for Release 2.* | BR-SAL-012, BR-SAL-005 | RULE-PRM-001 | System | Must Have, R1 | Derived | — | FT |

### 14.5 Inventory Management

The selected model (SEL-04) is: **available online stock = sellable online stock − reserved online stock**. Stock is reserved when an order is placed (SEL-07) and deducted at delivery dispatch or confirmed pickup collection (SEL-09); the reservation is consumed in the same event, so stock is never deducted twice. The quantities, movements, and worked example are in BA-005 Section 12. The requirements state outcomes; locking, isolation, and storage techniques are left to design. Physical procedures, such as keeping online stock identifiable on the shelf, remain the business's responsibility (UBD-61).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-INV-001 | **Single inventory location.** The system shall record all stock offered through the platform against one inventory location in Release 1. *Rationale: Single location at launch (CON-11).* | BR-INV-001 | RULE-INV-001 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | UBD-32 | IN, FT |
| SRS-INV-002 | **Online allocation record.** The system shall maintain, for each SKU, the stock in the online allocation and shall not record over-the-counter sales or the physical retail allocation as part of it. *Rationale: Separate online allocation (SEL-04); the store keeps its own records (SEL-03).* | BR-INV-014 | RULE-INV-006, RULE-INV-021 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-61; via rules: UBD-47 | FT, IN |
| SRS-INV-003 | **Online quantity categories.** The system shall maintain sellable, reserved, damaged, and returned-awaiting-inspection quantities for each SKU in the online allocation, with reserved stock counted within sellable stock. *Rationale: Selected inventory quantity model (SEL-04).* | BR-INV-003, BR-INV-009, BR-INV-010, BR-INV-014 | RULE-INV-006, RULE-INV-012, RULE-INV-013 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-20, UBD-61 | FT, DI |
| SRS-INV-004 | **Derived available stock.** The system shall calculate available online stock as sellable online stock less reserved online stock and shall not maintain it as a separately stored figure. *Rationale: One question, one answer (BA-005 Section 12.2).* | BR-INV-003 | RULE-INV-003 | System | Must Have, R1 | Derived | — | DI, AN |
| SRS-INV-005 | **Non-negative quantities.** The system shall reject any operation that would make a maintained quantity negative or make reserved online stock exceed sellable online stock. *Rationale: Available stock must never be negative.* | BR-INV-005 | RULE-INV-004, RULE-INV-005 | System | Must Have, R1 | Derived | — | DI |
| SRS-INV-006 | **Allocation transfers.** The system shall change the online allocation by an allocation transfer only when the transfer records the SKU, quantity, direction, reason, requester, and the person who carried it out. *Rationale: Units move between allocations only by a recorded transfer.* | BR-INV-016 | RULE-INV-023 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-61 | FT, DI |
| SRS-INV-007 | **Transfers respect reservations.** The system shall reject a transfer out of the online allocation that would take reserved units or leave sellable online stock below reserved online stock. *Rationale: Transfers must not break committed orders.* | BR-INV-016 | RULE-INV-024 | System | Must Have, R1 | Derived | — | FT, DI |
| SRS-INV-008 | **Transfer authority.** The system shall allow allocation transfers to be requested and recorded only by staff authorized for them, under the approval arrangement the business configures. *Rationale: Who requests and who approves a transfer is not decided (SOD-08).* | BR-INV-016, BR-SEC-005 | RULE-INV-023, RULE-AUT-005 | Inventory Manager (STK-03) | Must Have, R1 | Conditional | UBD-61, SRS-SEC-007; via rules: UBD-27 | ST, FT |
| SRS-INV-009 | **Stock movements.** The system shall record every change to a maintained quantity as a stock movement stating the SKU, the quantity affected, the change, the reason, the time, and the staff member or order that caused it. *Rationale: Every stock change must be explained and attributable.* | BR-INV-006, BR-INV-013 | RULE-INV-007, RULE-INV-010, RULE-INV-018, RULE-AUD-009 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-INV-010 | **Immutable movements.** The system shall not allow a recorded stock movement to be altered or deleted, and shall correct a mistake only by a further recorded movement. *Rationale: Movement history must be trustworthy.* | BR-INV-006 | RULE-INV-009, RULE-DAT-002 | System | Must Have, R1 | Derived | — | DI, ST |
| SRS-INV-011 | **Quantities agree with movements.** The system shall keep each maintained quantity equal to its approved opening quantity plus and minus all movements recorded since, and shall let authorized staff verify that agreement. *Rationale: Recorded quantities must be reproducible.* | BR-INV-002, BR-INV-006 | RULE-INV-008 | Inventory Manager (STK-03) | Must Have, R1 | Derived | — | DI, AN |
| SRS-INV-012 | **Damaged stock.** The system shall exclude damaged stock from sellable and available online stock. *Rationale: Damaged stock is never available for sale.* | BR-INV-009 | RULE-INV-012 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | — | FT |
| SRS-INV-013 | **Returned stock held apart.** The system shall record returned goods as returned awaiting inspection and shall exclude them from sellable and available online stock. *Rationale: Returned goods are held apart until inspected (SEL-28).* | BR-INV-010, BR-RET-006 | RULE-INV-013 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | UBD-20 | FT |
| SRS-INV-014 | **Restoration only by decision.** The system shall move returned or recovered goods into sellable online stock only through a recorded staff classification decision and never automatically. *Rationale: Returned goods re-enter sale only by decision (SEL-28).* | BR-INV-010, BR-RET-005 | RULE-INV-014, RULE-RET-006 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-INV-015 | **Stock adjustments.** The system shall let authorized staff record a stock adjustment with its reason and shall reject an adjustment without a reason. *Rationale: Corrections must be explained.* | BR-INV-008, BR-SEC-009 | RULE-INV-015, RULE-AUD-003 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | UBD-45 | FT, ST |
| SRS-INV-016 | **Adjustment approval.** The system shall apply a stock adjustment only after approval by a person other than the person who executes it, under the sensitive operation controls of SRS-SEC-007. *Rationale: Separate approval and execution (SEL-10).* | BR-INV-008, BR-SEC-002 | RULE-INV-017, RULE-AUT-006 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-45, SRS-SEC-007; via rules: UBD-27 | ST, FT |
| SRS-INV-017 | **Adjustments that break reservations.** The system shall, when an approved reduction would leave sellable online stock below reserved online stock, not apply the reduction, identify the orders whose reservations can no longer be met, and record them as order exceptions for authorized staff to resolve. *Rationale: Stock shortfalls must surface as exceptions, not silent oversells. Consistent with SRS-INV-005 (Section 30, finding 03).* | BR-INV-008 | RULE-INV-016, RULE-ORD-015 | Inventory Manager (STK-03) | Must Have, R1 | Derived | — | FT, DI |
| SRS-INV-018 | **Reconciliation by count.** The system shall let authorized staff record a physical count of the online allocation for each SKU, show its difference from the recorded quantity, and correct the difference only through a recorded adjustment. *Rationale: Recorded stock must be compared with the shelf. Recording a count changes no quantity; the proposed sales hold is FR-INV-024 (Section 30.3).* | BR-INV-012 | RULE-INV-019, RULE-INV-015 | Inventory Manager (STK-03) | Must Have, R1 | Proposed | UBD-45, UBD-61 | FT, BAT |
| SRS-INV-019 | **Low-stock visibility.** The system shall show authorized staff the SKUs whose available online stock is at or below a level the business configures for each SKU. *Rationale: Staff must see what is running low.* | BR-INV-011 | RULE-INV-020 | Inventory Manager (STK-03) | Should Have, R1 | Proposed | — | FT |
| SRS-INV-020 | **Stock visibility.** The system shall show authorized staff, for each SKU, its sellable, reserved, available, damaged, and returned-awaiting-inspection online quantities. *Rationale: Staff need the full quantity model.* | BR-ADM-003, BR-INV-003 | RULE-INV-006 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | via rules: UBD-61 | FT |
| SRS-INV-021 | **Reservation at order placement.** The system shall reserve stock for every line of an order from available online stock at the moment the order is placed, in the same operation that creates the order. *Rationale: Reserve when an order is placed (SEL-07).* | BR-INV-004 | RULE-RSV-002, RULE-RSV-003 | System | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-INV-022 | **Whole lines only.** The system shall place an order only if every line can be reserved in full; otherwise it shall create no order and no reservation. *Rationale: Partial orders are not accepted.* | BR-INV-004, BR-INV-005 | RULE-RSV-004, RULE-CHK-014 | System | Must Have, R1 | Derived | UBD-56 | FT |
| SRS-INV-023 | **Competing orders.** The system shall grant reservations to competing orders only while units are available, so that the total reserved for a SKU never exceeds its sellable online stock however close together the orders arrive. *Rationale: Overselling must be impossible under concurrency.* | BR-INV-005 | RULE-RSV-005, RULE-INV-002 | System | Must Have, R1 | Derived | — | DI, PT |
| SRS-INV-024 | **A cart reserves nothing.** The system shall not reserve stock for the contents of a cart. *Rationale: A cart is not a commitment (SEL-37).* | BR-INV-004, BR-SAL-013 | RULE-RSV-001, RULE-CART-007 | System | Must Have, R1 | Derived | — | FT |
| SRS-INV-025 | **A reservation ends once.** The system shall end each reservation exactly once, by consumption or by release, and shall reject any further attempt to end it. *Rationale: Ending twice deducts or restores stock twice.* | BR-INV-004 | RULE-RSV-006 | System | Must Have, R1 | Derived | — | DI |
| SRS-INV-026 | **Release on cancellation.** The system shall release the reservations of an order cancelled before handover, making the units available again. *Rationale: Cancelled orders must not hold stock.* | BR-INV-004, BR-ORD-005 | RULE-RSV-007, RULE-CAN-003, RULE-CAN-010 | System | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-INV-027 | **Release on expiry.** The system shall release the reservations of an order to be paid online that expires unpaid. *Rationale: The selected 15-minute period is conditional on the payment provider (SEL-08).* | BR-INV-004, BR-PAY-009 | RULE-RSV-008, RULE-RSV-009 | System | Must Have, R1 | Conditional · payment-dependent | UBD-15, UBD-11 | FT, IT |
| SRS-INV-028 | **Offline-payment orders.** The system shall reserve stock for cash-on-delivery and pay-at-pickup orders in the same way as for online-paid orders and shall not apply the online-payment expiry period to them automatically. *Rationale: Accepted offline orders are not expired automatically (SEL-08).* | BR-INV-004 | RULE-RSV-013, RULE-RSV-009 | System | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | UBD-15; via rules: UBD-11 | FT |
| SRS-INV-029 | **Deduction at handover.** The system shall deduct an order's units from sellable online stock and consume its reservation in one event: at dispatch for a delivery order and at confirmed collection for a pickup order. *Rationale: Selected deduction timing (SEL-09).* | BR-INV-017 | RULE-RSV-011 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT, DI |
| SRS-INV-030 | **No double deduction.** The system shall deduct the units of an order line from sellable online stock only once, including when goods that did not come back are sent out again. *Rationale: Stock is deducted once per fulfillment.* | BR-INV-017, BR-FUL-012 | RULE-RSV-012, RULE-RSV-016 | System | Must Have, R1 | Derived | via rules: UBD-19 | DI |
| SRS-INV-031 | **Uncollected pickup reservations.** The system shall keep the reservation of an uncollected pickup order until authorized staff resolve the order, and shall not release it automatically. *Rationale: No fixed collection deadline (SEL-17).* | BR-FUL-013 | RULE-RSV-014 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-INV-032 | **Failed payment keeps the reservation.** The system shall not release a reservation solely because an online payment attempt failed while the order remains open. *Rationale: Payment retry behaviour depends on the provider.* | BR-PAY-009 | RULE-RSV-010 | System | Must Have, R1 | Conditional · payment-dependent | UBD-15, UBD-11 | FT, IT |
| SRS-INV-033 | **No oversold order from late payment.** The system shall not restore an expired order unless all of its lines can be reserved again, and shall never create an oversold order because a payment was verified after its reservation ended. *Rationale: Late payment must not oversell (BA-005 EXC-05).* | BR-INV-005, BR-PAY-004 | RULE-RSV-015, RULE-INV-002 | System | Must Have, R1 | Derived · payment-dependent | UBD-57; via rules: UBD-15 | DI, IT |
| SRS-INV-034 | **Full fulfillment only.** The system shall fulfill an order in full and shall not support partial fulfillment until the business approves a policy for it. *Rationale: Partial fulfillment is undecided.* | BR-ORD-008 | RULE-RSV-017, RULE-ORD-016 | Order Manager (STK-04) | Must Have, R1 | Conditional | UBD-56 | FT |

### 14.6 Order Management

The order, payment, reservation, fulfillment, return, and refund lifecycles are held separately (BA-005 Section 32.0, SRS-ORD-010). Lifecycle obligations are summarized in [Section 18](#18-system-behavior-and-state-requirements).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-ORD-001 | **Order creation.** The system shall create an order only when the customer has confirmed it and its prices and stock have been verified at that moment. *Rationale: Orders rest on verified prices and stock.* | BR-ORD-001 | RULE-ORD-002, RULE-CHK-008 | System | Must Have, R1 | Established Baseline | — | FT |
| SRS-ORD-002 | **Unique order reference.** The system shall give every order a unique reference that customers and staff can quote and that is never reused. *Rationale: Orders must be identifiable.* | BR-ORD-002, BR-SAL-007 | RULE-ORD-001, RULE-DAT-001 | System | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-ORD-003 | **Order line snapshot.** The system shall keep on each order line the product name, SKU, unit price, and quantity that applied at placement. *Rationale: Historical orders must not change.* | BR-ORD-007 | RULE-ORD-004, RULE-SKU-012 | System | Must Have, R1 | Established Baseline | — | DI |
| SRS-ORD-004 | **Order amounts snapshot.** The system shall keep with each order its currency, the exchange rate applied, its language, and its total and components as they were at placement. *Rationale: What the customer agreed to pay must be provable.* | BR-ORD-007, BR-CUR-006 | RULE-ORD-005, RULE-PRI-014, RULE-LOC-007, RULE-CUR-011 | System | Must Have, R1 | Established Baseline · payment-dependent | UBD-10 | DI |
| SRS-ORD-005 | **Contact and address snapshot.** The system shall keep with each order the contact details and address given for it, unaffected by later profile or address changes. *Rationale: Fulfillment must use what the customer gave.* | BR-ORD-007 | RULE-ORD-006, RULE-CUS-007 | System | Must Have, R1 | Derived | — | DI |
| SRS-ORD-006 | **Catalog changes do not alter orders.** The system shall ensure that no change to a product, SKU, price, rate, or category alters an order already placed. *Rationale: Historical integrity.* | BR-ORD-007 | RULE-ORD-007, RULE-PRI-005, RULE-CUR-007 | System | Must Have, R1 | Established Baseline | — | DI |
| SRS-ORD-007 | **Order confirmation outcome.** The system shall show the customer, after placement, a confirmation with the order reference. *Rationale: Customers need evidence of their order.* | BR-SAL-007 | RULE-NOT-001 | Customer (STK-09) | Must Have, R1 | Established Baseline | via rules: UBD-25 | FT |
| SRS-ORD-008 | **Order lifecycle.** The system shall move each order only through the states and transitions of SM-02 and shall reject any other transition. *Rationale: Defined order stages.* | BR-ORD-003 | RULE-ORD-008, RULE-ORD-014 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | UBD-56 | FT |
| SRS-ORD-009 | **Order confirmation rule.** The system shall confirm an order to be paid online when its payment is verified, and an order to be paid in cash on delivery or at pickup when it is placed. *Rationale: Confirmed does not mean paid (BA-005 Section 32.0).* | BR-ORD-003, BR-PAY-004 | RULE-ORD-003 | System | Must Have, R1 | Conditional · payment-dependent | UBD-56, UBD-11 | FT |
| SRS-ORD-010 | **Independent lifecycles.** The system shall hold and change the order, payment, reservation, fulfillment, return, and refund states separately, and shall not infer any of them from another. *Rationale: Six lifecycles run side by side.* | BR-PAY-006, BR-ORD-004 | RULE-ORD-009, RULE-REF-008 | System | Must Have, R1 | Established Baseline · payment-dependent | via rules: UBD-11 | FT, IN |
| SRS-ORD-011 | **State change history.** The system shall record for every order, payment, and fulfillment state change when it happened and the person or event that caused it. *Rationale: Order history must be explainable.* | BR-ORD-003, BR-SEC-006 | RULE-ORD-010, RULE-AUD-001 | System | Must Have, R1 | Derived | — | FT, DI |
| SRS-ORD-012 | **Order status visibility.** The system shall show customers and authorized staff the current order, payment, and fulfillment states of an order separately. *Rationale: Customers and staff see where an order stands.* | BR-ORD-004 | RULE-ORD-009 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-ORD-013 | **Order completion.** The system shall mark an order completed only when delivery or collection is confirmed and payment has been received. *Rationale: Completion requires goods and payment.* | BR-ORD-009 | RULE-ORD-012 | System | Must Have, R1 | Established Baseline | — | FT |
| SRS-ORD-014 | **Final states.** The system shall not reopen a completed, cancelled, or expired order, and shall record later returns and refunds against it. *Rationale: Terminal states are final.* | BR-ORD-003 | RULE-ORD-014 | System | Must Have, R1 | Derived | — | FT |
| SRS-ORD-015 | **No modification of placed orders.** The system shall not allow the lines, quantities, fulfillment method, or address of a placed order to be edited until the business approves a modification policy. *Rationale: Order modification is undecided.* | BR-ORD-003 | RULE-ORD-011 | Order Manager (STK-04) | Must Have, R1 | Conditional | UBD-56 | FT |
| SRS-ORD-016 | **Order retention and retrieval.** The system shall keep every order, including completed, cancelled, and expired orders, and let authorized staff retrieve it. *Rationale: Orders are business records.* | BR-ORD-006 | RULE-ORD-013 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | UBD-29 | FT |
| SRS-ORD-017 | **Administrative order search.** The system shall let authorized staff find orders by reference, customer, date, and state. *Rationale: Staff must find and progress orders.* | BR-ADM-004 | — | Order Manager (STK-04) | Must Have, R1 | Established Baseline | — | FT, PT |
| SRS-ORD-018 | **Order exceptions.** The system shall let an order that cannot proceed normally be flagged as an exception, assigned to responsible staff, and resolved with a record of the action taken. *Rationale: Exceptions remain traceable.* | BR-ORD-010 | RULE-ORD-015 | Order Manager (STK-04) | Should Have, R1 | Proposed | UBD-18, UBD-19 | FT |
| SRS-ORD-019 | **Fulfillment by chosen method.** The system shall route a confirmed order to the delivery or pickup lifecycle matching the method chosen at checkout. *Rationale: Orders are fulfilled as chosen.* | BR-ORD-008 | RULE-ORD-016 | System | Must Have, R1 | Established Baseline | via rules: UBD-56 | FT |

### 14.7 Home Delivery

Delivery is by the business's own staff and third-party providers (SEL-11), in Phnom Penh initially (SEL-12), assigned manually (SEL-14), and confirmed by authorized staff (SEL-15). Delivery pricing is undecided (SEL-13). No delivery provider, route optimization, real-time tracking, delivery application, or proof-of-delivery method is required.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-FUL-001 | **Delivery orders.** The system shall support home delivery of orders to the customer's address within the configured service area. *Rationale: Home delivery is confirmed (CON-06).* | BR-FUL-001 | RULE-DLV-001, RULE-DLV-002 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | UBD-12, UBD-13 | FT |
| SRS-FUL-002 | **Service area maintenance.** The system shall let authorized staff maintain the delivery service area, with Phnom Penh as the initial area. *Rationale: Coverage may expand by business decision (SEL-12).* | BR-FUL-001, BR-ADM-009 | RULE-DLV-002, RULE-AUT-013 | Administrator (STK-02) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-13; via rules: UBD-27 | FT |
| SRS-FUL-003 | **Delivery preparation.** The system shall show authorized staff the delivery orders awaiting preparation and record an order as prepared only when all its items are picked. *Rationale: Staff prepare complete orders.* | BR-FUL-003 | RULE-DLV-003 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | — | FT |
| SRS-FUL-004 | **Packing status.** The system shall let staff record that an order has been packed and is ready to leave. *Rationale: The business must know what is packed.* | BR-FUL-004 | RULE-DLV-004 | Order Manager (STK-04) | Should Have, R1 | Proposed | — | FT |
| SRS-FUL-005 | **Manual delivery assignment.** The system shall let authorized staff assign each delivery order manually to a delivery party: a member of the business's own delivery staff or a third-party provider. *Rationale: Selected manual assignment (SEL-11, SEL-14).* | BR-FUL-005 | RULE-DLV-005 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-12 | FT |
| SRS-FUL-006 | **Delivery parties.** The system shall let authorized staff maintain the business's own delivery staff and the third-party delivery providers available for assignment, without requiring a delivery party to hold a platform account. *Rationale: No delivery application or account is assumed (BA-003).* | BR-FUL-005, BR-FUL-001 | RULE-DLV-005, RULE-DLV-014 | Administrator (STK-02) | Must Have, R1 | Conditional | UBD-12; via rules: UBD-19 | FT |
| SRS-FUL-007 | **Dispatch eligibility.** The system shall record dispatch only for an order that is confirmed, prepared, and assigned and, if it is to be paid online, paid. *Rationale: Prevents release of unpaid or unready orders (DT-07).* | BR-FUL-005, BR-PAY-004 | RULE-DLV-006, RULE-PAY-017 | Order Manager (STK-04) | Must Have, R1 | Derived · payment-dependent | UBD-11 | FT |
| SRS-FUL-008 | **Dispatch records the deduction.** The system shall perform the stock deduction of SRS-INV-029 when dispatch is recorded and only then. *Rationale: Deduction at dispatch (SEL-09).* | BR-INV-017 | RULE-RSV-011 | System | Must Have, R1 | Selected — Pending Formal Business Approval | SRS-INV-029 | FT, DI |
| SRS-FUL-009 | **Delivery progress.** The system shall record the progress of each delivery through the states of SM-05 and show it to authorized staff and to the customer. *Rationale: Staff and customers see delivery progress.* | BR-FUL-006 | RULE-DLV-007 | Order Manager (STK-04) | Should Have, R1 | Established Baseline | UBD-12 | FT |
| SRS-FUL-010 | **Delivery confirmation.** The system shall treat an order as delivered only after authorized staff have confirmed the delivery. *Rationale: Selected staff confirmation (SEL-15).* | BR-FUL-007 | RULE-DLV-008 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-12 | FT |
| SRS-FUL-011 | **Cash-on-delivery handover.** The system shall not record a cash-on-delivery order as delivered unless the collection of the amount due is recorded. *Rationale: Goods are handed over only against payment.* | BR-PAY-002, BR-FUL-007 | RULE-DLV-009, RULE-PAY-014 | Order Manager (STK-04) | Must Have, R1 | Conditional | UBD-19 | FT |
| SRS-FUL-012 | **Failed delivery recording.** The system shall let staff record a failed delivery attempt with its reason. *Rationale: Failures must be recorded (SEL-19).* | BR-FUL-012 | RULE-DLV-011 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | UBD-19; via rules: UBD-21 | FT |
| SRS-FUL-013 | **Failed delivery review.** The system shall require authorized staff to review each failed delivery and either reschedule it or cancel the order. *Rationale: Selected failed-delivery handling (SEL-19).* | BR-FUL-012 | RULE-DLV-011, RULE-CAN-007 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | UBD-19; via rules: UBD-21 | FT |
| SRS-FUL-014 | **Rescheduling limits.** The system shall apply to rescheduled deliveries the attempt limits and cost treatment the business approves. *Rationale: The procedure is undecided.* | BR-FUL-012 | RULE-DLV-012 | Order Manager (STK-04) | Must Have, R1 | Conditional | UBD-19 | FT |
| SRS-FUL-015 | **Returned packages.** The system shall record goods that come back from a failed delivery by a movement into returned awaiting inspection and shall not restore them to sellable online stock automatically. *Rationale: Delivery failure must not restore stock automatically.* | BR-FUL-012, BR-INV-010 | RULE-DLV-013, RULE-RSV-016 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-19 | FT, DI |
| SRS-FUL-016 | **Delivery party reporting.** The system shall let authorized staff record the delivery party's report of a delivery outcome and any cash collected, in the form the approved delivery arrangement defines. *Rationale: How a delivery party reports is undecided.* | BR-FUL-007, BR-PAY-012 | RULE-DLV-014, RULE-DLV-010 | Order Manager (STK-04) | Must Have, R1 | Conditional | UBD-12, UBD-19 | FT |

### 14.8 Store Pickup

Each pickup order has a unique pickup code verified by staff (SEL-16). The code length and format are not set. There is no fixed collection deadline and no automatic cancellation (SEL-17, SEL-18).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-FUL-017 | **Pickup orders.** The system shall support in-store pickup of orders at a pickup location. *Rationale: Pickup is confirmed (CON-06).* | BR-FUL-002 | RULE-PUP-001, RULE-PUP-002 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | UBD-32 | FT |
| SRS-FUL-018 | **Pickup location information.** The system shall let authorized staff maintain pickup location details and collection hours shown to customers. *Rationale: Locations and hours are undecided.* | BR-FUL-002, BR-NOT-005 | RULE-PUP-002, RULE-PUP-005 | Administrator (STK-02) | Must Have, R1 | Conditional | UBD-32, UBD-33; via rules: UBD-25 | FT |
| SRS-FUL-019 | **Pickup preparation.** The system shall show authorized staff the pickup orders awaiting preparation and let them record the order as set aside. *Rationale: Staff prepare pickup orders.* | BR-FUL-008 | RULE-PUP-003 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | UBD-47 | FT |
| SRS-FUL-020 | **Ready for pickup.** The system shall mark an order ready for pickup only when all its items are set aside and, for an online-paid order, its payment is verified or recorded as the release condition requires. *Rationale: Readiness means complete.* | BR-FUL-008 | RULE-PUP-004, RULE-PAY-017 | Order Manager (STK-04) | Must Have, R1 | Derived · payment-dependent | UBD-11 | FT |
| SRS-FUL-021 | **Pickup code issue.** The system shall issue each pickup order a unique pickup code and give it to the customer. *Rationale: Selected pickup verification (SEL-16).* | BR-FUL-010 | RULE-PUP-007 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT, ST |
| SRS-FUL-022 | **Pickup code verification.** The system shall require authorized staff to verify the pickup code against the order before collection can be confirmed. *Rationale: Goods go only to the entitled person.* | BR-FUL-010 | RULE-PUP-006, RULE-PUP-007 | Store Staff (STK-10; UBD-47) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-47 | FT, ST |
| SRS-FUL-023 | **Pickup code scope.** The system shall not let a pickup code give access to a customer account, personal information, or any other order. *Rationale: A pickup code is not a credential.* | BR-FUL-010, BR-SEC-010 | RULE-PUP-013 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | ST |
| SRS-FUL-024 | **Single use of a pickup code.** The system shall reject a pickup code for an order already collected and shall not confirm collection twice. *Rationale: Completed pickup cannot be repeated.* | BR-FUL-010 | RULE-PUP-007, RULE-PUP-009 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT, ST |
| SRS-FUL-025 | **Payment before handover.** The system shall not confirm collection of a pickup order until its online payment is verified or its payment at pickup is recorded. *Rationale: Payment is established before handover.* | BR-PAY-003, BR-FUL-011 | RULE-PUP-008, RULE-PAY-015 | Store Staff (STK-10; UBD-47) | Must Have, R1 | Conditional · payment-dependent | UBD-47, UBD-11 | FT |
| SRS-FUL-026 | **Collection confirmation.** The system shall complete a pickup only when authorized staff confirm collection, and shall perform the stock deduction of SRS-INV-029 at that event. *Rationale: Deduction at confirmed collection (SEL-09).* | BR-FUL-011, BR-INV-017 | RULE-PUP-009, RULE-RSV-011 | Store Staff (STK-10; UBD-47) | Must Have, R1 | Selected — Pending Formal Business Approval | SRS-INV-029 | FT, DI |
| SRS-FUL-027 | **Uncollected orders visibility.** The system shall show authorized staff the pickup orders ready but not yet collected, with how long each has waited. *Rationale: Staff must see outstanding pickup orders.* | BR-FUL-013 | RULE-PUP-010 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | via rules: UBD-21 | FT |
| SRS-FUL-028 | **No automatic pickup cancellation.** The system shall not cancel an uncollected pickup order automatically or on any time threshold. *Rationale: No fixed deadline (SEL-17).* | BR-FUL-013 | RULE-PUP-010, RULE-RSV-014 | System | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | via rules: UBD-21 | FT |
| SRS-FUL-029 | **Uncollected reminders.** The system shall let authorized staff send an uncollected-order reminder to the customer and record that it was sent. *Rationale: Notify, then staff review (SEL-18).* | BR-FUL-013 | RULE-PUP-010 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | UBD-25; via rules: UBD-21 | FT |
| SRS-FUL-030 | **Uncollected order review.** The system shall let authorized staff review an uncollected pickup order and record their decision, including cancellation that releases its reservation. *Rationale: Staff decide what happens (SEL-18).* | BR-FUL-013 | RULE-PUP-010, RULE-RSV-014 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval · payment-dependent | UBD-21 | FT |
| SRS-FUL-031 | **Pickup progress.** The system shall record the progress of each pickup order through the states of SM-06 and show it to authorized staff and the customer. *Rationale: Customers and staff see pickup progress.* | BR-FUL-008, BR-ORD-004 | RULE-PUP-004, RULE-PUP-009 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | — | FT |

### 14.9 Cancellation and Returns

Customers may request cancellation before dispatch or collection, and staff decide (SEL-25). Basic return requests, inspection, and tracking are in Release 1 (SEL-26). The return eligibility period is undecided (SEL-27), and no return window is assumed. Returned goods are inspected and classified before any stock is restored (SEL-28). Refunds are in Section 14.10.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-ORD-020 | **Customer cancellation request.** The system shall let a customer, or a verified guest, request cancellation of an order until it is dispatched or collected. *Rationale: Selected cancellation policy (SEL-25).* | BR-ORD-011 | RULE-CAN-002 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-ORD-021 | **A request changes nothing.** The system shall leave the order, its reservations, and its payment unchanged by a cancellation request until authorized staff approve it. *Rationale: A request is not a cancellation.* | BR-ORD-011 | RULE-CAN-011 | System | Should Have, R1 | Selected — Pending Formal Business Approval | — | FT, DI |
| SRS-ORD-022 | **No request after dispatch.** The system shall refuse a customer cancellation request for an order already dispatched or collected and shall direct the customer to the return route. *Rationale: Dispatched orders follow failed delivery or return routes.* | BR-ORD-011, BR-ORD-005 | RULE-CAN-007, RULE-CAN-006 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-19, UBD-20 | FT |
| SRS-ORD-023 | **Staff cancellation review.** The system shall let authorized staff approve or reject a cancellation request, or cancel an order on their own decision before handover, recording who decided, when, and why. *Rationale: Staff review every request (SEL-25).* | BR-ORD-005 | RULE-CAN-001, RULE-CAN-002, RULE-CAN-008 | Order Manager (STK-04) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-40 | FT |
| SRS-ORD-024 | **Effects of cancellation.** The system shall apply the effects of cancellation according to the order's stage: before handover, release the order's reservations and mark its fulfillment cancelled; after a failed delivery, keep the consumed reservation and the recorded deduction and send any returned goods to inspection. *Rationale: Cancelling before handover needs no stock return; after dispatch, stock changes only through inspection (Section 30, finding 09).* | BR-ORD-005 | RULE-CAN-003, RULE-CAN-010, RULE-RSV-007 | System | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT, DI |
| SRS-ORD-025 | **Cancelling a paid order.** The system shall raise a refund request for the amount paid when a paid order is cancelled, without paying any refund by the cancellation itself. *Rationale: Cancellation does not pay a refund.* | BR-ORD-005, BR-PAY-008 | RULE-CAN-004, RULE-CAN-005 | System | Must Have, R1 | Conditional · payment-dependent | UBD-21; via rules: UBD-44 | FT |
| SRS-ORD-026 | **Cancellation notification.** The system shall notify the customer when their order is cancelled, with the reason. *Rationale: Customers learn of cancellation.* | BR-NOT-006 | RULE-CAN-009 | System | Must Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-RET-001 | **Return request recording.** The system shall let a customer, or staff on the customer's behalf, record a return request against a delivered or collected order and track it to its outcome. *Rationale: Selected basic return management (SEL-26).* | BR-RET-001 | RULE-RET-001, RULE-RET-004 | Customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | UBD-20 | FT |
| SRS-RET-002 | **Return quantity limits.** The system shall accept a return request for no more units of a line than were supplied and not already returned. *Rationale: Returns relate to delivered goods.* | BR-RET-001 | RULE-RET-004 | System | Should Have, R1 | Derived | — | FT |
| SRS-RET-003 | **Return decision.** The system shall let authorized staff approve or reject a return request, recording the decision and its reason. *Rationale: Returns are decided by staff.* | BR-RET-002 | RULE-RET-003, RULE-RET-002 | Authorized staff (roles per UBD-27) | Must Have, R1 | Conditional · payment-dependent | UBD-20, UBD-27; via rules: UBD-21 | FT |
| SRS-RET-004 | **Return eligibility rules.** The system shall assess return requests against the eligibility conditions and period the business approves, and shall apply no eligibility period until one is approved. *Rationale: The return period is undecided (SEL-27).* | BR-RET-002 | RULE-RET-002 | Authorized staff (roles per UBD-27) | Must Have, R1 | Conditional · payment-dependent | UBD-20; via rules: UBD-21 | FT |
| SRS-RET-005 | **Returned goods receipt.** The system shall record receipt of returned goods by a movement into returned awaiting inspection. *Rationale: Returned stock is held apart.* | BR-RET-006, BR-INV-010 | RULE-INV-013, RULE-RET-006 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | via rules: UBD-20 | FT, DI |
| SRS-RET-006 | **Inspection and classification.** The system shall require returned goods to be inspected, their condition recorded, and each unit classified as sellable or damaged before any stock is restored. *Rationale: Inspect and classify first (SEL-28).* | BR-RET-005 | RULE-RET-005, RULE-RET-006, RULE-INV-014 | Inventory Manager (STK-03) | Should Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-20 | FT, DI |
| SRS-RET-007 | **A return is not a refund.** The system shall not create or pay a refund as a consequence of accepting a return. *Rationale: Refunds are approved and processed separately.* | BR-RET-002, BR-PAY-008 | RULE-RET-007 | System | Must Have, R1 | Derived · payment-dependent | UBD-21 | FT |
| SRS-RET-008 | **Return and refund history.** The system shall keep for each order and customer the history of returns and refunds and the stage each has reached. *Rationale: Selected return tracking.* | BR-RET-007 | RULE-RET-008, RULE-REF-014 | Customer Support Representative (STK-06) | Should Have, R1 | Selected — Pending Formal Business Approval | — | FT |

### 14.10 Payment Capability and Refunds

The detailed payment and currency policies are deferred (SEL-42). The requirements below fix the capability boundaries and the integrity obligations that hold whatever provider is chosen. No gateway, instrument, callback design, settlement process, retry schedule, or expiry mechanism is chosen. Requirements whose content waits on a deferred decision are marked Deferred or Conditional and listed in [Section 25.2](#252-payment-dependent-requirements).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-RET-009 | **Refund request.** The system shall let authorized staff raise a refund request against an order and its payment, recording the requester and reason. *Rationale: Refunds follow a controlled path.* | BR-PAY-008 | RULE-REF-004, RULE-REF-014 | Customer Support Representative (STK-06) | Must Have, R1 | Established Baseline · payment-dependent | UBD-21 | FT |
| SRS-RET-010 | **Refund approval.** The system shall move a refund to approved only by an authorized approver who did not request it and within the refundable amount. *Rationale: Refund approval is confirmed.* | BR-RET-003, BR-SEC-008 | RULE-REF-001, RULE-REF-002, RULE-REF-005 | Authorized staff (roles per UBD-27) | Must Have, R1 | Established Baseline · payment-dependent | UBD-44, SRS-SEC-007; via rules: UBD-27 | FT, ST |
| SRS-RET-011 | **Refund execution.** The system shall allow an approved refund to be executed only by an authorized person other than its approver and shall record it against the original order and payment. *Rationale: Approval and execution are separate.* | BR-RET-004 | RULE-REF-002, RULE-REF-004 | Accountant (STK-05) | Must Have, R1 | Established Baseline · payment-dependent | UBD-21, UBD-11; via rules: UBD-27, UBD-44 | FT, ST |
| SRS-RET-012 | **Refundable amount.** The system shall calculate the refundable amount as the amount paid less refunds completed and refunds approved or in process, and shall reject a refund above it. *Rationale: Refunds never exceed what was paid.* | BR-RET-008, BR-PAY-008 | RULE-REF-005, RULE-REF-006, RULE-PRI-015 | System | Must Have, R1 | Derived · payment-dependent | — | FT, DI |
| SRS-RET-013 | **Duplicate refund requests.** The system shall identify a second refund request for the same amount and reason before approval and shall not pay it twice. *Rationale: Duplicate refunds must be prevented.* | BR-RET-008 | RULE-REF-010 | System | Must Have, R1 | Derived · payment-dependent | — | FT, DI |
| SRS-RET-014 | **Refund completion.** The system shall mark a refund completed only when the return of the money is confirmed and shall treat a failed refund as still owed, to be executed again without a second approval. *Rationale: Approved does not mean refunded.* | BR-RET-004 | RULE-REF-008, RULE-REF-009 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-21, UBD-11 | FT |
| SRS-RET-015 | **Refund method, currency, and amount rules.** The system shall apply the refund method, currency, timing, partial refund, and delivery-charge treatment that the business approves. *Rationale: Refund policies are deferred (SEL-42).* | BR-PAY-008, BR-RET-004 | RULE-REF-007, RULE-REF-011, RULE-REF-012, RULE-CUR-015 | Accountant (STK-05) | Must Have, R1 | Deferred · payment-dependent | UBD-21, UBD-11, UBD-14 | FT, IT |
| SRS-PAY-001 | **Approved payment methods.** The system shall accept payment only by online payment, by cash on delivery for delivery orders, or by payment at pickup for pickup orders. *Rationale: Confirmed payment methods (CON-05).* | BR-PAY-001, BR-PAY-002, BR-PAY-003 | RULE-PAY-001 | System | Must Have, R1 | Established Baseline · payment-dependent | UBD-11 | FT |
| SRS-PAY-002 | **Online payment capability.** The system shall let a customer pay online for an order through the payment provider the business selects. *Rationale: Online payment is confirmed; the provider and instruments are deferred.* | BR-PAY-001 | RULE-PAY-001, RULE-PAY-019 | Customer (STK-09) | Must Have, R1 | Deferred · payment-dependent | UBD-11, UBD-10, SRS-INT-001 | IT, ST |
| SRS-PAY-003 | **Payment verification.** The system shall treat an online payment as successful only after verifying it against the payment provider's authoritative record, and never on a customer-facing result or device report. *Rationale: Payment success rests on verification.* | BR-PAY-004 | RULE-PAY-002, RULE-PAY-003 | System | Must Have, R1 | Established Baseline · payment-dependent | UBD-11 | IT, ST |
| SRS-PAY-004 | **Payment attempt records.** The system shall record every payment attempt and its outcome against its order, with a unique transaction identifier belonging to that order only. *Rationale: Every attempt is traceable.* | BR-PAY-005 | RULE-PAY-004, RULE-PAY-005 | System | Must Have, R1 | Established Baseline · payment-dependent | — | FT, DI |
| SRS-PAY-005 | **Amount and currency check.** The system shall accept a payment as paying an order only when its verified amount and currency equal the amount due and the order currency. *Rationale: Prevents mismatched payments.* | BR-PAY-004, BR-CUR-007 | RULE-PAY-006 | System | Must Have, R1 | Conditional · payment-dependent | UBD-10 | FT, IT |
| SRS-PAY-006 | **Payment lifecycle.** The system shall manage each order's payment through the states of SM-03, separately from the order and fulfillment states, and shall reject prohibited transitions. *Rationale: Payment state is independent.* | BR-PAY-006 | RULE-PAY-012, RULE-ORD-009 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-11, UBD-15 | FT |
| SRS-PAY-007 | **No duplicate charge.** The system shall prevent a customer from being charged more than once for the same order. *Rationale: Duplicate payment prevention is confirmed.* | BR-PAY-007 | RULE-PAY-008 | System | Must Have, R1 | Established Baseline · payment-dependent | UBD-11 | IT, DI |
| SRS-PAY-008 | **Duplicate confirmations.** The system shall apply a confirmation received more than once for the same payment only once to the order, stock, and financial records. *Rationale: A confirmation takes effect once.* | BR-PAY-007 | RULE-PAY-009 | System | Must Have, R1 | Derived · payment-dependent | — | IT, DI |
| SRS-PAY-009 | **Failed or abandoned payment.** The system shall, when an online payment fails or is abandoned, not treat the order as paid and tell the customer what they can do. *Rationale: Customers must know the outcome.* | BR-PAY-009 | RULE-PAY-010, RULE-NOT-003 | Customer (STK-09) | Must Have, R1 | Derived · payment-dependent | UBD-15; via rules: UBD-25 | FT, IT |
| SRS-PAY-010 | **Payment retry.** The system shall let a customer retry payment for the same open unpaid online order without creating a second order, as the selected provider allows. *Rationale: Retry depends on the provider.* | BR-PAY-009 | RULE-PAY-011 | Customer (STK-09) | Must Have, R1 | Deferred · payment-dependent | UBD-15, UBD-11 | IT |
| SRS-PAY-011 | **Payment expiry.** The system shall expire an online order that remains unpaid at the end of the reservation period, provided the payment provider can work within that period. *Rationale: 15-minute period selected conditionally (SEL-08).* | BR-PAY-009 | RULE-PAY-013, RULE-RSV-009 | System | Must Have, R1 | Conditional · payment-dependent | UBD-15, UBD-11 | FT, IT |
| SRS-PAY-012 | **Pending payments hold release.** The system shall not prepare or release an order to be paid online while its payment is pending or unverified. *Rationale: Goods are not released unpaid.* | BR-PAY-004 | RULE-PAY-012, RULE-PAY-017 | System | Must Have, R1 | Derived · payment-dependent | — | FT |
| SRS-PAY-013 | **Offline payment recording.** The system shall let the person who collected cash on delivery or payment at pickup record the collection against the order. *Rationale: Offline payments are recorded by the collector.* | BR-PAY-012, BR-ADM-005 | RULE-PAY-014, RULE-PAY-016 | Authorized staff (roles per UBD-27) | Must Have, R1 | Conditional · payment-dependent | UBD-19, UBD-47 | FT |
| SRS-PAY-014 | **Cash handover recording.** The system shall let authorized staff record the handover of collected cash to the business and the person who received it. *Rationale: Cash must be accounted for.* | BR-PAY-012 | RULE-DLV-010, RULE-FIN-003 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-19, UBD-46 | FT |
| SRS-PAY-015 | **Payments outside the normal course.** The system shall record a late, over-, under-, or reversed payment as a financial exception and resolve it under the procedure the business approves. *Rationale: Resolution policy is deferred (UBD-57).* | BR-PAY-004, BR-PAY-010 | RULE-PAY-007, RULE-PAY-018, RULE-RSV-015 | Accountant (STK-05) | Must Have, R1 | Deferred · payment-dependent | UBD-57, UBD-11; via rules: UBD-15 | FT, IT |
| SRS-PAY-016 | **Financial traceability.** The system shall make every payment and refund traceable to its order, time, method, currency, and the person or source that recorded it. *Rationale: Financial traceability is confirmed.* | BR-PAY-011 | RULE-PAY-020, RULE-REF-004 | System | Must Have, R1 | Established Baseline · payment-dependent | — | DI, IN |
| SRS-PAY-017 | **Payment reconciliation.** The system shall let the Accountant match payments received and refunds made against orders for online payments, cash on delivery, and payments at pickup, and record unmatched items as exceptions. *Rationale: Reconciliation across all routes.* | BR-PAY-010, BR-RPT-009 | RULE-FIN-001, RULE-FIN-002, RULE-FIN-004 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-46, UBD-10 | FT, BAT |
| SRS-PAY-018 | **Reconciliation does not rewrite records.** The system shall record reconciliation outcomes and corrections as new entries without changing any order, payment, or refund record. *Rationale: Records are never rewritten.* | BR-PAY-010 | RULE-FIN-010, RULE-FIN-004 | System | Must Have, R1 | Derived · payment-dependent | — | DI |
| SRS-PAY-019 | **Cash collected against handed over.** The system shall compare, for each person who collects cash, the amount recorded as collected with the amount recorded as handed over and show differences. *Rationale: Cash discrepancies must surface.* | BR-PAY-012, BR-PAY-010 | RULE-FIN-003, RULE-AUT-009 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-19, UBD-46 | FT |
| SRS-PAY-020 | **Settlement and provider fees.** The system shall record amounts settled by the payment provider and any fees it deducts separately from the amount the customer paid. *Rationale: Settlement procedures are deferred.* | BR-PAY-010 | RULE-FIN-006, RULE-CUR-016 | Accountant (STK-05) | Must Have, R1 | Deferred · payment-dependent | UBD-10, UBD-11 | IT |
| SRS-PAY-021 | **Distinct financial figures.** The system shall record and report order value, amount collected, amount settled, amount refunded, and outstanding balance as distinct figures. *Rationale: Financial figures must not be confused.* | BR-PAY-010, BR-PAY-011 | RULE-FIN-005, RULE-PRI-015, RULE-DAT-008, RULE-FIN-007 | Accountant (STK-05) | Must Have, R1 | Derived · payment-dependent | UBD-59 | DI |
| SRS-PAY-022 | **Tax and invoice records.** The system shall record taxes and issue invoices or receipts as the approved tax and invoice requirements specify. *Rationale: Tax and invoicing are deferred (SEL-38).* | BR-SAL-008 | RULE-FIN-009, RULE-PRI-013 | Accountant (STK-05) | Must Have, R1 | Deferred · payment-dependent | UBD-22, UBD-23 | IN, FT |

### 14.11 Currency Management

Prices are set in USD and KHR prices are converted from them (CON-13). The exchange rate source, update frequency, rounding, transaction, settlement, and refund currencies are deferred. No exchange rate is assumed.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-CUR-001 | **USD price per SKU.** The system shall hold the price of every SKU in USD and shall reject a negative price. *Rationale: USD base pricing (CON-13).* | BR-CUR-001, BR-ADM-002 | RULE-PRI-001, RULE-PRI-003, RULE-SKU-007 | Administrator (STK-02) | Must Have, R1 | Established Baseline · payment-dependent | — | FT |
| SRS-CUR-002 | **Price change control.** The system shall allow only authorized staff to change a price, recording who, when, the previous price, and the new price. *Rationale: Price changes are controlled.* | BR-SEC-005, BR-SEC-007 | RULE-PRI-004 | Administrator (STK-02) | Must Have, R1 | Established Baseline · payment-dependent | UBD-27 | FT, ST |
| SRS-CUR-003 | **Prices not retroactive.** The system shall apply a price change only to orders placed after it. *Rationale: Price changes do not alter placed orders.* | BR-SAL-005, BR-ORD-007 | RULE-PRI-005 | System | Must Have, R1 | Established Baseline · payment-dependent | — | DI |
| SRS-CUR-004 | **Supported currencies.** The system shall record and present monetary amounts only in USD and KHR. *Rationale: USD and KHR are supported (CON-04).* | BR-CUR-007, BR-CUR-005 | RULE-CUR-001 | System | Must Have, R1 | Established Baseline · payment-dependent | — | FT |
| SRS-CUR-005 | **KHR derived from USD.** The system shall derive every KHR price from the USD price at the exchange rate in force and shall not hold independent KHR prices. *Rationale: KHR prices are converted (CON-13).* | BR-CUR-002 | RULE-CUR-002 | System | Must Have, R1 | Established Baseline · payment-dependent | UBD-09 | FT, DI |
| SRS-CUR-006 | **One controlled rate.** The system shall hold exactly one exchange rate in force, greater than zero, changed only by authorized staff with the change recorded. *Rationale: Controlled exchange rate.* | BR-CUR-003, BR-SEC-007 | RULE-CUR-003, RULE-CUR-004, RULE-CUR-006 | Accountant (STK-05) | Must Have, R1 | Conditional · payment-dependent | UBD-07, UBD-08; via rules: UBD-27 | FT, ST |
| SRS-CUR-007 | **No KHR without a valid rate.** The system shall show and charge no KHR amount while no valid rate is in force. *Rationale: Conversion requires a valid rate.* | BR-CUR-003 | RULE-CUR-006 | System | Must Have, R1 | Derived · payment-dependent | — | FT |
| SRS-CUR-008 | **Rate source and frequency.** The system shall obtain or accept the exchange rate from the source and at the frequency the business approves. *Rationale: Rate source and frequency are deferred.* | BR-CUR-003 | RULE-CUR-005 | Accountant (STK-05) | Must Have, R1 | Deferred · payment-dependent | UBD-07, UBD-08 | IT |
| SRS-CUR-009 | **Consistent conversion and rounding.** The system shall apply the same rate, conversion method, and approved rounding rule wherever an amount is converted at a given time. *Rationale: Rounding is deferred.* | BR-CUR-004, BR-CUR-009 | RULE-CUR-008, RULE-CUR-009 | System | Must Have, R1 | Deferred · payment-dependent | UBD-09 | DI |
| SRS-CUR-010 | **Currency stated with every amount.** The system shall record every monetary amount together with its currency. *Rationale: Every amount has a currency.* | BR-CUR-007 | RULE-CUR-010 | System | Must Have, R1 | Established Baseline · payment-dependent | — | DI |
| SRS-CUR-011 | **Exact monetary arithmetic.** The system shall perform monetary calculations exactly, without approximate arithmetic. *Rationale: Monetary calculations must be exact.* | BR-CUR-008 | RULE-PRI-016 | System | Must Have, R1 | Established Baseline · payment-dependent | — | DI, AN |
| SRS-CUR-012 | **Rate preserved with transactions.** The system shall keep the exchange rate applied with each order and with any payment or refund converted between currencies. *Rationale: Applied rates are preserved.* | BR-CUR-006, BR-ORD-007 | RULE-CUR-013, RULE-CUR-007 | System | Must Have, R1 | Established Baseline · payment-dependent | — | DI |
| SRS-CUR-013 | **Transaction and payment currency.** The system shall fix each order's currency at placement and accept payments only in currencies approved for the payment method. *Rationale: Transaction currency selection is deferred.* | BR-CUR-005, BR-CUR-007 | RULE-CUR-011, RULE-CUR-012, RULE-CUR-018 | System | Must Have, R1 | Deferred · payment-dependent | UBD-10, UBD-11, UBD-54 | FT, IT |
| SRS-CUR-014 | **Currencies not mixed in reports.** The system shall state the currency of every reported figure and shall not add amounts in different currencies unless the conversion and rate are stated. *Rationale: Reports must be interpretable.* | BR-CUR-007, BR-RPT-003 | RULE-CUR-017 | Accountant (STK-05) | Must Have, R1 | Derived · payment-dependent | UBD-59 | FT |

### 14.12 Supplier and Goods Receiving

Release 1 provides basic receiving without purchase orders (BR-SUP-002). Supplier records are Release 2 (BR-SUP-001); purchase cost, procurement history, supplier–product relationships, and purchase orders are later-release business requirements with no SRS requirement yet (Section 7.4).

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-SUP-001 | **Receiving without purchase orders.** The system shall let authorized staff record goods received into stock without a purchase order existing in the platform. *Rationale: Basic receiving at launch.* | BR-SUP-002, BR-INV-007 | RULE-SUP-001 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | — | FT |
| SRS-SUP-002 | **Verified receipt.** The system shall add received goods to sellable online stock only after staff record their counted quantity and condition, recording units found damaged as damaged stock. *Rationale: Receipts reflect what was counted.* | BR-INV-007 | RULE-INV-011, RULE-SUP-003 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-SUP-003 | **Receipt record.** The system shall record for every goods receipt what was received, how many, the source, when, and who received it. *Rationale: Received stock must be traceable.* | BR-SUP-003, BR-INV-007 | RULE-SUP-002 | Inventory Manager (STK-03) | Should Have, R1 | Proposed | — | FT |
| SRS-SUP-004 | **Receiving discrepancies.** The system shall record with the receipt any difference between the counted quantity and the quantity the supplier stated. *Rationale: Discrepancies must be kept.* | BR-INV-007 | RULE-SUP-004 | Inventory Manager (STK-03) | Must Have, R1 | Proposed | — | FT |
| SRS-SUP-005 | **Receipt takes effect once.** The system shall increase stock once for one delivery of goods and correct a receipt only by a further recorded entry. *Rationale: A receipt takes effect once.* | BR-INV-007 | RULE-SUP-005, RULE-SUP-006 | System | Must Have, R1 | Derived | — | DI |
| SRS-SUP-006 | **Supplier records.** The system shall let authorized staff maintain supplier records. *Rationale: Release 2 capability.* | BR-SUP-001 | RULE-SUP-007 | Inventory Manager (STK-03) | Should Have, R2 | Proposed | — | FT |

### 14.13 Administration Dashboard

The dashboard serves staff according to their roles; not every staff member has unrestricted access. Navigation and screens are left to design.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-ADM-001 | **Single administration application.** The system shall provide one Administration Dashboard, separate from the Customer Storefront, through which authorized staff operate the online business. *Rationale: Staff work from one secure application.* | BR-ADM-001 | RULE-AUT-001 | Authorized staff (roles per UBD-27) | Must Have, R1 | Established Baseline | via rules: UBD-27 | IN, DM |
| SRS-ADM-002 | **Product administration.** The system shall let authorized staff create and maintain products, categories, variants, prices, and images. *Rationale: Catalog administration.* | BR-ADM-002 | RULE-CAT-001, RULE-PRI-004 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Established Baseline | via rules: UBD-27 | FT |
| SRS-ADM-003 | **Inventory administration.** The system shall let authorized staff view stock and carry out receiving, transfers, adjustments, and reconciliation. *Rationale: Inventory administration.* | BR-ADM-003 | RULE-INV-015, RULE-INV-023 | Inventory Manager (STK-03) | Must Have, R1 | Established Baseline | via rules: UBD-45, UBD-61 | FT |
| SRS-ADM-004 | **Order administration.** The system shall let authorized staff find, review, and progress orders through their permitted transitions. *Rationale: Order administration.* | BR-ADM-004 | RULE-ORD-008 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | — | FT |
| SRS-ADM-005 | **Payment administration.** The system shall let authorized staff view payments, record offline payments, and manage refunds within their authority. *Rationale: Payment administration.* | BR-ADM-005 | RULE-PAY-016, RULE-REF-001 | Accountant (STK-05) | Must Have, R1 | Established Baseline | UBD-44; via rules: UBD-19, UBD-47 | FT |
| SRS-ADM-006 | **Fulfillment administration.** The system shall let authorized staff manage delivery and pickup from preparation to completion. *Rationale: Fulfillment administration.* | BR-ADM-006 | RULE-DLV-005, RULE-PUP-009 | Order Manager (STK-04) | Must Have, R1 | Established Baseline | via rules: UBD-12 | FT |
| SRS-ADM-007 | **Customer administration.** The system shall let authorized staff find and view customer records needed to support customers, and record staff corrections to personal information. *Rationale: Support needs customer records.* | BR-ADM-007 | RULE-AUT-010, RULE-DAT-004 | Customer Support Representative (STK-06) | Should Have, R1 | Proposed | UBD-29; via rules: UBD-27 | FT |
| SRS-ADM-008 | **Business settings.** The system shall let authorized staff maintain the business information and operating values the platform relies on, recording each change and who made it. *Rationale: Settings drive behaviour.* | BR-ADM-009 | RULE-AUT-013 | Administrator (STK-02) | Should Have, R1 | Proposed | UBD-27 | FT |
| SRS-ADM-009 | **Operational overview.** The system shall give the Business Owner and managers an overview of current orders, stock, payments, and outstanding exceptions. *Rationale: Oversight at a glance. Proposed content in FR-ADM-002.* | BR-ADM-010 | — | Business Owner (STK-01) | Should Have, R1 | Proposed | — | FT, BAT |
| SRS-ADM-010 | **Responsive dashboard.** The system shall present the Administration Dashboard so that it adapts to the screen sizes staff use. *Rationale: Selected responsive dashboard (SEL-35). Classification: non-functional; elaborated by NFR-USA-002.* | BR-ADM-011 | — | Authorized staff (roles per UBD-27) | Should Have, R1 | Selected — Pending Formal Business Approval | UBD-52 | DM, FT |
| SRS-ADM-011 | **Staff alerts.** The system shall alert responsible staff to events that need their action, including order exceptions, failed notifications, failed deliveries, and pending approvals. *Rationale: Staff must act on exceptions.* | BR-NOT-008 | RULE-NOT-011, RULE-NOT-008 | Authorized staff (roles per UBD-27) | Should Have, R1 | Proposed | via rules: UBD-25 | FT |

### 14.14 Staff Authorization and Governance

The requirements are in [Section 19](#19-security-and-authorization-requirements).

### 14.15 Customer Support

Support is through a contact form and the contact channels the business configures (SEL-31). No live chat or ticketing integration is required.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-CUS-017 | **Contact form.** The system shall provide a contact form through which a customer can send an inquiry to the business, optionally identifying an order. *Rationale: Selected support channel (SEL-31).* | BR-CUS-009 | RULE-CUS-013 | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-CUS-018 | **Configurable contact channels.** The system shall publish the business contact channels that authorized staff configure, without a live chat facility. *Rationale: Selected support model (SEL-31).* | BR-CUS-009 | RULE-CUS-013 | Administrator (STK-02) | Must Have, R1 | Selected — Pending Formal Business Approval | — | FT |
| SRS-CUS-019 | **Inquiry handling.** The system shall let authorized support staff find an inquiry, the related customer and order, and record the actions taken and the outcome. *Rationale: Staff must record what was done.* | BR-CUS-009, BR-ADM-007 | RULE-CUS-013, RULE-AUT-010 | Customer Support Representative (STK-06) | Must Have, R1 | Established Baseline | UBD-27 | FT |

### 14.16 Notifications

Registered customers see notifications in their account; all customers receive external notifications through the channels the business configures (SEL-32). No channel or provider is selected.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NOT-001 | **Order confirmation notification.** The system shall notify the customer when their order is accepted. *Rationale: Confirmed notification.* | BR-NOT-001 | RULE-NOT-001 | System | Must Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-NOT-002 | **Payment confirmation notification.** The system shall notify the customer when a payment for their order is confirmed, where applicable. *Rationale: Confirmed notification.* | BR-NOT-002 | RULE-NOT-002 | System | Should Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-NOT-003 | **Order status notifications.** The system shall notify the customer of the order status changes defined in FR-NOT-003. *Rationale: Confirmed notification; "significant changes" defined in Version 1.1 (Section 30, finding 10).* | BR-NOT-003 | RULE-NOT-004 | System | Should Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-NOT-004 | **Delivery notifications.** The system shall notify the customer when their order is out for delivery and when it is delivered. *Rationale: Confirmed notification.* | BR-NOT-004 | RULE-NOT-005 | System | Should Have, R1 | Established Baseline | UBD-25, UBD-12 | FT |
| SRS-NOT-005 | **Ready-for-pickup notification.** The system shall notify the customer when a pickup order is ready, stating where and when to collect and how to present the pickup code. *Rationale: Ready-for-pickup notification is confirmed.* | BR-FUL-009, BR-NOT-005 | RULE-PUP-005 | System | Must Have, R1 | Established Baseline | UBD-25, UBD-33 | FT |
| SRS-NOT-006 | **Refund notification.** The system shall notify the customer when a refund is made. *Rationale: Confirmed notification.* | BR-NOT-007 | RULE-REF-013 | System | Must Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-NOT-007 | **In-app notifications.** The system shall show registered customers their order notifications within their storefront account. *Rationale: Selected in-app notifications (SEL-32).* | BR-NOT-009 | RULE-NOT-010 | Registered customer (STK-09) | Should Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-25 | FT |
| SRS-NOT-008 | **External notifications.** The system shall send customer notifications, to guests and registered customers alike, through the external channels the business configures. *Rationale: External channels are not selected.* | BR-NOT-009, BR-CUS-007 | RULE-NOT-010, RULE-GST-007 | System | Should Have, R1 | Conditional | UBD-25, SRS-INT-002 | IT |
| SRS-NOT-009 | **Notification language.** The system shall send each notification in the language kept with the order or chosen by the customer, with consistent wording. *Rationale: Localized communication.* | BR-LOC-008, BR-CUS-007 | RULE-LOC-006, RULE-LOC-007 | System | Must Have, R1 | Established Baseline | UBD-25 | FT |
| SRS-NOT-010 | **One notification per event.** The system shall send one customer notification for a business event even if the event is processed more than once. *Rationale: Repeated events must not repeat messages.* | BR-NOT-003 | RULE-NOT-006 | System | Should Have, R1 | Proposed | — | FT |
| SRS-NOT-011 | **Notification failure independence.** The system shall not invalidate, reverse, or alter an order, payment, or refund because a notification failed. *Rationale: Notification failure does not corrupt transactions.* | BR-NOT-008, BR-NOT-001 | RULE-NOT-007 | System | Must Have, R1 | Derived | — | FT, IT |
| SRS-NOT-012 | **Failed notifications visible.** The system shall record a notification that could not be sent and show it to staff, retrying it as the approved policy specifies. *Rationale: Staff can contact the customer another way.* | BR-NOT-008 | RULE-NOT-008 | Authorized staff (roles per UBD-27) | Should Have, R1 | Conditional | UBD-25 | FT |
| SRS-NOT-013 | **Notification content minimization.** The system shall include in a notification no more personal or payment information than its purpose needs. *Rationale: Privacy-aware messaging.* | BR-SEC-003 | RULE-NOT-012 | System | Must Have, R1 | Derived | — | IN, ST |
| SRS-NOT-014 | **Transactional and marketing separation.** The system shall send order messages only for the order concerned and shall not send marketing messages on the strength of an order alone. *Rationale: Legal obligations are unresolved.* | BR-CUS-005 | RULE-NOT-009 | System | Must Have, R1 | Proposed | UBD-29 | IN |

### 14.17 Reporting and Analytics

The requirements are in [Section 23](#23-reporting-and-audit-requirements).

### 14.18 Localization

The requirements are in [Section 21](#21-localization-and-accessibility-requirements).

---

## 15. High-Level Non-Functional Requirements

Measurable targets will be set in the non-functional requirements document. Where a target is needed but no business data exists, the requirement says so and depends on the decision that would supply it (UBD-34 for volume; UBD-48 for technical ownership). No response time, throughput, concurrency, uptime, recovery point, or recovery time is invented here.

### 15.1 Security

Recognized application security principles are used as guidance. No conformance with OWASP or any other standard is claimed.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-001 | **Credential protection.** The system shall store passwords only in a non-reversible protected form and shall never display or record them in readable form. *Rationale: Secure credential handling.* | BR-CUS-001, BR-SEC-003 | RULE-CUS-002 | System | Must Have, R1 | Derived | — | ST |
| SRS-NFR-002 | **Session security.** The system shall protect customer and staff sessions against hijacking, end them on sign-out, and end inactive sessions. *Rationale: Session security.* | BR-SEC-003, BR-SEC-010 | RULE-CUS-004 | System | Must Have, R1 | Derived | — | ST |
| SRS-NFR-003 | **Input validation.** The system shall validate all input at the server before acting on it and reject malformed input. *Rationale: Prevents injection and tampering.* | BR-SEC-003, BR-SAL-005 | RULE-PRI-002 | System | Must Have, R1 | Derived | — | ST |
| SRS-NFR-004 | **Server-side authority.** The system shall enforce prices, stock, permissions, and state transitions on the server and shall not accept them from a client. *Rationale: Business rules are applied by the backend (BP-01).* | BR-SAL-005, BR-SEC-001 | RULE-PRI-002, RULE-PAY-003 | System | Must Have, R1 | Established Baseline | — | ST |
| SRS-NFR-005 | **Protection at rest.** The system shall protect stored customer personal information and financial records against unauthorized access. *Rationale: Sensitive data protection.* | BR-SEC-003, BR-SEC-004 | RULE-AUT-010 | System | Must Have, R1 | Derived | via rules: UBD-27 | ST, IN |
| SRS-NFR-006 | **Secure communication.** The system shall encrypt all communication between users and the system and between the system and external services. *Rationale: Secure communication.* | BR-SEC-003, BR-SEC-004 | — | System | Must Have, R1 | Derived | — | ST |
| SRS-NFR-007 | **Administrative access protection.** The system shall protect Administration Dashboard access more strongly than customer access, with the mechanism decided in security design. *Rationale: Staff accounts control money and stock.* | BR-SEC-001, BR-SEC-005 | RULE-AUT-001 | System | Must Have, R1 | Proposed | via rules: UBD-27 | ST |
| SRS-NFR-008 | **Abuse prevention.** The system shall limit repeated failed attempts at sign-in, guest order verification, and pickup code verification. *Rationale: Guessing must not reveal orders or accounts.* | BR-SEC-010, BR-CUS-008 | RULE-GST-005, RULE-PUP-013 | System | Must Have, R1 | Derived | — | ST |
| SRS-NFR-009 | **Security event visibility.** The system shall record security-relevant events, including failed sign-ins, refused operations, and failed verifications, and make them visible to authorized reviewers. *Rationale: Security events must be visible.* | BR-SEC-006 | RULE-AUT-011 | Platform operations (STK-14) | Must Have, R1 | Derived | UBD-48 | ST |
| SRS-NFR-010 | **Payment instrument data.** The system shall not store customers' payment card or account credentials, leaving them to the selected payment provider. *Rationale: Proposed pending provider selection.* | BR-SEC-004 | RULE-PAY-019 | System | Must Have, R1 | Proposed · payment-dependent | UBD-11 | ST, IN |

### 15.2 Performance

The performance-sensitive operations are catalog browsing, product search, checkout, order placement, stock reservation, administrative search, and reporting. Their targets are **pending workload and business validation**.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-011 | **Performance-sensitive operations.** The system shall meet the response-time and throughput targets to be set for catalog browsing, search, checkout, order placement, reservation, administrative search, and reporting. *Rationale: Targets await workload data (UBD-34).* | BR-SAL-001, BR-ADM-004 | — | System | Must Have, R1 | Conditional | UBD-34 | PT |
| SRS-NFR-012 | **Reporting isolation.** The system shall produce reports without delaying order placement or reservation. *Rationale: Reports must not slow sales.* | BR-RPT-001, BR-SAL-001 | — | System | Must Have, R1 | Proposed | — | PT |

### 15.3 Reliability

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-013 | **Atomic order placement.** The system shall create an order, its reservations, and its related records together or not at all. *Rationale: Placement leaves no partial records.* | BR-ORD-001, BR-INV-004 | RULE-CHK-014, RULE-RSV-004 | System | Must Have, R1 | Derived | via rules: UBD-56 | DI |
| SRS-NFR-014 | **Safe repetition.** The system shall produce one business effect from repeated submission of the same order, payment confirmation, state transition, goods receipt, or notification event. *Rationale: Duplicate requests must not duplicate effects.* | BR-SAL-011, BR-PAY-007 | RULE-CHK-011, RULE-PAY-009, RULE-SUP-006, RULE-NOT-006 | System | Must Have, R1 | Derived | — | DI, IT |
| SRS-NFR-015 | **Recovery from interruption.** The system shall leave each business operation either completed or not started after an interruption and shall let the user find out which. *Rationale: Interrupted operations must be resolvable (EXC-19).* | BR-SAL-001 | RULE-CHK-013 | System | Must Have, R1 | Derived | — | DI |
| SRS-NFR-016 | **Durable committed records.** The system shall not lose a business record once its creation has been confirmed to a user. *Rationale: Committed records are preserved.* | BR-ORD-006 | RULE-DAT-002 | System | Must Have, R1 | Derived | — | DI |

### 15.4 Availability

Ordering, payment verification, and the staff operations of preparation, dispatch, and pickup are the capabilities whose unavailability stops trade. Availability objectives are needed for them; none is set.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-017 | **Availability objectives.** The system shall meet availability objectives, to be set by the business, for customer ordering and for staff fulfillment operations. *Rationale: No uptime target is set.* | BR-SAL-001, BR-ADM-006 | — | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-34, UBD-48 | AN |

### 15.5 Scalability

The Release 1 scope is one vendor and one inventory location. No distributed or microservice architecture is required.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-018 | **Growth.** The system shall accommodate growth in catalog size, order volume, and staff users without changes to its business rules, within capacity targets to be set. *Rationale: Build for staged growth (OBJ-08).* | BR-SAL-001 | — | System | Must Have, R1 | Conditional | UBD-34 | PT, AN |
| SRS-NFR-019 | **Location as an explicit attribute.** The system shall record stock against an identified inventory location so that a later release can add locations without reinterpreting Release 1 records. *Rationale: Multiple locations are a later option (BR-INV-015).* | BR-INV-001 | RULE-INV-001 | System | Must Have, R1 | Proposed | via rules: UBD-32 | IN |

### 15.6 Maintainability

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-020 | **Configurable business values.** The system shall let authorized staff change the business values the platform depends on, such as categories, contact channels, service area, estimates, stock thresholds, and approval arrangements, without software change. *Rationale: Many values are still undecided.* | BR-ADM-009, BR-CUS-009, BR-FUL-015, BR-CAT-002 | RULE-AUT-013 | Administrator (STK-02) | Must Have, R1 | Derived | via rules: UBD-27 | FT, IN |
| SRS-NFR-021 | **Separable responsibilities.** The system shall keep catalog, inventory, order, payment, fulfillment, customer, and administration responsibilities separable so that a change in one can be made and tested without unintended effects in another. *Rationale: Maintainability.* | — | — | System | Should Have, R1 | Proposed | — | IN, AN |
| SRS-NFR-022 | **Rule traceability in implementation.** The system shall implement each business rule so that it can be traced to the SRS requirements and BA-005 rules it satisfies. *Rationale: Change traceability.* | — | — | System | Should Have, R1 | Proposed | — | IN |
| SRS-NFR-023 | **Testability.** The system shall allow its business behaviour to be tested without production data and without live external providers. *Rationale: Verification without live payments.* | — | — | System | Should Have, R1 | Proposed | — | IN, DM |
| SRS-NFR-024 | **Staff and operations documentation.** The system shall be delivered with role-based staff guidance sufficient for onboarding and with operations documentation for support. *Rationale: Staff training and post-launch support.* | BR-MIG-008, BR-MIG-010 | — | Platform operations (STK-14) | Must Have, R1 | Proposed | UBD-48 | IN |

### 15.7 Usability

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-025 | **Mobile-first storefront.** The system shall present the Customer Storefront for phones first and make it work on tablets and desktop computers. *Rationale: Selected mobile-first design (SEL-35).* | BR-CUS-016 | — | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | DM, BAT |
| SRS-NFR-026 | **Understandable feedback.** The system shall tell the user the outcome of each action in plain language and, for an error, what they can do next. *Rationale: Customers must recover from errors.* | BR-SAL-001, BR-LOC-004 | RULE-CHK-014 | Customer (STK-09) | Must Have, R1 | Derived | — | FT, BAT |
| SRS-NFR-027 | **Input preserved on error.** The system shall keep the valid information a user has entered when a form is rejected. *Rationale: Error recovery.* | BR-SAL-001 | — | Customer (STK-09) | Must Have, R1 | Proposed | — | FT |

### 15.8 Accessibility

The requirements are in [Section 21.2](#212-accessibility).

### 15.9 Data Integrity

Data integrity requirements are in [Section 17.2](#172-information-integrity-requirements) and the invariants in [Section 18.4](#184-critical-cross-domain-invariants).

### 15.10 Backup and Recovery

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-028 | **Backup.** The system shall back up business data at a frequency that meets the recovery objectives the business sets. *Rationale: No recovery objectives are set.* | BR-ORD-006, BR-INV-006 | RULE-DAT-002 | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-48 | DM |
| SRS-NFR-029 | **Restoration and its verification.** The system shall allow business data to be restored from backup, with restoration tested before launch and periodically afterwards. *Rationale: Backups must be proven.* | BR-ORD-006 | RULE-DAT-002 | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-48 | DM |
| SRS-NFR-030 | **Recovery procedures.** The system shall be supported by documented operational recovery procedures. *Rationale: Operational recovery.* | BR-MIG-010 | — | Platform operations (STK-14) | Should Have, R1 | Proposed | UBD-48 | IN |

### 15.11 Observability

Monitoring tools and infrastructure are not chosen.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-038 | **Operational logging.** The system shall record application errors and operational events with enough context, such as the order reference, to trace a failed business operation. *Rationale: Failed operations must be traceable.* | BR-ORD-010, BR-SEC-006 | RULE-AUD-001 | Platform operations (STK-14) | Must Have, R1 | Derived | — | IN, IT |
| SRS-NFR-039 | **Critical failure alerts.** The system shall alert platform operations to critical business failures, including failed reservations, payment verification failures, and notification failures. *Rationale: Critical failures need attention.* | BR-NOT-008 | RULE-NOT-011 | Platform operations (STK-14) | Should Have, R1 | Proposed | UBD-48 | IT |
| SRS-NFR-040 | **Privacy-aware logging.** The system shall exclude passwords, payment instrument data, and unnecessary personal information from logs. *Rationale: Privacy-aware logging.* | BR-SEC-003 | RULE-AUD-006, RULE-NOT-012 | System | Must Have, R1 | Derived | via rules: UBD-29 | ST, IN |

### 15.12 Privacy

Privacy obligations are distributed where they apply: data minimization (SRS-CUS-021), restricted access (SRS-SEC-012, SRS-SEC-014), privacy-aware notifications, audit records, and logs (SRS-NOT-013, SRS-SEC-021, SRS-NFR-040), and retention subject to policy (SRS-DAT-005, SRS-DAT-006). Retention periods are not invented; they depend on legal and business review (UBD-29).

---

## 16. External Interface Requirements

### 16.1 User Interfaces

| Interface | Users | Required interactions | Constraints |
|---|---|---|---|
| Customer Storefront | Guest and registered customers (STK-09) | Browse, search, filter, sort, view products; manage a cart; check out; view and track orders; request cancellation or return; verify a guest order; contact the business; manage an account | Khmer by default with English switching (Section 21); mobile-first (SRS-NFR-025); WCAG 2.2 AA target (Section 21.2) |
| Administration Dashboard | Authorized staff (STK-01 to STK-06, STK-10 where decided) | Operate catalog, stock, orders, fulfillment, payments, refunds, returns, support, settings, staff accounts, reports, and audit review, within role permissions | English initially, localization-ready; responsive; role-based (Section 19) |

No screen, layout, or component is specified.

### 16.2 Software Interfaces

| Interface | Need | Status |
|---|---|---|
| Payment provider | Mandatory for online payment | Provider not selected (UBD-11); deferred |
| Notification channel providers | Mandatory for external notifications | Channels not selected (UBD-25); conditional |
| Contact verification | Mandatory for guest verification and account recovery | Mechanism not finalized; conditional |
| Media storage | Mandatory for product images | Proposed technology only |
| Third-party delivery providers | Optional, Release 2 | UBD-12 |

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-INT-001 | **Payment provider interface.** The system shall exchange payment initiation, verification, and refund information with the payment provider the business selects, through an authenticated and encrypted interface. *Rationale: The provider is not selected (SEL-42).* | BR-PAY-001, BR-PAY-004, BR-RET-004 | RULE-PAY-002, RULE-PAY-019 | System | Must Have, R1 | Deferred · payment-dependent | UBD-11, UBD-10 | IT, ST |
| SRS-INT-002 | **Notification channel interface.** The system shall send external customer notifications through the channel providers the business configures. *Rationale: Channels are not selected.* | BR-NOT-009, BR-CUS-007 | RULE-NOT-010 | System | Should Have, R1 | Conditional | UBD-25 | IT |
| SRS-INT-003 | **Contact verification mechanism.** The system shall verify a person's control of a contact detail through a secure mechanism, used for guest order verification and account recovery. *Rationale: The mechanism is not finalized (SEL-29).* | BR-CUS-008, BR-CUS-001 | RULE-GST-006, RULE-CUS-005 | System | Must Have, R1 | Conditional | UBD-25 | IT, ST |
| SRS-INT-004 | **Media storage.** The system shall store product images and serve them to the Customer Storefront and the Administration Dashboard. *Rationale: Products are presented with images.* | BR-CAT-006 | RULE-CAT-006 | System | Must Have, R1 | Proposed | via rules: UBD-41 | IT |
| SRS-INT-005 | **External service failure.** The system shall handle the unavailability of an external service without leaving partial business records and shall make the failure visible to staff. *Rationale: External failures must not corrupt records.* | BR-NOT-008, BR-PAY-004 | RULE-NOT-007, RULE-CHK-014 | System | Must Have, R1 | Derived | — | IT |
| SRS-INT-006 | **Delivery provider integration.** The system shall exchange delivery bookings and tracking with third-party delivery providers where the business decides to integrate them. *Rationale: Release 2 option.* | BR-FUL-014 | — | System | Could Have, R2 | Proposed | UBD-12 | IT |
| SRS-INT-007 | **No mandatory special hardware.** The system shall not require barcode scanners, label printers, payment terminals, or point-of-sale hardware in Release 1. *Rationale: Point of sale is excluded (CON-15); no hardware is confirmed. Classification: constraint; elaborated by NFR-CMP-004.* | BR-ADM-001 | — | System | Must Have, R1 | Derived | UBD-52 | IN |

No endpoint, payload, schema, or protocol contract is defined.

### 16.3 Communication Interfaces

All communication is encrypted (SRS-NFR-006). Information from an external service is acted on only after it is authenticated and verified (SRS-PAY-003, SRS-INT-001). A failure of an external service leaves no partial business record and is visible to staff (SRS-INT-005); repeated messages produce one effect (SRS-NFR-014).

### 16.4 Hardware Interfaces

No hardware requirement is confirmed. Barcode scanners, printers, payment terminals, and point-of-sale hardware are not required (SRS-INT-007). Staff devices are undecided (UBD-52).

---

## 17. Software Information Requirements

### 17.1 Information Entities

The entities are conceptual business information. Tables, keys, data types, indexes, and storage are left to database design. "Owner" is the stakeholder proposed in BA-003 as responsible for the information's accuracy.

| Entity | Business purpose | Information owner | Requirements | Integrity | Lifecycle | Access | Retention |
|---|---|---|---|---|---|---|---|
| Product | The item the business sells, with its customer-facing information. | Administrator (STK-02); content by catalog administrator (UBD-50) | SRS-CAT-010, SRS-CAT-017, SRS-CAT-019 | One record per product; archived, never deleted, once referenced. | SM-01 | Edited by authorized staff; published products visible to all | Kept while referenced by records |
| Product category | A configurable grouping customers browse. | Administrator (STK-02) | SRS-CAT-011, SRS-CAT-012 | No fixed list; a published product belongs to at least one. | Created, renamed, retired | Edited by authorized staff | Not determined |
| Product variant and SKU | The sellable, stock-tracked unit with its USD price. | Administrator (STK-02) | SRS-CAT-013, SRS-CAT-014, SRS-CUR-001 | Unique, never reused; belongs to one product; price and stock held per SKU. | Follows its product; archival guarded | Edited by authorized staff | Kept while referenced |
| Product media | Images and their Khmer and English text alternatives. | Catalog administrator (UBD-50) | SRS-CAT-016, SRS-NFR-035, SRS-INT-004 | At least one image before publication. | Added, ordered, removed | Edited by authorized staff | Not determined |
| Price and exchange rate history | Current and past USD prices and the exchange rate in force. | Administrator (STK-02); Accountant (STK-05) for the rate, proposed | SRS-CUR-002, SRS-CUR-006 | Every change records who, when, previous, and new value; never retroactive. | Each value in force until replaced | Changed by authorized staff only | Not determined (UBD-29) |
| Customer account | A registered customer's identity and credentials. | Customer (STK-09) | SRS-CUS-001, SRS-CUS-004, SRS-CUS-014 | One account per email address; credentials protected. | Registered, active, closed | Holder and authorized staff | Policy (UBD-29); orders survive closure |
| Customer contact and address | Contact details and saved delivery addresses. | Customer (STK-09) | SRS-CUS-007, SRS-SAL-011 | Addresses belong to one account; order copies unaffected by changes. | Maintained by the customer | Holder and authorized staff | Policy (UBD-29) |
| Shopping cart and cart line | Products a customer intends to buy. | Customer (STK-09) | SRS-SAL-001 to SRS-SAL-009 | One line per SKU; reserves and guarantees nothing. | Kept across sessions; retention undecided (UBD-58) | Owner of the cart | Not decided (UBD-58) |
| Order and order line | The customer's confirmed purchase and its snapshots. | Order Manager (STK-04) | SRS-ORD-001 to SRS-ORD-006, SRS-ORD-016 | Unique reference; lines, amounts, currency, rate, contact, and language fixed at placement. | SM-02 | Customer (authenticated or guest-verified) and authorized staff | Kept; period by policy (UBD-29) |
| Online allocation and stock quantities | Sellable, reserved, damaged, and returned-awaiting-inspection quantities per SKU. | Inventory Manager (STK-03) | SRS-INV-002 to SRS-INV-005 | Each quantity equals opening plus movements; available derived; never negative. | Continuous | Authorized staff; customers see availability only | Kept with movement history |
| Inventory reservation | Units held for an order line. | Inventory Manager (STK-03) | SRS-INV-021 to SRS-INV-033 | Ends once; never exceeds sellable stock. | SM-04 | System; authorized staff view | Kept with the order |
| Stock movement | One recorded change to a maintained quantity. | Inventory Manager (STK-03) | SRS-INV-009, SRS-INV-010 | Never altered; attributable to a person or an order. | Recorded once | Authorized staff | Kept (UBD-29) |
| Allocation transfer | A movement between the physical retail and online allocations. | Inventory Manager (STK-03) | SRS-INV-006 to SRS-INV-008 | Records requester and executor; never takes reserved units. | Requested, recorded; approval undecided (SOD-08) | Authorized staff | Kept |
| Stock adjustment and count | Corrections and physical counts of the online allocation. | Inventory Manager (STK-03) | SRS-INV-015 to SRS-INV-018 | Reason required; approved by another person. | Requested, approved, executed | Authorized staff | Kept |
| Goods receipt | Goods received into stock, with counted quantities. | Inventory Manager (STK-03) | SRS-SUP-001 to SRS-SUP-005 | Takes effect once; counted quantity stands; corrections by further entry. | Recorded once | Authorized staff | Kept |
| Supplier | A source of goods. | Inventory Manager (STK-03), proposed | SRS-SUP-006 | Not specified for Release 1 | Release 2 | Authorized staff | Not determined |
| Delivery record | Assignment, dispatch, attempts, outcome, and returned goods of a delivery order. | Order Manager (STK-04) | SRS-FUL-005 to SRS-FUL-016 | Dispatch only when eligible; delivered only on staff confirmation. | SM-05 | Authorized staff; customer sees progress | Kept with the order |
| Delivery party | Own delivery staff member or third-party provider available for assignment. | Order Manager (STK-04) | SRS-FUL-006 | No platform account assumed. | Maintained | Authorized staff | Not determined |
| Pickup record and pickup code | Preparation, readiness, code verification, and collection of a pickup order. | Order Manager (STK-04); Store Staff (UBD-47) | SRS-FUL-019 to SRS-FUL-031 | Code unique, single use, not a credential. | SM-06 | Authorized staff; customer holds the code | Kept with the order |
| Payment record | Each payment attempt, verification, and offline collection. | Accountant (STK-05) | SRS-PAY-003 to SRS-PAY-016 | Unique transaction, one order; amount and currency checked; confirmation applied once. | SM-03 | Authorized staff; customer sees own payment state | Policy (UBD-29); tax and invoice needs (UBD-22, UBD-23) |
| Cash handover | Cash collected and handed over by each collector. | Accountant (STK-05) | SRS-PAY-014, SRS-PAY-019 | Collected compared with handed over. | Recorded | Authorized staff | Policy (UBD-29) |
| Cancellation request | A customer's request to cancel, and staff's decision. | Order Manager (STK-04) | SRS-ORD-020 to SRS-ORD-024 | Changes nothing until approved. | Requested, approved or rejected | Customer and authorized staff | Kept with the order |
| Return request | A request to return goods, the decision, receipt, and inspection. | Customer Support (STK-06); Inventory Manager (STK-03) | SRS-RET-001 to SRS-RET-008 | Only against delivered or collected goods, within quantities supplied. | SM-07 | Customer and authorized staff | Kept with the order |
| Refund record | A refund's request, approval, execution, and outcome. | Accountant (STK-05) | SRS-RET-009 to SRS-RET-015 | Never above the refundable amount; three people recorded. | SM-08 | Authorized staff; customer notified | Policy (UBD-29) |
| Staff account | An individual staff member's identity. | Administrator (STK-02) | SRS-SEC-001, SRS-SEC-002, SRS-SEC-015 | Individual, not shared; access removed when no longer needed. | Created, active, removed | Administrators | Policy (UBD-29) |
| Role and permission | The operations a role grants, including which are sensitive. | Business Owner (STK-01) approves; Administrator (STK-02) maintains | SRS-SEC-003, SRS-SEC-005 | Configurable; account administration does not confer approval authority. | Maintained | Administrators; changes approved | Kept with audit record |
| Approval record | Request, approval, and execution of a sensitive operation. | Business Owner (STK-01) oversight | SRS-SEC-007 to SRS-SEC-009 | Requester, approver, and executor differ unless an approved oversight arrangement is used. | Requested, approved or rejected, executed | Appointed reviewers | Kept with audit record |
| Notification | A message to a customer or alert to staff, with delivery outcome. | Customer Support (STK-06), proposed | SRS-NOT-001 to SRS-NOT-014 | One per event; failure never alters the transaction. | Created, sent or failed | Customer (own); authorized staff | Not determined |
| Customer inquiry | A contact-form inquiry and the actions taken. | Customer Support (STK-06) | SRS-CUS-017, SRS-CUS-019 | Linked to the customer and order where given. | Received, handled, closed | Authorized support staff | Policy (UBD-29) |
| Audit record | Who did what, to which record, when, and the values before and after. | Business Owner (STK-01) oversight | SRS-SEC-016 to SRS-SEC-022 | Cannot be altered; limited personal data. | Recorded once | Appointed reviewers, not only the actor | Policy (UBD-29) |
| Business configuration | Operating values such as service area, estimates, thresholds, contact channels, pickup locations, and approval arrangements. | Administrator (STK-02) | SRS-ADM-008, SRS-NFR-020 | Every change attributable. | Each value in force until replaced | Authorized staff | Kept with audit record |
| Published policy content | Delivery, cancellation, return, and privacy policies in both languages. | Business Owner (STK-01) approves | SRS-CUS-020 | Published before launch. | Draft, published, replaced | Public | Superseded versions: not determined |

### 17.2 Information Integrity Requirements

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-DAT-001 | **Unique identifiers.** The system shall give SKUs, orders, payment transactions, refunds, return requests, goods receipts, and stock movements identifiers that are unique and never reused. *Rationale: Business identifiers are unique.* | BR-ORD-002, BR-CAT-004, BR-PAY-005 | RULE-DAT-001, RULE-PAY-005 | System | Must Have, R1 | Derived | — | DI |
| SRS-DAT-002 | **Preserved transaction history.** The system shall not alter or delete recorded orders, payments, refunds, stock movements, or goods receipts, and shall correct them only by further records. *Rationale: Transaction history is preserved.* | BR-ORD-006, BR-INV-006, BR-PAY-011 | RULE-DAT-002 | System | Must Have, R1 | Derived | — | DI, ST |
| SRS-DAT-003 | **Consistent financial figures.** The system shall keep every order total equal to the sum of its components, and the amount paid less the amount refunded equal to the net amount received. *Rationale: Financial figures must agree.* | BR-CUR-008, BR-PAY-011 | RULE-DAT-008, RULE-PRI-015 | System | Must Have, R1 | Derived | — | DI |
| SRS-DAT-004 | **Related records.** The system shall relate every order line to one SKU, every payment and refund to one order, and every stock movement to one SKU. *Rationale: Records must be reconcilable. Classification: data integrity; elaborated by NFR-INT-012.* | BR-PAY-005, BR-INV-006 | RULE-PAY-005, RULE-FIN-002, RULE-SKU-012 | System | Must Have, R1 | Derived | — | DI |
| SRS-DAT-005 | **Personal information retention.** The system shall be able to remove or reduce a customer's personal information as the approved retention policy requires while keeping the transaction records that refer to it. *Rationale: Preservation is not indefinite retention.* | BR-CUS-005 | RULE-DAT-003, RULE-GST-009 | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-29 | FT, IN |
| SRS-DAT-006 | **Record retention.** The system shall keep business records for the periods the approved retention policy and the law require. *Rationale: Retention periods are unresolved.* | BR-ORD-006 | RULE-DAT-007 | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-29 | IN |
| SRS-DAT-007 | **Recorded personal data corrections.** The system shall let a customer or authorized staff correct the customer's personal information and shall record corrections made by staff. *Rationale: Corrections must be attributable.* | BR-CUS-010, BR-ADM-007 | RULE-DAT-004 | Customer Support Representative (STK-06) | Should Have, R1 | Proposed | UBD-29 | FT |

---

## 18. System Behavior and State Requirements

### 18.1 Separate Lifecycles

BA-005 Section 32 defines eight state models. They are authoritative; this section states the software's obligations for each and does not redefine states. One order runs several lifecycles at once, and no state is inferred from another (SRS-ORD-010). For every lifecycle, the software shall reject a transition the model prohibits, shall apply a repeated transition only once, and shall record each transition with its time and cause (SRS-ORD-008, SRS-ORD-011, SRS-NFR-014). Those three obligations are not repeated in the tables below.

### 18.2 Lifecycle Obligations

**SM-01 Product Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Publication needs a category, at least one image, the minimum information in both languages, and a USD price for each purchasable SKU. Archival needs no reservation or open order. |
| Authorized actors | Authorized catalog staff |
| Required outcomes | Visibility and purchasability follow the state; withdrawn and archived items cannot be ordered; placed orders are unaffected. |
| Inventory consequences | Out-of-stock published products stay visible and cannot be ordered. |
| Financial dependencies | None |
| Audit | Publication, withdrawal, and archival recorded. |
| Unresolved | UBD-41 minimum information; UBD-50 content authority; whether an archived product may be restored. |
| Governing requirements | SRS-CAT-017 to SRS-CAT-022 |

**SM-02 Order Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Placement needs explicit confirmation, verified prices, and full reservation. Confirmation needs verified online payment, or placement with an offline method. Completion needs confirmed handover and received payment. |
| Authorized actors | Customer (placement); system (confirmation, expiry); authorized staff (progress, cancellation) |
| Required outcomes | Terminal states are final; returns and refunds are recorded against the order. |
| Inventory consequences | Reservation created at placement; released on cancellation or expiry; consumed at handover. |
| Financial dependencies | Confirmation of online-paid orders and expiry depend on the provider. |
| Audit | Every state change recorded with cause. |
| Unresolved | UBD-56 modification and partial fulfillment; UBD-15 period fit; UBD-11 provider. |
| Governing requirements | SRS-ORD-008 to SRS-ORD-015, SRS-SAL-021 |

**SM-03 Payment Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Paid needs verification against the provider, or a recorded offline collection, for the right amount and currency. Refunded states need completed refunds. |
| Authorized actors | System (verification); collector (offline); Accountant (exceptions) |
| Required outcomes | Payment state is held apart from order and fulfillment. A customer-facing result is not evidence. |
| Inventory consequences | Pending online payment blocks release; failure does not release the reservation. |
| Financial dependencies | **Deferred:** provider states, retry, expiry handling, late and mismatched payments (UBD-11, UBD-15, UBD-57). |
| Audit | Attempts, verifications, and collections recorded. |
| Unresolved | UBD-10, UBD-11, UBD-15, UBD-57 |
| Governing requirements | SRS-PAY-003 to SRS-PAY-015 |

**SM-04 Inventory Reservation Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Reservation needs available stock for every line at placement. Consumption needs dispatch or confirmed collection. Release needs cancellation or expiry before handover, or staff resolution of an uncollected order. |
| Authorized actors | System |
| Required outcomes | Ends exactly once. |
| Inventory consequences | Reserved online increases at placement; at consumption sellable and reserved both decrease; at release reserved decreases. |
| Financial dependencies | Expiry of online-paid orders depends on the provider (UBD-15). |
| Audit | Each change attributed to its order. |
| Unresolved | UBD-15; UBD-57; no period for accepted cash orders. |
| Governing requirements | SRS-INV-021 to SRS-INV-034 |

**SM-05 Delivery Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Dispatch needs confirmed, prepared, assigned, and, for online payment, paid. Delivered needs staff confirmation and, for cash on delivery, recorded collection. |
| Authorized actors | Order Manager; delivery party reports; authorized staff confirm |
| Required outcomes | Failed deliveries are reviewed by staff, who reschedule or cancel. |
| Inventory consequences | Deduction at dispatch, once. Goods back from a failed delivery go to returned awaiting inspection, never straight to sellable stock. |
| Financial dependencies | Cash handover and failed-delivery costs are open (UBD-19). |
| Audit | Assignment, dispatch, attempts, outcomes, and confirmations recorded. |
| Unresolved | UBD-12, UBD-13, UBD-14, UBD-19, UBD-63 |
| Governing requirements | SRS-FUL-001 to SRS-FUL-016 |

**SM-06 Pickup Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Ready needs all items set aside. Collected needs a verified pickup code, established payment, and staff confirmation. |
| Authorized actors | Order Manager; Store Staff (UBD-47) |
| Required outcomes | No fixed deadline; uncollected orders are reminded and reviewed by staff. A code cannot be used twice. |
| Inventory consequences | Deduction at confirmed collection, once. Reservation kept while uncollected; released only if staff cancel. |
| Financial dependencies | Payment at pickup recorded before handover; refund of a paid uncollected order deferred (UBD-21). |
| Audit | Code checks, collection, reminders, and decisions recorded. |
| Unresolved | UBD-21, UBD-32, UBD-33, UBD-47; collection by another person is not addressed by SEL-16. |
| Governing requirements | SRS-FUL-017 to SRS-FUL-031 |

**SM-07 Return Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | A request needs a delivered or collected order and returnable quantity. Assessment needs inspection. |
| Authorized actors | Customer or staff (request); authorized staff (decision; UBD-27); Inventory Manager (inspection) |
| Required outcomes | A return never creates a refund by itself. |
| Inventory consequences | Goods received to returned awaiting inspection; moved to sellable or damaged only by classification. |
| Financial dependencies | Refund after a return deferred (UBD-21). |
| Audit | Decisions, receipt, inspection, and classification recorded. |
| Unresolved | UBD-20 eligibility and period; UBD-21; UBD-27 |
| Governing requirements | SRS-RET-001 to SRS-RET-008 |

**SM-08 Refund Lifecycle** (BA-005 Section 32)

| Aspect | Software obligation |
|---|---|
| Transition prerequisites | Approval needs an authorized approver who is not the requester, within the refundable amount. Execution needs a person other than the approver. Completion needs confirmed return of money. |
| Authorized actors | Requester; approver (UBD-44); executor (Accountant, proposed) |
| Required outcomes | Approved is not refunded; a failed refund remains owed. |
| Inventory consequences | None |
| Financial dependencies | **Deferred:** method, currency, timing, partial refunds, delivery charges (UBD-21, UBD-11). |
| Audit | Requester, approver, executor, and outcome recorded. |
| Unresolved | UBD-11, UBD-21, UBD-44 |
| Governing requirements | SRS-RET-009 to SRS-RET-015 |

### 18.3 Selected Diagrams

Two diagrams are given because they carry the obligations most at risk of misreading. The others are in BA-005.

**Order lifecycle (SM-02), with the transitions that depend on deferred payment decisions marked.**

```mermaid
stateDiagram-v2
    [*] --> Placed: customer confirms, online payment chosen, stock reserved
    [*] --> Confirmed: customer confirms, cash on delivery or pay at pickup, stock reserved
    Placed --> Confirmed: payment verified (provider deferred, UBD-11)
    Placed --> Expired: unpaid at end of period (15 minutes, conditional, UBD-15)
    Placed --> Cancelled: staff cancel
    Confirmed --> InFulfillment: preparation begins
    Confirmed --> Cancelled: staff cancel, on request or own decision
    InFulfillment --> Completed: handover confirmed and payment received
    InFulfillment --> Cancelled: before handover, or after a failed delivery
    Completed --> [*]
    Cancelled --> [*]
    Expired --> [*]
```

**Reservation and stock deduction (SM-04).** Units move once; a consumed reservation is never released.

```mermaid
stateDiagram-v2
    [*] --> Active: order placed (reserved online + n)
    Active --> Consumed: dispatch or confirmed collection (sellable online − n, reserved online − n)
    Active --> Released: cancelled or expired before handover (reserved online − n)
    Consumed --> [*]
    Released --> [*]
    note right of Active
        A failed payment does not release it.
        An uncollected pickup keeps it until staff decide.
    end note
```

### 18.4 Critical Cross-Domain Invariants

Each invariant must hold at all times, whatever the sequence of events. Every BA-005 invariant (BI-01 to BI-19) is carried forward without weakening. SI-21 to SI-25 state, as invariants, obligations that BA-005 expresses as rules.

| ID | Invariant | Source | Enforced by | Verification |
|---|---|---|---|---|
| SI-01 | Available online stock of every SKU is never negative. | BI-01 | SRS-INV-004, SRS-INV-005, SRS-INV-007, SRS-INV-023 | DI, PT |
| SI-02 | Reserved online stock never exceeds sellable online stock. | BI-01; RULE-INV-005 | SRS-INV-005, SRS-INV-023 | DI, PT |
| SI-03 | The units of an order line are deducted from sellable online stock once, at one handover event, however many delivery attempts are made. | BI-03 | SRS-INV-029, SRS-INV-030, SRS-FUL-008, SRS-FUL-026 | DI |
| SI-04 | Every reservation is consumed or released exactly once; a consumed reservation is never released as unused stock. | BI-02 | SRS-INV-025 | DI |
| SI-05 | No later change alters the lines, amounts, currency, rate, contact details, or language of a placed order. | BI-04 | SRS-ORD-003 to SRS-ORD-006, SRS-CUR-003, SRS-CUR-012 | DI |
| SI-06 | No monetary amount is recorded or shown without its currency. | BI-05 | SRS-CUR-010, SRS-SAL-009, SRS-CUR-014 | DI |
| SI-07 | An order paid online is treated as paid only on verification against the provider's authoritative record. | BI-06 | SRS-PAY-003, SRS-PAY-012, SRS-FUL-007 | IT, ST |
| SI-08 | A payment confirmation received more than once takes effect once. | BI-07 | SRS-PAY-007, SRS-PAY-008 | IT, DI |
| SI-09 | One purchase attempt creates at most one order. | BI-08 | SRS-SAL-022, SRS-NFR-014 | DI |
| SI-10 | One delivery of goods increases stock once. | BI-09 | SRS-SUP-005 | DI |
| SI-11 | Completed refunds plus refunds approved or in process never exceed the amount paid. | BI-10 | SRS-RET-012, SRS-RET-013 | DI |
| SI-12 | Nobody performs or approves a restricted operation without the authority for it. | BI-11 | SRS-SEC-003, SRS-SEC-010 | ST |
| SI-13 | A pickup order is complete only after its pickup code is verified and collection confirmed, and the same code cannot complete it twice. | BI-12 | SRS-FUL-022, SRS-FUL-024, SRS-FUL-026 | FT, ST |
| SI-14 | The validity of an order, payment, or refund never depends on whether a notification was delivered. | BI-13 | SRS-NOT-011 | FT, IT |
| SI-15 | Every exception is recorded with what happened, who resolved it, and how. | BI-14 | SRS-ORD-018, SRS-INV-017, SRS-PAY-015, SRS-PAY-017 | FT |
| SI-16 | No order, payment, or fulfillment state is inferred from another. | BI-15 | SRS-ORD-010, SRS-ORD-012 | FT, IN |
| SI-17 | No order is complete until the customer has the goods and the business has the money. | BI-16 | SRS-ORD-013, SRS-FUL-011, SRS-FUL-025 | FT |
| SI-18 | Every unit is in one allocation only and moves between allocations only by a recorded transfer. | BI-17 | SRS-INV-002, SRS-INV-006, SRS-INV-007 | DI |
| SI-19 | No sensitive operation is approved by its requester or executed by its approver, whatever roles they hold, except under the recorded oversight arrangement approved by the Business Owner. | BI-18 | SRS-SEC-007, SRS-SEC-008, SRS-SEC-009 | ST |
| SI-20 | A cancellation or return request alters no order, reservation, stock, or payment until authorized staff decide it. | BI-19 | SRS-ORD-021, SRS-RET-003, SRS-RET-007 | FT, DI |
| SI-21 | A cancelled order is never dispatched or collected. | RULE-ORD-014, RULE-DLV-006, RULE-PUP-009 | SRS-ORD-014, SRS-ORD-024, SRS-FUL-007, SRS-FUL-026 | FT |
| SI-22 | Returned goods do not become sellable before inspection and a recorded classification. | RULE-INV-013, RULE-INV-014, RULE-RET-005 | SRS-INV-013, SRS-INV-014, SRS-RET-006 | DI |
| SI-23 | Private order or customer information is never disclosed on an order reference, a contact detail, or a pickup code without verification. | RULE-GST-005, RULE-GST-006, RULE-PUP-013 | SRS-CUS-010, SRS-CUS-011, SRS-FUL-023, SRS-NFR-008 | ST |
| SI-24 | A payment verified after its reservation ended never produces an oversold order. | RULE-RSV-015 | SRS-INV-033, SRS-PAY-015 | DI, IT |
| SI-25 | Goods dispatched on a failed delivery are never restored to sellable stock automatically. | RULE-RSV-016, RULE-DLV-013 | SRS-FUL-015, SRS-INV-030 | DI |

---

## 19. Security and Authorization Requirements

The selected governance model is that the project owner proposes and the Business Owner approves (SEL-01). Within the software, operations that affect prices, stock, money, or access need explicit authorization (BR-SEC-005), and sensitive operations separate request, approval, and execution between people (SEL-10). No monetary threshold is set and none is invented. A detailed permission matrix is left to detailed requirements because role assignments are undecided (UBD-27).

### 19.1 Sensitive Operations

BA-005 DT-12 lists the sensitive administrative actions. The software applies SRS-SEC-007 and SRS-SEC-008 to each; whether a second person is needed for operations other than refunds and stock adjustments follows the business's configuration (SRS-SEC-005).

| Operation | Separation required by the baseline | Requirements |
|---|---|---|
| Refund approval and execution | Yes: requester, approver, and executor differ (RULE-REF-002) | SRS-RET-010, SRS-RET-011 |
| Stock adjustment | Yes: approver and executor differ (RULE-INV-017, proposed) | SRS-INV-015, SRS-INV-016 |
| Allocation transfer | Recorded requester and executor; whether a second approver is needed is undecided (SOD-08) | SRS-INV-006, SRS-INV-008 |
| Price and exchange rate changes | Authorized and recorded | SRS-CUR-002, SRS-CUR-006 |
| Granting or widening staff access | Approval by an appointed person | SRS-SEC-006 |
| Opening stock | Approval recorded | SRS-MIG-007 |

### 19.2 Requirements

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-SEC-001 | **Individual staff accounts.** The system shall require every staff member to act under their own identified account and shall not support shared staff accounts. *Rationale: Accountability requires individual accounts.* | BR-ADM-008, BR-SEC-001 | RULE-AUT-002 | Administrator (STK-02) | Must Have, R1 | Derived | UBD-52 | ST, IN |
| SRS-SEC-002 | **Staff account management.** The system shall let authorized administrators add staff accounts, assign roles, and remove access. *Rationale: Staff management is confirmed.* | BR-ADM-008 | RULE-AUT-003, RULE-AUT-004 | Administrator (STK-02) | Must Have, R1 | Established Baseline | UBD-27, UBD-43 | FT |
| SRS-SEC-003 | **Role-based permissions.** The system shall permit each staff member to perform only the operations granted to the roles they hold. *Rationale: Role-based access is confirmed.* | BR-SEC-001 | RULE-AUT-001 | System | Must Have, R1 | Established Baseline | UBD-27 | ST |
| SRS-SEC-004 | **Multiple roles per person.** The system shall allow one staff member to hold several roles. *Rationale: One employee may hold multiple roles (SEL-02).* | BR-SEC-001, BR-SEC-002 | RULE-AUT-006 | Administrator (STK-02) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-27 | FT |
| SRS-SEC-005 | **Configurable role assignments.** The system shall let the business configure which roles exist, which operations each grants, and which operations are treated as sensitive, without a fixed assignment of people to roles. *Rationale: Actual assignments are undecided.* | BR-SEC-001, BR-ADM-008 | RULE-AUT-012, RULE-PUP-011, RULE-REF-003, RULE-FIN-008 | Administrator (STK-02) | Must Have, R1 | Conditional | UBD-27, UBD-43; via rules: UBD-44, UBD-46, UBD-47 | FT, IN |
| SRS-SEC-006 | **Access approval.** The system shall grant or widen staff access only after approval by the person the business appoints, recorded with the change. *Rationale: Access is approved before it is granted.* | BR-ADM-008, BR-SEC-005 | RULE-AUT-003, RULE-AUT-008 | Administrator (STK-02) | Must Have, R1 | Conditional | UBD-27, UBD-43 | FT, ST |
| SRS-SEC-007 | **Sensitive operation workflow.** The system shall carry out each sensitive operation as a request, an approval, and an execution, recording who performed each step. *Rationale: Selected separation of approval and execution (SEL-10).* | BR-SEC-002, BR-SEC-005 | RULE-AUT-005, RULE-AUT-015, RULE-AUD-004 | System | Must Have (engineering safeguard; business priority of BR-SEC-002 remains Should Have pending amendment BA-A01, Section 30), R1 | Selected — Pending Formal Business Approval | UBD-27 | FT, ST |
| SRS-SEC-008 | **No self-approval.** The system shall prevent the requester of a sensitive operation from approving it and the approver from executing it, whatever roles they hold. *Rationale: Multiple roles must not bypass approval.* | BR-SEC-002 | RULE-AUT-006, RULE-REF-002 | System | Must Have (engineering safeguard; business priority of BR-SEC-002 remains Should Have pending amendment BA-A01, Section 30), R1 | Selected — Pending Formal Business Approval | via rules: UBD-27, UBD-44 | ST |
| SRS-SEC-009 | **Oversight arrangement.** The system shall allow a sensitive operation to proceed without full separation only under an oversight arrangement the Business Owner has approved and configured, and shall record each use. *Rationale: Too few staff to separate a step (AUT-007).* | BR-SEC-002 | RULE-AUT-007 | Business Owner (STK-01) | Should Have, R1 | Selected — Pending Formal Business Approval | UBD-43; via rules: UBD-27 | FT, ST |
| SRS-SEC-010 | **Unauthorized attempts.** The system shall refuse an operation attempted without authority and record the attempt. *Rationale: Unauthorized attempts must be visible.* | BR-SEC-005, BR-SEC-009, BR-SEC-008 | RULE-AUT-011, RULE-AUT-005 | System | Must Have, R1 | Derived | via rules: UBD-27 | ST |
| SRS-SEC-011 | **Administering accounts is not approving.** The system shall not let the authority to manage staff accounts confer authority to approve access, refunds, or adjustments, or to set prices. *Rationale: Separates account administration from approval.* | BR-ADM-008, BR-SEC-001 | RULE-AUT-008 | System | Must Have, R1 | Proposed | UBD-27 | ST |
| SRS-SEC-012 | **Restricted financial and personal data.** The system shall show customer personal information and financial records only to staff whose role requires them. *Rationale: Sensitive information is restricted.* | BR-SEC-003, BR-SEC-004 | RULE-AUT-010 | System | Must Have, R1 | Established Baseline | UBD-27 | ST |
| SRS-SEC-013 | **Reconciliation separate from collection.** The system shall prevent a person from reconciling cash they collected, where the business configures this control. *Rationale: Reconciliation responsibility is deferred.* | BR-SEC-004 | RULE-AUT-009 | Accountant (STK-05) | Must Have, R1 | Conditional | UBD-46 | ST |
| SRS-SEC-014 | **Customer order access.** The system shall make order information available only to the customer it belongs to, after authentication or guest verification, and to authorized staff. *Rationale: Order information is private.* | BR-SEC-010 | RULE-CUS-008, RULE-GST-004 | System | Must Have, R1 | Established Baseline | — | ST |
| SRS-SEC-015 | **Staff authentication.** The system shall require staff to authenticate before using the Administration Dashboard and shall end inactive staff sessions. *Rationale: Administrative access must be protected. The inactivity period is proposed in NFR-SEC-011 (TGT-16).* | BR-ADM-001, BR-SEC-001 | RULE-AUT-002 | Authorized staff (roles per UBD-27) | Must Have, R1 | Derived | via rules: UBD-52 | ST |

---

## 20. Error and Exception Requirements

Each case states the required outcome and the requirements that govern it. Status codes and error formats are left to interface design. Where BA-005 defines the exception, its identifier is given.

| ID | Exception | BA-005 | Trigger | Required behaviour and outcome | Visibility and recovery | Rules | Requirements |
|---|---|---|---|---|---|---|---|
| EXH-01 | Product unavailable | — | A SKU is withdrawn, archived, unpriced, or out of stock while in a cart or at checkout. | The line is marked and excluded from checkout; no order includes it. The customer is told the item cannot be bought. | Customer may remove it or wait; staff see nothing unless stock is wrong. | RULE-CAT-004, RULE-CART-008 | SRS-CAT-009, SRS-SAL-005 |
| EXH-02 | Price changed | EXC-02 | The current price or total differs from what the customer last saw. | No order is placed until the customer sees and confirms the new total; the current price applies. | Customer reconfirms or abandons; nothing is created. | RULE-PRI-002, RULE-PRI-008 | SRS-SAL-017, SRS-SAL-018 |
| EXH-03 | Insufficient stock | EXC-03 | A line cannot be reserved in full at placement. | No order and no reservation are created; the customer is told which line is short. | Customer adjusts the cart. | RULE-RSV-003, RULE-RSV-004 | SRS-INV-022, SRS-SAL-024 |
| EXH-04 | Invalid quantity | — | A quantity below one, above available stock, or not a whole number is entered. | The quantity is rejected with an explanation; zero removes the line. | Customer corrects it. | RULE-CART-005, RULE-CART-006 | SRS-SAL-003, SRS-SAL-004 |
| EXH-05 | Duplicate order submission | EXC-08 | The same purchase attempt is submitted more than once. | One order exists; repeated submissions return it. | Customer sees one order reference. | RULE-CHK-011 | SRS-SAL-022, SRS-NFR-014 |
| EXH-06 | Reservation failure | EXC-03 | Reservation cannot be completed because of stock or an internal failure. | Placement fails as a whole; no partial order, reservation, or charge remains. | Failure logged for operations; customer may retry. | RULE-CHK-014, RULE-RSV-004 | SRS-NFR-013, SRS-SAL-024 |
| EXH-07 | Reservation expiration | EXC-04 | An online-paid order remains unpaid at the end of the reservation period. | The order expires and its reservations are released. Accepted offline orders do not expire automatically. | Customer is told; may place a new order. Conditional on provider fit (UBD-15). | RULE-PAY-013, RULE-RSV-008, RULE-RSV-009 | SRS-PAY-011, SRS-INV-027, SRS-INV-028 |
| EXH-08 | Concurrent purchase conflict | EXC-01 | Several customers try to buy the last available units at once. | Reservations are granted only while units are available; the others are told before any order or charge. | No staff action. | RULE-RSV-005, RULE-INV-002 | SRS-INV-023 |
| EXH-09 | Unauthorized operation | EXC-16, EXC-17 | A user attempts an operation their role does not grant, or approves their own request. | The operation is refused; nothing changes; the attempt is recorded. | Visible to appointed reviewers. | RULE-AUT-011, RULE-AUT-006 | SRS-SEC-010, SRS-SEC-008 |
| EXH-10 | Invalid state transition | — | A transition not allowed by the state model is attempted, for example dispatching a cancelled order. | The transition is refused and the state is unchanged. | The user is told why; repeated attempts are logged. | RULE-ORD-008, RULE-ORD-014 | SRS-ORD-008, SRS-ORD-014 |
| EXH-11 | Invalid pickup code | — | The code presented does not match the order. | Collection cannot be confirmed; no goods are handed over by the system's record. | Staff see the failed check; repeated failures are limited and recorded. | RULE-PUP-006, RULE-PUP-007 | SRS-FUL-022, SRS-NFR-008 |
| EXH-12 | Duplicate pickup confirmation | — | Collection is confirmed again, or a code is reused, for a collected order. | Refused; stock is not deducted again. | Staff see the order is already collected. | RULE-PUP-009, RULE-RSV-012 | SRS-FUL-024, SRS-INV-030 |
| EXH-13 | Delivery assignment failure | — | No delivery party can be assigned, or an assignment is withdrawn. | The order stays prepared and unassigned; it cannot be dispatched. | Visible in the preparation list; staff reassign. | RULE-DLV-005, RULE-DLV-006 | SRS-FUL-005, SRS-FUL-007 |
| EXH-14 | Failed delivery | EXC-11 | A delivery attempt does not succeed. | Recorded with its reason; staff review and reschedule or cancel; returned goods go to inspection. | Staff alert; customer notified of the outcome. | RULE-DLV-011, RULE-DLV-013, RULE-RSV-016 | SRS-FUL-012 to SRS-FUL-015 |
| EXH-15 | Uncollected pickup | EXC-12 | A ready order has not been collected. | Not cancelled automatically; reservation kept; customer reminded; staff decide. | Listed for staff with waiting time. | RULE-PUP-010, RULE-RSV-014 | SRS-FUL-027 to SRS-FUL-030 |
| EXH-16 | Cancellation conflict | — | A request arrives after dispatch or collection, or while dispatch is being recorded. | The request is refused once handover is recorded; the customer is directed to the return route. A request does not stop a handover already recorded. | Staff see the refused request. | RULE-CAN-007, RULE-CAN-011 | SRS-ORD-021, SRS-ORD-022 |
| EXH-17 | Return inspection failure | — | Returned goods are damaged, incomplete, or do not match the order line. | Classified as damaged or the return is rejected with a reason; nothing becomes sellable. | Recorded with the return; refund handling deferred. | RULE-RET-005, RULE-RET-006 | SRS-RET-003, SRS-RET-006 |
| EXH-18 | External service unavailable | — | The payment, notification, verification, or media service cannot be reached. | No partial business record is left; the affected step fails cleanly or waits. | Failure visible to staff and operations. | RULE-NOT-007, RULE-CHK-014 | SRS-INT-005, SRS-NFR-039 |
| EXH-19 | Notification failure | EXC-18 | A notification cannot be sent or delivered. | The transaction stands; the failure is recorded. | Visible to staff, who can contact the customer; retry per policy (UBD-25). | RULE-NOT-007, RULE-NOT-008 | SRS-NOT-011, SRS-NOT-012 |
| EXH-20 | Payment verification failure | EXC-04, EXC-07 | An online payment fails, is abandoned, or cannot be verified. | The order is not paid and not released; the customer is told. Retry and resolution follow the deferred policy. | Accountant sees unverified payments. | RULE-PAY-002, RULE-PAY-010 | SRS-PAY-003, SRS-PAY-009, SRS-PAY-010 |
| EXH-21 | Late payment confirmation | EXC-05 | A payment is verified after the order's reservation ended. | The payment is recorded; the order is restored only if stock can be reserved again; never oversold. Resolution otherwise deferred (UBD-57). | Financial exception for the Accountant. | RULE-RSV-015 | SRS-INV-033, SRS-PAY-015 |
| EXH-22 | Duplicate payment confirmation | EXC-06 | The same payment confirmation arrives more than once. | Applied once. | Reconciliation shows one payment. | RULE-PAY-009 | SRS-PAY-008 |
| EXH-23 | Stock discrepancy | EXC-09, EXC-20 | A count differs from the record, including online stock sold over the counter without a transfer. | Corrected only by an approved, reasoned adjustment; orders whose stock is missing become exceptions. | Visible in reconciliation and transfer reports. | RULE-INV-019, RULE-INV-016, RULE-INV-021 | SRS-INV-017, SRS-INV-018 |
| EXH-24 | Goods receiving mismatch | EXC-10 | The counted quantity differs from the supplier's document. | The counted quantity is added; the difference is recorded with the receipt. | Visible with the receipt. | RULE-SUP-003, RULE-SUP-004 | SRS-SUP-002, SRS-SUP-004 |
| EXH-25 | Cash collection discrepancy | EXC-13 | Cash handed over differs from cash recorded as collected. | The recorded collection stands; the difference is recorded against the collector. | Visible to the Accountant. | RULE-FIN-003 | SRS-PAY-019 |
| EXH-26 | Refund failure | EXC-14 | Payment of an approved refund fails. | Not counted as refunded; remains owed; executed again without a new approval. | Visible to the Accountant. | RULE-REF-009 | SRS-RET-014 |
| EXH-27 | Duplicate refund request | EXC-15 | A second request for the same amount and reason is raised. | Identified before approval; not paid twice. | Visible to the approver. | RULE-REF-010, RULE-REF-005 | SRS-RET-013 |
| EXH-28 | One person holds both roles | EXC-21 | The same person tries to approve and execute, or request and approve. | Refused unless the approved oversight arrangement applies, in which case its use is recorded. | Visible to the Business Owner. | RULE-AUT-006, RULE-AUT-007 | SRS-SEC-008, SRS-SEC-009 |
| EXH-29 | Interrupted checkout | EXC-19 | The session ends during checkout. | Before confirmation nothing exists; after confirmation one order exists and the customer can find it. | Cart persists (SEL-37). | RULE-CHK-013 | SRS-SAL-023, SRS-NFR-015 |
| EXH-30 | Data migration validation failure | — | Imported records are incomplete, invalid, or duplicated, or counts do not agree. | Invalid records are reported and not loaded; opening stock is not applied until approved. | Migration verification report; staff correct and re-import. | RULE-DAT-005, RULE-SKU-002 | SRS-MIG-002, SRS-MIG-003, SRS-MIG-007 |

---

## 21. Localization and Accessibility Requirements

### 21.1 Localization

Khmer is the default storefront language with English switching (SEL-33). The dashboard is English initially and localization-ready (SEL-34). Bilingual content is maintained by an authorized catalog administrator (SEL-24); automatic translation is not assumed.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-LOC-001 | **Khmer storefront.** The system shall make every Customer Storefront function usable in Khmer. *Rationale: Khmer storefront is confirmed (CON-12).* | BR-LOC-001 | RULE-LOC-001 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT, BAT |
| SRS-LOC-002 | **English storefront.** The system shall make every Customer Storefront function usable in English. *Rationale: English storefront is confirmed (CON-12).* | BR-LOC-002 | RULE-LOC-001 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT, BAT |
| SRS-LOC-003 | **Khmer by default.** The system shall present the Customer Storefront in Khmer to a first-time visitor. *Rationale: Selected default language (SEL-33).* | BR-LOC-003 | RULE-LOC-008 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-LOC-004 | **Language switching.** The system shall let a customer switch between Khmer and English at any time without altering their cart or any order. *Rationale: Customers choose their language.* | BR-LOC-003 | RULE-LOC-002 | Customer (STK-09) | Must Have, R1 | Established Baseline | — | FT |
| SRS-LOC-005 | **Bilingual published content.** The system shall present all business-published customer content, including product information, policies, and contact information, in the customer's selected language. *Rationale: All customer content is bilingual.* | BR-LOC-004 | RULE-LOC-003 | Customer (STK-09) | Must Have, R1 | Established Baseline | UBD-50 | FT, IN |
| SRS-LOC-006 | **Localized system messages.** The system shall present customer-facing system messages, including validation, error, and status messages, in the customer's selected language. *Rationale: Customers must understand outcomes.* | BR-LOC-004, BR-LOC-008 | RULE-LOC-003, RULE-LOC-006 | Customer (STK-09) | Must Have, R1 | Established Baseline | via rules: UBD-25, UBD-50 | FT |
| SRS-LOC-007 | **No silent substitution.** The system shall not replace missing content in one language with the other language or with automatic translation unless the business approves it. *Rationale: Automatic translation is not assumed.* | BR-LOC-004 | RULE-LOC-005 | System | Must Have, R1 | Proposed | UBD-50 | FT |
| SRS-LOC-008 | **Bilingual content maintenance.** The system shall let an authorized catalog administrator maintain the Khmer and English versions of customer-facing content and show where either version is missing. *Rationale: Selected content ownership (SEL-24).* | BR-CAT-008, BR-LOC-004 | RULE-LOC-012, RULE-LOC-004 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-50; via rules: UBD-41 | FT |
| SRS-LOC-009 | **Khmer text rendering.** The system shall display Khmer Unicode text correctly and legibly in the storefront, in notifications, and in documents customers receive. *Rationale: Khmer must render correctly.* | BR-LOC-006 | RULE-LOC-013 | Customer (STK-09) | Must Have, R1 | Proposed | — | FT, DM |
| SRS-LOC-010 | **Currency presentation.** The system shall present USD and KHR amounts in the formats and rounding the business approves for customers in Cambodia. *Rationale: Rounding and presentation are deferred.* | BR-LOC-005 | RULE-LOC-009 | Customer (STK-09) | Must Have, R1 | Conditional · payment-dependent | UBD-09, UBD-54 | FT |
| SRS-LOC-011 | **Cambodian contact and address formats.** The system shall accept phone numbers and addresses in the forms used in Cambodia. *Rationale: Address structure is not decided.* | BR-LOC-007 | RULE-LOC-010 | Customer (STK-09) | Must Have, R1 | Proposed | UBD-13 | FT |
| SRS-LOC-012 | **English dashboard.** The system shall present the Administration Dashboard in English in Release 1. *Rationale: Selected dashboard language (SEL-34).* | BR-LOC-009 | RULE-LOC-011 | Authorized staff (roles per UBD-27) | Should Have, R1 | Selected — Pending Formal Business Approval | — | IN |
| SRS-LOC-013 | **Dashboard localization readiness.** The system shall keep Administration Dashboard text separate from its behaviour so that another language can be added without changing business behaviour. *Rationale: Localization-ready dashboard (SEL-34).* | BR-LOC-009 | RULE-LOC-011 | Authorized staff (roles per UBD-27) | Should Have, R1 | Selected — Pending Formal Business Approval | — | IN, AN |

### 21.2 Accessibility

WCAG 2.2 AA is the selected design and testing target (SEL-36). It is not a claim of conformance.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-NFR-031 | **Accessibility target.** The system shall be designed and tested against WCAG 2.2 AA for the Customer Storefront and the Administration Dashboard, without claiming conformance until assessed. *Rationale: Selected accessibility target (SEL-36).* | BR-CUS-015 | — | Authorized staff (roles per UBD-27) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-51 | AT |
| SRS-NFR-032 | **Keyboard operation.** The system shall make every interactive function operable by keyboard with a visible focus indicator. *Rationale: WCAG 2.2 AA target.* | BR-CUS-015 | — | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |
| SRS-NFR-033 | **Assistive technology support.** The system shall expose the name, role, and state of interactive controls to assistive technologies such as screen readers. *Rationale: WCAG 2.2 AA target.* | BR-CUS-015 | — | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |
| SRS-NFR-034 | **Labels and validation messages.** The system shall give every form field a meaningful label and present validation messages that identify the field and are announced to assistive technologies. *Rationale: Accessible forms.* | BR-CUS-015 | — | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |
| SRS-NFR-035 | **Text alternatives.** The system shall let authorized staff maintain text alternatives for product images in Khmer and English and present them to customers. *Rationale: Images need text alternatives.* | BR-CUS-015, BR-CAT-008 | RULE-LOC-003 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-50 | AT |
| SRS-NFR-036 | **Contrast.** The system shall present text and essential interface elements with contrast meeting the WCAG 2.2 AA target. *Rationale: WCAG 2.2 AA target.* | BR-CUS-015 | — | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |
| SRS-NFR-037 | **Language of content.** The system shall identify the language of content so that assistive technologies present Khmer and English correctly. *Rationale: Bilingual accessibility.* | BR-CUS-015, BR-LOC-006 | RULE-LOC-013 | Customer (STK-09) | Must Have, R1 | Derived | — | AT |
| SRS-NFR-041 | **Status not by colour alone.** The system shall convey order, payment, stock, and validation states by text or symbol as well as by colour. *Rationale: WCAG 2.2 AA target; staff read many states (BA-004 Section 21).* | BR-CUS-015 | — | Authorized staff (roles per UBD-27) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |
| SRS-NFR-042 | **Accessible language switch.** The system shall make the language switch reachable by keyboard and assistive technology and identifiable by a user who cannot read the language currently shown. *Rationale: Language switching must work for everyone (BA-004 Section 21).* | BR-CUS-015, BR-LOC-003 | RULE-LOC-002 | Customer (STK-09) | Must Have, R1 | Selected — Pending Formal Business Approval | — | AT |

---

## 22. Data Migration and Operational Transition

### 22.1 Approach

The existing business keeps paper or manual records (SEL-03); no existing electronic inventory system is assumed. The selected approach (SEL-05, SEL-39) is a verified product catalog, an opening inventory from a physical count with a verified initial import, and historical data only if required. No source file format is assumed, and no migration script is part of this document.

### 22.2 Requirements

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-MIG-001 | **Initial product setup.** The system shall let authorized staff enter or import verified product information, categories, variants, SKUs, and prices before launch. *Rationale: Verified catalog migration (SEL-39).* | BR-MIG-001, BR-MIG-004 | RULE-DAT-005 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-03 | FT, BAT |
| SRS-MIG-002 | **Import validation.** The system shall validate imported product records for required information, SKU uniqueness, valid USD prices, and content in both languages, and shall report invalid records without loading them. *Rationale: Data placed in the platform must be checked.* | BR-MIG-004 | RULE-DAT-005, RULE-SKU-002, RULE-PRI-003, RULE-LOC-004 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-41, UBD-06; via rules: UBD-03 | FT, DI |
| SRS-MIG-003 | **Duplicate detection.** The system shall detect duplicate products or SKUs within an import and against existing records. *Rationale: Duplicates break SKU uniqueness.* | BR-MIG-004, BR-CAT-004 | RULE-SKU-002 | Catalog administrator (STK-02; UBD-50) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-06 | FT, DI |
| SRS-MIG-004 | **Opening stock recording.** The system shall record each SKU's opening sellable and damaged quantities, from a verified physical count, as the first movements in its history. *Rationale: Physical count and verified import (SEL-05).* | BR-MIG-006 | RULE-INV-022, RULE-INV-008 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-05; via rules: UBD-61 | FT, DI |
| SRS-MIG-005 | **Count against existing records.** The system shall let authorized staff record, for each SKU, the counted quantity and the quantity in the existing records, and show the differences before opening stock is approved. *Rationale: Counts are compared with existing records (BR-MIG-005).* | BR-MIG-005, BR-MIG-002 | RULE-INV-022 | Inventory Manager (STK-03) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-05; via rules: UBD-61 | FT, BAT |
| SRS-MIG-006 | **Initial online allocation.** The system shall record the initial online allocation of each SKU in the quantities the business decides. *Rationale: Allocation quantities are undecided.* | BR-MIG-006 | RULE-INV-025 | Inventory Manager (STK-03) | Must Have, R1 | Conditional | UBD-61 | FT |
| SRS-MIG-007 | **Opening stock approval.** The system shall apply opening stock only after an authorized person approves it, recording who imported it and who approved it. *Rationale: Opening stock must be approved.* | BR-MIG-006 | RULE-INV-022, RULE-AUD-004 | Business Owner (STK-01) | Must Have, R1 | Selected — Pending Formal Business Approval | UBD-05, UBD-27; via rules: UBD-61 | FT, ST |
| SRS-MIG-008 | **Migration verification report.** The system shall produce, for business verification before launch, a report of the loaded catalog and opening stock by SKU. *Rationale: The business accepts migrated data.* | BR-MIG-004, BR-MIG-012 | RULE-DAT-005 | Business Owner (STK-01) | Must Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-03 | FT, BAT |
| SRS-MIG-009 | **No existing electronic system.** The system shall not require an existing electronic inventory or sales system as a data source or integration. *Rationale: Existing records are paper or manual (SEL-03).* | BR-MIG-002 | RULE-INV-021 | System | Must Have, R1 | Selected — Pending Formal Business Approval | via rules: UBD-47, UBD-61 | IN |
| SRS-MIG-010 | **Historical data import.** The system shall import historical records only if the business requires them, and then only after the validation of SRS-MIG-002 adapted to those records. *Rationale: Historical data only if required (SEL-39).* | BR-MIG-011 | RULE-DAT-006 | Catalog administrator (STK-02; UBD-50) | Could Have, R1 | Conditional | UBD-04 | FT |
| SRS-MIG-011 | **Existing customer records.** The system shall import existing customer records only if the business decides to, on a basis consistent with the approved privacy policy. *Rationale: Customer data migration is undecided.* | BR-MIG-003 | RULE-DAT-006, RULE-CUS-010 | Administrator (STK-02) | Could Have, R1 | Conditional | UBD-04, UBD-29 | FT |

### 22.3 Transition Activities Outside the Software

Defining new working practices (BR-MIG-007), training staff (BR-MIG-008), business acceptance testing (BR-MIG-012), the operational readiness review, and the Business Owner's launch approval (BR-MIG-009, SEL-41) are business activities. The software supports them through the migration verification report (SRS-MIG-008), staff guidance (SRS-NFR-024), and the verification strategy in Section 27.

---

## 23. Reporting and Audit Requirements

### 23.1 Reporting

Release 1 provides operational reports. Advanced analytics are Release 2 (BR-RPT-010). No financial metric, target, or dashboard layout is defined.

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-RPT-001 | **Sales report.** The system shall report what was sold over a chosen period. *Rationale: Sales visibility.* | BR-RPT-001 | RULE-CUR-017 | Business Owner (STK-01) | Must Have, R1 | Proposed · payment-dependent | via rules: UBD-59 | FT |
| SRS-RPT-002 | **Order report.** The system shall report the number and state of orders over a chosen period. *Rationale: Order visibility.* | BR-RPT-002 | RULE-ORD-009 | Order Manager (STK-04) | Should Have, R1 | Proposed | — | FT |
| SRS-RPT-003 | **Payment report.** The system shall report payments received by method and currency over a chosen period. *Rationale: Payment visibility.* | BR-RPT-003 | RULE-CUR-017, RULE-FIN-005 | Accountant (STK-05) | Must Have, R1 | Proposed · payment-dependent | UBD-59 | FT |
| SRS-RPT-004 | **Inventory report.** The system shall report current sellable, reserved, available, damaged, and returned-awaiting-inspection stock by SKU. *Rationale: Inventory visibility.* | BR-RPT-004 | RULE-INV-006 | Inventory Manager (STK-03) | Should Have, R1 | Proposed | via rules: UBD-61 | FT |
| SRS-RPT-005 | **Stock movement report.** The system shall report stock movements by period, SKU, and movement type, including allocation transfers. *Rationale: Movement and transfer review (SOD-08 control).* | BR-RPT-005, BR-INV-016 | RULE-INV-007, RULE-INV-023 | Inventory Manager (STK-03) | Should Have, R1 | Proposed | via rules: UBD-61 | FT |
| SRS-RPT-006 | **Refund report.** The system shall report refunds with amounts, currencies, and reasons over a chosen period. *Rationale: Refund visibility.* | BR-RPT-006 | RULE-REF-014 | Accountant (STK-05) | Should Have, R1 | Proposed | — | FT |
| SRS-RPT-007 | **Fulfillment report.** The system shall report delivery and pickup outcomes, including failed deliveries and uncollected orders, over a chosen period. *Rationale: Fulfillment visibility.* | BR-RPT-007 | RULE-DLV-011, RULE-PUP-010 | Order Manager (STK-04) | Should Have, R1 | Proposed · payment-dependent | via rules: UBD-19, UBD-21 | FT |
| SRS-RPT-008 | **Cancellation and return report.** The system shall report cancellations and returns with their reasons and outcomes over a chosen period. *Rationale: Proposed decomposition of order and refund reporting.* | BR-RPT-002, BR-RPT-006 | RULE-CAN-008, RULE-RET-008 | Order Manager (STK-04) | Should Have, R1 | Proposed | — | FT |
| SRS-RPT-009 | **Performance summary.** The system shall give the Business Owner a summary of how the online business is performing over a chosen period, without predefined targets. *Rationale: No targets are set (UBD-34). Proposed content in FR-ADM-008.* | BR-RPT-008 | — | Business Owner (STK-01) | Should Have, R1 | Proposed | UBD-34 | FT, BAT |
| SRS-RPT-010 | **Reconciliation reports.** The system shall provide the reports the Accountant needs to reconcile payments and refunds against orders. *Rationale: Reconciliation support.* | BR-RPT-009 | RULE-FIN-011 | Accountant (STK-05) | Must Have, R1 | Conditional | UBD-23, UBD-46 | FT, BAT |
| SRS-RPT-011 | **Administrative activity report.** The system shall let appointed reviewers view the audit record of administrative actions by period, person, and action type. *Rationale: Audit review by someone other than the actor.* | BR-SEC-006 | RULE-AUD-007, RULE-AUT-014 | Business Owner (STK-01) | Must Have, R1 | Proposed | UBD-27 | FT, ST |
| SRS-RPT-012 | **Report access.** The system shall show each report only to staff whose role grants it. *Rationale: Reports expose financial data.* | BR-SEC-004 | RULE-AUT-010 | System | Must Have, R1 | Established Baseline | UBD-27 | ST |

### 23.2 Audit

| ID | Requirement | Source requirements | Business rules | Actor | Priority, release | Maturity | Dependencies | Verification |
|---|---|---|---|---|---|---|---|---|
| SRS-SEC-016 | **Audit record of administrative actions.** The system shall record the administrative actions listed in NFR-OBS-009 with who performed them, what was done, to which record, and when. *Rationale: Administrative audit logs are confirmed; scope defined in Version 1.1 (Section 30, finding 10).* | BR-SEC-006, BR-SEC-007 | RULE-AUD-001, RULE-AUD-002 | System | Must Have, R1 | Established Baseline | — | FT, DI |
| SRS-SEC-017 | **Values before and after.** The system shall record, for an action that changes a value, the previous and the resulting value. *Rationale: Changes must be explainable.* | BR-SEC-006, BR-SEC-007 | RULE-AUD-002 | System | Must Have, R1 | Proposed | — | DI |
| SRS-SEC-018 | **Reasons for sensitive actions.** The system shall require a reason for stock adjustments, cancellations by staff, refunds, and price changes outside the normal course. *Rationale: Sensitive actions are explained.* | BR-SEC-005 | RULE-AUD-003 | Authorized staff (roles per UBD-27) | Must Have, R1 | Proposed | — | FT |
| SRS-SEC-019 | **Tamper-resistant audit record.** The system shall prevent staff from altering or deleting the audit record. *Rationale: The record cannot be altered.* | BR-SEC-006 | RULE-AUD-005 | System | Must Have, R1 | Established Baseline | — | ST, DI |
| SRS-SEC-020 | **Order-caused changes.** The system shall record changes made in the course of an order, such as reservations and their release, as caused by that order. *Rationale: Inventory changes are attributable.* | BR-INV-013 | RULE-AUD-009, RULE-INV-018 | System | Must Have, R1 | Derived | — | DI |
| SRS-SEC-021 | **Audit records limit exposure.** The system shall keep in audit records no more personal or payment information than is needed to identify the action. *Rationale: Privacy-aware logging.* | BR-SEC-003 | RULE-AUD-006 | System | Must Have, R1 | Derived | UBD-29 | IN, ST |
| SRS-SEC-022 | **Audit retention.** The system shall keep audit records for the period the approved retention policy sets. *Rationale: Retention is unresolved.* | BR-SEC-006 | RULE-AUD-008 | Platform operations (STK-14) | Must Have, R1 | Conditional | UBD-29 | IN |

---

## 24. Release Scope and Implementation Dependencies

### 24.1 Release Boundaries

| Release | Must Have | Should Have | Could Have | Won't Have | Total |
|---|---|---|---|---|---|
| R1 | 299 | 51 | 2 | 0 | 352 |
| R2 | 0 | 1 | 3 | 0 | 4 |
| R3 | 0 | 0 | 0 | 0 | 0 |
| **Total** | **299** | **52** | **5** | **0** | **356** |

The business baseline places 167 business requirements in Release 1, 10 in Release 2, and 3 in Release 3 (BA-002 Section 28). Release 3 items have no SRS requirement yet. No Won't Have requirement is specified; the Won't Have business requirements are listed as exclusions in Section 7.2.

### 24.2 Release Boundary Check

Each SRS requirement's release was compared with the releases of its source requirements: 0 mismatches. Each SRS requirement's priority was compared with its sources' priorities: 0 differ. Recommended priority changes are listed in Section 24.5 and have not been applied. No Release 1 business requirement is left without a disposition, and no Release 1 business requirement is served only by a later-release SRS requirement (0 found).

### 24.3 Proposed Implementation Milestones

The milestones below are a **proposed** way to divide Release 1 work into manageable groups. They are not an approved schedule, they carry no dates or costs, and they do not move any requirement out of Release 1. Cross-cutting requirements (security, reliability, information integrity, observability) apply from the first milestone in which the affected capability is built.

| Milestone | Scope | Requirements | Count |
|---|---|---|---|
| R1-M1 | Platform Foundation | SRS-ADM-001, SRS-ADM-010, SRS-SEC-001 to SRS-SEC-012, SRS-SEC-014 to SRS-SEC-022, SRS-LOC-012, SRS-LOC-013, SRS-NFR-001 to SRS-NFR-010, SRS-NFR-020 to SRS-NFR-024, SRS-DAT-001 to SRS-DAT-007, SRS-INT-007 | 48 |
| R1-M2 | Inventory and Catalog Operations | SRS-CAT-010 to SRS-CAT-022, SRS-INV-001 to SRS-INV-020, SRS-CUR-001 to SRS-CUR-007, SRS-CUR-010 to SRS-CUR-012, SRS-CUR-014, SRS-SUP-001 to SRS-SUP-005, SRS-ADM-002, SRS-ADM-003, SRS-ADM-008, SRS-MIG-001 to SRS-MIG-011, SRS-INT-004 | 64 |
| R1-M3 | Customer Commerce | SRS-CAT-001 to SRS-CAT-009, SRS-INV-021 to SRS-INV-034, SRS-CUS-001 to SRS-CUS-014, SRS-CUS-021, SRS-SAL-001 to SRS-SAL-026, SRS-ORD-001 to SRS-ORD-019, SRS-PAY-001, SRS-PAY-003 to SRS-PAY-009, SRS-PAY-011, SRS-PAY-012, SRS-PAY-016, SRS-PAY-018, SRS-PAY-021, SRS-ADM-004, SRS-ADM-007, SRS-LOC-001 to SRS-LOC-011, SRS-INT-003, SRS-INT-005 | 111 |
| R1-M4 | Fulfillment Operations | SRS-FUL-001 to SRS-FUL-031, SRS-PAY-013, SRS-PAY-014, SRS-ADM-006 | 34 |
| R1-M5 | Commercial Completion | SRS-CUS-017 to SRS-CUS-020, SRS-ORD-020 to SRS-ORD-026, SRS-RET-001 to SRS-RET-014, SRS-ADM-005, SRS-ADM-009, SRS-ADM-011, SRS-NOT-001 to SRS-NOT-014, SRS-RPT-001 to SRS-RPT-009, SRS-RPT-011, SRS-RPT-012, SRS-INT-002 | 54 |
| R1-M6 | Financial and Launch Readiness | SRS-RET-015, SRS-PAY-002, SRS-PAY-010, SRS-PAY-015, SRS-PAY-017, SRS-PAY-019, SRS-PAY-020, SRS-PAY-022, SRS-CUR-008, SRS-CUR-009, SRS-CUR-013, SRS-SEC-013, SRS-RPT-010, SRS-INT-001 | 14 |
| Cross-cutting | Quality attributes applied from the first relevant milestone | SRS-NFR-011 to SRS-NFR-019, SRS-NFR-025 to SRS-NFR-042 | 27 |
| Later release | Release 2 | SRS-CUS-015, SRS-CUS-016, SRS-SUP-006, SRS-INT-006 | 4 |
| **Total** | | | **356** |

R1-M6 contains only requirements whose content is deferred or that depend on deferred reconciliation decisions; every integrity requirement for payments and money (for example SRS-PAY-003, SRS-PAY-007, SRS-PAY-008, SRS-RET-012) is placed with the capability it protects.

### 24.4 Ordering Constraints

- **Integrity first.** Order consistency, stock integrity, financial record integrity, and authorization are built with the capabilities they protect, not in R1-M6 (CON-08). R1-M6 holds only requirements whose content is deferred.
- **Payment-dependent work may move earlier.** Once the payment decisions are made, payment specification and provider integration may need to start before R1-M3 is finished, because checkout, order confirmation, expiry, and refunds depend on them.
- **Migration before trading.** Catalog and opening stock (R1-M2) must be verified before any trading test that depends on real stock.
- **Approval before launch.** No milestone ends in commercial launch. Launch follows business acceptance testing, an operational readiness review, and the Business Owner's approval (SEL-41).

### 24.5 Recommended Changes for Review

These are recommendations from this specification. None has been applied.

| Requirement | Current priority | Recommendation | Reason |
|---|---|---|---|
| SRS-NFR-012 Reporting isolation | Must Have, from its sources | Should Have | Keeping reports from delaying order placement is a quality refinement of Must Have sales and reporting needs; Should Have is recommended. |
| SRS-NFR-027 Input preserved on error | Must Have, from its sources | Should Have | Preserving entered information on error improves a Must Have purchasing need but is not essential to it; Should Have is recommended. |
| SRS-SEC-007, SRS-SEC-008 (and BR-SEC-002) | Should Have, from BR-SEC-002 | Raise to Must Have | Must Have requirements depend on them (finding 1 in Section 26.7). Version 1.1 applies Must Have to SRS-SEC-007 and SRS-SEC-008 as an engineering safeguard; the business priority awaits amendment BA-A01 (Section 30). |
| BR-CUS-012 placement | Release 2 | Keep, or confirm with UBD-38 | The brief lists reviews in the storefront; the baseline does not place them in Release 1. |

---

## 25. Deferred and Unresolved Requirements

The BA-002 register (Section 31) remains the single authoritative record of business decisions. This section adds only the software impact of each decision; it does not change any status.

### 25.1 Summary

| Register status | Decisions |
|---|---|
| Selected, pending formal approval | 12 |
| Partially resolved | 20 |
| Deferred | 11 |
| Unresolved | 20 |
| **Total** | **63** |

By required resolution stage: 12 await formal approval only, 3 block the affected software requirements, 16 block implementation, 25 block commercial launch, and 7 can wait for a later release. 46 decisions are cited by at least one SRS requirement, directly or through its rules; the others affect business activities rather than software behaviour, or are selections already reflected in requirement text.

### 25.2 Payment-Dependent Requirements

A requirement is payment-dependent when it depends, directly or through its rules, on a deferred payment or currency decision (UBD-07 to UBD-11, UBD-21, UBD-57, UBD-59), or belongs to payment or currency capability.

| Requirement | Maturity | Deferred decisions |
|---|---|---|
| SRS-INV-027 Release on expiry | Conditional | UBD-11 |
| SRS-INV-028 Offline-payment orders | Selected — Pending Formal Business Approval | UBD-11 |
| SRS-INV-032 Failed payment keeps the reservation | Conditional | UBD-11 |
| SRS-INV-033 No oversold order from late payment | Derived | UBD-57 |
| SRS-SAL-016 Payment methods by fulfillment method | Conditional | UBD-11 |
| SRS-ORD-004 Order amounts snapshot | Established Baseline | UBD-10 |
| SRS-ORD-009 Order confirmation rule | Conditional | UBD-11 |
| SRS-ORD-010 Independent lifecycles | Established Baseline | UBD-11 |
| SRS-ORD-025 Cancelling a paid order | Conditional | UBD-21 |
| SRS-FUL-007 Dispatch eligibility | Derived | UBD-11 |
| SRS-FUL-012 Failed delivery recording | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-FUL-013 Failed delivery review | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-FUL-020 Ready for pickup | Derived | UBD-11 |
| SRS-FUL-025 Payment before handover | Conditional | UBD-11 |
| SRS-FUL-027 Uncollected orders visibility | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-FUL-028 No automatic pickup cancellation | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-FUL-029 Uncollected reminders | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-FUL-030 Uncollected order review | Selected — Pending Formal Business Approval | UBD-21 |
| SRS-RET-003 Return decision | Conditional | UBD-21 |
| SRS-RET-004 Return eligibility rules | Conditional | UBD-21 |
| SRS-RET-007 A return is not a refund | Derived | UBD-21 |
| SRS-RET-009 Refund request | Established Baseline | UBD-21 |
| SRS-RET-010 Refund approval | Established Baseline | Payment or currency capability |
| SRS-RET-011 Refund execution | Established Baseline | UBD-11, UBD-21 |
| SRS-RET-012 Refundable amount | Derived | Payment or currency capability |
| SRS-RET-013 Duplicate refund requests | Derived | Payment or currency capability |
| SRS-RET-014 Refund completion | Conditional | UBD-11, UBD-21 |
| SRS-RET-015 Refund method, currency, and amount rules | Deferred | UBD-11, UBD-21 |
| SRS-PAY-001 Approved payment methods | Established Baseline | UBD-11 |
| SRS-PAY-002 Online payment capability | Deferred | UBD-10, UBD-11 |
| SRS-PAY-003 Payment verification | Established Baseline | UBD-11 |
| SRS-PAY-004 Payment attempt records | Established Baseline | Payment or currency capability |
| SRS-PAY-005 Amount and currency check | Conditional | UBD-10 |
| SRS-PAY-006 Payment lifecycle | Conditional | UBD-11 |
| SRS-PAY-007 No duplicate charge | Established Baseline | UBD-11 |
| SRS-PAY-008 Duplicate confirmations | Derived | Payment or currency capability |
| SRS-PAY-009 Failed or abandoned payment | Derived | Payment or currency capability |
| SRS-PAY-010 Payment retry | Deferred | UBD-11 |
| SRS-PAY-011 Payment expiry | Conditional | UBD-11 |
| SRS-PAY-012 Pending payments hold release | Derived | Payment or currency capability |
| SRS-PAY-013 Offline payment recording | Conditional | Payment or currency capability |
| SRS-PAY-014 Cash handover recording | Conditional | Payment or currency capability |
| SRS-PAY-015 Payments outside the normal course | Deferred | UBD-11, UBD-57 |
| SRS-PAY-016 Financial traceability | Established Baseline | Payment or currency capability |
| SRS-PAY-017 Payment reconciliation | Conditional | UBD-10 |
| SRS-PAY-018 Reconciliation does not rewrite records | Derived | Payment or currency capability |
| SRS-PAY-019 Cash collected against handed over | Conditional | Payment or currency capability |
| SRS-PAY-020 Settlement and provider fees | Deferred | UBD-10, UBD-11 |
| SRS-PAY-021 Distinct financial figures | Derived | UBD-59 |
| SRS-PAY-022 Tax and invoice records | Deferred | Payment or currency capability |
| SRS-CUR-001 USD price per SKU | Established Baseline | Payment or currency capability |
| SRS-CUR-002 Price change control | Established Baseline | Payment or currency capability |
| SRS-CUR-003 Prices not retroactive | Established Baseline | Payment or currency capability |
| SRS-CUR-004 Supported currencies | Established Baseline | Payment or currency capability |
| SRS-CUR-005 KHR derived from USD | Established Baseline | UBD-09 |
| SRS-CUR-006 One controlled rate | Conditional | UBD-07, UBD-08 |
| SRS-CUR-007 No KHR without a valid rate | Derived | Payment or currency capability |
| SRS-CUR-008 Rate source and frequency | Deferred | UBD-07, UBD-08 |
| SRS-CUR-009 Consistent conversion and rounding | Deferred | UBD-09 |
| SRS-CUR-010 Currency stated with every amount | Established Baseline | Payment or currency capability |
| SRS-CUR-011 Exact monetary arithmetic | Established Baseline | Payment or currency capability |
| SRS-CUR-012 Rate preserved with transactions | Established Baseline | Payment or currency capability |
| SRS-CUR-013 Transaction and payment currency | Deferred | UBD-10, UBD-11 |
| SRS-CUR-014 Currencies not mixed in reports | Derived | UBD-59 |
| SRS-RPT-001 Sales report | Proposed | UBD-59 |
| SRS-RPT-003 Payment report | Proposed | UBD-59 |
| SRS-RPT-007 Fulfillment report | Proposed | UBD-21 |
| SRS-LOC-010 Currency presentation | Conditional | UBD-09 |
| SRS-INT-001 Payment provider interface | Deferred | UBD-10, UBD-11 |
| SRS-NFR-010 Payment instrument data | Proposed | UBD-11 |

70 requirements are payment-dependent: 10 Deferred, 18 Conditional, and 42 whose obligation holds whatever is decided, with only their detail waiting on the decision.

### 25.3 Impact by Decision

"Stage" is the required resolution stage from the BA-002 register. The impact columns follow from it: a decision that blocks the SRS prevents the affected requirement from being finalized; one that blocks implementation leaves the requirement written but its content open; one that blocks launch can be built as a configurable value or assignment but must be settled before trading.

| Decision | Status | Stage | Decision authority | SRS requirements | Capabilities | Specification | Implementation | Testing | Launch |
|---|---|---|---|---|---|---|---|---|---|
| UBD-01 Existing retail inventory synchronization | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-02 Existing inventory and sales systems | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-03 Product data import requirements | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-MIG-001; via rules: SRS-MIG-002, SRS-MIG-008 | Data Migration and Transition | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-04 Historical data migration | Partially resolved | Can be deferred to a later release | Business Owner (STK-01) | SRS-MIG-010, SRS-MIG-011 | Data Migration and Transition | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-05 Opening inventory quantities | Selected | Awaits formal approval only | Business Owner (STK-01) | SRS-MIG-004, SRS-MIG-005, SRS-MIG-007 | Data Migration and Transition | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-06 Existing SKU standards | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CAT-013, SRS-CAT-014, SRS-CAT-021, SRS-MIG-002, SRS-MIG-003 | Data Migration and Transition, Product and Catalog Management | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-07 Exchange rate source | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-CUR-006, SRS-CUR-008 | Currency Management | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-08 Exchange rate update frequency | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-CUR-006, SRS-CUR-008 | Currency Management | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-09 Currency rounding, including how KHR amounts are rounded and presented | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-CUR-005, SRS-CUR-009, SRS-LOC-010 | Currency Management, Localization | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-10 Payment settlement currencies and the currencies the payment gateway accepts | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-ORD-004, SRS-PAY-002, SRS-PAY-005, SRS-PAY-017, SRS-PAY-020, SRS-CUR-013, SRS-INT-001 | Currency Management, External Interfaces, Order Management, Payment Capability and Refunds | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-11 Payment gateway selection | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-INV-027, SRS-INV-032, SRS-SAL-016, SRS-ORD-009, SRS-FUL-007, SRS-FUL-020, SRS-FUL-025, SRS-RET-011, SRS-RET-014, SRS-RET-015, SRS-PAY-001 to SRS-PAY-003, SRS-PAY-006, SRS-PAY-007, SRS-PAY-010, SRS-PAY-011, SRS-PAY-015, SRS-PAY-020, SRS-CUR-013, SRS-NFR-010, SRS-INT-001; via rules: SRS-INV-028, SRS-ORD-010 | Currency Management, External Interfaces, Home Delivery, Inventory Management, Order Management, Payment Capability and Refunds, Security, Shopping Cart and Checkout, Store Pickup | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-12 Delivery provider selection | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-FUL-001, SRS-FUL-005, SRS-FUL-006, SRS-FUL-009, SRS-FUL-010, SRS-FUL-016, SRS-NOT-004, SRS-INT-006; via rules: SRS-ADM-006 | Administration Dashboard, External Interfaces, Home Delivery, Notifications | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-13 Delivery service areas | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CUS-007, SRS-SAL-011, SRS-SAL-013, SRS-FUL-001, SRS-FUL-002, SRS-LOC-011 | Customer Accounts, Home Delivery, Localization, Shopping Cart and Checkout | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-14 Delivery pricing | Unresolved | Blocks the affected software requirements | Business Owner (STK-01) | SRS-CUS-020, SRS-SAL-020, SRS-RET-015; via rules: SRS-SAL-019 | Customer Accounts, Payment Capability and Refunds, Shopping Cart and Checkout | Blocks finalizing the affected requirements | Cannot be built in final form | Expected results unknown | Blocks launch |
| UBD-15 Inventory reservation expiration | Partially resolved | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-INV-027, SRS-INV-028, SRS-INV-032, SRS-PAY-006, SRS-PAY-009 to SRS-PAY-011; via rules: SRS-INV-033, SRS-PAY-015 | Inventory Management, Payment Capability and Refunds | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-16 Guest order verification | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-17 Pickup verification | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-18 Uncollected pickup orders | Selected | Awaits formal approval only | Business Owner (STK-01) | SRS-ORD-018 | Order Management | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-19 Failed delivery procedures, including refused cash-on-delivery orders and the handover of collected cash | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-ORD-018, SRS-FUL-011 to SRS-FUL-014, SRS-FUL-016, SRS-PAY-013, SRS-PAY-014, SRS-PAY-019; via rules: SRS-INV-030, SRS-ORD-022, SRS-FUL-006, SRS-FUL-015, SRS-ADM-005, SRS-RPT-007 | Administration Dashboard, Cancellation and Returns, Home Delivery, Inventory Management, Order Management, Payment Capability and Refunds, Reporting | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-20 Return eligibility | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-INV-013, SRS-CUS-020, SRS-RET-001, SRS-RET-003, SRS-RET-004; via rules: SRS-INV-003, SRS-ORD-022, SRS-RET-005, SRS-RET-006 | Cancellation and Returns, Customer Accounts, Inventory Management | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-21 Refund policies | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-ORD-025, SRS-FUL-030, SRS-RET-007, SRS-RET-009, SRS-RET-011, SRS-RET-014, SRS-RET-015; via rules: SRS-FUL-012, SRS-FUL-013, SRS-FUL-027 to SRS-FUL-029, SRS-RET-003, SRS-RET-004, SRS-RPT-007 | Cancellation and Returns, Home Delivery, Payment Capability and Refunds, Reporting, Store Pickup | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-22 Tax requirements | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01), on qualified tax advice | SRS-SAL-019, SRS-PAY-022 | Payment Capability and Refunds, Shopping Cart and Checkout | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-23 Invoice requirements | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01), on qualified tax advice | SRS-PAY-022, SRS-RPT-010 | Payment Capability and Refunds, Reporting | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-24 Administration Dashboard languages | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-25 Notification channels and providers | Partially resolved | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-CUS-001, SRS-CUS-003, SRS-CUS-005, SRS-CUS-010, SRS-SAL-011, SRS-ORD-026, SRS-FUL-029, SRS-NOT-001 to SRS-NOT-006, SRS-NOT-008, SRS-NOT-009, SRS-NOT-012, SRS-INT-002, SRS-INT-003; via rules: SRS-CUS-021, SRS-ORD-007, SRS-FUL-018, SRS-PAY-009, SRS-ADM-011, SRS-NOT-007, SRS-LOC-006 | Administration Dashboard, Cancellation and Returns, Customer Accounts, External Interfaces, Localization, Notifications, Order Management, Payment Capability and Refunds, Shopping Cart and Checkout, Store Pickup | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-26 Customer support channels | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-27 Staff responsibilities | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CUS-019, SRS-RET-003, SRS-CUR-002, SRS-ADM-008, SRS-SEC-002 to SRS-SEC-007, SRS-SEC-011, SRS-SEC-012, SRS-RPT-011, SRS-RPT-012, SRS-MIG-007; via rules: SRS-INV-008, SRS-INV-016, SRS-FUL-002, SRS-RET-010, SRS-RET-011, SRS-CUR-006, SRS-ADM-001, SRS-ADM-002, SRS-ADM-007, SRS-SEC-008 to SRS-SEC-010, SRS-NFR-005, SRS-NFR-007, SRS-NFR-020 | Administration Dashboard, Cancellation and Returns, Currency Management, Customer Support, Data Migration and Transition, Home Delivery, Inventory Management, Maintainability, Payment Capability and Refunds, Reporting, Security, Staff Authorization and Governance | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-28 Commercial launch readiness | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | — | — | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-29 Legal and regulatory obligations, including consumer protection, personal data, and record retention | Unresolved | Blocks commercial launch | Business Owner (STK-01), on qualified legal advice | SRS-CUS-014, SRS-CUS-020, SRS-CUS-021, SRS-SAL-025, SRS-ORD-016, SRS-ADM-007, SRS-SEC-021, SRS-SEC-022, SRS-NOT-014, SRS-MIG-011, SRS-DAT-005 to SRS-DAT-007; via rules: SRS-NFR-040 | Administration Dashboard, Audit, Customer Accounts, Data Migration and Transition, Information Integrity, Notifications, Observability, Order Management, Shopping Cart and Checkout | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-30 Decision-maker and approver for business documents and release decisions | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-31 Specific product categories and their structure | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CAT-001, SRS-CAT-003, SRS-CAT-011, SRS-CAT-012, SRS-CAT-015; via rules: SRS-CAT-018, SRS-SAL-001, SRS-SAL-003 | Customer Storefront: Product Discovery, Product and Catalog Management, Shopping Cart and Checkout | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-32 Physical store locations and pickup locations, and how goods reach a pickup location that is not the inventory location | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-INV-001, SRS-SAL-014, SRS-FUL-017, SRS-FUL-018; via rules: SRS-NFR-019 | Inventory Management, Scalability, Shopping Cart and Checkout, Store Pickup | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-33 Business operating hours | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-FUL-018, SRS-NOT-005; via rules: SRS-SAL-015 | Notifications, Shopping Cart and Checkout, Store Pickup | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-34 Expected customer and order volume | Unresolved | Blocks the affected software requirements | Business Owner (STK-01) | SRS-RPT-009, SRS-NFR-011, SRS-NFR-017, SRS-NFR-018 | Availability, Performance, Reporting, Scalability | Blocks finalizing the affected requirements | Cannot be built in final form | Expected results unknown | Blocks launch |
| UBD-35 Operational budget | Unresolved | Blocks implementation of the affected modules | Business Owner (STK-01) | — | — | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-36 Commercial launch date | Unresolved | Blocks commercial launch | Business Owner (STK-01) | — | — | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-37 Official business name and platform name | Unresolved | Blocks commercial launch | Business Owner (STK-01) | — | — | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-38 Release placement of wishlist and of ratings and reviews | Partially resolved | Can be deferred to a later release | Business Owner (STK-01) | SRS-CUS-015, SRS-CUS-016 | Customer Storefront: Product Discovery | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-39 Advanced procurement policies | Unresolved | Can be deferred to a later release | Business Owner (STK-01) | — | — | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-40 Cancellation policy | Selected | Awaits formal approval only | Business Owner (STK-01) | SRS-ORD-023 | Cancellation and Returns | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-41 Minimum product information required before a product may be published | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CAT-002, SRS-CAT-005, SRS-CAT-016, SRS-CAT-018, SRS-CAT-022, SRS-MIG-002; via rules: SRS-LOC-008, SRS-INT-004 | Customer Storefront: Product Discovery, Data Migration and Transition, External Interfaces, Localization, Product and Catalog Management | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-42 Whether purchase cost is recorded from launch or from Release 2 | Unresolved | Can be deferred to a later release | Business Owner (STK-01) | — | — | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-43 The actual organizational structure of the business, and the number of staff | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-SEC-002, SRS-SEC-005, SRS-SEC-006, SRS-SEC-009 | Staff Authorization and Governance | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-44 Who has authority to approve refunds, and whether that authority is delegated | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-RET-010, SRS-ADM-005; via rules: SRS-ORD-025, SRS-RET-011, SRS-SEC-005, SRS-SEC-008 | Administration Dashboard, Cancellation and Returns, Payment Capability and Refunds, Staff Authorization and Governance | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-45 Who has authority to approve or review inventory adjustments | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-INV-015, SRS-INV-016, SRS-INV-018; via rules: SRS-ADM-003 | Administration Dashboard, Inventory Management | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-46 Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done | Deferred | Blocks commercial launch | Business Owner (STK-01) | SRS-PAY-014, SRS-PAY-017, SRS-PAY-019, SRS-SEC-013, SRS-RPT-010; via rules: SRS-SEC-005 | Payment Capability and Refunds, Reporting, Staff Authorization and Governance | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-47 What Store Staff are responsible for | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-FUL-019, SRS-FUL-022, SRS-FUL-025, SRS-PAY-013; via rules: SRS-INV-002, SRS-ADM-005, SRS-SEC-005, SRS-MIG-009 | Administration Dashboard, Data Migration and Transition, Inventory Management, Payment Capability and Refunds, Staff Authorization and Governance, Store Pickup | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-48 Who is responsible for technical maintenance and support of the platform after launch | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-NFR-009, SRS-NFR-017, SRS-NFR-024, SRS-NFR-028 to SRS-NFR-030, SRS-NFR-039 | Availability, Backup and Recovery, Maintainability, Observability, Security | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-49 How stakeholders prefer to be consulted | Unresolved | Can be deferred to a later release | Business Owner (STK-01) | — | — | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-50 Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-CAT-018, SRS-LOC-005, SRS-LOC-007, SRS-LOC-008, SRS-NFR-035; via rules: SRS-CAT-005, SRS-CUS-020, SRS-LOC-006 | Accessibility, Customer Accounts, Customer Storefront: Product Discovery, Localization, Product and Catalog Management | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-51 The accessibility target for the Customer Storefront and the Administration Dashboard | Selected | Awaits formal approval only | Business Owner (STK-01) | SRS-NFR-031 | Accessibility | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-52 Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared | Partially resolved | Blocks commercial launch | Business Owner (STK-01) | SRS-ADM-010, SRS-SEC-001, SRS-INT-007; via rules: SRS-SEC-015 | Administration Dashboard, External Interfaces, Staff Authorization and Governance | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-53 Whether customer research will be carried out before design, by whom, and to what extent | Unresolved | Blocks implementation of the affected modules | Business Owner (STK-01) | — | — | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-54 The default storefront language for a first-time visitor, and whether prices are shown in both currencies together or one at a time | Partially resolved | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-SAL-009, SRS-CUR-013, SRS-LOC-010; via rules: SRS-SAL-019 | Currency Management, Localization, Shopping Cart and Checkout | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-55 The event at which stock is deducted from sellable stock | Selected | Awaits formal approval only | Business Owner (STK-01) | — | — | Specified as selected | None beyond formal approval | Test as selected | Formal approval needed |
| UBD-56 Whether a placed order may be modified, whether an order may be fulfilled in part, and whether an order to be paid in cash needs a check by staff before it is confirmed | Unresolved | Blocks the affected software requirements | Business Owner (STK-01) | SRS-INV-022, SRS-INV-034, SRS-ORD-008, SRS-ORD-009, SRS-ORD-015; via rules: SRS-ORD-019, SRS-NFR-013 | Inventory Management, Order Management, Reliability | Blocks finalizing the affected requirements | Cannot be built in final form | Expected results unknown | Blocks launch |
| UBD-57 How payments outside the normal course are resolved | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-INV-033, SRS-PAY-015 | Inventory Management, Payment Capability and Refunds | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-58 Whether a cart is kept between visits and for how long, what happens to a guest's cart on sign-in, and whether a guest order may be attached to an account | Partially resolved | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-CUS-013, SRS-SAL-006, SRS-SAL-008; via rules: SRS-SAL-007 | Customer Accounts, Shopping Cart and Checkout | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-59 The currency in which the business reports and keeps its accounts, and the point at which a sale is recognized as revenue | Deferred | Blocks implementation of the affected modules | Business Owner (STK-01) | SRS-PAY-021, SRS-CUR-014, SRS-RPT-003; via rules: SRS-RPT-001 | Currency Management, Payment Capability and Refunds, Reporting | Requirement written; content open | Blocks the affected content | Test cases incomplete | Blocks launch |
| UBD-60 The promotion policy | Unresolved | Can be deferred to a later release | Business Owner (STK-01) | — | — | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-61 Initial online allocation and allocation transfers | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-INV-002, SRS-INV-006, SRS-INV-008, SRS-INV-018, SRS-MIG-006; via rules: SRS-INV-003, SRS-INV-020, SRS-ADM-003, SRS-RPT-004, SRS-RPT-005, SRS-MIG-004, SRS-MIG-005, SRS-MIG-007, SRS-MIG-009 | Administration Dashboard, Data Migration and Transition, Inventory Management, Reporting | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |
| UBD-62 Product review policy | Unresolved | Can be deferred to a later release | Business Owner (STK-01) | SRS-CUS-015 | Customer Storefront: Product Discovery | Later release | None in Release 1 | None in Release 1 | Does not block launch |
| UBD-63 Fulfillment estimate values | Unresolved | Blocks commercial launch | Business Owner (STK-01) | SRS-SAL-015 | Shopping Cart and Checkout | None; written as configurable or assignable | Built as configurable | Test with representative values, retest with decided values | Must be settled before launch |

---

## 26. Requirements Traceability

### 26.1 Approach

The chain is business objective → business requirement → business rule → SRS requirement → verification approach. Each SRS requirement names its source requirements and rules in its own row. The tables below give the reverse view: every business requirement and its disposition. One business requirement may be served by several SRS requirements, and one SRS requirement may serve several business requirements; no requirement was created only to fill a gap.

### 26.2 Coverage Summary

| Disposition | Business requirements |
|---|---|
| Covered by SRS requirement | 39 |
| Covered by multiple SRS requirements | 123 |
| Conditional coverage | 8 |
| Deferred | 8 |
| Outside software scope | 2 |
| Requires further clarification | 0 |
| **Total** | **180** |

Of the 167 Release 1 business requirements, 165 are served by at least one SRS requirement and 2 are outside software scope. Of the 13 later-release business requirements, 5 have a later-release SRS requirement and 8 are deferred without one.

### 26.3 Business Requirement Coverage

| Business requirement | Objective | Status | Priority, release | SRS requirements | Business rules cited | Disposition | Verification |
|---|---|---|---|---|---|---|---|
| BR-CAT-001 Centralized Product Information | OBJ-01 | Confirmed | Must Have, R1 | SRS-CAT-005, SRS-CAT-010, SRS-CAT-019 | 6 | Covered by multiple SRS requirements | IN, FT, DI |
| BR-CAT-002 Multiple Product Categories | OBJ-01 | Confirmed | Must Have, R1 | SRS-CAT-001, SRS-CAT-011, SRS-CAT-012, SRS-NFR-020 | 2 | Covered by multiple SRS requirements | IN, FT |
| BR-CAT-003 Product Variants | OBJ-01, OBJ-03 | Confirmed | Must Have, R1 | SRS-CAT-006, SRS-CAT-013, SRS-CAT-015 | 8 | Covered by multiple SRS requirements | IN, FT |
| BR-CAT-004 Unique Product Identification | OBJ-03 | Confirmed | Must Have, R1 | SRS-CAT-013, SRS-CAT-014, SRS-CAT-021, SRS-MIG-003, SRS-DAT-001 | 10 | Covered by multiple SRS requirements | IN, FT, DI |
| BR-CAT-005 Product Availability | OBJ-01, OBJ-03 | Confirmed | Must Have, R1 | SRS-CAT-005, SRS-CAT-007, SRS-CAT-009 | 8 | Covered by multiple SRS requirements | FT, DI |
| BR-CAT-006 Product Images | OBJ-01 | Proposed | Must Have, R1 | SRS-CAT-005, SRS-CAT-016, SRS-INT-004 | 3 | Covered by multiple SRS requirements | FT, IT |
| BR-CAT-007 Product Visibility and Publication | OBJ-01, OBJ-06 | Proposed | Must Have, R1 | SRS-CAT-017, SRS-CAT-018, SRS-CAT-020, SRS-CAT-022 | 7 | Covered by multiple SRS requirements | FT |
| BR-CAT-008 Bilingual Product Information | OBJ-02 | Confirmed | Must Have, R1 | SRS-CAT-005, SRS-CAT-018, SRS-LOC-008, SRS-NFR-035 | 7 | Covered by multiple SRS requirements | FT, AT |
| BR-CAT-009 Product Search and Filtering | OBJ-01 | Confirmed | Should Have, R1 | SRS-CAT-002 to SRS-CAT-004 | 2 | Covered by multiple SRS requirements | FT |
| BR-CAT-010 AI-Powered Product Recommendations | OBJ-08 | Confirmed | Won't Have, R3 | — | — | Deferred. R3 business requirement; no SRS requirement yet. | — |
| BR-CAT-011 Out-of-Stock Product Visibility | OBJ-01 | Selected | Should Have, R1 | SRS-CAT-008, SRS-CAT-009 | 4 | Covered by multiple SRS requirements | FT |
| BR-INV-001 Single Inventory Location | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-001, SRS-NFR-019 | 1 | Covered by multiple SRS requirements | IN, FT |
| BR-INV-002 Accurate Stock Quantities | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-011 | 1 | Covered by SRS requirement | AN, DI |
| BR-INV-003 Available and Reserved Inventory | OBJ-03 | Confirmed | Must Have, R1 | SRS-CAT-007, SRS-INV-003, SRS-INV-004, SRS-INV-020 | 5 | Covered by multiple SRS requirements | AN, FT, DI |
| BR-INV-004 Inventory Reservations | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-021, SRS-INV-022, SRS-INV-024 to SRS-INV-028, SRS-NFR-013 | 13 | Covered by multiple SRS requirements | FT, IT, DI |
| BR-INV-005 Prevention of Overselling | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-005, SRS-INV-022, SRS-INV-023, SRS-INV-033 | 7 | Covered by multiple SRS requirements | FT, IT, PT, DI |
| BR-INV-006 Stock Movement History | OBJ-03, OBJ-06 | Confirmed | Must Have, R1 | SRS-INV-009 to SRS-INV-011, SRS-NFR-028, SRS-DAT-002, SRS-DAT-004 | 10 | Covered by multiple SRS requirements | AN, DM, FT, ST, DI |
| BR-INV-007 Goods Receiving | OBJ-03 | Confirmed | Must Have, R1 | SRS-SUP-001 to SRS-SUP-005 | 7 | Covered by multiple SRS requirements | FT, DI |
| BR-INV-008 Inventory Adjustments | OBJ-03, OBJ-06 | Proposed | Must Have, R1 | SRS-INV-015 to SRS-INV-017 | 6 | Covered by multiple SRS requirements | FT, ST, DI |
| BR-INV-009 Damaged Inventory | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-003, SRS-INV-012 | 3 | Covered by multiple SRS requirements | FT, DI |
| BR-INV-010 Returned Inventory | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-003, SRS-INV-013, SRS-INV-014, SRS-FUL-015, SRS-RET-005 | 7 | Covered by multiple SRS requirements | FT, DI |
| BR-INV-011 Low-Stock Monitoring | OBJ-03, OBJ-07 | Proposed | Should Have, R1 | SRS-INV-019 | 1 | Covered by SRS requirement | FT |
| BR-INV-012 Inventory Reconciliation | OBJ-03 | Proposed | Must Have, R1 | SRS-INV-018 | 2 | Covered by SRS requirement | FT, BAT |
| BR-INV-013 Accountability for Inventory Changes | OBJ-06 | Confirmed | Must Have, R1 | SRS-INV-009, SRS-SEC-020 | 4 | Covered by multiple SRS requirements | FT, DI |
| BR-INV-014 Separate Online Stock Allocation | OBJ-03 | Selected | Must Have, R1 | SRS-INV-002, SRS-INV-003 | 4 | Covered by multiple SRS requirements | IN, FT, DI |
| BR-INV-015 Multiple Inventory Locations | OBJ-08 | Confirmed | Won't Have, R3 | — | — | Deferred. R3 business requirement; no SRS requirement yet. | — |
| BR-INV-016 Controlled Allocation Transfers | OBJ-03, OBJ-06 | Selected | Must Have, R1 | SRS-INV-006 to SRS-INV-008, SRS-RPT-005 | 4 | Covered by multiple SRS requirements | FT, ST, DI |
| BR-INV-017 Stock Deduction at Handover | OBJ-03 | Selected | Must Have, R1 | SRS-INV-029, SRS-INV-030, SRS-FUL-008, SRS-FUL-026 | 4 | Covered by multiple SRS requirements | FT, DI |
| BR-CUS-001 Registered Customer Accounts | OBJ-01, OBJ-02 | Confirmed | Must Have, R1 | SRS-CUS-001 to SRS-CUS-005, SRS-NFR-001, SRS-INT-003 | 6 | Covered by multiple SRS requirements | FT, IT, ST |
| BR-CUS-002 Guest Customer Purchasing | OBJ-02 | Confirmed | Must Have, R1 | SRS-CUS-009, SRS-CUS-013 | 3 | Covered by multiple SRS requirements | FT |
| BR-CUS-003 Customer Contact Information | OBJ-05 | Proposed | Must Have, R1 | SRS-CUS-021, SRS-SAL-011 | 4 | Covered by multiple SRS requirements | IN, FT, ST |
| BR-CUS-004 Customer Order History | OBJ-01 | Proposed | Should Have, R1 | SRS-CUS-008 | 2 | Covered by SRS requirement | FT, ST |
| BR-CUS-005 Customer Privacy | OBJ-06 | Confirmed | Must Have, R1 | SRS-CUS-014, SRS-CUS-021, SRS-NOT-014, SRS-DAT-005 | 6 | Covered by multiple SRS requirements | IN, FT, ST, DI |
| BR-CUS-006 Address Management | OBJ-05 | Proposed | Must Have, R1 | SRS-CUS-007 | 1 | Covered by SRS requirement | FT |
| BR-CUS-007 Customer Communication | OBJ-05 | Confirmed | Must Have, R1 | SRS-NOT-008, SRS-NOT-009, SRS-INT-002 | 4 | Covered by multiple SRS requirements | FT, IT |
| BR-CUS-008 Secure Guest Order Lookup | OBJ-02, OBJ-06 | Selected | Must Have, R1 | SRS-CUS-010 to SRS-CUS-012, SRS-NFR-008, SRS-INT-003 | 7 | Covered by multiple SRS requirements | FT, IT, ST |
| BR-CUS-009 Customer Support | OBJ-05 | Confirmed | Must Have, R1 | SRS-CUS-017 to SRS-CUS-019, SRS-NFR-020 | 3 | Covered by multiple SRS requirements | IN, FT |
| BR-CUS-010 Customer Profile Management | OBJ-01 | Proposed | Should Have, R1 | SRS-CUS-006, SRS-DAT-007 | 2 | Covered by multiple SRS requirements | FT |
| BR-CUS-011 Wishlist | OBJ-01 | Proposed | Could Have, R2 | SRS-CUS-016 | — | Covered by SRS requirement. Covered for R2. | FT |
| BR-CUS-012 Product Ratings and Reviews | OBJ-01 | Selected | Could Have, R2 | SRS-CUS-015 | 1 | Covered by SRS requirement. Covered for R2. | FT |
| BR-CUS-013 Customer Loyalty Programme | OBJ-08 | Confirmed | Won't Have, R3 | — | — | Deferred. R3 business requirement; no SRS requirement yet. | — |
| BR-CUS-014 Published Customer Policies | OBJ-01, OBJ-05 | Selected | Must Have, R1 | SRS-CUS-020, SRS-SAL-025 | 3 | Covered by multiple SRS requirements. Writing and approving the policies is a business activity; the software publishes them. | IN, FT, BAT |
| BR-CUS-015 Accessibility Target | OBJ-01 | Selected | Must Have, R1 | SRS-NFR-031 to SRS-NFR-037, SRS-NFR-041, SRS-NFR-042 | 3 | Covered by multiple SRS requirements | AT |
| BR-CUS-016 Mobile-First Responsive Storefront | OBJ-01, OBJ-02 | Selected | Must Have, R1 | SRS-NFR-025 | — | Covered by SRS requirement | DM, BAT |
| BR-SAL-001 Online Product Purchasing | OBJ-01 | Confirmed | Must Have, R1 | SRS-CAT-001, SRS-SAL-021, SRS-SAL-023, SRS-SAL-024, SRS-NFR-011, SRS-NFR-012, SRS-NFR-015, SRS-NFR-017, SRS-NFR-018, SRS-NFR-026, SRS-NFR-027 | 4 | Covered by multiple SRS requirements | AN, FT, PT, DI, BAT |
| BR-SAL-002 Shopping Cart | OBJ-01 | Confirmed | Must Have, R1 | SRS-SAL-001 to SRS-SAL-004 | 6 | Covered by multiple SRS requirements | FT |
| BR-SAL-003 Guest Checkout | OBJ-02 | Confirmed | Must Have, R1 | SRS-CUS-009, SRS-SAL-010 | 3 | Covered by multiple SRS requirements | FT |
| BR-SAL-004 Registered Checkout | OBJ-02 | Confirmed | Must Have, R1 | SRS-SAL-010 | 1 | Covered by SRS requirement | FT |
| BR-SAL-005 Accurate Pricing | OBJ-04 | Confirmed | Must Have, R1 | SRS-SAL-005, SRS-SAL-007, SRS-SAL-017, SRS-SAL-018, SRS-SAL-026, SRS-CUR-003, SRS-NFR-003, SRS-NFR-004 | 11 | Covered by multiple SRS requirements | FT, ST, DI |
| BR-SAL-006 Stock Availability Validation | OBJ-03 | Confirmed | Must Have, R1 | SRS-CAT-009, SRS-SAL-004, SRS-SAL-007, SRS-SAL-024 | 8 | Covered by multiple SRS requirements | FT |
| BR-SAL-007 Order Confirmation | OBJ-01 | Confirmed | Must Have, R1 | SRS-ORD-002, SRS-ORD-007 | 3 | Covered by multiple SRS requirements | FT, DI |
| BR-SAL-008 Transparent Order Totals | OBJ-04 | Confirmed | Must Have, R1 | SRS-SAL-009, SRS-SAL-018 to SRS-SAL-020, SRS-PAY-022 | 12 | Covered by multiple SRS requirements | IN, FT |
| BR-SAL-009 Delivery and Pickup Selection | OBJ-02 | Confirmed | Must Have, R1 | SRS-SAL-012 to SRS-SAL-014 | 6 | Covered by multiple SRS requirements | FT |
| BR-SAL-010 Payment Method Selection | OBJ-02, OBJ-04 | Confirmed | Must Have, R1 | SRS-SAL-016 | 2 | Conditional coverage. Every covering requirement depends on an open decision. | FT |
| BR-SAL-011 Protection Against Duplicate Orders | OBJ-04 | Proposed | Must Have, R1 | SRS-SAL-022, SRS-NFR-014 | 5 | Covered by multiple SRS requirements | FT, IT, DI |
| BR-SAL-012 Promotions and Discounts | OBJ-01 | Proposed | Should Have, R2 | SRS-SAL-026 | 1 | Covered by SRS requirement | FT |
| BR-SAL-013 Persistent Shopping Cart | OBJ-01 | Selected | Should Have, R1 | SRS-INV-024, SRS-SAL-005 to SRS-SAL-008 | 6 | Covered by multiple SRS requirements | FT |
| BR-ORD-001 Order Creation | OBJ-01, OBJ-04 | Confirmed | Must Have, R1 | SRS-SAL-021, SRS-ORD-001, SRS-NFR-013 | 5 | Covered by multiple SRS requirements | FT, DI |
| BR-ORD-002 Order Identification | OBJ-05 | Proposed | Must Have, R1 | SRS-ORD-002, SRS-DAT-001 | 3 | Covered by multiple SRS requirements | FT, DI |
| BR-ORD-003 Order Lifecycle Management | OBJ-05 | Confirmed | Must Have, R1 | SRS-ORD-008, SRS-ORD-009, SRS-ORD-011, SRS-ORD-014, SRS-ORD-015 | 6 | Covered by multiple SRS requirements | FT, DI |
| BR-ORD-004 Order Status Tracking | OBJ-05 | Confirmed | Must Have, R1 | SRS-CUS-008, SRS-ORD-010, SRS-ORD-012, SRS-FUL-031 | 5 | Covered by multiple SRS requirements | IN, FT, ST |
| BR-ORD-005 Order Cancellation | OBJ-05 | Confirmed | Must Have, R1 | SRS-INV-026, SRS-ORD-022 to SRS-ORD-025 | 10 | Covered by multiple SRS requirements | FT, DI |
| BR-ORD-006 Order History | OBJ-04 | Confirmed | Must Have, R1 | SRS-CAT-019, SRS-ORD-016, SRS-NFR-016, SRS-NFR-028, SRS-NFR-029, SRS-DAT-002, SRS-DAT-006 | 5 | Covered by multiple SRS requirements | IN, DM, FT, ST, DI |
| BR-ORD-007 Order Information Preservation | OBJ-04 | Confirmed | Must Have, R1 | SRS-ORD-003 to SRS-ORD-006, SRS-CUR-003, SRS-CUR-012 | 12 | Covered by multiple SRS requirements | DI |
| BR-ORD-008 Order Fulfillment | OBJ-05 | Confirmed | Must Have, R1 | SRS-INV-034, SRS-ORD-019 | 2 | Covered by multiple SRS requirements | FT |
| BR-ORD-009 Order Completion | OBJ-05 | Confirmed | Must Have, R1 | SRS-ORD-013 | 1 | Covered by SRS requirement | FT |
| BR-ORD-010 Order Exception Handling | OBJ-05 | Proposed | Should Have, R1 | SRS-ORD-018, SRS-NFR-038 | 2 | Covered by multiple SRS requirements | IN, FT, IT |
| BR-ORD-011 Customer Cancellation Requests | OBJ-05 | Selected | Should Have, R1 | SRS-ORD-020 to SRS-ORD-022 | 4 | Covered by multiple SRS requirements | FT, DI |
| BR-PAY-001 Online Payment | OBJ-02, OBJ-04 | Confirmed | Must Have, R1 | SRS-PAY-001, SRS-PAY-002, SRS-INT-001 | 3 | Covered by multiple SRS requirements | FT, IT, ST |
| BR-PAY-002 Cash on Delivery | OBJ-02 | Confirmed | Must Have, R1 | SRS-FUL-011, SRS-PAY-001 | 3 | Covered by multiple SRS requirements | FT |
| BR-PAY-003 Pay at Pickup | OBJ-02 | Confirmed | Must Have, R1 | SRS-FUL-025, SRS-PAY-001 | 3 | Covered by multiple SRS requirements | FT |
| BR-PAY-004 Payment Verification | OBJ-04 | Confirmed | Must Have, R1 | SRS-INV-033, SRS-ORD-009, SRS-FUL-007, SRS-PAY-003, SRS-PAY-005, SRS-PAY-012, SRS-PAY-015, SRS-INT-001, SRS-INT-005 | 14 | Covered by multiple SRS requirements | FT, IT, ST, DI |
| BR-PAY-005 Payment Transaction Tracking | OBJ-04 | Confirmed | Must Have, R1 | SRS-PAY-004, SRS-DAT-001, SRS-DAT-004 | 5 | Covered by multiple SRS requirements | FT, DI |
| BR-PAY-006 Payment Status Management | OBJ-04 | Confirmed | Must Have, R1 | SRS-ORD-010, SRS-PAY-006 | 3 | Covered by multiple SRS requirements | IN, FT |
| BR-PAY-007 Duplicate Payment Prevention | OBJ-04 | Confirmed | Must Have, R1 | SRS-PAY-007, SRS-PAY-008, SRS-NFR-014 | 5 | Covered by multiple SRS requirements | IT, DI |
| BR-PAY-008 Refund Management | OBJ-04 | Confirmed | Must Have, R1 | SRS-ORD-025, SRS-RET-007, SRS-RET-009, SRS-RET-012, SRS-RET-015 | 12 | Covered by multiple SRS requirements | FT, IT, DI |
| BR-PAY-009 Failed Payment Handling | OBJ-03, OBJ-04 | Proposed | Must Have, R1 | SRS-INV-027, SRS-INV-032, SRS-PAY-009 to SRS-PAY-011 | 7 | Covered by multiple SRS requirements | FT, IT |
| BR-PAY-010 Payment Reconciliation | OBJ-04 | Proposed | Must Have, R1 | SRS-PAY-015, SRS-PAY-017 to SRS-PAY-021 | 15 | Covered by multiple SRS requirements | FT, IT, DI, BAT |
| BR-PAY-011 Financial Transaction Traceability | OBJ-04, OBJ-06 | Confirmed | Must Have, R1 | SRS-PAY-016, SRS-PAY-021, SRS-DAT-002, SRS-DAT-003 | 7 | Covered by multiple SRS requirements | IN, ST, DI |
| BR-PAY-012 Offline Payment Collection Recording | OBJ-04, OBJ-06 | Proposed | Must Have, R1 | SRS-FUL-016, SRS-PAY-013, SRS-PAY-014, SRS-PAY-019 | 6 | Conditional coverage. Every covering requirement depends on an open decision. | FT |
| BR-CUR-001 USD Base Pricing | OBJ-04 | Confirmed | Must Have, R1 | SRS-CUR-001 | 3 | Covered by SRS requirement | FT |
| BR-CUR-002 KHR Converted Pricing | OBJ-02, OBJ-04 | Confirmed | Must Have, R1 | SRS-CUR-005 | 1 | Covered by SRS requirement | FT, DI |
| BR-CUR-003 Controlled Exchange Rate Management | OBJ-04, OBJ-06 | Pending Decision | Must Have, R1 | SRS-CUR-006 to SRS-CUR-008 | 4 | Covered by multiple SRS requirements | FT, IT, ST |
| BR-CUR-004 Consistent Currency Conversion | OBJ-04 | Proposed | Must Have, R1 | SRS-CUR-009 | 2 | Conditional coverage. Every covering requirement depends on an open decision. | DI |
| BR-CUR-005 Transparent Customer-Facing Pricing | OBJ-02 | Confirmed | Must Have, R1 | SRS-SAL-019, SRS-CUR-004, SRS-CUR-013 | 9 | Covered by multiple SRS requirements | FT, IT |
| BR-CUR-006 Preservation of Applied Exchange Rates | OBJ-04 | Proposed | Must Have, R1 | SRS-ORD-004, SRS-CUR-012 | 6 | Covered by multiple SRS requirements | DI |
| BR-CUR-007 Explicit Transaction Currency | OBJ-04 | Confirmed | Must Have, R1 | SRS-SAL-009, SRS-PAY-005, SRS-CUR-004, SRS-CUR-010, SRS-CUR-013, SRS-CUR-014 | 8 | Covered by multiple SRS requirements | FT, IT, DI |
| BR-CUR-008 Accurate Financial Calculations | OBJ-04 | Confirmed | Must Have, R1 | SRS-CUR-011, SRS-DAT-003 | 3 | Covered by multiple SRS requirements | AN, DI |
| BR-CUR-009 Consistent Currency Rounding | OBJ-04 | Pending Decision | Must Have, R1 | SRS-CUR-009 | 2 | Conditional coverage. Every covering requirement depends on an open decision. | DI |
| BR-FUL-001 Home Delivery | OBJ-02, OBJ-05 | Confirmed | Must Have, R1 | SRS-SAL-013, SRS-FUL-001, SRS-FUL-002, SRS-FUL-006 | 7 | Covered by multiple SRS requirements. Physical delivery is performed by delivery parties; the software records it. | FT |
| BR-FUL-002 In-Store Pickup | OBJ-02, OBJ-05 | Confirmed | Must Have, R1 | SRS-SAL-014, SRS-FUL-017, SRS-FUL-018 | 4 | Covered by multiple SRS requirements | FT |
| BR-FUL-003 Delivery Preparation | OBJ-05 | Confirmed | Must Have, R1 | SRS-FUL-003 | 1 | Covered by SRS requirement | FT |
| BR-FUL-004 Packaging | OBJ-05 | Proposed | Should Have, R1 | SRS-FUL-004 | 1 | Covered by SRS requirement | FT |
| BR-FUL-005 Delivery Assignment | OBJ-05 | Selected | Must Have, R1 | SRS-FUL-005 to SRS-FUL-007 | 4 | Covered by multiple SRS requirements | FT |
| BR-FUL-006 Delivery Status Tracking | OBJ-05 | Confirmed | Should Have, R1 | SRS-FUL-009 | 1 | Covered by SRS requirement | FT |
| BR-FUL-007 Delivery Confirmation | OBJ-05 | Confirmed | Must Have, R1 | SRS-FUL-010, SRS-FUL-011, SRS-FUL-016 | 5 | Covered by multiple SRS requirements | FT |
| BR-FUL-008 Pickup Preparation | OBJ-05 | Confirmed | Must Have, R1 | SRS-FUL-019, SRS-FUL-020, SRS-FUL-031 | 4 | Covered by multiple SRS requirements | FT |
| BR-FUL-009 Ready-for-Pickup Notification | OBJ-05 | Confirmed | Must Have, R1 | SRS-NOT-005 | 1 | Covered by SRS requirement | FT |
| BR-FUL-010 Customer Pickup Verification | OBJ-05, OBJ-06 | Selected | Must Have, R1 | SRS-FUL-021 to SRS-FUL-024 | 4 | Covered by multiple SRS requirements | FT, ST |
| BR-FUL-011 Pickup Completion | OBJ-05 | Confirmed | Must Have, R1 | SRS-FUL-025, SRS-FUL-026 | 4 | Covered by multiple SRS requirements | FT, DI |
| BR-FUL-012 Failed Delivery Handling | OBJ-05 | Selected | Must Have, R1 | SRS-INV-030, SRS-FUL-012 to SRS-FUL-015 | 6 | Covered by multiple SRS requirements | FT, DI |
| BR-FUL-013 Uncollected Pickup Order Handling | OBJ-03, OBJ-05 | Selected | Must Have, R1 | SRS-INV-031, SRS-FUL-027 to SRS-FUL-030 | 2 | Covered by multiple SRS requirements | FT |
| BR-FUL-014 Third-Party Delivery Provider Integration | OBJ-05, OBJ-08 | Proposed | Could Have, R2 | SRS-INT-006 | — | Covered by SRS requirement. Covered for R2. | IT |
| BR-FUL-015 Fulfillment Estimates | OBJ-05 | Selected | Should Have, R1 | SRS-SAL-015, SRS-NFR-020 | 3 | Covered by multiple SRS requirements | IN, FT |
| BR-RET-001 Return Request Management | OBJ-05 | Selected | Should Have, R1 | SRS-RET-001, SRS-RET-002 | 2 | Covered by multiple SRS requirements | FT |
| BR-RET-002 Return Eligibility Assessment | OBJ-05 | Pending Decision | Must Have, R1 | SRS-RET-003, SRS-RET-004, SRS-RET-007 | 3 | Covered by multiple SRS requirements | FT |
| BR-RET-003 Refund Approval | OBJ-04, OBJ-06 | Confirmed | Must Have, R1 | SRS-RET-010 | 3 | Covered by SRS requirement | FT, ST |
| BR-RET-004 Refund Processing | OBJ-04 | Confirmed | Must Have, R1 | SRS-RET-011, SRS-RET-014, SRS-RET-015, SRS-INT-001 | 10 | Covered by multiple SRS requirements | FT, IT, ST |
| BR-RET-005 Product Condition Assessment | OBJ-03 | Selected | Should Have, R1 | SRS-INV-014, SRS-RET-006 | 3 | Covered by multiple SRS requirements | FT, DI |
| BR-RET-006 Inventory Adjustment for Returns | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-013, SRS-RET-005 | 2 | Covered by multiple SRS requirements | FT, DI |
| BR-RET-007 Return and Refund History | OBJ-04, OBJ-07 | Selected | Should Have, R1 | SRS-RET-008 | 2 | Covered by SRS requirement | FT |
| BR-RET-008 Prevention of Duplicate Refunds | OBJ-04 | Proposed | Must Have, R1 | SRS-RET-012, SRS-RET-013 | 4 | Covered by multiple SRS requirements | FT, DI |
| BR-SUP-001 Supplier Information Management | OBJ-07 | Proposed | Should Have, R2 | SRS-SUP-006 | 1 | Covered by SRS requirement. Covered for R2. | FT |
| BR-SUP-002 Basic Goods Receiving Without Purchase Orders | OBJ-03 | Confirmed | Must Have, R1 | SRS-SUP-001 | 1 | Covered by SRS requirement | FT |
| BR-SUP-003 Purchasing Traceability | OBJ-03, OBJ-06 | Proposed | Should Have, R1 | SRS-SUP-003 | 1 | Covered by SRS requirement | FT |
| BR-SUP-004 Supplier Product Relationships | OBJ-07 | Proposed | Could Have, R2 | — | — | Deferred. R2 business requirement; no SRS requirement yet. | — |
| BR-SUP-005 Purchase Cost Records | OBJ-04, OBJ-07 | Proposed | Should Have, R2 | — | — | Deferred. R2 business requirement; no SRS requirement yet. | — |
| BR-SUP-006 Procurement History | OBJ-07 | Proposed | Should Have, R2 | — | — | Deferred. R2 business requirement; no SRS requirement yet. | — |
| BR-SUP-007 Purchase Order Management | OBJ-03, OBJ-07 | Proposed | Should Have, R2 | — | — | Deferred. R2 business requirement; no SRS requirement yet. | — |
| BR-LOC-001 Khmer Storefront Language | OBJ-02 | Confirmed | Must Have, R1 | SRS-LOC-001 | 1 | Covered by SRS requirement | FT, BAT |
| BR-LOC-002 English Storefront Language | OBJ-02 | Confirmed | Must Have, R1 | SRS-LOC-002 | 1 | Covered by SRS requirement | FT, BAT |
| BR-LOC-003 Language Selection | OBJ-02 | Confirmed | Must Have, R1 | SRS-LOC-003, SRS-LOC-004, SRS-NFR-042 | 2 | Covered by multiple SRS requirements | FT, AT |
| BR-LOC-004 Bilingual Customer-Facing Content | OBJ-02 | Confirmed | Must Have, R1 | SRS-LOC-005 to SRS-LOC-008, SRS-NFR-026 | 6 | Covered by multiple SRS requirements | IN, FT, BAT |
| BR-LOC-005 Local Currency Presentation | OBJ-02 | Proposed | Must Have, R1 | SRS-LOC-010 | 1 | Conditional coverage. Every covering requirement depends on an open decision. | FT |
| BR-LOC-006 Khmer Text Rendering | OBJ-02 | Proposed | Must Have, R1 | SRS-LOC-009, SRS-NFR-037 | 1 | Covered by multiple SRS requirements | DM, FT, AT |
| BR-LOC-007 Cambodia-Compatible Contact and Address Information | OBJ-02, OBJ-05 | Proposed | Must Have, R1 | SRS-SAL-011, SRS-LOC-011 | 2 | Covered by multiple SRS requirements | FT |
| BR-LOC-008 Consistent Localized Customer Communication | OBJ-02 | Confirmed | Must Have, R1 | SRS-NOT-009, SRS-LOC-006 | 3 | Covered by multiple SRS requirements | FT |
| BR-LOC-009 Administration Dashboard Language | OBJ-06 | Selected | Should Have, R1 | SRS-LOC-012, SRS-LOC-013 | 1 | Covered by multiple SRS requirements | IN, AN |
| BR-ADM-001 Centralized Administration Dashboard | OBJ-06, OBJ-07 | Confirmed | Must Have, R1 | SRS-ADM-001, SRS-SEC-015, SRS-INT-007 | 2 | Covered by multiple SRS requirements | IN, DM, ST |
| BR-ADM-002 Product Administration | OBJ-01 | Confirmed | Must Have, R1 | SRS-CAT-011, SRS-CAT-016, SRS-CUR-001, SRS-ADM-002 | 7 | Covered by multiple SRS requirements | FT |
| BR-ADM-003 Inventory Administration | OBJ-03 | Confirmed | Must Have, R1 | SRS-INV-020, SRS-ADM-003 | 3 | Covered by multiple SRS requirements | FT |
| BR-ADM-004 Order Administration | OBJ-05 | Confirmed | Must Have, R1 | SRS-ORD-017, SRS-ADM-004, SRS-NFR-011 | 1 | Covered by multiple SRS requirements | FT, PT |
| BR-ADM-005 Payment Administration | OBJ-04 | Confirmed | Must Have, R1 | SRS-PAY-013, SRS-ADM-005 | 3 | Covered by multiple SRS requirements | FT |
| BR-ADM-006 Fulfillment Administration | OBJ-05 | Confirmed | Must Have, R1 | SRS-ADM-006, SRS-NFR-017 | 2 | Covered by multiple SRS requirements | AN, FT |
| BR-ADM-007 Customer Administration | OBJ-05 | Proposed | Should Have, R1 | SRS-CUS-019, SRS-ADM-007, SRS-DAT-007 | 3 | Covered by multiple SRS requirements | FT |
| BR-ADM-008 Staff Management | OBJ-06 | Confirmed | Must Have, R1 | SRS-SEC-001, SRS-SEC-002, SRS-SEC-005, SRS-SEC-006, SRS-SEC-011 | 8 | Covered by multiple SRS requirements | IN, FT, ST |
| BR-ADM-009 Business Settings | OBJ-06 | Proposed | Should Have, R1 | SRS-FUL-002, SRS-ADM-008, SRS-NFR-020 | 2 | Covered by multiple SRS requirements | IN, FT |
| BR-ADM-010 Operational Oversight | OBJ-07 | Proposed | Should Have, R1 | SRS-ADM-009 | — | Covered by SRS requirement | FT, BAT |
| BR-ADM-011 Responsive Administration Dashboard | OBJ-05 | Selected | Should Have, R1 | SRS-ADM-010 | — | Covered by SRS requirement | DM, FT |
| BR-SEC-001 Role-Based Staff Access | OBJ-06 | Confirmed | Must Have, R1 | SRS-SEC-001, SRS-SEC-003 to SRS-SEC-005, SRS-SEC-011, SRS-SEC-015, SRS-NFR-004, SRS-NFR-007 | 10 | Covered by multiple SRS requirements | IN, FT, ST |
| BR-SEC-002 Separation of Business Responsibilities | OBJ-06 | Selected | Should Have, R1 | SRS-INV-016, SRS-SEC-004, SRS-SEC-007 to SRS-SEC-009 | 7 | Covered by multiple SRS requirements | FT, ST |
| BR-SEC-003 Protection of Sensitive Customer Information | OBJ-06 | Confirmed | Must Have, R1 | SRS-CUS-004, SRS-SEC-012, SRS-SEC-021, SRS-NOT-013, SRS-NFR-001 to SRS-NFR-003, SRS-NFR-005, SRS-NFR-006, SRS-NFR-040 | 7 | Covered by multiple SRS requirements | IN, FT, ST |
| BR-SEC-004 Protection of Financial Information | OBJ-06 | Confirmed | Must Have, R1 | SRS-SEC-012, SRS-SEC-013, SRS-RPT-012, SRS-NFR-005, SRS-NFR-006, SRS-NFR-010 | 3 | Covered by multiple SRS requirements | IN, ST |
| BR-SEC-005 Authorization for Sensitive Operations | OBJ-06 | Confirmed | Must Have, R1 | SRS-INV-008, SRS-CUR-002, SRS-SEC-006, SRS-SEC-007, SRS-SEC-010, SRS-SEC-018, SRS-NFR-007 | 10 | Covered by multiple SRS requirements | FT, ST |
| BR-SEC-006 Administrative Audit Logs | OBJ-06 | Confirmed | Must Have, R1 | SRS-ORD-011, SRS-SEC-016, SRS-SEC-017, SRS-SEC-019, SRS-SEC-022, SRS-RPT-011, SRS-NFR-009, SRS-NFR-038 | 8 | Covered by multiple SRS requirements | IN, FT, IT, ST, DI |
| BR-SEC-007 Accountability for Business Changes | OBJ-06 | Confirmed | Must Have, R1 | SRS-CAT-021, SRS-CUR-002, SRS-CUR-006, SRS-SEC-016, SRS-SEC-017 | 8 | Covered by multiple SRS requirements | FT, ST, DI |
| BR-SEC-008 Prevention of Unauthorized Refunds | OBJ-04, OBJ-06 | Confirmed | Must Have, R1 | SRS-RET-010, SRS-SEC-010 | 5 | Covered by multiple SRS requirements | FT, ST |
| BR-SEC-009 Prevention of Unauthorized Inventory Adjustments | OBJ-03, OBJ-06 | Confirmed | Must Have, R1 | SRS-INV-015, SRS-SEC-010 | 4 | Covered by multiple SRS requirements | FT, ST |
| BR-SEC-010 Secure Access to Customer Order Information | OBJ-06 | Confirmed | Must Have, R1 | SRS-CUS-010, SRS-CUS-011, SRS-FUL-023, SRS-SEC-014, SRS-NFR-002, SRS-NFR-008 | 6 | Covered by multiple SRS requirements | FT, ST |
| BR-NOT-001 Order Confirmation Notification | OBJ-05 | Confirmed | Must Have, R1 | SRS-NOT-001, SRS-NOT-011 | 2 | Covered by multiple SRS requirements | FT, IT |
| BR-NOT-002 Payment Confirmation Notification | OBJ-04, OBJ-05 | Confirmed | Should Have, R1 | SRS-NOT-002 | 1 | Covered by SRS requirement | FT |
| BR-NOT-003 Order Status Update Notifications | OBJ-05 | Confirmed | Should Have, R1 | SRS-NOT-003, SRS-NOT-010 | 2 | Covered by multiple SRS requirements | FT |
| BR-NOT-004 Delivery Update Notifications | OBJ-05 | Confirmed | Should Have, R1 | SRS-NOT-004 | 1 | Covered by SRS requirement | FT |
| BR-NOT-005 Ready-for-Pickup Notification Delivery | OBJ-05 | Confirmed | Must Have, R1 | SRS-FUL-018, SRS-NOT-005 | 2 | Covered by multiple SRS requirements | FT |
| BR-NOT-006 Cancellation Notifications | OBJ-05 | Confirmed | Must Have, R1 | SRS-ORD-026 | 1 | Covered by SRS requirement | FT |
| BR-NOT-007 Refund Notifications | OBJ-04, OBJ-05 | Confirmed | Must Have, R1 | SRS-NOT-006 | 1 | Covered by SRS requirement | FT |
| BR-NOT-008 Operational Exception Notifications | OBJ-05 | Proposed | Should Have, R1 | SRS-ADM-011, SRS-NOT-011, SRS-NOT-012, SRS-NFR-039, SRS-INT-005 | 4 | Covered by multiple SRS requirements | FT, IT |
| BR-NOT-009 In-App Notifications | OBJ-05 | Selected | Should Have, R1 | SRS-NOT-007, SRS-NOT-008, SRS-INT-002 | 2 | Covered by multiple SRS requirements | FT, IT |
| BR-RPT-001 Sales Reporting | OBJ-07 | Proposed | Must Have, R1 | SRS-RPT-001, SRS-NFR-012 | 1 | Covered by multiple SRS requirements | FT, PT |
| BR-RPT-002 Order Reporting | OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-002, SRS-RPT-008 | 3 | Covered by multiple SRS requirements | FT |
| BR-RPT-003 Payment Reporting | OBJ-04, OBJ-07 | Proposed | Must Have, R1 | SRS-CUR-014, SRS-RPT-003 | 2 | Covered by multiple SRS requirements | FT |
| BR-RPT-004 Inventory Reporting | OBJ-03, OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-004 | 1 | Covered by SRS requirement | FT |
| BR-RPT-005 Stock Movement Reporting | OBJ-03, OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-005 | 2 | Covered by SRS requirement | FT |
| BR-RPT-006 Refund Reporting | OBJ-04, OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-006, SRS-RPT-008 | 3 | Covered by multiple SRS requirements | FT |
| BR-RPT-007 Fulfillment Reporting | OBJ-05, OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-007 | 2 | Covered by SRS requirement | FT |
| BR-RPT-008 Basic Business Performance Monitoring | OBJ-07 | Proposed | Should Have, R1 | SRS-RPT-009 | — | Covered by SRS requirement | FT, BAT |
| BR-RPT-009 Financial Reconciliation Support | OBJ-04 | Proposed | Must Have, R1 | SRS-PAY-017, SRS-RPT-010 | 4 | Conditional coverage. Every covering requirement depends on an open decision. | FT, BAT |
| BR-RPT-010 Advanced Business Reporting and Analytics | OBJ-07, OBJ-08 | Proposed | Could Have, R2 | — | — | Deferred. R2 business requirement; no SRS requirement yet. | — |
| BR-MIG-001 Existing Product Data Assessment | OBJ-08 | Selected | Must Have, R1 | SRS-MIG-001 | 1 | Covered by SRS requirement | FT, BAT |
| BR-MIG-002 Existing Inventory Data Assessment | OBJ-03, OBJ-08 | Proposed | Must Have, R1 | SRS-MIG-005, SRS-MIG-009 | 2 | Covered by multiple SRS requirements. Assessment is a business activity; the software records counts against existing records. | IN, FT, BAT |
| BR-MIG-003 Existing Customer Data Assessment | OBJ-06 | Pending Decision | Could Have, R1 | SRS-MIG-011 | 2 | Conditional coverage. Every covering requirement depends on an open decision. | FT |
| BR-MIG-004 Data Quality Validation | OBJ-03, OBJ-08 | Selected | Must Have, R1 | SRS-MIG-001 to SRS-MIG-003, SRS-MIG-008 | 4 | Covered by multiple SRS requirements | FT, DI, BAT |
| BR-MIG-005 Initial Inventory Reconciliation | OBJ-03 | Selected | Must Have, R1 | SRS-MIG-005 | 1 | Covered by SRS requirement. Counting is physical; the software records counts and differences. | FT, BAT |
| BR-MIG-006 Opening Stock Establishment | OBJ-03 | Selected | Must Have, R1 | SRS-MIG-004, SRS-MIG-006, SRS-MIG-007 | 4 | Covered by multiple SRS requirements | FT, ST, DI |
| BR-MIG-007 Business Process Transition | OBJ-08 | Proposed | Must Have, R1 | — | — | Outside software scope. Changing working practices is a business activity (Section 22.3). | — |
| BR-MIG-008 Staff Onboarding | OBJ-06, OBJ-08 | Proposed | Must Have, R1 | SRS-NFR-024 | — | Covered by SRS requirement. Training is a business activity; the software supplies staff guidance. | IN |
| BR-MIG-009 Commercial Launch Readiness | OBJ-08 | Selected | Must Have, R1 | — | — | Outside software scope. Launch approval is given by the Business Owner after acceptance testing and readiness review (SEL-41). | — |
| BR-MIG-010 Post-Launch Operational Support | OBJ-08 | Proposed | Should Have, R1 | SRS-NFR-024, SRS-NFR-030 | — | Covered by multiple SRS requirements. Support arrangements are operational; the software supplies documentation and recovery procedures. | IN |
| BR-MIG-011 Historical Data Migration | OBJ-08 | Pending Decision | Could Have, R1 | SRS-MIG-010 | 1 | Conditional coverage. Every covering requirement depends on an open decision. | FT |
| BR-MIG-012 Business Acceptance Testing | OBJ-08 | Selected | Must Have, R1 | SRS-MIG-008 | 1 | Covered by SRS requirement. Testing is performed by the business; the software provides the verification report. | FT, BAT |

### 26.4 Business Rule Coverage

| Rule domain | Rules | Cited by SRS requirements | Not cited |
|---|---|---|---|
| RULE-CAT | 12 | 12 | 0 |
| RULE-SKU | 12 | 12 | 0 |
| RULE-PRI | 16 | 16 | 0 |
| RULE-CUR | 18 | 18 | 0 |
| RULE-INV | 25 | 25 | 0 |
| RULE-RSV | 17 | 17 | 0 |
| RULE-CUS | 13 | 13 | 0 |
| RULE-GST | 10 | 10 | 0 |
| RULE-CART | 11 | 11 | 0 |
| RULE-CHK | 15 | 15 | 0 |
| RULE-ORD | 16 | 16 | 0 |
| RULE-PAY | 20 | 20 | 0 |
| RULE-DLV | 15 | 15 | 0 |
| RULE-PUP | 13 | 13 | 0 |
| RULE-CAN | 11 | 11 | 0 |
| RULE-RET | 8 | 8 | 0 |
| RULE-REF | 14 | 14 | 0 |
| RULE-SUP | 10 | 7 | 3 |
| RULE-PRM | 6 | 1 | 5 |
| RULE-LOC | 13 | 13 | 0 |
| RULE-AUT | 16 | 15 | 1 |
| RULE-AUD | 9 | 9 | 0 |
| RULE-NOT | 12 | 12 | 0 |
| RULE-FIN | 11 | 11 | 0 |
| RULE-DAT | 8 | 8 | 0 |
| **Total** | **331** | **322** | **9** |

**Rules not cited, and why.**

| Rule | Classification | Reason |
|---|---|---|
| RULE-SUP-008 Supplier and Product Relationships | Proposed | Later release: supplier–product relationships (BR-SUP-004, Release 2). |
| RULE-SUP-009 Purchase Cost | Pending Decision | Later release: purchase cost (BR-SUP-005, Release 2; UBD-42). |
| RULE-SUP-010 Purchase Orders | Proposed | Later release: purchase orders (BR-SUP-007, Release 2; UBD-39). |
| RULE-PRM-002 Promotion Eligibility and Validity | Proposed | Later release: promotions (BR-SAL-012, Release 2; UBD-60). Release 1 applies no discount (SRS-SAL-026). |
| RULE-PRM-003 Discounts Do Not Produce Negative Amounts | Proposed | Later release: promotions (BR-SAL-012, Release 2; UBD-60). |
| RULE-PRM-004 Discounts Are Kept With the Order | Proposed | Later release: promotions (BR-SAL-012, Release 2; UBD-60). |
| RULE-PRM-005 Promotion Policy | Pending Decision | Later release: promotions (BR-SAL-012, Release 2; UBD-60). |
| RULE-PRM-006 Refunds on Discounted Orders | Proposed | Later release: promotions (BR-SAL-012, Release 2; UBD-60). |
| RULE-AUT-016 Launch Approval | Selected | Outside the software: the launch approval is a business act (BR-MIG-009, SEL-41). |

By BA-005 classification, the cited rules are 96 Confirmed, 94 Derived, 43 Selected, 52 Proposed, and 37 Pending Decision. Citing a Proposed or Pending rule does not promote it: the SRS requirement's maturity reflects it.

### 26.5 SRS Requirements Without a Source Requirement

| Requirement | Maturity | Rationale |
|---|---|---|
| SRS-NFR-021 Separable responsibilities | Proposed | Maintainability. |
| SRS-NFR-022 Rule traceability in implementation | Proposed | Change traceability. |
| SRS-NFR-023 Testability | Proposed | Verification without live payments. |

Every other SRS requirement names at least one source business requirement. Every SRS requirement names at least one source requirement or business rule, or states a rationale: 3 have neither a source requirement nor a rule and rest on their stated rationale.

### 26.6 Traceability by Objective

| Objective | Business requirements | Covered | SRS requirements serving them |
|---|---|---|---|
| OBJ-01 Launch a commercial online sales channel | 23 | 23 | 72 |
| OBJ-02 Support local buying preferences | 24 | 24 | 52 |
| OBJ-03 Protect inventory accuracy | 34 | 33 | 80 |
| OBJ-04 Protect financial accuracy | 37 | 36 | 92 |
| OBJ-05 Run fulfillment reliably | 45 | 45 | 99 |
| OBJ-06 Control and account for staff activity | 29 | 29 | 91 |
| OBJ-07 Give the business visibility | 18 | 13 | 18 |
| OBJ-08 Build for staged growth | 14 | 8 | 10 |

The objectives are Proposed in BA-002 and carry no numeric targets (UBD-34).

### 26.7 Findings

| No. | Type | Finding | Treatment |
|---|---|---|---|
| 1 | Priority dependency | BR-SEC-002 (separation of approval and execution) is Should Have, but BR-RET-003 (refund approval) and BR-INV-008 (adjustments) are Must Have and rely on that separation. SRS-SEC-007 and SRS-SEC-008 therefore carry Should Have while Must Have requirements depend on them. | Recommend raising BR-SEC-002, and with it SRS-SEC-007 and SRS-SEC-008, to Must Have (Section 24.5). |
| 2 | Brief and baseline differ | The task brief lists product reviews and a wishlist among storefront capabilities. BA-002 places both in Release 2 as Could Have (BR-CUS-011, BR-CUS-012; UBD-38 partially resolved). | Release 2 kept (SRS-CUS-015, SRS-CUS-016). |
| 3 | Brief and baseline differ | The task brief lists supplier information among Release 1 receiving capabilities. BR-SUP-001 is Release 2. In Release 1 a receipt records where goods came from (RULE-SUP-002) without a supplier record. | Release 2 kept (SRS-SUP-006); SRS-SUP-003 records the source. |
| 4 | Terminology | The task brief names a platform administrator and an authorized catalog administrator as actors. BA-003 has one Administrator (STK-02); the catalog administrator is an authority whose holder is undecided (SEL-24, UBD-50). | Mapped in Section 9.1 without creating a stakeholder. |
| 5 | Recorded in BA-005 Section 40.5 | BA-001 still lists stakeholders only to STK-09; STK-10 to STK-16 are defined in BA-003. | Not corrected; reported again. |
| 6 | Recorded in BA-005 Section 40.5 | SEL-16 does not say whether a person other than the customer may collect with the pickup code. | SRS-FUL-022 verifies the code only; collection by another person remains open. |
| 7 | Recorded in BA-005 Section 40.5 | No holding period applies to accepted cash orders or uncollected pickups, so stock can remain reserved until staff act. | Staff visibility required (SRS-FUL-027, SRS-ADM-011); UBD-15 open. |
| 8 | Register classification | UBD-46 is the only Deferred decision whose stage is launch rather than implementation, while other reconciliation decisions are implementation-stage. | No change; SRS-SEC-013 is Conditional accordingly. |
| 9 | Missing dependencies | 72 SRS requirements cite business rules whose open decisions the requirement did not itself name. | Shown in each row as "via rules" and included in the impact view (Section 25.3). |
| 10 | Priority dependencies | 3 dependencies run from a requirement to one of lower priority: SRS-INV-008 on SRS-SEC-007, SRS-INV-016 on SRS-SEC-007, SRS-RET-010 on SRS-SEC-007. | See finding 1 and Section 24.5. |
| 11 | Contradictory references | 0 Established requirements rest only on Proposed or Pending rules with no Confirmed source requirement. | None found. |
| 12 | Unmapped business requirements | 0 Release 1 business requirements have no SRS requirement and no stated disposition; 10 have no SRS requirement in total, each with a disposition in Section 26.3. | — |
| 13 | Unmapped SRS requirements | 3 SRS requirements have no source business requirement (Section 26.5). | Each states a rationale; all are Proposed. |
| 14 | Unresolved rules | 37 cited rules are Pending Decision in BA-005, cited by 36 SRS requirements. 30 of these are Conditional or Deferred. | The other 6 (SRS-INV-033, SRS-SAL-006, SRS-FUL-017, SRS-PAY-021, SRS-ADM-011, SRS-NFR-010) state an obligation that holds whatever is decided; the pending part is carried as a dependency or by another requirement. |
| 15 | Further decomposition needed | Broad requirements to be decomposed in the detailed functional or non-functional requirements: SRS-ADM-002, SRS-ADM-003, SRS-ADM-004, SRS-ADM-005, SRS-ADM-006, SRS-NFR-011, SRS-NFR-020, SRS-PAY-017, SRS-RET-015, SRS-SEC-005. | Task 08 and the non-functional requirements document. |

### 26.8 Validation Performed

| Check | Result |
|---|---|
| Baseline commit | `HEAD` and `origin/main` are `3fa9a5b`; no later commit |
| Source versions | BA-001 1.2; BA-002 to BA-005 1.1; status of all five is the consolidated planning baseline |
| Reported source counts | 10 of 10 agree (Section 1.2) |
| SRS identifiers unique | 356 identifiers, 0 duplicates |
| SRS numbering | Every domain numbered from 001 without gaps |
| References to business identifiers | BR 180 cited, 0 undefined; RULE 331 cited, 0 undefined; UBD 63 cited, 0 undefined; SEL 42 cited, 0 undefined; STK 16 cited, 0 undefined; SM 8 cited, 0 undefined; DT 3 cited, 0 undefined; BI 19 cited, 0 undefined; EXC 21 cited, 0 undefined; VS 38 cited, 0 undefined; BAC 0 cited, 0 undefined; CON 21 cited, 0 undefined; SOD 1 cited, 0 undefined; OBJ 8 cited, 0 undefined |
| References to SRS identifiers | 356 cited, 0 undefined |
| Business requirement dispositions | 180 of 180 have a disposition |
| Maturity conditions (Section 2.4) | Applied to every requirement by script; Established requires a Confirmed source; Conditional and Deferred require an open decision; Deferred requires a Deferred decision |
| Priority and release against sources | Release mismatches 0; priority differences 0; 3 recommended changes listed, none applied |
| Normative form | 304 of 356 statements begin "The system shall" with one "shall" |
| Invariants and exceptions | All 19 BA-005 invariants and all 21 exception cases referenced |
| Provider and channel names | None found (provider names, SMS, Telegram) |
| Invented numeric values | Only the selected 15-minute period appears (5 occurrences) |
| Document structure | 30 numbered sections; 86 tables with consistent columns; 3 Mermaid diagrams checked for bracket balance only, not rendered |
| Repository changes | Only `docs/02-requirements/SRS.md` added; checked with `git status` before reporting |

**Semantic review.** The requirements were reviewed by reading against the selections, the state models, and the rules they cite, for the points listed in the task's final validation (allocation, reservation and deduction timing, manual assignment, pickup code, no pickup deadline, staff review of cancellations, Release 1 returns with inspection, guest verification, registration, languages, cart persistence, accessibility target, deferred payment and currency policies, undecided delivery pricing and return period, deferred tax and invoicing). This review was performed by the author alone; it is not an independent review.

**Limitations.** Automated checks confirm identifiers, references, counts, and structure, not meaning. The Mermaid diagrams have not been rendered. No stakeholder has reviewed this document.

---

## 27. Verification and Validation Strategy

### 27.1 Methods

| Code | Method | Use | Requirements using it |
|---|---|---|---|
| IN | Inspection | Review of documents, configuration, or delivered artefacts against the requirement. | 35 |
| AN | Analysis | Reasoning or calculation showing the requirement is met, such as proof that quantities reconcile. | 7 |
| DM | Demonstration | Showing the behaviour in operation without detailed measurement. | 7 |
| FT | Functional testing | Tests of required behaviour, including negative cases. | 251 |
| IT | Integration testing | Tests of behaviour across external interfaces, with simulated providers until providers are selected. | 28 |
| ST | Security testing | Tests of authentication, authorization, data protection, and abuse resistance. | 53 |
| AT | Accessibility testing | Automated and manual evaluation against the WCAG 2.2 AA target. | 9 |
| PT | Performance testing | Load and concurrency tests against targets still to be set. | 5 |
| DI | Data integrity testing | Tests that records, quantities, and amounts stay consistent under repetition, concurrency, and failure. | 67 |
| BAT | Business acceptance testing | Testing by the business against the BAC criteria (BR-MIG-012). | 13 |

Every requirement names at least one method (356 of 356).

### 27.2 Critical Validation Areas

BA-005 validation scenarios are listed where they exercise the same rules. They become test cases in the acceptance criteria document.

| Area | Requirements | BA-005 scenarios | Methods |
|---|---|---|---|
| Concurrent inventory reservations | SRS-INV-021, SRS-INV-023, SRS-INV-005 | VS-002, VS-003, VS-005, VS-010, VS-081 | DI, PT |
| Duplicate order prevention | SRS-SAL-022, SRS-NFR-014 | VS-020 | DI, FT |
| Inventory deduction at handover | SRS-INV-029, SRS-INV-030, SRS-FUL-008, SRS-FUL-026 | VS-012, VS-013, VS-055, VS-077, VS-082 | DI, FT |
| Cancellation and reservation release | SRS-ORD-020 to SRS-ORD-024, SRS-INV-026 | VS-011, VS-044, VS-076, VS-085, VS-086 | FT, DI |
| Delivery dispatch eligibility | SRS-FUL-007, SRS-FUL-008 | VS-048, VS-049 | FT |
| Store pickup verification | SRS-FUL-021 to SRS-FUL-023 | VS-053, VS-084 | FT, ST |
| Duplicate pickup prevention | SRS-FUL-024 | VS-054, VS-055 | FT, ST |
| Failed delivery handling | SRS-FUL-012 to SRS-FUL-015 | VS-051, VS-082 | FT, DI |
| Returned stock inspection | SRS-RET-005, SRS-RET-006, SRS-INV-013, SRS-INV-014 | VS-008 | FT, DI |
| Guest order security | SRS-CUS-010, SRS-CUS-011, SRS-NFR-008 | VS-087 | ST |
| Staff authorization | SRS-SEC-003, SRS-SEC-010, SRS-SEC-011 | VS-032, VS-036, VS-058, VS-064 | ST |
| Sensitive operation approval | SRS-SEC-007 to SRS-SEC-009, SRS-RET-010, SRS-INV-016 | VS-067, VS-090 | ST, FT |
| Cart recovery | SRS-SAL-006, SRS-SAL-007 | VS-088 | FT |
| Localization | SRS-LOC-001 to SRS-LOC-006 | VS-089 | FT, BAT |
| Accessibility | SRS-NFR-031 to SRS-NFR-037 | — | AT |
| Data migration integrity | SRS-MIG-002 to SRS-MIG-008 | — | DI, BAT |
| Payment verification and duplicate confirmation (conditional) | SRS-PAY-003, SRS-PAY-007, SRS-PAY-008 | VS-016, VS-038, VS-040 | IT, DI |
| Refund limits | SRS-RET-012, SRS-RET-013 | VS-059 to VS-061 | DI |

### 27.3 Principles

- Verification uses test data and simulated external providers; no live payment is used before a provider is selected (SRS-NFR-023).
- Concurrency and duplicate-request behaviour are tested deliberately, not inferred from single-user tests.
- Accessibility is tested against the WCAG 2.2 AA target by automated checks and manual review; results are reported as findings, not as conformance.
- Business acceptance testing is performed by the business against the BAC criteria (BR-MIG-012).
- No test has been run. No result is reported in this document.

---

## 28. Risks and Limitations

| ID | Risk or limitation | Effect | Response |
|---|---|---|---|
| SR-01 | The business baseline is not formally approved. | Selected requirements could be reversed. | Approval is the first launch blocker; Selected maturity marks every affected requirement. |
| SR-02 | Payment and currency policies are deferred. | Checkout, confirmation, expiry, refunds, and reconciliation cannot be completed. | Integrity obligations are fixed now; content is marked Deferred (Section 25.2). |
| SR-03 | The 15-minute reservation period may not fit the provider. | Expiry rules may change. | SRS-INV-027 and SRS-PAY-011 are Conditional. |
| SR-04 | No period applies to accepted cash orders or uncollected pickups. | Stock can stay reserved until staff act. | Staff visibility (SRS-FUL-027, SRS-ADM-011); decision UBD-15 remains open. |
| SR-05 | No workload data exists (UBD-34). | Performance and capacity targets cannot be set. | Targets are pending (SRS-NFR-011, SRS-NFR-018). |
| SR-06 | Role assignments and staff numbers are unknown (UBD-27, UBD-43). | Separation may be impossible in a small team. | Configurable roles and an approved oversight arrangement (SRS-SEC-005, SRS-SEC-009). |
| SR-07 | Legal obligations are not identified (UBD-29). | Retention, consent, and invoicing requirements may be added. | Conditional requirements (SRS-SAL-025, SRS-DAT-005, SRS-DAT-006, SRS-PAY-022). |
| SR-08 | Over-the-counter sales of online stock are controlled only by staff procedure. | The online record can drift from the shelf (BA-005 EXC-20). | Reconciliation by count and transfer reporting (SRS-INV-018, SRS-RPT-005). |
| SR-09 | Persona needs are unvalidated hypotheses. | Usability requirements may not match real customers. | Research decision UBD-53; usability validation in testing. |
| SR-10 | This document was prepared by one author from the documents alone, without stakeholder review. | Interpretation errors are possible. | Requirements review before Task 08. |

---

## 29. Requirements Readiness Assessment

### 29.1 Method

Each capability is classified from the decisions its requirements depend on, directly or through their rules, using the method of BA-005 Section 40.8: **Deferred** where all its requirements are for a later release; **Blocked** where at least a third of its requirements depend directly on a Deferred decision; **Conditionally Ready** where any requirement is Deferred or depends on a decision that blocks the SRS or implementation; otherwise **Ready for Detailed Requirements**. A Conditional requirement whose open decisions block only launch does not lower the classification, because it can be specified as a configurable value or assignment. The six readiness columns are then judged from the open decisions listed.

### 29.2 Assessment

| Capability | Requirements | Assessment | Write detailed requirements | UX/UI design | Architecture | Implementation | Testing | Commercial launch | Reason |
|---|---|---|---|---|---|---|---|---|---|
| Customer Storefront: Product Discovery | 9 | **Ready for Detailed Requirements** | Ready | Conditional: UBD-31, UBD-41, UBD-50 | Ready | Ready once designed | After implementation | Blocked until UBD-31, UBD-41, UBD-50 are settled, and formal approval | 7 established, 1 selected, 0 derived, 1 proposed, 0 conditional, 0 deferred. |
| Product and Catalog Management | 13 | **Ready for Detailed Requirements** | Ready | Conditional: UBD-31, UBD-41, UBD-50 | Ready | Ready once designed | After implementation | Blocked until UBD-06, UBD-31, UBD-41, UBD-50 are settled, and formal approval | 3 established, 1 selected, 3 derived, 5 proposed, 1 conditional, 0 deferred. |
| Inventory Management | 34 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-20, UBD-32 | Conditional: UBD-11 | Partly: UBD-11, UBD-15, UBD-56, UBD-57 open | Partly; open content untestable until decided | Blocked until UBD-11, UBD-15, UBD-19, UBD-20, UBD-27, UBD-32, UBD-45, UBD-47, UBD-56, UBD-57, UBD-61 are settled, and formal approval | 9 established, 7 selected, 12 derived, 2 proposed, 4 conditional, 0 deferred. |
| Customer Accounts | 16 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-13, UBD-14, UBD-20, UBD-50 | Conditional: UBD-25 | Partly: UBD-14, UBD-25, UBD-58 open | Partly; open content untestable until decided | Blocked until UBD-13, UBD-14, UBD-20, UBD-25, UBD-29, UBD-50, UBD-58 are settled, and formal approval | 4 established, 4 selected, 2 derived, 3 proposed, 3 conditional, 0 deferred. |
| Later-release capabilities | 4 | **Deferred** | Later release | Later release | Later release | Later release | Later release | Later release | 0 established, 1 selected, 0 derived, 3 proposed, 0 conditional, 0 deferred. |
| Customer Support | 3 | **Ready for Detailed Requirements** | Ready | Ready | Ready | Ready once designed | After implementation | Blocked until UBD-27 are settled, and formal approval | 1 established, 2 selected, 0 derived, 0 proposed, 0 conditional, 0 deferred. |
| Shopping Cart and Checkout | 26 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-13, UBD-14, UBD-22, UBD-31, UBD-32, UBD-33, UBD-54, UBD-63 | Conditional: UBD-11, UBD-25 | Partly: UBD-11, UBD-14, UBD-22, UBD-25, UBD-54, UBD-58 open | Partly; open content untestable until decided | Blocked until UBD-11, UBD-13, UBD-14, UBD-22, UBD-25, UBD-29, UBD-31, UBD-32, UBD-33, UBD-54, UBD-58, UBD-63 are settled, and formal approval | 7 established, 4 selected, 6 derived, 4 proposed, 5 conditional, 0 deferred. |
| Order Management | 19 | **Conditionally Ready** | Yes, carrying the open items | Ready | Conditional: UBD-10, UBD-11, UBD-25 | Partly: UBD-10, UBD-11, UBD-25, UBD-56 open | Partly; open content untestable until decided | Blocked until UBD-10, UBD-11, UBD-19, UBD-25, UBD-29, UBD-56 are settled, and formal approval | 13 established, 0 selected, 3 derived, 1 proposed, 2 conditional, 0 deferred. |
| Cancellation and Returns | 15 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-20 | Conditional: UBD-25 | Partly: UBD-21, UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-19, UBD-20, UBD-21, UBD-25, UBD-27, UBD-44 are settled, and formal approval | 2 established, 8 selected, 2 derived, 0 proposed, 3 conditional, 0 deferred. |
| Home Delivery | 16 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-13 | Conditional: UBD-11, UBD-12 | Partly: UBD-11, UBD-21 open | Partly; open content untestable until decided | Blocked until UBD-11, UBD-12, UBD-13, UBD-19, UBD-21, UBD-27 are settled, and formal approval | 3 established, 7 selected, 1 derived, 1 proposed, 4 conditional, 0 deferred. |
| Store Pickup | 15 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-32, UBD-33 | Conditional: UBD-11, UBD-25 | Partly: UBD-11, UBD-21, UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-11, UBD-21, UBD-25, UBD-32, UBD-33, UBD-47 are settled, and formal approval | 3 established, 9 selected, 1 derived, 0 proposed, 2 conditional, 0 deferred. |
| Refunds | 7 | **Blocked** | Integrity obligations only | Conditional: UBD-14 | Conditional: UBD-11 | Blocked: UBD-11, UBD-21 | Integrity rules only, with simulated providers | Blocked until UBD-11, UBD-14, UBD-21, UBD-27, UBD-44 are settled, and formal approval | 3 established, 0 selected, 2 derived, 0 proposed, 1 conditional, 1 deferred. |
| Payment records and offline payment | 8 | **Blocked** | Integrity obligations only | Ready | Conditional: UBD-11 | Blocked: UBD-11 | Integrity rules only, with simulated providers | Blocked until UBD-11, UBD-19, UBD-47 are settled, and formal approval | 5 established, 0 selected, 2 derived, 0 proposed, 1 conditional, 0 deferred. |
| Online payment processing | 9 | **Blocked** | Integrity obligations only | Not applicable | Conditional: UBD-10, UBD-11, UBD-25 | Blocked: UBD-10, UBD-11, UBD-57 | Integrity rules only, with simulated providers | Blocked until UBD-10, UBD-11, UBD-15, UBD-25, UBD-57 are settled, and formal approval | 0 established, 0 selected, 1 derived, 1 proposed, 3 conditional, 4 deferred. |
| Financial reconciliation, settlement, tax, and invoicing | 9 | **Blocked** | Integrity obligations only | Conditional: UBD-22 | Conditional: UBD-10, UBD-11 | Blocked: UBD-10, UBD-11, UBD-22, UBD-23, UBD-46, UBD-59 | Integrity rules only, with simulated providers | Blocked until UBD-10, UBD-11, UBD-19, UBD-22, UBD-23, UBD-46, UBD-59 are settled, and formal approval | 0 established, 0 selected, 2 derived, 0 proposed, 5 conditional, 2 deferred. |
| Pricing | 8 | **Conditionally Ready** | Yes, carrying the open items | Ready | Ready | Partly: UBD-59 open | Partly; open content untestable until decided | Blocked until UBD-27, UBD-59 are settled, and formal approval | 7 established, 0 selected, 1 derived, 0 proposed, 0 conditional, 0 deferred. |
| Currency conversion | 7 | **Blocked** | Integrity obligations only | Conditional: UBD-09, UBD-54 | Conditional: UBD-10, UBD-11 | Blocked: UBD-07, UBD-08, UBD-09, UBD-10, UBD-11 | Integrity rules only, with simulated providers | Blocked until UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-27, UBD-54 are settled, and formal approval | 1 established, 0 selected, 1 derived, 0 proposed, 2 conditional, 3 deferred. |
| Supplier and Goods Receiving | 5 | **Ready for Detailed Requirements** | Ready | Ready | Ready | Ready once designed | After implementation | Formal approval and acceptance testing | 2 established, 0 selected, 1 derived, 2 proposed, 0 conditional, 0 deferred. |
| Administration Dashboard | 11 | **Conditionally Ready** | Yes, carrying the open items | Ready | Conditional: UBD-12, UBD-25 | Partly: UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-12, UBD-19, UBD-25, UBD-27, UBD-29, UBD-44, UBD-45, UBD-47, UBD-52, UBD-61 are settled, and formal approval | 6 established, 1 selected, 0 derived, 4 proposed, 0 conditional, 0 deferred. |
| Staff Authorization and Governance | 14 | **Conditionally Ready** | Yes, carrying the open items | Ready | Ready | Partly: UBD-46 open | Partly; open content untestable until decided | Blocked until UBD-27, UBD-43, UBD-44, UBD-46, UBD-47, UBD-52 are settled, and formal approval | 4 established, 4 selected, 3 derived, 1 proposed, 2 conditional, 0 deferred. |
| Notifications | 14 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-33 | Conditional: UBD-12, UBD-25 | Partly: UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-12, UBD-25, UBD-29, UBD-33 are settled, and formal approval | 7 established, 1 selected, 2 derived, 2 proposed, 2 conditional, 0 deferred. |
| Reporting | 11 | **Conditionally Ready** | Yes, carrying the open items | Ready | Ready | Partly: UBD-21, UBD-34, UBD-59 open | Partly; open content untestable until decided | Blocked until UBD-19, UBD-21, UBD-27, UBD-34, UBD-59, UBD-61 are settled, and formal approval | 1 established, 0 selected, 0 derived, 10 proposed, 0 conditional, 0 deferred. |
| Audit | 7 | **Ready for Detailed Requirements** | Ready | Ready | Ready | Ready once designed | After implementation | Blocked until UBD-29 are settled, and formal approval | 2 established, 0 selected, 2 derived, 2 proposed, 1 conditional, 0 deferred. |
| Localization | 12 | **Conditionally Ready** | Yes, carrying the open items | Conditional: UBD-13, UBD-41, UBD-50 | Conditional: UBD-25 | Partly: UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-13, UBD-25, UBD-41, UBD-50 are settled, and formal approval | 6 established, 3 selected, 0 derived, 3 proposed, 0 conditional, 0 deferred. |
| Data Migration and Transition | 11 | **Ready for Detailed Requirements** | Ready | Conditional: UBD-41 | Ready | Ready once designed | After implementation | Blocked until UBD-03, UBD-06, UBD-27, UBD-29, UBD-41, UBD-47, UBD-61 are settled, and formal approval | 0 established, 8 selected, 0 derived, 0 proposed, 3 conditional, 0 deferred. |
| Accessibility | 9 | **Ready for Detailed Requirements** | Ready | Conditional: UBD-50 | Ready | Ready once designed | After implementation | Blocked until UBD-50 are settled, and formal approval | 0 established, 8 selected, 1 derived, 0 proposed, 0 conditional, 0 deferred. |
| Information Integrity | 7 | **Ready for Detailed Requirements** | Ready | Not applicable | Ready | Ready once designed | After implementation | Blocked until UBD-29 are settled, and formal approval | 0 established, 0 selected, 4 derived, 1 proposed, 2 conditional, 0 deferred. |
| External Interfaces | 5 | **Conditionally Ready** | Yes, carrying the open items | Not applicable | Conditional: UBD-25 | Partly: UBD-25 open | Partly; open content untestable until decided | Blocked until UBD-25, UBD-41, UBD-52 are settled, and formal approval | 0 established, 0 selected, 2 derived, 1 proposed, 2 conditional, 0 deferred. |
| Security | 9 | **Ready for Detailed Requirements** | Ready | Not applicable | Ready | Ready once designed | After implementation | Blocked until UBD-27, UBD-48 are settled, and formal approval | 1 established, 0 selected, 7 derived, 1 proposed, 0 conditional, 0 deferred. |
| Performance | 2 | **Conditionally Ready** | Yes, carrying the open items | Not applicable | Ready | Partly: UBD-34 open | Partly; open content untestable until decided | Blocked until UBD-34 are settled, and formal approval | 0 established, 0 selected, 0 derived, 1 proposed, 1 conditional, 0 deferred. |
| Reliability | 4 | **Conditionally Ready** | Yes, carrying the open items | Not applicable | Ready | Partly: UBD-56 open | Partly; open content untestable until decided | Blocked until UBD-56 are settled, and formal approval | 0 established, 0 selected, 4 derived, 0 proposed, 0 conditional, 0 deferred. |
| Availability | 1 | **Conditionally Ready** | Yes, carrying the open items | Not applicable | Ready | Partly: UBD-34 open | Partly; open content untestable until decided | Blocked until UBD-34, UBD-48 are settled, and formal approval | 0 established, 0 selected, 0 derived, 0 proposed, 1 conditional, 0 deferred. |
| Scalability | 2 | **Conditionally Ready** | Yes, carrying the open items | Not applicable | Ready | Partly: UBD-34 open | Partly; open content untestable until decided | Blocked until UBD-32, UBD-34 are settled, and formal approval | 0 established, 0 selected, 0 derived, 1 proposed, 1 conditional, 0 deferred. |
| Maintainability | 5 | **Ready for Detailed Requirements** | Ready | Not applicable | Ready | Ready once designed | After implementation | Blocked until UBD-27, UBD-48 are settled, and formal approval | 0 established, 0 selected, 1 derived, 4 proposed, 0 conditional, 0 deferred. |
| Usability | 3 | **Ready for Detailed Requirements** | Ready | Ready | Ready | Ready once designed | After implementation | Formal approval and acceptance testing | 0 established, 1 selected, 1 derived, 1 proposed, 0 conditional, 0 deferred. |
| Backup and Recovery | 3 | **Ready for Detailed Requirements** | Ready | Not applicable | Ready | Ready once designed | After implementation | Blocked until UBD-48 are settled, and formal approval | 0 established, 0 selected, 0 derived, 1 proposed, 2 conditional, 0 deferred. |
| Observability | 3 | **Ready for Detailed Requirements** | Ready | Not applicable | Ready | Ready once designed | After implementation | Blocked until UBD-29, UBD-48 are settled, and formal approval | 0 established, 0 selected, 2 derived, 1 proposed, 0 conditional, 0 deferred. |

Summary: 13 Ready for Detailed Requirements; 18 Conditionally Ready; 5 Blocked; 1 Deferred (of 37 capabilities). For this assessment the payment and currency groups of Section 14 are divided into the capabilities BA-005 assessed separately, and later-release requirements are grouped together.

### 29.3 Commercial Launch

The system is **not** commercially ready, and this document does not make it so. Commercial launch requires, at least:

1. Formal approval of the Phase 01 baseline and of this specification by the Business Owner.
2. The 11 deferred decisions: UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-21, UBD-22, UBD-23, UBD-46, UBD-57, UBD-59 (payment, currency, refund, tax, invoicing, reconciliation).
3. The 9 other decisions that block the SRS or implementation: UBD-14, UBD-15, UBD-25, UBD-34, UBD-35, UBD-53, UBD-54, UBD-56, UBD-58.
4. The 24 other decisions that block commercial launch: UBD-03, UBD-06, UBD-12, UBD-13, UBD-19, UBD-20, UBD-27, UBD-28, UBD-29, UBD-31, UBD-32, UBD-33, UBD-36, UBD-37, UBD-41, UBD-43, UBD-44, UBD-45, UBD-47, UBD-48, UBD-50, UBD-52, UBD-61, UBD-63.
5. Publication of the delivery, cancellation, return, and privacy policies (SEL-40).
6. A verified physical opening count, catalog, and initial import (SEL-05, SEL-39).
7. Business acceptance testing, an operational readiness review, and the Business Owner's launch approval (SEL-41).

### 29.4 Approval Status

No business document and no part of this specification has been formally approved. Selected requirements rest on project-owner selections that await the Business Owner's formal approval.

---

## 30. Requirements Consolidation

### 30.1 Scope and Baseline

Task 10 (requirements finalization) reviewed this specification together with FR-001 and NFR-001, and created UC-001 (Use Cases) and AC-001 (Acceptance Criteria). The repository baseline was commit `b2a7fbb` on `main`, equal to `origin/main`. The figures recorded earlier were recounted from the documents:

| Item | Reported | Found |
|---|---|---|
| Business requirements | 180 | 180 |
| Business rules | 331 | 331 |
| Business decisions (UBD) | 63 | 63 |
| Business acceptance criteria (BAC) | 43 | 43 |
| SRS requirements | 356 | 356 |
| Functional requirements | 219 | 219 before Version 1.1; 220 after (FR-INV-024 added) |
| Non-functional requirements | 187 | 187 |
| Proposed engineering targets | 33 | 33 |

Consolidation rules: no identifier was renumbered or removed; only inconsistencies that need no new business decision were corrected; everything that needs a decision is marked pending and listed in Sections 30.4 and 30.5. The five Business Analysis documents were not changed; amendments to them are proposed in Section 30.4. Nothing in this section has been approved.

### 30.2 Findings

| No. | Finding | Requirements reviewed | Outcome | Status | Approval needed |
|---|---|---|---|---|---|
| 01 | Sensitive operation approval priority | BR-SEC-002 (Should Have), SRS-SEC-007, SRS-SEC-008, FR-STA-007, NFR-SEC-017 (all Should Have in Version 1.0); Must Have operations relying on them: FR-STA-003, FR-INV-008, FR-INV-010, FR-MIG-006, FR-PAY-019, SRS-INV-008, SRS-INV-016, SRS-RET-010 | Mandatory refunds, adjustments, transfers, opening stock, and access changes must not depend on an optional control. SRS-SEC-007, SRS-SEC-008, FR-STA-007, and NFR-SEC-017 now carry Must Have as an **engineering safeguard**. The business priority of BR-SEC-002 is unchanged; amendment BA-A01 proposes Must Have | Safeguard applied; business priority pending | Business Owner (BA-A01) |
| 02 | Separation of duties | SRS-SEC-007 to SRS-SEC-009, FR-STA-004, FR-STA-007, FR-STA-008, NFR-SEC-016, NFR-SEC-017 | Preserved: requester, approver, and executor are compared as individual people; holding several roles never allows two steps of one operation; no self-approval; no emergency bypass. The Business Owner oversight arrangement (SRS-SEC-009, FR-STA-008) stays the only exception, configured by the Business Owner, with every use recorded and reported | Preserved; staffing open | Business Owner: who holds which role (UBD-27, UBD-43), refund and adjustment approvers (UBD-44, UBD-45), store staff duties (UBD-47), and the scope of the oversight arrangement (BA-A02) |
| 03 | Inventory discrepancy handling | SRS-INV-005, SRS-INV-017, SRS-INV-018, FR-INV-011, FR-INV-012, NFR-INT-009, NFR-INT-010 | SRS-INV-017 reworded so that a reduction below reserved stock is not applied, consistent with SRS-INV-005 and FR-INV-011. Consolidated behaviour in Section 30.3. FR-INV-024 adds a **sales hold** as a proposed operational control; NFR-INT-010 now states its quality condition. Reservations are kept; the system never chooses which customers lose them | Contradiction resolved; sales hold proposed | Business Owner: sales hold (BA-A05); adjustment approver (UBD-45) |
| 04 | Credential confidentiality | NFR-SEC-003, NFR-SEC-006, NFR-SEC-033, NFR-SEC-034, FR-ACC-004, FR-ACC-011, FR-PUP-005 | NFR-SEC-003 forbade sending any verification code or token by notification, which would prevent legitimate recovery and verification. Reworded: credentials go only through their intended flow to the authorized recipient (session establishment, messages to the recorded contact detail, pickup code to the order's customer and staff) and are never exposed through logs, analytics, error reports, unrelated responses, insecure channels, or unauthorized access | Resolved editorially | None; channel and token format stay open (UBD-25) |
| 05 | Account enumeration | FR-ACC-001, FR-ACC-003, FR-ACC-004, NFR-SEC-004 | FR-ACC-001 told the requester that an address was already registered, contrary to NFR-SEC-004. FR-ACC-001 now creates no duplicate account and answers without confirming that an account exists; NFR-SEC-004 requires practical resistance (same message and status, no readily observable timing difference, rate limits) and no longer demands identical timing | Resolved in requirements; wording open | Task 11 user-experience review of the neutral message and the notice to the address holder; the notice depends on UBD-25 |
| 06 | Password and session security | NFR-SEC-002, NFR-SEC-005, NFR-SEC-008, NFR-SEC-010, NFR-SEC-011, TGT-15, TGT-16, TGT-17, TGT-21 | Password-manager support, breached-password screening, adaptive hashing, and abuse protection are kept. TGT-21 revised: staff at least 15 characters while staff use passwords alone (current guidance for password-only accounts); customers at least 8, with 15 as an option. A second factor for staff holding sensitive permission groups (NFR-SEC-008) is recommended before commercial launch. Session values TGT-15 and TGT-16 unchanged | Proposed | Security owner and Business Owner for all values and for adopting a second factor |
| 07 | Account lifecycle | SRS-CUS-002, SRS-CUS-014, FR-ACC-001, FR-ACC-013, NFR-PRV-005, NFR-PRV-006 | No reuse policy chosen; the address of a closed account stays reserved meanwhile. Consequences of allowing reuse: the earlier holder's orders must never become visible to the new holder (privacy and order history); recovery must never reach the earlier account through the reused address; messages about earlier orders must not go to the new holder; any retention or deletion duty may apply (UBD-29). Consequences of permanent reservation: a former customer cannot register again with the same address | Open decision | Business Owner with legal input (UBD-29); amendment BA-A03 proposes adding the decision to the BA-002 register |
| 08 | Uncollected pickup | SRS-FUL-027 to SRS-FUL-030, SRS-INV-031, FR-PUP-009 to FR-PUP-012, FR-INV-022, FR-ADM-003 | Preserved: no fixed collection deadline, reminders sent by staff, visibility of waiting time, review by authorized staff, no automatic cancellation or release. FR-PUP-009 adds an optional configurable waiting level that only highlights orders and raises a staff alert | Preserved; waiting level proposed | Business Owner for any waiting level value; Uncollected trigger (BA-A04) |
| 09 | Cancellation and failed delivery | SRS-ORD-022, SRS-ORD-024, SRS-INV-026, SRS-FUL-015, FR-RET-003 to FR-RET-005, FR-DLV-008, FR-DLV-010 | SRS-ORD-024 now covers both stages. A customer request applies only before handover; after a failed delivery, cancellation is a staff resolution that keeps the consumed reservation and the deduction, restores nothing automatically, and sends returned goods to inspection | Resolved | None beyond UBD-19 (failed delivery procedures) |
| 10 | Requirement classification and quality | See Section 30.6 | Ambiguous scope defined by reference (SRS-NOT-003, SRS-SEC-016); content proposed for SRS-RPT-009 and SRS-ADM-009; missing value referenced (SRS-SEC-015); classification notes on SRS-ADM-010, SRS-INT-007, SRS-DAT-004; functional behaviour moved from NFR-INT-010 to FR-INV-024; stale section references corrected in FR-001 | Resolved editorially, with listed exceptions | Remaining priority recommendations (Section 24.5) |
| 11 | Business acceptance traceability | BAC-01 to BAC-43 | Every criterion is accounted for in AC-001 Section 10. BAC-34 is operational and is a commercial launch criterion, not a software test. BAC-42 is covered by non-functional acceptance criteria | Resolved | None |
| 12 | Engineering target review | TGT-01 to TGT-33 | All remain proposed. NFR-001 Section 9.1 classifies each by the steps it needs: architecture input, infrastructure validation, business workload information, security approval, business approval | Reviewed | As listed per target |

### 30.3 Consolidated Inventory Discrepancy Behaviour

Illustrative case: recorded sellable online stock 20, reserved 15, available 5; verified physical count 10.

| Step | Behaviour | Requirements |
|---|---|---|
| 1. Count recorded | The count of 10 and its difference of 10 from sellable stock are recorded. No quantity changes | SRS-INV-018, FR-INV-012 |
| 2. Shortage shown | Physical stock is shown to be 5 short of reserved stock | NFR-INT-009 |
| 3. New sales | **Proposed control (requires approval):** authorized staff place the SKU on sales hold; no new reservation is created and the product shows as unavailable. Without the hold, the 5 available units could still be sold | FR-INV-024, NFR-INT-010 |
| 4. Adjustment requested | A reduction of 10 is requested with a reason. Because it would leave sellable (10) below reserved (15), it is not applied | SRS-INV-005, SRS-INV-017, FR-INV-009, FR-INV-011 |
| 5. Orders identified | Every order holding a reservation for the SKU is recorded as an order exception; all reservations stay intact | SRS-INV-017, FR-INV-011, FR-ORD-011 |
| 6. Resolution | Authorized staff decide, order by order and with reasons, which to fulfill, delay, or cancel. The system makes no such choice | FR-RET-004 |
| 7. Adjustment applied | Once reserved stock no longer exceeds the reduced sellable stock, the approved adjustment is executed by a different person from the approver | FR-INV-010, FR-STA-007 |
| 8. Hold lifted | The hold is lifted by authorized staff after reconciliation | FR-INV-024 |
| 9. Evidence | Count, hold, exceptions, decisions, approval, and adjustment appear in the audit record; quantities agree with movements | NFR-OBS-009, NFR-INT-001, NFR-INT-007 |

### 30.4 Proposed Business Analysis Amendments

These amendments are proposed only. The Business Analysis documents were not changed.

| ID | Document | Proposed amendment | Reason | Approver |
|---|---|---|---|---|
| BA-A01 | BA-002 | Raise BR-SEC-002 Separation of Business Responsibilities from Should Have to Must Have | Finding 01 | Business Owner |
| BA-A02 | BA-003 Section 16.4; BA-005 RULE-AUT-007 | State what the oversight arrangement may allow, who reviews its use and how often, and that no emergency bypass exists | Finding 02 | Business Owner |
| BA-A03 | BA-002 decision register | Add a decision on whether the email address of a closed account may be registered again, with the consequences in finding 07 | Finding 07 | Business Owner, with legal input |
| BA-A04 | BA-005 SM-06 | Define the event that makes a pickup order Uncollected; the first reminder sent by staff is proposed | FR-001 Section 12.2, item 2 | Business Owner |
| BA-A05 | BA-005 inventory rules | Add the sales hold during an open discrepancy, if approved | Finding 03 | Business Owner |
| BA-A06 | BA-005 decision for SEL-16 | State whether a person other than the customer may collect a pickup order with the code | Section 26.7, finding 6 | Business Owner |
| BA-A07 | BA-001 | List stakeholders STK-10 to STK-16 defined in BA-003 | Section 26.7, finding 5 | Project owner |

### 30.5 Unresolved Decisions by Blocker Type

Identifiers are from the BA-002 decision register; no other register exists. A **design** blocker prevents product or technical design of the capability; an **implementation** blocker prevents building it; a **testing** blocker prevents its acceptance tests; a **launch** blocker prevents commercial launch.

| Decision area | Decisions | Design | Implementation | Testing | Launch |
|---|---|---|---|---|---|
| Payment gateway, instruments, detailed verification | UBD-11, UBD-57 | Payment boundary only | Yes, online payment | Yes, provider tests | Yes |
| Exchange rate source and frequency | UBD-07, UBD-08 | No | Yes, KHR derivation | Yes | Yes |
| Currency rounding | UBD-09 | No | Yes | Yes | Yes |
| Transaction, settlement, and reporting currencies | UBD-10, UBD-59 | No | Yes | Yes | Yes |
| Refund mechanisms | UBD-21 | No | Yes, refund completion | Yes | Yes |
| Delivery pricing | UBD-14 | No | Yes, delivery charge | Yes | Yes |
| Detailed delivery boundaries and providers | UBD-12, UBD-13 | No | Configuration only | Yes | Yes |
| Failed delivery procedures | UBD-19 | No | Rescheduling limits | Yes | Yes |
| Return eligibility periods and conditions | UBD-20 | No | Configuration only | Yes | Yes |
| Tax and invoicing | UBD-22, UBD-23 | No | Yes | Yes | Yes |
| Legal, regulatory, privacy, and retention | UBD-29 | Partly (retention design) | Retention and reduction | Yes | Yes |
| Employee assignments and approval authority | UBD-27, UBD-43, UBD-44, UBD-45, UBD-47 | No (roles are configurable) | No | Business acceptance | Yes |
| External notification channels | UBD-25 | Partly (verification flow) | Guest verification, recovery, external messages | Yes | Yes |
| Business volume | UBD-34 | No (hypothetical workloads used) | No | Performance targets | Yes |
| Production budget | UBD-35 | Infrastructure choices | No | No | Yes |
| Launch date | UBD-36 | No | No | No | Yes |
| Reservation expiry for unpaid online orders | UBD-15 | No | Expiry period | Yes | Yes |
| Order modification and partial fulfillment | UBD-56 | No | Not offered until decided | Yes | Yes |
| Cart retention | UBD-58 | No | Retention period | Yes | Yes |
| Default language behaviour | UBD-54 | Partly | Currency display | Yes | Yes |
| Technical maintenance and support | UBD-48 | Operations design | No | Restoration and alert tests | Yes |
| Closed-account email reuse | Proposed decision (BA-A03) | No | No (address reserved meanwhile) | Yes | Yes |

The **15-minute unpaid online reservation** remains conditional on payment decisions (SEL-08, UBD-15). It applies only to online payments not yet verified and is not applied to accepted cash-on-delivery or pay-at-pickup orders, whose reservations stay until staff resolve the order (FR-INV-019, FR-INV-020).

### 30.6 Classification and Quality Corrections

| Requirement | Problem | Correction in Version 1.1 |
|---|---|---|
| SRS-NOT-003 | "Significant changes" undefined | Refers to the events of FR-NOT-003 |
| SRS-SEC-016 | "Important administrative actions" undefined | Refers to the coverage list of NFR-OBS-009 |
| SRS-RPT-009 | No defined content | Content proposed in FR-ADM-008, for review |
| SRS-ADM-009 | Content unverifiable | Content proposed in FR-ADM-002 |
| SRS-SEC-015 | Inactivity period missing | Proposed in NFR-SEC-011 (TGT-16) |
| SRS-INV-017 | Contradicted SRS-INV-005 | Reworded (finding 03) |
| SRS-ORD-024 | Unobservable wording; failed-delivery case missing | Reworded (finding 09) |
| SRS-ADM-010, SRS-INT-007, SRS-DAT-004 | Quality requirements in functional domains | Kept in place to preserve identifiers; marked with their classification and elaborating NFR |
| NFR-INT-010 | Functional behaviour in a non-functional requirement | Behaviour moved to FR-INV-024; NFR-INT-010 restated as its quality condition |
| SRS-NFR-002, SRS-NFR-024 | Compound | Already split in NFR-001 (NFR-SEC-009 to NFR-SEC-012; NFR-MNT-007 and NFR-REC-008); no change here |
| FR-ACC-013, FR-INV-011, FR-PUP-011, FR-ADM-008 | Referred to a non-existent "Section 21" of FR-001 | Corrected to Section 12.2 |

Remaining inconsistencies, not corrected because they need a decision or wider review: the Should Have recommendations for SRS-NFR-012 and SRS-NFR-027 (Section 24.5); the ambiguous wording of SRS-FUL-020; the Uncollected trigger (BA-A04); collection by another person (BA-A06); BR-CUS-012 placement (UBD-38); 49 proposed priorities in NFR-001 awaiting review; and FR-INV-024, whose proposed Should Have is lower than its Must Have sources because it is an optional control.

---

## 31. Approval and Revision History

### 31.1 Approval

| Role | Name | Decision | Date |
|---|---|---|---|
| Business Owner (STK-01) | Not recorded | Pending | — |
| Project owner (STK-16) | Not recorded | Pending | — |
| Requirements review | Not recorded | Pending | — |

### 31.2 Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Software Requirements Engineering | Draft — Pending Requirements Review | Initial Software Requirements Specification derived from the consolidated Phase 01 baseline (commit `3fa9a5b`). Defines 356 requirements (CAT 22, INV 34, CUS 21, SAL 26, ORD 26, FUL 31, RET 15, PAY 22, CUR 14, SUP 6, ADM 11, SEC 22, NOT 14, RPT 12, LOC 13, NFR 42, MIG 11, DAT 7, INT 7), 25 software invariants, 30 exception cases, and 32 information entities; traces all 180 business requirements and cites 322 of 331 business rules. No requirement is approved. |
| 1.1 | 2026-12-06 | Software Requirements Engineering | Draft — Pending Requirements Review | Task 10 requirements finalization. Added Section 30 (consolidation findings, consolidated discrepancy behaviour, proposed Business Analysis amendments, decision impact). Must Have applied to SRS-SEC-007 and SRS-SEC-008 as an engineering safeguard (business priority unchanged). Reworded SRS-INV-017, SRS-ORD-024, SRS-NOT-003, SRS-SEC-016; clarified SRS-SEC-015, SRS-INV-018, SRS-RPT-009, SRS-ADM-009; classification notes on SRS-ADM-010, SRS-INT-007, SRS-DAT-004. No identifier added, removed, or renumbered; still 356 requirements. Nothing approved. |
