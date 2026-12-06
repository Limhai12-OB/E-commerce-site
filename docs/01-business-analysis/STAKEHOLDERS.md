# Stakeholder Analysis — Commercial E-commerce Platform

## 1. Document Information

| Field | Value |
|---|---|
| Document ID | BA-003 |
| Document Title | Stakeholder Analysis |
| Version | 1.0 |
| Status | Draft — Pending Review |
| Parent Documents | BA-001 Business Overview, Version 1.1 — [`BUSINESS_OVERVIEW.md`](BUSINESS_OVERVIEW.md); BA-002 Business Requirements Document, Version 1.0 — [`BUSINESS_REQUIREMENTS.md`](BUSINESS_REQUIREMENTS.md) |
| Project Type | Commercial E-commerce Platform |
| Initial Market | Cambodia |
| Date Prepared | 2026-12-06 |
| Prepared By | Business Analysis |
| Reviewers / Approvers | TBD — not yet established (UBD-30) |
| File Location | `docs/01-business-analysis/STAKEHOLDERS.md` |
| Next Planned Document | `docs/01-business-analysis/USER_PERSONAS.md` (not yet started) |

### 1.1 Labels Used in This Document

The labels of BA-001 Section 1.2 apply: **Confirmed**, **Proposed**, **Assumption**, **TBD**, and **Resolved**. For stakeholders, three statuses are used.

| Status | Meaning |
|---|---|
| **Confirmed** | The stakeholder role is recorded in BA-001 as part of the established business context. |
| **Proposed** | The stakeholder was identified in this document. It needs business approval before it is relied on. |
| **Pending Decision** | Whether the stakeholder exists, or who it is, depends on an unresolved business decision. |

**Everything this document says about who does what is Proposed.** The roles STK-01 to STK-09 are confirmed as preliminary business roles. Their responsibilities, authority, and ownership as set out here are proposals for the business to approve. No actual employee, organizational structure, staffing level, or contact detail is known, and none has been invented.

### 1.2 Reference Identifiers

Identifiers from BA-001 and BA-002 are used unchanged. This document adds the following.

