# User Personas — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-004 |
| Document Title | User Personas |
| Version | 1.0 |
| Status | Draft — Pending Research and Review |
| Parent Documents | BA-001 Business Overview, Version 1.1 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md); BA-002 Business Requirements Document, Version 1.0 — [`BUSINESS_REQUIREMENTS.md`](BUSINESS_REQUIREMENTS.md); BA-003 Stakeholder Analysis, Version 1.0 — [`STAKEHOLDERS.md`](STAKEHOLDERS.md) |
| Project Type | Commercial E-commerce Platform |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 |
| Prepared By | Business Analysis |
| Reviewers / Approvers | TBD — not yet established (UBD-30) |
| File Location | `docs/01-business-analysis/USER_PERSONAS.md` |
| Next Planned Document | `docs/01-business-analysis/BUSINESS_RULES.md` (not yet started) |

### 1.1 Labels Used in This Document

Every statement about users in this document carries one of five labels. They are kept apart deliberately.

| Label | Meaning | Example |
|---|---|---|
| **Confirmed** | Business information recorded as confirmed in BA-001. | Customers may check out as guests (DEC-10). |
| **Hypothesized need** | A need a user is expected to have, inferred from confirmed decisions. Not observed. | A guest wants to follow their order without an account. |
| **Behavioral assumption** | A belief about how users behave. Unvalidated. | Customers may abandon checkout if asked to register. |
| **Proposed design implication** | What the need would mean for design, if the need is real. Not a requirement. | Ask a guest only for the details the order needs. |
| **Research question** | Something that must be found out before the above can be relied on. | What would lead a customer to register? |

### 1.2 Reference Identifiers

Identifiers from BA-001, BA-002, and BA-003 are used unchanged. This document adds the following.

