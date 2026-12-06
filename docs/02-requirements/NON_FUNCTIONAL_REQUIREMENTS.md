# Non-Functional Requirements

## 1. Document Control

| Field | Value |
|---|---|
| Document ID | NFR-001 |
| Document title | Non-Functional Requirements |
| Project | Commercial E-commerce Platform |
| Version | 1.1 |
| Phase | Software Requirements Engineering |
| Status | Draft — Pending Requirements Review |
| Parent document | SRS-001 Software Requirements Specification, Version 1.1 |
| Related documents | FR-001 Functional Requirements, Version 1.1; UC-001 Version 1.0; AC-001 Version 1.0 |
| Consolidation | SRS-001 Section 30 (Task 10) |
| Business baseline | Consolidated Phase 01 documentation; formal Business Owner approval pending |
| Repository baseline | Commit `351e478eeb4d3e91df48575d461c1273acc24c03` (`main` and `origin/main`) |
| Date | 2026-12-06 |
| Approval status | Pending |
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
| `docs/02-requirements/FUNCTIONAL_REQUIREMENTS.md` | FR-001 | 1.0 | Draft — Pending Requirements Review | 1271 |

Reported figures checked against the files: 180 business requirements (reported 180), 331 business rules (reported 331), 356 SRS requirements (reported 356), 42 non-functional SRS requirements (reported 42), 219 functional requirements (reported 219). All agree.

---

## 2. Introduction

### 2.1 Purpose

This document turns the quality expectations of SRS-001 into requirements that architecture, implementation, testing, deployment, and operations can act on and verify. Functional behaviour stays in FR-001; this document states how well, how safely, and how reliably that behaviour must be delivered.

### 2.2 Functional Behaviour and Quality Attributes

A functional requirement says what the system does, for example "reserve stock at placement" (FR-INV-015). A non-functional requirement says what must hold while it does so, for example "never more reservations than available stock, however many customers order at once" (NFR-INT-002). Where FR-001 already states a behaviour, this document adds only the quality condition and its verification.

### 2.3 Guidance Used

ISO/IEC 25010 (quality characteristics), ISO/IEC/IEEE 29148 (requirement quality), the OWASP Application Security Verification Standard and OWASP Top 10 (security), and WCAG 2.2 Level AA (accessibility) were used as guidance. No certification, compliance, conformance, or successful verification is claimed.

### 2.4 Technical Direction

The technology stack in BA-001 Section 18 and SRS-001 Section 10.2 (Java 21, Spring Boot, Next.js, React, TypeScript, PostgreSQL, Redis, object storage, Docker, AWS, modular monolith) has the status **Proposed — not a finalized architecture decision**. The requirements here are written to hold whatever technology is chosen. None requires microservices, container orchestration, distributed databases, multi-region deployment, or multiple warehouses.

### 2.5 Engineering Targets

Where a measurable value is needed and the business has not set one, this document proposes an **engineering target**. Every such value appears in the register of Section 9 with its rationale, assumptions, measurement conditions, validation method, approval authority, and the conditions that would require revision. Proposed targets are not business commitments or service-level agreements. Workloads in Section 5 are hypothetical test profiles, not forecasts.

### 2.6 Not Contained

Functional behaviour (FR-001), use cases and acceptance criteria (Tasks 10–11), architecture, database design, infrastructure configuration, and any implementation. No payment provider, currency policy, legal retention period, or monitoring vendor is selected.

---

## 3. Conventions

### 3.1 Requirement Rows

| Column | Content |
|---|---|
| ID | `NFR-[DOMAIN]-NNN`, numbered from 001 in each domain without gaps |
| Requirement | **Title.** One normative statement, followed in italics by the business rationale |
| Measure and verification | The measurable target or objective condition; the environment and methods (Section 3.3) |
| Sources | SRS, FR, and BA identifiers; business requirements inherited from SRS sources; applicable acceptance criteria |
| Modules | FR-001 modules affected (M01 to M17) or All |
| Priority, release, maturity | Derived from SRS sources as in FR-001 Section 2.2; where no SRS source applies, the priority is proposed |
| Dependencies | Open business decisions and target register entries |
| Violation impact | What happens if the requirement is not met |

### 3.2 Maturity

| Maturity | Meaning here |
|---|---|
| Established Baseline | Restates a confirmed business requirement as a quality condition |
| Selected — Pending Formal Business Approval | Restates a project-owner selection |
| Derived | Follows necessarily from established or selected requirements |
| Proposed | An engineering control or practice recommended here; requires review |
| Proposed engineering target | A Proposed requirement whose measure is a value from Section 9 |
| Conditional | Cannot be finalized until a named business decision is made |
| Deferred | Waits for a deferred decision (payment and currency) |

A requirement takes the least mature status of its SRS sources; it may be marked less mature than that, never more.

### 3.3 Environments and Verification Methods

| Code | Meaning |
|---|---|
| LOC | Local development environment |
| TST | Test environment resembling production (NFR-DEP-003) |
| PRD | Production, observed after launch |
| IN | Inspection or review |
| AN | Analysis |
| DM | Demonstration |
| AT | Automated functional test |
| IT | Integration or fault-injection test |
| CT | Concurrency test |
| ST | Security test |
| PT | Performance or load test |
| AXT | Accessibility test, automated and manual |
| UT | Usability evaluation |
| RT | Restoration test |
| MON | Production monitoring |

---

## 4. Overview