| Prefix | Item | Section |
|---|---|---|
| `STK-10` to `STK-16` | Additional stakeholders, continuing the BA-001 numbering | [5](#5-stakeholder-identification) |
| `ACT-` | Business activity in the responsibility and RACI matrices | [13](#13-business-responsibility-matrix) |
| `DA-` | Business decision and its proposed authority | [15](#15-business-decision-authority) |
| `SOD-` | Separation-of-duties concern | [16](#16-role-boundaries-and-separation-of-duties) |
| `OWN-` | Requirement ownership finding | [18](#18-business-requirement-ownership) |
| `ENG-` | Stakeholder engagement activity | [20](#20-stakeholder-communication-plan) |
| `IQ-` | Interview question; `CQ-` customer research question | [21](#21-stakeholder-discovery-and-interview-plan) |
| `SCF-` | Potential stakeholder conflict | [22](#22-stakeholder-conflicts-and-resolution) |
| `SRK-` | Stakeholder risk | [23](#23-stakeholder-risks) |
| `UBD-43` to `UBD-50` | Unresolved decisions raised here, continuing the BA-002 numbering | [25](#25-unresolved-decisions) |

---

## 2. Table of Contents

1. [Document Information](#1-document-information)
2. [Table of Contents](#2-table-of-contents)
3. [Executive Summary](#3-executive-summary)
4. [Document Purpose](#4-document-purpose)
5. [Stakeholder Identification](#5-stakeholder-identification)
6. [Stakeholder Classification](#6-stakeholder-classification)
7. [Stakeholder Register](#7-stakeholder-register)
8. [Detailed Stakeholder Profiles](#8-detailed-stakeholder-profiles)
9. [Stakeholder Needs and Expectations](#9-stakeholder-needs-and-expectations)
10. [Stakeholder Responsibilities](#10-stakeholder-responsibilities)
11. [Stakeholder Influence and Interest Analysis](#11-stakeholder-influence-and-interest-analysis)
12. [Stakeholder Relationship Map](#12-stakeholder-relationship-map)
13. [Business Responsibility Matrix](#13-business-responsibility-matrix)
14. [RACI Matrix](#14-raci-matrix)
15. [Business Decision Authority](#15-business-decision-authority)
16. [Role Boundaries and Separation of Duties](#16-role-boundaries-and-separation-of-duties)
17. [Business Process Ownership](#17-business-process-ownership)
18. [Business Requirement Ownership](#18-business-requirement-ownership)
19. [External Stakeholder Dependencies](#19-external-stakeholder-dependencies)
20. [Stakeholder Communication Plan](#20-stakeholder-communication-plan)
21. [Stakeholder Discovery and Interview Plan](#21-stakeholder-discovery-and-interview-plan)
22. [Stakeholder Conflicts and Resolution](#22-stakeholder-conflicts-and-resolution)
23. [Stakeholder Risks](#23-stakeholder-risks)
24. [Stakeholder Acceptance Responsibilities](#24-stakeholder-acceptance-responsibilities)
25. [Unresolved Decisions](#25-unresolved-decisions)
26. [Traceability Matrix](#26-traceability-matrix)
27. [Glossary](#27-glossary)
28. [Document Revision History](#28-document-revision-history)

---

## 3. Executive Summary

This document identifies who is involved in the platform, what each party needs from it, who is proposed to do and decide what, and what must still be found out about the existing business.

**Stakeholders.** Sixteen stakeholders are identified. Nine are the roles already recorded in BA-001 (STK-01 to STK-09), kept with their identifiers. Seven are added: Store Staff, the Payment Gateway Provider, a Third-Party Delivery Provider, the Software Development Team, Platform Operations and Maintenance, Legal and Regulatory Authorities, and the Project Owner. Each addition is Proposed or Pending Decision.

**Roles are not people.** The nine business roles describe responsibilities. In a small retail business one person may hold several of them. How many people there are, and who holds which role, is not known (UBD-27, UBD-43). The analysis is therefore written so that it still works when roles are combined, and it names the control that should apply when they are.

**Five findings matter most.**

1. **Decision authority is not established.** BA-001 records decisions approved by "the project owner" and assigns approvals to the Business Owner (STK-01). Whether these are the same person is not stated. A decision-making model is proposed in [Section 15](#15-business-decision-authority). UBD-30 stays open until the business confirms it.
2. **Store staff are the missing role.** Staff at the physical store hand over pickup orders, take payment at pickup, and sell the stock that the platform also offers online. They had no stakeholder identifier. STK-10 is proposed. What they do on the platform depends on the launch-critical decision on store stock (UBD-01).
3. **Three requirement owners control themselves.** In BA-002 the Accountant owns both making refunds and preventing unauthorized refunds; the Inventory Manager owns both making and preventing unauthorized stock adjustments; and the Administrator owns the audit record of the Administrator's own actions. Changes are recommended in [Section 18](#18-business-requirement-ownership). BA-002 has not been modified.
4. **Nobody owns the storefront or the catalog content.** No role is responsible for the customer's experience of the storefront, or for writing and translating product information in Khmer and English (UBD-50).
5. **Nothing is yet known about the people.** Every responsibility here is a proposal to be tested in discovery. [Section 21](#21-stakeholder-discovery-and-interview-plan) gives 70 interview and research questions linked to the items they would resolve.

This document does not authorize implementation, does not define system permissions, and does not resolve any open decision.

---

## 4. Document Purpose

This document establishes a practical understanding of the people, business roles, external organizations, and decision-making authorities involved in the platform.

| This document does | This document does not |
|---|---|
| Identify and classify stakeholders | Describe individual users or personas |
| Propose business responsibilities and accountability | Define system roles or permissions |
| Propose who decides and who approves | Decide any open business policy |
| Identify duties that should be separated | Set approval thresholds or limits |
| Review who should own each business requirement | Change BA-001 or BA-002 |
| Plan the discovery of the existing business | Report findings from interviews; none have been held |

It supports the later work on user personas, business rules, functional requirements, use cases, role-based access control, workflow design, Administration Dashboard design, operational procedures, and business acceptance testing.

**Business responsibility is not system permission.** A statement here that a role is responsible for an activity says who answers for it in the business. It does not say what that role may do in the Administration Dashboard. Permissions will be derived later, from approved responsibilities.

---

## 5. Stakeholder Identification

### 5.1 Existing Stakeholders

The nine stakeholders of BA-001 Section 9 are preserved without change to their identifiers.

| ID | Stakeholder | Source |
|---|---|---|
| STK-01 | Business Owner | BA-001 Section 9 |
| STK-02 | Administrator | BA-001 Section 9 |
| STK-03 | Inventory Manager | BA-001 Section 9 |
| STK-04 | Order Manager | BA-001 Section 9 |
| STK-05 | Accountant | BA-001 Section 9 |
| STK-06 | Customer Support Representative | BA-001 Section 9 |
| STK-07 | Delivery Personnel | BA-001 Section 9 |
| STK-08 | Supplier | BA-001 Section 9 |
| STK-09 | Customer | BA-001 Section 9 |

### 5.2 Additional Stakeholders Evaluated

| Group evaluated | Outcome | Reason |
|---|---|---|
| Physical retail staff | **Added as STK-10 Store Staff** (Proposed) | Physical store sales exist (DEC-14) and may draw on the same stock (ASM-10). Store staff are named in BA-001 Section 9.2 and WF-03 but had no identifier. |
| Pickup or fulfillment staff | **Covered by STK-10** for pickup handover. Not added separately for picking and packing. | In-store pickup is handled by staff at the store (BA-001 Section 9.2). Picking and packing are activities within the Order Manager's function; who performs them is unknown (UBD-27). A separate identifier is not justified until the organization is known. |
| Payment gateway provider | **Added as STK-11** (Pending Decision) | Online payment is confirmed (DEC-12, DEC-13), so a provider is required. Its identity is undecided (UBD-11). |
| Third-party delivery provider | **Added as STK-12** (Pending Decision) | Under consideration only. Whether one is used is undecided (UBD-12). |
| Business management representatives | **Not added** | Nothing indicates that the business has managers other than the Business Owner. A delegate of the Business Owner is provided for in the decision model ([Section 15](#15-business-decision-authority)). To be revisited once the organization is known (UBD-43). |
| Software development team | **Added as STK-13** (Proposed) | The team builds the platform from these documents and takes part in data migration and staff training. |
| System maintenance and infrastructure personnel | **Added as STK-14 Platform Operations and Maintenance** (Proposed) | Someone must keep the platform running after launch (BR-MIG-010). Who does so is undecided (UBD-48). |
| Legal and regulatory authorities | **Added as STK-15** (Proposed) | The business must comply with applicable law (CON-09). Which authorities and obligations apply has not been identified (UBD-29). |
| Project Owner | **Added as STK-16** (Pending Decision) | BA-001 records decisions approved by "the project owner". The relationship of that party to the Business Owner is not established (UBD-30). |
| Notification service provider | **Not added.** Recorded as an external dependency. | Depends on the channels chosen (UBD-25). It is a supplier of a service rather than a party with its own interest in the outcome. See [Section 19](#19-external-stakeholder-dependencies). |
| Legal and tax advisers | **Not added.** Recorded as an external dependency. | Needed to identify obligations (DEP-08), but engaged by the business and not affected by the platform. |

### 5.3 Stakeholders in Total

Sixteen stakeholders: nine confirmed roles and seven additions.

---

## 6. Stakeholder Classification

### 6.1 Classification Scheme

| Class | Meaning |
|---|---|
| **Business stakeholder** | Holds a business role in the retail business and has a business interest in the outcome. |
| **Direct system user** | Uses the Customer Storefront or the Administration Dashboard. |
| **External service provider** | An outside organization whose service the business relies on. |
| **Technical stakeholder** | Builds or runs the platform. |
| **Regulatory stakeholder** | Sets or enforces rules the business must follow. |

A stakeholder may fall into more than one class. Not every stakeholder needs a system account or access to the Administration Dashboard.

### 6.2 Classification

| ID | Stakeholder | Internal or external | Class | System interaction | Account needed? |
|---|---|---|---|---|---|
| STK-01 | Business Owner | Internal | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes (proposed) |
| STK-02 | Administrator | Internal | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes |
| STK-03 | Inventory Manager | Internal | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes |
| STK-04 | Order Manager | Internal | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes |
| STK-05 | Accountant | Internal, or an external adviser — not known | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes (proposed) |
| STK-06 | Customer Support Representative | Internal | Business stakeholder; direct system user | Direct — Administration Dashboard | Yes |
| STK-07 | Delivery Personnel | Internal or external — TBD | Business stakeholder | Not decided (UBD-12) | Not decided. No dedicated application or account is assumed. |
| STK-08 | Supplier | External | Business stakeholder | None | No. No supplier portal is planned. |
| STK-09 | Customer | External | Business stakeholder; direct system user | Direct — Customer Storefront | Optional: guests have none (DEC-10) |
| STK-10 | Store Staff | Internal | Business stakeholder; possibly direct system user | Depends on UBD-01 and UBD-47 | Not decided |
| STK-11 | Payment Gateway Provider | External | External service provider | Indirect — its service is used by the platform | No |
| STK-12 | Third-Party Delivery Provider | External | External service provider | Indirect or none (UBD-12) | No |
| STK-13 | Software Development Team | Not known | Technical stakeholder | Builds the platform; no business role in it | Not for business operation |
| STK-14 | Platform Operations and Maintenance | Not known | Technical stakeholder | Runs the platform | Not for business operation |
| STK-15 | Legal and Regulatory Authorities | External | Regulatory stakeholder | None | No |
| STK-16 | Project Owner | Not known | Business stakeholder | None assumed | Not decided (UBD-30) |

---

## 7. Stakeholder Register

Influence is a **proposed** judgement of how much the stakeholder shapes decisions about the platform. It is not a researched fact. Related requirements are cited by BA-002 category, or by identifier where few apply.

| Stakeholder ID | Stakeholder Name | Classification | Description | Business Interest | Influence (proposed) | Responsibilities | System Interaction | Related Requirements | Target Release | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| STK-01 | Business Owner | Internal; business | Owns and directs the retail business. | A viable online channel, launched safely, with control over stock and money. | High | Direction, policy, scope, approvals, launch decision. | Direct | BR-CUR-001, BR-CUR-002, BR-INV-014, BR-MIG, BR-RPT-001, BR-RPT-008, BR-SEC-002, BR-SEC-003 | R1 | Confirmed |
| STK-02 | Administrator | Internal; business | Looks after the platform for the business from day to day. | A secure, orderly platform that staff can use. | Medium | Catalog and settings administration, staff accounts, access administration. | Direct | BR-ADM, BR-CAT, BR-SEC-001, BR-SEC-005 to BR-SEC-007 | R1 | Confirmed |
| STK-03 | Inventory Manager | Internal; business | Answers for the stock the business holds. | Stock records that match reality and can be explained. | Medium | Stock accuracy, receiving, adjustment, reconciliation, damaged and returned goods. | Direct | BR-INV, BR-SUP, BR-RET-005, BR-RET-006, BR-MIG-002, BR-MIG-005, BR-MIG-006 | R1; supplier and procurement work in R2 | Confirmed |
| STK-04 | Order Manager | Internal; business | Sees each order through to delivery or collection. | Orders that move without being lost or held up. | Medium | Order review and progress, delivery and pickup coordination, cancellation, exceptions. | Direct | BR-ORD, BR-FUL, BR-SAL-009 | R1 | Confirmed |
| STK-05 | Accountant | Internal or external adviser; business | Keeps the business's financial records. | Complete, exact, reconcilable records in the right currency. | Medium | Reconciliation, refund oversight, exchange rate application, financial reporting, tax and invoice coordination. | Direct | BR-PAY, BR-CUR, BR-RET-003, BR-RET-004, BR-RPT-003, BR-RPT-009 | R1 | Confirmed |
| STK-06 | Customer Support Representative | Internal; business | First point of contact for customers who need help. | The means to help customers quickly and consistently. | Low | Enquiries, order assistance, complaints, cancellation and return requests, escalation. | Direct | BR-CUS-009, BR-NOT, BR-RET-001, BR-RET-002, BR-ADM-007 | R1 | Confirmed |
| STK-07 | Delivery Personnel | Internal or external; business | Takes orders to customers and collects cash where due. | Clear assignments and a simple way to confirm delivery and account for cash. | Low | Collection of parcels, delivery, confirmation, cash collection and handover, reporting failures. | Not decided | BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-PAY-002, BR-PAY-012 | R1 | Confirmed as a role; arrangement Pending Decision (UBD-12) |
| STK-08 | Supplier | External; business | Supplies products to the business. | Accurate receiving and a dependable relationship. | Low | Supplying goods; resolving quantity and quality discrepancies. | None | BR-INV-007, BR-SUP | R1 for goods receiving; R2 for supplier and procurement records | Confirmed |
| STK-09 | Customer | External; business | Buys from the business online, as a guest or a registered customer. | Correct prices and availability, convenient checkout, reliable fulfillment, privacy. | Low individually; high collectively | Giving accurate details; paying; receiving or collecting. | Direct | BR-CAT, BR-CUS, BR-SAL, BR-LOC, BR-NOT | R1 | Confirmed |
| STK-10 | Store Staff | Internal; business | Staff at the physical store. They serve walk-in customers outside the platform and hand over pickup orders. | A clear, quick procedure that does not disrupt serving customers in the store. | Low | Pickup handover and verification, payment at pickup, and a part in keeping store and online stock in step. | Depends on UBD-01, UBD-47 | BR-FUL-008 to BR-FUL-011, BR-FUL-013, BR-PAY-003, BR-PAY-012, BR-INV-014 | R1 | Proposed |
| STK-11 | Payment Gateway Provider | External; service provider | Processes online payments for the business. | A compliant, working commercial relationship. | Medium | Processing and confirming payments and refunds; settlement. | Indirect | BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-PAY-010 | R1 | Pending Decision (UBD-11) |
| STK-12 | Third-Party Delivery Provider | External; service provider | May deliver orders for the business. | Clear instructions and payment for its service. | Low to medium | Delivery, confirmation, and cash handling where agreed. | Indirect or none | BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-FUL-014 | R1 if used; integration in R2 | Pending Decision (UBD-12) |
| STK-13 | Software Development Team | Technical | Builds the platform. | Clear, stable, approved requirements. | Medium | Building to approved requirements; supporting data loading and training. | Builds the platform | All, as the basis of what is built; BR-MIG-004, BR-MIG-008 | R1 onwards | Proposed |
| STK-14 | Platform Operations and Maintenance | Technical | Keeps the platform available and corrects faults after launch. | Clear responsibility and a way to receive and track problems. | Low | Running the platform; responding to problems. | Runs the platform | BR-MIG-010 | R1 onwards | Proposed; who performs it is Pending Decision (UBD-48) |
| STK-15 | Legal and Regulatory Authorities | Regulatory | Set and enforce the rules the business must follow. | Compliance. | High, through the obligations they impose | None within the platform. | None | BR-CUS-005, BR-SEC-003, BR-RET-002, BR-SAL-008 | R1 | Proposed; obligations not identified (UBD-29) |
| STK-16 | Project Owner | Business | The party that has approved the project's decisions so far. | A platform delivered as approved. | High | Approving project decisions and documents, to the extent the business confirms. | None assumed | BR-MIG-009 | R1 | Pending Decision (UBD-30) |

---

## 8. Detailed Stakeholder Profiles

Profiles describe each role as it is **expected to work once the platform is in use**. They are proposals. They are not descriptions of how anyone works today, which is not known. "Daily operational activities" in particular are expected activities, to be checked in discovery.

### 8.1 STK-01 — Business Owner

| Aspect | Detail |
|---|---|
| Role overview | Owns and directs the retail business. Holds final authority over its policies, money, and people, unless the business establishes otherwise (UBD-30). |
| Business objectives | All of OBJ-01 to OBJ-08; most directly OBJ-01, OBJ-07, and OBJ-08. |
| Primary responsibilities | Business strategy; scope approval; pricing policy; commercial policies on delivery, cancellation, returns, and refunds; financial oversight; business performance; assigning staff responsibilities; approving the commercial launch; major business decisions. |
| Business needs | Trustworthy information on sales, stock, and money. Confidence that staff can do only what they should. A launch that does not damage the existing business. |
| Expected outcomes | An online channel that trades safely alongside the store, with policies the Business Owner has approved. |
| Daily operational activities | Reviewing business performance and exceptions. Approving items reserved to the Business Owner, such as refunds and privileged access, where not delegated. Reviewing audit records periodically. |
| Information requirements | Sales, orders, payments, refunds, stock position, exceptions, and audit records (BR-RPT-001, BR-RPT-008, BR-ADM-010, BR-SEC-006). |
| Decisions they may need to make | The decisions in [Section 15](#15-business-decision-authority), including how store stock is kept in step (UBD-01), the payment provider (UBD-11), and policies (UBD-20, UBD-21, UBD-40). |
| Dependencies on other stakeholders | The Accountant for financial facts; the Inventory Manager for stock facts; advisers for legal and tax matters (DEP-08); the Project Owner, if a different party (UBD-30). |
| Potential operational challenges | Many open decisions fall to one person. Time for the platform competes with running the store. |
| Relevant business requirements | BR-INV-014, BR-CUR-001, BR-CUR-002, BR-SEC-002, BR-SEC-003, BR-MIG-001, BR-MIG-007, BR-MIG-009, BR-RPT-001, BR-RPT-008. |
| Proposed system interactions | Direct user of the Administration Dashboard for oversight, reports, approvals, and audit review. |
| Risks associated with the role | Decisions stall (SRK-01). Approval reserved to one person becomes a bottleneck or is bypassed (SRK-03). |
| Unresolved responsibilities | Whether the Business Owner is the formal approver (UBD-30). Which approvals are delegated, and to whom (UBD-27, UBD-44, UBD-45). |

### 8.2 STK-02 — Administrator

| Aspect | Detail |
|---|---|
| Role overview | Looks after the platform for the business: its catalog, settings, and staff accounts. An administrative role, not an authority over money or stock. |
| Business objectives | OBJ-06; supports OBJ-01. |
| Primary responsibilities | Platform administration; product catalog administration; staff account administration; business settings; operational configuration; administering access that has been approved. |
| Business needs | Clear instructions on who is to have which access. A catalog that can be maintained without technical help. |
| Expected outcomes | Products are published correctly; staff have the access approved for them and no more. |
| Daily operational activities | Creating and updating products; publishing; maintaining settings; adding and removing staff accounts as approved. |
| Information requirements | Product information in both languages; approved access decisions; the record of changes to products, prices, and settings. |
| Decisions they may need to make | Whether a product is ready to publish, against the agreed minimum (UBD-41). |
| Dependencies on other stakeholders | The Business Owner for prices and access approvals; the Inventory Manager for SKUs and stock readiness; whoever supplies product content (UBD-50). |
| Potential operational challenges | Keeping content complete in two languages. Being asked to make changes that belong to another role. |
| Relevant business requirements | BR-ADM-001, BR-ADM-002, BR-ADM-008, BR-ADM-009, BR-CAT-001 to BR-CAT-003, BR-CAT-006 to BR-CAT-009, BR-SEC-001, BR-SEC-005 to BR-SEC-007, BR-LOC-004, BR-LOC-009. |
| Proposed system interactions | Direct user of the Administration Dashboard. |
| Risks associated with the role | Broad access makes this the role most able to bypass controls (SOD-06, SOD-07). |
| Unresolved responsibilities | **The Administrator is not proposed to hold authority over refunds, stock adjustments, or prices.** Whether the business wants otherwise is for it to decide (UBD-27). Whether the Administrator also writes catalog content (UBD-50). Whether the role reviews audit records, which is not recommended (SOD-07). |

### 8.3 STK-03 — Inventory Manager

| Aspect | Detail |
|---|---|
| Role overview | Answers for the stock the business holds for online sale at the single inventory location (DEC-05). |
| Business objectives | OBJ-03; supports OBJ-06 and OBJ-07. |
| Primary responsibilities | Inventory accuracy; product stock; goods receiving; stock movements; inventory adjustments; inventory reconciliation; damaged products; returned products; low-stock monitoring; coordination of physical store stock with online stock. |
| Business needs | One reliable stock figure per SKU. A record of why stock changed. An agreed way to account for store sales. |
| Expected outcomes | The platform never offers stock that is not there, and every change can be explained. |
| Daily operational activities | Receiving and verifying goods; recording adjustments with reasons; setting aside damaged and returned goods; watching low stock; reflecting store sales by the approved method; counting and reconciling. |
| Information requirements | Stock held, reserved, and available; movement history; low-stock list; differences found at count (BR-RPT-004, BR-RPT-005). |
| Decisions they may need to make | Whether received goods are accepted; whether returned goods are fit for resale; when a count is needed. |
| Dependencies on other stakeholders | Store Staff for what was sold in the store; Suppliers for deliveries; the Order Manager for shortfalls found at picking; the Business Owner for approval of differences. |
| Potential operational challenges | Store sales between updates make the online figure wrong (RSK-15). Existing identifiers may be missing or duplicated (RSK-18). |
| Relevant business requirements | BR-INV-001 to BR-INV-013, BR-SUP-001 to BR-SUP-004, BR-SUP-006, BR-SUP-007, BR-RET-005, BR-RET-006, BR-CAT-004, BR-CAT-005, BR-MIG-002, BR-MIG-005, BR-MIG-006. |
| Proposed system interactions | Direct user of the Administration Dashboard. |
| Risks associated with the role | The person who adjusts stock can conceal loss (SOD-04). |
| Unresolved responsibilities | Who approves adjustments (UBD-45). The role's part in keeping store stock in step, which differs by approach (UBD-01, [Section 13.3](#133-physical-retail-inventory-coordination)). |

### 8.4 STK-04 — Order Manager

| Aspect | Detail |
|---|---|
| Role overview | Sees each online order through from confirmation to delivery or collection. |
| Business objectives | OBJ-05; supports OBJ-01. |
| Primary responsibilities | Order review; order processing; order preparation; delivery coordination; pickup coordination; order cancellation; fulfillment exceptions; order completion. |
| Business needs | A clear view of what each order is waiting for. Procedures for failed deliveries and uncollected orders. |
| Expected outcomes | Every confirmed order ends as delivered, collected, or cancelled. None is left without an outcome. |
| Daily operational activities | Reviewing new orders; arranging picking and packing; assigning deliveries; marking pickup orders ready; cancelling under the policy; resolving exceptions. |
| Information requirements | Orders by stage; orders needing attention; delivery progress; uncollected orders (BR-RPT-002, BR-RPT-007). |
| Decisions they may need to make | Whether an order may be cancelled under the policy; how an exception is resolved under the approved procedure. |
| Dependencies on other stakeholders | The Inventory Manager for stock; Delivery Personnel or a delivery provider; Store Staff for pickup; the Accountant for payment position; Customer Support for customer contact. |
| Potential operational challenges | Unreachable customers; refused cash-on-delivery orders; uncollected unpaid pickup orders (RSK-05, RSK-19). |
| Relevant business requirements | BR-ORD-001 to BR-ORD-006, BR-ORD-008 to BR-ORD-010, BR-FUL-001 to BR-FUL-014, BR-SAL-009, BR-ADM-004, BR-ADM-006, BR-NOT-008. |
| Proposed system interactions | Direct user of the Administration Dashboard. |
| Risks associated with the role | Accountable for cash collected by others before it reaches the Accountant (SOD-03). |
| Unresolved responsibilities | Who picks and packs (UBD-27). Whether the role directs Store Staff for pickup (UBD-47). Failed delivery and uncollected order procedures (UBD-18, UBD-19). |

### 8.5 STK-05 — Accountant

| Aspect | Detail |
|---|---|
| Role overview | Keeps the business's financial records and checks that money received and refunded agrees with orders. Whether this is an employee or an outside adviser is not known (UBD-46). |
| Business objectives | OBJ-04; supports OBJ-06 and OBJ-07. |
| Primary responsibilities | Payment reconciliation; financial reporting; refund oversight and processing; applying the exchange rate policy; cash-on-delivery reconciliation; pay-at-pickup reconciliation; purchase cost records; tax and invoice coordination. |
| Business needs | Every payment and refund tied to an order, with its currency and origin. Reports that reconcile without rebuilding figures by hand. |
| Expected outcomes | Payments by all three routes, in both currencies, agree with orders, and differences are found promptly. |
| Daily operational activities | Checking online payments against orders; comparing cash collected with cash handed over; processing approved refunds; keeping the exchange rate current under the policy; preparing financial reports. |
| Information requirements | Payments by method and currency; refunds with reasons; unmatched items; the exchange rate history (BR-RPT-003, BR-RPT-006, BR-RPT-009). |
| Decisions they may need to make | How a reconciliation difference is treated; when the rate is updated under the policy. |
| Dependencies on other stakeholders | The Payment Gateway Provider for settlement information; Delivery Personnel and Store Staff for cash handed over; the Business Owner for refund approval and policy; advisers for tax. |
| Potential operational challenges | Three payment routes in two currencies. Settlement currency not yet known (UBD-10). |
| Relevant business requirements | BR-PAY-001 to BR-PAY-012, BR-CUR-003, BR-CUR-004, BR-CUR-006 to BR-CUR-009, BR-RET-003, BR-RET-004, BR-RET-007, BR-RET-008, BR-SEC-004, BR-SEC-008, BR-RPT-003, BR-RPT-006, BR-RPT-009, BR-SUP-005. |
| Proposed system interactions | Direct user of the Administration Dashboard for payments, refunds, and financial reports. |
| Risks associated with the role | Recording, refunding, and reconciling money all sit with one role (SOD-01, SOD-02). |
| Unresolved responsibilities | Who approves refunds (UBD-44). Whether the role is in-house and how often reconciliation is done (UBD-46). Tax and invoice duties (UBD-22, UBD-23). |

### 8.6 STK-06 — Customer Support Representative

| Aspect | Detail |
|---|---|
| Role overview | The first point of contact for customers who need help with an order. |
| Business objectives | OBJ-05; supports OBJ-01. |
| Primary responsibilities | Customer enquiries; order assistance; delivery and pickup assistance; customer complaints; taking cancellation requests; taking return and refund requests; escalating operational issues. |
| Business needs | To find a customer and order quickly, for guests as well as registered customers. Clear policies to apply. |
| Expected outcomes | Each enquiry is answered, and its outcome is recorded. |
| Daily operational activities | Answering enquiries; looking up orders; recording requests and outcomes; passing matters to the Order Manager or Accountant; telling the customer the result. |
| Information requirements | Order, payment, and fulfillment state; the customer's contact details; the published policies. |
| Decisions they may need to make | Whether a request falls within the published policy, before it is passed on. |
| Dependencies on other stakeholders | The Order Manager for cancellations and fulfillment problems; the Accountant for refunds; the Business Owner for policy. |
| Potential operational challenges | Support channels are undecided (UBD-26). Policies are undecided (UBD-20, UBD-21, UBD-40). |
| Relevant business requirements | BR-CUS-003, BR-CUS-004, BR-CUS-007 to BR-CUS-010, BR-ADM-007, BR-NOT-001 to BR-NOT-007, BR-RET-001, BR-RET-002, BR-SEC-010, BR-LOC-008. |
| Proposed system interactions | Direct user of the Administration Dashboard, to view customers and orders and record enquiries. |
| Risks associated with the role | Sees customer personal information (RSK-11). May be pressed to promise refunds the role cannot approve (SCF-03). |
| Unresolved responsibilities | Whether the role may cancel an order or only request it (UBD-40). Who performs the role, and whether it is combined with another (UBD-27). |

### 8.7 STK-07 — Delivery Personnel

| Aspect | Detail |
|---|---|
| Role overview | Takes orders to customers. May be the business's own staff, a delivery provider's staff, or both (UBD-12). |
| Business objectives | OBJ-05; affects OBJ-04 through cash collected. |
| Primary responsibilities | Accepting delivery assignments; collecting prepared orders; confirming delivery; reporting failed deliveries; collecting cash where due; handing over cash; reporting delivery exceptions. |
| Business needs | Accurate addresses and contact details. A simple way to confirm delivery and to account for cash. |
| Expected outcomes | Orders reach customers; cash collected is fully handed over. |
| Daily operational activities | Collecting parcels; delivering; confirming or reporting failure; handing over cash. |
| Information requirements | What to deliver, to whom, where, and how much to collect. |
| Decisions they may need to make | Whether a delivery has failed, under the approved procedure. |
| Dependencies on other stakeholders | The Order Manager for assignments; the Accountant for cash handover; Customers for being reachable. |
| Potential operational challenges | Unreachable or refusing customers; carrying cash. |
| Relevant business requirements | BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-PAY-002, BR-PAY-012. |
| Proposed system interactions | **Not decided.** No dedicated application or account is assumed. Delivery confirmation and cash may be recorded by Delivery Personnel directly or by staff on their behalf (UBD-12). |
| Risks associated with the role | Cash collected is not fully accounted for (RSK-05, SOD-03). |
| Unresolved responsibilities | Whether delivery is internal, external, or both; how confirmation and cash are recorded; failed delivery procedure (UBD-12, UBD-19). |

### 8.8 STK-08 — Supplier

| Aspect | Detail |
|---|---|
| Role overview | An outside business that supplies products. Has no access to the platform. |
| Business objectives | None of its own within the project; supports OBJ-03. |
| Primary responsibilities | Product supply; informing the business of availability; delivering goods; providing purchasing documentation; resolving quantity discrepancies and product quality issues. |
| Business needs | Clear orders and accurate recording of what was delivered. |
| Expected outcomes | Goods are received correctly, and discrepancies are raised promptly with evidence. |
| Daily operational activities | None within the platform. |
| Information requirements | What the business wants to buy; any discrepancy found at receiving. |
| Decisions they may need to make | None within the platform. |
| Dependencies on other stakeholders | The Inventory Manager, who receives the goods; the Accountant, who pays. |
| Potential operational challenges | Short, excess, or damaged deliveries. |
| Relevant business requirements | BR-INV-007, BR-SUP-001 to BR-SUP-007. |
| Proposed system interactions | **None.** No supplier portal is proposed. Supplier records are kept by staff. |
| Risks associated with the role | Supply problems cause stock shortages; outside the scope of this analysis. |
| Unresolved responsibilities | How the business deals with suppliers today (DISC-10, DISC-11). Procurement policies (UBD-39). |

### 8.9 STK-09 — Customer

The Customer is one stakeholder. The four descriptions below are **interaction patterns**, not separate system roles. One customer may fit several: a guest may choose delivery today and a registered customer may choose pickup tomorrow. No demographic or behavioural research exists, and none is implied.

| Pattern | What distinguishes it | Particular needs | Requirements |
|---|---|---|---|
| Guest customer | Buys without an account (DEC-10). | To buy quickly; to follow the order afterwards without an account; to be sure nobody else can see it. | BR-CUS-002, BR-CUS-008, BR-SAL-003 |
| Registered customer | Buys while signed in. | Saved details; order history; control of own profile. | BR-CUS-001, BR-CUS-004, BR-CUS-010, BR-SAL-004 |
| Home delivery customer | Has the order delivered. Pays online or in cash on delivery (DEC-12). | To give a usable address; to know the delivery charge beforehand; to know when to expect the order. | BR-FUL-001, BR-CUS-006, BR-NOT-004, BR-PAY-002 |
| Store pickup customer | Collects from the store. Pays online or at pickup (DEC-13). | To know when and where to collect and what to bring; a quick handover. | BR-FUL-002, BR-NOT-005, BR-FUL-010, BR-PAY-003 |

| Aspect | Detail |
|---|---|
| Role overview | Buys the business's products online. External; the only user of the Customer Storefront. |
| Business objectives | The beneficiary of OBJ-01, OBJ-02, and OBJ-05. |
| Primary responsibilities | Giving accurate contact and address details; paying; being available for delivery or collecting within the holding period. |
| Business needs | Correct prices and availability; Khmer or English; prices in USD and KHR; a choice of payment and fulfillment; privacy. |
| Expected outcomes | The order arrives or is ready as promised, at the price shown. |
| Daily operational activities | Not applicable. |
| Information requirements | Price, availability, total and currency before confirming; order progress afterwards; policies on delivery, cancellation, returns, and refunds. |
| Decisions they may need to make | Guest or registered; delivery or pickup; payment method; language. |
| Dependencies on other stakeholders | The business for fulfillment; Customer Support for help. |
| Potential operational challenges | Not known. To be explored in customer discovery (CQ-01 to CQ-10). |
| Relevant business requirements | BR-CAT, BR-CUS, BR-SAL, BR-LOC, BR-NOT, and BR-SEC-010. |
| Proposed system interactions | Direct user of the Customer Storefront. No access to the Administration Dashboard. |
| Risks associated with the role | Orders placed with false details, or refused on delivery (RSK-20, RSK-05). |
| Unresolved responsibilities | How a guest is verified (UBD-16); what a customer must present at pickup (UBD-17); whether customers can cancel for themselves (UBD-40). |

### 8.10 STK-10 — Store Staff (Proposed)

| Aspect | Detail |
|---|---|
| Role overview | Staff who work at the physical store. Their main work, serving walk-in customers, is outside the platform (DEC-14, DEC-15). They touch the platform at two points: handing over pickup orders, and selling stock that may also be offered online. |
| Business objectives | OBJ-05 through pickup; OBJ-03 through stock. |
| Primary responsibilities | Proposed: preparing or receiving pickup orders at the store; verifying the person collecting; taking and recording payment at pickup; confirming collection; taking part in stock counts; reflecting store sales by whatever method the business approves. |
| Business needs | A pickup procedure that is quick and does not interrupt serving customers in the store. A clear, light way to play their part in stock accuracy. |
| Expected outcomes | Pickup orders reach the right person, paid; store sales do not cause the platform to oversell. |
| Daily operational activities | Expected: handing over pickup orders; taking pickup payments; reporting or recording store sales as the approved method requires. |
| Information requirements | Which pickup orders are ready, for whom, whether paid, and how to verify the collector. |
| Decisions they may need to make | Whether the person collecting has been verified. |
| Dependencies on other stakeholders | The Order Manager for pickup orders; the Inventory Manager for stock; the Accountant for payments taken. |
| Potential operational challenges | Pickup work competes with serving walk-in customers. Selling from stock that is reserved for an online order. |
| Relevant business requirements | BR-FUL-008 to BR-FUL-011, BR-FUL-013, BR-PAY-003, BR-PAY-012, BR-INV-012, BR-INV-014. |
| Proposed system interactions | **Not decided.** Depends on the pickup procedure and on the approach to store stock (UBD-01, UBD-17, UBD-47). |
| Risks associated with the role | If Store Staff are not engaged, store sales are not reflected online (SRK-04). Handles payment at pickup (SOD-03). |
| Unresolved responsibilities | Whether Store Staff are the same people as other roles; whether they use the Administration Dashboard; who directs them for pickup; their part in stock (UBD-27, UBD-43, UBD-47). |

### 8.11 External, Technical, and Regulatory Stakeholders

These stakeholders do not hold business roles within the platform. Aspects that do not apply are omitted.

| Aspect | STK-11 Payment Gateway Provider | STK-12 Third-Party Delivery Provider | STK-13 Software Development Team | STK-14 Platform Operations and Maintenance | STK-15 Legal and Regulatory Authorities | STK-16 Project Owner |
|---|---|---|---|---|---|---|
| Role overview | Processes online payments and refunds. Not selected. | May deliver orders. Not decided whether one is used. | Builds the platform from approved documents. | Keeps the platform running after launch. | Set and enforce applicable rules. Not identified. | Has approved project decisions so far. Relationship to the Business Owner not established. |
| Business need | A compliant merchant relationship. | Clear instructions and agreed handling of cash. | Approved, stable requirements and timely decisions. | Clear responsibility and a way to receive problems. | Compliance by the business. | Delivery of what was approved. |
| Expected contribution | Verified payments, refunds, settlement information. | Delivery, confirmation, cash handover where agreed. | A platform that meets approved requirements; support for data loading and training. | Availability; correction of faults. | None. | Approval of decisions and documents, as confirmed by the business. |
| Dependencies | The business completing onboarding. | The Order Manager for assignments. | The Business Owner and the formal approver for decisions. | The Development Team for fixes. | — | The Business Owner. |
| Relevant requirements | BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-PAY-010 | BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-FUL-014, BR-PAY-012 | All; BR-MIG-004, BR-MIG-008 | BR-MIG-010 | BR-CUS-005, BR-SEC-003, BR-SAL-008, BR-RET-002 | BR-MIG-009 |
| System interaction | Indirect. | Indirect or none. | Builds it. | Runs it. | None. | None assumed. |
| Risks | Selection or onboarding delays launch (RSK-04). | Performance and cash handling (RSK-07, RSK-05). | Builds on unapproved proposals (SRK-09). | Nobody is responsible after launch (SRK-10). | Obligations missed (RSK-08). | Two parties each assume the other decides (SRK-01). |
| Unresolved | UBD-10, UBD-11 | UBD-12 | Who the team is, and its part in training | UBD-48 | UBD-22, UBD-23, UBD-29 | UBD-30 |

---

## 9. Stakeholder Needs and Expectations

Needs are stated once here and linked to the requirements that answer them. Customer needs are those implied by the confirmed decisions; they have not been researched.

| Need | Held by | Answered by | Depends on |
|---|---|---|---|
| Prices and availability that can be trusted | STK-09, STK-01 | BR-SAL-005, BR-SAL-006, BR-INV-005 | UBD-01 |
| To buy with or without an account | STK-09 | BR-CUS-001, BR-CUS-002 | — |
| To use Khmer or English | STK-09 | BR-LOC-001 to BR-LOC-004 | UBD-50 |
| To see the amount and currency before paying | STK-09 | BR-SAL-008, BR-CUR-005 | UBD-09, UBD-14, UBD-22 |
| To follow an order, including as a guest | STK-09, STK-06 | BR-ORD-004, BR-CUS-008 | UBD-16 |
| To be told what is happening | STK-09 | BR-NOT-001 to BR-NOT-007 | UBD-25 |
| Privacy of personal details | STK-09, STK-15 | BR-CUS-005, BR-SEC-003, BR-SEC-010 | UBD-29 |
| One reliable stock figure | STK-03, STK-04, STK-01 | BR-INV-002, BR-INV-003, BR-INV-014 | UBD-01 |
| To know why stock changed | STK-03, STK-01 | BR-INV-006, BR-INV-013 | — |
| To see what each order is waiting for | STK-04, STK-06 | BR-ORD-003, BR-ORD-010 | — |
| A quick, clear pickup handover | STK-10, STK-09 | BR-FUL-008 to BR-FUL-011 | UBD-17, UBD-47 |
| Simple confirmation of delivery and cash | STK-07, STK-12, STK-05 | BR-FUL-007, BR-PAY-012 | UBD-12, UBD-19 |
| Money that reconciles | STK-05, STK-01 | BR-PAY-010, BR-PAY-011, BR-RPT-009 | UBD-10, UBD-46 |
| Refunds that are controlled | STK-05, STK-01 | BR-RET-003, BR-RET-008, BR-SEC-008 | UBD-44 |
| To help a customer without delay | STK-06 | BR-CUS-009, BR-ADM-007 | UBD-26 |
| Staff able to do only what they should | STK-01, STK-02 | BR-SEC-001, BR-SEC-005 | UBD-27 |
| To see who did what | STK-01 | BR-SEC-006, BR-SEC-007 | — |
| Information to run the business | STK-01 | BR-RPT-001 to BR-RPT-009 | — |
| Approved, stable requirements | STK-13 | This document set | UBD-30 |
| A named party to raise problems with after launch | STK-01 to STK-06, STK-14 | BR-MIG-010 | UBD-48 |

---

## 10. Stakeholder Responsibilities

This section summarizes responsibilities. The left column is what BA-001 Section 9.2 records. The right column is what this document proposes in addition.

| ID | Stakeholder | Recorded in BA-001 | Proposed in this document |
|---|---|---|---|
| STK-01 | Business Owner | Direction and priorities; approval of policies, scope, budget, and releases; resolving open decisions. | Accountable for pricing, access approval, refund approval, audit review, store stock coordination, opening stock, and launch approval. |
| STK-02 | Administrator | Staff accounts, roles, and system settings; oversight of dashboard use. | Accountable for product creation and publication. Administers access but does not approve it. No authority over refunds, stock adjustments, or prices. |
| STK-03 | Inventory Manager | Stock accuracy; movements, adjustments, goods receiving; replenishment needs. | Accountable for goods receiving, adjustments, reconciliation, and return inspection. Responsible for store stock coordination under the Business Owner. |
| STK-04 | Order Manager | Reviewing and progressing orders; preparation, packaging, delivery assignment, pickup readiness; exceptions. | Accountable for cancellation within policy, pickup verification procedure, and the collection of cash until it is handed over. |
| STK-05 | Accountant | Reconciling payments, cash on delivery, and refunds; invoicing, tax, and financial reporting. | Accountable for payment verification, reconciliation, and refund processing. Applies the exchange rate policy. Does not approve refunds. |
| STK-06 | Customer Support Representative | Answering enquiries; assisting with orders, deliveries, returns, and refund requests. | Accountable for return requests and customer support. Takes cancellation requests. Does not approve refunds. |
| STK-07 | Delivery Personnel | Collecting orders, delivering, collecting cash, confirming delivery. | Responsible for handing over collected cash and reporting failed deliveries. |
| STK-08 | Supplier | Supplying products against purchase orders. | Consulted on discrepancies found at goods receiving. |
| STK-09 | Customer | Browsing, ordering, paying, receiving or collecting; ratings and reviews. | None added. |
| STK-10 | Store Staff | Not recorded as a stakeholder. | Responsible for pickup handover, verification, payment at pickup, stock counts, and their part in store stock coordination. |
| STK-11 | Payment Gateway Provider | Not recorded as a stakeholder. | Responsible for verifying online payments. |
| STK-12 | Third-Party Delivery Provider | Not recorded as a stakeholder. | Responsible for delivery and cash collection where used. |
| STK-13 | Software Development Team | Not recorded as a stakeholder. | Responsible for the technical part of any data loading. |
| STK-14 | Platform Operations and Maintenance | Not recorded as a stakeholder. | Responsible for post-launch technical support. |
| STK-15 | Legal and Regulatory Authorities | Not recorded as a stakeholder. | None. |
| STK-16 | Project Owner | Recorded as having approved decisions; not as a stakeholder. | Consulted on launch approval, pending UBD-30. |

Activity-level responsibilities are in [Section 13](#13-business-responsibility-matrix) and [Section 14](#14-raci-matrix).

---

## 11. Stakeholder Influence and Interest Analysis

The placements below are **proposed judgements** made from the documents alone. They are not findings from research or interviews, and they should be corrected once the stakeholders are known.

- **Influence** is the ability to shape decisions about the platform.
- **Interest** is how much the outcome affects the stakeholder.

| | High interest | Low interest |
|---|---|---|
| **High influence** | **Manage closely.** STK-01 Business Owner; STK-16 Project Owner | **Keep satisfied.** STK-15 Legal and Regulatory Authorities; STK-11 Payment Gateway Provider |
| **Low influence** | **Keep informed and involved.** STK-02 Administrator; STK-03 Inventory Manager; STK-04 Order Manager; STK-05 Accountant; STK-06 Customer Support Representative; STK-10 Store Staff; STK-09 Customer; STK-13 Software Development Team | **Monitor.** STK-07 Delivery Personnel; STK-08 Supplier; STK-12 Third-Party Delivery Provider; STK-14 Platform Operations and Maintenance |

| Group | Engagement approach |
|---|---|
| High influence, high interest | Involve in every decision and approval. Agree the decision model first (UBD-30). Bring decisions to them prepared, with options and consequences. |
| High influence, low interest | Meet their requirements fully and early. For authorities, establish the obligations through qualified advice (UBD-29). For the payment provider, begin selection early because it shapes the payment requirements (UBD-11). |
| Low influence, high interest | Involve in discovery and in reviewing the procedures they will carry out. Their knowledge of daily operations is the main source for Section 21. Train before launch. Customers are represented through customer discovery, since they cannot be consulted individually. |
| Low influence, low interest | Inform of what affects them when it is decided. Raise their level of involvement if a decision gives them a larger part, for example if delivery is outsourced. |

**Two placements deserve comment.** The staff roles are placed at low influence because they do not decide scope or policy, yet the platform will fail in operation without their cooperation; they should be treated as closely as the first group during discovery and training. Customers have low influence individually but decide collectively whether the channel succeeds.

---

## 12. Stakeholder Relationship Map

The map shows business relationships, not a reporting structure. The organizational structure of the business is not known (UBD-43).

```mermaid
flowchart TB
    PO[Project Owner<br/>STK-16]
    BO[Business ownership<br/>Business Owner STK-01]
    PO -.->|Relationship not established<br/>UBD-30| BO

    subgraph BUS[The retail business]
        AD[Administration<br/>Administrator STK-02]
        INV[Inventory operations<br/>Inventory Manager STK-03]
        ORD[Order operations<br/>Order Manager STK-04]
        FIN[Finance<br/>Accountant STK-05]
        SUP[Customer support<br/>Support Representative STK-06]
        STORE[Physical retail operations<br/>Store Staff STK-10]
    end

    BO -->|Directs and approves| AD
    BO -->|Directs and approves| INV
    BO -->|Directs and approves| ORD
    BO -->|Directs and approves| FIN
    BO -->|Directs| SUP
    BO -->|Directs| STORE

    INV <-->|Stock for orders| ORD
    STORE <-->|Store sales and counts<br/>UBD-01| INV
    ORD -->|Pickup orders| STORE
    ORD <-->|Cancellations and exceptions| SUP
    FIN <-->|Refunds| SUP
    STORE -->|Payments taken at pickup| FIN
    AD -->|Staff accounts| INV
    AD -->|Staff accounts| ORD

    SPL[Suppliers<br/>STK-08] -->|Goods| INV
    CUS[Customers<br/>STK-09] -->|Orders| ORD
    CUS <-->|Help| SUP
    CUS -->|Collect and pay| STORE
    PAY[Payment provider<br/>STK-11] <-->|Payments and settlement| FIN
    CUS -->|Pay online| PAY
    DEL[Delivery<br/>Delivery Personnel STK-07<br/>Delivery provider STK-12]
    ORD -->|Assignments| DEL
    DEL -->|Deliveries| CUS
    DEL -->|Cash collected| FIN

    TECH[Technical personnel<br/>Development STK-13<br/>Operations STK-14]
    TECH -.->|Build and run the platform| BUS
    BO -->|Requirements and decisions| TECH
    REG[Authorities<br/>STK-15] -.->|Obligations| BO
```

---

## 13. Business Responsibility Matrix

### 13.1 How to Read the Matrix

The matrix separates **performing** an operation from holding the **authority to approve** it. Where the two fall to the same role, the entry says so, and [Section 16](#16-role-boundaries-and-separation-of-duties) names the control that should apply.

All assignments are **Proposed**. A role is not a person: several roles may be held by one employee.

### 13.2 Matrix

| ID | Activity | Performs (proposed) | Approves or authorizes (proposed) | Related requirements | Open decisions |
|---|---|---|---|---|---|
| ACT-01 | Product creation | Administrator | Administrator, within the approved category structure | BR-CAT-001, BR-CAT-003, BR-ADM-002 | UBD-31, UBD-50 |
| ACT-02 | Product publication | Administrator | Administrator, once the agreed minimum product information is met | BR-CAT-007 | UBD-41, UBD-50 |
| ACT-03 | Product pricing | Administrator | Business Owner | BR-CUR-001, BR-SAL-005, BR-SEC-007 | UBD-27 |
| ACT-04 | Currency exchange rate management | Accountant | Business Owner approves the policy; the Accountant applies it | BR-CUR-003, BR-CUR-004 | UBD-07, UBD-08 |
| ACT-05 | Goods receiving | Inventory Manager | Inventory Manager | BR-INV-007, BR-SUP-002, BR-SUP-003 | UBD-27 |
| ACT-06 | Inventory adjustments | Inventory Manager | Not yet assigned. Review by the Business Owner is proposed (SOD-04) | BR-INV-008, BR-SEC-009 | UBD-45 |
| ACT-07 | Inventory reconciliation | Inventory Manager; Store Staff | Business Owner approves the differences found | BR-INV-012 | UBD-01, UBD-45 |
| ACT-08 | Physical store stock coordination | Inventory Manager; Store Staff | Business Owner | BR-INV-014 | UBD-01, UBD-47 |
| ACT-09 | Order processing | Order Manager | Order Manager | BR-ORD-003, BR-ADM-004 | UBD-27 |
| ACT-10 | Order cancellation | Order Manager; Customer Support Representative | Order Manager, within the approved cancellation policy | BR-ORD-005 | UBD-40 |
| ACT-11 | Delivery preparation | Order Manager | Order Manager | BR-FUL-003, BR-FUL-004 | UBD-27 |
| ACT-12 | Delivery assignment | Order Manager | Order Manager | BR-FUL-005 | UBD-12 |
| ACT-13 | Pickup preparation | Store Staff | Order Manager | BR-FUL-008 | UBD-32, UBD-47 |
| ACT-14 | Pickup verification | Store Staff | Order Manager sets the procedure; Store Staff apply it | BR-FUL-010, BR-FUL-011 | UBD-17, UBD-47 |
| ACT-15 | Cash collection | Delivery Personnel; Store Staff; Third-Party Delivery Provider (STK-12) | Order Manager | BR-PAY-002, BR-PAY-003, BR-PAY-012 | UBD-12, UBD-19 |
| ACT-16 | Payment verification | Accountant; Payment Gateway Provider (STK-11) | Accountant | BR-PAY-004 | UBD-11 |
| ACT-17 | Payment reconciliation | Accountant | Business Owner reviews the result | BR-PAY-010, BR-RPT-009 | UBD-10, UBD-46 |
| ACT-18 | Return requests | Customer Support Representative | Customer Support Representative, against the published policy | BR-RET-001, BR-RET-002 | UBD-20 |
| ACT-19 | Return inspection | Inventory Manager | Inventory Manager | BR-RET-005, BR-INV-010 | UBD-20 |
| ACT-20 | Refund approval | Business Owner | Business Owner, or a delegate who does not process refunds | BR-RET-003, BR-SEC-008 | UBD-44, UBD-21 |
| ACT-21 | Refund processing | Accountant | Follows refund approval (ACT-20) | BR-RET-004, BR-PAY-008 | UBD-21, UBD-11 |
| ACT-22 | Customer support | Customer Support Representative | Customer Support Representative | BR-CUS-009, BR-ADM-007 | UBD-26 |
| ACT-23 | Staff account management | Administrator | Follows staff access approval (ACT-24) | BR-ADM-008 | UBD-27 |
| ACT-24 | Staff access approval | Business Owner | Business Owner | BR-SEC-001, BR-SEC-005 | UBD-27, UBD-43 |
| ACT-25 | Business reporting | Inventory Manager; Order Manager; Accountant | Business Owner | BR-RPT-001, BR-RPT-008 | UBD-27 |
| ACT-26 | Audit review | Business Owner | Business Owner | BR-SEC-006, BR-SEC-007 | UBD-27 |
| ACT-27 | Data migration | Administrator; Inventory Manager; Software Development Team (STK-13) | Business Owner | BR-MIG-001, BR-MIG-004, BR-MIG-011 | UBD-03, UBD-04 |
| ACT-28 | Opening stock validation | Inventory Manager; Store Staff | Business Owner | BR-MIG-005, BR-MIG-006 | UBD-05, UBD-01 |
| ACT-29 | Commercial launch approval | Business Owner | The formal approver, not yet established | BR-MIG-009 | UBD-28, UBD-30 |

### 13.3 Physical Retail Inventory Coordination

This subsection addresses the launch-critical decision UBD-01 (BA-001 OQ-14) and the requirement BR-INV-014. BA-002 Section 26.2 sets out three possible approaches. **No approach is selected here**, and nothing is assumed about any system the store uses today.

**Who may take part**

| Activity | Stakeholders who may take part |
|---|---|
| Physical retail sales | Store Staff (STK-10); Customers who buy in the store, who are outside the platform |
| Online inventory management | Inventory Manager (STK-03) |
| Manual stock adjustments | Inventory Manager (STK-03); possibly Store Staff (STK-10); reviewed by the Business Owner (STK-01) |
| Separate online inventory allocation | Business Owner (STK-01) decides the quantities or the rule; Inventory Manager (STK-03) applies it; Store Staff (STK-10) respect it |
| Inventory reconciliation | Inventory Manager (STK-03); Store Staff (STK-10) for counting; Business Owner (STK-01) for approving differences; Accountant (STK-05) consulted |
| Opening stock verification | Inventory Manager (STK-03); Store Staff (STK-10); Business Owner (STK-01) approves |
| Future integration with existing retail systems | Business Owner (STK-01) decides; Software Development Team (STK-13); whoever maintains any existing system, which is not known (UBD-02) |

**How responsibilities would differ by approach**

| | A. Controlled manual stock adjustments | B. Separate online inventory | C. Future integration |
|---|---|---|---|
| Store Staff (STK-10) | Carry the heaviest load. Must record or report every store sale, at the agreed interval. | Must not sell from stock set aside for online sale. Otherwise little change. | Record sales in the store's own system as they would anyway. |
| Inventory Manager (STK-03) | Enters or checks the adjustments. Reconciles often. | Moves stock between store and online when either runs short, and records each move. | Monitors that the two stay in step; investigates differences. |
| Order Manager (STK-04) | Must expect shortfalls at picking between updates, and handle them as exceptions. | Few shortfalls expected. | Few shortfalls expected. |
| Business Owner (STK-01) | Sets the interval and reviews adjustments. | Decides how much stock is set aside and when it is rebalanced. | Decides on the investment and the timing. |
| Accountant (STK-05) | Consulted on the stock differences found. | Consulted on how stock in two pools is valued. | Consulted. |
| Software Development Team (STK-13) | No part beyond the platform's adjustment function. | No part beyond the platform's stock functions. | Builds and maintains the connection. |
| Main duty at risk | Discipline of Store Staff. | Discipline of keeping the two pools apart. | Reliability of a system not yet identified. |
| Reconciliation | Frequent. | Periodic. | Periodic. |

Whichever approach is chosen, three things hold: someone must be accountable for store stock coordination, proposed as the Business Owner (ACT-08); Store Staff have a part that must be explained to them; and opening stock must be set with the approach already operating (BA-002 Section 22.2).

---

## 14. RACI Matrix

### 14.1 Key

| Letter | Meaning |
|---|---|
| R | Responsible: performs the activity. |
| A | Accountable: answers for the outcome. Exactly one per activity. |
| C | Consulted: gives input before the activity or decision. |
| I | Informed: told of the outcome. |
| — | No part proposed. |

Column headings: **BO** Business Owner (STK-01); **AD** Administrator (STK-02); **IM** Inventory Manager (STK-03); **OM** Order Manager (STK-04); **AC** Accountant (STK-05); **CS** Customer Support Representative (STK-06); **DP** Delivery Personnel (STK-07); **SS** Store Staff (STK-10); **EXT** an external or technical party, named in the cell.

All assignments are **Proposed**. A role is not a person. Where one employee holds two roles that appear in the same row, the row still shows what must be done; [Section 16](#16-role-boundaries-and-separation-of-duties) shows what control should then apply.

### 14.2 Matrix

| ID | Activity | BO | AD | IM | OM | AC | CS | DP | SS | EXT |
|---|---|---|---|---|---|---|---|---|---|---|
| ACT-01 | Product creation | I | A/R | C | — | — | — | — | — | — |
| ACT-02 | Product publication | I | A/R | C | — | — | — | — | — | — |
| ACT-03 | Product pricing | A | R | — | — | C | — | — | — | — |
| ACT-04 | Currency exchange rate management | A | I | — | — | R | — | — | — | — |
| ACT-05 | Goods receiving | — | — | A/R | — | I | — | — | — | C (STK-08) |
| ACT-06 | Inventory adjustments | I | — | A/R | — | I | — | — | — | — |
| ACT-07 | Inventory reconciliation | I | — | A/R | — | C | — | — | R | — |
| ACT-08 | Physical store stock coordination | A | — | R | I | — | — | — | R | — |
| ACT-09 | Order processing | — | — | C | A/R | — | I | — | — | — |
| ACT-10 | Order cancellation | — | — | I | A/R | I | R | — | — | — |
| ACT-11 | Delivery preparation | — | — | C | A/R | — | — | — | — | — |
| ACT-12 | Delivery assignment | — | — | — | A/R | — | — | I | — | I (STK-12) |
| ACT-13 | Pickup preparation | — | — | C | A | — | — | — | R | — |
| ACT-14 | Pickup verification | — | — | — | A | — | I | — | R | — |
| ACT-15 | Cash collection | — | — | — | A | I | — | R | R | R (STK-12) |
| ACT-16 | Payment verification | — | — | — | I | A/R | — | — | — | R (STK-11) |
| ACT-17 | Payment reconciliation | I | — | — | C | A/R | — | — | — | C (STK-11) |
| ACT-18 | Return requests | — | — | — | C | — | A/R | — | — | — |
| ACT-19 | Return inspection | — | — | A/R | — | — | I | — | — | — |
| ACT-20 | Refund approval | A/R | — | — | C | C | C | — | — | — |
| ACT-21 | Refund processing | I | — | — | — | A/R | I | — | — | C (STK-11) |
| ACT-22 | Customer support | — | — | — | C | C | A/R | — | — | — |
| ACT-23 | Staff account management | I | A/R | — | — | — | — | — | — | — |
| ACT-24 | Staff access approval | A/R | C | — | — | — | — | — | — | — |
| ACT-25 | Business reporting | A | — | R | R | R | — | — | — | — |
| ACT-26 | Audit review | A/R | C | — | — | — | — | — | — | — |
| ACT-27 | Data migration | A | R | R | — | C | — | — | — | R (STK-13) |
| ACT-28 | Opening stock validation | A | — | R | — | C | — | — | R | — |
| ACT-29 | Commercial launch approval | A/R | C | C | C | C | C | — | — | C (STK-16) |

### 14.3 Summary

| Role | Accountable for | Responsible in |
|---|---|---|
| Business Owner (STK-01) | 10 | 4 |
| Administrator (STK-02) | 3 | 5 |
| Inventory Manager (STK-03) | 4 | 8 |
| Order Manager (STK-04) | 7 | 5 |
| Accountant (STK-05) | 3 | 5 |
| Customer Support Representative (STK-06) | 2 | 3 |
| Delivery Personnel (STK-07) | 0 | 1 |
| Store Staff (STK-10) | 0 | 6 |
| **Total activities** | **29** | |

Every activity has exactly one accountable role. The Business Owner is accountable for 10 of the 29 activities. These are the approvals and policy matters; day-to-day operations are accountable to the operating roles. Delivery Personnel and Store Staff are responsible for activities but accountable for none.

### 14.4 Points Needing Attention

| Situation | Activities | Explanation |
|---|---|---|
| Responsibility is unclear | ACT-01, ACT-02, ACT-11, ACT-13 | No role exists for writing and translating product content (UBD-50). Who picks and packs is not known (UBD-27). Whether Store Staff or the Order Manager's staff prepare pickup orders is not known (UBD-47). |
| Multiple roles overlap | ACT-07, ACT-08, ACT-10, ACT-15, ACT-25, ACT-28 | Inventory Manager and Store Staff both count stock and both affect store stock. Customer Support and the Order Manager both act on cancellations. Cash is collected by Delivery Personnel, Store Staff, and possibly a delivery provider. Three roles prepare reports. |
| The accountable role is not established | ACT-29 | The Business Owner is proposed, but the formal approver of the launch is not established (UBD-30). |
| The accountable role also performs the activity | ACT-06, ACT-17, ACT-21, ACT-23 | See SOD-02, SOD-04, and SOD-06. An additional review by the Business Owner is proposed as the control. |
| External organizations participate | ACT-05, ACT-12, ACT-15, ACT-16, ACT-17, ACT-21, ACT-27, ACT-29 | Suppliers, the delivery provider, the payment provider, the development team, and the Project Owner. The business remains accountable in every case. |
| Depends on an unresolved decision | ACT-04, ACT-06, ACT-08, ACT-10, ACT-12, ACT-14, ACT-15, ACT-20 | Exchange rate policy (UBD-07, UBD-08); adjustment approval (UBD-45); store stock (UBD-01); cancellation policy (UBD-40); delivery model (UBD-12); pickup verification (UBD-17); refund approval (UBD-44). |

---

## 15. Business Decision Authority

### 15.1 The Open Question (UBD-30)

**UBD-30 is not resolved.** BA-001 and BA-002 refer to two parties without stating how they relate.

| Term used in the documents | Where | What is established |
|---|---|---|
| Project owner | BA-001 Sections 3.1 and 17.4 | Approved decisions DEC-01 to DEC-25. |
| Business Owner (STK-01) | BA-001 Section 9 | Sets direction; approves policies, scope, budget, and releases; resolves open decisions. |

It is not known whether these are the same person. Four roles in decision-making need to be told apart until the business says which of them coincide.

| Decision role | What it does | Stakeholder | Established? |
|---|---|---|---|
| **Project Owner** | Commissions the platform and approves the project's decisions and documents. | STK-16 | Exists. Relationship to STK-01 not established. |
| **Business Owner** | Owns the retail business and its policies, money, and people. | STK-01 | Confirmed role. |
| **Operational decision-maker** | Decides day-to-day matters within approved policy. | The role accountable for the activity ([Section 14](#14-raci-matrix)) | Proposed. |
| **Formal approver** | Signs off documents, releases, and the commercial launch. | Not named | Not established. |

### 15.2 Proposed Decision-Making Model

The following model is **proposed for human approval**. It does not take effect, and UBD-30 does not close, until the business confirms it.

```mermaid
flowchart TB
    T1[Level 1 — Business policy and scope<br/>scope, pricing policy, commercial policies,<br/>providers, launch]
    T2[Level 2 — Operating procedure<br/>how an approved policy is carried out]
    T3[Level 3 — Day-to-day decisions<br/>individual orders, receipts, adjustments, enquiries]
    T1 -->|Sets the policy for| T2
    T2 -->|Sets the procedure for| T3
    T3 -.->|Exceptions and matters outside policy| T2
    T2 -.->|Policy gaps and changes| T1
```

| Level | Kind of decision | Proposed decision-maker | Proposed formal approval |
|---|---|---|---|
| 1 | Business policy and scope | Business Owner (STK-01) | The formal approver. Proposed to be the Business Owner. If the Project Owner (STK-16) is a different party, the business must say which of the two approves, or whether both must. |
| 2 | Operating procedure | The accountable role proposes; the Business Owner, or a named delegate, decides. | Business Owner or delegate. |
| 3 | Day-to-day decisions | The accountable role, within approved policy and procedure. | None. Recorded, and open to review. |

**Supporting proposals**

1. **One decision-maker per decision.** Each decision in Section 15.3 has one proposed authority.
2. **Delegation is named and recorded.** The Business Owner may delegate a decision or an approval to a named role. A delegate should not approve their own work ([Section 16](#16-role-boundaries-and-separation-of-duties)).
3. **Decisions are recorded.** Each decision is recorded with its date and decider, and the affected document is revised. This is how DEC-01 to DEC-25 were handled.
4. **Scope changes go to Level 1.** A change to approved scope or to a Confirmed decision is decided at Level 1, whoever raises it.
5. **Documents are approved before the next phase begins** (CON-07).

**What the business is asked to confirm:** whether the Project Owner and the Business Owner are the same party; who the formal approver is; and whether the Business Owner will name a delegate.

### 15.3 Decision Authority by Decision

Every entry is **Proposed**. "Decides" means the Level 1 or Level 2 decision-maker under the model above. All decisions listed remain open.

| ID | Decision | Unresolved decision | Proposes or advises | Decides (proposed) | Consulted |
|---|---|---|---|---|---|
| DA-01 | Business scope | UBD-30 | Business Analysis | Business Owner; formally approved under UBD-30 | Project Owner |
| DA-02 | Product categories | UBD-31 | Administrator | Business Owner | Inventory Manager |
| DA-03 | Product pricing policy | UBD-27 | Accountant | Business Owner | Administrator |
| DA-04 | Exchange rate policy | UBD-07, UBD-08, UBD-09 | Accountant | Business Owner | Payment Gateway Provider, once selected |
| DA-05 | Inventory synchronization | UBD-01 | Inventory Manager | Business Owner | Store Staff, Order Manager, Accountant |
| DA-06 | Inventory adjustment policy | UBD-45 | Inventory Manager | Business Owner | Accountant |
| DA-07 | Payment gateway selection | UBD-11, UBD-10 | Accountant | Business Owner | Software Development Team |
| DA-08 | Delivery providers | UBD-12 | Order Manager | Business Owner | Accountant |
| DA-09 | Delivery service areas | UBD-13 | Order Manager | Business Owner | Delivery Personnel or provider |
| DA-10 | Delivery pricing | UBD-14 | Order Manager, Accountant | Business Owner | — |
| DA-11 | Cancellation policies | UBD-40 | Order Manager | Business Owner | Customer Support Representative, Accountant |
| DA-12 | Return eligibility | UBD-20 | Customer Support Representative | Business Owner | Inventory Manager; legal advice |
| DA-13 | Refund policies | UBD-21, UBD-44 | Accountant | Business Owner | Customer Support Representative; legal advice |
| DA-14 | Tax and invoice requirements | UBD-22, UBD-23 | Accountant, with qualified advice | Business Owner | — |
| DA-15 | Staff responsibilities | UBD-27, UBD-43 | — | Business Owner | The staff concerned |
| DA-16 | Customer support policies | UBD-26 | Customer Support Representative | Business Owner | Order Manager |
| DA-17 | Notification channels | UBD-25 | Customer Support Representative | Business Owner | Software Development Team |
| DA-18 | Data migration | UBD-03, UBD-04 | Administrator, Inventory Manager | Business Owner | Software Development Team, Accountant |
| DA-19 | Commercial launch approval | UBD-28, UBD-30 | All accountable roles, through the readiness review | The formal approver; proposed to be the Business Owner | Project Owner |

Tax, invoice, return, and refund decisions are constrained by law. The business decides them only within what its obligations allow, and those obligations have not been identified (UBD-29).

---

## 16. Role Boundaries and Separation of Duties

### 16.1 Principle

Some operations carry financial, inventory, or security risk when one person can both carry them out and check them. BA-002 states the need as BR-SEC-002, a Should Have, because a small business may not be able to separate every duty.

This section identifies the duties that should be kept apart and, where they cannot be, the control that should apply instead. It does not set monetary thresholds, and it is not a permission matrix. Both are for later documents and for the business to decide.

### 16.2 Role Boundaries

| Role | Proposed boundary |
|---|---|
| Administrator (STK-02) | Administers accounts, settings, and the catalog. Does not approve access, refunds, or stock adjustments, and does not set prices on own authority. Does not review the audit record of own actions. |
| Inventory Manager (STK-03) | Changes stock. Does not approve own adjustments without review. |
| Order Manager (STK-04) | Progresses and cancels orders. Does not approve refunds. |
| Accountant (STK-05) | Records, refunds, and reconciles money. Does not approve refunds, and does not collect cash. |
| Customer Support Representative (STK-06) | Receives requests. Does not approve refunds or returns outside the published policy. |
| Delivery Personnel (STK-07) and Store Staff (STK-10) | Collect money. Do not reconcile it. |

### 16.3 Duties to Be Separated

| ID | Duties | Risk if combined | Proposed separation | Compensating control if one person holds both | Requirements | Open decision |
|---|---|---|---|---|---|---|
| SOD-01 | Requesting a refund / approving it | A refund is raised and approved without a second view. | Requested by Customer Support or the Order Manager; approved by the Business Owner or a delegate. | Business Owner review of all refunds; refund report with reasons; refund cannot exceed the amount paid. | BR-RET-003, BR-RET-008, BR-SEC-008, BR-RPT-006 | UBD-44 |
| SOD-02 | Recording a payment or refund / reconciling payments | Errors or misappropriation are hidden by the person who would find them. | Offline payments recorded by whoever took them; reconciliation by the Accountant. Refunds processed by the Accountant are covered by approval under SOD-01. | Periodic reconciliation reviewed by the Business Owner; list of unmatched items; audit record. | BR-PAY-010, BR-PAY-011, BR-PAY-012, BR-RPT-009 | UBD-46 |
| SOD-03 | Collecting cash / reconciling cash | Shortfalls in cash on delivery or at pickup go unnoticed. | Collected by Delivery Personnel or Store Staff; compared with handover by the Accountant. | Each collection recorded with who took it; amounts collected compared with amounts handed over; exception report. | BR-PAY-012, BR-PAY-002, BR-PAY-003 | UBD-19, UBD-12 |
| SOD-04 | Performing a stock adjustment / reviewing it | Loss or theft is concealed by an adjustment. | Performed by the Inventory Manager; reviewed by the Business Owner or a delegate who does not adjust stock. | Reason required for every adjustment; adjustment report; periodic count by someone other than the adjuster. | BR-INV-008, BR-INV-013, BR-SEC-009, BR-RPT-005 | UBD-45 |
| SOD-05 | Receiving goods / approving purchasing records | Goods are recorded as received that were not, or payment is made for goods not received. | Received by the Inventory Manager; purchasing records and supplier payment approved by the Accountant or the Business Owner. | Receipt records its source and receiver; periodic comparison of receipts with supplier invoices. | BR-INV-007, BR-SUP-003, BR-SUP-005 | UBD-39 |
| SOD-06 | Creating staff accounts / approving privileged access | A person grants themselves or another person access they should not have. | Access approved by the Business Owner; account created by the Administrator. | Audit record of every access change; periodic review of who holds which access by the Business Owner. | BR-ADM-008, BR-SEC-001, BR-SEC-005, BR-SEC-006 | UBD-27 |
| SOD-07 | Changing business settings, prices, or the exchange rate / reviewing audit records | Changes go unexamined because the reviewer made them. | Changed by the Administrator or the Accountant; audit records reviewed by the Business Owner. | The record cannot be altered by staff; previous and new values are shown; exception report of changes to prices and the rate. | BR-SEC-006, BR-SEC-007, BR-ADM-009, BR-CUR-003 | UBD-27 |

### 16.4 When One Person Holds Several Roles

It is likely, though not confirmed, that some employees will hold more than one role (ASM-03). The combinations below are those that weaken a control most.

| Combination | Why it matters | Minimum control proposed |
|---|---|---|
| Business Owner also acts as Administrator | The reviewer of access and audit records is also the person who changes them. | Accept as unavoidable in a very small business. Keep the audit record unalterable, and have a second person able to view it. |
| Accountant also takes payments at pickup, or collects cash | SOD-03 is lost. | Business Owner compares collections with deposits periodically. |
| Inventory Manager also acts as Store Staff | The person selling in the store also adjusts online stock. | Periodic count by a different person; adjustment report to the Business Owner. |
| Customer Support also acts as Order Manager | The person taking a cancellation request also carries it out. | Acceptable for unpaid orders. For paid orders, refund approval under SOD-01 remains separate. |
| Administrator also acts as Accountant or Inventory Manager | Broad access combined with authority over money or stock. | Avoid if possible. Otherwise Business Owner review of refunds, adjustments, and access changes. |

The available compensating controls are, in every case, drawn from the same five: audit records, Business Owner review, periodic reconciliation, exception reporting, and approval of sensitive transactions. Which the business adopts, and how often reviews take place, are for the business to decide.

---

## 17. Business Process Ownership

A process owner answers for the process as a whole: that it is defined, followed, and improved. All owners are **Proposed**.

| Process (BA-002) | Proposed owner | Participants | Workflow (BA-001) | Open |
|---|---|---|---|---|
| BPR-01 Registered customer purchasing | Business Owner (STK-01) | Customer (STK-09), Administrator (STK-02) | WF-01 | UBD-50 |
| BPR-02 Guest customer purchasing | Business Owner (STK-01) | Customer (STK-09), Customer Support Representative (STK-06) | WF-01 | UBD-16, UBD-50 |
| BPR-03 Online payment ordering | Accountant (STK-05) | Customer (STK-09), Payment Gateway Provider (STK-11), Order Manager (STK-04) | WF-01 | UBD-11 |
| BPR-04 Cash-on-delivery ordering | Accountant (STK-05) | Order Manager (STK-04), Delivery Personnel (STK-07), Third-Party Delivery Provider (STK-12) | WF-01, WF-02 | UBD-12, UBD-19 |
| BPR-05 Pay-at-pickup ordering | Accountant (STK-05) | Store Staff (STK-10), Order Manager (STK-04) | WF-01, WF-03 | UBD-18, UBD-47 |
| BPR-06 Home delivery | Order Manager (STK-04) | Inventory Manager (STK-03), Delivery Personnel (STK-07), Third-Party Delivery Provider (STK-12), Customer (STK-09) | WF-02 | UBD-12, UBD-19 |
| BPR-07 Store pickup | Order Manager (STK-04) | Store Staff (STK-10), Inventory Manager (STK-03), Customer (STK-09) | WF-03 | UBD-17, UBD-47 |
| BPR-08 Order cancellation | Order Manager (STK-04) | Customer Support Representative (STK-06), Accountant (STK-05), Inventory Manager (STK-03) | WF-06 | UBD-40 |
| BPR-09 Payment failure | Accountant (STK-05) | Order Manager (STK-04), Payment Gateway Provider (STK-11), Customer (STK-09) | WF-01 | UBD-15 |
| BPR-10 Refund processing | Accountant (STK-05) | Business Owner (STK-01), Customer Support Representative (STK-06), Payment Gateway Provider (STK-11) | WF-05, WF-06 | UBD-21, UBD-44 |
| BPR-11 Goods receiving | Inventory Manager (STK-03) | Supplier (STK-08), Accountant (STK-05) | WF-04 | UBD-39 |
| BPR-12 Inventory adjustment | Inventory Manager (STK-03) | Business Owner (STK-01) | — | UBD-45 |
| BPR-13 Inventory reconciliation | Inventory Manager (STK-03) | Store Staff (STK-10), Business Owner (STK-01), Accountant (STK-05) | — | UBD-01 |
| BPR-14 Customer support | Customer Support Representative (STK-06) | Order Manager (STK-04), Accountant (STK-05), Customer (STK-09) | — | UBD-26 |
| BPR-15 Existing business transition | Business Owner (STK-01) | Administrator (STK-02), Inventory Manager (STK-03), Order Manager (STK-04), Accountant (STK-05), Customer Support Representative (STK-06), Store Staff (STK-10), Software Development Team (STK-13) | — | UBD-28, UBD-48 |

Two processes have no natural owner among the existing roles. Purchasing by customers (BPR-01, BPR-02) is the customer's experience of the storefront, which no role owns; the Business Owner is proposed until one is named (UBD-50). The transition of the existing business (BPR-15) involves every internal role and the development team, and is proposed to the Business Owner.

---

## 18. Business Requirement Ownership

### 18.1 Scope of the Review

All 168 business requirements in BA-002 Version 1.0 were reviewed. BA-002 gives each a proposed owner among STK-01 to STK-06. **BA-002 has not been modified.** The recommendations below are for the business to consider and, if accepted, to be applied in a revision of BA-002.

### 18.2 Ownership as Proposed in BA-002

The table counts requirements by proposed owner and category.

| Category | Business Owner (STK-01) | Administrator (STK-02) | Inventory Manager (STK-03) | Order Manager (STK-04) | Accountant (STK-05) | Customer Support Representative (STK-06) | Total |
|---|---|---|---|---|---|---|---|
| BR-CAT | 1 | 7 | 2 | — | — | — | 10 |
| BR-INV | 2 | — | 13 | — | — | — | 15 |
| BR-CUS | 5 | 1 | — | 1 | — | 6 | 13 |
| BR-SAL | 3 | — | 1 | 6 | 2 | — | 12 |
| BR-ORD | — | — | — | 9 | 1 | — | 10 |
| BR-PAY | — | — | — | — | 12 | — | 12 |
| BR-CUR | 3 | — | — | — | 6 | — | 9 |
| BR-FUL | — | — | — | 14 | — | — | 14 |
| BR-RET | — | — | 2 | — | 4 | 2 | 8 |
| BR-SUP | — | — | 6 | — | 1 | — | 7 |
| BR-LOC | 4 | 2 | — | 1 | 1 | 1 | 9 |
| BR-ADM | 1 | 4 | 1 | 2 | 1 | 1 | 10 |
| BR-SEC | 2 | 4 | 1 | — | 2 | 1 | 10 |
| BR-NOT | — | — | — | 1 | — | 7 | 8 |
| BR-RPT | 3 | — | 2 | 2 | 3 | — | 10 |
| BR-MIG | 6 | 2 | 3 | — | — | — | 11 |
| **Total** | **30** | **20** | **31** | **36** | **33** | **18** | **168** |

### 18.3 Review Results

| Check | Result |
|---|---|
| Requirements with a proposed owner | 168 of 168. None is missing an owner. |
| Requirements whose owner is formally assigned | None. All are proposals (BA-002 Section 13). |
| Requirements whose owner is considered appropriate | 160 |
| Requirements for which a change of owner is recommended | 8 |
| Requirements for which a participant should be recorded alongside the owner | 14 |
| Requirements that affect an external organization: a supplier, provider, or authority | 27 |
| Dependence on unresolved decisions | All ownership depends on UBD-27 and UBD-30. Specific cases are noted below. |

### 18.4 Findings and Recommendations

| ID | Finding | Requirements | Recommendation | Depends on |
|---|---|---|---|---|
| OWN-01 | **The owner controls their own work.** The Accountant owns both making refunds and preventing unauthorized refunds. | BR-SEC-008 | Change the owner to the Business Owner (STK-01). | UBD-44 |
| OWN-02 | **The owner controls their own work.** The Inventory Manager owns both making stock adjustments and preventing unauthorized ones. | BR-SEC-009 | Change the owner to the Business Owner (STK-01). | UBD-45 |
| OWN-03 | **Refund approval sits with the role that pays refunds.** The Accountant owns approval, processing, and refund management. | BR-RET-003 | Change the owner of BR-RET-003 to the Business Owner (STK-01). Leave BR-RET-004 and BR-PAY-008 with the Accountant. | UBD-44 |
| OWN-04 | **The audit record is owned by the role it mainly records.** The Administrator owns the audit log and accountability for changes. | BR-SEC-006, BR-SEC-007 | Keep the Administrator as owner of providing the record. Record the Business Owner as the reviewer (ACT-26). No change of owner. | UBD-27 |
| OWN-05 | **No role owns the storefront experience.** Checkout requirements are owned by the Order Manager, whose work begins after the order is placed. | BR-SAL-002, BR-SAL-003, BR-SAL-004, BR-SAL-007 | Change the owner to the Business Owner (STK-01) until a storefront or catalog owner is named. | UBD-50 |
| OWN-06 | **No catalog or content role exists.** Catalog requirements are owned by the Administrator, as BA-002 itself notes. Nobody is named to write and translate content. | BR-CAT-001 to BR-CAT-003, BR-CAT-006 to BR-CAT-009, BR-LOC-004 | Keep the Administrator as owner. Decide who supplies and maintains bilingual content. | UBD-50 |
| OWN-07 | **Registered customer accounts are owned by the Administrator.** The requirement concerns customers, not staff accounts. | BR-CUS-001 | Change the owner to the Customer Support Representative (STK-06), who owns the related BR-CUS-004 and BR-CUS-010. | — |
| OWN-08 | **Pickup requirements are owned by the Order Manager but carried out by Store Staff.** | BR-FUL-008 to BR-FUL-011, BR-FUL-013, BR-PAY-003 | Keep the owner. Record Store Staff (STK-10) as a participant. | UBD-47 |
| OWN-09 | **Offline payment recording is owned by the Accountant but carried out by others.** | BR-PAY-012, BR-PAY-002 | Keep the owner. Record Delivery Personnel (STK-07) and Store Staff (STK-10) as participants. | UBD-12, UBD-19 |
| OWN-10 | **Store stock alignment involves a role with no identifier in BA-002.** | BR-INV-014, BR-INV-012 | Keep the owners. Record Store Staff (STK-10) as a participant. | UBD-01, UBD-47 |
| OWN-11 | **The Accountant both sets the exchange rate and reconciles in it.** | BR-CUR-003 | Keep the owner. The Business Owner approves the policy and reviews rate changes (SOD-07). | UBD-07, UBD-08 |
| OWN-12 | **Staff onboarding and data validation are owned by the Administrator but need the development team.** | BR-MIG-004, BR-MIG-008 | Keep the owner. Record the Software Development Team (STK-13) as a participant. | UBD-48 |
| OWN-13 | **Post-launch support has a business owner but no technical party.** | BR-MIG-010 | Keep the Business Owner as owner. Name who provides technical support. | UBD-48 |
| OWN-14 | **The Business Owner owns many requirements directly.** | See Section 18.2 | No change proposed. The Business Owner should name delegates so that ownership does not become a bottleneck. | UBD-27, UBD-30 |

### 18.5 Requirements That Affect External Stakeholders

| External stakeholder | Requirements affected |
|---|---|
| STK-08 Supplier | BR-INV-007, BR-SUP-001 to BR-SUP-007 |
| STK-09 Customer | Most of BR-CAT, BR-CUS, BR-SAL, BR-LOC, and BR-NOT; BR-FUL-001, BR-FUL-002, BR-FUL-010; BR-SEC-010 |
| STK-11 Payment Gateway Provider | BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-PAY-010, BR-CUR-005 |
| STK-12 Third-Party Delivery Provider | BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-FUL-014, BR-PAY-002, BR-PAY-012 |
| STK-15 Legal and Regulatory Authorities | BR-CUS-005, BR-SEC-003, BR-SAL-008, BR-RET-002, BR-ORD-006 |

---

## 19. External Stakeholder Dependencies

The business depends on the parties below. For each, the business remains accountable to its customers, whatever the external party does.

| External party | Stakeholder | What the business depends on it for | BA-002 dependency | Open decision | Requires a system account? |
|---|---|---|---|---|---|
| Suppliers | STK-08 | Goods delivered as ordered. | — | UBD-39 | No |
| Payment gateway provider | STK-11 | Verified online payments, refunds, settlement. | DEP-03 | UBD-10, UBD-11 | No |
| Delivery provider, if used | STK-12 | Delivery, confirmation, cash handling. | DEP-04 | UBD-12, UBD-13, UBD-14 | Not decided |
| Legal and regulatory authorities | STK-15 | Nothing is provided; obligations must be met. | DEP-08 | UBD-22, UBD-23, UBD-29 | No |
| Legal and tax advisers | Not a stakeholder | Identifying the obligations. | DEP-08 | UBD-29 | No |
| Notification service provider | Not a stakeholder | Delivering messages to customers. | DEP-07 | UBD-25 | No |
| Software development team | STK-13 | Building the platform. | — | UBD-30 | Not for business operation |
| Platform operations and maintenance | STK-14 | Keeping the platform running. | — | UBD-48 | Not for business operation |

**What each external dependency needs from the business**

| Dependency | The business must | Proposed lead |
|---|---|---|
| Payment provider | Select a provider, complete its onboarding, and learn its settlement currencies. | Business Owner, with the Accountant |
| Delivery | Decide the delivery model, areas, and charges, and agree how cash is handed over. | Business Owner, with the Order Manager |
| Legal and tax | Obtain qualified advice and approve policies that comply. | Business Owner, with the Accountant |
| Notifications | Choose channels. | Business Owner, with Customer Support |
| Development | Give timely decisions and approvals. | The formal approver (UBD-30) |

---

## 20. Stakeholder Communication Plan

This plan proposes **what** engagement is needed, **with whom**, and **what it should produce**. It does not state channels, meeting schedules, or availability, because none are known (UBD-49).

| ID | Engagement | Purpose | Who takes part | What is brought | What it produces |
|---|---|---|---|---|---|
| ENG-01 | Requirements review | Confirm that BA-001 to BA-003 describe what the business needs. | Business Owner; Project Owner, if a different party; each role for its own area | The documents; a list of Proposed items needing a decision | Approved, changed, or rejected items, recorded in a document revision |
| ENG-02 | Business decision approval | Resolve unresolved decisions. | The decision-maker in Section 15.3; those consulted | The decision, its options, and what each affects | A recorded decision; the UBD closed in BA-002 |
| ENG-03 | Scope changes | Decide on a change to approved scope or to a Confirmed decision. | Business Owner; the formal approver; affected roles; Development Team | The change, its reason, and its effect on scope and release | A recorded decision; revised documents |
| ENG-04 | Operational discovery | Learn how the business works today. | Each staff role; Store Staff; the Business Owner | The interview questions of Section 21 | Answers recorded against DISC items; BA-002 Section 10 completed |
| ENG-05 | Design review | Check that proposed designs fit how staff will work. | The roles that will use what is designed; Customers through research | Designs produced in later phases | Comments and acceptance by the affected roles |
| ENG-06 | Acceptance testing | Confirm that the platform meets the acceptance criteria. | The validating stakeholders in Section 24 | The acceptance criteria BAC-01 to BAC-34 | Recorded acceptance or defects |
| ENG-07 | Staff training | Prepare each staff member for their role. | All staff roles; Store Staff; Delivery Personnel as far as their part requires | The agreed procedures | A record of who was trained for which role (BAC-31) |
| ENG-08 | Launch readiness | Decide whether to begin trading. | The formal approver; all accountable roles | The readiness criteria and their status | A recorded launch decision (BAC-31) |
| ENG-09 | Post-launch feedback | Find and resolve problems after launch. | All staff roles; Platform Operations and Maintenance; Customers through support | Problems raised and their status | Tracked problems and their resolution (BAC-34) |

**Principles proposed.** Communicate in the language each stakeholder works in. Bring decisions prepared, so that the decision-maker's time is used for deciding. Record every decision. Tell the people affected by a decision what was decided.

**Not yet known.** Preferred channels, languages, availability, and how often each stakeholder can take part (UBD-49).

---

## 21. Stakeholder Discovery and Interview Plan

### 21.1 Purpose

Nothing is known about how the business operates today (BA-002 Section 10). The questions below are intended to collect that information and to move unresolved decisions forward.

**No interviews have been held, and no answers are recorded or implied.** Questions are open, and none presumes that the business uses any particular system, record, or practice. The **Links** column shows the discovery items, decisions, and requirements each answer would inform.

Where one person holds several roles, the question sets should be combined for that person.

### 21.2 Business Owner Interview

| ID | Question | Links |
|---|---|---|
| IQ-01 | What do you want the online channel to achieve for the business, and how will you judge whether it has? | OBJ-01, SC-01, UBD-34 |
| IQ-02 | What products does the business sell, how are they grouped today, and which do you intend to sell online first? | DISC-01, UBD-31 |
| IQ-03 | Through which channels does the business sell today, and which will continue once the platform is in use? | DISC-06, UBD-01 |
| IQ-04 | Will goods sold in the store come from the same stock as goods sold online? | ASM-10, UBD-01, BR-INV-014 |
| IQ-05 | Who decides matters about this project, and who signs off documents and the launch? Is the person who commissioned the project the same person who owns the business? | UBD-30 |
| IQ-06 | Who works in the business, and who is responsible for stock, orders, money, and customers today? Does anyone do several of these? | DISC-15, UBD-27, UBD-43 |
| IQ-07 | Who is trusted today to change prices, give refunds, and correct stock? Who checks those actions? | UBD-44, UBD-45, BR-SEC-002 |
| IQ-08 | How are prices set and changed today, and in which currency or currencies are they kept? | DISC-05, BR-CUR-001 |
| IQ-09 | What are the business's current practices on returns, refunds, and cancellations? | DISC-16, UBD-20, UBD-21, UBD-40 |
| IQ-10 | What budget and timing do you have in mind, and is there a date the launch must meet? | UBD-35, UBD-36 |
| IQ-11 | How many customers and orders do you expect online, and on what is that expectation based? | UBD-34 |
| IQ-12 | Where are the store and the stock, and where should customers be able to collect orders? | UBD-32, BR-INV-001 |
| IQ-13 | What information do you look at today to run the business, and what do you wish you had? | DISC-14, BR-RPT-008 |
| IQ-14 | Who will look after the platform technically once it is running? | UBD-48, BR-MIG-010 |
| IQ-15 | How do you and your staff prefer to be consulted, and in which language? | UBD-49, UBD-24 |

### 21.3 Inventory Staff Interview

| ID | Question | Links |
|---|---|---|
| IQ-16 | How is stock recorded today, and by whom? | DISC-02, UBD-02 |
| IQ-17 | Do products carry identifiers today? Are they unique, and is every variant identified separately? | DISC-03, UBD-06, BR-CAT-004 |
| IQ-18 | When was stock last counted, how is it counted, and how well did the count agree with the records? | DISC-04, UBD-05, BR-MIG-005 |
| IQ-19 | What happens when goods arrive from a supplier? Who checks them, and what is recorded? | DISC-12, BR-INV-007, BR-SUP-002 |
| IQ-20 | What happens when the quantity or condition of a delivery is wrong? | DISC-12, BR-SUP-003, UBD-39 |
| IQ-21 | How often do stock records turn out to be wrong, and what are the usual causes? | DISC-02, BR-INV-012, RSK-16 |
| IQ-22 | What happens to damaged goods, and to goods that customers bring back? | BR-INV-009, BR-INV-010, BR-RET-006 |
| IQ-23 | How do you know when to reorder a product? | DISC-11, BR-INV-011 |
| IQ-24 | Where is stock kept, and is there a way to keep some of it apart from what the store sells? | UBD-01, UBD-32, BR-INV-001 |
| IQ-25 | How quickly could a sale in the store be reflected in a stock record, and who would do it? | UBD-01, UBD-47, BR-INV-014 |

### 21.4 Order and Fulfillment Staff Interview

| ID | Question | Links |
|---|---|---|
| IQ-26 | Does the business take orders for later delivery or collection today? If so, how are they taken and tracked? | DISC-07, BR-ORD-003 |
| IQ-27 | Who would pick and pack online orders, and where? | UBD-27, BR-FUL-003, BR-FUL-004 |
| IQ-28 | Does the business deliver to customers today? Who delivers, to which areas, and at what charge? | UBD-12, UBD-13, UBD-14 |
| IQ-29 | How does the person delivering confirm a delivery and account for cash collected? | UBD-12, UBD-19, BR-PAY-012 |
| IQ-30 | What happens today when a delivery cannot be made or the customer refuses the goods? | UBD-19, BR-FUL-012 |
| IQ-31 | Where in the store could orders wait for collection, and who would hand them over? | UBD-32, UBD-47, BR-FUL-008 |
| IQ-32 | How would staff be sure they are handing an order to the right person? | UBD-17, BR-FUL-010 |
| IQ-33 | How long could the store hold an order that is not collected, and what should then happen to it? | UBD-18, BR-FUL-013 |
| IQ-34 | During which hours can orders be prepared, delivered, and collected? | UBD-33 |
| IQ-35 | What goes wrong most often with orders today, and how is it put right? | DISC-07, BR-ORD-010 |

### 21.5 Accountant Interview

| ID | Question | Links |
|---|---|---|
| IQ-36 | How are sales, takings, and refunds recorded today, and how often are they checked? | DISC-13, DISC-08, UBD-46 |
| IQ-37 | Which payment methods does the business accept today, and how are takings banked? | DISC-08, UBD-11 |
| IQ-38 | How does the business handle USD and KHR today? Does it keep its accounts in one currency? | DISC-08, UBD-10, BR-CUR-007 |
| IQ-39 | Which exchange rate does the business use today, where does it come from, and how often does it change? | UBD-07, UBD-08, BR-CUR-003 |
| IQ-40 | How are KHR amounts rounded when customers pay or receive change? | UBD-09, BR-CUR-009 |
| IQ-41 | How are refunds given today, who authorizes them, and how are they recorded? | UBD-21, UBD-44, BR-RET-003 |
| IQ-42 | Which taxes apply to the business's sales, and how are they shown to customers? | UBD-22, BR-SAL-008 |
| IQ-43 | What invoices or receipts must the business issue, and what must they contain? | UBD-23 |
| IQ-44 | How is cash handled, counted, and handed over today? Who checks it? | DISC-08, UBD-19, BR-PAY-012 |
| IQ-45 | Does the business record what it pays for goods, and is that needed from the first day of online trading? | UBD-42, BR-SUP-005 |
| IQ-46 | What do you need from the platform to reconcile a period without rebuilding figures by hand? | BR-PAY-010, BR-RPT-009 |
| IQ-47 | Are you an employee of the business or an outside adviser, and how often do you work on its accounts? | UBD-46 |

### 21.6 Customer Support Interview

| ID | Question | Links |
|---|---|---|
| IQ-48 | How do customers contact the business today? | DISC-16, UBD-26 |
| IQ-49 | What do customers ask about most often? | DISC-16, BR-CUS-009 |
| IQ-50 | What do customers complain about, and how are complaints resolved? | DISC-16, BR-CUS-009 |
| IQ-51 | What happens today when a customer wants to cancel? | UBD-40, BR-ORD-005 |
| IQ-52 | What happens today when a customer wants to return a product? | UBD-20, BR-RET-001, BR-RET-002 |
| IQ-53 | What happens today when a customer asks for money back? Who decides? | UBD-21, UBD-44, BR-RET-003 |
| IQ-54 | To whom do you pass a problem you cannot resolve yourself? | BR-ORD-010, UBD-27 |
| IQ-55 | In which languages do customers contact the business? | BR-LOC-008, BR-CUS-007 |
| IQ-56 | Is any record kept of customers or of their enquiries? | DISC-09, UBD-04, BR-MIG-003 |

### 21.7 Store Staff Interview

Store Staff were added as a stakeholder in this document. These questions supplement the sets above.

| ID | Question | Links |
|---|---|---|
| IQ-57 | How is a sale in the store recorded today? | DISC-06, UBD-02, UBD-01 |
| IQ-58 | How busy is the store, and how much time could staff give to handing over online orders? | UBD-47, BR-FUL-008 |
| IQ-59 | How would you know that an item on the shelf is being held for an online order? | UBD-01, BR-INV-003 |
| IQ-60 | Which means of payment does the store accept, and how would a payment at pickup be recorded? | BR-PAY-003, BR-PAY-012, BRA-04 |

### 21.8 Customer Discovery

Customers cannot be interviewed as a single stakeholder. The following are **research questions**, to be answered by whatever customer research the business chooses to carry out. No findings exist, and none are implied.

| ID | Research question | Links |
|---|---|---|
| CQ-01 | In which language do customers prefer to shop, and does it differ from the language they prefer for messages? | BR-LOC-001 to BR-LOC-003, BR-LOC-008 |
| CQ-02 | How do customers currently find and buy products of the kind the business sells? | DISC-06, BR-CAT-009 |
| CQ-03 | Which payment methods do customers expect to use online, and which do they trust? | UBD-11, BR-PAY-001 |
| CQ-04 | In which currency do customers expect to see prices and to pay? | UBD-10, BR-CUR-005 |
| CQ-05 | When do customers prefer delivery, and what do they expect of its cost and speed? | UBD-13, UBD-14, BR-FUL-001 |
| CQ-06 | When do customers prefer to collect from the store, and what would make collection convenient? | UBD-32, UBD-33, BR-FUL-002 |
| CQ-07 | Do customers expect to buy without creating an account, and what would lead them to create one? | BR-CUS-001, BR-CUS-002 |
| CQ-08 | How do customers expect to be told about their order, and through which channel? | UBD-25, BR-NOT-001 |
| CQ-09 | What makes customers trust, or distrust, buying online from a local retailer? | BR-CUS-005, RSK-20 |
| CQ-10 | What do customers expect if they want to cancel, return, or be refunded? | UBD-20, UBD-21, UBD-40 |

---

## 22. Stakeholder Conflicts and Resolution

The conflicts below are **anticipated** from the roles and requirements. They have not been reported by any stakeholder, because none has yet been consulted. They are recorded so that they can be raised deliberately instead of surfacing after launch.

| ID | Potential conflict | Between | Nature | Proposed route to resolution | Decides |
|---|---|---|---|---|---|
| SCF-01 | Store sales and online availability | Store Staff; Inventory Manager; Order Manager; Customers | The store wants to sell whatever is on the shelf. The platform has promised some of it to online customers. | Decide the approach to store stock, and explain to Store Staff their part in it. | Business Owner (DA-05, UBD-01) |
| SCF-02 | Speed of fulfillment and control | Order Manager; Accountant; Inventory Manager | Orders move fastest when checks are skipped. Controls take time. | Agree which checks are required before an order is released, and keep them few. | Business Owner (Level 2) |
| SCF-03 | Generous refunds and financial control | Customer Support Representative; Accountant | Support wants to satisfy the customer. Finance wants refunds justified and approved. | A published policy, and a clear approval route with a known turnaround. | Business Owner (DA-12, DA-13) |
| SCF-04 | Guest convenience and order security | Customers; Business Owner; Order Manager; Accountant | Fewer checks make buying easier but allow false orders and refused deliveries. | Decide what a guest must provide, and how an order is confirmed before it is prepared. | Business Owner (UBD-16) |
| SCF-05 | Holding stock for unpaid orders | Business Owner; Inventory Manager; Customers | A long holding period keeps a sale alive but locks stock. A short one loses sales. | Decide the holding period for unpaid orders and for uncollected pickup orders. | Business Owner (UBD-15, UBD-18) |
| SCF-06 | Breadth of the Administrator's access | Administrator; Business Owner | Broad access is convenient. It also bypasses separation of duties. | Limit the Administrator's authority as proposed in Section 16.2, and review access changes. | Business Owner (UBD-27) |
| SCF-07 | Launch date and readiness | Business Owner; Project Owner; Inventory Manager; Accountant | Pressure to launch conflicts with stock counts, training, and open decisions. | Agree readiness criteria in advance, and decide the launch against them. | The formal approver (DA-19, UBD-28) |
| SCF-08 | Bilingual content and speed of publishing | Administrator; Business Owner | Complete content in two languages slows the addition of products. | Decide the minimum information a product needs before publication. | Business Owner (UBD-41) |
| SCF-09 | Pickup work and serving walk-in customers | Store Staff; Order Manager; Customers | Handing over online orders takes staff away from customers in the store. | Design the pickup procedure with Store Staff, and decide who directs them. | Business Owner (UBD-47) |
| SCF-10 | One person, several roles | Any staff member holding more than one role | The roles' duties compete for time, and one role's control depends on the other. | Decide who holds which role, and adopt the controls of Section 16.4. | Business Owner (DA-15) |
| SCF-11 | Who decides | Project Owner; Business Owner | Each may assume the other decides, or both may decide differently. | Confirm the decision model. | Both parties (UBD-30) |

**General approach proposed.** Raise the conflict with the stakeholders concerned. State the options and what each costs each party. Take it to the decision-maker in Section 15.3. Record the decision and tell those affected.

---

## 23. Stakeholder Risks

These risks concern the stakeholders themselves. They add to, and do not replace, the risk register in BA-001 Section 21. Likelihood is not rated.

| ID | Risk | Consequence | Proposed response | Related |
|---|---|---|---|---|
| SRK-01 | Decision authority is unclear. | Decisions stall, are made twice, or are made by someone without authority. | Confirm the decision model first. | UBD-30, RSK-01 |
| SRK-02 | Stakeholders are not available for discovery. | Current operations stay unknown; the transition cannot be planned. | Agree with the Business Owner who will take part and when. | BRA-07, UBD-49 |
| SRK-03 | Roles are concentrated in very few people. | Separation of duties cannot be achieved; approvals become a bottleneck. | Adopt the compensating controls of Section 16.4. | UBD-27, UBD-43 |
| SRK-04 | Store Staff are not engaged. | Store sales are not reflected online, and the platform oversells. | Involve Store Staff in choosing and designing the approach; train them. | UBD-01, UBD-47, RSK-15 |
| SRK-05 | One person holds knowledge nobody else has. | Operations stop when that person is absent. | Record procedures; train a second person for each critical activity. | RSK-12 |
| SRK-06 | Staff resist changing how they work. | Procedures are not followed; records become unreliable. | Involve staff in discovery and design review; train before launch. | RSK-12, BR-MIG-007, BR-MIG-008 |
| SRK-07 | External providers are selected late. | Requirements that depend on them cannot be completed; launch slips. | Begin payment and delivery decisions early. | UBD-11, UBD-12, RSK-04 |
| SRK-08 | The Accountant is not available often enough. | Reconciliation is infrequent, and discrepancies are found late. | Establish how often reconciliation is needed and who does it. | UBD-46, RSK-03 |
| SRK-09 | Proposed responsibilities are treated as approved. | Design and permissions are built on assignments the business never agreed. | Keep every assignment marked Proposed until approved. | UBD-27, UBD-30 |
| SRK-10 | Nobody is responsible for the platform after launch. | Faults are not corrected; staff have nowhere to turn. | Name who provides technical support before launch. | UBD-48, BR-MIG-010 |
| SRK-11 | Customer needs are assumed, not researched. | The storefront does not suit how customers actually buy. | Carry out customer discovery before design. | CQ-01 to CQ-10 |
| SRK-12 | Accountability for collected cash is unclear. | Cash is lost between collection and handover. | Decide the handover procedure and who compares collection with handover. | UBD-19, RSK-05, SOD-03 |
| SRK-13 | A role exists on paper with nobody to perform it. | An activity has an accountable role but is never done. | Map each role to a named person during the stakeholder review. | UBD-27, UBD-43 |

---

## 24. Stakeholder Acceptance Responsibilities

The acceptance criteria are those of BA-002 Section 29. **No new criteria are created.** This section proposes who validates each area and who signs it off.

- **Validates** is the stakeholder who checks the criterion in practice.
- **Supports** are those who help.
- **Signs off** is the stakeholder who accepts the result on behalf of the business. Final sign-off of the launch depends on UBD-30.

A stakeholder should not be the only one to validate a control over their own work. Staff access controls and audit records are therefore proposed to the Business Owner, not to the Administrator.

| Area | Acceptance criteria | Validates (proposed) | Supports | Signs off (proposed) |
|---|---|---|---|---|
| Product catalog readiness | BAC-01, BAC-29 | Administrator (STK-02) | Inventory Manager | Business Owner (STK-01) |
| Inventory accuracy | BAC-08, BAC-09, BAC-20, BAC-21, BAC-30 | Inventory Manager (STK-03) | Store Staff; Order Manager | Business Owner (STK-01) |
| Opening stock | BAC-22 | Inventory Manager (STK-03) | Store Staff; Accountant | Business Owner (STK-01) |
| Customer checkout | BAC-04, BAC-05, BAC-06, BAC-07, BAC-10 | Customer Support Representative (STK-06) | Order Manager | Business Owner (STK-01) |
| Payment processing | BAC-11, BAC-12 | Accountant (STK-05) | Order Manager; the Payment Gateway Provider's test facilities | Business Owner (STK-01) |
| Payment reconciliation | BAC-26 | Accountant (STK-05) | Order Manager | Business Owner (STK-01) |
| Delivery operations | BAC-15, BAC-17 | Order Manager (STK-04) | Delivery Personnel; Inventory Manager | Business Owner (STK-01) |
| Pickup operations | BAC-16, BAC-17 | Order Manager (STK-04) | Store Staff | Business Owner (STK-01) |
| Refund processing | BAC-18, BAC-19 | Accountant (STK-05) | Customer Support Representative; Order Manager for cancellation | Business Owner (STK-01) |
| Staff access controls | BAC-23, BAC-32 | Business Owner (STK-01) | Administrator | Business Owner (STK-01) |
| Audit records | BAC-24 | Business Owner (STK-01) | Administrator | Business Owner (STK-01) |
| Customer notifications | BAC-25 | Customer Support Representative (STK-06) | Order Manager | Business Owner (STK-01) |
| Khmer and English storefront content | BAC-02, BAC-03 | Administrator (STK-02) | A Khmer-speaking reviewer; Accountant for converted prices | Business Owner (STK-01) |
| Business reporting | BAC-27 | Business Owner (STK-01) | Accountant; Inventory Manager; Order Manager | Business Owner (STK-01) |
| Data migration | BAC-29, BAC-22 | Administrator (STK-02) | Inventory Manager; Software Development Team | Business Owner (STK-01) |
| Commercial launch readiness | BAC-30, BAC-31, BAC-33, BAC-34 | Business Owner (STK-01) | All accountable roles; Project Owner | The formal approver (UBD-30) |
| Order records and customer support | BAC-13, BAC-14, BAC-28 | Order Manager (STK-04) | Accountant; Customer Support Representative | Business Owner (STK-01) |

All 34 acceptance criteria of BA-002 are assigned to a validating stakeholder. The last row covers criteria that fall outside the sixteen areas named for this analysis. BAC-17, BAC-22, BAC-29, and BAC-30 each appear in two areas because both rely on them.

Data migration has no launch criterion of its own. Any data that is loaded is covered by BAC-29 and BAC-22. The requirements that apply only if the business decides to migrate data, BR-MIG-003 and BR-MIG-011, are accepted against their own rows in BA-002 Section 14.

---

## 25. Unresolved Decisions

No decision is resolved by this document. All 42 unresolved decisions of BA-002 Section 31 remain open, with their identifiers and classifications unchanged.

### 25.1 Existing Decisions That Concern Stakeholders

| ID | Decision (BA-002) | Why it matters to this document |
|---|---|---|
| UBD-01 | Existing retail inventory synchronization | Determines the responsibilities of Store Staff and the Inventory Manager (Section 13.3). |
| UBD-02 | Existing inventory and sales systems | Determines who is involved in any future integration. |
| UBD-10 | Payment settlement currencies | Shapes the Accountant's reconciliation. |
| UBD-11 | Payment gateway selection | Identifies STK-11. |
| UBD-12 | Delivery provider selection | Identifies whether STK-12 exists, and what Delivery Personnel do. |
| UBD-16 | Guest order verification | Determines what Customer Support may disclose, and to whom. |
| UBD-17 | Pickup verification | Determines what Store Staff must do. |
| UBD-18 | Uncollected pickup orders | Determines who resolves them. |
| UBD-19 | Failed delivery procedures and cash handover | Determines accountability for cash. |
| UBD-20 | Return eligibility | Determines what Customer Support may decide. |
| UBD-21 | Refund policies | Determines the refund approval route. |
| UBD-24 | Administration Dashboard languages | Affects every staff user. |
| UBD-25 | Notification channels | Affects Customer Support and Customers. |
| UBD-26 | Customer support channels | Determines how Customer Support works. |
| UBD-27 | Staff responsibilities | The central open question of this document. |
| UBD-28 | Commercial launch readiness | Determines who signs off. |
| UBD-29 | Legal and regulatory obligations | Identifies what STK-15 requires. |
| UBD-30 | Decision-maker and approver | Not resolved. A model is proposed in Section 15. |
| UBD-39 | Advanced procurement policies | Determines approval of purchasing. |
| UBD-40 | Cancellation policy | Determines who may cancel. |
| UBD-41 | Minimum product information before publication | Determines when the Administrator may publish. |

### 25.2 Decisions Raised in This Document

These continue the BA-002 numbering and use its classification. They are **not yet in BA-002**; adding them is recommended at its next revision. None duplicates an existing decision: each is distinguished from its nearest existing decision in the last column.

| ID | Decision | Classification | Relates to | How it differs from existing decisions |
|---|---|---|---|---|
| UBD-43 | The actual organizational structure of the business, and the number of staff. | Required before implementation | SRK-03, SRK-13 | UBD-27 asks who holds which role. This asks what the organization is that those roles must fit. |
| UBD-44 | Who has authority to approve refunds, and whether that authority is delegated. | Required before implementation | SOD-01, OWN-01, OWN-03 | UBD-21 concerns the refund policy. This concerns who approves under it. |
| UBD-45 | Who has authority to approve or review inventory adjustments. | Required before implementation | SOD-04, OWN-02 | UBD-27 is general. This names one authority that must be decided explicitly. |
| UBD-46 | Who carries out financial reconciliation, whether the Accountant is an employee or an outside adviser, and how often reconciliation is done. | Required before commercial launch | SOD-02, SRK-08 | UBD-10 concerns settlement currency. This concerns who reconciles and how often. |
| UBD-47 | What Store Staff are responsible for: pickup handover, payment at pickup, and their part in store stock; who directs them; and whether they use the Administration Dashboard. | Required before implementation | STK-10, SCF-09, OWN-08 | UBD-01 concerns the stock approach, and UBD-17 the verification method. This concerns the staff who carry them out. |
| UBD-48 | Who is responsible for technical maintenance and support of the platform after launch. | Required before commercial launch | STK-14, SRK-10, OWN-13 | UBD-28 concerns launch readiness. This concerns responsibility after launch. |
| UBD-49 | How stakeholders prefer to be consulted: channels, language, and availability. | Deferrable | Section 20, SRK-02 | New. |
| UBD-50 | Who owns the storefront customer experience and the catalog content, including writing and translating product information in Khmer and English. | Required before commercial launch | OWN-05, OWN-06 | UBD-41 concerns what information a product needs. This concerns who provides it. |

### 25.3 Questions Asked in the Task and Where They Are Held

| Question | Held as |
|---|---|
| Actual organizational structure | UBD-43 |
| Actual employee responsibilities | UBD-27 |
| Number of staff members | UBD-43 |
| Employees holding multiple roles | UBD-27 |
| Business decision-making authority | UBD-30 |
| Refund approval authority | UBD-44 |
| Inventory adjustment approval authority | UBD-45 |
| Financial reconciliation responsibilities | UBD-46 |
| Physical retail staff responsibilities | UBD-47 |
| Delivery personnel responsibilities | UBD-12, UBD-19 |
| Pickup staff responsibilities | UBD-47, UBD-17 |
| Technical maintenance responsibilities | UBD-48 |
| Stakeholder communication preferences | UBD-49 |
| Commercial launch sign-off | UBD-28, UBD-30 |

---

## 26. Traceability Matrix

The matrix links each stakeholder to the business objectives it serves, the requirements it is proposed to own or is affected by, the processes it owns or takes part in, the acceptance criteria it validates, and the unresolved decisions that determine its role.

For STK-01 to STK-06, objectives are those of the requirements the stakeholder is proposed to own in BA-002.

| Stakeholder | Business objectives | Business requirements | Business processes | Acceptance criteria validated | Unresolved decisions |
|---|---|---|---|---|---|
| STK-01 Business Owner | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-06, OBJ-07, OBJ-08 | Proposed owner of 30: BR-CAT (1), BR-INV (2), BR-CUS (5), BR-SAL (3), BR-CUR (3), BR-LOC (4), BR-ADM (1), BR-SEC (2), BR-RPT (3), BR-MIG (6) | Owns BPR-01, BPR-02, BPR-15; Takes part in BPR-10, BPR-12, BPR-13 | BAC-23, BAC-24, BAC-27, BAC-30, BAC-31, BAC-32, BAC-33, BAC-34 | UBD-27, UBD-30, UBD-43, UBD-44, UBD-45 |
| STK-02 Administrator | OBJ-01, OBJ-02, OBJ-03, OBJ-06, OBJ-07, OBJ-08 | Proposed owner of 20: BR-CAT (7), BR-CUS (1), BR-LOC (2), BR-ADM (4), BR-SEC (4), BR-MIG (2) | Takes part in BPR-01, BPR-15 | BAC-01, BAC-02, BAC-03, BAC-22, BAC-29 | UBD-27, UBD-41, UBD-50 |
| STK-03 Inventory Manager | OBJ-01, OBJ-03, OBJ-06, OBJ-07, OBJ-08 | Proposed owner of 31: BR-CAT (2), BR-INV (13), BR-SAL (1), BR-RET (2), BR-SUP (6), BR-ADM (1), BR-SEC (1), BR-RPT (2), BR-MIG (3) | Owns BPR-11, BPR-12, BPR-13; Takes part in BPR-06, BPR-07, BPR-08, BPR-15 | BAC-08, BAC-09, BAC-20, BAC-21, BAC-22, BAC-30 | UBD-01, UBD-05, UBD-45 |
| STK-04 Order Manager | OBJ-01, OBJ-02, OBJ-03, OBJ-04, OBJ-05, OBJ-06, OBJ-07, OBJ-08 | Proposed owner of 36: BR-CUS (1), BR-SAL (6), BR-ORD (9), BR-FUL (14), BR-LOC (1), BR-ADM (2), BR-NOT (1), BR-RPT (2) | Owns BPR-06, BPR-07, BPR-08; Takes part in BPR-03, BPR-04, BPR-05, BPR-09, BPR-14, BPR-15 | BAC-13, BAC-14, BAC-15, BAC-16, BAC-17, BAC-28 | UBD-12, UBD-17, UBD-18, UBD-19, UBD-40 |
| STK-05 Accountant | OBJ-02, OBJ-03, OBJ-04, OBJ-06, OBJ-07 | Proposed owner of 33: BR-SAL (2), BR-ORD (1), BR-PAY (12), BR-CUR (6), BR-RET (4), BR-SUP (1), BR-LOC (1), BR-ADM (1), BR-SEC (2), BR-RPT (3) | Owns BPR-03, BPR-04, BPR-05, BPR-09, BPR-10; Takes part in BPR-08, BPR-11, BPR-13, BPR-14, BPR-15 | BAC-11, BAC-12, BAC-18, BAC-19, BAC-26 | UBD-10, UBD-21, UBD-22, UBD-23, UBD-44, UBD-46 |
| STK-06 Customer Support Representative | OBJ-01, OBJ-02, OBJ-04, OBJ-05, OBJ-06 | Proposed owner of 18: BR-CUS (6), BR-RET (2), BR-LOC (1), BR-ADM (1), BR-SEC (1), BR-NOT (7) | Owns BPR-14; Takes part in BPR-02, BPR-08, BPR-10, BPR-15 | BAC-04, BAC-05, BAC-06, BAC-07, BAC-10, BAC-25 | UBD-16, UBD-20, UBD-26, UBD-40 |
| STK-07 Delivery Personnel | OBJ-04, OBJ-05 | Affected by BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-PAY-002, BR-PAY-012 | Takes part in BPR-04, BPR-06 | — | UBD-12, UBD-19 |
| STK-08 Supplier | OBJ-03 | Affected by BR-INV-007, BR-SUP | Takes part in BPR-11 | — | UBD-39 |
| STK-09 Customer | OBJ-01, OBJ-02, OBJ-05 | Beneficiary of BR-CAT, BR-CUS, BR-SAL, BR-LOC, BR-NOT | Takes part in BPR-01, BPR-02, BPR-03, BPR-06, BPR-07, BPR-09, BPR-14 | — | UBD-16, UBD-17, UBD-25, UBD-40 |
| STK-10 Store Staff | OBJ-03, OBJ-05 | Takes part in BR-FUL-008 to BR-FUL-011, BR-FUL-013, BR-PAY-003, BR-PAY-012, BR-INV-012, BR-INV-014 | Takes part in BPR-05, BPR-07, BPR-13, BPR-15 | — | UBD-01, UBD-17, UBD-47 |
| STK-11 Payment Gateway Provider | OBJ-04 | Affected by BR-PAY-001, BR-PAY-004, BR-PAY-007, BR-PAY-008, BR-PAY-010 | Takes part in BPR-03, BPR-09, BPR-10 | — | UBD-10, UBD-11 |
| STK-12 Third-Party Delivery Provider | OBJ-05 | Affected by BR-FUL-001, BR-FUL-005 to BR-FUL-007, BR-FUL-012, BR-FUL-014 | Takes part in BPR-04, BPR-06 | — | UBD-12, UBD-13, UBD-14 |
| STK-13 Software Development Team | OBJ-08 | Takes part in BR-MIG-004, BR-MIG-008 | Takes part in BPR-15 | — | UBD-30, UBD-48 |
| STK-14 Platform Operations and Maintenance | OBJ-08 | Takes part in BR-MIG-010 | — | — | UBD-48 |
| STK-15 Legal and Regulatory Authorities | OBJ-06 | Constrains BR-CUS-005, BR-SEC-003, BR-SAL-008, BR-RET-002 | — | — | UBD-22, UBD-23, UBD-29 |
| STK-16 Project Owner | OBJ-08 | BR-MIG-009 | — | — | UBD-30 |

### 26.1 Traceability Check

| Check | Result |
|---|---|
| Stakeholder identifiers STK-01 to STK-09 preserved from BA-001 | Yes; none renumbered |
| Stakeholders in the register | 16 |
| Activities with exactly one accountable role | 29 of 29 |
| Activities with at least one responsible role | 29 of 29 |
| BA-002 processes with a proposed owner | 15 of 15 |
| BA-002 requirements reviewed for ownership | 168 of 168 |
| BA-002 acceptance criteria assigned to a validating stakeholder | 34 of 34 |
| Distinct BA-001 identifiers cited, all found in BA-001 Version 1.1 or defined here | 57 |
| Distinct business requirements cited, all found in BA-002 | 137 |
| Distinct unresolved decisions cited, all found in BA-002 or defined in Section 25.2 | 48 |
| Distinct acceptance criteria cited, all found in BA-002 | 34 |
| Unresolved decisions marked resolved by this document | None |

---

## 27. Glossary

Terms defined in BA-002 Section 32 keep their meaning. The following are added.

| Term | Meaning |
|---|---|
| Accountable | Answers for the outcome of an activity. One role per activity. |
| Business role | A set of business responsibilities. Not a person, and not a system permission. |
| Compensating control | A check applied when duties that should be separated are held by one person. |
| Consulted | Gives input before an activity or decision. |
| Decision authority | The right to make a business decision. |
| Delegate | A named role to which the Business Owner passes a decision or approval. |
| Formal approver | The party who signs off documents, releases, and the launch. Not yet established. |
| Informed | Told of the outcome of an activity or decision. |
| Interaction pattern | A way in which a customer uses the platform, such as buying as a guest. Not a separate role. |
| Process owner | The role that answers for a business process as a whole. |
| Project Owner | The party that has approved the project's decisions so far. Its relationship to the Business Owner is not established. |
| RACI | A way of recording who is Responsible, Accountable, Consulted, and Informed. |
| Requirement owner | The stakeholder best placed to confirm that a business requirement is met. |
| Responsible | Performs an activity. |
| Separation of duties | Keeping apart duties that, held together, would let one person both act and conceal the act. |
| Stakeholder | A person, role, or organization that affects the platform or is affected by it. |
| Store Staff | Staff who work at the physical store. Proposed as STK-10. |

---

## 28. Document Revision History

| Version | Date | Author | Status | Description |
|---|---|---|---|---|
| 1.0 | 2026-12-06 | Business Analysis | Draft — Pending Review | Initial stakeholder analysis, derived from BA-001 Version 1.1 and BA-002 Version 1.0. Adds STK-10 to STK-16 and UBD-43 to UBD-50. |