| Prefix | Item | Section |
|---|---|---|
| `PER-CUS-`, `PER-ADM-`, `PER-CND-` | Customer, Administration Dashboard, and conditional personas | [8](#8-persona-register) |
| `HYP-` | Behavioral assumption | [14](#14-user-behavior-hypotheses) |
| `JTBD-` | Job to be done | [15](#15-jobs-to-be-done) |
| `PP-` | Pain point hypothesis | [16](#16-user-pain-points) |
| `SCN-C-`, `SCN-S-` | Customer and staff scenarios | [17](#17-user-scenarios) |
| `JRN-` | Journey summary | [18](#18-high-level-user-journey-summaries) |
| `UN-` | User need | [19](#19-user-needs-and-feature-mapping) |
| `RG-` | Proposed requirement gap | [19](#19-user-needs-and-feature-mapping) |
| `RA-` | Research activity; `PQ-` persona research question | [25](#25-user-research-and-validation-plan) |
| `PAC-` | Persona acceptance criterion | [26](#26-persona-acceptance-criteria) |
| `UBD-51` to `UBD-54` | Unresolved decisions raised here, continuing the numbering of BA-002 and BA-003 | [27](#27-unresolved-decisions) |

---

## 2. Table of Contents

1. [Document Information](#1-document-information)
2. [Table of Contents](#2-table-of-contents)
3. [Executive Summary](#3-executive-summary)
4. [Document Purpose](#4-document-purpose)
5. [Research Status and Limitations](#5-research-status-and-limitations)
6. [Persona Development Methodology](#6-persona-development-methodology)
7. [User Classification](#7-user-classification)
8. [Persona Register](#8-persona-register)
9. [Customer Storefront Personas](#9-customer-storefront-personas)
10. [Administration Dashboard Personas](#10-administration-dashboard-personas)
11. [Conditional and Secondary Personas](#11-conditional-and-secondary-personas)
12. [Customer Goals and Motivations](#12-customer-goals-and-motivations)
13. [Staff Goals and Operational Needs](#13-staff-goals-and-operational-needs)
14. [User Behavior Hypotheses](#14-user-behavior-hypotheses)
15. [Jobs to Be Done](#15-jobs-to-be-done)
16. [User Pain Points](#16-user-pain-points)
17. [User Scenarios](#17-user-scenarios)
18. [High-Level User Journey Summaries](#18-high-level-user-journey-summaries)
19. [User Needs and Feature Mapping](#19-user-needs-and-feature-mapping)
20. [Localization Considerations](#20-localization-considerations)
21. [Accessibility and Inclusive Design](#21-accessibility-and-inclusive-design)
22. [Trust, Privacy, and Security Expectations](#22-trust-privacy-and-security-expectations)
23. [Device and Usage Context](#23-device-and-usage-context)
24. [Persona Prioritization](#24-persona-prioritization)
25. [User Research and Validation Plan](#25-user-research-and-validation-plan)
26. [Persona Acceptance Criteria](#26-persona-acceptance-criteria)
27. [Unresolved Decisions](#27-unresolved-decisions)
28. [Requirements Traceability Matrix](#28-requirements-traceability-matrix)
29. [Glossary](#29-glossary)
30. [Document Revision History](#30-document-revision-history)

---

## 3. Executive Summary

This document describes the people expected to use the Customer Storefront and the Administration Dashboard, so that later design work starts from users' goals and not from features.

**Every persona here is preliminary.** No customer interviews, usability studies, or demographic research have been provided, and no staff member has been consulted. The customer personas are hypotheses. The staff personas are proposals derived from the stakeholder roles. None is validated, and none contains a name, age, occupation, quotation, or statistic, because none is known.

**Eleven personas are identified.**

| Group | Personas | Basis |
|---|---|---|
| Customer Storefront | 3 behavioral archetypes: Quick Purchase, Returning, and Product Research and Comparison | Hypotheses about one stakeholder, the Customer (STK-09) |
| Administration Dashboard | 6 role-based personas: Business Owner, Platform Administrator, Inventory Manager, Order Manager, Accountant, Customer Support Representative | Stakeholder roles STK-01 to STK-06 |
| Conditional | 2: Store and Pickup Staff, and Delivery Personnel | STK-10 and STK-07; whether they use the platform at all is undecided |

Guest and registered checkout, home delivery and pickup, Khmer and English, and USD and KHR are treated as **modes and preferences that cut across the customer personas**, not as separate personas. The same person may be a guest today and registered tomorrow.

**The points that matter most for design:**

1. **Roles are not people.** One employee may hold several staff personas. A single Administration Dashboard is expected to serve them through approved responsibilities; no persona implies its own application.
2. **Two personas may need no interface at all.** Nothing is assumed about a delivery application or about dashboard access for store staff (UBD-12, UBD-47).
3. **Eight possible requirement gaps were found**, including the absence of any accessibility requirement in BA-002. They are recorded for investigation in [Section 19.2](#192-proposed-requirement-gaps). BA-002 has not been changed.
4. **Research is the next real step.** Eighteen behavioral assumptions are listed with the research that would test each one. Until some of it is done, design proceeds on assumptions.

This document does not authorize implementation, and it contains no interface design.

---

## 4. Document Purpose

This document gives designers, analysts, and the business a shared, honest picture of who the platform is for.

| This document does | This document does not |
|---|---|
| Describe users by goal, task, and need | Describe real individuals or demographics |
| State what is confirmed, assumed, and unknown | Report research findings; there are none |
| Map user needs to existing business requirements | Create new confirmed requirements |
| Record possible gaps for investigation | Change BA-001, BA-002, or BA-003 |
| Summarize journeys at a high level | Define full user journeys, navigation, screens, or wireframes |
| Plan the research needed to validate the personas | Define system roles or permissions |

It supports later work on product vision, user experience design, user journeys, information architecture, functional requirements, use cases, navigation, accessibility requirements, interface design, usability testing, and business acceptance testing.

**How to use it.** Use a persona to ask "who is this for, and what are they trying to do?" Do not use it as evidence that customers behave in a particular way. Where a design decision rests on a behavioral assumption, check the assumption's status in [Section 14](#14-user-behavior-hypotheses) first.

---

## 5. Research Status and Limitations

| Kind of evidence | Status |
|---|---|
| Customer interviews | None held |
| Usability studies | None held |
| Demographic or market research | None provided |
| Analysis of existing sales, enquiries, or customer records | None; it is not known whether such records exist (BA-002 DISC-09, DISC-16) |
| Staff interviews or observation of work | None held |
| Confirmed business decisions | Available: DEC-01 to DEC-25 in BA-001 |
| Proposed stakeholder responsibilities | Available: BA-003, not approved |

**What follows from this**

- All personas are **hypothesis-based**. Their research status is Hypothesis for customers and Proposed for staff. None is Validated.
- Customer personas describe **behaviors the confirmed decisions make possible**, such as buying as a guest. They do not describe who the customers are, how many behave in each way, or why.
- Staff personas describe **what a role would need in order to carry out the responsibilities proposed in BA-003**. They do not describe how any staff member works today, which is unknown.
- Nothing here should be quoted as a finding. Statements about usage context, devices, motivations, and pain points are assumptions to be tested.
- The personas may be wrong in ways that matter. A persona may not exist, two may be one, or an important one may be missing. [Section 25](#25-user-research-and-validation-plan) sets out how to find out.

---

## 6. Persona Development Methodology

### 6.1 Sources

| Source | Used for |
|---|---|
| BA-001 confirmed decisions (DEC-01 to DEC-25) and capabilities | What users are able to do: the modes, methods, and languages available |
| BA-002 business requirements and acceptance criteria | What each persona needs the platform to provide; success criteria |
| BA-003 stakeholder profiles, RACI, and separation of duties | Staff tasks, boundaries, and dependencies |
| Unresolved decisions (UBD) | Where a persona cannot yet be defined |

### 6.2 Method

```mermaid
flowchart LR
    A[Confirmed decisions<br/>and stakeholder roles] --> B[Identify who interacts<br/>with the platform]
    B --> C[Group by goal and behavior<br/>not by demographics]
    C --> D[Draft hypothesis-based<br/>personas]
    D --> E[Map needs to existing<br/>business requirements]
    E --> F[List assumptions and<br/>research questions]
    F --> G[Validate through research]
    G -.->|Revise, merge, split, or drop| D
```

Only the first six steps have been carried out. The seventh has not begun.

### 6.3 Rules Applied

1. **A persona is created only for meaningful interaction.** A stakeholder gets a persona only if they are expected to use the platform, or if a proposed use needs investigating.
2. **Customers are grouped by goal, not identity.** Checkout mode, fulfillment method, payment method, language, and currency are attributes that vary within a persona.
3. **Staff personas follow business roles.** They carry the boundaries proposed in BA-003, including what a role should not be able to approve.
4. **No fictional detail.** Personas have descriptive titles. They have no names, ages, incomes, occupations, quotations, or photographs.
5. **Every need is traced.** Each need is linked to an existing business requirement, or recorded as a possible gap.
6. **Nothing is validated without evidence.**

---

## 7. User Classification

### 7.1 Terms

| Term | Meaning in this document |
|---|---|
| **Primary persona** | A persona the design must satisfy fully. If its needs are not met, the product fails for a main purpose. |
| **Secondary persona** | A persona whose needs are largely met by designing for a primary persona, plus a small number of needs of its own. |
| **Conditional persona** | A persona whose interaction with the platform is not confirmed. It exists so that the question is investigated, not to justify an interface. |
| **Customer segment or interaction mode** | A way of using the storefront that any customer persona may adopt. Not a persona. |
| **Business role** | A set of business responsibilities (BA-003). One employee may hold several. A staff persona describes a role's needs as a user. |
| **External stakeholder** | A party that affects the platform or is affected by it without using it. No persona. |

### 7.2 Stakeholders and Their Classification

| Stakeholder | Classification here | Persona | Reason |
|---|---|---|---|
| STK-01 Business Owner | Business role; direct user | PER-ADM-001 | Uses the dashboard for oversight and approvals. |
| STK-02 Administrator | Business role; direct user | PER-ADM-002 | Uses the dashboard daily. |
| STK-03 Inventory Manager | Business role; direct user | PER-ADM-003 | Uses the dashboard daily. |
| STK-04 Order Manager | Business role; direct user | PER-ADM-004 | Uses the dashboard daily. |
| STK-05 Accountant | Business role; direct user | PER-ADM-005 | Uses the dashboard for payments, refunds, and reports. |
| STK-06 Customer Support Representative | Business role; direct user | PER-ADM-006 | Uses the dashboard to look up customers and orders. |
| STK-07 Delivery Personnel | Business role; interaction not decided | PER-CND-002 | A proposed interaction needs investigating (UBD-12). |
| STK-08 Supplier | External stakeholder | None | No access is planned; no supplier portal is proposed. |
| STK-09 Customer | Direct user | PER-CUS-001, PER-CUS-002, PER-CUS-003 | The only user of the storefront. Three behavioral archetypes. |
| STK-10 Store Staff | Business role; interaction not decided | PER-CND-001 | A proposed interaction needs investigating (UBD-01, UBD-47). |
| STK-11 Payment Gateway Provider | External stakeholder | None | Its service is used by the platform; it does not use the platform. |
| STK-12 Third-Party Delivery Provider | External stakeholder | None | Whether one is used is undecided. No interface is assumed. Its staff, if they interact at all, are covered by PER-CND-002. |
| STK-13 Software Development Team | Technical stakeholder | None | Builds the platform; not a user of the commercial product. |
| STK-14 Platform Operations and Maintenance | Technical stakeholder | None in this document | See Section 11.3. |
| STK-15 Legal and Regulatory Authorities | External stakeholder | None | No interaction. |
| STK-16 Project Owner | Business stakeholder | None | No use of the platform is assumed (UBD-30). If the same party as STK-01, covered by PER-ADM-001. |

### 7.3 Interaction Modes That Cut Across Customer Personas

These are **Confirmed** options. Any customer persona may use any of them, and may use different ones on different occasions.

| Dimension | Options | Source | Not a persona because |
|---|---|---|---|
| Checkout | Guest; registered | DEC-10 | The same person may use either. |
| Fulfillment | Home delivery; in-store pickup | DEC-11 | A preference that may change with each order. |
| Payment | Online; cash on delivery (delivery); pay at pickup (pickup) | DEC-12, DEC-13 | Depends on the fulfillment chosen. |
| Language | Khmer; English | DEC-06 | A preference, not an identity. One person may use both. |
| Currency viewed | USD; KHR | DEC-07 to DEC-09 | A way of reading a price. |

```mermaid
flowchart TB
    CUS([Customer · STK-09])
    CUS --> P1[PER-CUS-001<br/>Quick Purchase]
    CUS --> P2[PER-CUS-002<br/>Returning]
    CUS --> P3[PER-CUS-003<br/>Research and Comparison]
    P1 --> M
    P2 --> M
    P3 --> M
    subgraph M[Modes any persona may use]
        direction LR
        A[Guest or registered]
        B[Delivery or pickup]
        C[Online, cash on delivery,<br/>or pay at pickup]
        D[Khmer or English]
        E[USD or KHR]
    end
```

The three archetypes are not exclusive. One customer may research a product on one visit and make a quick purchase on the next.

---

## 8. Persona Register

| Persona ID | Persona Title | Type | Related Stakeholder | Application | Research Status | Priority |
|---|---|---|---|---|---|---|
| PER-CUS-001 | Quick Purchase Customer | Customer | STK-09 Customer | Customer Storefront | Hypothesis | Primary |
| PER-CUS-002 | Returning Customer | Customer | STK-09 Customer | Customer Storefront | Hypothesis | Secondary |
| PER-CUS-003 | Product Research and Comparison Customer | Customer | STK-09 Customer | Customer Storefront | Hypothesis | Primary |
| PER-ADM-001 | Business Owner | Staff | STK-01 Business Owner | Administration Dashboard | Proposed | Primary |
| PER-ADM-002 | Platform Administrator | Staff | STK-02 Administrator | Administration Dashboard | Proposed | Primary |
| PER-ADM-003 | Inventory Manager | Staff | STK-03 Inventory Manager | Administration Dashboard | Proposed | Primary |
| PER-ADM-004 | Order Manager | Staff | STK-04 Order Manager | Administration Dashboard | Proposed | Primary |
| PER-ADM-005 | Accountant | Staff | STK-05 Accountant | Administration Dashboard | Proposed | Primary |
| PER-ADM-006 | Customer Support Representative | Staff | STK-06 Customer Support Representative | Administration Dashboard | Proposed | Secondary |
| PER-CND-001 | Store and Pickup Staff | Conditional | STK-10 Store Staff | Not decided; no interface assumed | Proposed | Conditional |
| PER-CND-002 | Delivery Personnel | Conditional | STK-07 Delivery Personnel | Not decided; no interface assumed | Proposed | Conditional |

---

## 9. Customer Storefront Personas

All three are **hypotheses** about the Customer (STK-09). Each field marked "to validate" or "proposed" is an assumption.

### 9.1 PER-CUS-001 — Quick Purchase Customer

| Field | Detail |
|---|---|
| Persona ID | PER-CUS-001 |
| Persona Title | Quick Purchase Customer |
| Persona Type | Customer |
| Related Stakeholder | STK-09 Customer |
| Research Status | Hypothesis. A behavioral archetype derived from the confirmed business decisions. No customer research supports it. |
| Priority | Primary |
| Primary Goal | To order a product they already want, or find quickly, with the least effort. |
| Secondary Goals | To know the full cost before committing. To choose delivery or pickup. To be able to check the order afterwards. |
| Motivations | Hypothesized: convenience; avoiding a wasted trip; securing an item before visiting the store. |
| Tasks | Find the product by search or category. Check price and availability. Add to cart. Check out as a guest. Choose fulfillment and payment. Receive confirmation. Look up the order later. |
| Pain Points | To validate: being made to register; charges that appear only at the end; long forms; not knowing whether the order went through; being unable to find the order again without an account. |
| Information Needs | Price in USD and KHR; availability; delivery charge and area; pickup location and hours; payment options; the total; an order reference. |
| Usage Context | Proposed: short sessions that may be interrupted, possibly on a phone. Not validated. |
| Language Needs | Khmer or English throughout checkout and in messages. Switching language should not lose the cart. |
| Accessibility Needs | Few fields, clear labels, touch-friendly controls, error messages that say what to correct. |
| Trust Expectations | Only necessary details are asked for. Payment is confirmed. The order can be seen only by the person who placed it. |
| Related Requirements | BR-CUS-002, BR-SAL-003, BR-SAL-007, BR-SAL-008, BR-SAL-009, BR-SAL-010, BR-CUS-008, BR-CAT-009, BR-NOT-001, BR-CUS-005 |
| Success Criteria | Completes an order without registering. Sees a total before confirming that matches the confirmed order. Receives a confirmation. Can look up the order afterwards. |
| Open Questions | How many customers would buy as guests. Which details they are willing to give. Whether they expect to pay in cash. Which device they use. |
| Dependencies | UBD-11, UBD-13, UBD-14, UBD-16, UBD-25 |

### 9.2 PER-CUS-002 — Returning Customer

| Field | Detail |
|---|---|
| Persona ID | PER-CUS-002 |
| Persona Title | Returning Customer |
| Persona Type | Customer |
| Related Stakeholder | STK-09 Customer |
| Research Status | Hypothesis. A behavioral archetype derived from the confirmed business decisions. No customer research supports it. |
| Priority | Secondary |
| Primary Goal | To buy again without re-entering details, and to keep track of their orders. |
| Secondary Goals | To reuse saved addresses. To review past orders. To keep their details current. To save products for later, where supported. |
| Motivations | Hypothesized: familiarity with the business; saved effort on repeat purchases; a record of what was bought. |
| Tasks | Register. Sign in. Check out with saved details. Manage addresses and profile. View order history. Track an order. Receive order messages. |
| Pain Points | To validate: forgotten sign-in details; out-of-date saved addresses; not seeing an earlier guest order in the account; too many messages, or too few. |
| Information Needs | Past orders and their state; saved addresses; current order progress; what the business holds about them. |
| Usage Context | Proposed: repeated visits over time, possibly on more than one device. Not validated. |
| Language Needs | The chosen language should be remembered and used for messages. |
| Accessibility Needs | Simple sign-in and account recovery; readable order history. |
| Trust Expectations | Personal details and order history are private. The account is protected. They control their own details. |
| Related Requirements | BR-CUS-001, BR-CUS-004, BR-CUS-006, BR-CUS-010, BR-SAL-004, BR-ORD-004, BR-CUS-007, BR-NOT-003, BR-CUS-011 |
| Success Criteria | Signs in and completes an order using saved details. Finds a past order. Changes an address or contact detail. |
| Open Questions | What would lead a customer to register. How often customers buy again. Whether order history and saved addresses matter to them. |
| Dependencies | UBD-25, UBD-29, UBD-38 |

### 9.3 PER-CUS-003 — Product Research and Comparison Customer

| Field | Detail |
|---|---|
| Persona ID | PER-CUS-003 |
| Persona Title | Product Research and Comparison Customer |
| Persona Type | Customer |
| Related Stakeholder | STK-09 Customer |
| Research Status | Hypothesis. A behavioral archetype derived from the confirmed business decisions. No customer research supports it. |
| Priority | Primary |
| Primary Goal | To be confident that a product is the right one before buying it. |
| Secondary Goals | To compare variants. To understand the true price. To know whether it is available. To see what others thought, where supported. |
| Motivations | Hypothesized: avoiding a wrong purchase and the trouble of returning it; getting value for money. |
| Tasks | Browse categories. Search and filter. Read descriptions. View images. Compare variants. Check availability. Check price in both currencies. |
| Pain Points | To validate: missing or thin product information; too few images; unclear variant differences; content in only one language; uncertainty about the final price. |
| Information Needs | Product descriptions; images; variant differences; availability; price in USD and KHR; return policy; ratings and reviews where supported. |
| Usage Context | Proposed: longer sessions, possibly over several visits before buying. Not validated. |
| Language Needs | Complete product information in the chosen language. Search that works in Khmer and in English. |
| Accessibility Needs | Readable text; images with text alternatives; filters usable by touch and by keyboard. |
| Trust Expectations | Product information is accurate. Availability shown is real. The price shown is the price charged. |
| Related Requirements | BR-CAT-001, BR-CAT-002, BR-CAT-003, BR-CAT-005, BR-CAT-006, BR-CAT-008, BR-CAT-009, BR-CUR-005, BR-CUS-012 |
| Success Criteria | Finds a product, understands how its variants differ, and knows its price and availability without contacting the business. |
| Open Questions | What information customers need for the business's product categories. Whether they compare online and then buy in the store. How much reviews matter. |
| Dependencies | UBD-31, UBD-38, UBD-41, UBD-50 |

### 9.4 Additional Customer Personas Considered

| Candidate | Outcome | Reason |
|---|---|---|
| Guest customer; registered customer | Not created | Interaction modes (Section 7.3). |
| Delivery customer; pickup customer | Not created | Fulfillment preferences (Section 7.3). Their needs appear in scenarios and journeys. |
| Khmer-speaking customer; English-speaking customer | Not created | Language is evaluated across all personas (Section 20). |
| Customer buying for a business or in bulk | Not created | Nothing in the confirmed context indicates business customers. To be asked in research (PQ-04). |
| Customer buying a gift for delivery to someone else | Not created | Would differ in address and notification needs, but no evidence supports it. To be asked in research (PQ-04). |
| Customer who looks online and buys in the store | Not created as a persona | In-store sales are outside the platform (DEC-14). Recorded as a behavioral assumption (HYP-09), because it affects what the catalog must show. |

---

## 10. Administration Dashboard Personas

All six are **proposed**, derived from the stakeholder roles and the responsibilities proposed in BA-003. Those responsibilities are not approved. One employee may hold several of these personas (BA-003 Section 16.4).

The boundaries below come from BA-003 Section 16.2 and must be preserved in design. They are business boundaries, not a permission matrix.

| Persona | Boundary to preserve |
|---|---|
| PER-ADM-001 Business Owner | Reviews and approves. Should not be the only person able to see the audit record. |
| PER-ADM-002 Platform Administrator | Does not approve access, refunds, or stock adjustments, and does not set prices on own authority. Does not review the audit record of own actions. |
| PER-ADM-003 Inventory Manager | Changes stock. Does not approve own adjustments without review. |
| PER-ADM-004 Order Manager | Progresses and cancels orders. Does not approve refunds. |
| PER-ADM-005 Accountant | Records, refunds, and reconciles money. Does not approve refunds, and does not collect cash. |
| PER-ADM-006 Customer Support Representative | Receives requests. Does not approve refunds or returns outside the published policy. |

### 10.1 PER-ADM-001 — Business Owner

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-001 |
| Persona Title | Business Owner |
| Persona Type | Staff |
| Related Stakeholder | STK-01 Business Owner |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Primary |
| Primary Goal | To know how the online business is performing, and to be confident that stock, money, and staff actions are under control. |
| Secondary Goals | To approve sensitive operations without becoming a bottleneck. To see problems before customers report them. To make commercial decisions on reliable information. |
| Motivations | Commercial viability; protecting the existing business; accountability. |
| Tasks | Review sales, orders, payments, and stock. Review exceptions. Approve refunds and privileged access, where not delegated. Review stock adjustments. Review audit records. |
| Pain Points | To validate: information scattered or late; approvals that interrupt running the store; not knowing who changed something. |
| Information Needs | Sales and financial position; stock position; orders needing attention; refunds and adjustments awaiting review; audit records. |
| Usage Context | Proposed: brief, frequent checks between other duties, and occasional longer reviews. Possibly away from a desk. Not validated. |
| Language Needs | Depends on the Administration Dashboard language (UBD-24). |
| Accessibility Needs | Summaries that can be understood at a glance; status not shown by color alone. |
| Trust Expectations | Figures are correct. The audit record cannot be altered. Staff can do only what was approved. |
| Related Requirements | BR-RPT-001, BR-RPT-008, BR-ADM-010, BR-SEC-002, BR-SEC-006, BR-RET-003, BR-INV-014, BR-MIG-009 |
| Success Criteria | Sees the current state of the online business in one view. Approves or rejects a refund with its reason recorded. Finds who made a given change, and when. |
| Open Questions | Whether the Business Owner also holds other roles. Which approvals are delegated. How often and where the Owner would review the business. |
| Dependencies | UBD-27, UBD-30, UBD-43, UBD-44, UBD-45 |

### 10.2 PER-ADM-002 — Platform Administrator

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-002 |
| Persona Title | Platform Administrator |
| Persona Type | Staff |
| Related Stakeholder | STK-02 Administrator |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Primary |
| Primary Goal | To keep the catalog, settings, and staff accounts correct and up to date. |
| Secondary Goals | To publish products with complete information in both languages. To add and remove staff access as approved. To work efficiently through repetitive catalog tasks. |
| Motivations | An orderly platform that staff can rely on. |
| Tasks | Create and update products, categories, and variants. Add images. Publish and unpublish. Coordinate Khmer and English content. Create and remove staff accounts. Maintain business settings. |
| Pain Points | To validate: entering many products one at a time; incomplete content in one language; being asked to make changes that belong to another role. |
| Information Needs | Which products are incomplete or unpublished; approved access decisions; the history of changes to products, prices, and settings. |
| Usage Context | Proposed: sustained work at a computer, with repetitive data entry. Not validated. |
| Language Needs | Must handle content in Khmer and English, whatever language the dashboard itself uses (UBD-24). |
| Accessibility Needs | Efficient keyboard use for repetitive entry; clear validation of incomplete products. |
| Trust Expectations | Own actions are recorded fairly. Access granted matches what was approved. |
| Related Requirements | BR-ADM-002, BR-CAT-001, BR-CAT-007, BR-CAT-008, BR-ADM-008, BR-ADM-009, BR-SEC-001, BR-LOC-004 |
| Success Criteria | Adds a product and sees it on the storefront once published. Cannot publish a product that lacks the agreed minimum information. Removes a staff member's access at once. |
| Open Questions | Who writes and translates content. How many products there are. Whether the Administrator is also the Business Owner. |
| Dependencies | UBD-24, UBD-27, UBD-31, UBD-41, UBD-50 |

### 10.3 PER-ADM-003 — Inventory Manager

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-003 |
| Persona Title | Inventory Manager |
| Persona Type | Staff |
| Related Stakeholder | STK-03 Inventory Manager |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Primary |
| Primary Goal | To keep recorded stock equal to the stock actually held for online sale. |
| Secondary Goals | To explain every change in stock. To know what is running low. To keep store sales and online stock in step. |
| Motivations | Avoiding overselling; avoiding unexplained loss. |
| Tasks | Receive and verify goods. Record adjustments with reasons. Set aside damaged and returned goods. See held, reserved, and available stock. Watch low stock. Reflect store sales by the approved method. Count and reconcile. |
| Pain Points | To validate: store sales that are not reflected online; adjustments made without a reason; duplicated or missing identifiers; counting that disrupts trading. |
| Information Needs | Stock held, reserved, and available per SKU; movement history; low-stock list; differences found at count. |
| Usage Context | Proposed: partly at a desk and partly where stock is kept. Entry while handling goods. Not validated. |
| Language Needs | Depends on the Administration Dashboard language (UBD-24). |
| Accessibility Needs | Entry that works with hands occupied or on a small screen; clear confirmation of what was recorded. |
| Trust Expectations | Recorded stock can be relied on. Every change shows who made it. |
| Related Requirements | BR-INV-002, BR-INV-003, BR-INV-006, BR-INV-007, BR-INV-008, BR-INV-009, BR-INV-010, BR-INV-011, BR-INV-012, BR-INV-014, BR-SUP-002 |
| Success Criteria | Receives goods and sees stock increase with a movement record. Adjusts stock with a reason. Completes a count and corrects the differences through recorded adjustments. |
| Open Questions | How stock is recorded and counted today. Whether items carry identifiers. Where the work is done and on what device. |
| Dependencies | UBD-01, UBD-05, UBD-06, UBD-45, UBD-47 |

### 10.4 PER-ADM-004 — Order Manager

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-004 |
| Persona Title | Order Manager |
| Persona Type | Staff |
| Related Stakeholder | STK-04 Order Manager |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Primary |
| Primary Goal | To take every order from confirmation to delivery or collection without it being lost or held up. |
| Secondary Goals | To see at once which orders need action. To know each order's payment state. To resolve exceptions by an agreed procedure. |
| Motivations | Reliable fulfillment; fewer customer complaints. |
| Tasks | Review incoming orders. Arrange picking and packing. Assign deliveries. Mark pickup orders ready. Cancel under the policy. Resolve failed deliveries and uncollected orders. Complete orders. |
| Pain Points | To validate: not knowing what each order is waiting for; stock shortfalls found at picking; unreachable customers; unpaid orders that are never collected. |
| Information Needs | Orders by stage; payment and fulfillment state of each; orders needing attention; delivery progress; uncollected orders. |
| Usage Context | Proposed: repetitive processing through the day, with peaks during busy periods. Not validated. |
| Language Needs | Depends on the Administration Dashboard language (UBD-24). Customer details may be in Khmer or English. |
| Accessibility Needs | Lists that can be scanned quickly; states distinguished by more than color. |
| Trust Expectations | Order and payment states are accurate. Actions taken on an order are recorded. |
| Related Requirements | BR-ORD-003, BR-ORD-004, BR-ORD-005, BR-ORD-010, BR-FUL-003, BR-FUL-005, BR-FUL-008, BR-FUL-012, BR-FUL-013, BR-ADM-004, BR-ADM-006 |
| Success Criteria | Lists orders awaiting action and moves each to its next stage. Sees whether an order is paid before releasing it. Records the outcome of a failed delivery. |
| Open Questions | Who picks and packs. Whether the business delivers today. How many orders are expected. |
| Dependencies | UBD-12, UBD-17, UBD-18, UBD-19, UBD-40 |

### 10.5 PER-ADM-005 — Accountant

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-005 |
| Persona Title | Accountant |
| Persona Type | Staff |
| Related Stakeholder | STK-05 Accountant |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Primary |
| Primary Goal | To confirm that money received and refunded agrees with orders, in the right currency. |
| Secondary Goals | To find discrepancies early. To process approved refunds. To keep the exchange rate current under the policy. To produce financial reports without rebuilding figures. |
| Motivations | Accurate books; early detection of error or loss. |
| Tasks | Check online payments against orders. Compare cash collected on delivery and at pickup with cash handed over. Process approved refunds. Maintain the exchange rate. Produce financial reports. Trace a transaction. |
| Pain Points | To validate: three payment routes in two currencies; payments that cannot be matched to an order; cash handed over late or short; figures that must be rebuilt by hand. |
| Information Needs | Payments by method and currency; refunds with reasons and approver; unmatched items; the exchange rate history; the rate applied to each transaction. |
| Usage Context | Proposed: periodic, concentrated work at a computer. May not be on site every day (UBD-46). Not validated. |
| Language Needs | Depends on the Administration Dashboard language (UBD-24). Every amount must show its currency. |
| Accessibility Needs | Readable tables of figures; data that can be taken out for further work. |
| Trust Expectations | Every payment and refund has an order, a currency, and an origin. Records cannot be changed without trace. |
| Related Requirements | BR-PAY-004, BR-PAY-005, BR-PAY-008, BR-PAY-010, BR-PAY-011, BR-PAY-012, BR-CUR-003, BR-CUR-006, BR-RPT-003, BR-RPT-009, BR-RET-004 |
| Success Criteria | Reconciles a period and sees the items that do not match. Processes a refund only after it is approved. Shows the rate that applied to a past order. |
| Open Questions | Whether the Accountant is an employee or an outside adviser. How often reconciliation is done. In which currency the business keeps its accounts. |
| Dependencies | UBD-07, UBD-08, UBD-09, UBD-10, UBD-11, UBD-22, UBD-44, UBD-46 |

### 10.6 PER-ADM-006 — Customer Support Representative

| Field | Detail |
|---|---|
| Persona ID | PER-ADM-006 |
| Persona Title | Customer Support Representative |
| Persona Type | Staff |
| Related Stakeholder | STK-06 Customer Support Representative |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. |
| Priority | Secondary |
| Primary Goal | To answer a customer's question about an order quickly and correctly. |
| Secondary Goals | To record requests and their outcome. To pass a matter to the right role. To apply the published policies consistently. |
| Motivations | Satisfied customers; fewer repeated enquiries. |
| Tasks | Find a customer or order, including a guest's. Explain order, payment, and delivery or pickup state. Take cancellation, return, and refund requests. Record complaints. Escalate. Tell the customer the outcome. |
| Pain Points | To validate: not finding a guest's order; being unable to see why an order is delayed; having no clear policy to apply; being pressed to promise a refund the role cannot approve. |
| Information Needs | Order, payment, and fulfillment state; customer contact details; the published policies; the state of a request already raised. |
| Usage Context | Proposed: frequent interruptions, often while in contact with the customer. Not validated. |
| Language Needs | Must serve customers in Khmer and English. Dashboard language depends on UBD-24. |
| Accessibility Needs | Fast lookup with few steps; information readable at a glance. |
| Trust Expectations | Sees only the customer information the task needs. Does not disclose an order to the wrong person. |
| Related Requirements | BR-CUS-009, BR-ADM-007, BR-CUS-008, BR-SEC-010, BR-RET-001, BR-RET-002, BR-ORD-005, BR-NOT-006 |
| Success Criteria | Finds an order from the details a customer gives. Records an enquiry and its outcome. Passes a refund request for approval and sees its result. |
| Open Questions | How customers contact the business today. What they ask most. Whether the role is combined with another. |
| Dependencies | UBD-16, UBD-20, UBD-21, UBD-26, UBD-40 |

---

## 11. Conditional and Secondary Personas

### 11.1 PER-CND-001 — Store and Pickup Staff

**Conditional.** Whether this persona needs any access to the Administration Dashboard depends on the approach to store stock (UBD-01) and on what Store Staff are made responsible for (UBD-47). The activities below are potential. This persona does not add an application or a dashboard to the scope.

| Field | Detail |
|---|---|
| Persona ID | PER-CND-001 |
| Persona Title | Store and Pickup Staff |
| Persona Type | Conditional |
| Related Stakeholder | STK-10 Store Staff |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. The stakeholder itself is Proposed in BA-003. |
| Priority | Conditional |
| Primary Goal | To hand a pickup order to the right customer quickly, without neglecting customers in the store. |
| Secondary Goals | To record payment taken at pickup. To play their part in keeping store and online stock in step, with little extra work. |
| Motivations | Serving customers well; not being blamed for stock or cash differences. |
| Tasks | Potential: prepare or receive pickup orders; verify the person collecting; record payment at pickup; confirm collection; report uncollected orders and other exceptions; take part in counts; reflect store sales by the approved method. |
| Pain Points | To validate: pickup work interrupting store service; not finding the order; uncertainty over who may collect; selling an item that is reserved for an online order. |
| Information Needs | Which orders are ready, for whom, whether paid, the amount due, and how to verify the collector. |
| Usage Context | Proposed: at the store counter, standing, during busy periods, possibly on a shared device. Not validated. |
| Language Needs | Depends on UBD-24. Speaks with customers in Khmer or English. |
| Accessibility Needs | Very few steps; large touch targets; usable without training in the dashboard as a whole. |
| Trust Expectations | A clear record that the order was handed over and paid, protecting both staff and customer. |
| Related Requirements | BR-FUL-008, BR-FUL-010, BR-FUL-011, BR-FUL-013, BR-PAY-003, BR-PAY-012, BR-INV-012, BR-INV-014 |
| Success Criteria | Identifies a ready order, verifies the collector, records payment where due, and confirms collection. |
| Open Questions | Whether Store Staff use the Administration Dashboard at all. Who directs them. Whether they are the same people as other roles. |
| Dependencies | UBD-01, UBD-17, UBD-18, UBD-32, UBD-33, UBD-47 |

**How the persona changes with the open decisions**

| If the business decides | Then this persona |
|---|---|
| Pickup handover is recorded by Store Staff themselves | Needs a very small set of pickup tasks, usable at the counter. |
| Pickup handover is recorded by the Order Manager's staff | May need no interaction with the platform for pickup. |
| Store sales are reflected by manual adjustment (BA-002 Section 26.2, option A) | May need to record or report store sales, or the Inventory Manager does it for them. |
| Online stock is kept separate (option B) | Needs to know what is set aside, but may need no interaction. |
| Store sales are integrated later (option C) | Needs no interaction for stock. |

### 11.2 PER-CND-002 — Delivery Personnel

**Conditional.** No dedicated delivery application, mobile application, or user account is assumed. Delivery may be carried out by the business's own staff, by a delivery provider, or both (UBD-12). Delivery confirmation and cash may be recorded by the deliverer or by staff on their behalf.

| Field | Detail |
|---|---|
| Persona ID | PER-CND-002 |
| Persona Title | Delivery Personnel |
| Persona Type | Conditional |
| Related Stakeholder | STK-07 Delivery Personnel |
| Research Status | Proposed. A role-based persona derived from the stakeholder role and the responsibilities proposed in BA-003. Not validated with staff. How delivery is arranged is undecided. |
| Priority | Conditional |
| Primary Goal | To deliver each assigned order and account for it, and for any cash collected, with little effort. |
| Secondary Goals | To have accurate addresses and contact details. To report a failed delivery simply. |
| Motivations | Completing deliveries; not being held responsible for cash differences. |
| Tasks | Potential: receive assignments; collect prepared orders; confirm delivery; collect cash where due; report failed deliveries; hand over collected cash. |
| Pain Points | To validate: wrong or incomplete addresses; unreachable customers; refused orders; unclear cash handover. |
| Information Needs | What to deliver, to whom, where, the contact number, and the amount to collect. |
| Usage Context | Proposed: on the move, outdoors. Not validated. No dedicated application, mobile application, or account is assumed. |
| Language Needs | Not determined. |
| Accessibility Needs | If any interaction is provided, it must work in very few steps on a small screen. Otherwise none. |
| Trust Expectations | A record of what was delivered and of cash handed over, protecting both the deliverer and the business. |
| Related Requirements | BR-FUL-005, BR-FUL-006, BR-FUL-007, BR-FUL-012, BR-PAY-002, BR-PAY-012 |
| Success Criteria | Each delivery ends as confirmed or as a recorded failure. Cash collected equals cash handed over. |
| Open Questions | Whether delivery is by the business's own staff, a provider, or both. Whether the deliverer records anything, or staff record it on their behalf. |
| Dependencies | UBD-12, UBD-13, UBD-19 |

**How the persona changes with the open decisions**

| If the business decides | Then this persona |
|---|---|
| Delivery by the business's own staff, who record their own deliveries | Needs a minimal way to see assignments and confirm delivery. |
| Delivery by own staff, recorded by the Order Manager's staff | Needs no interaction. The Order Manager persona absorbs the tasks. |
| Delivery by a third-party provider | Is outside the business. No interaction; information reaches the Order Manager from the provider by whatever means is agreed. |

### 11.3 Technical Users

Platform Operations and Maintenance (STK-14) and the Software Development Team (STK-13) do not use the commercial product as customers or business staff. **No persona is created for them here, and no technical administration interface is added to the product scope.** No business requirement supports one.

If technical personas are needed, they belong in later technical documentation, once it is decided who maintains the platform (UBD-48). The only business requirement that touches them is post-launch support (BR-MIG-010).

### 11.4 Secondary Personas

Two personas are classed as secondary: PER-CUS-002 Returning Customer and PER-ADM-006 Customer Support Representative. Their profiles are in Sections 9.2 and 10.6. The reasons are given in [Section 24](#24-persona-prioritization).

---

## 12. Customer Goals and Motivations

Goals are **hypothesized**. Motivations are **behavioral assumptions**; none has been observed.

| | PER-CUS-001 Quick Purchase | PER-CUS-002 Returning | PER-CUS-003 Research and Comparison |
|---|---|---|---|
| What they are trying to do | Buy a specific product now | Buy again with less effort | Decide whether and what to buy |
| What success feels like | "It is ordered, and I know what happens next." | "I did not have to start again." | "I am sure this is the right one." |
| What matters most | Speed; certainty that the order exists | Saved details; a record of orders | Information; accuracy |
| What would stop them | Forced registration; surprise charges | Lost access; wrong saved details | Thin or missing information |
| Checkout mode most relevant | Guest | Registered | Either |
| Requirements most relevant | BR-SAL-003, BR-SAL-008, BR-CUS-008 | BR-SAL-004, BR-CUS-004, BR-CUS-006 | BR-CAT-003, BR-CAT-006, BR-CAT-008 |

The phrases in the second row are descriptions of an outcome, written for clarity. They are not quotations from customers.

**Goals shared by all customer personas**, whichever mode they use: to trust the price and availability shown; to see the full cost before committing; to choose how to receive and pay; to know what is happening to the order; and to keep their personal details private.

---

## 13. Staff Goals and Operational Needs

Derived from the responsibilities proposed in BA-003. Not validated with staff.

| Persona | Core operational need | Works mostly with | Depends on | Cannot work well without |
|---|---|---|---|---|
| PER-ADM-001 Business Owner | Oversight and approval | Summaries, exceptions, approvals, audit records | Every other role's records | Reliable figures; a short list of what needs a decision |
| PER-ADM-002 Platform Administrator | Catalog and account upkeep | Products, categories, images, settings, staff accounts | Whoever supplies content (UBD-50); the Business Owner for approvals | A way to see what is incomplete |
| PER-ADM-003 Inventory Manager | Stock accuracy | Stock figures, receipts, adjustments, counts | Store Staff for store sales; Suppliers | One reliable figure per SKU |
| PER-ADM-004 Order Manager | Order flow | Order lists by stage, delivery and pickup status | Stock; payment state; deliverers; Store Staff | Knowing what each order is waiting for |
| PER-ADM-005 Accountant | Financial agreement | Payments, refunds, reconciliation, reports | Payment provider; those who collect cash | Every amount tied to an order and a currency |
| PER-ADM-006 Customer Support Representative | Fast answers | Order and customer lookup, request records | Order Manager; Accountant; published policies | Finding any order, including a guest's |
| PER-CND-001 Store and Pickup Staff | Quick, correct handover | Ready orders; verification; payment at pickup | Order Manager; Inventory Manager | Knowing which order belongs to whom |
| PER-CND-002 Delivery Personnel | Deliver and account | Assignments; confirmation; cash | Order Manager; Accountant | Correct address, contact, and amount due |

**Needs shared by all staff personas:** to see only what their role needs; to be confident that what they record is kept; to know what happens next after they act; and to be able to recover from a mistake through a recorded correction, not a hidden one.

---

## 14. User Behavior Hypotheses

Each row is an **unvalidated behavioral assumption**. The "basis" column shows why it was thought plausible; it is not evidence. The last column shows the research that would test it.

| ID | Assumption | Personas | Basis | If wrong | Tested by |
|---|---|---|---|---|---|
| HYP-01 | Some customers will prefer to buy without creating an account. | PER-CUS-001 | The business approved guest checkout (DEC-10). | Guest checkout is built and little used, or registration is wrongly de-emphasized. | RA-01, RA-03 |
| HYP-02 | Customers will abandon a purchase if charges appear late in checkout. | PER-CUS-001 | BA-002 treats transparent totals as a Must Have (BR-SAL-008). | Effort on early cost display is misplaced. | RA-03 |
| HYP-03 | Customers who buy more than once will value an account. | PER-CUS-002 | Registered checkout is confirmed (DEC-10). | Account features are over-built. | RA-01 |
| HYP-04 | Customers need product information in their own language to decide. | PER-CUS-003 | Storefront languages are confirmed (DEC-06). | Bilingual content effort is misjudged. | RA-01, RA-02 |
| HYP-05 | Some customers think of prices in KHR and others in USD. | All customer personas | Both currencies are confirmed (DEC-07). | Currency display is designed for the wrong default. | RA-01, RA-03 |
| HYP-06 | Many customers will use the storefront on a phone. | All customer personas | BA-001 assumes a responsive web application is sufficient (ASM-05). | Layout priorities are wrong. | RA-01, RA-04 |
| HYP-07 | Customers will want to pay in cash when they are unsure about paying online. | PER-CUS-001 | Cash on delivery and pay at pickup are confirmed (DEC-12, DEC-13). | Payment options are presented in the wrong order of prominence. | RA-01 |
| HYP-08 | Customers will choose pickup when they are near the store or want the goods sooner. | All customer personas | In-store pickup is confirmed (DEC-11). | Pickup is mis-positioned against delivery. | RA-01 |
| HYP-09 | Some customers will look at products online and then buy in the store. | PER-CUS-003 | The store continues to trade outside the platform (DEC-14). | The catalog's role in driving store visits is over- or under-valued. | RA-01 |
| HYP-10 | Guests will want to check their order without an account. | PER-CUS-001 | BA-002 requires secure guest order lookup (BR-CUS-008). | Lookup is built and unused, or its security burden is misjudged. | RA-01, RA-03 |
| HYP-11 | Customers are concerned about giving personal details to an online shop. | All customer personas | Privacy is a Must Have (BR-CUS-005). | Trust messaging is misdirected. | RA-01 |
| HYP-12 | One employee will hold several staff roles. | All staff personas | BA-001 ASM-03; BA-003 Section 16.4. | Role separation is designed for a team that does not exist, or the reverse. | RA-05 |
| HYP-13 | Staff will carry out some tasks away from a desk. | PER-ADM-003, PER-CND-001, PER-CND-002 | Goods receiving, counting, and pickup happen where the goods are. | Tasks are designed for the wrong device and posture. | RA-06, RA-07 |
| HYP-14 | Staff vary in how comfortable they are with software. | All staff personas | No information exists; variation is the safer assumption. | Training and interface simplicity are misjudged. | RA-06 |
| HYP-15 | Store Staff will have little time for pickup tasks during busy periods. | PER-CND-001 | BA-003 SCF-09. | The pickup procedure is designed too heavy or too light. | RA-07 |
| HYP-16 | The Accountant does not work on the business's accounts every day. | PER-ADM-005 | BA-003 UBD-46 leaves this open. | Reconciliation is designed for the wrong rhythm. | RA-08 |
| HYP-17 | The Business Owner will review the business in short, frequent checks. | PER-ADM-001 | The Owner also runs the store. | Oversight is designed for long desk sessions that do not happen. | RA-05 |
| HYP-18 | Staff will prefer to work in Khmer. | All staff personas | None. The dashboard language is undecided (UBD-24). | The dashboard is delivered in a language staff find difficult. | RA-05, RA-06 |

HYP-06 and HYP-18 deserve particular caution. They concern matters on which it is tempting to assume an answer. No data on devices or on staff language has been provided, and none is asserted.

---

## 15. Jobs to Be Done

Jobs are written as: *When [situation], I want to [goal], so that [desired outcome].*

They are **proposed user needs written in the first person for clarity. They are not quotations.** Jobs are given for the primary personas and, more briefly, for the two secondary personas.

| ID | Persona | Job to be done | Requirements |
|---|---|---|---|
| JTBD-01 | PER-CUS-001 | When I find a product I need, I want to purchase it without unnecessary registration, so that I can complete my order quickly. | BR-CUS-002, BR-SAL-003 |
| JTBD-02 | PER-CUS-001 | When I am about to confirm an order, I want to see everything I will pay, in a currency I understand, so that I am not surprised by the amount. | BR-SAL-008, BR-CUR-005 |
| JTBD-03 | PER-CUS-001 | When I have placed an order as a guest, I want to check on it later, so that I know when it will arrive or be ready. | BR-CUS-008, BR-ORD-004 |
| JTBD-04 | PER-CUS-003 | When I am considering a product, I want to see enough information and images in my language, so that I can decide without visiting the store. | BR-CAT-008, BR-CAT-006 |
| JTBD-05 | PER-CUS-003 | When a product comes in several versions, I want to see how they differ in price and availability, so that I choose the right one. | BR-CAT-003, BR-CAT-005 |
| JTBD-06 | PER-CUS-003 | When I am looking across many products, I want to narrow them down, so that I am not overwhelmed. | BR-CAT-009, BR-CAT-002 |
| JTBD-07 | PER-CUS-002 | When I buy from the business again, I want to use the details I saved before, so that I do not have to enter them again. | BR-SAL-004, BR-CUS-006 |
| JTBD-08 | PER-CUS-002 | When I want to recall what I bought, I want to see my past orders, so that I can check, reorder, or raise a problem. | BR-CUS-004 |
| JTBD-09 | PER-ADM-001 | When I check on the business, I want to see sales, orders, stock, and problems in one place, so that I can act before customers are affected. | BR-RPT-008, BR-ADM-010 |
| JTBD-10 | PER-ADM-001 | When a refund or a privileged access is requested, I want to approve or refuse it with the facts in front of me, so that money and access stay under control. | BR-RET-003, BR-SEC-005 |
| JTBD-11 | PER-ADM-001 | When something looks wrong, I want to see who changed what, and when, so that I can hold the right person to account. | BR-SEC-006, BR-SEC-007 |
| JTBD-12 | PER-ADM-002 | When a product is ready to sell, I want to publish it with complete information in both languages, so that customers see it correctly. | BR-CAT-007, BR-CAT-008 |
| JTBD-13 | PER-ADM-002 | When a member of staff joins, changes role, or leaves, I want to give or remove exactly the approved access, so that nobody can do more than they should. | BR-ADM-008, BR-SEC-001 |
| JTBD-14 | PER-ADM-002 | When I maintain many products, I want to make routine changes efficiently, so that the catalog stays current. | BR-ADM-002, BR-CAT-001 |
| JTBD-15 | PER-ADM-003 | When I receive new products, I want to record their quantities accurately, so that online stock reflects the products available for sale. | BR-INV-007, BR-SUP-002 |
| JTBD-16 | PER-ADM-003 | When recorded stock differs from what is on the shelf, I want to correct it with a reason, so that the difference is explained and not hidden. | BR-INV-008, BR-INV-006 |
| JTBD-17 | PER-ADM-003 | When the store has sold items that are also offered online, I want to bring online stock into line by the approved method, so that the platform does not sell what is gone. | BR-INV-014, BR-INV-012 |
| JTBD-18 | PER-ADM-004 | When new orders arrive, I want to see which need action and what each is waiting for, so that none is forgotten. | BR-ORD-003, BR-ORD-010 |
| JTBD-19 | PER-ADM-004 | When an order is ready to leave, I want to know whether it is paid and who will deliver it, so that it is released correctly. | BR-ORD-004, BR-FUL-005 |
| JTBD-20 | PER-ADM-004 | When a delivery fails or an order is not collected, I want to resolve it by an agreed procedure, so that the stock and the customer are both dealt with. | BR-FUL-012, BR-FUL-013 |
| JTBD-21 | PER-ADM-005 | When I review payments, I want to identify discrepancies, so that the business can reconcile its financial records. | BR-PAY-010, BR-RPT-009 |
| JTBD-22 | PER-ADM-005 | When cash has been collected on delivery or at pickup, I want to compare what was collected with what was handed over, so that shortfalls are found promptly. | BR-PAY-012 |
| JTBD-23 | PER-ADM-005 | When a refund has been approved, I want to pay it once and record it against the order, so that the customer is repaid and the books agree. | BR-RET-004, BR-RET-008 |
| JTBD-24 | PER-ADM-006 | When a customer asks about an order, I want to find it from what they tell me, so that I can answer at once. | BR-ADM-007, BR-CUS-009 |
| JTBD-25 | PER-ADM-006 | When a customer wants to cancel, return, or be refunded, I want to record the request and pass it to the right person, so that the customer gets a consistent answer. | BR-RET-002, BR-ORD-005 |

---

## 16. User Pain Points

Each row is a **hypothesis**. None has been reported by a user. The "basis" column shows where it comes from.

| ID | Pain point hypothesis | Personas | Basis | Requirements that would address it |
|---|---|---|---|---|
| PP-01 | Being required to register before buying. | PER-CUS-001 | HYP-01 | BR-CUS-002, BR-SAL-003 |
| PP-02 | Charges that appear only at the end of checkout. | PER-CUS-001 | HYP-02 | BR-SAL-008 |
| PP-03 | Not knowing whether an order or payment went through. | PER-CUS-001, PER-CUS-002 | BA-002 BPR-09 | BR-SAL-007, BR-NOT-001, BR-NOT-002, BR-PAY-009 |
| PP-04 | Being unable to find an order again without an account. | PER-CUS-001 | HYP-10 | BR-CUS-008 |
| PP-05 | Product information that is thin, missing, or in only one language. | PER-CUS-003 | BA-001 RSK-17 | BR-CAT-006, BR-CAT-008, BR-LOC-004 |
| PP-06 | Ordering something that turns out to be unavailable. | All customer personas | BA-001 RSK-02, RSK-15 | BR-CAT-005, BR-SAL-006, BR-INV-005 |
| PP-07 | Not understanding the price in a familiar currency. | All customer personas | HYP-05 | BR-CUR-005, BR-LOC-005 |
| PP-08 | Not knowing when or where to collect, or what to bring. | PER-CUS-001, PER-CUS-002 | BA-001 WF-03 | BR-NOT-005, BR-FUL-009 |
| PP-09 | Not knowing how to cancel, return, or get a refund. | All customer personas | BA-001 RSK-22 | BR-RET-002, BR-CUS-009 |
| PP-10 | Re-entering the same details on every purchase. | PER-CUS-002 | HYP-03 | BR-SAL-004, BR-CUS-006 |
| PP-11 | Information needed to run the business is scattered or late. | PER-ADM-001 | BA-001 Section 4, problem 7 | BR-RPT-008, BR-ADM-010 |
| PP-12 | Not knowing who changed a price, a stock figure, or a setting. | PER-ADM-001 | BA-001 BP-16 | BR-SEC-006, BR-SEC-007 |
| PP-13 | Entering and translating many products by hand. | PER-ADM-002 | BA-003 UBD-50 | BR-ADM-002, BR-LOC-004 |
| PP-14 | Online stock that is wrong because of store sales. | PER-ADM-003, PER-ADM-004 | BA-001 RSK-15 | BR-INV-014, BR-INV-012 |
| PP-15 | Not knowing what each order is waiting for. | PER-ADM-004 | BA-003 Section 8.4 | BR-ORD-003, BR-ORD-010 |
| PP-16 | Payments by three routes in two currencies that do not match orders. | PER-ADM-005 | BA-001 RSK-03, RSK-05 | BR-PAY-010, BR-PAY-012, BR-CUR-007 |
| PP-17 | Being unable to find a guest's order when the customer calls. | PER-ADM-006 | BA-003 Section 8.6 | BR-ADM-007, BR-CUS-008 |
| PP-18 | Having no clear policy to apply to a customer's request. | PER-ADM-006 | BA-002 UBD-20, UBD-21, UBD-40 | BR-RET-002 |
| PP-19 | Pickup work interrupting service to customers in the store. | PER-CND-001 | HYP-15 | BR-FUL-008, BR-FUL-010 |
| PP-20 | Unclear responsibility for cash between collection and handover. | PER-CND-001, PER-CND-002, PER-ADM-005 | BA-003 SOD-03 | BR-PAY-012 |

---

## 17. User Scenarios

Scenarios are **hypothetical**. Each describes a situation the confirmed decisions make possible. None describes an observed event, and none sets a policy. Where the outcome depends on an undecided policy, the decision is named.

### 17.1 Customer Scenarios

| ID | Scenario | Personas | Hypothetical situation | Requirements | Acceptance criteria | Open decisions |
|---|---|---|---|---|---|---|
| SCN-C-01 | Discovering a product | PER-CUS-003 | A customer without a specific item in mind browses a category to see what the business sells. | BR-CAT-002, BR-CAT-006 | BAC-01 | UBD-31 |
| SCN-C-02 | Searching for a specific product | PER-CUS-001 | A customer who knows what they want searches for it by name, in Khmer or in English. | BR-CAT-009, BR-CAT-008 | BAC-01, BAC-02 | UBD-50 |
| SCN-C-03 | Comparing product variants | PER-CUS-003 | A customer looks at a product offered in several variants and wants to see how they differ in price and availability. | BR-CAT-003, BR-CAT-005 | BAC-01 | UBD-41 |
| SCN-C-04 | Purchasing as a guest | PER-CUS-001 | A customer decides to buy and does not want to create an account. | BR-SAL-003, BR-CUS-002 | BAC-04 | UBD-16 |
| SCN-C-05 | Purchasing with a registered account | PER-CUS-002 | A customer who has bought before signs in and uses a saved address. | BR-SAL-004, BR-CUS-001 | BAC-05 | — |
| SCN-C-06 | Selecting home delivery | PER-CUS-001, PER-CUS-002 | At checkout, a customer chooses delivery and gives an address. | BR-SAL-009, BR-CUS-006, BR-LOC-007 | BAC-10 | UBD-13, UBD-14 |
| SCN-C-07 | Selecting store pickup | PER-CUS-001, PER-CUS-002 | At checkout, a customer chooses to collect from the store. | BR-SAL-009, BR-FUL-002 | BAC-10, BAC-16 | UBD-32, UBD-33 |
| SCN-C-08 | Paying online | PER-CUS-001, PER-CUS-002 | A customer pays for a delivery or pickup order online and waits to learn whether the payment succeeded. | BR-PAY-001, BR-PAY-004, BR-NOT-002 | BAC-11, BAC-12 | UBD-10, UBD-11 |
| SCN-C-09 | Paying cash on delivery | PER-CUS-001 | A customer with a delivery order chooses to pay when it arrives. | BR-PAY-002, BR-SAL-010 | BAC-11 | UBD-19 |
| SCN-C-10 | Paying at pickup | PER-CUS-001 | A customer with a pickup order chooses to pay when collecting. | BR-PAY-003, BR-SAL-010 | BAC-11 | UBD-18 |
| SCN-C-11 | Experiencing payment failure | PER-CUS-001, PER-CUS-002 | An online payment does not succeed, and the customer needs to know what happened and what to do next. | BR-PAY-009, BR-PAY-007 | BAC-12 | UBD-15 |
| SCN-C-12 | Tracking an order | PER-CUS-002, PER-CUS-001 | A customer wants to know where their order is; one is signed in, another is a guest. | BR-ORD-004, BR-CUS-008 | BAC-13, BAC-06 | UBD-16 |
| SCN-C-13 | Requesting cancellation | PER-CUS-001, PER-CUS-002 | A customer changes their mind after ordering and asks to cancel. | BR-ORD-005, BR-NOT-006 | BAC-18 | UBD-40 |
| SCN-C-14 | Requesting customer support | PER-CUS-001, PER-CUS-002 | A customer has a question about an order and contacts the business. | BR-CUS-009 | BAC-28 | UBD-26 |
| SCN-C-15 | Requesting a return or refund | PER-CUS-002, PER-CUS-003 | A customer is not satisfied with a product received and asks to return it or be refunded. | BR-RET-002, BR-PAY-008, BR-NOT-007 | BAC-19, BAC-33 | UBD-20, UBD-21 |
| SCN-C-16 | Switching between Khmer and English | PER-CUS-001, PER-CUS-003 | A customer changes the storefront language part-way through a visit. | BR-LOC-003, BR-LOC-004 | BAC-02 | UBD-54 |
| SCN-C-17 | Viewing prices in USD and KHR | PER-CUS-003, PER-CUS-001 | A customer wants to understand a price in the currency they think in. | BR-CUR-005, BR-CUR-002, BR-LOC-005 | BAC-03 | UBD-09, UBD-54 |

### 17.2 Staff Scenarios

| ID | Scenario | Personas | Hypothetical situation | Requirements | Acceptance criteria | Open decisions |
|---|---|---|---|---|---|---|
| SCN-S-01 | Publishing a product | PER-ADM-002 | The Administrator has a new product with its information and images and makes it available to customers. | BR-ADM-002, BR-CAT-007 | BAC-01 | UBD-41, UBD-50 |
| SCN-S-02 | Updating product information | PER-ADM-002 | A product's description or price changes and the record must be brought up to date. | BR-CAT-001, BR-SEC-007 | BAC-24 | UBD-50 |
| SCN-S-03 | Receiving inventory | PER-ADM-003 | Goods arrive from a supplier and are counted, checked, and added to stock. | BR-INV-007, BR-SUP-002 | BAC-20 | — |
| SCN-S-04 | Reconciling stock | PER-ADM-003, PER-CND-001 | Stock is counted and compared with the record. | BR-INV-012 | BAC-22 | UBD-01 |
| SCN-S-05 | Handling an inventory discrepancy | PER-ADM-003, PER-ADM-001 | A count shows fewer items than recorded, and the record must be corrected and the correction reviewed. | BR-INV-008, BR-INV-013 | BAC-21 | UBD-45 |
| SCN-S-06 | Processing an incoming order | PER-ADM-004 | A new order appears and must be reviewed and moved forward. | BR-ORD-003, BR-ADM-004 | BAC-13 | — |
| SCN-S-07 | Preparing a delivery | PER-ADM-004, PER-CND-002 | A delivery order is picked, packed, and assigned to whoever will deliver it. | BR-FUL-003, BR-FUL-005 | BAC-15 | UBD-12 |
| SCN-S-08 | Preparing a pickup order | PER-ADM-004, PER-CND-001 | A pickup order is picked, set aside, and marked ready, and the customer is told. | BR-FUL-008, BR-FUL-009 | BAC-16 | UBD-47 |
| SCN-S-09 | Verifying customer collection | PER-CND-001 | A person arrives to collect an order; staff confirm their entitlement, take payment where due, and record the collection. | BR-FUL-010, BR-FUL-011, BR-PAY-003 | BAC-16 | UBD-17 |
| SCN-S-10 | Handling a failed delivery | PER-ADM-004, PER-CND-002 | A delivery cannot be completed, and the order and its goods must be dealt with. | BR-FUL-012 | BAC-17 | UBD-19 |
| SCN-S-11 | Handling an uncollected pickup order | PER-ADM-004, PER-CND-001 | A pickup order is still waiting after the holding period. | BR-FUL-013 | BAC-17 | UBD-18 |
| SCN-S-12 | Reconciling online and offline payments | PER-ADM-005 | The Accountant compares payments received by all three routes with the orders for a period. | BR-PAY-010, BR-PAY-012, BR-RPT-009 | BAC-26 | UBD-10, UBD-46 |
| SCN-S-13 | Requesting and approving a refund | PER-ADM-006, PER-ADM-001, PER-ADM-005 | Support raises a refund request; it is approved or refused; if approved, it is paid and recorded. | BR-RET-003, BR-RET-004, BR-RET-008 | BAC-19 | UBD-44 |
| SCN-S-14 | Reviewing business performance | PER-ADM-001 | The Business Owner looks at how the online business has done over a period. | BR-RPT-008, BR-ADM-010 | BAC-27 | — |
| SCN-S-15 | Investigating an administrative action | PER-ADM-001 | A price or stock figure looks wrong, and the Business Owner wants to know who changed it. | BR-SEC-006, BR-SEC-007 | BAC-24 | UBD-27 |

---

## 18. High-Level User Journey Summaries

These are summaries. The full user journeys belong to a later document and are not attempted here. Steps follow the processes proposed in BA-002 Section 15 (BPR-01 to BPR-15). Friction and failure conditions are **hypothesized**.

### 18.1 Customer Journeys

| | JRN-01 First-time customer purchase | JRN-02 Returning customer purchase | JRN-03 Guest checkout |
|---|---|---|---|
| Persona | PER-CUS-003, then PER-CUS-001 | PER-CUS-002 | PER-CUS-001 |
| Trigger | A need for a product, or curiosity about what the business sells | A need to buy again | A decision to buy without registering |
| User goal | To find the right product and buy it with confidence | To buy again with little effort | To complete the order giving only what is needed |
| Major steps | Arrive; choose language; browse or search; read product information; choose variant; add to cart; check out; receive confirmation | Sign in; find product; add to cart; check out with saved details; receive confirmation; follow the order | Open cart; choose guest checkout; give contact details; choose fulfillment and payment; review total; confirm; receive confirmation and order reference |
| Information required | Product details; price in USD and KHR; availability; delivery and pickup options; policies | Saved addresses; past orders; order progress | Total and currency; what details are needed and why; how to look up the order later |
| Potential friction | Unfamiliar business online; thin information; unclear cost | Forgotten sign-in; out-of-date address | Long forms; unclear what the details are used for |
| Potential failure conditions | Item unavailable at checkout; payment fails; content missing in the chosen language | Cannot sign in; saved address outside the delivery area | Contact details mistyped, so confirmation and lookup fail |
| Desired outcome | An accepted order and trust in the business | An accepted order with no re-entry | An accepted order and a way to follow it |
| Related requirements | BR-CAT-002, BR-CAT-008, BR-SAL-001, BR-SAL-008, BR-SAL-007 | BR-CUS-001, BR-SAL-004, BR-CUS-004, BR-ORD-004 | BR-SAL-003, BR-CUS-002, BR-CUS-003, BR-CUS-008 |
| Open decisions | UBD-31, UBD-41, UBD-54 | UBD-25 | UBD-16, UBD-25 |

| | JRN-04 Home delivery | JRN-05 Store pickup | JRN-06 Customer support |
|---|---|---|---|
| Persona | Any customer persona; PER-ADM-004; PER-CND-002 | Any customer persona; PER-ADM-004; PER-CND-001 | Any customer persona; PER-ADM-006 |
| Trigger | The customer chooses delivery at checkout | The customer chooses pickup at checkout | The customer has a question or a problem |
| User goal | To receive the order at their address | To collect the order at a convenient time | To get an answer and, where needed, a remedy |
| Major steps | Give address; pay online or choose cash on delivery; receive confirmation; receive delivery updates; receive the goods; pay cash where due | Pay online or choose to pay at pickup; receive confirmation; be told the order is ready; go to the store; be verified; pay where due; collect | Contact the business; be identified; explain; receive an answer or have the matter passed on; be told the outcome |
| Information required | Delivery area and charge; expected timing; how to be contacted | Pickup location and hours; when the order will be ready; what to bring | How to contact the business; the published policies; the state of the order |
| Potential friction | Address hard to express; not knowing when to be available | Travelling before the order is ready; a queue in the store | Repeating details; being passed between people |
| Potential failure conditions | Address outside the area; customer unreachable; delivery refused | Order not collected within the holding period; collector cannot be verified | Order cannot be found; no policy covers the request |
| Desired outcome | Goods received and the order completed | Goods collected, paid, and the order completed | The matter resolved and recorded |
| Related requirements | BR-FUL-001, BR-CUS-006, BR-NOT-004, BR-FUL-007, BR-PAY-002 | BR-FUL-002, BR-NOT-005, BR-FUL-010, BR-FUL-011, BR-PAY-003 | BR-CUS-009, BR-ADM-007, BR-RET-002, BR-ORD-005 |
| Open decisions | UBD-12, UBD-13, UBD-14, UBD-19 | UBD-17, UBD-18, UBD-32, UBD-33 | UBD-20, UBD-21, UBD-26, UBD-40 |

**The store pickup journey across personas.** Pickup is the journey in which the most personas meet, and the one most affected by open decisions.

```mermaid
flowchart LR
    subgraph C[Customer]
        C1[Chooses pickup<br/>at checkout] --> C2[Pays online or<br/>chooses pay at pickup]
        C5[Goes to the store] --> C6[Presents what is<br/>required · UBD-17]
        C7[Collects the order]
    end
    subgraph O[Order Manager · PER-ADM-004]
        O1[Reviews the order] --> O2[Order picked<br/>and set aside]
        O2 --> O3[Marks ready<br/>for pickup]
    end
    subgraph S[Store and Pickup Staff · PER-CND-001]
        S1[Finds the order] --> S2[Verifies the collector]
        S2 --> S3[Takes payment<br/>where due]
        S3 --> S4[Confirms collection]
    end
    C2 --> O1
    O3 -->|Customer notified| C5
    C6 --> S1
    S4 --> C7
    O3 -.->|Not collected within the<br/>holding period · UBD-18| X[Handled as an<br/>uncollected order]
```

Who performs the steps shown for Store and Pickup Staff is undecided (UBD-47). If the Order Manager's staff perform them, the journey is the same and the persona differs.

### 18.2 Staff Journeys

| | JRN-07 Product administration | JRN-08 Inventory receiving | JRN-09 Order fulfillment | JRN-10 Financial reconciliation |
|---|---|---|---|---|
| Persona | PER-ADM-002 | PER-ADM-003 | PER-ADM-004; PER-ADM-003; PER-CND-001 or PER-CND-002 | PER-ADM-005; PER-ADM-001 |
| Trigger | A new product to sell, or a change to an existing one | Goods arrive from a supplier | An order is confirmed | A period ends, or cash is handed over |
| User goal | To have the product shown correctly to customers | To have stock reflect what arrived | To get the order to the customer | To confirm that money agrees with orders |
| Major steps | Create the product; add variants and SKUs; enter the USD price; add content in Khmer and English; add images; check completeness; publish | Record the source; count; check condition; accept or set aside; confirm; stock updated with a movement record | Review; check payment state; pick; pack or set aside; assign delivery or mark ready; confirm delivery or collection; complete | Gather payments by route; match to orders; compare cash collected with cash handed over; list differences; investigate; report |
| Information required | Category structure; SKU; price; content in both languages; minimum information for publication | What was expected; what arrived; current stock | Order contents; payment state; stock; delivery or pickup details | Payments and refunds with currency, method, and origin; the rate applied |
| Potential friction | Content missing in one language; many products to enter | Counting while goods are still being unloaded; no purchase order to compare with in Release 1 | Shortfall found at picking; several orders competing for attention | Three routes and two currencies; settlement currency not yet known |
| Potential failure conditions | Product published incomplete; duplicate SKU | Quantity or condition differs from what the supplier states | Customer unreachable; delivery fails; order not collected | Payment with no matching order; cash short |
| Desired outcome | A complete, published product | Correct stock and a traceable receipt | A completed order | A reconciled period with differences explained |
| Related requirements | BR-ADM-002, BR-CAT-004, BR-CAT-007, BR-CAT-008, BR-CUR-001 | BR-INV-007, BR-SUP-002, BR-SUP-003, BR-INV-006 | BR-ORD-003, BR-FUL-003, BR-FUL-005, BR-FUL-008, BR-ORD-009 | BR-PAY-010, BR-PAY-012, BR-RPT-009, BR-CUR-006 |
| Open decisions | UBD-31, UBD-41, UBD-50 | UBD-06, UBD-42 | UBD-12, UBD-17, UBD-27 | UBD-10, UBD-44, UBD-46 |

---

## 19. User Needs and Feature Mapping

### 19.1 Needs Mapped to Existing Requirements

Every need below is met by a capability **already established** in BA-001 and BA-002. No new feature is introduced. Priority and release are those of the first requirement listed, taken from BA-002. Validation status is **Hypothesis** for every row: the need is inferred, not observed.

| ID | Persona ID | User Need | Related Business Requirement | Priority | Release | Expected Outcome | Validation Status |
|---|---|---|---|---|---|---|---|
| UN-01 | PER-CUS-001 | To buy without creating an account | BR-CUS-002, BR-SAL-003 | Must Have | R1 | An order is placed with only the details it needs. | Hypothesis |
| UN-02 | PER-CUS-001 | To find a known product quickly | BR-CAT-009, BR-CAT-002 | Should Have | R1 | The product is reached in a few steps, in either language. | Hypothesis |
| UN-03 | PER-CUS-001 | To see the full cost and its currency before confirming | BR-SAL-008, BR-CUR-005 | Must Have | R1 | No charge appears that was not shown before confirmation. | Hypothesis |
| UN-04 | PER-CUS-001 | To choose delivery or pickup, and a payment method that fits | BR-SAL-009, BR-SAL-010 | Must Have | R1 | The options offered match the fulfillment method chosen. | Hypothesis |
| UN-05 | PER-CUS-001 | To be sure the order was accepted | BR-SAL-007, BR-NOT-001 | Must Have | R1 | The customer holds an order reference and a confirmation. | Hypothesis |
| UN-06 | PER-CUS-001 | To check the order later without an account | BR-CUS-008, BR-SEC-010 | Must Have | R1 | Only the person entitled can see the order. | Hypothesis |
| UN-07 | PER-CUS-002 | To sign in and reuse saved details | BR-CUS-001, BR-SAL-004, BR-CUS-006 | Must Have | R1 | Checkout needs no re-entry of known details. | Hypothesis |
| UN-08 | PER-CUS-002 | To see past orders | BR-CUS-004 | Should Have | R1 | The customer finds any earlier order of their own. | Hypothesis |
| UN-09 | PER-CUS-002 | To follow an order's progress | BR-ORD-004, BR-NOT-003 | Must Have | R1 | Order, payment, and fulfillment state are visible to the customer. | Hypothesis |
| UN-10 | PER-CUS-002 | To keep personal details current and private | BR-CUS-010, BR-CUS-005 | Should Have | R1 | The customer changes their own details; others cannot see them. | Hypothesis |
| UN-11 | PER-CUS-002 | To save products for later | BR-CUS-011 | Could Have | R2 | A saved product can be found again. | Hypothesis |
| UN-12 | PER-CUS-003 | To browse products by category | BR-CAT-002 | Must Have | R1 | Every published product can be reached by browsing. | Hypothesis |
| UN-13 | PER-CUS-003 | To narrow results | BR-CAT-009 | Should Have | R1 | Results can be reduced to what the customer is looking for. | Hypothesis |
| UN-14 | PER-CUS-003 | To understand a product from its description and images | BR-CAT-008, BR-CAT-006, BR-CAT-001 | Must Have | R1 | The customer needs no contact with the business to understand the product. | Hypothesis |
| UN-15 | PER-CUS-003 | To compare variants | BR-CAT-003 | Must Have | R1 | Each variant shows its own price and stock. | Hypothesis |
| UN-16 | PER-CUS-003 | To know whether the product can be bought now | BR-CAT-005 | Must Have | R1 | A product without stock cannot be ordered. | Hypothesis |
| UN-17 | PER-CUS-003 | To see what other buyers thought | BR-CUS-012 | Could Have | R2 | Ratings and reviews are shown where the business publishes them. | Hypothesis |
| UN-18 | PER-ADM-001 | To see how the online business is performing | BR-RPT-008, BR-RPT-001, BR-ADM-010 | Should Have | R1 | Sales, orders, stock, and exceptions are visible in one place. | Hypothesis |
| UN-19 | PER-ADM-001 | To approve sensitive operations | BR-RET-003, BR-SEC-005 | Must Have | R1 | No refund or privileged access proceeds without recorded approval. | Hypothesis |
| UN-20 | PER-ADM-001 | To see who did what | BR-SEC-006, BR-SEC-007 | Must Have | R1 | Any important change shows who made it and when. | Hypothesis |
| UN-21 | PER-ADM-001 | To keep duties apart where staffing allows | BR-SEC-002 | Should Have | R1 | The actions needing a second person are known and recorded. | Hypothesis |
| UN-22 | PER-ADM-002 | To create, maintain, and publish products | BR-ADM-002, BR-CAT-007 | Must Have | R1 | Products appear on the storefront only when ready. | Hypothesis |
| UN-23 | PER-ADM-002 | To keep product content complete in both languages | BR-CAT-008, BR-LOC-004 | Must Have | R1 | No published product lacks content in Khmer or English. | Hypothesis |
| UN-24 | PER-ADM-002 | To add and remove staff access as approved | BR-ADM-008, BR-SEC-001 | Must Have | R1 | Each staff member has only the access approved for their role. | Hypothesis |
| UN-25 | PER-ADM-002 | To maintain business settings | BR-ADM-009 | Should Have | R1 | An operating value is changed without technical help, and the change is recorded. | Hypothesis |
| UN-26 | PER-ADM-003 | To see stock held, reserved, and available | BR-INV-003, BR-INV-002 | Must Have | R1 | One reliable figure per SKU. | Hypothesis |
| UN-27 | PER-ADM-003 | To receive goods into stock | BR-INV-007, BR-SUP-002 | Must Have | R1 | Stock rises only after goods are verified, with a movement record. | Hypothesis |
| UN-28 | PER-ADM-003 | To correct stock with a stated reason | BR-INV-008, BR-INV-006 | Must Have | R1 | Every correction is explained and attributed. | Hypothesis |
| UN-29 | PER-ADM-003 | To keep damaged and returned goods out of sale | BR-INV-009, BR-INV-010 | Must Have | R1 | Such goods cannot be ordered until assessed. | Hypothesis |
| UN-30 | PER-ADM-003 | To know what is running low | BR-INV-011 | Should Have | R1 | SKUs at or below the set level are listed. | Hypothesis |
| UN-31 | PER-ADM-003 | To count stock and reconcile it, including with store sales | BR-INV-012, BR-INV-014 | Must Have | R1 | Differences are listed, approved, and corrected. | Hypothesis |
| UN-32 | PER-ADM-004 | To see which orders need action | BR-ORD-003, BR-ORD-010, BR-ADM-004 | Must Have | R1 | Orders awaiting action are listed by stage. | Hypothesis |
| UN-33 | PER-ADM-004 | To see an order's payment state before releasing it | BR-ORD-004, BR-PAY-006 | Must Have | R1 | Payment state is visible separately from fulfillment state. | Hypothesis |
| UN-34 | PER-ADM-004 | To prepare and assign deliveries | BR-FUL-003, BR-FUL-005 | Must Have | R1 | Every dispatched order shows who is delivering it. | Hypothesis |
| UN-35 | PER-ADM-004 | To prepare pickup orders and mark them ready | BR-FUL-008, BR-FUL-009 | Must Have | R1 | The customer is told when the order can be collected. | Hypothesis |
| UN-36 | PER-ADM-004 | To cancel an order under the policy | BR-ORD-005 | Must Have | R1 | Stock is released, and the reason is recorded. | Hypothesis |
| UN-37 | PER-ADM-004 | To resolve failed deliveries and uncollected orders | BR-FUL-012, BR-FUL-013 | Must Have | R1 | Each exception has a recorded outcome, and its stock is accounted for. | Hypothesis |
| UN-38 | PER-ADM-005 | To confirm that online payments are verified | BR-PAY-004, BR-PAY-005 | Must Have | R1 | No order shows as paid without a verified payment. | Hypothesis |
| UN-39 | PER-ADM-005 | To reconcile payments and refunds against orders | BR-PAY-010, BR-RPT-009 | Must Have | R1 | Unmatched items are listed for a chosen period. | Hypothesis |
| UN-40 | PER-ADM-005 | To account for cash collected on delivery and at pickup | BR-PAY-012 | Must Have | R1 | Amounts collected can be compared with amounts handed over. | Hypothesis |
| UN-41 | PER-ADM-005 | To process approved refunds | BR-RET-004, BR-PAY-008, BR-RET-008 | Must Have | R1 | A refund is paid once, for no more than was paid. | Hypothesis |
| UN-42 | PER-ADM-005 | To handle two currencies without ambiguity | BR-CUR-007, BR-CUR-006, BR-CUR-003 | Must Have | R1 | Every amount shows its currency and the rate that applied. | Hypothesis |
| UN-43 | PER-ADM-006 | To find a customer or order quickly | BR-ADM-007, BR-CUS-009 | Should Have | R1 | An order is found from the details the customer gives. | Hypothesis |
| UN-44 | PER-ADM-006 | To help a guest without exposing the order to others | BR-CUS-008, BR-SEC-010 | Must Have | R1 | A guest's order is disclosed only after the approved check. | Hypothesis |
| UN-45 | PER-ADM-006 | To take cancellation, return, and refund requests | BR-RET-002, BR-ORD-005, BR-RET-001 | Must Have | R1 | Each request is recorded and assessed against the published policy. | Hypothesis |
| UN-46 | PER-CND-001 | To see which pickup orders are ready, and for whom | BR-FUL-008 | Must Have | R1 | A ready order can be found when the customer arrives. | Hypothesis |
| UN-47 | PER-CND-001 | To verify the collector and confirm collection | BR-FUL-010, BR-FUL-011 | Must Have | R1 | No order is recorded as collected without verification. | Hypothesis |
| UN-48 | PER-CND-001 | To record payment taken at pickup | BR-PAY-003, BR-PAY-012 | Must Have | R1 | Goods are handed over only once payment is recorded. | Hypothesis |
| UN-49 | PER-CND-001 | To play a part in keeping store and online stock in step | BR-INV-014 | Must Have | R1 | Store sales are reflected online by the approved method. | Hypothesis |
| UN-50 | PER-CND-002 | To know what to deliver, where, and what to collect | BR-FUL-005 | Must Have | R1 | Each assignment carries the address, contact, and amount due. | Hypothesis |
| UN-51 | PER-CND-002 | To confirm a delivery or report its failure | BR-FUL-007, BR-FUL-012 | Must Have | R1 | Every delivery ends as confirmed or as a recorded failure. | Hypothesis |
| UN-52 | PER-CND-002 | To account for cash collected | BR-PAY-012, BR-PAY-002 | Must Have | R1 | Cash collected equals cash handed over. | Hypothesis |

### 19.2 Proposed Requirement Gaps

While mapping needs, eight needs were found that no existing business requirement clearly covers. They are **proposed gaps for investigation**. They are not requirements, they have no priority or release, and **BA-002 has not been modified**.

| ID | Possible unmet need | Business value | Personas affected | Nearest existing requirements | Recommendation |
|---|---|---|---|---|---|
| RG-01 | **Accessibility of the storefront and dashboard.** BA-002 contains no requirement that the platform be usable by people with disabilities or limited digital experience. | Reaches customers who would otherwise be excluded; reduces staff error. May also be a legal matter (UBD-29). | All | BR-LOC-006 (Khmer rendering) is the only requirement on readability. | **Investigate.** Define as non-functional requirements, with a target the business approves (UBD-51). |
| RG-02 | **Published customer information.** Customers need to read the delivery charges, return and refund policy, and how to contact the business. BA-002 requires the policies to exist (BAC-33) but has no requirement that the storefront present them. | Fewer enquiries and disputes; supports purchase confidence. | All customer personas; PER-ADM-006 | BR-RET-002, BR-LOC-004, BR-SAL-008 | **Investigate.** Likely needed for launch. |
| RG-03 | **Continuing an interrupted purchase.** A customer whose session is interrupted may expect the cart to remain. BA-002 requires a cart but says nothing on how long it is kept. | Fewer abandoned purchases, if the behavior is real. | PER-CUS-001, PER-CUS-002 | BR-SAL-002, BR-INV-004 | **Investigate** after research (HYP-06). Interacts with stock reservation (UBD-15). |
| RG-04 | **A guest order becoming part of an account.** A customer who buys as a guest and later registers may expect to see the earlier order. | Smoother move from guest to registered. | PER-CUS-001, PER-CUS-002 | BR-CUS-004, BR-CUS-008 | **Investigate** after research (HYP-03). Has privacy implications (UBD-16). |
| RG-05 | **Buying again from a past order.** A returning customer may want to repeat an earlier purchase. | Convenience for repeat customers. | PER-CUS-002 | BR-CUS-004 | **Defer.** Consider with Release 2, if research supports it. |
| RG-06 | **Expected delivery or readiness time before ordering.** Customers may want to know when the order will arrive or be ready before they commit. | Supports the choice between delivery and pickup; fewer enquiries. | All customer personas | BR-NOT-004, BR-NOT-005, BR-SAL-009 | **Investigate.** Depends on service levels the business has not set (UBD-12, UBD-33). |
| RG-07 | **Side-by-side comparison of products.** A researching customer may want to compare different products, not only variants of one. | Purchase confidence in categories where products are similar. | PER-CUS-003 | BR-CAT-003, BR-CAT-009 | **Defer.** Depends on product categories (UBD-31). Do not assume it is needed. |
| RG-08 | **Use on small screens and on slow or unreliable connections.** BA-001 describes a responsive web application, but BA-002 has no requirement on performance or on behavior when the connection is poor. | The storefront remains usable in the conditions customers actually have. | All customer personas; PER-CND-001, PER-CND-002 | BA-001 ASM-05 | **Investigate.** Define as non-functional requirements once device and network conditions are known (UBD-52, HYP-06). |

---

## 20. Localization Considerations

The storefront languages are **Confirmed** as Khmer and English (DEC-06). The implications below are **proposed design implications**. No assumption is made that any content is translated automatically, or that the Administration Dashboard is bilingual; its language is undecided (UBD-24).

| Consideration | Proposed design implication | Requirements | Open |
|---|---|---|---|
| Language selection | The choice should be visible on arrival, changeable at any point, and kept through checkout and into messages. Labels for each language should be written in that language. | BR-LOC-003 | UBD-54 |
| Khmer text rendering | Khmer script needs suitable typefaces, line height, and line-breaking. It should be checked by a Khmer reader on real devices, not assumed correct. | BR-LOC-006, BR-LOC-001 | — |
| Khmer and English product information | Every published product needs content in both languages. Staff need to see which language is missing. Someone must write and maintain it. | BR-CAT-008, BR-LOC-004 | UBD-50, UBD-41 |
| Text expansion and layout flexibility | The same content differs in length and height between Khmer and English. Layouts should not depend on a fixed text length. | BR-LOC-001, BR-LOC-002 | — |
| Search across languages | A customer may search in either language, or in a mixture, whatever language the storefront is showing. How search should behave is to be defined with the functional requirements. | BR-CAT-009 | UBD-50 |
| Currency presentation | USD and KHR amounts need a consistent, familiar format, and each must show its currency. Whether both are shown together or one at a time is undecided. | BR-LOC-005, BR-CUR-005, BR-CUR-007 | UBD-09, UBD-54 |
| Local address information | Address entry should fit how addresses are expressed in Cambodia, and should not force a foreign format. | BR-LOC-007, BR-CUS-006 | UBD-13 |
| Local contact information | Phone number entry should accept local forms. Which contact detail is required depends on the notification channel. | BR-LOC-007, BR-CUS-003 | UBD-25 |
| Localized error messages | Errors and validation messages need the same care in both languages as the rest of the storefront. | BR-LOC-001, BR-LOC-002 | — |
| Localized customer notifications | Messages should use the language the customer chose when ordering. | BR-LOC-008, BR-CUS-007 | UBD-25 |
| Consistency of translated content | The same term should be translated the same way everywhere. A shared list of terms would help whoever writes the content. | BR-LOC-004, BR-LOC-008 | UBD-50 |
| Administration Dashboard language | Not decided. Staff personas should not be designed as bilingual users until it is. Staff must still handle customer-facing content in both languages. | BR-LOC-009 | UBD-24 |

Language is evaluated across all customer personas. A "Khmer-speaking customer" and an "English-speaking customer" are not separate personas: the same person may read one language and prefer to type in another. What customers actually prefer is a research question (RA-01).

---

## 21. Accessibility and Inclusive Design

**Status.** BA-002 contains no accessibility requirement (RG-01). Everything in this section is a **proposed consideration**. No compliance target is set here; a target is a decision for the business, to be recorded in the non-functional requirements (UBD-51). No data on disability among customers or staff has been provided, and none is asserted. The considerations apply because any customer or staff member may have such needs, permanently or for a time.

| Consideration | Why it matters | Applies to |
|---|---|---|
| Keyboard navigation | Some people cannot use a pointer or touch. Staff doing repetitive entry also work faster by keyboard. | Storefront; dashboard, especially PER-ADM-002, PER-ADM-004, PER-ADM-005 |
| Screen reader compatibility | People who cannot see the screen rely on structure and labels being announced. Khmer support in assistive tools should be checked, not assumed. | Storefront |
| Readable text | Size, spacing, and line height affect everyone, and Khmer script in particular. | Both |
| Sufficient color contrast | Screens are read in bright light and by people with reduced vision. | Both; PER-CND-001 and PER-CND-002 in particular |
| Clear form labels | Every field should say what is wanted, in the chosen language. | Storefront checkout; all dashboard entry |
| Understandable validation messages | A message should say what is wrong and how to correct it, next to the field. | Storefront checkout; goods receiving; refunds |
| Accessible language switching | The control should be reachable and identifiable by someone who cannot read the current language. | Storefront |
| Accessible product images | Images need text alternatives in both languages. Someone must write them (UBD-50). | Storefront; PER-ADM-002 |
| Touch-friendly interactions | Controls should be large enough and far enough apart to use by touch. | Storefront; PER-CND-001 |
| Clear loading and error states | The user should always know whether something is in progress, done, or failed, above all during payment. | Storefront payment; all dashboard actions |
| Status not shown by color alone | Order, payment, and stock states need text or a symbol as well as color. | Dashboard, especially PER-ADM-001, PER-ADM-004 |
| Different levels of digital literacy | Customers and staff vary in experience. Plain wording, few steps, and forgiving correction help everyone (HYP-14). | Both |

---

## 22. Trust, Privacy, and Security Expectations

Expectations are **hypothesized**. Each is mapped to the existing requirements that answer it. Technical security mechanisms are not defined here.

| Expectation | Held by | Existing requirements | Acceptance criteria | Open |
|---|---|---|---|---|
| Accurate product information | Customer personas | BR-CAT-001, BR-CAT-008 | BAC-01, BAC-29 | UBD-41 |
| Transparent pricing | Customer personas | BR-SAL-005, BR-CUR-005, BR-CUR-004 | BAC-03, BAC-07 | UBD-09 |
| Clear delivery charges | Customer personas | BR-SAL-008 | BAC-07, BAC-33 | UBD-14 |
| Secure checkout | Customer personas | BR-PAY-001, BR-PAY-007, BR-SAL-011 | BAC-12 | UBD-11 |
| Payment confirmation | Customer personas | BR-PAY-004, BR-NOT-002 | BAC-12, BAC-25 | UBD-25 |
| Protection of personal information | Customer personas | BR-CUS-005, BR-SEC-003 | BAC-32 | UBD-29 |
| Secure guest order lookup | PER-CUS-001; PER-ADM-006 | BR-CUS-008, BR-SEC-010 | BAC-06 | UBD-16 |
| Reliable order tracking | Customer personas | BR-ORD-004, BR-NOT-003 | BAC-13, BAC-25 | — |
| Clear cancellation and refund information | Customer personas; PER-ADM-006 | BR-RET-002, BR-NOT-006, BR-NOT-007 | BAC-33, BAC-18, BAC-19 | UBD-20, UBD-21, UBD-40 |
| Protection of staff accounts | Staff personas | BR-ADM-008, BR-SEC-001 | BAC-23 | UBD-27 |
| Restricted access to sensitive business operations | PER-ADM-001 | BR-SEC-005, BR-SEC-008, BR-SEC-009 | BAC-23 | UBD-44, UBD-45 |
| Accountability for administrative changes | PER-ADM-001; all staff personas | BR-SEC-006, BR-SEC-007, BR-INV-013 | BAC-24 | — |

**Two expectations pull against each other.** A guest wants to look up an order easily, and also wants nobody else to be able to. How the two are balanced is undecided (UBD-16), and should be tested with customers (RA-03).

**Staff have trust expectations too.** A record of who did what protects honest staff as well as the business. Store Staff and Delivery Personnel in particular need a record showing that goods were handed over and cash passed on (BA-003 SOD-03).

---

## 23. Device and Usage Context

Each row is a **design consideration requiring validation**. No device usage figures are given, and no device type is claimed to be dominant among customers in Cambodia or among the business's staff. Which devices customers use is a research question (RA-01, RA-04). Which devices staff will use is a decision for the business (UBD-52).

| Context | Consideration | Personas most affected |
|---|---|---|
| Mobile browser | The storefront is a responsive web application (BA-001 Section 10). Every customer task should be completable on a small screen. | All customer personas |
| Desktop browser | Longer tasks, such as comparing products or entering many products, may be done at a computer. | PER-CUS-003; PER-ADM-002, PER-ADM-005 |
| Tablet browser | A tablet may be used at a counter or where stock is kept. | PER-ADM-003; PER-CND-001 |
| Different screen sizes | Layout should adapt, and Khmer text should remain readable at each size. | All |
| Variable network conditions | A slow or dropped connection during checkout or payment must not leave the customer unsure whether the order exists. | All customer personas; PER-CND-002 |
| Interrupted checkout sessions | A customer may leave and come back. What they find on return is undefined (RG-03). | PER-CUS-001, PER-CUS-002 |
| Shared workplace computers | Several staff may use one computer. Each person's actions must still be attributed to them. | All staff personas; PER-CND-001 |
| Repetitive operations | Staff repeat the same task many times. Small inefficiencies are multiplied. | PER-ADM-002, PER-ADM-003, PER-ADM-004 |
| Busy retail periods | Tasks done at the counter compete with serving customers in the store. | PER-CND-001; PER-ADM-004 |

Shared computers matter for more than convenience. BA-002 requires that actions be attributable to a named staff member (BR-INV-013, BR-SEC-006). If staff share a device and a sign-in, that requirement is defeated. How staff identify themselves on a shared device is to be settled with the functional requirements.

---

## 24. Persona Prioritization

### 24.1 Proposed Priorities for Release 1

Priorities are **proposed**. They reflect which personas the Release 1 design must satisfy, not the importance of the people.

| Persona | Priority | Essential for launch? | Operational impact | Further research needed | Depends on open decisions | Reason |
|---|---|---|---|---|---|---|
| PER-CUS-001 Quick Purchase Customer | Primary | Yes | — | High | UBD-16, UBD-11 | Represents the shortest route to an order, and guest checkout is a confirmed Must Have. |
| PER-CUS-003 Product Research and Comparison Customer | Primary | Yes | — | High | UBD-31, UBD-41, UBD-50 | Without sufficient product information, no customer reaches checkout. |
| PER-CUS-002 Returning Customer | Secondary | Partly | — | High | UBD-38 | Registration and registered checkout are confirmed, but several account needs are Should Have or later. Largely served by designing for the two primary customer personas. |
| PER-ADM-003 Inventory Manager | Primary | Yes | High | Medium | UBD-01, UBD-45 | Stock accuracy is the main launch risk (RSK-15). |
| PER-ADM-004 Order Manager | Primary | Yes | High | Medium | UBD-12, UBD-17 to UBD-19 | Every order passes through this role. |
| PER-ADM-005 Accountant | Primary | Yes | High | Medium | UBD-10, UBD-44, UBD-46 | Payment reconciliation and refund control are launch requirements. |
| PER-ADM-002 Platform Administrator | Primary | Yes | High before launch | Medium | UBD-50, UBD-41 | The catalog must exist, in two languages, before anything can be sold. |
| PER-ADM-001 Business Owner | Primary | Yes | Medium | High | UBD-30, UBD-27, UBD-43 | Holds the approvals and reviews that the launch controls depend on. |
| PER-ADM-006 Customer Support Representative | Secondary | Yes, in basic form | Medium | Medium | UBD-26, UBD-20, UBD-21 | Basic support is in Release 1 (DEC-25), but the role needs mainly to look up what other personas record. |
| PER-CND-001 Store and Pickup Staff | Conditional | The activity is; the persona may not be | High if the persona exists | High | UBD-01, UBD-47, UBD-17 | Pickup must work at launch. Who performs it on the platform is undecided. |
| PER-CND-002 Delivery Personnel | Conditional | The activity is; the persona may not be | Medium | High | UBD-12, UBD-19 | Delivery must work at launch. Whether the deliverer touches the platform is undecided. |

### 24.2 Summary

- **Essential for commercial launch:** all nine customer and dashboard personas, in at least basic form. The two conditional personas' *activities* are essential; whether the personas themselves interact with the platform is open.
- **Highest operational impact:** Inventory Manager, Order Manager, and Accountant. Their daily work determines whether stock, orders, and money stay correct.
- **Most in need of research:** the three customer personas, about whom nothing is known, and the Business Owner, on whom the staffing and decision questions depend.
- **Dependent on unresolved decisions:** both conditional personas, entirely; the Platform Administrator, on who owns content (UBD-50); the Accountant, on who approves refunds (UBD-44).
- **Can be deferred:** the account-centred needs of the Returning Customer that BA-002 places at Could Have or in Release 2, namely wishlist and reviews.

### 24.3 What Prioritization Does Not Imply

No persona implies its own dashboard or application. **One Administration Dashboard is expected to serve all staff personas**, each through the responsibilities and access the business approves. Because one employee may hold several roles, the dashboard must let one person move between them without the controls of BA-003 Section 16 being lost.

If research shows that two personas are always the same person in this business, they should be merged for design purposes while the underlying business roles stay distinct.

---

## 25. User Research and Validation Plan

### 25.1 Approach

The plan builds on the discovery and interview plan in BA-003 Section 21. Its interview questions (IQ-01 to IQ-60) and customer research questions (CQ-01 to CQ-10) are reused by reference and are not repeated. Twelve further questions specific to personas are added below (PQ-01 to PQ-12).

**No research has been carried out. No participants, interviews, or findings exist.** Methods are proposed; whether and how customer research is done is a decision for the business (UBD-53).

### 25.2 Additional Persona Research Questions

| ID | Question | For | Tests |
|---|---|---|---|
| PQ-01 | On which devices do customers expect to browse and to buy? | Customers | HYP-06, UBD-52 |
| PQ-02 | What kind of connection do customers usually have when they shop online? | Customers | RG-08 |
| PQ-03 | What would a customer expect to find if they left a purchase unfinished and came back? | Customers | RG-03 |
| PQ-04 | Do customers buy for themselves, for others, or for a business? | Customers | Section 9.4 |
| PQ-05 | Do customers look at products online before buying in the store, or the reverse? | Customers | HYP-09 |
| PQ-06 | What information would a customer need in order to trust an order placed as a guest? | Customers | HYP-10, HYP-11, UBD-16 |
| PQ-07 | Do any customers have difficulty reading small text, using a touch screen, or completing forms? | Customers | RG-01, UBD-51 |
| PQ-08 | Which devices will staff use for each task, and where will they be when they use them? | Staff | HYP-13, UBD-52 |
| PQ-09 | Do staff share computers or other devices at work? | Staff | Section 23 |
| PQ-10 | How comfortable is each staff member with the software they use today? | Staff | HYP-14 |
| PQ-11 | In which language do staff prefer to read and to type at work? | Staff | HYP-18, UBD-24 |
| PQ-12 | Which tasks do staff repeat most often, and which do they find most error-prone? | Staff | PP-13, PP-15 |

### 25.3 Customer Research

| ID | Research activity | Target persona | Objective | Questions | Related assumptions | Related decisions | Proposed method | Expected evidence | Criteria for updating the persona |
|---|---|---|---|---|---|---|---|---|---|
| RA-01 | Customer interviews | PER-CUS-001, PER-CUS-002, PER-CUS-003 | Learn customers' shopping goals, how they discover products, and their language, payment, delivery, pickup, and trust concerns. | CQ-01 to CQ-10; PQ-01, PQ-02, PQ-04, PQ-05, PQ-06 | HYP-01, HYP-03 to HYP-11 | UBD-11, UBD-13, UBD-14, UBD-25, UBD-53 | Conversations with people who buy, or might buy, from the business. | Recorded answers, in the customers' own words, with the number of people spoken to. | A persona's goal is confirmed if customers describe it unprompted. A persona is merged or dropped if no customer fits it. A new persona is added if a distinct goal appears repeatedly. |
| RA-02 | Review of existing customer contact | All customer personas | Learn what customers already ask, complain about, and buy. | IQ-48 to IQ-50, IQ-55, IQ-56 | HYP-04, HYP-11 | UBD-26, UBD-04 | Review of whatever record of enquiries and sales the business holds, if any (DISC-09, DISC-16). | A list of common enquiries and their frequency, if records exist. | Pain points are confirmed, reworded, or removed to match what customers actually raise. |
| RA-03 | Checkout expectations | PER-CUS-001, PER-CUS-002 | Learn what customers expect of checkout, registration, and guest order lookup. | CQ-07, CQ-09; PQ-03, PQ-06 | HYP-01, HYP-02, HYP-05, HYP-10 | UBD-16, UBD-15, UBD-54 | Walk-through of a checkout concept with customers, once a concept exists in a later phase. | Observed points of hesitation and questions asked. | Tasks and pain points of PER-CUS-001 are revised. RG-03 and RG-04 are confirmed as needs or closed. |
| RA-04 | Device and accessibility needs | All customer personas | Learn the devices, connections, and accessibility needs to design for. | PQ-01, PQ-02, PQ-07 | HYP-06 | UBD-51, UBD-52 | Questions within RA-01; later, usability testing on the devices customers name. | Devices and conditions named by customers; difficulties observed. | Usage context and accessibility needs in each persona are replaced with what was found. |

### 25.4 Staff Research

| ID | Research activity | Target persona | Objective | Questions | Related assumptions | Related decisions | Proposed method | Expected evidence | Criteria for updating the persona |
|---|---|---|---|---|---|---|---|---|---|
| RA-05 | Business Owner interview | PER-ADM-001 | Learn who the staff are, who holds which role, who decides, and how the Owner oversees the business. | IQ-01 to IQ-15; PQ-11 | HYP-12, HYP-17, HYP-18 | UBD-27, UBD-30, UBD-43, UBD-44, UBD-45, UBD-48 | Interview. | A list of staff and the roles each holds; the Owner's account of approvals and reviews. | Staff personas held by one person are identified. The Business Owner persona's tasks are revised to match the approvals actually retained. |
| RA-06 | Staff interviews by role | PER-ADM-002 to PER-ADM-006 | Learn existing daily workflows, challenges, information needs, repetitive tasks, exceptions, and existing systems. | IQ-16 to IQ-56; PQ-08 to PQ-12 | HYP-13, HYP-14, HYP-18 | UBD-02, UBD-24, UBD-46, UBD-50, UBD-52 | Interview with each role-holder. | Each person's description of their work; the tools and records they use. | Tasks, pain points, and information needs are rewritten from what staff describe. Assumptions the interviews contradict are removed. |
| RA-07 | Observation of store and stock work | PER-ADM-003, PER-CND-001 | See how goods are received, counted, sold in the store, and handed over, and where and when. | IQ-19, IQ-24, IQ-25, IQ-31 to IQ-33, IQ-57 to IQ-60; PQ-08, PQ-09 | HYP-13, HYP-15 | UBD-01, UBD-17, UBD-18, UBD-47 | Observation at the store and where stock is kept, with the Owner's agreement. | Notes of what was done, by whom, with what, and how long it took. | PER-CND-001 is confirmed as a platform user, or its tasks are moved to another persona. Usage context is replaced with what was observed. |
| RA-08 | Financial process review | PER-ADM-005 | Learn how money is recorded, reconciled, and refunded today, and how often. | IQ-36 to IQ-47 | HYP-16 | UBD-07 to UBD-10, UBD-22, UBD-23, UBD-44, UBD-46 | Interview with the Accountant; review of how a past period was reconciled, if the business agrees. | The steps the Accountant takes; the records used; the rhythm of the work. | The Accountant persona's usage context and tasks are revised. The refund approval boundary is confirmed or changed. |
| RA-09 | Delivery arrangement review | PER-CND-002, PER-ADM-004 | Learn whether and how the business delivers today, and how deliveries and cash are accounted for. | IQ-26 to IQ-30, IQ-34, IQ-35 | HYP-13 | UBD-12, UBD-13, UBD-19 | Interview with the Order Manager and, where the business delivers itself, with those who deliver. | A description of current delivery practice, or confirmation that there is none. | PER-CND-002 is confirmed, reassigned to a provider, or removed. |
| RA-10 | Training needs assessment | All staff personas | Learn what each role-holder will need in order to use the platform. | PQ-10, PQ-11, PQ-12; IQ-15 | HYP-14, HYP-18 | UBD-24, UBD-27 | Follows RA-05 and RA-06. | A list of training needs by role. | Accessibility and language needs of staff personas are revised. Input to BR-MIG-008. |

### 25.5 Order of Work

```mermaid
flowchart LR
    A[RA-05 Business Owner<br/>interview] --> B[RA-06 Staff interviews]
    A --> C[RA-07 Observation of<br/>store and stock work]
    A --> D[RA-08 Financial<br/>process review]
    A --> E[RA-09 Delivery<br/>arrangement review]
    A --> F[RA-02 Review of existing<br/>customer contact]
    F --> G[RA-01 Customer interviews]
    G --> H[RA-04 Device and<br/>accessibility needs]
    B --> I[RA-10 Training needs]
    G --> J[RA-03 Checkout expectations<br/>needs a concept from a later phase]
    B --> K[Revise the personas]
    C --> K
    D --> K
    E --> K
    H --> K
```

The Business Owner interview comes first because it establishes who the staff are and whether customer research will be done.

---

## 26. Persona Acceptance Criteria

A persona is **sufficiently validated for product design** when it meets all the criteria below. Until then it remains a hypothesis and should be labelled as one wherever it is used.

| ID | Criterion | Evidence required |
|---|---|---|
| PAC-01 | Its primary goal is supported by evidence from stakeholders or users. | Customers or role-holders have described the goal themselves (RA-01, RA-05, RA-06). |
| PAC-02 | Its important tasks are understood. | The tasks have been described or observed, not inferred. |
| PAC-03 | Its pain points have been investigated. | Each pain point is confirmed, reworded, or removed following research. |
| PAC-04 | Its relevant business requirements are traceable. | Every need maps to a requirement in BA-002 or to a recorded gap. |
| PAC-05 | Its responsibilities are consistent with approved business operations. | For staff personas, the role's responsibilities and boundaries have been approved (UBD-27). |
| PAC-06 | Its unresolved assumptions are documented. | Every remaining assumption is listed with its status. |
| PAC-07 | Its proposed system interactions are within approved scope. | The persona implies no application, interface, or capability the business has not approved. |

### 26.1 Current Status

| Persona | PAC-01 | PAC-02 | PAC-03 | PAC-04 | PAC-05 | PAC-06 | PAC-07 | Validated? |
|---|---|---|---|---|---|---|---|---|
| PER-CUS-001 Quick Purchase Customer | No | No | No | Yes | Yes | Yes | Yes | **No** |
| PER-CUS-002 Returning Customer | No | No | No | Yes | Yes | Yes | Yes | **No** |
| PER-CUS-003 Product Research and Comparison Customer | No | No | No | Yes | Yes | Yes | Yes | **No** |
| PER-ADM-001 Business Owner | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-ADM-002 Platform Administrator | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-ADM-003 Inventory Manager | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-ADM-004 Order Manager | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-ADM-005 Accountant | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-ADM-006 Customer Support Representative | No | No | No | Yes | No | Yes | Yes | **No** |
| PER-CND-001 Store and Pickup Staff | No | No | No | Yes | No | Yes | Not determinable | **No** |
| PER-CND-002 Delivery Personnel | No | No | No | Yes | No | Yes | Not determinable | **No** |

**No persona is validated.** The criteria met today are those that depend only on documentation: traceability, the listing of assumptions, and staying within approved scope. Those that depend on evidence or approval are not met by any persona.

For customer personas, PAC-05 is read as consistency with the confirmed business decisions, which holds. For the two conditional personas, PAC-07 is recorded as not yet determinable: their interaction is deliberately undecided, so no scope has been approved or exceeded.

---

## 27. Unresolved Decisions

No decision is resolved by this document. The 42 unresolved decisions of BA-002 and the 8 raised in BA-003 (UBD-43 to UBD-50) remain open and unchanged. Identifiers were checked against all three parent documents; UBD-50 was the highest in use.

### 27.1 Existing Decisions That Most Affect the Personas

| ID | Decision | Effect on personas |
|---|---|---|
| UBD-01 | Inventory synchronization with the physical store | Determines whether PER-CND-001 interacts with the platform, and the daily tasks of PER-ADM-003. |
| UBD-11 | Payment gateway selection | Determines what customers experience when paying online, and what PER-ADM-005 receives for reconciliation. |
| UBD-12 | Delivery provider selection | Determines whether PER-CND-002 exists as a platform user. |
| UBD-16 | Guest order verification | Determines the guest lookup experience for PER-CUS-001 and what PER-ADM-006 may disclose. |
| UBD-17 | Pickup verification | Determines what the customer must bring and what PER-CND-001 must check. |
| UBD-24 | Administration Dashboard languages | Determines the language needs of every staff persona. |
| UBD-25 | Notification channels | Determines which contact details customers must give. |
| UBD-27 | Staff responsibilities | Determines which staff personas are held by the same person. |
| UBD-30 | Decision-making authority | Determines who approves these personas and the research plan. |
| UBD-43 | Organizational structure | Determines how many distinct people the staff personas represent. |
| UBD-44 | Refund approval authority | Determines the boundary between PER-ADM-001, PER-ADM-005, and PER-ADM-006. |
| UBD-45 | Inventory adjustment authority | Determines the boundary between PER-ADM-003 and PER-ADM-001. |
| UBD-47 | Store staff responsibilities | Determines whether PER-CND-001 is a platform user and what its tasks are. |
| UBD-48 | Technical maintenance ownership | Determines whether technical personas are needed in later documentation. |
| UBD-50 | Storefront and bilingual content ownership | Determines who performs the content tasks attributed to PER-ADM-002, and who answers for the customer experience. |

### 27.2 Decisions Raised in This Document

These continue the numbering and use the classification of BA-002. They are **not yet in BA-002**; adding them is recommended at its next revision.

| ID | Decision | Classification | Why it is a decision and not a research question |
|---|---|---|---|
| UBD-51 | The accessibility target for the Customer Storefront and the Administration Dashboard. | Required before implementation | The business must choose and approve a target. It may also be constrained by law (UBD-29). |
| UBD-52 | Which devices staff will use for the Administration Dashboard, including at the store counter and where stock is kept, and whether devices are shared. | Required before implementation | The business provides the devices. Research informs the choice (PQ-08, PQ-09), but the business decides. |
| UBD-53 | Whether customer research will be carried out before design, by whom, and to what extent. | Required before implementation | A matter of budget and timing for the Business Owner. If it is not done, design proceeds on the assumptions of Section 14, and that should be an explicit choice. |
| UBD-54 | The default storefront language for a first-time visitor, and whether prices are shown in both currencies together or one at a time. | Required before implementation | A product decision. BA-002 Section 18 records the default language as undecided without an identifier. |

### 27.3 User Experience Questions and Where They Are Held

Most open user experience questions are **research questions**, answered by evidence, not by a decision. They are held as assumptions and research activities, not as new decisions.

| Question | Held as |
|---|---|
| Actual customer behavior | HYP-01 to HYP-11; RA-01, RA-02 |
| Customer device preferences | HYP-06; PQ-01; RA-04 |
| Customer language preferences | HYP-04, HYP-05; BA-003 CQ-01; RA-01 |
| Staff device requirements | HYP-13; PQ-08, PQ-09; UBD-52 |
| Staff digital literacy | HYP-14; PQ-10; RA-06, RA-10 |
| Accessibility needs | RG-01; PQ-07; RA-04; UBD-51 |
| Guest checkout expectations | HYP-01, HYP-10; BA-003 CQ-07; RA-03 |
| Customer trust concerns | HYP-11; BA-003 CQ-09; PQ-06; RA-01 |

---

## 28. Requirements Traceability Matrix

The matrix follows the chain: **Stakeholder → Persona → User Need → Business Requirement → User Scenario → Business Acceptance Criteria.** Identifiers are those of the parent documents. No identifiers for functional requirements, interfaces, data, or components have been created.

| Stakeholder | Persona | User needs | Business requirements | User scenarios | Acceptance criteria |
|---|---|---|---|---|---|
| STK-09 Customer | PER-CUS-001 | UN-01 to UN-06 | BR-CUS-002, BR-SAL-003, BR-CAT-009, BR-CAT-002, BR-SAL-008, BR-CUR-005, BR-SAL-009, BR-SAL-010, BR-SAL-007, BR-NOT-001, BR-CUS-008, BR-SEC-010 | SCN-C-02, SCN-C-04, SCN-C-06, SCN-C-07, SCN-C-08, SCN-C-09, SCN-C-10, SCN-C-11, SCN-C-12, SCN-C-13, SCN-C-14, SCN-C-16, SCN-C-17 | BAC-01, BAC-02, BAC-03, BAC-04, BAC-06, BAC-10, BAC-11, BAC-12, BAC-13, BAC-16, BAC-18, BAC-28 |
| STK-09 Customer | PER-CUS-002 | UN-07 to UN-11 | BR-CUS-001, BR-SAL-004, BR-CUS-006, BR-CUS-004, BR-ORD-004, BR-NOT-003, BR-CUS-010, BR-CUS-005, BR-CUS-011 | SCN-C-05, SCN-C-06, SCN-C-07, SCN-C-08, SCN-C-11, SCN-C-12, SCN-C-13, SCN-C-14, SCN-C-15 | BAC-05, BAC-06, BAC-10, BAC-11, BAC-12, BAC-13, BAC-16, BAC-18, BAC-19, BAC-28, BAC-33 |
| STK-09 Customer | PER-CUS-003 | UN-12 to UN-17 | BR-CAT-002, BR-CAT-009, BR-CAT-008, BR-CAT-006, BR-CAT-001, BR-CAT-003, BR-CAT-005, BR-CUS-012 | SCN-C-01, SCN-C-03, SCN-C-15, SCN-C-16, SCN-C-17 | BAC-01, BAC-02, BAC-03, BAC-19, BAC-33 |
| STK-01 Business Owner | PER-ADM-001 | UN-18 to UN-21 | BR-RPT-008, BR-RPT-001, BR-ADM-010, BR-RET-003, BR-SEC-005, BR-SEC-006, BR-SEC-007, BR-SEC-002 | SCN-S-05, SCN-S-13, SCN-S-14, SCN-S-15 | BAC-19, BAC-21, BAC-24, BAC-27 |
| STK-02 Administrator | PER-ADM-002 | UN-22 to UN-25 | BR-ADM-002, BR-CAT-007, BR-CAT-008, BR-LOC-004, BR-ADM-008, BR-SEC-001, BR-ADM-009 | SCN-S-01, SCN-S-02 | BAC-01, BAC-24 |
| STK-03 Inventory Manager | PER-ADM-003 | UN-26 to UN-31 | BR-INV-003, BR-INV-002, BR-INV-007, BR-SUP-002, BR-INV-008, BR-INV-006, BR-INV-009, BR-INV-010, BR-INV-011, BR-INV-012, BR-INV-014 | SCN-S-03, SCN-S-04, SCN-S-05 | BAC-20, BAC-21, BAC-22 |
| STK-04 Order Manager | PER-ADM-004 | UN-32 to UN-37 | BR-ORD-003, BR-ORD-010, BR-ADM-004, BR-ORD-004, BR-PAY-006, BR-FUL-003, BR-FUL-005, BR-FUL-008, BR-FUL-009, BR-ORD-005, BR-FUL-012, BR-FUL-013 | SCN-S-06, SCN-S-07, SCN-S-08, SCN-S-10, SCN-S-11 | BAC-13, BAC-15, BAC-16, BAC-17 |
| STK-05 Accountant | PER-ADM-005 | UN-38 to UN-42 | BR-PAY-004, BR-PAY-005, BR-PAY-010, BR-RPT-009, BR-PAY-012, BR-RET-004, BR-PAY-008, BR-RET-008, BR-CUR-007, BR-CUR-006, BR-CUR-003 | SCN-S-12, SCN-S-13 | BAC-19, BAC-26 |
| STK-06 Customer Support Representative | PER-ADM-006 | UN-43 to UN-45 | BR-ADM-007, BR-CUS-009, BR-CUS-008, BR-SEC-010, BR-RET-002, BR-ORD-005, BR-RET-001 | SCN-S-13 | BAC-19 |
| STK-10 Store Staff | PER-CND-001 | UN-46 to UN-49 | BR-FUL-008, BR-FUL-010, BR-FUL-011, BR-PAY-003, BR-PAY-012, BR-INV-014 | SCN-S-04, SCN-S-08, SCN-S-09, SCN-S-11 | BAC-16, BAC-17, BAC-22 |
| STK-07 Delivery Personnel | PER-CND-002 | UN-50 to UN-52 | BR-FUL-005, BR-FUL-007, BR-FUL-012, BR-PAY-012, BR-PAY-002 | SCN-S-07, SCN-S-10 | BAC-15, BAC-17 |

### 28.1 Traceability Check

| Check | Result |
|---|---|
| Personas with a unique identifier | 11 of 11 |
| Personas linked to a stakeholder defined in BA-001 or BA-003 | 11 of 11 |
| Personas with at least one user need and one scenario | 11 of 11 |
| Personas marked validated | None |
| User needs, each mapped to at least one existing business requirement | 52 |
| Jobs to be done, each linked to a persona and to business requirements | 25 |
| Scenarios (customer and staff) | 17 and 15 |
| Scenario acceptance criteria consistent with the BA-002 traceability matrix | 32 of 32 |
| Journey summaries | 10 |
| Distinct business requirements cited, all found in BA-002 | 127 of 168 |
| Distinct acceptance criteria cited, all found in BA-002 | 28 of 34 |
| Distinct unresolved decisions cited, all found in BA-002 or BA-003 or defined in Section 27.2 | 46 |
| Distinct BA-001 and stakeholder identifiers cited, all found in the parent documents | 36 |
| New unresolved decision identifiers checked for collision with the parent documents | UBD-51 to UBD-54; no collision |
| Identifiers created for functional requirements, interfaces, data, or components | None |
| Unresolved decisions marked resolved by this document | None |

---

## 29. Glossary

Terms defined in BA-002 Section 32 and BA-003 Section 27 keep their meaning. The following are added.

| Term | Meaning |
|---|---|
| Behavioral archetype | A pattern of goals and behavior that several users may share. Used here in place of a demographic profile. |
| Behavioral assumption | A belief about how users behave that has not been tested. |
| Conditional persona | A persona whose interaction with the platform is not confirmed. |
| Hypothesis-based persona | A persona built from reasoning and business context, without user research. |
| Interaction mode | A way of using the storefront that any customer may adopt, such as guest checkout. |
| Job to be done | A statement of what a user is trying to achieve in a situation, and why. |
| Journey summary | A short account of the steps a user takes toward a goal. |
| Pain point | Something that makes a task harder or stops it. Here, always a hypothesis. |
| Persona | A description of a kind of user by goals, tasks, and needs. |
| Primary persona | A persona whose needs the design must fully satisfy. |
| Requirement gap | A possible user need that no existing business requirement clearly covers. |
| Scenario | A short hypothetical situation in which a persona uses the platform. |
| Secondary persona | A persona largely served by designing for a primary persona. |
| Validated | Supported by evidence from users or stakeholders. No persona in this document is validated. |

---

## 30. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Research and Review | Initial hypothesis-based personas, derived from BA-001 Version 1.1, BA-002 Version 1.0, and BA-003 Version 1.0. Adds eleven personas, eight proposed requirement gaps (RG-01 to RG-08), and four unresolved decisions (UBD-51 to UBD-54). No research has been carried out. |