| Domain | Requirements | Established | Derived | Selected | Proposed | Proposed engineering target | Conditional | Deferred | Must | Should | Could |
|---|---|---|---|---|---|---|---|---|---|---|---|
| [SEC Security](#61-security-sec) | 35 | 2 | 10 | 1 | 11 | 9 | 2 | 0 | 35 | 0 | 0 |
| [PRV Privacy](#62-privacy-prv) | 9 | 1 | 1 | 0 | 4 | 0 | 3 | 0 | 8 | 1 | 0 |
| [PER Performance](#63-performance-per) | 7 | 0 | 0 | 0 | 0 | 2 | 4 | 1 | 6 | 1 | 0 |
| [SCL Scalability](#64-scalability-scl) | 6 | 0 | 0 | 0 | 2 | 0 | 4 | 0 | 5 | 1 | 0 |
| [AVL Availability](#65-availability-avl) | 5 | 0 | 1 | 0 | 1 | 0 | 3 | 0 | 5 | 0 | 0 |
| [REL Reliability](#66-reliability-rel) | 13 | 1 | 5 | 1 | 2 | 1 | 3 | 0 | 13 | 0 | 0 |
| [INT Data Integrity and Concurrency](#67-data-integrity-and-concurrency-int) | 16 | 1 | 9 | 3 | 2 | 0 | 1 | 0 | 15 | 1 | 0 |
| [REC Backup and Recovery](#68-backup-and-recovery-rec) | 11 | 0 | 0 | 0 | 2 | 0 | 9 | 0 | 10 | 1 | 0 |
| [OBS Observability and Auditability](#69-observability-and-auditability-obs) | 11 | 0 | 2 | 0 | 5 | 0 | 4 | 0 | 7 | 4 | 0 |
| [MNT Maintainability](#610-maintainability-mnt) | 8 | 0 | 0 | 0 | 8 | 0 | 0 | 0 | 2 | 6 | 0 |
| [TST Testability and Quality Assurance](#611-testability-and-quality-assurance-tst) | 11 | 0 | 0 | 0 | 8 | 1 | 2 | 0 | 9 | 1 | 1 |
| [USA Usability and Responsive Design](#612-usability-and-responsive-design-usa) | 10 | 0 | 1 | 3 | 6 | 0 | 0 | 0 | 7 | 3 | 0 |
| [ACC Accessibility](#613-accessibility-acc) | 13 | 0 | 1 | 12 | 0 | 0 | 0 | 0 | 13 | 0 | 0 |
| [LOC Localization](#614-localization-loc) | 9 | 2 | 0 | 2 | 4 | 0 | 1 | 0 | 8 | 1 | 0 |
| [CMP Compatibility](#615-compatibility-cmp) | 5 | 0 | 0 | 1 | 4 | 0 | 0 | 0 | 4 | 1 | 0 |
| [DEP Deployability and Environment Management](#616-deployability-and-environment-management-dep) | 8 | 0 | 0 | 0 | 5 | 2 | 1 | 0 | 6 | 2 | 0 |
| [CFG Configuration](#617-configuration-cfg) | 4 | 0 | 1 | 0 | 2 | 0 | 1 | 0 | 3 | 1 | 0 |
| [RES Resource Efficiency](#618-resource-efficiency-res) | 6 | 0 | 0 | 0 | 1 | 2 | 3 | 0 | 1 | 4 | 1 |
| **Total** | **187** | **7** | **31** | **23** | **67** | **17** | **41** | **1** | **157** | **28** | **2** |

All 187 requirements target Release 1. 49 requirements carry a proposed priority, marked "(proposed)" in the tables; where it differs from the priority their SRS sources would give, both are shown. Proposed priorities need review with the requirements.

**Foundational requirements.** These must be in place before feature implementation begins, not added at the end: authorization (NFR-SEC-013, NFR-SEC-014, NFR-SEC-015, NFR-SEC-017), secrets and environment separation (NFR-SEC-029, NFR-SEC-030), inventory and record integrity (NFR-INT-001, NFR-INT-002, NFR-INT-008, NFR-INT-016, NFR-REL-001, NFR-REL-002), audit (NFR-OBS-009, NFR-OBS-010), module boundaries and migration discipline (NFR-MNT-001, NFR-MNT-005, NFR-DEP-005), and testability (NFR-TST-001, NFR-TST-002, NFR-TST-005, NFR-TST-006).

---

## 5. Workload Profiles and Measurement

The profiles below are **hypothetical** test inputs chosen to exercise the system. They are not forecasts of traffic, sales, or customers (UBD-34) and must be replaced when real figures exist.

| Profile | Name | Definition | Used by |
|---|---|---|---|
| WP-1 | Baseline (hypothetical) | 100 concurrent storefront sessions browsing and searching; 20 order placements per minute; 10 concurrent staff users performing order, fulfillment, and inventory operations. | TGT-11 |
| WP-2 | Peak (hypothetical) | Three times WP-1 in every dimension, sustained as TGT-12 states. | TGT-01, TGT-02, TGT-03, TGT-04, TGT-05, TGT-06, TGT-07, TGT-10, TGT-11, TGT-12 |
| WP-C | Contention (hypothetical) | 50 simultaneous placements, each for one unit, of a SKU with 10 units of available online stock; repeated with mixed quantities and with concurrent cancellations. | TGT-04, TGT-11 |
| WP-D | Growth data set (hypothetical) | 5,000 products; 20,000 SKUs; 50,000 customer accounts; 200,000 orders; 2,000,000 stock movements; 5,000,000 audit entries; 50,000 product images. | TGT-01, TGT-02, TGT-05, TGT-07, TGT-11, TGT-12 |

**Measurement boundaries.** Server response time is measured at the application boundary and excludes network transfer, browser rendering, and external provider time, each of which is reported separately (NFR-PER-002). Page experience is measured in a browser and includes network and rendering. Percentiles are calculated per operation over a full test run, excluding warm-up.

---

## 6. Non-Functional Requirements

### 6.1 Security (SEC)

Security is a Release 1 foundation. Authentication protocols, libraries, identity providers, and token formats are left to security design. Sections 7.1 to 7.3 and 7.7 expand the critical items.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-SEC-001 | **Adaptive password hashing.** The system shall store customer and staff passwords only as salted hashes produced by an adaptive, deliberately slow password-hashing algorithm whose work factor is recorded and can be raised without forcing password resets. *A database disclosure must not reveal usable passwords.* | Inspection finds no reversible or unsalted password storage; the work factor is documented and reviewed at each security review; hashes created under an older work factor are upgraded at next sign-in. *TST; IN, ST.* | SRS-NFR-001, FR-ACC-001; BR-CUS-001, BR-SEC-003; BAC-05, BAC-32 | M01, M02 | Must Have, R1, Derived | — | Mass account takeover after any data exposure. |
| NFR-SEC-002 | **Password rules.** The system shall enforce minimum password lengths, reject passwords on a list of common or breached passwords, impose no composition rules, and allow pasting and password managers. *Length and blocklists resist guessing better than composition rules, and paste support aids accessible authentication.* | Lengths per TGT-21; tests show rejection of short and listed passwords and acceptance of pasted passwords. *TST; AT, ST.* | SRS-NFR-001, FR-ACC-001, FR-STA-001; BR-CUS-001, BR-SEC-003; BAC-05, BAC-32 | M01, M02 | Must Have, R1, Proposed engineering target | TGT-21 | Weak passwords enable guessing attacks. |
| NFR-SEC-003 | **Credential confidentiality.** The system shall deliver passwords, session credentials, verification codes, recovery tokens, and pickup codes only through their intended flow to the authorized recipient, and shall never expose them through logs, analytics, error reports, unrelated responses, insecure channels, or unauthorized access. *Credentials exposed anywhere become usable by others.* | Intended flows (Version 1.1): session establishment over an encrypted connection; verification and recovery messages to the contact detail recorded on the account or order; pickup codes to the order's customer and authorized staff. Passwords are never displayed or sent after entry. A single-use, time-limited recovery or verification link is permitted if the approved flow uses one; the channel and token format are not decided (UBD-25). Review of all authentication flows and automated log and analytics scanning in test find no credential outside these flows. *TST; IN, ST.* | SRS-NFR-001, SRS-NFR-040; BR-CUS-001, BR-SEC-003; BAC-05, BAC-32 | All | Must Have, R1, Derived | UBD-29 | Credential theft through logs or browser history. |
| NFR-SEC-004 | **Account and order enumeration prevention.** The system shall answer sign-in, registration, account recovery, and guest verification requests without revealing through message content, status, or a readily observable difference in response time whether a given account or order exists, and shall limit the rate of such requests. *Confirming that an account or order exists helps targeted attacks.* | Comparison tests for existing and non-existing accounts and orders show the same message and status; response times are not distinguishable by a simple timing comparison in the test environment (mathematically identical timing is not required); rate limits of NFR-SEC-023 apply. Registration per FR-ACC-001 Version 1.1; response wording is a Task 11 user-experience decision. *TST; ST.* | SRS-NFR-008, SRS-CUS-011, FR-ACC-003, FR-ACC-004; BR-CUS-008, BR-SEC-010; BAC-06 | M01 | Must Have, R1, Proposed | — | Attackers can list customers or orders. |
| NFR-SEC-005 | **Sign-in abuse protection.** The system shall slow and then temporarily block repeated failed sign-ins per account and per source, without permanently locking an account, and record each block as a security event. *Prevents password guessing without letting attackers lock customers out.* | Limits per TGT-17; test shows delays apply, legitimate sign-in resumes after the block period, and events are recorded. *TST; ST, AT.* | SRS-NFR-008, SRS-NFR-009; BR-CUS-008, BR-SEC-006, BR-SEC-010; BAC-06, BAC-24 | M01, M02 | Must Have, R1, Proposed engineering target | UBD-48, TGT-17 | Password guessing succeeds; or customers are locked out maliciously. |
| NFR-SEC-006 | **Account recovery security.** The system shall issue account recovery tokens that are random, single-use, time-limited, and bound to one account, and shall end all sessions of the account when its password is reset. *Recovery is the most common route to account takeover.* | Token lifetime per TGT-19; reuse, expiry, and cross-account use are refused in test; other sessions end after reset. *TST; ST, AT.* | SRS-NFR-002, SRS-CUS-005, FR-ACC-004; BR-CUS-001, BR-SEC-003, BR-SEC-010; BAC-05, BAC-06, BAC-32 | M01 | Must Have, R1, Conditional | UBD-25, TGT-19 | Account takeover through recovery. |
| NFR-SEC-007 | **Compromised account handling.** The system shall let authorized staff end all sessions of a customer account and require a password reset, and shall let a staff account be suspended with immediate effect, recording each action. *A suspected compromise must be containable at once.* | Demonstration: after suspension or forced sign-out, the next request from an existing session is refused. *TST; DM, ST.* | SRS-NFR-002, FR-STA-002; BR-SEC-003, BR-SEC-010; BAC-06, BAC-32 | M01, M02 | Must Have, R1, Proposed | — | An attacker keeps access after detection. |
| NFR-SEC-008 | **Stronger staff authentication.** The system shall require staff to authenticate more strongly than customers, and shall require a second authentication factor for staff holding sensitive permission groups (PG-ADJ, PG-REF, PG-ACC, PG-STF, PG-MIG, PG-PRC) if the business approves it. *Staff accounts can move stock and money.* | Proposed control. Until approved, staff accounts use the stronger password length of TGT-21, the shorter sessions of TGT-16, and the sign-in limits of TGT-17. The factor's form is a security design decision and depends on staff devices (UBD-52). *TST; ST.* | SRS-NFR-007; BR-SEC-001, BR-SEC-005; BAC-23 | M02 | Must Have, R1, Proposed engineering target | UBD-27, UBD-52, TGT-16 | Staff account takeover affects stock, refunds, and access. |
| NFR-SEC-009 | **Session identifier protection.** The system shall use random, unguessable session identifiers sent only over encrypted connections, unreadable by page scripts, never placed in URLs, and replaced at sign-in, sign-out, and privilege change. *Session theft bypasses authentication entirely.* | Security test: fixation and hijacking attempts fail; identifiers are not visible to scripts or in URLs. *TST; ST.* | SRS-NFR-002; BR-SEC-003, BR-SEC-010; BAC-06, BAC-32 | M01, M02 | Must Have, R1, Derived | — | Session hijacking or fixation. |
| NFR-SEC-010 | **Customer session expiry.** The system shall end a customer session after a period of inactivity and after an absolute lifetime, without losing the cart. *Limits the use of an unattended or stolen session.* | Periods per TGT-15; tests show expiry at the set times and the cart kept (FR-CHK-004). *TST; AT.* | SRS-NFR-002, FR-ACC-003; BR-SEC-003, BR-SEC-010; BAC-06, BAC-32 | M01, M07 | Must Have, R1, Proposed engineering target | TGT-15 | Unattended devices expose accounts. |
| NFR-SEC-011 | **Staff session expiry.** The system shall end a staff session after a shorter inactivity period and a shorter absolute lifetime than customer sessions, requiring sign-in again. *Staff devices may be shared (BA-004 Section 23).* | Periods per TGT-16; addresses the open inactivity period of SRS-SEC-015 (Section 12.1, finding 3). *TST; AT.* | SRS-SEC-015, SRS-NFR-002, FR-STA-001; BR-ADM-001, BR-SEC-001, BR-SEC-003, BR-SEC-010; BAC-06, BAC-23, BAC-32 | M02, M14 | Must Have, R1, Proposed engineering target | UBD-52, TGT-16 | Another person acts under a staff member's account on a shared device. |
| NFR-SEC-012 | **Session revocation.** The system shall invalidate a session on the server at sign-out, end all other sessions of an account when its password changes, and apply a staff deactivation or role removal from the next request. *Revoked access must stop being usable at once.* | Tests: a signed-out session, or one belonging to a deactivated staff member, is refused on its next request. *TST; AT, ST.* | SRS-NFR-002, FR-STA-002, FR-ACC-003; BR-SEC-003, BR-SEC-010; BAC-06, BAC-32 | M01, M02 | Must Have, R1, Derived | — | Removed staff keep acting. |
| NFR-SEC-013 | **Deny by default.** The system shall refuse any operation for which no explicit permission rule exists. *New operations must not be open by accident.* | Inspection of the permission configuration and a test of an unconfigured operation show refusal. *TST; IN, ST.* | SRS-NFR-004, SRS-SEC-003; BR-SAL-005, BR-SEC-001; BAC-07, BAC-23 | All | Must Have, R1, Established Baseline | UBD-27 | Unprotected operations reach production. |
| NFR-SEC-014 | **Server-side enforcement.** The system shall enforce every authorization decision on the server for each request, whatever the user interface shows or hides. *Hidden buttons do not prevent direct requests.* | Security test sends each staff operation directly, without the dashboard, from accounts lacking the permission: all refused and recorded. *TST; ST.* | SRS-NFR-004, SRS-SEC-003, SRS-SEC-010, FR-STA-006; BR-SAL-005, BR-SEC-001, BR-SEC-005, BR-SEC-008, BR-SEC-009; BAC-07, BAC-23 | All | Must Have, R1, Derived | UBD-27 | Broken access control (OWASP Top 10). |
| NFR-SEC-015 | **Object-level authorization.** The system shall check, for every request naming a specific order, address, account, inquiry, return, or refund, that the requester may access that record. *Customer data isolation depends on per-record checks.* | Test: changing a record identifier in a request never returns another customer's record. *TST; ST.* | SRS-SEC-014, SRS-CUS-008, FR-ACC-007; BR-CUS-004, BR-ORD-004, BR-SEC-010; BAC-05, BAC-06, BAC-13 | M01, M08, M11, M12 | Must Have, R1, Established Baseline | — | One customer reads another's orders and addresses. |
| NFR-SEC-016 | **Privilege escalation prevention.** The system shall prevent a staff member from granting or widening their own access or approving their own role change. *Access control is only as strong as control of access changes.* | Test: self-assignment and self-approval are refused. *TST; ST.* | SRS-SEC-006, SRS-SEC-011, FR-STA-003; BR-ADM-008, BR-SEC-001, BR-SEC-005; BAC-23 | M02 | Must Have, R1, Conditional | UBD-27, UBD-43 | A staff member obtains unauthorized authority. |
| NFR-SEC-017 | **Independent approval enforcement.** The system shall compare the individual people, not their roles, at each step of a sensitive operation, refuse self-approval and approver execution, and provide no bypass or emergency override unless the business explicitly authorizes one. *Multiple roles per person must not defeat separation (SEL-02, SEL-10).* | Test with one person holding several roles: every forbidden combination is refused; the oversight arrangement (FR-STA-008) is the only exception and is recorded. *TST; ST, AT.* | SRS-SEC-007, SRS-SEC-008, SRS-SEC-009, FR-STA-007; BR-SEC-002, BR-SEC-005; BAC-23, BAC-40 | M02, M04, M16, M17 | Must Have (engineering safeguard; business priority of BR-SEC-002 remains Should Have pending amendment BA-A01, SRS-001 Section 30), R1, Selected — Pending Formal Business Approval | UBD-27, UBD-43, UBD-44 | Stock or money moves without a second person. |
| NFR-SEC-018 | **Injection prevention.** The system shall pass user-supplied values to databases, search, and other interpreters only as data, never as part of a command or query text. *Injection gives attackers direct data access.* | Static analysis and security testing for injection find no exploitable case. *TST; ST, IN.* | SRS-NFR-003; BR-SAL-005, BR-SEC-003; BAC-07, BAC-32 | All | Must Have, R1, Derived | — | Data theft or alteration. |
| NFR-SEC-019 | **Cross-site scripting prevention.** The system shall encode all output for its context, sanitize staff-entered rich content, and restrict which scripts a page may run. *Product content and inquiries are shown to other users.* | Security testing with script payloads in every input, including product content and contact forms, finds none executed. *TST; ST.* | SRS-NFR-003; BR-SAL-005, BR-SEC-003; BAC-07, BAC-32 | M03, M06, M12, M14 | Must Have, R1, Derived | — | Session theft and defacement. |
| NFR-SEC-020 | **Cross-site request forgery prevention.** The system shall reject state-changing requests that do not prove they originate from the platform's own pages, wherever authentication relies on browser-sent credentials. *Prevents actions made through a signed-in user's browser without intent.* | Test: a forged cross-site request to change an address, cancel an order, or perform a staff action is refused. *TST; ST.* | SRS-NFR-002; BR-SEC-003, BR-SEC-010; BAC-06, BAC-32 | All | Must Have, R1, Derived | — | Unwanted cancellations or staff actions. |
| NFR-SEC-021 | **Safe file upload.** The system shall accept as uploads only product images, verify their type from content, enforce a size limit, remove embedded metadata, store them outside executable locations, and serve them with a safe content type. *Upload is a common route to code execution and malware hosting.* | Size per TGT-29; tests with oversized, mislabelled, and script-bearing files are refused or neutralized. *TST; ST.* | FR-CAT-008, SRS-NFR-003; BR-SAL-005, BR-SEC-003; BAC-07, BAC-32 | M03 | Must Have (proposed), R1, Proposed engineering target | TGT-29 | Malicious files served to customers. |
| NFR-SEC-022 | **Outbound request restriction.** The system shall send server-side requests only to configured external services and never to an address supplied by a user. *Prevents server-side request forgery.* | Inspection and test: no feature fetches a user-supplied address. *TST; IN, ST.* | SRS-NFR-006, SRS-INT-005; BR-NOT-008, BR-PAY-004, BR-SEC-003, BR-SEC-004; BAC-12, BAC-17, BAC-32 | All | Must Have, R1, Proposed | — | Internal systems exposed through the application. |
| NFR-SEC-023 | **Automated abuse protection.** The system shall limit request rates for public operations, including search, cart changes, checkout, contact form, registration, and verification, with limits held in configuration. *Bots can exhaust stock checks, spam inquiries, or degrade service.* | Load test shows excess requests refused without affecting other users; limits are configurable. *TST; ST, PT.* | SRS-NFR-008; BR-CUS-008, BR-SEC-010; BAC-06 | M01, M06, M07, M12 | Must Have, R1, Proposed | — | Degraded service and spam. |
| NFR-SEC-024 | **Error and information disclosure.** The system shall show users error messages without stack traces, internal identifiers, configuration, or other customers' data, and shall send security headers that restrict framing and content sniffing. *Internal detail helps attackers.* | Security scan and error-path testing find no internal detail in responses. *TST; ST.* | SRS-NFR-003, SRS-NFR-040, SRS-NFR-026; BR-LOC-004, BR-SAL-001, BR-SAL-005, BR-SEC-003; BAC-02, BAC-07, BAC-32 | All | Must Have, R1, Proposed | UBD-29 | Information useful for attack is exposed. |
| NFR-SEC-025 | **Dependency vulnerability management.** The system shall keep an inventory of third-party components, scan it for known vulnerabilities in every build, and remediate findings within set periods. *Most applications are exposed through components they did not write.* | Remediation periods per TGT-30; build reports show scanning on every build. *TST; IN, AN.* | SRS-NFR-022 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed engineering target | TGT-30 | Known vulnerabilities reach production. |
| NFR-SEC-026 | **Secure configuration.** The system shall run in production with no default credentials, no debugging or diagnostic features exposed, the Administration Dashboard excluded from search indexing, and services running with least privilege. *Misconfiguration is a leading cause of breaches (OWASP Top 10).* | Pre-release configuration review checklist completed and recorded. *PRD; IN.* | SRS-NFR-007; BR-SEC-001, BR-SEC-005; BAC-23 | All | Must Have (proposed), R1, Proposed | UBD-27 | Exposed administrative or diagnostic access. |
| NFR-SEC-027 | **Encryption in transit.** The system shall encrypt all traffic between users and the system and between the system and external services, refuse unencrypted connections or redirect them, and instruct browsers to use only encrypted connections. *Protects credentials, personal data, and money in transit.* | Scan shows no unencrypted service and current protocol versions only. *PRD; ST.* | SRS-NFR-006; BR-SEC-003, BR-SEC-004; BAC-32 | All | Must Have, R1, Derived | — | Interception of credentials and personal data. |
| NFR-SEC-028 | **Protection at rest.** The system shall store databases, backups, and media containing personal or financial information encrypted at rest, with access limited to named operators and services. *Limits exposure from lost or misconfigured storage.* | Inspection of storage configuration; access list reviewed before launch. *PRD; IN.* | SRS-NFR-005; BR-SEC-003, BR-SEC-004; BAC-32 | All | Must Have, R1, Derived | UBD-27, UBD-48 | Disclosure of customer and financial records. |
| NFR-SEC-029 | **Secret management.** The system shall keep secrets out of source control, supply them per environment from a protected store, and allow each to be replaced without code change. *Secrets in repositories are routinely harvested.* | Automated secret scanning of the repository finds none; rotation demonstrated in test. *TST; IN, DM.* | SRS-NFR-005; BR-SEC-003, BR-SEC-004; BAC-32 | All | Must Have (proposed), R1, Proposed | UBD-27 | Production access by anyone with repository access. |
| NFR-SEC-030 | **Environment separation.** The system shall keep production data, credentials, and provider accounts out of development and test environments, using synthetic or approved anonymized data there. *Test systems are weaker and must not hold real data.* | Inspection of environment configuration; no production credential works outside production. *TST; IN.* | SRS-NFR-023, SRS-NFR-005; BR-SEC-003, BR-SEC-004; BAC-32 | All | Must Have, R1, Proposed | UBD-27, UBD-29 | Real customer data exposed through test systems. |
| NFR-SEC-031 | **Production access control.** The system shall allow access to production infrastructure and data only to individually identified operators, with each access recorded. *Operator access bypasses application controls.* | Access review before launch and periodically; records show who accessed what. *PRD; IN.* | SRS-NFR-007, SRS-NFR-009; BR-SEC-001, BR-SEC-005, BR-SEC-006; BAC-23, BAC-24 | All | Must Have, R1, Proposed | UBD-27, UBD-48 | Unattributable changes to production. |
| NFR-SEC-032 | **External integration security.** The system shall authenticate itself to external services, verify the authenticity of every message received from them, and validate message content before use. *Forged provider messages could mark orders paid.* | Test: unsigned, altered, or replayed provider messages are rejected. Payment-specific parts wait for provider selection. *TST; ST.* | SRS-NFR-006, SRS-NFR-004, SRS-PAY-003; BR-PAY-004, BR-SAL-005, BR-SEC-001, BR-SEC-003, BR-SEC-004; BAC-07, BAC-12, BAC-23, BAC-32 | M13, M17 | Must Have, R1, Proposed | UBD-11, UBD-25 | False payment or delivery confirmations. |
| NFR-SEC-033 | **Guest verification security.** The system shall send guest verification challenges only to the contact detail recorded on the order, make each challenge single-use, time-limited, and bound to one order, limit attempts, and grant access only to that order for a limited time. *Guests have no password; this check is their only protection (SEL-29).* | Limits per TGT-18; tests show replay, expiry, and cross-order use refused, and the reference alone discloses nothing. Expanded in Section 7.2. *TST; ST, AT.* | SRS-CUS-010, SRS-CUS-011, SRS-NFR-008, FR-ACC-009, FR-ACC-011; BR-CUS-008, BR-SEC-010; BAC-06 | M01 | Must Have, R1, Proposed engineering target | UBD-25, TGT-18 | Strangers read or cancel guest orders. |
| NFR-SEC-034 | **Pickup code security.** The system shall generate pickup codes with a cryptographically secure generator, keep them unique among open orders, show them only to the order's customer and authorized staff, invalidate them on collection or cancellation, and limit failed verifications per order. *The code authorizes handover of goods (SEL-16).* | Code space and limits per TGT-20; test shows reuse after collection refused and limits applied. Expanded in Section 7.3. *TST; ST, AT.* | SRS-FUL-021, SRS-FUL-022, SRS-FUL-023, SRS-FUL-024, SRS-NFR-008, FR-PUP-005, FR-PUP-006; BR-CUS-008, BR-FUL-010, BR-SEC-010; BAC-06, BAC-16 | M10 | Must Have, R1, Proposed engineering target | UBD-47, TGT-20 | Goods handed to the wrong person. |
| NFR-SEC-035 | **No stored payment instrument data.** The system shall not store customers' card or account credentials, leaving them with the selected payment provider. *Avoids holding the most sensitive financial data.* | Inspection of data stores and logs once a provider is integrated. *TST; IN.* | SRS-NFR-010; BR-SEC-004; BAC-32 | M17 | Must Have, R1, Proposed | UBD-11 | Severe financial and legal exposure. |

### 6.2 Privacy (PRV)

Cambodian legal obligations are not confirmed (UBD-29). Requirements that depend on them are Conditional; no retention period is set.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-PRV-001 | **Data minimization.** The system shall collect only the personal information defined by the functional requirements for an order, account, or inquiry, and any new personal field shall require a recorded privacy review. *Less data held means less exposed.* | Inspection of forms and stored fields against FR-ACC-001, FR-CHK-007, and FR-SPT-001. *TST; IN.* | SRS-CUS-021, FR-CHK-007; BR-CUS-003, BR-CUS-005; BAC-04, BAC-32 | M01, M07, M12 | Must Have, R1, Established Baseline | UBD-25, UBD-29 | Unnecessary exposure of personal information. |
| NFR-PRV-002 | **Purpose limitation.** The system shall use contact details only for the order, account, or inquiry they were given for, and shall not use them for marketing without an approved policy and the customer's agreement. *Customers give details for a purpose.* | Inspection of notification triggers; no marketing message is sent from order data. *TST; IN.* | SRS-NOT-014, SRS-CUS-021; BR-CUS-003, BR-CUS-005; BAC-04, BAC-32 | M13 | Must Have, R1, Proposed | UBD-25, UBD-29 | Misuse of customer contact details. |
| NFR-PRV-003 | **Restricted and recorded access to personal information.** The system shall show personal information only to permitted staff, mask contact details in lists where the full value is not needed, and record each opening of a full customer record. *Limits insider exposure and makes access accountable.* | Test: unpermitted roles see no personal data; list views mask; record openings appear in the audit record. *TST; AT, ST.* | SRS-SEC-012, SRS-NOT-013, FR-STA-009; BR-SEC-003, BR-SEC-004; BAC-32 | M01, M12, M14 | Must Have, R1, Proposed | UBD-27 | Undetected insider browsing of customer data. |
| NFR-PRV-004 | **Privacy-aware logging.** The system shall exclude passwords, session credentials, verification codes, pickup codes, payment instrument data, and full contact details and addresses from technical logs. *Logs are copied widely and kept outside business controls.* | Automated log scanning in test finds none; log fields are reviewed against an approved list. *TST; IN, AT.* | SRS-NFR-040, SRS-SEC-021; BR-SEC-003; BAC-32 | All | Must Have, R1, Derived | UBD-29 | Personal data and credentials leak through logs. |
| NFR-PRV-005 | **Account closure.** The system shall end all sessions and prevent sign-in immediately when an account is closed, while keeping the orders, payments, and refunds made through it. *Closure must be effective at once.* | Test: a closed account's sessions end; its orders remain retrievable by authorized staff. *TST; AT.* | SRS-CUS-014, FR-ACC-013; BR-CUS-005; BAC-32 | M01 | Must Have, R1, Proposed | UBD-29 | Closed accounts remain usable. |
| NFR-PRV-006 | **Closed-account email address.** The system shall keep the email address of a closed account reserved until the business approves the account lifecycle policy, and its design shall allow either reuse or permanent reservation to be configured without data migration. *Reuse affects who can see order history and notifications.* | Inspection of design; current behaviour matches FR-ACC-001. Decision outstanding (Section 12.1, finding 5). *TST; IN.* | SRS-CUS-002, SRS-CUS-014, FR-ACC-001; BR-CUS-001, BR-CUS-005; BAC-05, BAC-32 | M01 | Must Have, R1, Conditional | UBD-29 | Order history or messages reach a different person. |
| NFR-PRV-007 | **Correction of personal information.** The system shall let customers correct their own details and authorized staff correct them on request, recording staff corrections with previous and new values. *Accurate data is a privacy expectation (BA-004 Section 22).* | Test of both routes; staff corrections in the audit record. *TST; AT.* | SRS-DAT-007, FR-ACC-005, FR-ADM-004; BR-ADM-007, BR-CUS-010; BAC-05, BAC-28 | M01, M14 | Should Have, R1, Proposed | UBD-29 | Incorrect data cannot be fixed or fixes are unaccountable. |
| NFR-PRV-008 | **Configurable retention and reduction.** The system shall hold retention periods as configuration per record class, apply none until approved, and be able to remove or reduce a customer's personal information while preserving transaction records the business must keep. *Legal obligations are undecided (UBD-29).* | Demonstration of reduction on test data with orders still intact. No period is set here. *TST; DM.* | SRS-DAT-005, SRS-DAT-006, SRS-SEC-022, FR-ADM-011; BR-CUS-005, BR-ORD-006, BR-SEC-006; BAC-14, BAC-24, BAC-32 | M01, M14 | Must Have, R1, Conditional | UBD-29 | Data kept too long or required records lost. |
| NFR-PRV-009 | **Authorized export and deletion.** The system shall support exporting a customer's personal information and deleting or anonymizing it on an authorized request, where the approved policy or law requires it, without removing records the business must keep. *Depends on Cambodian legal obligations not yet confirmed.* | Demonstration once the policy is approved. *TST; DM.* | SRS-DAT-005, SRS-MIG-011; BR-CUS-005, BR-MIG-003; BAC-32 | M01, M14 | Must Have, R1, Conditional | UBD-04, UBD-29 | Requests cannot be honoured, or required records are lost. |

### 6.3 Performance (PER)

All values are proposed engineering targets (Section 9) measured under the hypothetical workloads of Section 5.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-PER-001 | **Response targets for performance-sensitive operations.** The system shall meet the proposed server response targets for catalog browsing, product detail, filtering, search, cart updates, checkout validation, order placement with reservation, administrative searches, inventory operations, and reports. *Slow checkout loses orders; slow staff tools slow fulfillment.* | Targets TGT-01 to TGT-07 under workload WP-2 in the test environment, measured at the application boundary. *TST; PT.* | SRS-NFR-011; BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | M03, M04, M06, M07, M08, M14 | Must Have, R1, Conditional | UBD-34, TGT-01, TGT-02, TGT-03, TGT-04, TGT-05, TGT-06, TGT-07 | Abandoned purchases and slow operations. |
| NFR-PER-002 | **Separated measurement.** The system shall be measured separately for server processing time, network time, browser rendering, and external provider time, and shall report each. *Targets are meaningful only for what the software controls.* | Test reports show the four components for each measured operation. *TST; PT, AN.* | SRS-NFR-011; BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | All | Must Have, R1, Conditional | UBD-34 | Wrong conclusions about where time is spent. |
| NFR-PER-003 | **Storefront page experience on mobile.** The system shall meet the proposed page experience targets for the home, category, product, cart, and checkout pages on a mid-range phone over a throttled mobile connection. *Most customers are expected to use phones (SEL-35).* | Targets per TGT-08 and TGT-09; laboratory measurement before launch, field measurement after. *TST; PT.* | SRS-NFR-011, SRS-NFR-025; BR-ADM-004, BR-CUS-016, BR-SAL-001; BAC-07, BAC-13, BAC-42 | M06, M07 | Must Have, R1, Conditional | UBD-34, TGT-08, TGT-09 | Customers abandon slow pages. |
| NFR-PER-004 | **Efficient media delivery.** The system shall serve product images in sizes suited to the requesting screen, compressed, and loaded only when about to be seen. *Images dominate page weight on mobile connections.* | Page weight per TGT-09; inspection of image responses. *TST; PT, IN.* | FR-CAT-008, SRS-NFR-025; BR-CUS-016; BAC-42 | M03, M06 | Should Have (proposed; SRS sources Must Have), R1, Proposed engineering target | TGT-09 | Slow pages and data cost for customers. |
| NFR-PER-005 | **Reporting isolation.** The system shall produce reports without slowing order placement or reservation beyond the proposed limit. *Reports must not cost sales.* | Load test runs reports during WP-2; order placement stays within TGT-07. *TST; PT.* | SRS-NFR-012; BR-RPT-001, BR-SAL-001; BAC-07, BAC-27 | M14 | Must Have, R1, Proposed engineering target | TGT-07 | Sales slow while staff run reports. |
| NFR-PER-006 | **Payment provider time.** The system shall measure and report payment provider response time separately and tell the customer while a provider response is awaited. *The business cannot control provider speed.* | Measured once a provider is integrated; no target set for provider time. *TST; PT.* | SRS-NFR-011, SRS-PAY-002; BR-ADM-004, BR-PAY-001, BR-SAL-001; BAC-07, BAC-11, BAC-13 | M07, M17 | Must Have, R1, Deferred | UBD-10, UBD-11, UBD-34 | Customers repeat payments while waiting. |
| NFR-PER-007 | **Error rate under load.** The system shall keep server error responses within the proposed rate under the proposed peak workload, with no integrity violation. *Errors under load lose orders.* | TGT-10 under WP-2; invariant checks of NFR-INT-001 after each run. *TST; PT.* | SRS-NFR-011, SRS-NFR-013; BR-ADM-004, BR-INV-004, BR-ORD-001, BR-SAL-001; BAC-07, BAC-09, BAC-13 | All | Must Have, R1, Conditional | UBD-34, UBD-56, TGT-10 | Failed orders at busy times. |

### 6.4 Scalability (SCL)

The initial scope is one vendor, Cambodia, one inventory location, a separate online allocation, and Phnom Penh delivery. Growth must be possible without being built now.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-SCL-001 | **Growth without rule change.** The system shall keep its business behaviour and response targets as data grows to the proposed growth data set. *Growth must not need redesign of business rules.* | TGT-01 to TGT-06 met with data set WP-D in the test environment. *TST; PT.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Must Have, R1, Conditional | UBD-34, TGT-11 | Performance collapses as history accumulates. |
| NFR-SCL-002 | **Bounded data retrieval.** The system shall page or limit every list and search of products, orders, movements, customers, notifications, and audit records, and shall never load an unbounded set into memory. *Lists grow without limit over time.* | Code review and tests with WP-D show bounded result sizes. *TST; IN, PT.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Must Have, R1, Conditional | UBD-34 | Memory exhaustion and slow pages. |
| NFR-SCL-003 | **History growth.** The system shall keep history queries for orders, stock movements, and audit records within targets by bounding them by period or record. *Movement and audit history grow fastest.* | Report and history queries tested against WP-D. *TST; PT.* | SRS-NFR-018, SRS-INV-009; BR-INV-006, BR-INV-013, BR-SAL-001; BAC-07, BAC-21 | M04, M08, M14 | Must Have, R1, Conditional | UBD-34, TGT-05, TGT-07 | Reports and history become unusable. |
| NFR-SCL-004 | **Instance independence.** The system shall keep no business state only in the memory of one application instance, so that more instances can be added later without changing behaviour. *Leaves room to grow without requiring it now.* | Design review; test runs two instances against one database without integrity violation. *TST; IN, CT.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Should Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34 | Scaling later requires rework. |
| NFR-SCL-005 | **Location as an explicit attribute.** The system shall record stock against an identified location so that later releases can add locations without reinterpreting Release 1 records. *Multiple locations are a later possibility (UBD-32).* | Inspection of the information design. *TST; IN.* | SRS-NFR-019; BR-INV-001; BAC-08 | M04 | Must Have, R1, Proposed | UBD-32 | Costly migration when locations are added. |
| NFR-SCL-006 | **Notification volume.** The system shall send notifications separately from the business operation that triggers them, so that notification volume does not slow orders, and shall show any backlog to operations. *Order flow must not wait on messaging.* | Test: a slow notification channel does not change order placement time; backlog visible. *TST; PT, DM.* | SRS-NOT-011, SRS-NFR-039; BR-NOT-001, BR-NOT-008; BAC-17, BAC-25 | M13 | Must Have, R1, Proposed | UBD-48 | Orders slow when messaging is slow. |

### 6.5 Availability (AVL)

The availability figure is an internal engineering objective, distinct from a business-approved objective and from any contractual agreement, none of which exists yet.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-AVL-001 | **Availability objective.** The system shall be operated against a proposed internal engineering availability objective for customer ordering and staff fulfillment, which is not a business-approved objective or a contractual service level. *Downtime stops sales and fulfillment.* | TGT-13, measured by external checks in production. Business objective and any contract are separate decisions. *PRD; MON.* | SRS-NFR-017; BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | M06, M07, M08, M09, M10 | Must Have, R1, Conditional | UBD-34, UBD-48, TGT-13 | Lost sales and unfulfilled orders. |
| NFR-AVL-002 | **Critical capability priority.** The system shall treat browsing, checkout and order placement, order access, pickup verification, dispatch recording, and staff order handling as critical capabilities for availability, monitoring, and recovery. *Effort goes first to what stops trading.* | Inspection: monitoring and recovery procedures cover each. *PRD; IN.* | SRS-NFR-017; BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | All | Must Have, R1, Conditional | UBD-34, UBD-48 | Monitoring misses what matters. |
| NFR-AVL-003 | **Planned maintenance.** The system shall show customers a maintenance message in both languages during planned maintenance, accept no order it cannot complete, and lose no committed record. *Maintenance must not corrupt orders.* | Notice period per TGT-14; demonstration in test. *TST; DM.* | SRS-NFR-017, SRS-NFR-016; BR-ADM-006, BR-ORD-006, BR-SAL-001; BAC-07, BAC-14, BAC-15 | All | Must Have, R1, Conditional | UBD-34, UBD-48, TGT-14 | Orders lost or half-placed during maintenance. |
| NFR-AVL-004 | **Graceful degradation.** The system shall keep browsing and ordering available when search, notifications, media storage, or reporting are unavailable, showing reduced function rather than failing. *Secondary failures must not stop trading.* | Fault injection in test for each dependency shows ordering continues. *TST; DM, IT.* | SRS-INT-005, SRS-NOT-011; BR-NOT-001, BR-NOT-008, BR-PAY-004; BAC-12, BAC-17, BAC-25 | All | Must Have, R1, Proposed | — | One failing component stops all sales. |
| NFR-AVL-005 | **Restart without repair.** The system shall resume service after an unplanned stop without manual data repair, every interrupted operation being either complete or absent. *Recovery must be fast and safe.* | Fault injection: stop the application during each critical operation; after restart NFR-INT-001 checks pass. *TST; IT, CT.* | SRS-NFR-015, SRS-NFR-016; BR-ORD-006, BR-SAL-001; BAC-07, BAC-14 | All | Must Have, R1, Derived | — | Manual repair delays recovery and risks errors. |

### 6.6 Reliability (REL)

Behaviour under failure, repetition, and delay. The mechanisms (transactions, messaging, locking, retries) are architecture decisions.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-REL-001 | **Atomic order placement.** The system shall create an order, its reservations, its movements, and its payment record together or not at all. *Partial orders break stock and customer trust.* | Fault injection at each step of placement leaves either a complete order or nothing. *TST; IT, CT.* | SRS-NFR-013, FR-CHK-017; BR-INV-004, BR-ORD-001; BAC-09, BAC-13 | M07, M08, M04 | Must Have, R1, Derived | UBD-56 | Orphaned reservations or orders without stock. |
| NFR-REL-002 | **Safe repetition.** The system shall produce one business effect from repeated or concurrent submission of the same order, payment confirmation, state transition, goods receipt, dispatch, collection, refund execution, or notification event. *Networks and users repeat requests.* | Tests submit each operation repeatedly and concurrently; one effect results in every case. *TST; CT, IT.* | SRS-NFR-014, FR-CHK-018; BR-PAY-007, BR-SAL-011; BAC-12 | All | Must Have, R1, Derived | — | Duplicate orders, deductions, charges, or messages. |
| NFR-REL-003 | **Knowable outcome after interruption.** The system shall let a customer or staff member find out whether an interrupted operation took effect, without risk of repeating it. *Uncertainty causes duplicate orders.* | Test: after a dropped connection during placement, the customer can see the order or confirm none exists; resubmission creates no duplicate. *TST; IT.* | SRS-NFR-015, FR-CHK-019; BR-SAL-001; BAC-07 | M07, M08 | Must Have, R1, Derived | — | Customers order twice or not at all. |
| NFR-REL-004 | **Durable confirmation.** The system shall confirm a business operation to a user only after its records are durably stored. *A confirmation must be true.* | Fault injection immediately after confirmation: the record survives restart. *TST; IT.* | SRS-NFR-016; BR-ORD-006; BAC-14 | All | Must Have, R1, Derived | — | Confirmed orders disappear. |
| NFR-REL-005 | **Valid and consistent transitions.** The system shall validate every state change against the BA-005 state models at the moment it is applied, and when two conflicting changes compete, apply one and refuse the other with the current state. *Lifecycles must stay meaningful.* | Concurrency tests for conflicting transitions in SM-02 to SM-08. *TST; CT.* | SRS-ORD-008, SRS-ORD-010, FR-ORD-004; BR-ORD-003, BR-ORD-004, BR-PAY-006; BAC-13 | M08, M09, M10, M11, M17 | Must Have, R1, Established Baseline | UBD-11, UBD-56 | Orders in impossible states. |
| NFR-REL-006 | **Cancellation and handover race.** The system shall ensure that cancellation and dispatch, or cancellation and collection, of the same order cannot both succeed. *Goods must not leave with their reservation released.* | Concurrency test CI-05 of FR-001 repeated until no double success is observed in the planned number of runs. *TST; CT.* | SRS-ORD-022, SRS-FUL-007, FR-RET-003; BR-FUL-005, BR-ORD-005, BR-ORD-011, BR-PAY-004; BAC-12, BAC-15, BAC-18 | M09, M10, M11 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-11, UBD-19, UBD-20 | Stock released for goods already gone. |
| NFR-REL-007 | **Bounded external calls.** The system shall bound every call to an external service by a timeout, and shall not hold a customer or a business operation waiting without limit. *Slow providers must not stall the platform.* | Timeouts per TGT-33; fault injection with an unresponsive simulator. *TST; IT.* | SRS-INT-005; BR-NOT-008, BR-PAY-004; BAC-12, BAC-17 | M13, M17, M03 | Must Have, R1, Proposed engineering target | TGT-33 | Requests pile up and the platform stalls. |
| NFR-REL-008 | **Safe retries.** The system shall retry an external call only where the repeat cannot cause a second effect, and shall record each retry. *Retries are a common source of duplicate effects.* | Test with simulators returning failures after processing: no duplicate charge or message. *TST; IT.* | SRS-NFR-014; BR-PAY-007, BR-SAL-011; BAC-12 | M13, M17 | Must Have, R1, Proposed | — | Duplicate charges or messages. |
| NFR-REL-009 | **Duplicate and out-of-order provider messages.** The system shall apply each external confirmation once and shall not move a record back to an earlier state because messages arrive out of order. *Providers commonly resend.* | Simulator sends duplicates and reordered messages; states and amounts stay correct. *TST; IT.* | SRS-PAY-008, SRS-NFR-014; BR-PAY-007, BR-SAL-011; BAC-12 | M13, M17 | Must Have, R1, Derived | UBD-11 | Wrong payment or delivery states. |
| NFR-REL-010 | **Delayed payment response.** The system shall keep an online-paid order Placed with its reservation until payment is verified or the order expires, and shall treat a confirmation arriving after expiry as a financial exception without restoring stock automatically. *Late money must not oversell stock.* | Simulator delays confirmation beyond the period; no oversold order results. Period conditional on provider (SEL-08). *TST; IT, CT.* | SRS-INV-033, SRS-PAY-011, FR-INV-023; BR-INV-005, BR-PAY-004, BR-PAY-009; BAC-08, BAC-12 | M04, M08, M17 | Must Have, R1, Conditional | UBD-11, UBD-15, UBD-57 | Overselling or lost payments. |
| NFR-REL-011 | **Notification outage.** The system shall complete business operations while notification providers are unavailable, keep unsent notifications for retry under the approved policy, and show failures to staff. *Messaging must never reverse business outcomes.* | Simulator outage during placement, dispatch, and readiness: operations complete; failures visible. *TST; IT.* | SRS-NOT-011, SRS-NOT-012, FR-NOT-012; BR-NOT-001, BR-NOT-008; BAC-17, BAC-25 | M13 | Must Have, R1, Conditional | UBD-25 | Orders lost because a message failed. |
| NFR-REL-012 | **Failure isolation.** The system shall keep failures in reporting, search, media, or notifications from failing order placement, dispatch, collection, or payment recording. *Independent capabilities must fail independently.* | Fault injection per component; critical operations still succeed. *TST; IT.* | SRS-NFR-012, SRS-INT-005; BR-NOT-008, BR-PAY-004, BR-RPT-001, BR-SAL-001; BAC-07, BAC-12, BAC-17, BAC-27 | All | Must Have, R1, Proposed | — | A minor failure stops trading. |
| NFR-REL-013 | **External data validation.** The system shall validate data received from external services for authenticity, format, order identity, amount, and currency before acting on it. *External data is untrusted input.* | Simulator sends malformed and mismatched data; nothing is applied. *TST; IT, ST.* | SRS-PAY-003, SRS-PAY-005, SRS-NFR-003; BR-CUR-007, BR-PAY-004, BR-SAL-005, BR-SEC-003; BAC-07, BAC-12, BAC-26, BAC-32 | M13, M17 | Must Have, R1, Conditional | UBD-10, UBD-11 | Orders marked paid on false data. |

### 6.7 Data Integrity and Concurrency (INT)

**Available online stock = sellable online stock − reserved online stock.** Reservation at placement; deduction at dispatch or confirmed collection, once. Sections 7.4 to 7.6 and 7.8 expand these.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-INT-001 | **Inventory equation always holds.** The system shall keep, for every SKU at every committed point, available online stock equal to sellable minus reserved, with no negative quantity and reserved never above sellable. *The established inventory model (BA-005 Section 12).* | An invariant check over all SKUs reports zero violations after every concurrency and performance test and on a regular schedule in production. *TST, PRD; CT, MON.* | SRS-INV-002, SRS-INV-003, SRS-INV-004, SRS-INV-005; BR-INV-003, BR-INV-005, BR-INV-009, BR-INV-010, BR-INV-014; BAC-08, BAC-21, BAC-30 | M04 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-20, UBD-47, UBD-61 | Overselling or invisible stock. |
| NFR-INT-002 | **No overselling under contention.** The system shall grant reservations under simultaneous placements so that successful reservations never exceed available stock and failed placements leave no order or reservation. *Limited stock is when overselling happens.* | Contention profile WP-C: successful units never exceed the starting available stock; zero partial orders; NFR-INT-001 holds. Expanded in Section 7.4. *TST; CT.* | SRS-INV-021, SRS-INV-022, SRS-INV-023, SRS-NFR-013; BR-INV-004, BR-INV-005, BR-ORD-001; BAC-08, BAC-09, BAC-13 | M04, M07 | Must Have, R1, Derived | UBD-56 | Customers are sold goods that do not exist. |
| NFR-INT-003 | **One reservation per order line.** The system shall hold at most one reservation per order line, whatever the number of submissions. *Duplicate reservations hide stock.* | Repeated-submission tests show one reservation per line. *TST; CT.* | SRS-SAL-022, SRS-INV-025; BR-INV-004, BR-SAL-011; BAC-09, BAC-12 | M04, M07 | Must Have, R1, Derived | — | Stock shown unavailable without reason. |
| NFR-INT-004 | **Deduction and consumption once.** The system shall deduct each order line from sellable stock and consume its reservation exactly once, under repeated or concurrent dispatch or collection confirmations. *Double deduction makes stock disappear.* | Concurrency tests CI-03 and CI-04 of FR-001: one movement per line. *TST; CT.* | SRS-INV-029, SRS-INV-030, SRS-FUL-024, SRS-FUL-008; BR-FUL-010, BR-FUL-012, BR-INV-017; BAC-16, BAC-17, BAC-38 | M04, M09, M10 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-19 | Recorded stock below physical stock. |
| NFR-INT-005 | **Terminal reservation states.** The system shall never release a consumed reservation or consume a released one. *Prevents goods already gone being sold again.* | Tests attempt both transitions; both refused and stock unchanged. *TST; AT.* | SRS-INV-025; BR-INV-004; BAC-09 | M04 | Must Have, R1, Derived | — | Phantom stock. |
| NFR-INT-006 | **Fulfillment stock integrity.** The system shall cause no deduction on redelivery of the same goods, no automatic restoration after a failed delivery, and no restoration of returned goods before inspection. *Goods in uncertain condition must not be sold.* | Scenario tests per Section 7.5. *TST; AT.* | SRS-INV-030, SRS-FUL-015, SRS-RET-006, SRS-INV-014; BR-FUL-012, BR-INV-010, BR-INV-017, BR-RET-005; BAC-17, BAC-21, BAC-38, BAC-39 | M04, M09, M11 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-19, UBD-20 | Damaged or missing goods sold. |
| NFR-INT-007 | **Quantities agree with movements.** The system shall be able to recompute every quantity from the approved opening stock and the movement history and report any disagreement. *Detects corruption or out-of-process changes.* | Scheduled check reports zero disagreements; any disagreement raises a critical alert (NFR-OBS-006). *TST, PRD; AT, MON.* | SRS-INV-011, SRS-INV-009; BR-INV-002, BR-INV-006, BR-INV-013; BAC-21, BAC-22 | M04 | Must Have, R1, Derived | — | Undetected stock corruption. |
| NFR-INT-008 | **Authorized movements only.** The system shall change stock quantities only through recorded movements with a cause, and no interface shall allow a quantity to be edited directly. *Stock changes must be explainable.* | Inspection of every stock-changing path; NFR-INT-007 detects any out-of-process change. *TST; IN, AT.* | SRS-INV-009, SRS-INV-010, SRS-INV-015; BR-INV-006, BR-INV-008, BR-INV-013, BR-SEC-009; BAC-21, BAC-23 | M04 | Must Have, R1, Derived | UBD-45 | Unexplained stock changes. |
| NFR-INT-009 | **Physical discrepancy handling.** The system shall record a counted shortage without altering quantities, show by how much physical stock falls short of reservations, identify the affected orders, keep their reservations intact, and let authorized staff resolve each order. *Physical loss happens; the software must not hide it or decide for the business.* | Scenario test of Section 7.6: counted 10 against sellable 20 and reserved 15 produces the stated outcome; the system chooses no order to cancel. *TST; AT.* | SRS-INV-017, SRS-INV-018, FR-INV-011, FR-INV-012; BR-INV-008, BR-INV-012; BAC-21, BAC-22 | M04, M08, M11 | Must Have, R1, Proposed | UBD-45, UBD-61 | Orders accepted that cannot be fulfilled. |
| NFR-INT-010 | **Sales hold during discrepancy.** The system shall create no new reservation for a SKU while it is on sales hold (FR-INV-024), including for placements in progress when the hold takes effect. *Stops further sales of stock known to be short.* | Proposed control requiring approval. Concurrency test: placements submitted while the hold is applied create no reservation once the hold has taken effect; existing reservations are unchanged; NFR-INT-001 holds. *TST; AT.* | FR-INV-011, SRS-INV-018; BR-INV-012; BAC-22 | M04, M06 | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-45, UBD-61 | Further unfulfillable orders during investigation. |
| NFR-INT-011 | **Historical order preservation.** The system shall keep order lines, amounts, rates, contact details, and addresses exactly as placed, whatever later changes occur. *Orders are business records.* | Test changes products, prices, rates, and profiles after placement; orders unchanged. *TST; AT.* | SRS-ORD-003, SRS-ORD-004, SRS-ORD-005, SRS-ORD-006; BR-CUR-006, BR-ORD-007; BAC-14 | M08 | Must Have, R1, Derived | UBD-10 | Disputes cannot be resolved. |
| NFR-INT-012 | **Record integrity.** The system shall give business records unique identifiers never reused, relate every order line to one SKU, every payment and refund to one order, and every movement to one SKU, and keep every order total equal to its components. *Relationships carry business meaning.* | Integrity checks over test and production data report zero orphaned records and zero total mismatches. *TST, PRD; AT, MON.* | SRS-DAT-001, SRS-DAT-003, SRS-DAT-004; BR-CAT-004, BR-CUR-008, BR-INV-006, BR-ORD-002, BR-PAY-005, BR-PAY-011; BAC-07, BAC-13, BAC-21, BAC-26, BAC-29 | All | Must Have, R1, Derived | — | Orphaned or inconsistent records. |
| NFR-INT-013 | **Exact monetary values.** The system shall store and calculate money as exact decimal values with an explicit currency, applying rounding only where an approved rule says so. *Rounding errors accumulate and cannot be reconciled.* | Tests compare calculations with exact expected values; inspection finds no binary floating point for money. Rounding rules remain deferred (UBD-09). *TST; AT, IN.* | SRS-CUR-010, SRS-CUR-011; BR-CUR-007, BR-CUR-008; BAC-07, BAC-26 | M07, M08, M17 | Must Have, R1, Established Baseline | UBD-09 | Amounts that do not reconcile. |
| NFR-INT-014 | **No duplicate financial effect.** The system shall apply each payment confirmation once, execute each refund once, and never let concurrent refunds exceed the refundable amount. *Money moved twice is hard to recover.* | Concurrency tests on payment confirmation and refund execution. *TST; CT.* | SRS-PAY-007, SRS-PAY-008, SRS-RET-012, SRS-RET-013; BR-PAY-007, BR-PAY-008, BR-RET-008; BAC-12, BAC-19 | M17 | Must Have, R1, Derived | UBD-11 | Double refunds or double charges. |
| NFR-INT-015 | **Verified financial transitions.** The system shall mark a payment Paid only on verification or recorded collection and a refund Completed only on confirmation that money was returned. *Financial state must reflect real money.* | Tests attempt each transition without its evidence; all refused. *TST; AT.* | SRS-PAY-003, SRS-PAY-006, SRS-RET-014; BR-PAY-004, BR-PAY-006, BR-RET-004; BAC-12, BAC-13, BAC-19 | M17 | Must Have, R1, Conditional | UBD-11, UBD-15, UBD-21 | Goods released without payment. |
| NFR-INT-016 | **Immutable financial and stock records.** The system shall never alter or delete recorded orders, payments, refunds, movements, or receipts, correcting them only by further records. *History is the evidence for every business figure.* | Tests attempt updates and deletions through every interface; all refused. *TST; AT, IN.* | SRS-DAT-002, SRS-PAY-018, SRS-PAY-016; BR-INV-006, BR-ORD-006, BR-PAY-010, BR-PAY-011; BAC-14, BAC-21, BAC-26 | M04, M08, M17 | Must Have, R1, Derived | — | Untraceable financial or stock history. |

### 6.8 Backup and Recovery (REC)

A successful backup is not evidence of recoverability; restoration must be demonstrated. Section 7.9 summarizes.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-REC-001 | **Database backup.** The system's database shall be backed up at a frequency that meets the proposed recovery point objective. *Orders and stock history cannot be recreated.* | RPO per TGT-22 and frequency per TGT-24; backup records show each run. *PRD; IN, MON.* | SRS-NFR-028; BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | All | Must Have, R1, Conditional | UBD-48, TGT-22, TGT-24 | Loss of orders and payments. |
| NFR-REC-002 | **Recovery time.** The system shall be restorable to service within the proposed recovery time objective after loss of its database or application. *Long outages stop trading.* | RTO per TGT-23, demonstrated in restoration tests. *TST; RT.* | SRS-NFR-029; BR-ORD-006; BAC-14 | All | Must Have, R1, Conditional | UBD-48, TGT-23 | Extended loss of sales. |
| NFR-REC-003 | **Media recovery.** The system's product media shall be recoverable to within the proposed media recovery point. *Products cannot be published without images.* | TGT-27; restoration test includes media. *TST; RT.* | SRS-NFR-028, FR-CAT-008; BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | M03 | Must Have, R1, Conditional | UBD-48, TGT-27 | Catalog unusable after loss. |
| NFR-REC-004 | **Configuration recovery.** The system's business settings shall be recoverable with the database, and its environment configuration and deployment definitions from version control and the secret store. *A restored database is useless without its configuration.* | Restoration test rebuilds an environment from these sources alone. *TST; RT.* | SRS-NFR-029, SRS-NFR-020; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-ORD-006; BAC-01, BAC-14, BAC-24, BAC-28, BAC-41 | All | Must Have, R1, Conditional | UBD-27, UBD-48 | Restored system cannot run. |
| NFR-REC-005 | **Backup confidentiality and separation.** The system's backups shall be encrypted, accessible only to authorized operators, and held apart from the failure of the primary environment. *Backups hold all customer data.* | Inspection of backup configuration. Storage location not decided. *PRD; IN.* | SRS-NFR-028, SRS-NFR-005; BR-INV-006, BR-ORD-006, BR-SEC-003, BR-SEC-004; BAC-14, BAC-21, BAC-32 | All | Must Have, R1, Conditional | UBD-27, UBD-48 | Disclosure through backups, or loss with the primary. |
| NFR-REC-006 | **Backup verification.** The system's backups shall each be checked for completion and integrity, with failures alerted. *A failed backup discovered during recovery is too late.* | Monitoring shows every backup checked; a failed backup raises an alert. *PRD; MON.* | SRS-NFR-028; BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | All | Must Have, R1, Conditional | UBD-48 | Unusable backups. |
| NFR-REC-007 | **Restoration testing.** The system's data shall be restored from backup in a test environment before launch and periodically afterwards, with the restored data checked by the integrity checks of NFR-INT-001, NFR-INT-007, and NFR-INT-012. *Recoverability is proved only by restoring.* | Frequency per TGT-26; each test records time taken, data point reached, and check results. A successful backup alone is not evidence. *TST; RT.* | SRS-NFR-029; BR-ORD-006; BAC-14 | All | Must Have, R1, Conditional | UBD-48, TGT-26 | False confidence in recovery. |
| NFR-REC-008 | **Recovery procedures.** The system shall be supported by documented recovery procedures for database, media, configuration, and application failure, kept current with each release. *Recovery under pressure needs written steps.* | Procedures reviewed before launch and exercised in restoration tests. *TST; IN, RT.* | SRS-NFR-030, SRS-NFR-024; BR-MIG-008, BR-MIG-010; BAC-31, BAC-34 | All | Must Have, R1, Proposed | UBD-48 | Slow or mistaken recovery. |
| NFR-REC-009 | **Authorized recovery.** The system's production data shall be restored only by authorized operators with recorded approval of the Business Owner or delegate. *Restoring overwrites newer records.* | Inspection of recovery records. *PRD; IN.* | SRS-NFR-030, SRS-SEC-007; BR-MIG-010, BR-SEC-002, BR-SEC-005; BAC-23, BAC-34, BAC-40 | All | Should Have, R1, Proposed | UBD-27, UBD-48 | Unauthorized rollback of business records. |
| NFR-REC-010 | **Reconciliation after restoration.** The system shall identify, after a restore to an earlier point, the payments, orders, and messages that occurred after that point using provider and notification records, before ordering is reopened. *Money received after the restore point must not be lost.* | Restoration test includes post-restore reconciliation steps. *TST; RT.* | SRS-NFR-029, SRS-PAY-017; BR-ORD-006, BR-PAY-010, BR-RPT-009; BAC-14, BAC-26 | M08, M17 | Must Have, R1, Conditional | UBD-10, UBD-11, UBD-46, UBD-48 | Lost payments or orders after recovery. |
| NFR-REC-011 | **Operational and legal retention kept apart.** The system's backup retention shall follow the proposed operational retention, separately from any legally required record retention, which remains undecided. *Backups are not a substitute for record retention.* | TGT-25; legal retention per UBD-29 when decided. *PRD; IN.* | SRS-NFR-028, SRS-DAT-006; BR-INV-006, BR-ORD-006; BAC-14, BAC-21 | All | Must Have, R1, Conditional | UBD-29, UBD-48, TGT-25 | Records lost or kept unlawfully. |

### 6.9 Observability and Auditability (OBS)

Technical logs serve diagnosis; business audit records are business evidence with their own integrity and access rules. No monitoring vendor or retention period is chosen.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-OBS-001 | **Structured logging with correlation.** The system shall write technical logs as structured records carrying a correlation identifier that follows a request through every component, and the business reference concerned where there is one. *Failed operations must be traceable.* | Inspection: any failed order can be traced from its reference through all log records. *TST; IN, DM.* | SRS-NFR-038; BR-ORD-010, BR-SEC-006; BAC-17, BAC-24 | All | Must Have, R1, Derived | — | Failures cannot be diagnosed. |
| NFR-OBS-002 | **Structured error reporting.** The system shall report each unexpected error with its correlation identifier, operation, and business reference, grouped so that repeated errors are counted rather than lost. *Errors must reach someone who can act.* | Demonstration with injected errors. *TST; DM.* | SRS-NFR-038; BR-ORD-010, BR-SEC-006; BAC-17, BAC-24 | All | Must Have, R1, Proposed | UBD-48 | Silent failures. |
| NFR-OBS-003 | **Health visibility.** The system shall expose the health of the application and of each dependency it needs, distinguishing unable to serve from serving with reduced function. *Operations and deployments depend on knowing health.* | Health checks reflect injected dependency failures correctly. *TST; DM.* | SRS-NFR-017; BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | All | Must Have (proposed), R1, Conditional | UBD-34, UBD-48 | Outages detected by customers first. |
| NFR-OBS-004 | **Performance and capacity metrics.** The system shall record request rates, median and high-percentile response times, error rates per operation, reservation refusals, notification backlog, and resource use. *Targets cannot be managed without measurement.* | Metrics visible for every operation in TGT-01 to TGT-07. *PRD; MON.* | SRS-NFR-011, SRS-NFR-018; BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | All | Should Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34 | Degradation goes unnoticed. |
| NFR-OBS-005 | **Security event visibility.** The system shall record security events, including failed sign-ins, blocks, refused operations, failed guest and pickup verifications, and session revocations, and show them to authorized reviewers. *Attacks must be visible to be stopped.* | Each listed event produced in test appears for a reviewer with PG-AUD. *TST; AT.* | SRS-NFR-009; BR-SEC-006; BAC-24 | M01, M02, M10 | Must Have, R1, Derived | UBD-48 | Undetected attacks. |
| NFR-OBS-006 | **Critical failure alerts.** The system shall alert platform operations to critical failures, including failed reservations caused by errors, payment verification failures, notification failures, integrity check disagreements, and failed backups. *Some failures need a person at once.* | Alert raised within TGT-31 of each injected failure. *PRD; MON, DM.* | SRS-NFR-039, SRS-NOT-012; BR-NOT-008; BAC-17 | All | Should Have, R1, Conditional | UBD-25, UBD-48, TGT-31 | Business failures continue unnoticed. |
| NFR-OBS-007 | **External dependency monitoring.** The system shall record success rate, response time, and timeouts for each external service. *Provider problems must be distinguishable from platform problems.* | Metrics visible per service with simulators in test. *PRD; MON.* | SRS-INT-005, SRS-NFR-039; BR-NOT-008, BR-PAY-004; BAC-12, BAC-17 | M13, M17 | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-11, UBD-25, UBD-48 | Misdiagnosed outages. |
| NFR-OBS-008 | **Audit records distinct from technical logs.** The system shall keep business audit records separately from technical logs, with their own access restrictions, integrity protection, and retention. *Audit records are business evidence; logs are diagnostic.* | Inspection: audit records are not stored in or derived from technical logs. *TST; IN.* | SRS-SEC-016, SRS-SEC-019; BR-SEC-006, BR-SEC-007; BAC-24 | M02, M14 | Must Have (proposed), R1, Proposed | — | Audit evidence lost with log rotation. |
| NFR-OBS-009 | **Audit coverage.** The system shall record in the audit record staff permission changes, product and price changes, stock adjustments, allocation transfers, goods receipts, order state changes, dispatch, pickup collection, cancellation decisions, return inspections, financial operations, and business configuration changes. *Accountability for every sensitive action (BR-SEC-006).* | Test performs each listed action and finds its audit entry with actor, record, time, and values. *TST; AT.* | SRS-SEC-016, SRS-SEC-017, SRS-SEC-020, FR-STA-010; BR-INV-013, BR-SEC-006, BR-SEC-007; BAC-21, BAC-24 | All | Must Have, R1, Proposed | — | Unaccountable actions. |
| NFR-OBS-010 | **Audit integrity and access.** The system shall make audit records append-only, detect any alteration, use a consistent time source, and show them only to staff with PG-AUD. *An alterable audit record proves nothing.* | Tests attempt alteration and unauthorized viewing; both refused or detected. Retention per approved policy (UBD-29). *TST; ST.* | SRS-SEC-019, SRS-SEC-022, SRS-RPT-011; BR-SEC-006; BAC-24 | M02, M14 | Must Have, R1, Conditional | UBD-27, UBD-29 | Audit evidence can be falsified. |
| NFR-OBS-011 | **Audit traceability.** The system shall link each audit entry to its actor, the record affected, and the correlation identifier of the request, so that all entries for one order or SKU can be listed. *Investigations follow records, not dates.* | Demonstration: list all entries for an order. *TST; DM.* | SRS-SEC-016, SRS-RPT-011; BR-SEC-006, BR-SEC-007; BAC-24 | All | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-27 | Investigations cannot be completed. |

### 6.10 Maintainability (MNT)

The modular monolith direction is proposed, not decided. No package structure, pattern, or framework is prescribed.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-MNT-001 | **Module responsibility boundaries.** The system shall keep catalog, inventory, order, payment, fulfillment, customer, notification, and administration responsibilities in separately changeable and testable modules with defined interfaces between them. *Changes in one area must not break another.* | Design review; dependency analysis shows no undeclared cross-module access. The modular monolith approach is proposed, not decided (BA-001 Section 18). *TST; IN, AN.* | SRS-NFR-021 | All | Should Have, R1, Proposed | — | Changes cause regressions elsewhere. |
| NFR-MNT-002 | **Business rule traceability.** The system shall let each implemented business rule be traced to the BA-005 rule and SRS or functional requirement it satisfies. *Rules change; their implementations must be findable.* | Review samples critical rules and finds each traced in code or tests. *TST; IN.* | SRS-NFR-022 | All | Should Have, R1, Proposed | — | Rule changes are missed or misapplied. |
| NFR-MNT-003 | **Consistent conventions.** The system shall follow documented coding conventions checked automatically on every change. *Consistency reduces errors.* | Build fails on convention violations. *LOC, TST; IN.* | SRS-NFR-021 | All | Should Have (proposed), R1, Proposed | — | Inconsistent, harder-to-change code. |
| NFR-MNT-004 | **Controlled dependencies.** The system shall use third-party components from a recorded list with pinned versions and reviewed licences, adding one only by a recorded decision. *Every dependency is a long-term liability.* | Inspection of dependency records. *TST; IN.* | SRS-NFR-022 | All | Should Have (proposed), R1, Proposed | — | Unvetted or incompatible components. |
| NFR-MNT-005 | **Database change discipline.** The system shall change its database structure only through versioned, reviewed migration scripts applied in order, never by manual change, each tested against a production-like copy before release. *Schema drift corrupts records and blocks recovery.* | Inspection of the migration history; deployment refuses an unversioned change. *TST; IN, IT.* | SRS-NFR-016, SRS-DAT-002; BR-INV-006, BR-ORD-006, BR-PAY-011; BAC-14, BAC-21, BAC-26 | All | Must Have (proposed), R1, Proposed | — | Data loss or failed deployments. |
| NFR-MNT-006 | **Compatible changes.** The system shall be changed so that the storefront, dashboard, and server remain compatible during a deployment, and database changes do not break the running version. *Customers are mid-checkout during deployments.* | Deployment test with old and new versions side by side. *TST; IT.* | SRS-NFR-016; BR-ORD-006; BAC-14 | All | Should Have (proposed; SRS sources Must Have), R1, Proposed | — | Failed checkouts during releases. |
| NFR-MNT-007 | **Documentation.** The system shall be delivered with recorded architecture decisions, operations procedures, and role-based staff guidance, kept current with each release. *Supports onboarding and support (BR-MIG-008, BR-MIG-010).* | Review before launch and at each release. *TST; IN.* | SRS-NFR-024; BR-MIG-008, BR-MIG-010; BAC-31, BAC-34 | All | Must Have, R1, Proposed | UBD-48 | Knowledge held only by individuals. |
| NFR-MNT-008 | **Change traceability.** The system's changes shall each reference the requirement, finding, or defect they address. *Links decisions to their implementation.* | Inspection of change history. *TST; IN.* | SRS-NFR-022 | All | Should Have (proposed), R1, Proposed | — | Changes cannot be explained. |

### 6.11 Testability and Quality Assurance (TST)

Critical business paths come before coverage percentages. No test has yet been run.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-TST-001 | **Testable without production.** The system shall be testable without production data and without live external providers, using simulators for payment, notification, and delivery services. *Providers are not yet selected; production data must stay protected.* | Full automated suite runs in an isolated environment with simulators only. *LOC, TST; IN, DM.* | SRS-NFR-023 | All | Should Have, R1, Proposed | — | Tests depend on unavailable or sensitive resources. |
| NFR-TST-002 | **Critical rule verification gate.** The system shall have automated tests for every business rule in the critical validation areas of SRS-001 Section 27.2, and a release shall be blocked while any of them fails. *Critical rules protect stock, money, and access.* | Traceability report maps each critical rule to passing tests. *TST; AN.* | SRS-NFR-022, SRS-NFR-023 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | — | Critical defects reach production. |
| NFR-TST-003 | **Test levels.** The system shall have unit, integration, database integration against the same database engine as production, and end-to-end tests, each run automatically. *Each level finds different defects.* | Build reports show each level. *TST; IN.* | SRS-NFR-023 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | — | Defects found late. |
| NFR-TST-004 | **Critical journey tests.** The system shall have automated end-to-end tests in Khmer and English for placement, cancellation, dispatch, failed delivery, pickup, return inspection, guest access, and staff sensitive operations. *These journeys carry the business.* | Test suite inventory. *TST; AT.* | SRS-NFR-023, SRS-LOC-001; BR-LOC-001; BAC-02 | All | Must Have (proposed), R1, Proposed | — | Journey regressions. |
| NFR-TST-005 | **Authorization tests.** The system shall have negative tests for every permission group and every object-level access rule. *Access control errors are rarely visible in normal use.* | Coverage report by permission group. *TST; ST.* | SRS-NFR-004, SRS-SEC-003; BR-SAL-005, BR-SEC-001; BAC-07, BAC-23 | All | Must Have (proposed), R1, Proposed | UBD-27 | Broken access control. |
| NFR-TST-006 | **Concurrency and integrity tests.** The system shall have automated concurrency tests for CI-01 to CI-09 of FR-001, each followed by the integrity checks of NFR-INT-001 and NFR-INT-012. *Concurrency defects appear only under load.* | Test runs record outcomes and invariant results. *TST; CT.* | SRS-NFR-013, SRS-NFR-014; BR-INV-004, BR-ORD-001, BR-PAY-007, BR-SAL-011; BAC-09, BAC-12, BAC-13 | M04, M07, M09, M10, M17 | Must Have (proposed), R1, Proposed | UBD-56 | Overselling and double deductions in production. |
| NFR-TST-007 | **Security testing.** The system shall be tested by static analysis and dependency scanning on every build, by dynamic security testing before each release, and by an independent penetration test before launch. *Security cannot be added at the end.* | Reports for each activity; findings tracked per TGT-30. *TST; ST.* | SRS-NFR-003, SRS-NFR-004; BR-SAL-005, BR-SEC-001, BR-SEC-003; BAC-07, BAC-23, BAC-32 | All | Must Have (proposed), R1, Proposed engineering target | TGT-30 | Exploitable weaknesses at launch. |
| NFR-TST-008 | **Performance testing.** The system shall be load tested with workloads WP-1, WP-2, WP-C, and data set WP-D before launch and before releases that affect critical operations. *Performance problems are found by testing or by customers.* | Reports against TGT-01 to TGT-12. *TST; PT.* | SRS-NFR-011; BR-ADM-004, BR-SAL-001; BAC-07, BAC-13 | All | Must Have (proposed), R1, Conditional | UBD-34, TGT-11, TGT-12 | Failure at the first busy period. |
| NFR-TST-009 | **Regression testing.** The system shall run its automated regression suite on every change to the main line, and a failing suite shall block the change. *Prevents reintroducing fixed defects.* | Build history. *TST; IN.* | SRS-NFR-023 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | — | Recurring defects. |
| NFR-TST-010 | **Coverage as information, not a gate.** The system's code coverage shall be measured and reported, but no coverage percentage shall replace the critical rule gate of NFR-TST-002. *Coverage shows untested code, not tested behaviour.* | Coverage reports reviewed with the rule traceability report. *TST; AN.* | SRS-NFR-023 | All | Could Have (proposed; SRS sources Should Have), R1, Proposed | — | False confidence from high coverage. |
| NFR-TST-011 | **Release acceptance gate.** The system shall be released only when the critical rule gate passes, no critical or high vulnerability is open beyond TGT-30, migrations are verified, restoration has been tested per TGT-26, business acceptance tests for the release have passed, and release approval is recorded. *Combines the gates into one decision.* | Release checklist recorded for each release. Commercial launch needs the Business Owner's approval (SEL-41). *TST; IN.* | SRS-NFR-023, SRS-NFR-029; BR-ORD-006; BAC-14 | All | Must Have (proposed), R1, Conditional | UBD-48, TGT-26, TGT-30 | Unready releases. |

### 6.12 Usability and Responsive Design (USA)

Mobile-first storefront, responsive dashboard, Khmer by default with English, English dashboard. No screens are designed here.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-USA-001 | **Mobile-first storefront.** The system shall present the Customer Storefront for phones first and make every customer function work on tablets and desktop computers. *Selected (SEL-35).* | Each critical journey completed on the NFR-CMP-002 screen set. *TST; UT, AT.* | SRS-NFR-025; BR-CUS-016; BAC-42 | M06, M07 | Must Have, R1, Selected — Pending Formal Business Approval | — | Customers on phones cannot buy. |
| NFR-USA-002 | **Responsive dashboard.** The system shall present the Administration Dashboard so that it adapts to the screen sizes staff use. *Staff devices are undecided (UBD-52).* | Staff tasks completed on the NFR-CMP-002 screen set. *TST; UT.* | SRS-ADM-010; BR-ADM-011; BAC-42 | M14 | Should Have, R1, Selected — Pending Formal Business Approval | UBD-52 | Staff tasks slowed on available devices. |
| NFR-USA-003 | **Understandable feedback.** The system shall tell the user the outcome of each action in plain language and, for an error, what they can do next. *Users must know what happened.* | Usability review of every error message in both languages. *TST; UT, IN.* | SRS-NFR-026; BR-LOC-004, BR-SAL-001; BAC-02, BAC-07 | All | Must Have, R1, Derived | — | Repeated or abandoned actions. |
| NFR-USA-004 | **Input preserved on error.** The system shall keep the valid information a user has entered when a form is rejected or a session expires during entry, except passwords. *Re-entering data on a phone causes abandonment.* | Tests on checkout, registration, receiving, and product forms. *TST; AT.* | SRS-NFR-027; BR-SAL-001; BAC-07 | All | Must Have, R1, Proposed | — | Abandoned checkouts. |
| NFR-USA-005 | **Duplicate action prevention.** The system shall show that an action is in progress and prevent the same control from submitting it again until the outcome is known. *Slow connections invite repeated taps.* | Test: repeated taps submit once; server-side protection (NFR-REL-002) still applies. *TST; AT.* | SRS-NFR-014, SRS-NFR-026; BR-LOC-004, BR-PAY-007, BR-SAL-001, BR-SAL-011; BAC-02, BAC-07, BAC-12 | All | Must Have, R1, Proposed | — | Duplicate orders or actions. |
| NFR-USA-006 | **Confirmation of consequential staff actions.** The system shall show a summary of the effect and require explicit confirmation before cancellation, dispatch, collection, adjustment, transfer, refund execution, and access changes. *Mistakes in these actions are costly to reverse.* | Usability review of each listed action. *TST; UT, IN.* | SRS-NFR-026, SRS-SEC-007; BR-LOC-004, BR-SAL-001, BR-SEC-002, BR-SEC-005; BAC-02, BAC-07, BAC-23, BAC-40 | M02, M04, M09, M10, M11, M17 | Must Have, R1, Proposed | UBD-27 | Irreversible mistakes. |
| NFR-USA-007 | **Clear availability and status.** The system shall use consistent plain-language terms for availability and for the separate order, payment, and fulfillment states in both languages. *Customers judge whether to wait or contact support.* | Review of all status terms against BA-005 state names and their translations. *TST; IN, UT.* | SRS-CAT-008, SRS-ORD-012; BR-CAT-011, BR-ORD-004; BAC-13, BAC-35 | M06, M08 | Must Have, R1, Selected — Pending Formal Business Approval | — | Support enquiries and mistrust. |
| NFR-USA-008 | **Unstable connections.** The system shall let a customer on an unstable connection complete or safely retry each step, and find out whether an order was placed. *Mobile connections in Cambodia may be unstable (BA-004 Section 23).* | Tests with simulated dropped and slow connections during checkout. *TST; IT, UT.* | SRS-NFR-015, SRS-NFR-025; BR-CUS-016, BR-SAL-001; BAC-07, BAC-42 | M06, M07 | Must Have, R1, Proposed | — | Lost or duplicated orders. |
| NFR-USA-009 | **Return to task after interruption.** The system shall return a customer or staff member to the task they were doing after sign-in or session expiry, with the cart kept. *Interruptions are frequent on phones and in busy stores.* | Test of re-authentication during checkout and during staff tasks. *TST; AT.* | SRS-SAL-006, SRS-NFR-027; BR-SAL-001, BR-SAL-013; BAC-07, BAC-37 | All | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-58 | Lost work. |
| NFR-USA-010 | **Usability evaluation.** The system's critical journeys shall be evaluated with representative customers and staff, in Khmer and English, before launch. *Personas are hypotheses (BA-004 Section 5).* | Evaluation report with findings and actions. Research arrangements undecided (UBD-53). *TST; UT.* | SRS-NFR-026, SRS-NFR-025; BR-CUS-016, BR-LOC-004, BR-SAL-001; BAC-02, BAC-07, BAC-42 | All | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-53 | Designs fail real users. |

### 6.13 Accessibility (ACC)

WCAG 2.2 Level AA is the selected design and testing target (SEL-36), pending formal approval. No conformance is claimed before assessment.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-ACC-001 | **WCAG 2.2 AA design and testing target.** The system shall be designed and tested against WCAG 2.2 Level AA for the Customer Storefront and the Administration Dashboard, without any claim of conformance until assessed. *Selected target (SEL-36).* | Assessment approach in NFR-ACC-013; no conformance statement is made. *TST; AXT.* | SRS-NFR-031; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | UBD-51 | Excludes users; possible legal exposure (UBD-29). |
| NFR-ACC-002 | **Keyboard operation and visible focus.** The system shall make every interactive function operable by keyboard, with a visible focus indicator that is not hidden by other content. *Some users cannot use a pointer.* | Manual keyboard test of every page type. *TST; AXT.* | SRS-NFR-032; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Functions unusable without a mouse. |
| NFR-ACC-003 | **Semantic structure and assistive technology.** The system shall use structure that conveys headings, regions, lists, and tables, and expose the name, role, and state of every control to assistive technologies. *Screen reader users depend on structure.* | Automated checks plus screen reader testing of critical journeys. *TST; AXT.* | SRS-NFR-033; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Content unusable with screen readers. |
| NFR-ACC-004 | **Labels and validation messages.** The system shall give every form field a visible, programmatically associated label and present validation messages that identify the field, explain the correction, and are announced. *Errors must be understood to be corrected.* | Manual test of checkout, registration, and staff forms. *TST; AXT.* | SRS-NFR-034; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Forms cannot be completed. |
| NFR-ACC-005 | **Text alternatives.** The system shall present Khmer and English text alternatives for product images and accessible names for icons. *Images carry product information.* | Inspection of product pages; staff can maintain alternatives (FR-CAT-008). *TST; AXT.* | SRS-NFR-035; BR-CAT-008, BR-CUS-015; BAC-02, BAC-43 | M03, M06 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-50 | Products not understandable without sight. |
| NFR-ACC-006 | **Contrast.** The system shall present text and essential interface elements with contrast meeting the WCAG 2.2 AA criteria. *Screens are read in bright light and with low vision.* | Automated contrast checks and manual review of states such as focus and disabled. *TST; AXT.* | SRS-NFR-036; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Unreadable text. |
| NFR-ACC-007 | **Language of content.** The system shall identify the language of each page and of any passage in the other language. *Assistive technology must pronounce Khmer and English correctly.* | Inspection of page markup in both languages. *TST; AXT.* | SRS-NFR-037; BR-CUS-015, BR-LOC-006; BAC-02, BAC-43 | All | Must Have, R1, Derived | — | Content read incorrectly. |
| NFR-ACC-008 | **Status not by colour alone.** The system shall convey order, payment, stock, and validation states by text or symbol as well as colour. *Colour is not perceived by everyone.* | Review of every status display. *TST; AXT.* | SRS-NFR-041; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | States misread. |
| NFR-ACC-009 | **Accessible language switch.** The system shall make the language switch reachable by keyboard and assistive technology and identifiable by someone who cannot read the current language. *Switching language is the first step for many users.* | Manual test in both languages. *TST; AXT.* | SRS-NFR-042; BR-CUS-015, BR-LOC-003; BAC-02, BAC-43 | M06, M15 | Must Have, R1, Selected — Pending Formal Business Approval | — | Users stuck in a language they cannot read. |
| NFR-ACC-010 | **Resize and reflow.** The system shall remain usable with enlarged text and at narrow widths without loss of content or two-direction scrolling, as WCAG 2.2 AA requires. *Khmer script needs legible size (BA-004 Section 21).* | Manual test with enlarged text and narrow viewports in both languages. *TST; AXT.* | SRS-NFR-031; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Content cut off for low-vision users. |
| NFR-ACC-011 | **Dialogs and custom controls.** The system shall move focus into dialogs, keep it there until they close, return it afterwards, and make custom controls follow established accessible interaction patterns. *Dialogs are a common accessibility failure.* | Manual keyboard and screen reader tests of each dialog and custom control. *TST; AXT.* | SRS-NFR-031, SRS-NFR-033; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Users trapped or lost in dialogs. |
| NFR-ACC-012 | **Touch targets.** The system shall provide touch targets meeting the WCAG 2.2 AA target size criterion. *Phones are the main device (SEL-35).* | Measurement of interactive targets on storefront pages. *TST; AXT.* | SRS-NFR-031, SRS-NFR-025; BR-CUS-015, BR-CUS-016; BAC-42, BAC-43 | M06, M07 | Must Have, R1, Selected — Pending Formal Business Approval | — | Mis-taps on small controls. |
| NFR-ACC-013 | **Accessible authentication and assessment approach.** The system shall not require a cognitive test such as remembering or transcribing for sign-in or verification beyond what WCAG 2.2 AA allows, and its accessibility shall be assessed by automated checks on every build plus manual keyboard and screen reader testing, including Khmer, before launch. *Automated tools find only part of the issues.* | Assessment record listing tools, pages, and findings; no conformance claim. *TST; AXT.* | SRS-NFR-031; BR-CUS-015; BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | UBD-51 | Undetected barriers. |

### 6.14 Localization (LOC)

Khmer and English throughout the storefront; English dashboard prepared for later localization. No automatic translation; currency presentation deferred.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-LOC-001 | **Khmer and English rendering.** The system shall store Khmer as Unicode and render Khmer and English correctly, including Khmer subscript consonants and vowel placement, in the storefront, notifications, and documents. *Incorrect Khmer is unreadable.* | Review by a Khmer reader on the NFR-CMP-001 platforms. *TST; IN, UT.* | SRS-LOC-009, SRS-LOC-001, SRS-LOC-002; BR-LOC-001, BR-LOC-002, BR-LOC-006; BAC-02 | M06, M13, M15 | Must Have, R1, Proposed | — | Customers cannot read content. |
| NFR-LOC-002 | **Khmer font availability.** The system shall deliver or select fonts covering Khmer so that text renders without missing glyphs on supported platforms, without depending on fonts installed on the device. *Device fonts vary.* | Test on each NFR-CMP-001 platform. *TST; AT, IN.* | SRS-LOC-009; BR-LOC-006; BAC-02 | M06, M13 | Must Have, R1, Proposed | — | Boxes instead of text on some devices. |
| NFR-LOC-003 | **Bilingual content integrity.** The system shall store Khmer and English versions of content separately, without truncation, encoding loss, or mixing. *Content quality depends on storage integrity.* | Round-trip tests with long and complex Khmer text. *TST; AT.* | SRS-LOC-005, SRS-LOC-008; BR-CAT-008, BR-LOC-004; BAC-02 | M03, M15 | Must Have, R1, Selected — Pending Formal Business Approval | UBD-41, UBD-50 | Corrupted product content. |
| NFR-LOC-004 | **Consistent language switching and persistence.** The system shall keep the selected language across pages, checkout, and later visits, store it with each order, and keep it for a registered customer's account. *Language must not change unexpectedly.* | Test switching mid-journey and across sessions. *TST; AT.* | SRS-LOC-004, SRS-LOC-003, SRS-NOT-009; BR-CUS-007, BR-LOC-003, BR-LOC-008; BAC-02, BAC-25 | M06, M07, M13 | Must Have, R1, Established Baseline | UBD-25 | Mixed-language experiences. |
| NFR-LOC-005 | **Localized messages and notifications.** The system shall present validation, error, status messages, and notifications in the selected language with consistent terms. *Messages are part of the experience.* | Review of message catalogues in both languages for completeness and terminology. *TST; IN.* | SRS-LOC-006, SRS-NOT-009; BR-CUS-007, BR-LOC-004, BR-LOC-008; BAC-02, BAC-25 | All | Must Have, R1, Established Baseline | UBD-25, UBD-50 | Untranslated messages. |
| NFR-LOC-006 | **Text expansion.** The system shall lay out text so that both languages display fully at all supported sizes without clipping or overlap. *Khmer and English differ in length and height.* | Visual tests with the longest strings in each language. *TST; AT, IN.* | SRS-LOC-001, SRS-LOC-002; BR-LOC-001, BR-LOC-002; BAC-02 | M06, M14 | Must Have, R1, Proposed | — | Clipped or overlapping text. |
| NFR-LOC-007 | **Date and time presentation.** The system shall present dates and times in Cambodia's time zone in a format suited to the selected language, while recording them unambiguously. *Wrong times mislead pickup and delivery.* | Tests around midnight and across languages. *TST; AT.* | SRS-LOC-001; BR-LOC-001; BAC-02 | All | Must Have, R1, Proposed | — | Customers arrive at the wrong time. |
| NFR-LOC-008 | **Externalized text.** The system shall keep all user interface text outside program logic so that the dashboard can be localized later without changing behaviour. *Selected for future localization (SEL-34).* | Inspection finds no hard-coded interface text. *TST; IN.* | SRS-LOC-013; BR-LOC-009; BAC-36 | M14, M15 | Should Have, R1, Selected — Pending Formal Business Approval | — | Costly later localization. |
| NFR-LOC-009 | **Currency presentation deferred.** The system shall present currency amounts only in formats the business approves and shall not hard-code a format or rounding rule. *Currency presentation is undecided.* | Inspection; applied once decided. *TST; IN.* | SRS-LOC-010; BR-LOC-005; BAC-03 | M06, M07, M17 | Must Have, R1, Conditional | UBD-09, UBD-54 | A format applied without approval. |

### 6.15 Compatibility (CMP)

The browser policy is proposed. Native mobile applications are outside Release 1.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-CMP-001 | **Proposed browser support policy.** The system shall support the current and previous major versions of Chrome, Edge, Firefox, and Safari on desktop, and of Chrome on Android and Safari on iOS, unless the business approves a different policy. *Customers and staff use current browsers.* | Proposed policy, to be confirmed by device research (BA-004 Section 23). Critical journeys tested on each. *TST; AT.* | SRS-NFR-025; BR-CUS-016; BAC-42 | M06, M07, M14 | Must Have (proposed), R1, Proposed | UBD-52, UBD-53 | Customers on common devices cannot buy. |
| NFR-CMP-002 | **Screen sizes.** The system shall be tested on a small phone, a large phone, a tablet, a laptop, and a desktop screen size. *Responsive design (SEL-35).* | Critical journeys completed at each size. *TST; AT.* | SRS-NFR-025, SRS-ADM-010; BR-ADM-011, BR-CUS-016; BAC-42 | M06, M07, M14 | Must Have (proposed), R1, Proposed | UBD-52 | Layouts broken on some devices. |
| NFR-CMP-003 | **Input methods.** The system shall work with touch, mouse, and keyboard on every supported platform. *Phones are touch; staff may use keyboards.* | Test critical journeys with each input method. *TST; AT.* | SRS-NFR-032, SRS-NFR-025; BR-CUS-015, BR-CUS-016; BAC-42, BAC-43 | All | Must Have, R1, Selected — Pending Formal Business Approval | — | Functions unusable with some inputs. |
| NFR-CMP-004 | **No installation required.** The system shall be usable in a supported browser without installing an application, extension, or font; native applications are outside Release 1. *The selected model is a responsive web application.* | Inspection. *TST; IN.* | SRS-NFR-025, SRS-INT-007; BR-ADM-001, BR-CUS-016; BAC-23, BAC-42 | All | Must Have (proposed), R1, Proposed | UBD-52 | Customers cannot buy without installing. |
| NFR-CMP-005 | **Older or unsupported browsers.** The system shall either keep browsing and ordering usable on unsupported browsers or tell the user plainly that the browser is unsupported. *Customers must not fail silently.* | Test on an unsupported browser. *TST; AT.* | SRS-NFR-026; BR-LOC-004, BR-SAL-001; BAC-02, BAC-07 | M06, M07 | Should Have (proposed; SRS sources Must Have), R1, Proposed | — | Silent failure at checkout. |

### 6.16 Deployability and Environment Management (DEP)

No build files, pipelines, cloud resources, or scripts are created by this document. Proposed technologies are not mandatory.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-DEP-001 | **Reproducible builds.** The system shall be built from version-controlled source with pinned dependencies so that the same source produces the same deployable artifact. *Releases must be repeatable and auditable.* | Two builds of one version compared. *TST; IN.* | SRS-NFR-022 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | — | Untraceable production artifacts. |
| NFR-DEP-002 | **Local development environment.** The system shall have a documented local environment that starts the core profile with one command and runs the automated tests. *Fast, consistent development.* | A new developer starts and tests the system using the documentation only. *LOC; DM.* | SRS-NFR-023 | All | Should Have (proposed), R1, Proposed engineering target | TGT-28 | Slow onboarding and inconsistent results. |
| NFR-DEP-003 | **Environment set.** The system shall run in separate local, test, and production environments, the test environment resembling production in configuration and data volume. *Tests mean little in an unrepresentative environment.* | Inspection of environment definitions. *TST; IN.* | SRS-NFR-023 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | UBD-48 | Defects appear only in production. |
| NFR-DEP-004 | **Repeatable deployment.** The system shall be deployed by the same automated process in every environment, with no manual change in production. *Manual changes cause drift and errors.* | Deployment records show the same process. *TST; IN.* | SRS-NFR-022 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed | — | Failed or inconsistent deployments. |
| NFR-DEP-005 | **Migration verification in deployment.** The system shall apply database migrations as part of deployment, stop the deployment if a migration fails, and leave no partly applied migration. *A half-migrated database is a data incident.* | Deployment test with a failing migration. *TST; IT.* | SRS-NFR-016; BR-ORD-006; BAC-14 | All | Must Have (proposed), R1, Proposed | — | Corrupted or unusable database. |
| NFR-DEP-006 | **Health-checked release.** The system shall direct traffic to a new version only after its health checks pass. *Bad releases must not reach customers.* | Deployment test with a failing health check keeps the old version serving. *TST; IT.* | SRS-NFR-017; BR-ADM-006, BR-SAL-001; BAC-07, BAC-15 | All | Should Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34, UBD-48 | Outage at every faulty release. |
| NFR-DEP-007 | **Deployment failure recovery.** The system shall have a documented rollback or forward-recovery procedure for each release, compatible with its database changes. *Every release can fail.* | Procedure exercised in test; time per TGT-32. *TST; DM.* | SRS-NFR-030; BR-MIG-010; BAC-34 | All | Must Have (proposed; SRS sources Should Have), R1, Proposed engineering target | UBD-48, TGT-32 | Extended outage after a failed release. |
| NFR-DEP-008 | **Release authorization.** The system shall be released to production only with a recorded approval by the person the business authorizes. *Launch approval is the Business Owner's (SEL-41).* | Release records. *PRD; IN.* | SRS-NFR-024; BR-MIG-008, BR-MIG-010; BAC-31, BAC-34 | All | Must Have (proposed), R1, Proposed | UBD-48 | Unapproved changes in production. |

### 6.17 Configuration (CFG)

Business values are configured, not coded; undecided policies have no defaults.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-CFG-001 | **Configurable business values.** The system shall let authorized staff change the business values it depends on, such as categories, contact channels, service area, estimates, stock levels, and approval arrangements, without software change. *Many values are undecided and will change.* | Each value in FR-ADM-005 changed in test without deployment. *TST; DM.* | SRS-NFR-020; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015; BAC-01, BAC-24, BAC-28, BAC-41 | M14, M15 | Must Have, R1, Derived | UBD-27 | Every business change needs a release. |
| NFR-CFG-002 | **No silent defaults for undecided policy.** The system shall start undecided policy values empty and refuse to perform a dependent operation rather than assume a value. *Prevents unapproved policy by default.* | Test: with delivery pricing unset, delivery orders cannot be confirmed with a zero charge (FR-CHK-014). *TST; AT.* | SRS-SAL-020, SRS-NFR-020; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-SAL-008; BAC-01, BAC-07, BAC-24, BAC-28, BAC-41 | All | Must Have, R1, Conditional | UBD-14, UBD-27 | Policies applied without approval. |
| NFR-CFG-003 | **Validated and audited configuration.** The system shall validate each configuration change and record it with its previous and new values. *Bad configuration can stop sales.* | Invalid values refused; audit entry for valid changes. *TST; AT.* | SRS-NFR-020, SRS-SEC-017; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015, BR-SEC-006, BR-SEC-007; BAC-01, BAC-24, BAC-28, BAC-41 | M14 | Must Have (proposed), R1, Proposed | UBD-27 | Mistaken settings stop operations. |
| NFR-CFG-004 | **Technical and business configuration separated.** The system shall keep technical settings, such as connections, timeouts, and limits, separate from business settings and out of reach of the Administration Dashboard. *Business staff should not change technical behaviour.* | Inspection. *TST; IN.* | SRS-NFR-020; BR-ADM-009, BR-CAT-002, BR-CUS-009, BR-FUL-015; BAC-01, BAC-24, BAC-28, BAC-41 | All | Should Have (proposed; SRS sources Must Have), R1, Proposed | UBD-27 | Accidental technical misconfiguration. |

### 6.18 Resource Efficiency (RES)

The development computer is an Apple Silicon MacBook Pro with 16 GB unified memory (TGT-28). This constrains local development only; no production sizing or cost is proposed.

| ID | Requirement | Measure and verification | Sources | Modules | Priority, release, maturity | Dependencies | Violation impact |
|---|---|---|---|---|---|---|---|
| NFR-RES-001 | **Resource-conscious local development.** The system shall run its core local profile, the application, the storefront and dashboard, and the database, within the proposed memory budget on the development computer, with optional components started only when needed. *Running every component at once would exhaust the development computer.* | TGT-28 measured on the development computer (Apple Silicon, 16 GB unified memory). This is a development constraint, not a production specification. *LOC; AN.* | SRS-NFR-023 | All | Should Have (proposed), R1, Proposed engineering target | TGT-28 | Slow or impossible local development. |
| NFR-RES-002 | **Correctness without optional components.** The system shall behave correctly without a cache or other optional component, which may only improve speed. *Stock and prices must come from the authoritative record.* | Test suite passes with optional components disabled. *LOC, TST; AT.* | SRS-NFR-004; BR-SAL-005, BR-SEC-001; BAC-07, BAC-23 | All | Must Have (proposed), R1, Proposed | — | Stale stock or prices from a cache. |
| NFR-RES-003 | **Bounded database use.** The system shall use a bounded number of database connections and avoid queries that read unbounded data. *Database capacity is the usual first limit.* | Load test shows connections within the configured pool and no unbounded reads. *TST; PT.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Should Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34 | Database exhaustion under load. |
| NFR-RES-004 | **Media storage efficiency.** The system shall keep one original of each image plus the sized versions it serves, and refuse uploads above the proposed size limit. *Media is the largest stored volume.* | TGT-29; inspection of stored media. *TST; IN.* | FR-CAT-008 | M03 | Should Have (proposed), R1, Proposed engineering target | TGT-29 | Storage and bandwidth cost growth. |
| NFR-RES-005 | **Efficient background and external work.** The system shall run background work without continuous polling, respect external providers' rate limits, and avoid repeated calls for unchanged data. *Waste costs money and can breach provider limits.* | Inspection and monitoring of background and external call volumes. *TST; IN, MON.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Could Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34 | Unnecessary cost and throttling by providers. |
| NFR-RES-006 | **Storage growth visibility.** The system shall show database and media storage growth to operations and alert at configurable levels. *Storage exhaustion stops the platform.* | Monitoring shows growth; alert tested. *PRD; MON.* | SRS-NFR-018; BR-SAL-001; BAC-07 | All | Should Have (proposed; SRS sources Must Have), R1, Conditional | UBD-34 | Unexpected outage from full storage. |

---

## 7. Expanded Specifications

### 7.1 Session Management

| Aspect | Customer | Staff |
|---|---|---|
| Identifier | Random, unguessable, encrypted transport only, unreadable by scripts, not in URLs (NFR-SEC-009) | Same |
| New identifier issued | At sign-in, sign-out, and privilege change | Same, and at role change |
| Inactivity limit | TGT-15 | TGT-16 (addresses SRS-SEC-015) |
| Absolute lifetime | TGT-15 | TGT-16 |
| On sign-out | Session invalid on the server at once | Same |
| On password change or reset | All other sessions end | Same |
| On deactivation, closure, or role removal | Closure ends sessions (NFR-PRV-005) | Effective from the next request (NFR-SEC-012) |
| Compromise | Staff can end sessions and require reset (NFR-SEC-007) | Account suspended at once |
| Expiry during a task | Cart kept; user returned to the task after sign-in (NFR-USA-009) | Entered data kept where possible |
| Second factor | Not proposed | Proposed for sensitive permission groups (NFR-SEC-008) |

### 7.2 Guest Order Verification

| Aspect | Requirement |
|---|---|
| Inputs | Order reference and a contact detail recorded on the order |
| Disclosure before verification | None; the response is the same whether or not the order exists (NFR-SEC-004) |
| Challenge | Sent only to the recorded contact detail; random; single use; bound to one order; lifetime per TGT-18 |
| Replay | A used or expired challenge is refused |
| Abuse limits | Attempts per challenge and challenges per order per TGT-18; source rate limits (NFR-SEC-023) |
| Access granted | That one order, for the time in TGT-18; no account or other order |
| Information shown | Only what the order page needs; contact details partly masked |
| Recording | Successes and failures as security events (NFR-OBS-005) |
| Open | Channel and provider (UBD-25) |

### 7.3 Pickup Code

| Aspect | Requirement |
|---|---|
| Generation | Cryptographically secure random source; format decided in design |
| Uniqueness | Unique among open pickup orders |
| Guessing resistance | Per TGT-20, relative to the attempt limit |
| Visibility | The order's customer (account, verified guest view, ready-for-pickup message) and staff with PG-PUP; masked in staff lists until the order is opened |
| Verification | Only against a specific order selected by staff; failures counted per order |
| After collection or cancellation | Invalid; reuse refused and recorded |
| Logging | Never written to technical logs (NFR-PRV-004) |
| Deadline | None; no automatic expiry tied to collection time (SEL-17) |
| Open | Who may hand over (UBD-47); whether another person may collect (SEL-16) |

### 7.4 Concurrent Purchase of Limited Stock

Required outcome under WP-C and any other contention:

1. The sum of successful reservations for a SKU never exceeds its available online stock at the start, plus any stock added during the contention.
2. Each placement either creates a complete order with all its reservations or creates nothing (NFR-REL-001).
3. No failed placement leaves a reservation, movement, payment record, or order.
4. After the run, NFR-INT-001 and NFR-INT-012 report zero violations.
5. The order in which customers added items to carts gives no priority; carts hold nothing.

The mechanism is an architecture decision; the outcome is verified by NFR-TST-006.

### 7.5 Fulfillment Integrity

| Situation | Required outcome | Requirement |
|---|---|---|
| Dispatch confirmed twice or concurrently | One deduction, one consumption | NFR-INT-004 |
| Collection confirmed twice or concurrently | One collection; code invalid after the first | NFR-INT-004, NFR-SEC-034 |
| Same goods redelivered after a failed attempt | No further deduction | NFR-INT-006 |
| Delivery fails | No automatic restoration of sellable stock | NFR-INT-006 |
| Goods returned | Held until inspected and classified | NFR-INT-006 |
| Attempt to release a consumed reservation | Refused | NFR-INT-005 |
| Cancellation races dispatch or collection | Exactly one succeeds | NFR-REL-006 |

### 7.6 Physical Inventory Discrepancy

Illustrative case: recorded sellable 20, reserved 15, available 5; verified physical count 10.

| Step | Required behaviour | Requirement |
|---|---|---|
| Count recorded | The count and its difference of 10 from sellable stock are recorded; quantities do not change | FR-INV-012, NFR-INT-009 |
| Shortage against reservations | The system shows that physical stock is 5 short of reserved stock | NFR-INT-009 |
| Further sales | With no hold, the 5 available units could still be sold. **Proposed control, recommended:** authorized staff place the SKU on sales hold until authorized reconciliation, stopping new reservations (requires Business Owner approval) | FR-INV-024, NFR-INT-010 |
| Affected orders | All orders holding reservations for the SKU are listed as order exceptions; their reservations stay intact | FR-INV-011, NFR-INT-009 |
| Which orders are affected | Not decided by the system. Authorized staff decide which orders to fulfill, delay, or cancel, with reasons | FR-RET-004 |
| Correcting stock | The reduction is applied by an approved adjustment once reserved stock no longer exceeds what will remain | FR-INV-010, FR-INV-011 |
| Audit | Count, hold, exceptions, decisions, and adjustment are all recorded | NFR-OBS-009 |
| Reconciliation | After resolution, NFR-INT-001 and NFR-INT-007 report no violation | NFR-INT-007 |

### 7.7 Sensitive Operation Separation

| Check | Required outcome |
|---|---|
| Comparison basis | Individual people, never roles |
| Requester approves | Refused |
| Approver executes | Refused |
| Refund requester executes | Refused |
| Person with several roles attempts two steps | Refused for whichever step comes second |
| Oversight arrangement | Only as configured by the Business Owner (FR-STA-008); every use recorded and reported |
| Emergency bypass | None exists unless the business explicitly authorizes one |
| Priority | Must Have as an engineering safeguard from Version 1.1; the business priority of BR-SEC-002 remains Should Have pending amendment BA-A01 (SRS-001 Section 30) |

### 7.8 Financial Integrity

Payment and currency policies remain deferred. Established safety requirements hold now:

| Area | Requirement |
|---|---|
| Precision | Exact decimal amounts with explicit currency; no rounding except by an approved rule (NFR-INT-013) |
| History | Payments, refunds, and rates as recorded at the time are never altered (NFR-INT-011, NFR-INT-016) |
| Duplicates | Each confirmation applied once; each refund executed once; refundable amount never exceeded (NFR-INT-014) |
| Transitions | Paid and Completed only with evidence (NFR-INT-015) |
| Traceability | Every payment and refund traceable to order, time, method, currency, and recorder (SRS-PAY-016) |
| Not decided here | Exchange rate source, rounding, instruments, settlement, refund mechanism, tax, invoicing |

### 7.9 Backup and Recovery

| Aspect | Requirement |
|---|---|
| Scope | Database, product media, business settings, environment configuration |
| Objectives | RPO TGT-22, RTO TGT-23, media TGT-27 — all proposed |
| Frequency and retention | TGT-24, TGT-25 — operational, not legal retention |
| Protection | Encrypted; restricted; apart from the primary failure (NFR-REC-005) |
| Verification | Every backup checked (NFR-REC-006); restoration tested per TGT-26 with integrity checks (NFR-REC-007) |
| Authority | Production restore only by authorized operators with recorded approval (NFR-REC-009) |
| After restore | Reconcile external events after the restore point before reopening (NFR-REC-010) |
| Not decided | Backup service, storage location, legal retention |

### 7.10 External Dependency Resilience

| Dependency | Timeout and retry | Duplicates and order | Failure isolation | Visibility | Status |
|---|---|---|---|---|---|
| Payment provider | TGT-33; retry only without second effect | Applied once; no regression of state | Order stays Placed with reservation until verified or expired; late confirmation becomes a financial exception | NFR-OBS-007 | Deferred (UBD-11) |
| Notification providers | TGT-33; retry per approved policy | One message per event | Business operation completes regardless | Failures listed for staff | Conditional (UBD-25) |
| Contact verification | TGT-33 | Challenge single use | Guest access unavailable, ordering unaffected | Security events | Conditional (UBD-25) |
| Delivery providers | TGT-33 | Outcome applied once | Staff record outcomes manually in Release 1 | NFR-OBS-007 | Release 2 (SRS-INT-006) |
| Media storage | TGT-33 | — | Product pages show text without images | Health checks | Proposed |

All external data is validated before use (NFR-REL-013) and authenticated (NFR-SEC-032).

---

## 8. Quality Attribute Scenarios

The scenarios describe required responses. None has been executed.

| ID | Scenario | Source | Stimulus | Environment | Affected capability | Expected response | Response measure | Requirements | Verification |
|---|---|---|---|---|---|---|---|---|---|
| QAS-01 | Concurrent purchase of limited stock | Customers | 50 simultaneous placements for one unit each of a SKU with 10 available (WP-C) | Normal operation, WP-2 background load | Order placement and reservation (OP-02) | Exactly as many orders as units are reserved; the rest fail cleanly | Successful units ≤ 10; zero partial orders; NFR-INT-001 holds | NFR-INT-002, NFR-INT-001, NFR-REL-001 | Concurrency test |
| QAS-02 | Repeated order submission | Customer device on a poor network | The same purchase attempt is submitted three times | Normal operation | Order placement (OP-01) | One order; later submissions return it | One order, one set of reservations, one notification | NFR-REL-002, NFR-INT-003, NFR-USA-005 | Integration test |
| QAS-03 | Unauthorized administrative access | A staff account without the permission, or a forged request | Direct request for a stock adjustment or refund approval | Normal operation | Staff operations | Refused and recorded | Zero successful unauthorized operations; security event recorded | NFR-SEC-013, NFR-SEC-014, NFR-OBS-005 | Security test |
| QAS-04 | Unauthorized guest order access | An outsider with an order reference and contact detail | Attempts to view or cancel the order without verification, and guesses verification codes | Normal operation | Guest order access (OP-10) | Nothing disclosed; attempts limited | Zero disclosures; limits of TGT-18 applied; events recorded | NFR-SEC-033, NFR-SEC-004, NFR-OBS-005 | Security test |
| QAS-05 | Inventory discrepancy | Inventory Manager's count | Count of 10 against sellable 20 with 15 reserved | Normal operation | Reconciliation (FR-INV-012) | Shortage shown; affected orders flagged; nothing changed automatically | Quantities unchanged until resolution; shortfall of 5 against reservations reported; no order chosen by the system | NFR-INT-009, NFR-INT-010 | Scenario test |
| QAS-06 | Duplicate pickup confirmation | Two staff members | Both confirm collection of the same order at the same moment | Normal operation | Pickup collection (OP-05) | One collection | One deduction; second confirmation refused; code invalid afterwards | NFR-INT-004, NFR-SEC-034 | Concurrency test |
| QAS-07 | Application failure during order placement | Infrastructure | The application stops mid-placement | Normal operation | Order placement | After restart, the order exists completely or not at all; the customer can find out which | Zero partial orders; NFR-INT-001 holds after restart | NFR-REL-001, NFR-REL-003, NFR-AVL-005 | Fault injection test |
| QAS-08 | Notification provider outage | External provider | Provider unavailable for the duration of a test window | Normal operation | Notifications (Module 13) | Orders, dispatches, and readiness complete; messages kept for retry; staff see failures | Zero business operations reversed or failed because of notification | NFR-REL-011, NFR-SCL-006, NFR-OBS-006 | Integration test with simulator |
| QAS-09 | Database restoration | Operator | Database lost; restore decided | Test environment with WP-D data | Whole platform | Restored and verified, then reopened | Within TGT-23; data loss within TGT-22; integrity checks pass | NFR-REC-002, NFR-REC-007, NFR-REC-010 | Restoration test |
| QAS-10 | Storefront on an unstable mobile network | Customer on a phone | Connection drops during checkout and returns | Throttled, intermittent network profile | Storefront and checkout | Customer can resume and learn whether the order was placed | No duplicate order; page targets TGT-08 met on reconnection | NFR-USA-008, NFR-REL-003, NFR-PER-003 | Integration and usability test |
| QAS-11 | Increased catalog search workload | Customers | Search volume at WP-2 on WP-D | Normal operation | Product search | Search remains within target; ordering unaffected | TGT-02 met; TGT-04 met concurrently | NFR-PER-001, NFR-SCL-001, NFR-REL-012 | Load test |
| QAS-12 | Unauthorized sensitive operation approval | A staff member holding requester and approver roles | Approves their own stock adjustment or refund | Normal operation | Sensitive operations (OP-09) | Refused and recorded | Zero self-approvals; event recorded | NFR-SEC-017, NFR-OBS-009 | Security test |

---

## 9. Proposed Engineering Target Register

Every value below is **proposed**, has not been validated against real infrastructure, budget, or traffic, and is not a business commitment or service-level agreement. Unresolved legal, commercial, and financial policies are not engineering targets and are listed separately below the table.

| ID | Category | Proposed target | Rationale | Assumptions | Measurement conditions | Validation | Approval authority | Approval status | Revise when | Used by |
|---|---|---|---|---|---|---|---|---|---|---|
| TGT-01 | Server response: catalog reads | Browsing, product detail, and filtering: median ≤ 200 ms, P95 ≤ 500 ms, P99 ≤ 1,000 ms | Keeps pages responsive on slow networks, where server time adds to long network time | WP-2 on WP-D; warm system | Application boundary; excludes network and rendering | Load test (NFR-TST-008) | Technical lead; Business Owner for acceptance | Proposed — not approved | Real traffic or device data differs from WP-2 | NFR-PER-001 |
| TGT-02 | Server response: search | Median ≤ 300 ms, P95 ≤ 800 ms | Search is heavier than browsing but used interactively | WP-2 on WP-D; Khmer and English terms | Application boundary | Load test | Technical lead | Proposed — not approved | Search approach chosen in architecture | NFR-PER-001 |
| TGT-03 | Server response: cart updates | P95 ≤ 500 ms | Cart changes are frequent, small operations | WP-2 | Application boundary | Load test | Technical lead | Proposed — not approved | — | NFR-PER-001 |
| TGT-04 | Server response: checkout and placement | Checkout validation P95 ≤ 800 ms; order placement with reservation median ≤ 500 ms, P95 ≤ 1,500 ms, P99 ≤ 3,000 ms; excludes payment provider time | Placement does more work and must stay correct under contention | WP-2 and WP-C | Application boundary; provider time reported separately (NFR-PER-006) | Load and concurrency tests | Technical lead; Business Owner | Proposed — not approved | Payment provider selected; contention higher than WP-C | NFR-PER-001 |
| TGT-05 | Server response: administrative search | Product and order search P95 ≤ 1,000 ms | Staff search while serving customers | WP-2 on WP-D | Application boundary | Load test | Technical lead | Proposed — not approved | Staff numbers or data volume differ | NFR-PER-001, NFR-SCL-003 |
| TGT-06 | Server response: inventory and fulfillment operations | Receiving, adjustment, transfer, dispatch, and collection P95 ≤ 1,000 ms | Counter operations compete with customers in store (BA-004 Section 23) | WP-2 | Application boundary | Load test | Technical lead | Proposed — not approved | — | NFR-PER-001 |
| TGT-07 | Reports and isolation | A one-month operational report on WP-D completes within 30 s; while reports run, order placement stays within TGT-04 | Reports must not cost sales (SRS-NFR-012) | WP-2 plus two concurrent report runs | Report request to complete result | Load test | Technical lead | Proposed — not approved | Reporting volume or periods change | NFR-PER-001, NFR-PER-005, NFR-SCL-003 |
| TGT-08 | Storefront page experience | Largest Contentful Paint ≤ 2.5 s, Interaction to Next Paint ≤ 200 ms, Cumulative Layout Shift ≤ 0.1, at the 75th percentile | Widely used thresholds for a good page experience | Mid-range Android phone profile; throttled mobile network profile; home, category, product, cart, checkout pages | Browser measurement including network and rendering | Laboratory test before launch; field measurement after | Technical lead; Business Owner | Proposed — not approved | Device research (UBD-53) shows different devices or networks | NFR-PER-003 |
| TGT-09 | Page weight | First view of a category or product page transfers ≤ 1 MB compressed, excluding images below the fold | Data cost and slow connections | Same profile as TGT-08 | Browser network measurement | Laboratory test | Technical lead | Proposed — not approved | Catalog imagery needs differ | NFR-PER-003, NFR-PER-004 |
| TGT-10 | Error rate | Server error responses ≤ 0.5% of requests under WP-2; zero integrity violations | Errors under load lose orders; integrity violations are never acceptable | WP-2 | Server responses excluding deliberate validation refusals | Load test with NFR-INT-001 checks | Technical lead | Proposed — not approved | — | NFR-PER-007 |
| TGT-11 | Workload and data profiles | WP-1, WP-2, WP-C, WP-D as defined in Section 5 | A test basis is needed before real volumes are known (UBD-34) | Hypothetical; not forecasts | Test environment | Review against first real data | Business Owner to confirm or replace | Proposed — not approved | Expected volumes are provided (UBD-34) | NFR-SCL-001, NFR-TST-008 |
| TGT-12 | Sustained throughput | Sustain WP-2 for 30 minutes while meeting TGT-01 to TGT-07 and TGT-10 | Shows stability, not a momentary peak | WP-2 on WP-D | Test environment | Load test | Technical lead | Proposed — not approved | — | NFR-TST-008 |
| TGT-13 | Availability | Internal engineering objective of 99.5% monthly for browsing, checkout, and staff order handling, excluding announced maintenance | A starting point for a single-region, small-team operation; not a business objective or SLA | One production environment; operations arrangement undecided (UBD-48) | External synthetic checks every minute | Production monitoring after launch | Business Owner, after infrastructure, budget, and operations review | Proposed — not approved | Infrastructure, budget, or support arrangements decided | NFR-AVL-001 |
| TGT-14 | Planned maintenance | Announced at least 24 hours ahead; in a window the Business Owner approves | Customers and staff need notice | — | Maintenance records | Inspection | Business Owner | Proposed — not approved | Operating hours decided (UBD-33) | NFR-AVL-003 |
| TGT-15 | Customer session | Inactivity limit 60 minutes; absolute lifetime 24 hours; cart kept separately | Balances convenience with risk on shared or lost phones | Persistent sign-in is not offered unless approved | Session tests | Automated test | Security owner; Business Owner | Proposed — not approved | Customer research or a persistent sign-in decision | NFR-SEC-010 |
| TGT-16 | Staff session | Inactivity limit 15 minutes; absolute lifetime 8 hours | Staff can move stock and money; devices may be shared | Staff shift patterns unknown | Session tests | Automated test | Security owner; Business Owner | Proposed — not approved | Shift lengths or device arrangements known (UBD-52) | NFR-SEC-008, NFR-SEC-011 |
| TGT-17 | Sign-in abuse protection | After 5 consecutive failures on an account, a delay of at least 1 minute, doubling up to 15 minutes; at most 20 failed attempts per source per 10 minutes; staff failures also raise a security event | Slows guessing without permanent lockout | — | Security tests | Automated and security test | Security owner | Proposed — not approved | Abuse patterns observed in production | NFR-SEC-005 |
| TGT-18 | Guest verification | Challenge valid 10 minutes and single use; 5 attempts per challenge; 5 challenges per order per hour; verified access lasts 30 minutes | Limits guessing and replay of the only guest protection | Channel undecided (UBD-25) | Security tests | Automated and security test | Security owner; Business Owner | Proposed — not approved | Channel selected | NFR-SEC-033 |
| TGT-19 | Account recovery | Token valid 30 minutes, single use | Short window limits interception risk | Channel undecided (UBD-25) | Security tests | Automated test | Security owner | Proposed — not approved | Channel selected | NFR-SEC-006 |
| TGT-20 | Pickup code guessing resistance | Probability of guessing a valid code for a given order within the allowed attempts ≤ 1 in 1,000,000; after 5 failed verifications the order is flagged for staff review | Protects goods without inventing a code format | Staff verify against a specific order | Analysis of code space and attempt limits | Analysis and security test | Security owner; Business Owner for the review step | Proposed — not approved | Code format decided in design | NFR-SEC-034 |
| TGT-21 | Password length | Customers at least 8 characters (15 offered as an option for the security owner, since customer accounts use passwords alone); staff at least 15 characters while staff use passwords alone; at least 64 accepted; no composition rules | Length resists guessing; staff accounts carry more authority. Version 1.1 aligns staff with current guidance for password-only accounts (NIST SP 800-63B revision 4, used as guidance) | Blocklist applied (NFR-SEC-002) | Tests | Automated test | Security owner | Proposed — not approved | — | NFR-SEC-002 |
| TGT-22 | Recovery Point Objective (database) | ≤ 1 hour of committed data at risk | Orders and payments in the last hour can usually be reconstructed from provider and staff records; less loss costs more | Backup capability of the chosen platform | Restoration test | Restoration test | Business Owner, weighing cost | Proposed — not approved | Cost review or order volume known | NFR-REC-001 |
| TGT-23 | Recovery Time Objective | Service restored within 4 hours of a decision to restore | Achievable by a small team with documented procedures | Operations arrangement undecided (UBD-48) | Restoration test, timed | Restoration test | Business Owner | Proposed — not approved | Operations arrangement decided | NFR-REC-002 |
| TGT-24 | Backup frequency | Daily full backup plus continuous or at least hourly capture of changes | Needed to meet TGT-22 | — | Backup records | Inspection, monitoring | Technical lead | Proposed — not approved | TGT-22 changes | NFR-REC-001 |
| TGT-25 | Backup retention (operational) | Daily backups kept 30 days; one monthly backup kept 12 months | Recovery from late-detected errors; not legal record retention | Legal retention undecided (UBD-29) | Backup inventory | Inspection | Business Owner | Proposed — not approved | Legal obligations or cost known | NFR-REC-011 |
| TGT-26 | Restoration testing frequency | Before launch, then quarterly, and after any major database change | Recoverability decays unless exercised | — | Restoration test records | Restoration test | Technical lead | Proposed — not approved | Results show problems or procedures change | NFR-REC-007, NFR-TST-011 |
| TGT-27 | Media recovery point | ≤ 24 hours of image changes at risk | Images can be re-uploaded; a daily point is proportionate | — | Restoration test | Restoration test | Technical lead | Proposed — not approved | Catalog change rate known | NFR-REC-003 |
| TGT-28 | Local development memory | Core profile ≤ 4 GB of container memory; full profile with optional components ≤ 8 GB | Leaves memory for tools on a 16 GB development computer | Apple Silicon, 16 GB unified memory | Container memory measurement | Analysis | Technical lead | Proposed — not approved | Development hardware changes | NFR-DEP-002, NFR-RES-001 |
| TGT-29 | Image upload size | Each upload ≤ 10 MB | Allows phone photographs while limiting abuse and storage | — | Upload tests | Automated test | Technical lead; catalog administrator | Proposed — not approved | Image sources known | NFR-SEC-021, NFR-RES-004 |
| TGT-30 | Vulnerability remediation | Critical findings fixed or mitigated within 7 days; high within 30 days | Common industry practice for exposed web systems | — | Vulnerability records | Inspection | Security owner | Proposed — not approved | Exposure or resources change | NFR-SEC-025, NFR-TST-007, NFR-TST-011 |
| TGT-31 | Critical alert latency | Alert raised within 5 minutes of detection | Allows action before many customers are affected | Monitoring arrangement undecided (UBD-48) | Injected failures | Demonstration | Technical lead | Proposed — not approved | — | NFR-OBS-006 |
| TGT-32 | Deployment recovery | Failed deployment rolled back or forward-fixed within 30 minutes | Limits outage from a bad release | — | Deployment exercise | Demonstration | Technical lead | Proposed — not approved | — | NFR-DEP-007 |
| TGT-33 | External call timeout | Synchronous external calls time out within 10 s; a customer waiting on a provider is told the status within 30 s | Prevents stalls when providers are slow | Provider limits unknown (UBD-11, UBD-25) | Simulator tests | Integration test | Technical lead | Proposed — not approved | Provider selected and its limits known | NFR-REL-007 |

### 9.1 Target Review (Version 1.1)

Each target was reviewed for what it needs before it can be relied on. "Yes" means the target needs that step; an architecture input may be used as a design assumption now and revised later. No target has been measured, validated, or approved, and the hypothetical workloads are not customer traffic.

| Target | Initial architecture design input | Infrastructure validation | Business workload information | Security approval | Business approval | Other dependency |
|---|---|---|---|---|---|---|
| TGT-01 | Yes | Yes | Yes | — | Yes | — |
| TGT-02 | Yes | Yes | Yes | — | — | — |
| TGT-03 | Yes | Yes | Yes | — | — | — |
| TGT-04 | Yes | Yes | Yes | — | Yes | Payment provider time excluded until UBD-11 |
| TGT-05 | Yes | Yes | Yes | — | — | — |
| TGT-06 | Yes | Yes | Yes | — | — | — |
| TGT-07 | Yes | Yes | Yes | — | — | — |
| TGT-08 | Yes | Yes | — | — | Yes | Device and network data (UBD-53) |
| TGT-09 | Yes | — | — | — | — | Device and network data (UBD-53) |
| TGT-10 | Yes | Yes | Yes | — | — | — |
| TGT-11 | — | — | Yes | — | Yes | Hypothetical until UBD-34 is answered |
| TGT-12 | Yes | Yes | Yes | — | — | — |
| TGT-13 | Yes | Yes | Yes | — | Yes | Operations arrangement (UBD-48) and budget (UBD-35) |
| TGT-14 | — | — | — | — | Yes | Operating hours (UBD-33) |
| TGT-15 | Yes | — | — | Yes | Yes | — |
| TGT-16 | Yes | — | — | Yes | Yes | Staff shift patterns (UBD-52) |
| TGT-17 | Yes | — | — | Yes | — | — |
| TGT-18 | Yes | — | — | Yes | Yes | Channel (UBD-25) |
| TGT-19 | Yes | — | — | Yes | — | Channel (UBD-25) |
| TGT-20 | Yes | — | — | Yes | Yes | Code format chosen in technical design |
| TGT-21 | Yes | — | — | Yes | — | Revised in Version 1.1 |
| TGT-22 | Yes | Yes | — | — | Yes | Cost (UBD-35) |
| TGT-23 | Yes | Yes | — | — | Yes | Operations arrangement (UBD-48) |
| TGT-24 | Yes | Yes | — | — | — | — |
| TGT-25 | — | Yes | — | — | Yes | Kept apart from legal retention (UBD-29) |
| TGT-26 | — | — | — | — | — | Technical lead |
| TGT-27 | Yes | Yes | — | — | — | — |
| TGT-28 | Yes | — | — | — | — | Development constraint only |
| TGT-29 | Yes | — | — | — | — | Catalog administrator consulted |
| TGT-30 | — | — | — | Yes | — | Operations arrangement (UBD-48) |
| TGT-31 | Yes | Yes | — | — | — | Operations arrangement (UBD-48) |
| TGT-32 | Yes | Yes | — | — | — | — |
| TGT-33 | Yes | Yes | — | — | — | Provider limits (UBD-11, UBD-25) |

Totals: initial architecture design input 28; infrastructure validation 19; business workload information 11; security approval 8; business approval 13. Targets needing no approval beyond the technical lead: TGT-02, TGT-03, TGT-05, TGT-06, TGT-07, TGT-09, TGT-10, TGT-12, TGT-24, TGT-26, TGT-27, TGT-28, TGT-29, TGT-31, TGT-32, TGT-33.

**Not engineering targets.** These remain business or legal decisions: legal record retention (UBD-29), currency rounding and presentation (UBD-09, UBD-54), exchange rate source and frequency (UBD-07, UBD-08), payment provider performance (UBD-11), delivery pricing (UBD-14), expected volumes (UBD-34), operations and support arrangement (UBD-48), and any service-level agreement.

---

## 10. Traceability

### 10.1 Non-Functional SRS Coverage

| SRS requirement | Business requirements | Non-functional requirements | Verification methods | Disposition |
|---|---|---|---|---|
| SRS-NFR-001 Credential protection | BR-CUS-001, BR-SEC-003 | NFR-SEC-001, NFR-SEC-002, NFR-SEC-003 | AT, IN, ST | Covered |
| SRS-NFR-002 Session security | BR-SEC-003, BR-SEC-010 | NFR-SEC-006, NFR-SEC-007, NFR-SEC-009, NFR-SEC-010, NFR-SEC-011, NFR-SEC-012, NFR-SEC-020 | AT, DM, ST | Covered |
| SRS-NFR-003 Input validation | BR-SEC-003, BR-SAL-005 | NFR-SEC-018, NFR-SEC-019, NFR-SEC-021, NFR-SEC-024, NFR-REL-013, NFR-TST-007 | IN, IT, ST | Covered |
| SRS-NFR-004 Server-side authority | BR-SAL-005, BR-SEC-001 | NFR-SEC-013, NFR-SEC-014, NFR-SEC-032, NFR-TST-005, NFR-TST-007, NFR-RES-002 | AT, IN, ST | Covered |
| SRS-NFR-005 Protection at rest | BR-SEC-003, BR-SEC-004 | NFR-SEC-028, NFR-SEC-029, NFR-SEC-030, NFR-REC-005 | DM, IN | Covered |
| SRS-NFR-006 Secure communication | BR-SEC-003, BR-SEC-004 | NFR-SEC-022, NFR-SEC-027, NFR-SEC-032 | IN, ST | Covered |
| SRS-NFR-007 Administrative access protection | BR-SEC-001, BR-SEC-005 | NFR-SEC-008, NFR-SEC-026, NFR-SEC-031 | IN, ST | Covered |
| SRS-NFR-008 Abuse prevention | BR-SEC-010, BR-CUS-008 | NFR-SEC-004, NFR-SEC-005, NFR-SEC-023, NFR-SEC-033, NFR-SEC-034 | AT, PT, ST | Covered |
| SRS-NFR-009 Security event visibility | BR-SEC-006 | NFR-SEC-005, NFR-SEC-031, NFR-OBS-005 | AT, IN, ST | Covered |
| SRS-NFR-010 Payment instrument data | BR-SEC-004 | NFR-SEC-035 | IN | Partially covered. Inspection possible only once a provider is integrated. |
| SRS-NFR-011 Performance-sensitive operations | BR-SAL-001, BR-ADM-004 | NFR-PER-001, NFR-PER-002, NFR-PER-003, NFR-PER-006, NFR-PER-007, NFR-OBS-004, NFR-TST-008 | AN, MON, PT | Conditional. Proposed targets in Section 9 await approval. |
| SRS-NFR-012 Reporting isolation | BR-RPT-001, BR-SAL-001 | NFR-PER-005, NFR-REL-012 | IT, PT | Covered |
| SRS-NFR-013 Atomic order placement | BR-ORD-001, BR-INV-004 | NFR-PER-007, NFR-REL-001, NFR-INT-002, NFR-TST-006 | CT, IT, PT | Covered |
| SRS-NFR-014 Safe repetition | BR-SAL-011, BR-PAY-007 | NFR-REL-002, NFR-REL-008, NFR-REL-009, NFR-TST-006, NFR-USA-005 | AT, CT, IT | Covered |
| SRS-NFR-015 Recovery from interruption | BR-SAL-001 | NFR-AVL-005, NFR-REL-003, NFR-USA-008 | CT, IT, UT | Covered |
| SRS-NFR-016 Durable committed records | BR-ORD-006 | NFR-AVL-003, NFR-AVL-005, NFR-REL-004, NFR-MNT-005, NFR-MNT-006, NFR-DEP-005 | CT, DM, IN, IT | Covered |
| SRS-NFR-017 Availability objectives | BR-SAL-001, BR-ADM-006 | NFR-AVL-001, NFR-AVL-002, NFR-AVL-003, NFR-OBS-003, NFR-DEP-006 | DM, IN, IT, MON | Conditional. Proposed targets in Section 9 await approval. |
| SRS-NFR-018 Growth | BR-SAL-001 | NFR-SCL-001, NFR-SCL-002, NFR-SCL-003, NFR-SCL-004, NFR-OBS-004, NFR-RES-003, NFR-RES-005, NFR-RES-006 | CT, IN, MON, PT | Conditional. Proposed targets in Section 9 await approval. |
| SRS-NFR-019 Location as an explicit attribute | BR-INV-001 | NFR-SCL-005 | IN | Covered |
| SRS-NFR-020 Configurable business values | BR-ADM-009, BR-CUS-009, BR-FUL-015, BR-CAT-002 | NFR-REC-004, NFR-CFG-001, NFR-CFG-002, NFR-CFG-003, NFR-CFG-004 | AT, DM, IN, RT | Covered |
| SRS-NFR-021 Separable responsibilities | — | NFR-MNT-001, NFR-MNT-003 | AN, IN | Covered |
| SRS-NFR-022 Rule traceability in implementation | — | NFR-SEC-025, NFR-MNT-002, NFR-MNT-004, NFR-MNT-008, NFR-TST-002, NFR-DEP-001, NFR-DEP-004 | AN, IN | Covered |
| SRS-NFR-023 Testability | — | NFR-SEC-030, NFR-TST-001, NFR-TST-002, NFR-TST-003, NFR-TST-004, NFR-TST-009, NFR-TST-010, NFR-TST-011, NFR-DEP-002, NFR-DEP-003, NFR-RES-001 | AN, AT, DM, IN | Covered |
| SRS-NFR-024 Staff and operations documentation | BR-MIG-008, BR-MIG-010 | NFR-REC-008, NFR-MNT-007, NFR-DEP-008 | IN, RT | Covered |
| SRS-NFR-025 Mobile-first storefront | BR-CUS-016 | NFR-PER-003, NFR-PER-004, NFR-USA-001, NFR-USA-008, NFR-USA-010, NFR-ACC-012, NFR-CMP-001, NFR-CMP-002, NFR-CMP-003, NFR-CMP-004 | AT, AXT, IN, IT, PT, UT | Covered |
| SRS-NFR-026 Understandable feedback | BR-SAL-001, BR-LOC-004 | NFR-SEC-024, NFR-USA-003, NFR-USA-005, NFR-USA-006, NFR-USA-010, NFR-CMP-005 | AT, IN, ST, UT | Covered |
| SRS-NFR-027 Input preserved on error | BR-SAL-001 | NFR-USA-004, NFR-USA-009 | AT | Covered |
| SRS-NFR-028 Backup | BR-ORD-006, BR-INV-006 | NFR-REC-001, NFR-REC-003, NFR-REC-005, NFR-REC-006, NFR-REC-011 | IN, MON, RT | Conditional. Proposed targets in Section 9 await approval. |
| SRS-NFR-029 Restoration and its verification | BR-ORD-006 | NFR-REC-002, NFR-REC-004, NFR-REC-007, NFR-REC-010, NFR-TST-011 | IN, RT | Conditional. Proposed targets in Section 9 await approval. |
| SRS-NFR-030 Recovery procedures | BR-MIG-010 | NFR-REC-008, NFR-REC-009, NFR-DEP-007 | DM, IN, RT | Covered |
| SRS-NFR-038 Operational logging | BR-ORD-010, BR-SEC-006 | NFR-OBS-001, NFR-OBS-002 | DM, IN | Covered |
| SRS-NFR-039 Critical failure alerts | BR-NOT-008 | NFR-SCL-006, NFR-OBS-006, NFR-OBS-007 | DM, MON, PT | Covered |
| SRS-NFR-040 Privacy-aware logging | BR-SEC-003 | NFR-SEC-003, NFR-SEC-024, NFR-PRV-004 | AT, IN, ST | Covered |
| SRS-NFR-031 Accessibility target | BR-CUS-015 | NFR-ACC-001, NFR-ACC-010, NFR-ACC-011, NFR-ACC-012, NFR-ACC-013 | AXT | Covered |
| SRS-NFR-032 Keyboard operation | BR-CUS-015 | NFR-ACC-002, NFR-CMP-003 | AT, AXT | Covered |
| SRS-NFR-033 Assistive technology support | BR-CUS-015 | NFR-ACC-003, NFR-ACC-011 | AXT | Covered |
| SRS-NFR-034 Labels and validation messages | BR-CUS-015 | NFR-ACC-004 | AXT | Covered |
| SRS-NFR-035 Text alternatives | BR-CUS-015, BR-CAT-008 | NFR-ACC-005 | AXT | Covered |
| SRS-NFR-036 Contrast | BR-CUS-015 | NFR-ACC-006 | AXT | Covered |
| SRS-NFR-037 Language of content | BR-CUS-015, BR-LOC-006 | NFR-ACC-007 | AXT | Covered |
| SRS-NFR-041 Status not by colour alone | BR-CUS-015 | NFR-ACC-008 | AXT | Covered |
| SRS-NFR-042 Accessible language switch | BR-CUS-015, BR-LOC-003 | NFR-ACC-009 | AXT | Covered |

Summary: 36 covered, 1 partially covered, 5 conditional, 0 deferred, 0 requires clarification, of 42. No requirement is outside scope.

### 10.2 Other SRS Requirements Served

103 functional-domain SRS requirements are cited where a quality condition applies to them: SRS-ADM-010, SRS-CAT-008, SRS-CUR-010, SRS-CUR-011, SRS-CUS-002, SRS-CUS-005, SRS-CUS-008, SRS-CUS-010, SRS-CUS-011, SRS-CUS-014, SRS-CUS-021, SRS-DAT-001 to SRS-DAT-007, SRS-FUL-007, SRS-FUL-008, SRS-FUL-015, SRS-FUL-021 to SRS-FUL-024, SRS-INT-005, SRS-INT-007, SRS-INV-002 to SRS-INV-005, SRS-INV-009 to SRS-INV-011, SRS-INV-014, SRS-INV-015, SRS-INV-017, SRS-INV-018, SRS-INV-021 to SRS-INV-023, SRS-INV-025, SRS-INV-029, SRS-INV-030, SRS-INV-033, SRS-LOC-001 to SRS-LOC-006, SRS-LOC-008 to SRS-LOC-010, SRS-LOC-013, SRS-MIG-011, SRS-NOT-009, SRS-NOT-011 to SRS-NOT-014, SRS-ORD-003 to SRS-ORD-006, SRS-ORD-008, SRS-ORD-010, SRS-ORD-012, SRS-ORD-022, SRS-PAY-002, SRS-PAY-003, SRS-PAY-005 to SRS-PAY-008, SRS-PAY-011, SRS-PAY-016 to SRS-PAY-018, SRS-RET-006, SRS-RET-012 to SRS-RET-014, SRS-RPT-011, SRS-SAL-006, SRS-SAL-020, SRS-SAL-022, SRS-SEC-003, SRS-SEC-006 to SRS-SEC-012, SRS-SEC-014 to SRS-SEC-017, SRS-SEC-019 to SRS-SEC-022. Three are quality requirements placed in functional SRS domains and left outside FR-001: SRS-ADM-010 (NFR-USA-002), SRS-INT-007 (NFR-CMP-004), and SRS-DAT-004 (NFR-INT-012). 30 FR-001 requirements are cited.

### 10.3 Business Requirement to Verification

| Business requirement | SRS requirements | Non-functional requirements | Verification methods |
|---|---|---|---|
| BR-ADM-004 Order Administration | SRS-NFR-011 | NFR-PER-001 to NFR-PER-003, NFR-PER-006, NFR-PER-007, NFR-OBS-004, NFR-TST-008 | AN, MON, PT |
| BR-ADM-006 Fulfillment Administration | SRS-NFR-017 | NFR-AVL-001 to NFR-AVL-003, NFR-OBS-003, NFR-DEP-006 | DM, IN, IT, MON |
| BR-ADM-009 Business Settings | SRS-NFR-020 | NFR-REC-004, NFR-CFG-001 to NFR-CFG-004 | AT, DM, IN, RT |
| BR-CAT-002 Multiple Product Categories | SRS-NFR-020 | NFR-REC-004, NFR-CFG-001 to NFR-CFG-004 | AT, DM, IN, RT |
| BR-CAT-008 Bilingual Product Information | SRS-NFR-035 | NFR-ACC-005 | AXT |
| BR-CUS-001 Registered Customer Accounts | SRS-NFR-001 | NFR-SEC-001 to NFR-SEC-003 | AT, IN, ST |
| BR-CUS-008 Secure Guest Order Lookup | SRS-NFR-008 | NFR-SEC-004, NFR-SEC-005, NFR-SEC-023, NFR-SEC-033, NFR-SEC-034 | AT, PT, ST |
| BR-CUS-009 Customer Support | SRS-NFR-020 | NFR-REC-004, NFR-CFG-001 to NFR-CFG-004 | AT, DM, IN, RT |
| BR-CUS-015 Accessibility Target | SRS-NFR-031 to SRS-NFR-037, SRS-NFR-041, SRS-NFR-042 | NFR-ACC-001 to NFR-ACC-013, NFR-CMP-003 | AT, AXT |
| BR-CUS-016 Mobile-First Responsive Storefront | SRS-NFR-025 | NFR-PER-003, NFR-PER-004, NFR-USA-001, NFR-USA-008, NFR-USA-010, NFR-ACC-012, NFR-CMP-001 to NFR-CMP-004 | AT, AXT, IN, IT, PT, UT |
| BR-FUL-015 Fulfillment Estimates | SRS-NFR-020 | NFR-REC-004, NFR-CFG-001 to NFR-CFG-004 | AT, DM, IN, RT |
| BR-INV-001 Single Inventory Location | SRS-NFR-019 | NFR-SCL-005 | IN |
| BR-INV-004 Inventory Reservations | SRS-NFR-013 | NFR-PER-007, NFR-REL-001, NFR-INT-002, NFR-TST-006 | CT, IT, PT |
| BR-INV-006 Stock Movement History | SRS-NFR-028 | NFR-REC-001, NFR-REC-003, NFR-REC-005, NFR-REC-006, NFR-REC-011 | IN, MON, RT |
| BR-LOC-003 Language Selection | SRS-NFR-042 | NFR-ACC-009 | AXT |
| BR-LOC-004 Bilingual Customer-Facing Content | SRS-NFR-026 | NFR-SEC-024, NFR-USA-003, NFR-USA-005, NFR-USA-006, NFR-USA-010, NFR-CMP-005 | AT, IN, ST, UT |
| BR-LOC-006 Khmer Text Rendering | SRS-NFR-037 | NFR-ACC-007 | AXT |
| BR-MIG-008 Staff Onboarding | SRS-NFR-024 | NFR-REC-008, NFR-MNT-007, NFR-DEP-008 | IN, RT |
| BR-MIG-010 Post-Launch Operational Support | SRS-NFR-024, SRS-NFR-030 | NFR-REC-008, NFR-REC-009, NFR-MNT-007, NFR-DEP-007, NFR-DEP-008 | DM, IN, RT |
| BR-NOT-008 Operational Exception Notifications | SRS-NFR-039 | NFR-SCL-006, NFR-OBS-006, NFR-OBS-007 | DM, MON, PT |
| BR-ORD-001 Order Creation | SRS-NFR-013 | NFR-PER-007, NFR-REL-001, NFR-INT-002, NFR-TST-006 | CT, IT, PT |
| BR-ORD-006 Order History | SRS-NFR-016, SRS-NFR-028, SRS-NFR-029 | NFR-AVL-003, NFR-AVL-005, NFR-REL-004, NFR-REC-001 to NFR-REC-007, NFR-REC-010, NFR-REC-011, NFR-MNT-005, NFR-MNT-006, NFR-TST-011, NFR-DEP-005 | CT, DM, IN, IT, MON, RT |
| BR-ORD-010 Order Exception Handling | SRS-NFR-038 | NFR-OBS-001, NFR-OBS-002 | DM, IN |
| BR-PAY-007 Duplicate Payment Prevention | SRS-NFR-014 | NFR-REL-002, NFR-REL-008, NFR-REL-009, NFR-TST-006, NFR-USA-005 | AT, CT, IT |
| BR-RPT-001 Sales Reporting | SRS-NFR-012 | NFR-PER-005, NFR-REL-012 | IT, PT |
| BR-SAL-001 Online Product Purchasing | SRS-NFR-011, SRS-NFR-012, SRS-NFR-015, SRS-NFR-017, SRS-NFR-018, SRS-NFR-026, SRS-NFR-027 | NFR-SEC-024, NFR-PER-001 to NFR-PER-003, NFR-PER-005 to NFR-PER-007, NFR-SCL-001 to NFR-SCL-004, NFR-AVL-001 to NFR-AVL-003, NFR-AVL-005, NFR-REL-003, NFR-REL-012, NFR-OBS-003, NFR-OBS-004, NFR-TST-008, NFR-USA-003 to NFR-USA-006, NFR-USA-008 to NFR-USA-010, NFR-CMP-005, NFR-DEP-006, NFR-RES-003, NFR-RES-005, NFR-RES-006 | AN, AT, CT, DM, IN, IT, MON, PT, ST, UT |
| BR-SAL-005 Accurate Pricing | SRS-NFR-003, SRS-NFR-004 | NFR-SEC-013, NFR-SEC-014, NFR-SEC-018, NFR-SEC-019, NFR-SEC-021, NFR-SEC-024, NFR-SEC-032, NFR-REL-013, NFR-TST-005, NFR-TST-007, NFR-RES-002 | AT, IN, IT, ST |
| BR-SAL-011 Protection Against Duplicate Orders | SRS-NFR-014 | NFR-REL-002, NFR-REL-008, NFR-REL-009, NFR-TST-006, NFR-USA-005 | AT, CT, IT |
| BR-SEC-001 Role-Based Staff Access | SRS-NFR-004, SRS-NFR-007 | NFR-SEC-008, NFR-SEC-013, NFR-SEC-014, NFR-SEC-026, NFR-SEC-031, NFR-SEC-032, NFR-TST-005, NFR-TST-007, NFR-RES-002 | AT, IN, ST |
| BR-SEC-003 Protection of Sensitive Customer Information | SRS-NFR-001 to SRS-NFR-003, SRS-NFR-005, SRS-NFR-006, SRS-NFR-040 | NFR-SEC-001 to NFR-SEC-003, NFR-SEC-006, NFR-SEC-007, NFR-SEC-009 to NFR-SEC-012, NFR-SEC-018 to NFR-SEC-022, NFR-SEC-024, NFR-SEC-027 to NFR-SEC-030, NFR-SEC-032, NFR-PRV-004, NFR-REL-013, NFR-REC-005, NFR-TST-007 | AT, DM, IN, IT, ST |
| BR-SEC-004 Protection of Financial Information | SRS-NFR-005, SRS-NFR-006, SRS-NFR-010 | NFR-SEC-022, NFR-SEC-027 to NFR-SEC-030, NFR-SEC-032, NFR-SEC-035, NFR-REC-005 | DM, IN, ST |
| BR-SEC-005 Authorization for Sensitive Operations | SRS-NFR-007 | NFR-SEC-008, NFR-SEC-026, NFR-SEC-031 | IN, ST |
| BR-SEC-006 Administrative Audit Logs | SRS-NFR-009, SRS-NFR-038 | NFR-SEC-005, NFR-SEC-031, NFR-OBS-001, NFR-OBS-002, NFR-OBS-005 | AT, DM, IN, ST |
| BR-SEC-010 Secure Access to Customer Order Information | SRS-NFR-002, SRS-NFR-008 | NFR-SEC-004 to NFR-SEC-007, NFR-SEC-009 to NFR-SEC-012, NFR-SEC-020, NFR-SEC-023, NFR-SEC-033, NFR-SEC-034 | AT, DM, PT, ST |

34 business requirements are sources of non-functional SRS requirements; each reaches at least one non-functional requirement and a verification method. Business rules are inherited through the SRS requirements; 145 distinct rules apply. 40 of 43 acceptance criteria are referenced.

---

## 11. Implementation Readiness

Method: a domain is **Conditional** when at least one third of its requirements are Conditional or Deferred, or when its targets need business approval before design can settle; otherwise it is ready for design, or ready for implementation once its technical design is done. Conditional items in a ready domain are listed in its row.

| Domain | Readiness | Requirements (conditional, deferred) | Architecture decisions | Database decisions | Infrastructure decisions | Business approval | Testing | Commercial launch |
|---|---|---|---|---|---|---|---|---|
| SEC Security | **Ready for implementation after technical design** | 35 (2, 0) | Authentication and session design; authorization model; second factor choice | Credential and session storage | Encryption, secret store, access control | TGT-15 to TGT-21; second factor (NFR-SEC-008) | Security test suite; penetration test | Blocks launch until tested |
| PRV Privacy | **Conditional** | 9 (3, 0) | Masking and access recording | Retention and reduction design | None | UBD-29 legal obligations; closed-account policy | Privacy tests | Blocks launch until UBD-29 settled |
| PER Performance | **Conditional** | 7 (4, 1) | Search approach; caching | Indexing for WP-D | Test environment sizing | TGT-01 to TGT-12; UBD-34 | Load tests | Targets must be approved or replaced |
| SCL Scalability | **Conditional** | 6 (4, 0) | Statelessness; pagination | Growth-capable design | None in Release 1 | UBD-34 when known | Tests on WP-D | None beyond performance |
| AVL Availability | **Conditional** | 5 (3, 0) | Degradation design | None | Hosting and monitoring; operations arrangement | TGT-13; UBD-48 | Fault injection | Operations arrangement needed |
| REL Reliability | **Ready for implementation after technical design** | 13 (3, 0) | Idempotency and transaction approach; external call handling | Atomicity support | None | None beyond payment decisions | Fault injection and concurrency tests | Blocks launch until tested |
| INT Data Integrity and Concurrency | **Ready for implementation after technical design** | 16 (1, 0) | Concurrency control for reservations | Constraints and invariant checks | None | Sales hold (NFR-INT-010) | Concurrency and invariant tests | Blocks launch until tested |
| REC Backup and Recovery | **Conditional** | 11 (9, 0) | Backup and restore design | Point-in-time recovery capability | Backup storage and location | TGT-22 to TGT-27; UBD-48 | Restoration tests | Restoration must be proven before launch |
| OBS Observability and Auditability | **Conditional** | 11 (4, 0) | Logging, metrics, audit store | Audit record design | Monitoring and alerting service | UBD-48 for who receives alerts | Demonstration with injected failures | Monitoring needed at launch |
| MNT Maintainability | **Ready for design** | 8 (0, 0) | Module boundaries; migration tool | Migration discipline | Repository and build service | None | Inspection | None |
| TST Testability and Quality Assurance | **Ready for design** | 11 (2, 0) | Simulators for providers | Test data | Test environment | Release gate ownership | All | Release gate applies to launch |
| USA Usability and Responsive Design | **Ready for design** | 10 (0, 0) | None | None | None | UBD-52, UBD-53 | Usability evaluation | Evaluation before launch |
| ACC Accessibility | **Ready for design** | 13 (0, 0) | Component approach | None | None | Formal approval of SEL-36 | Automated and manual accessibility tests | Assessment before launch; no conformance claim |
| LOC Localization | **Conditional** | 9 (1, 0) | Text resources; fonts | Bilingual storage | None | UBD-09, UBD-54 for currency presentation | Khmer review on devices | Khmer review before launch |
| CMP Compatibility | **Conditional** | 5 (0, 0) | None | None | None | Browser policy; UBD-52 | Device and browser tests | Policy must be approved |
| DEP Deployability and Environment Management | **Ready for implementation after technical design** | 8 (1, 0) | Build and deployment design | Migration process | Hosting choice (proposed AWS) | Release authority | Deployment tests | Repeatable deployment needed for launch |
| CFG Configuration | **Ready for design** | 4 (1, 0) | Configuration model | Settings storage | Secret store | Undecided policy values | Configuration tests | Undecided values block dependent features |
| RES Resource Efficiency | **Conditional** | 6 (3, 0) | Optional component profiles | Connection limits | None for production | None | Measurement | None |

Summary: 4 ready for implementation after technical design; 9 conditional; 5 ready for design. No domain is blocked as a whole; the blocked items are the payment-dependent requirements (NFR-PER-006 Deferred; payment parts of NFR-SEC-032, NFR-SEC-035, NFR-REL-009, NFR-REL-010, NFR-REC-010).

**Before feature implementation begins:** the foundational requirements listed in Section 4 need technical design, and the security, concurrency, and migration approaches must be decided in architecture work. **Before commercial launch:** all proposed targets approved or replaced, restoration and security testing performed, accessibility and Khmer review completed, UBD-29 and UBD-48 settled, and the Business Owner's launch approval (SEL-41).

---

## 12. Review Findings

### 12.1 Findings Carried from Tasks 07 and 08

Each is preserved for Task 12 (Requirements Consolidation). No source document was changed.

| No. | Finding | Sources | Quality or security impact | Recommended correction | Business approval | Document to correct |
|---|---|---|---|---|---|---|
| 1 | Sensitive operation approval priority | BR-SEC-002 (Should Have), SRS-SEC-007 and SRS-SEC-008 (Should Have); BR-SEC-005 (Must Have); FR-STA-007 | Mandatory Release 1 refunds, adjustments, opening stock, and access changes rely on a control that is only Should Have; descoping it would remove separation | Raise BR-SEC-002, SRS-SEC-007, SRS-SEC-008, and FR-STA-007 to Must Have; NFR-SEC-017 is marked accordingly | Yes, Business Owner | BA-002, SRS-001, FR-001 |
| 2 | Separation-of-duties exceptions | SRS-SEC-009, FR-STA-008, BA-003 Section 16.4 | An undefined oversight arrangement could become an informal bypass | Define what the arrangement allows, who reviews uses, and how often; confirm that no emergency bypass exists | Yes, Business Owner | BA-003, SRS-001 |
| 3 | Staff session timeout | SRS-SEC-015, FR-STA-001 | Without a period, sessions on shared staff devices stay open | Adopt TGT-16 through NFR-SEC-011, or set different values | Yes, security owner and Business Owner | SRS-001 (reference NFR-SEC-011) |
| 4 | Inventory discrepancy handling | SRS-INV-005, SRS-INV-017, FR-INV-011, FR-INV-012 | Physical shortage against reservations can leave accepted orders unfulfillable | Reword SRS-INV-017 as in FR-INV-011; decide on the sales hold of NFR-INT-010 | Yes, Business Owner for the sales hold | SRS-001, FR-001 |
| 5 | Closed-account email reuse | SRS-CUS-002, SRS-CUS-014, FR-ACC-001, FR-ACC-013 | Reuse could expose order history or send messages to a new holder of the address | Decide the account lifecycle policy; NFR-PRV-006 keeps the address reserved until then | Yes, Business Owner (with UBD-29) | BA-002, SRS-001, FR-001 |
| 6 | Requirement clarity and testability | SRS-NFR-011, SRS-NFR-017, SRS-NFR-018, SRS-NFR-028, SRS-NFR-029 | Conditional requirements without values cannot be tested | Adopt or replace the proposed targets in Section 9 | Yes, Business Owner and technical lead | SRS-001 |
| 7 | Business acceptance criteria traceability | BAC-34, BAC-42 (not reached by FR-001) | Two criteria had no requirement able to demonstrate them | BAC-34 is served by NFR-MNT-007 and NFR-REC-008; BAC-42 by NFR-USA-001, NFR-USA-002, and NFR-CMP-002 | No | None; carried to Task 10–11 |
| 8 | Uncollected pickup reservation visibility | SRS-FUL-027, SRS-INV-031, SRS-ADM-011, FR-PUP-009, FR-ADM-003 | Stock held by uncollected orders reduces available stock without limit | Keep manual review; consider a configurable waiting level that alerts staff, with no automatic action | Yes, Business Owner, for the alert level | FR-001 |

### 12.2 New Findings

| No. | Type | Finding | Treatment |
|---|---|---|---|
| 1 | Conflict | FR-ACC-001 refuses registration with an address already held and says so, which reveals that an account exists, contrary to NFR-SEC-004. | Options for decision: a neutral response with a message sent to the address holder, or accepting the disclosure. FR-ACC-001 needs correction either way. |
| 2 | Classification | SRS-ADM-010 (responsive dashboard), SRS-INT-007 (no special hardware), and SRS-DAT-004 (related records) sit in functional SRS domains but are quality requirements or constraints; FR-001 left them outside its scope. | Covered here by NFR-USA-002, NFR-CMP-004, and NFR-INT-012. Reclassify in Task 12. |
| 3 | Open priority proposals | SRS-001 Section 24.5 recommends Should Have for SRS-NFR-012 and SRS-NFR-027, which both still carry Must Have from their sources. | Priorities are kept as derived; the proposals remain open. |
| 4 | Compound requirement | SRS-NFR-024 combines staff guidance with operations documentation, and SRS-NFR-002 combines session protection, sign-out, and inactivity. | Split here: SRS-NFR-024 into NFR-MNT-007 (staff guidance, decisions) and NFR-REC-008 (recovery procedures); SRS-NFR-002 into NFR-SEC-009 to NFR-SEC-012. |
| 5 | Missing values | SRS-NFR-011, SRS-NFR-017, SRS-NFR-018, SRS-NFR-028, and SRS-NFR-029 depend on targets the business has not set. | Proposed engineering targets in Section 9; all require approval. |

### 12.3 Consolidation Status (Version 1.1)

| Item | Status in Version 1.1 |
|---|---|
| 12.1 finding 1 | NFR-SEC-017 Must Have as an engineering safeguard; business priority awaits amendment BA-A01 |
| 12.1 findings 2, 4, 5, 8 | Recorded in SRS-001 Section 30 with the decisions they need; finding 4 resolved with FR-INV-024 and the reworded NFR-INT-010 |
| 12.1 finding 3 | Staff session period proposed (TGT-16); approval pending |
| 12.1 findings 6, 7 | Target review in Section 9.1; BAC-34 and BAC-42 have acceptance criteria in AC-001 |
| 12.2 item 1 | Resolved: FR-ACC-001 neutral response; NFR-SEC-004 reworded for practical enumeration resistance |
| 12.2 items 2 to 5 | No change beyond SRS-001 classification notes; SRS-NFR-012 and SRS-NFR-027 priority recommendations remain open |
| Credential confidentiality | NFR-SEC-003 reworded to permit intended delivery to the authorized recipient while forbidding accidental disclosure |
| Password length | TGT-21 revised: staff at least 15 while passwords are the only factor; still proposed |
| Correction to the Version 1.0 completion report | The report gave 155 Must Have and 30 Should Have; the Version 1.0 document itself gave 156 and 29. Version 1.1 gives 157 and 28 |

---

## 13. Validation Performed

| Check | Result |
|---|---|
| Baseline | `HEAD` and `origin/main` are `351e478` |
| Sources | Seven documents read; reported counts recounted (Section 1.1) |
| Identifiers | 187 unique; each domain numbered from 001 without gaps |
| Statement form | All 187 are one normative "shall" statement |
| References | BR 92 cited, 0 undefined; RULE 0 cited, 0 undefined; UBD 33 cited, 0 undefined; SEL 10 cited, 0 undefined; STK 1 cited, 0 undefined; SM 7 cited, 0 undefined; BAC 40 cited, 0 undefined; SOD 0 cited, 0 undefined; SRS 149 cited, 0 undefined; FR 40 cited, 0 undefined; NFR 187 cited, 0 undefined; OP 5 cited, 0 undefined; PG 8 cited, 0 undefined; CI 9 cited, 0 undefined; TGT 33 cited, 0 undefined; WP 4 cited, 0 undefined; QAS 12 cited, 0 undefined |
| Maturity rule | No requirement is more mature than its SRS sources; every requirement with a numeric target is Proposed, Conditional, or Deferred |
| Numeric values | 30 lines contain a number with a unit; every one is tied to a target (TGT) or workload profile (WP) |
| Non-functional SRS coverage | 42 of 42 have a disposition other than requiring clarification |
| Targets | 33 entries, each with rationale, assumptions, measurement, validation, authority, and revision condition; all Proposed |
| Provider and vendor names | No payment, messaging, or monitoring vendor named |
| Structure | 14 sections; 43 tables with consistent columns; links resolve; no Mermaid diagrams |

**Semantic review.** Checked by reading: independent approval preserved with no bypass; staff session period proposed; inventory equation, reservation at placement, single deduction at dispatch or collection, no automatic restoration, inspection before restoration; discrepancy handling that chooses no customer; backup restoration required as evidence; legal and privacy items Conditional; WCAG 2.2 AA a target only; Khmer and English preserved; technology proposed only; payment and currency deferred. This review was by the author alone.

**Limitations.** No requirement or target has been tested, measured, or validated against infrastructure. Automated checks cover identifiers, references, derived fields, structure, and the placement of numbers, not meaning. No stakeholder has reviewed this document.

**Version 1.1.** The checks above describe Version 1.0. Version 1.1 changes were checked by the Task 10 cross-document validation reported in AC-001 Section 11.

---

## 14. Approval and Revision History

### 14.1 Approval

| Role | Name | Decision | Date |
|---|---|---|---|
| Business Owner (STK-01) | Pending | Pending | Pending |
| Requirements and technical review | Pending | Pending | Pending |

### 14.2 Revision History

| Version | Date | Author | Summary |
|---|---|---|---|
| 1.0 | 2026-12-06 | Software Requirements Engineering | Initial version: 187 non-functional requirements in 18 domains, 33 proposed engineering targets, 12 quality attribute scenarios; covers all 42 non-functional SRS requirements. No requirement or target is approved. |
| 1.1 | 2026-12-06 | Software Requirements Engineering | Task 10 consolidation: NFR-SEC-003 and NFR-SEC-004 reworded; NFR-SEC-017 Must Have as an engineering safeguard; NFR-INT-010 restated as the quality condition of FR-INV-024; TGT-21 revised; Section 9.1 target review and Section 12.3 added. Still 187 requirements and 33 proposed targets. Nothing approved or measured. |
