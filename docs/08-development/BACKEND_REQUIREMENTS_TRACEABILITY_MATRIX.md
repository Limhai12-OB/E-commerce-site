# Backend Requirements Traceability Matrix

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-RTM |
| Title | Backend Requirements Traceability Matrix (Task 20A — backend acceptance; updated in AWS-01) |
| Version | 1.2 |
| Status | Draft — Pending Project Owner Review |
| Date | 2026-12-08 |
| Scope | Backend only (`backend/`): modules access, aftersales, approval, audit, cart, catalog, configuration, fulfillment, identity, inventory, notification, ordering, payment, reporting, setup, shared, support |
| Sources | FUNCTIONAL_REQUIREMENTS.md (220 FR), NON_FUNCTIONAL_REQUIREMENTS.md (187 NFR), MILESTONE_01_ACCEPTANCE_REPORT.md, TASK_15A to TASK_19A backend implementation reports, PROJECT_STATUS.md, DEVELOPMENT_PLAN.md, API_SPECIFICATION.md; backend source, tests and migrations in the working tree of 2026-12-08 (version 1.1: including the uncommitted Task 20A changes); owner decisions of 2026-12-08 recorded in Task 20A |
| Approval | Not approved. No status in this document is a business acceptance. |

## 1. Purpose and Method

**Purpose.** One table that shows, for every functional requirement and every backend-applicable non-functional requirement, where the backend implements it, which automated test covers it, and what still stands in the way. This is the input to the backend acceptance decision.

**Method.**

1. All 220 FR and 187 NFR identifiers were extracted from the requirement documents.
2. Each was checked against the code, not only the reports. Checks used: controller mappings, service classes, migrations (`db/migration`), and test classes and method names under `backend/src/test/java`. Test methods named here exist in the source. Version 1.0 did not re-run them. Version 1.1 adds the Task 20A results: final regression `./mvnw -B -ntp verify` with 397 tests (117 unit, 280 integration), 0 failures; HTTP acceptance 124/124; load test, restore rehearsal and container checks (TESTING_STRATEGY Section 9G). Version 1.2 adds the AWS-01 results: `./mvnw -B -ntp verify` with 422 tests (119 unit, 303 integration), 0 failures, and the owner decisions of AWS-01 (AWS_01_BACKEND_DEPLOYMENT_PREPARATION_REPORT.md).
3. Report claims were compared with the code. Where they differ, the code decides. Section 4 and the summary list the differences.

**Status rules.**

| Status | Meaning |
|---|---|
| Implemented and verified | Backend behaviour exists, and at least one automated test located in the source asserts it |
| Implemented but not fully verified | Behaviour exists, but tests cover only part of it, or the evidence is a smoke test, a code review, or a design property |
| Partially implemented | A material part of the requirement is missing, and that part is neither blocked nor deferred |
| Blocked by business policy | Cannot be completed until a recorded open business decision (UBD, BA-A) is made. Interim safe behaviour may exist |
| Explicitly deferred | The project owner has recorded a deferral: online payment, refunds, CI/CD (DEVELOPMENT_PLAN §2.1), product reviews and support threads (Task 18A), and on 2026-12-08 in Task 20A account closure (FR-ACC-013), staff customer administration (FR-ADM-004) and in-app notifications (FR-NOT-007). A requirement whose only missing part is one of the Task 20A deferrals is counted here, and the Evidence column names the implemented part. Rows of version 1.0 with a deferred payment or refund part (NFR-REL-008, NFR-INT-014, NFR-INT-015) keep "Partially implemented" |
| Not implemented | Absent, with no owner deferral and no blocking decision |
| Not applicable | Not a backend responsibility (frontend-only) |

**Split requirements.** When a requirement has a frontend part (screens, rendering), the status covers only the backend part. "Frontend" in the Dependency column means the remaining part waits for the frontend steps 4 and 5 of DEVELOPMENT_PLAN §2.1.

**Abbreviations.** Test class names are given without their package. `…IT` classes are PostgreSQL integration tests and `…Test` classes are unit tests. "§" refers to a section of the named report. M1 to M6 are milestones.

## 2. Status Summary

### 2.1 Functional Requirements

| Area | Total | Impl. and verified | Impl., not fully verified | Partially impl. | Blocked | Deferred | Not impl. | N/A |
|---|---|---|---|---|---|---|---|---|
| 01 Accounts (ACC) | 13 | 6 | 1 | 0 | 4 | 2 | 0 | 0 |
| 02 Staff (STA) | 12 | 9 | 0 | 0 | 1 | 2 | 0 | 0 |
| 03 Catalog (CAT) | 13 | 11 | 0 | 0 | 0 | 1 | 1 | 0 |
| 04 Inventory (INV) | 24 | 22 | 0 | 0 | 0 | 2 | 0 | 0 |
| 05 Receiving (SUP) | 6 | 5 | 0 | 0 | 0 | 0 | 1 | 0 |
| 06 Storefront (STO) | 7 | 6 | 0 | 1 | 0 | 0 | 0 | 0 |
| 07 Cart and checkout (CHK) | 20 | 18 | 0 | 0 | 2 | 0 | 0 | 0 |
| 08 Orders (ORD) | 12 | 12 | 0 | 0 | 0 | 0 | 0 | 0 |
| 09 Delivery (DLV) | 14 | 10 | 0 | 1 | 2 | 0 | 1 | 0 |
| 10 Pickup (PUP) | 12 | 12 | 0 | 0 | 0 | 0 | 0 | 0 |
| 11 Cancellation and returns (RET) | 12 | 10 | 0 | 1 | 1 | 0 | 0 | 0 |
| 12 Support (SPT) | 3 | 3 | 0 | 0 | 0 | 0 | 0 | 0 |
| 13 Notifications (NOT) | 13 | 10 | 0 | 1 | 0 | 2 | 0 | 0 |
| 14 Administration and reporting (ADM) | 11 | 5 | 3 | 1 | 1 | 1 | 0 | 0 |
| 15 Localization (LOC) | 10 | 7 | 1 | 0 | 1 | 0 | 0 | 1 |
| 16 Data migration (MIG) | 9 | 1 | 0 | 0 | 1 | 7 | 0 | 0 |
| 17 Payment and currency (PAY) | 29 | 2 | 0 | 6 | 9 | 12 | 0 | 0 |
| **FR total** | **220** | **149** | **5** | **11** | **22** | **29** | **3** | **1** |

### 2.2 Non-Functional Requirements

| Area | Total | Impl. and verified | Impl., not fully verified | Partially impl. | Blocked | Deferred | Not impl. | N/A |
|---|---|---|---|---|---|---|---|---|
| SEC Security | 35 | 22 | 4 | 5 | 1 | 1 | 1 | 1 |
| PRV Privacy | 9 | 1 | 2 | 0 | 3 | 3 | 0 | 0 |
| PER Performance | 7 | 0 | 3 | 1 | 0 | 1 | 1 | 1 |
| SCL Scalability | 6 | 2 | 4 | 0 | 0 | 0 | 0 | 0 |
| AVL Availability | 5 | 0 | 2 | 1 | 0 | 0 | 2 | 0 |
| REL Reliability | 13 | 6 | 2 | 3 | 0 | 2 | 0 | 0 |
| INT Integrity | 16 | 14 | 0 | 2 | 0 | 0 | 0 | 0 |
| REC Backup and recovery | 11 | 0 | 0 | 4 | 1 | 1 | 5 | 0 |
| OBS Observability | 11 | 4 | 3 | 3 | 0 | 0 | 1 | 0 |
| MNT Maintainability | 8 | 4 | 3 | 1 | 0 | 0 | 0 | 0 |
| TST Testing | 11 | 3 | 0 | 7 | 0 | 0 | 1 | 0 |
| USA Usability | 10 | 3 | 0 | 0 | 0 | 0 | 0 | 7 |
| ACC Accessibility | 13 | 0 | 0 | 0 | 0 | 0 | 0 | 13 |
| LOC Localization | 9 | 3 | 2 | 2 | 0 | 0 | 0 | 2 |
| CMP Compatibility | 5 | 0 | 0 | 0 | 0 | 0 | 0 | 5 |
| DEP Deployability | 8 | 0 | 2 | 2 | 0 | 1 | 3 | 0 |
| CFG Configuration | 4 | 4 | 0 | 0 | 0 | 0 | 0 | 0 |
| RES Resource efficiency | 6 | 0 | 3 | 1 | 0 | 0 | 2 | 0 |
| **NFR total** | **187** | **66** | **30** | **32** | **5** | **9** | **16** | **29** |

### 2.3 Combined

| Status | FR | NFR | Total |
|---|---|---|---|
| Implemented and verified | 149 | 66 | 215 |
| Implemented but not fully verified | 5 | 30 | 35 |
| Partially implemented | 11 | 32 | 43 |
| Blocked by business policy | 22 | 5 | 27 |
| Explicitly deferred | 29 | 9 | 38 |
| Not implemented | 3 | 16 | 19 |
| Not applicable | 1 | 29 | 30 |
| **Total** | **220** | **187** | **407** |

## 3. Matrix

Column key: **Module** is the owning backend module. **Implementation** lists the main classes. **API** gives endpoint IDs from API_SPECIFICATION.md; "added" marks an endpoint outside the catalogue. **Tables** are database tables. **Tests** are test classes and methods. **Evidence** is the verification basis. **Dependency** is the remaining business decision or work.

### 3.1 Module 01 — Authentication and Customer Accounts (FR-ACC)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-ACC-001 | Customer registration | identity | CustomerAccountService, CustomerAuthController | EP-AUT-01 | customer_account | CustomerIdentityIT.registrationCreatesAnAccountWithAnArgon2idHashAndNoSession, duplicateRegistrationAnswersExactlyLikeANewOneAndCreatesNothing, concurrentRegistrationsOfOneAddressCreateOneAccount | Implemented and verified | Tests; M1 §3.1 | UBD-25 (notice channel), UBD-29 |
| FR-ACC-002 | Contact verification at registration | identity | — (account usable without verification, as the requirement states until a policy exists) | EP-AUT-06 not built | verification_challenge (unused for this) | — | Blocked by business policy | API_SPEC §7A.3 | UBD-25 |
| FR-ACC-003 | Sign-in and sign-out | identity, shared/security | CustomerAuthController, SessionRegistry | EP-AUT-02, EP-AUT-03, EP-AUT-07 | customer_account, spring_session | CustomerIdentityIT.signInStartsANewServerSessionAndRotatesTheCsrfToken, signOutDeletesTheServerSessionSoTheOldCookieNoLongerWorks | Implemented and verified | Tests | — |
| FR-ACC-004 | Account recovery | identity, notification | CustomerAccountService, Challenges | EP-AUT-04, EP-AUT-05 | verification_challenge, notification | CustomerRecoveryIT (8 tests), CustomerIdentityIT.recoveryIsUnavailableWithoutADeliveryChannel | Implemented and verified | Tests; answers 503 without a channel | UBD-25; production email provider (F-19A-06) |
| FR-ACC-005 | Profile maintenance | identity | CustomerAccountService | EP-ACC-01 to EP-ACC-03; EP-CUS-03 not built | customer_account | CustomerIdentityIT.profileUpdateIsVersionedValidatedAndAudited | Explicitly deferred (owner decision 2026-12-08, Task 20A) | Self-service part implemented and verified. Staff corrections on the customer's behalf (EP-CUS-03, FR-ADM-004) deferred by the owner on 2026-12-08 | Owner scheduling of FR-ADM-004 |
| FR-ACC-006 | Saved addresses | identity | CustomerAddressService, CustomerAddressController | EP-ACC-04 to EP-ACC-07 | customer_address | CustomerAddressIT.customersManageTheirOwnAddresses, addressesAreValidatedAndPrivate; CheckoutIT.aCustomerCanOrderToASavedAddress | Implemented and verified | Tests | UBD-13 (area values) |
| FR-ACC-007 | Registered customer order access | ordering | CheckoutController, OrderReader | EP-ORD-01, EP-ORD-02 | customer_order | CheckoutIT.customersSeeOnlyTheirOwnOrders | Implemented and verified | Tests | — |
| FR-ACC-008 | Guest purchasing | cart, ordering | CartService, CheckoutService | EP-CRT-01 to EP-CRT-04, EP-CHK-01 to EP-CHK-03 | cart, customer_order | CheckoutIT.aGuestPlacesADeliveryOrderAtomically, aGuestCartLivesInAnHttpOnlyCookieAndShowsAvailability | Implemented and verified | Tests. Guest pickup refused pending UBD-25 (owner interim decision) | UBD-25 (guest pickup) |
| FR-ACC-009 | Secure guest order access | identity, ordering | — | EP-GST-01 to EP-GST-06 not built | — | — | Blocked by business policy | 17A §14 item 7.4; F-16A-06 | UBD-25 |
| FR-ACC-010 | Guest requests | aftersales | — | EP-GST-04, EP-GST-05 not built | — | — | Blocked by business policy | 18A §13 | UBD-25 |
| FR-ACC-011 | Contact verification mechanism | identity | Challenges (recovery links only) | EP-AUT-06, EP-GST not built | verification_challenge | — | Blocked by business policy | Shared mechanism for guests not built | UBD-25 |
| FR-ACC-012 | Guest orders stay separate | ordering, cart | CartService (merges carts only; orders never attached) | — | customer_order | No dedicated test | Implemented but not fully verified | Code review: no code links guest orders to accounts | UBD-58 decided carts only |
| FR-ACC-013 | Account closure | identity | — (status CLOSED exists in schema; no closure function) | EP-ACC-08, EP-CUS-04 not built | customer_account (status, closed_at) | CustomerIdentityIT.disabledAndClosedAccountsCannotSignIn (status set directly) | Explicitly deferred (owner decision 2026-12-08, Task 20A) | No endpoint or service; the CLOSED status exists in the schema but nothing sets it. Deferred by the project owner on 2026-12-08 (Task 20A); previously silently omitted (Section 4) | Owner scheduling; then UBD-29, BA-A03 (email reuse) |

### 3.2 Module 02 — Staff Management and Authorization (FR-STA)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-STA-001 | Individual staff accounts | access, identity | StaffManagementService, StaffAuthenticationService, BootstrapCommand | EP-STF-01 to EP-STF-03, EP-AUT-08 to EP-AUT-13 | staff_account | StaffIdentityIT (14), BootstrapCommandIT, SessionSecurityIT.staffSessionsEndAfterTheirShorterIdlePeriod | Implemented and verified | Tests; M1 §3.1 | UBD-52 |
| FR-STA-002 | Staff account lifecycle | access | StaffManagementService, StaffController | EP-STF-04, EP-STF-05; added reactivation, session-revocations, credential-setups | staff_account | StaffAdministrationIT.deactivationEndsSessionsAndBlocksSignIn, creatingStaffIsIdempotentAndGrantsNoRole; ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval (Task 20A) | Implemented and verified | Tests. Task 20A (SR-01, owner decision 2026-12-08): for accounts holding sensitive permissions, email change, reactivation and setup-link issue are approval requests (202) | UBD-43 |
| FR-STA-003 | Access approval | approval, access | ApprovalService, AccessGrantExecutor | EP-STF-06, EP-APR-01 to EP-APR-05 | approval_request, approval_policy | ApprovalIT.aGrantTakesEffectOnlyAfterAnIndependentApprovalAndExecution; ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval, nobodyApprovesTheWideningOfARoleTheyHold (Task 20A) | Implemented and verified | Tests; HTTP acceptance (Task 20A, role management) | UBD-43 (appointee) |
| FR-STA-004 | Roles and multiple roles | access | RoleService | EP-ROL-01 to EP-ROL-04 | role, role_permission, staff_role_assignment | StaffAdministrationIT.permissionsAreTheUnionOfAllRoles; StaffAdministrationIT.permissionsAwaitingABusinessDecisionAreShownAsNotAssignable (Task 20A) | Implemented and verified | Tests. Task 20A (owner decision 2026-12-08): RETURN_DECIDE, SALES_HOLD_MANAGE and PAYMENT_RECORD are assignable through the approved role workflow; TRANSFER_APPROVE retired as reserved | UBD-27 |
| FR-STA-005 | Configurable roles and sensitive operations | access, approval | RoleService; approval policies only through migrations | EP-ROL-02, EP-ROL-03, EP-ROL-05; EP-ROL-06 not built | role, approval_policy | ApprovalIT.wideningARoleIsAnApprovalRequestWhileNarrowingAppliesAtOnce | Explicitly deferred (owner decision 2026-12-08, AWS-01) | Roles and the permission groups they grant are configurable with approval (EP-ROL-02/03/05). Which operations are sensitive stays a fixed, reviewed list in code and migrations (approval policies, second-factor enforcement unchanged); EP-ROL-06 deferred by the owner | — |
| FR-STA-006 | Permission enforcement | access, shared/security | AccessGuards, SecurityConfiguration | All admin endpoints | permission | StaffAdministrationIT.operationsWithoutThePermissionAreRefused; per-module `…NeedTheirPermissions` tests | Implemented and verified | Tests | — |
| FR-STA-007 | Sensitive operation approval and separation | approval, inventory | ApprovalService, StockAdjustmentExecutor, StaffMfaResetExecutor | EP-APR-03, EP-APR-04, EP-ADJ-02 | approval_request, stock_adjustment | ApprovalIT (15); InventoryIT.anAdjustmentChangesStockOnlyAfterIndependentApproval, nobodyApprovesTheirOwnAdjustmentAndRejectionChangesNothing; ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold (Task 20A) | Implemented and verified | Tests; HTTP acceptance inventory approval (STOCK_ADJUSTMENT, Task 20A). Refunds (a listed operation) are deferred | UBD-44, UBD-45 (design default) |
| FR-STA-008 | Business Owner oversight arrangement | access, audit | — | EP-ROL-07, EP-ROL-08, EP-AUD-03 not built | — | — | Blocked by business policy | M1 §3.1 | BA-A02 |
| FR-STA-009 | Restricted personal and financial information | access, ordering, reporting, notification | Permission checks; masked notification log; REPORT_SALES gating | EP-ORD-05, EP-NOT-01, EP-RPT-04 | — | CheckoutIT.orderManagementNeedsOrderPermissions; NotificationAdminIT.supportSeesAMaskedLogAndResendsAFailedMessageOnce; ReportingIT.permissionsFollowTheOwnerDecisions | Explicitly deferred (owner decision 2026-12-08, Task 20A) | Existing data is gated (tests). Customer record views (CUSTOMER_VIEW, EP-CUS) belong to FR-ADM-004, deferred by the owner on 2026-12-08 | Owner scheduling of FR-ADM-004 |
| FR-STA-010 | Administrative audit record | audit | JdbcAuditLog, AuditLog | — | audit_record | AuditIT (5) | Implemented and verified | Tests | — |
| FR-STA-011 | Reasons for sensitive actions | access, inventory, aftersales, catalog | Reason fields in services | Various | audit_record | ApprovalIT.aRejectionNeedsAReasonAndCannotBeExecuted; CatalogAdminIT.codeCorrectionNeedsAReasonAndKeepsTheOldCodeInTheAuditLog; AftersalesRulesTest.decisionsAreApproveOrRejectAndTextIsTrimmedAndBounded | Implemented and verified | Tests for every existing listed action | — |
| FR-STA-012 | Audit records limit exposure | audit | Redaction | — | audit_record | RedactionTest (3), AuditIT.secretLookingValuesAreRedacted | Implemented and verified | Tests | UBD-29 |

### 3.3 Module 03 — Product Catalog (FR-CAT)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-CAT-001 | Single product record | catalog | ProductService, ProductStore | EP-PRD-04 to EP-PRD-07 | product, product_translation | CatalogAdminIT | Implemented and verified | Tests | — |
| FR-CAT-002 | Category maintenance | catalog | CategoryService | EP-CAT-02 to EP-CAT-05 | category, category_translation, product_category | CatalogAdminIT.categoriesFormATreeWithoutCycles, categoryValidationAndUniqueness, aCategoryInUseCannotBeDeletedOrRetiredFromUnderAPublishedProduct | Implemented and verified | Tests | UBD-31 (category content) |
| FR-CAT-003 | Product creation and modification | catalog | ProductService | EP-PRD-05, EP-PRD-07 | product, product_translation | CatalogAdminIT | Implemented and verified | Tests | — |
| FR-CAT-004 | Variants and unique SKUs | catalog | ProductService.replaceOptions, SkuService, SkuCodes | EP-SKU-01, EP-SKU-02 | product_option, product_option_value, sku, sku_option_value | CatalogAdminIT.variantsTakeExactlyOneValuePerOptionAndAreUnique, skuCodesAreGloballyUniqueIncludingArchivedProducts; CatalogRulesTest.skuCodesFollowTheApprovedFormat | Implemented and verified | Tests; UBD-06 decided | — |
| FR-CAT-005 | Controlled SKU correction | catalog | SkuService.correctCode | EP-SKU-05 | sku, audit_record | CatalogAdminIT.codeCorrectionNeedsAReasonAndKeepsTheOldCodeInTheAuditLog | Implemented and verified | Tests | — |
| FR-CAT-006 | Product lifecycle and publication | catalog | ProductService, PublicationRules | EP-PRD-08 to EP-PRD-10 | product | CatalogAdminIT.lifecycleFollowsSm01AndArchivedIsFinal, publicationRequiresTheApprovedConditions | Implemented and verified | Tests; UBD-41 decided | — |
| FR-CAT-007 | Minimum information before publication | catalog | PublicationRules | EP-PRD-08 | product | CatalogRulesTest.publicationNeedsContentInBothLanguagesAndASellableSku; CatalogAdminIT.aPublishedProductKeepsMeetingTheConditions | Implemented and verified | Tests | — |
| FR-CAT-008 | Product images | catalog | MediaService, ImageInspector, FileSystemMediaStorage (development), S3MediaStorage (production, AWS-01) | EP-MED-01 to EP-MED-04 | product_media | MediaIT (7), ImageInspectorTest (4), FileSystemMediaStorageTest, S3MediaIT (10, S3-compatible emulator) | Implemented and verified | Tests. AWS-01: S3 adapter built and verified against S3Mock; Amazon S3 itself is verified in AWS-05 | — |
| FR-CAT-009 | Archival instead of deletion | catalog, inventory | ProductService, SkuArchivalCheck | EP-PRD-10 | product | CatalogAdminIT.lifecycleFollowsSm01AndArchivedIsFinal; InventoryIT.archivedProductsCannotReceiveStock | Implemented and verified | Tests | — |
| FR-CAT-010 | SKU purchasability | catalog | SkuService | EP-SKU-03 | sku | CatalogAdminIT; CatalogCheckoutConcurrencyIT.placementWaitsForAnUncommittedSkuDeactivationAndThenRefusesTheSku | Implemented and verified | Tests | — |
| FR-CAT-011 | USD prices and price changes | catalog | SkuService, Money | EP-SKU-04; added GET price-changes | sku_price_change | CatalogAdminIT.pricesAreDecimalUsdWithHistoryAndNeedPriceChange; MoneyTest | Implemented and verified | Tests | UBD-10 (currency) |
| FR-CAT-012 | Verified-purchase reviews | — | — | — | — | — | Explicitly deferred | Owner decision, Task 18A §13 | UBD-38, UBD-62 |
| FR-CAT-013 | Wishlist | — | — | — | — | — | Not implemented | Release 2 in FR-001; no owner decision | UBD-38 |

### 3.4 Module 04 — Inventory Management (FR-INV)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-INV-001 | Single inventory location | inventory | InventoryLocations | EP-INV-05; added GET inventory-locations | inventory_location | InventoryIT.thereIsExactlyOneActiveLocation | Implemented and verified | Tests | UBD-32 |
| FR-INV-002 | Online allocation quantities | inventory | StockLedger, AllocationTransferService | EP-INV-01, EP-INV-07 | inventory_balance | InventoryIT.transfersMoveOnlyAvailableStock | Implemented and verified | Tests | UBD-20, UBD-47 |
| FR-INV-003 | Stock movement history | inventory | StockLedger | EP-INV-03 | inventory_movement | InventoryIT.theMovementLedgerIsAppendOnly, movementHistoryPagesWithACursor | Implemented and verified | Tests | — |
| FR-INV-004 | Quantities agree with movements | inventory | StockLedger, InventoryJobs (ledger check) | EP-INV-04 | inventory_movement, inventory_balance | InventoryIT; ledger check in CheckoutIT and CatalogCheckoutConcurrencyIT | Implemented and verified | Tests | — |
| FR-INV-005 | Stock visibility | inventory | InventoryQueryService | EP-INV-01 to EP-INV-03 | inventory_balance, inventory_reservation | InventoryIT; CheckoutIT.reservationsEndOnceByReleaseOrConsumption | Implemented and verified | Tests | UBD-45 |
| FR-INV-006 | Low-stock visibility | inventory | InventoryQueryService, LowStockMonitor | EP-INV-01; EP-RPT-02 LOW_STOCK | inventory_low_stock_signal | LowStockMonitorIT.aFallBelowTheLevelIsRecordedOnceAndClosedOnRecovery | Implemented and verified | Tests | — |
| FR-INV-007 | Allocation transfer | inventory | AllocationTransferService | EP-INV-06, EP-INV-07 | allocation_transfer | InventoryIT.transfersMoveOnlyAvailableStock, concurrentTransfersCannotOversell | Implemented and verified | Tests; UBD-61 decided | — |
| FR-INV-008 | Allocation transfer authority | inventory | AllocationTransferService (TRANSFER_REQUEST/RECORD) | EP-INV-07 | approval_policy (ALLOCATION_TRANSFER: no approval) | InventoryIT.inventoryNeedsInventoryPermissions | Implemented and verified | Tests; owner decided no approval | — |
| FR-INV-009 | Stock adjustment request | inventory | StockAdjustmentService | EP-ADJ-01 to EP-ADJ-03 | stock_adjustment | InventoryIT.anAdjustmentChangesStockOnlyAfterIndependentApproval | Implemented and verified | Tests | UBD-45 |
| FR-INV-010 | Stock adjustment approval and execution | inventory, approval | StockAdjustmentExecutor, ApprovalService | EP-APR-03, EP-APR-04 | stock_adjustment, approval_request | InventoryIT.nobodyApprovesTheirOwnAdjustmentAndRejectionChangesNothing | Implemented and verified | Tests | UBD-45 (design default applied) |
| FR-INV-011 | Adjustments that break reservations | inventory | StockLedger refuses (409 BLOCKED_BY_RESERVATIONS, affectedOrders); StockAdjustmentExecutor publishes AdjustmentBlockedByReservations after rollback; ordering InventoryExceptionRecorder records one INVENTORY order exception per affected order (V202612081510) | EP-APR-04; EP-ORD-08 (stockAdjustmentId) | inventory_balance, order_exception | InventoryExceptionIT (7): one and several orders, repeated execution, apply after resolution, concurrent checkout, concurrent handover, authorization; InventoryIT.reservedStockCannotBeAdjustedAwayAndTheRequestStaysApproved; DatabaseUpgradeIT.aTask20ADatabaseUpgradesInPlace | Implemented and verified | AWS-01. Nothing cancelled or released, no ordering between customers (AC-INV-008: every order holding a reservation); the still-approved adjustment applies once resolved | — |
| FR-INV-012 | Physical count and discrepancy | inventory | StockControlService | EP-REC-01 to EP-REC-04 | stock_count | InventoryIT.countsRecordDiscrepanciesWithoutChangingStock | Implemented and verified | Tests | UBD-45, UBD-61 |
| FR-INV-013 | Damaged stock | inventory | GoodsReceiptService, StockAdjustmentService (bucket DAMAGED), ReturnedStockService | EP-RCV-05, EP-ADJ-02, EP-RET-07 | inventory_balance (damaged), inventory_movement | InventoryIT.confirmingAReceiptAddsStockExactlyOnce; AftersalesIT.aCancelledFailedDeliveryIsRecoveredInPartsAndRestoredOnlyByInspection | Implemented and verified | Tests; not listed in 15A §2 | — |
| FR-INV-014 | Returned goods held for inspection | inventory, aftersales | ReturnedStockService, ReturnedGoodsService | EP-RET-04 to EP-RET-07 | returned_goods_item, inventory_balance | AftersalesIT.aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund, twoInspectionsOfTheSameItemRestoreOnce | Implemented and verified | Tests | UBD-20 |
| FR-INV-015 | Reservation at order placement | inventory, ordering | ReservationService, OrderService | EP-CHK-03 | inventory_reservation | CheckoutIT.anOrderIsReservedInFullOrNotAtAll | Implemented and verified | Tests | — |
| FR-INV-016 | Competing reservations | inventory | ReservationService (global lock order) | EP-CHK-03 | inventory_balance | CheckoutIT.theLastUnitIsSoldOnceUnderConcurrentPlacement, crossingOrdersLockInOneOrderAndNeitherOversells | Implemented and verified | Tests | — |
| FR-INV-017 | Reservation ends once | inventory | ReservationService; database trigger | — | inventory_reservation | CheckoutIT.reservationsEndOnceByReleaseOrConsumption | Implemented and verified | Tests | — |
| FR-INV-018 | Release on cancellation | aftersales, inventory | CancellationService, InventoryReservations.release | EP-CAN-02, EP-CAN-03 | inventory_reservation | AftersalesIT.aCustomerRequestChangesNothingUntilStaffApproveAndThenReleasesTheReservationOnce, twoApprovalsOfTheSameRequestReleaseOnce | Implemented and verified | Tests | — |
| FR-INV-019 | Release on unpaid expiry | — | — (cash orders never expire) | — | — | — | Explicitly deferred | Applies only to online payment (19A §12.4) | Online payment (owner); UBD-11, UBD-15 |
| FR-INV-020 | Offline-payment reservations | inventory | ReservationService (no expiry job) | EP-CHK-03 | inventory_reservation | FulfillmentIT.anUncollectedOrderWaitsWithoutDeadlineAndCanStillBeCollected (clock +365 days) | Implemented and verified | Test (pay-at-pickup). 16A §2 cites only the code | — |
| FR-INV-021 | Deduction at handover | fulfillment, inventory | FulfillmentService, PickupService, ReservationService.consume | EP-DLV-02, EP-PUP-03 | inventory_reservation, inventory_movement | FulfillmentIT.twoStaffDispatchingTheSameOrderDeductOnce, twoCollectionsOfTheSameOrderDeductOnce | Implemented and verified | Tests | — |
| FR-INV-022 | Uncollected pickup reservations | fulfillment | PickupService | EP-PUP-04, EP-PUP-05 | pickup_follow_up | FulfillmentIT.anUncollectedOrderWaitsWithoutDeadlineAndCanStillBeCollected; AftersalesIT.anUncollectedPickupIsCancelledAfterReviewAndItsOpenRequestIsApprovedByIt | Implemented and verified | Tests | — |
| FR-INV-023 | Late payment does not oversell | — | — | — | — | — | Explicitly deferred | Online payment only | Online payment (owner); UBD-15, UBD-57 |
| FR-INV-024 | Sales hold during discrepancy | inventory | StockControlService | EP-REC-05, EP-REC-06 | sales_hold | InventoryIT.aSalesHoldStopsSellingUntilLifted | Implemented and verified | Tests; BA-A05 decided | — |

### 3.5 Module 05 — Supplier and Goods Receiving (FR-SUP)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-SUP-001 | Goods receipt without purchase orders | inventory | GoodsReceiptService | EP-RCV-01 to EP-RCV-05 | goods_receipt, goods_receipt_line | InventoryIT.confirmingAReceiptAddsStockExactlyOnce | Implemented and verified | Tests | — |
| FR-SUP-002 | Verified receipt quantities | inventory | GoodsReceiptService | EP-RCV-04, EP-RCV-05 | goods_receipt_line | Same | Implemented and verified | Tests | — |
| FR-SUP-003 | Goods receipt record and history | inventory | GoodsReceiptService | EP-RCV-01, EP-RCV-03 | goods_receipt, goods_receipt_number | Same | Implemented and verified | Tests | — |
| FR-SUP-004 | Receiving discrepancies | inventory | GoodsReceiptService (stated, counted, difference) | EP-RCV-02 | goods_receipt_line | Same (asserts `difference` -2) | Implemented and verified | Tests | — |
| FR-SUP-005 | Receipt takes effect once | inventory | GoodsReceiptService, idempotency | EP-RCV-05 | inventory_movement | Same | Implemented and verified | Tests | — |
| FR-SUP-006 | Supplier records | — | — | — | — | — | Not implemented | Release 2 in FR-001; no owner decision | — |

### 3.6 Module 06 — Customer Storefront (FR-STO)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-STO-001 | Category browsing | catalog | PublicCatalogService | EP-CAT-01 | category | PublicCatalogIT.categoriesShowOnlyVisibleActiveBranches | Implemented and verified | Tests | Frontend; UBD-31 |
| FR-STO-002 | Product search | catalog | PublicCatalogService | EP-PRD-01 | product_translation (search indexes) | PublicCatalogIT.searchFiltersAndSortingWork | Implemented and verified | Tests. Khmer search has no word segmentation (F-15A-06) | Frontend |
| FR-STO-003 | Filtering and sorting | catalog | PublicCatalogService | EP-PRD-01 | product | PublicCatalogIT.searchFiltersAndSortingWork | Implemented and verified | Tests | Frontend |
| FR-STO-004 | Product details and variant selection | catalog | PublicCatalogService | EP-PRD-02 | product, sku | PublicCatalogIT.onlyPublishedProductsAreVisible, productPagesCarryNoStaffOnlyData | Implemented and verified | Tests | Frontend |
| FR-STO-005 | Availability indicators | inventory | InventoryQueryService (StockIndicator) | EP-PRD-03 | inventory_balance | InventoryIT.stockMakesTheProductAvailableWithoutRevealingQuantities | Implemented and verified | Tests | Frontend |
| FR-STO-006 | Order tracking | ordering, fulfillment | OrderReader | EP-ORD-02 | customer_order, order_lifecycle_event | CheckoutIT.customersSeeOnlyTheirOwnOrders; FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted | Partially implemented | Registered customers verified. Guest tracking blocked (EP-GST) | UBD-25 |
| FR-STO-007 | Published customer policies | configuration | SettingsService (`customer.policy_links`) | EP-CFG-08 | business_setting | SettingValidatorTest.policyLinksMustBeHttpsAndUseKnownKeys; ConfigurationIT.thePublicViewShowsUnsetValuesAsMissing | Implemented and verified | Tests. Policy content not supplied | UBD-14, UBD-20, UBD-29 (content) |

### 3.7 Module 07 — Shopping Cart and Checkout (FR-CHK)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-CHK-001 | Add to cart | cart | CartService, CartController | EP-CRT-02 | cart, cart_item | CheckoutIT.aGuestCartLivesInAnHttpOnlyCookieAndShowsAvailability; CartRulesTest | Implemented and verified | Tests | — |
| FR-CHK-002 | Update and remove cart lines | cart | CartService | EP-CRT-03, EP-CRT-04; added DELETE cart | cart_item | Same; CheckoutIT.cartInputIsValidated | Implemented and verified | Tests | — |
| FR-CHK-003 | Cart reflects current conditions | cart | CartService (recheck on view) | EP-CRT-01 | cart_item | CheckoutIT.aChangedPriceIsNeverChargedWithoutReconfirmation | Implemented and verified | Tests | — |
| FR-CHK-004 | Cart persistence and recovery | cart | CartService, CartJobs | EP-CRT-01 | cart | CheckoutIT.aForgedOrUnknownCartCookieGetsAFreshCart, cartsUnchangedForThirtyDaysArePurged | Implemented and verified | Tests; UBD-58 decided | — |
| FR-CHK-005 | Cart retention and sign-in merge | cart | CartService | EP-CRT-01 | cart, cart_item | CheckoutIT.aGuestCartIsMergedIntoTheAccountCartAtSignIn, cartsUnchangedForThirtyDaysArePurged | Implemented and verified | Tests | — |
| FR-CHK-006 | Guest and registered checkout | ordering | CheckoutService | EP-CHK-01 to EP-CHK-03 | customer_order | CheckoutIT.aGuestPlacesADeliveryOrderAtomically, aCustomerCanOrderToASavedAddress | Implemented and verified | Tests | UBD-25 (guest pickup) |
| FR-CHK-007 | Customer information at checkout | ordering | CheckoutRules | EP-CHK-03 | order_address | OrderRulesTest.contactNeedsANameAndACambodianPhone; CheckoutIT.placementValidatesEveryInput | Implemented and verified | Tests; owner: name and phone | — |
| FR-CHK-008 | Fulfillment method selection | ordering | CheckoutService | EP-CHK-01 | customer_order | CheckoutIT.optionsOfferFreeDeliveryWithCashAndPickupWithPayment | Implemented and verified | Tests | — |
| FR-CHK-009 | Delivery address and service area | configuration, ordering | FulfillmentSettingsService, CheckoutRules | EP-CHK-01, EP-CFG-03 to EP-CFG-05 | service_area | FulfillmentSettingsIT.serviceAreasMatchProvincesAndOptionallyDistricts; CheckoutIT.placementValidatesEveryInput | Implemented and verified | Tests | UBD-13 (area values) |
| FR-CHK-010 | Pickup location | configuration | FulfillmentSettingsService | EP-CHK-01, EP-CFG-06, EP-CFG-07 | pickup_location, order_pickup_location | FulfillmentSettingsIT.thereIsAtMostOneActivePickupLocation; CheckoutIT.aPickupOrderTakesPaymentAtPickupOnly | Implemented and verified | Tests | UBD-32 (values) |
| FR-CHK-011 | Fulfillment estimate | ordering | `estimate` returned as null | EP-CHK-01 | — | — | Blocked by business policy | 16A §7.3. 16A §2 lists it under an options test | UBD-33, UBD-63 |
| FR-CHK-012 | Payment methods by fulfillment method | ordering | CheckoutRules | EP-CHK-01, EP-CHK-03 | order_payment | OrderRulesTest.eachFulfillmentMethodHasItsOfflinePaymentMethod; CheckoutIT.aPickupOrderTakesPaymentAtPickupOnly | Implemented and verified | Tests (offline methods) | UBD-11 (online methods) |
| FR-CHK-013 | Order total presentation | ordering | CheckoutService (quote) | EP-CHK-02 | — | CheckoutIT.aQuoteRecalculatesWithoutWriting | Implemented and verified | Tests | UBD-54 |
| FR-CHK-014 | Delivery charge | ordering | CheckoutRules (FREE_DELIVERY) | EP-CHK-02 | customer_order | CheckoutIT.optionsOfferFreeDeliveryWithCashAndPickupWithPayment | Implemented and verified | Tests; UBD-14 decided (free) | — |
| FR-CHK-015 | Authoritative validation at placement | ordering | OrderService | EP-CHK-03 | customer_order | CheckoutIT.aChangedPriceIsNeverChargedWithoutReconfirmation; OrderRulesTest.theConfirmedTotalMustMatchExactlyAndInUsd; CatalogCheckoutConcurrencyIT (5) | Implemented and verified | Tests | — |
| FR-CHK-016 | Terms acceptance | ordering | `termsRequired` false; accepted flag stored if sent | EP-CHK-03 | customer_order | — | Blocked by business policy | 16A §7.3 | UBD-29 |
| FR-CHK-017 | Order submission | ordering | OrderService | EP-CHK-03 | customer_order, order_line, order_address, order_payment | CheckoutIT.aGuestPlacesADeliveryOrderAtomically | Implemented and verified | Tests | — |
| FR-CHK-018 | Duplicate submission prevention | ordering, shared | IdempotencyService | EP-CHK-03 | idempotency_record | CheckoutIT.theSameSubmissionCreatesOneOrder, concurrentDuplicateSubmissionsCreateOneOrder | Implemented and verified | Tests | — |
| FR-CHK-019 | Interrupted or failed checkout | ordering | OrderService (one transaction) | EP-CHK-03 | customer_order | CheckoutIT.anOrderIsReservedInFullOrNotAtAll, placementValidatesEveryInput; OrderPlacementCrashIT (3) | Implemented and verified | Tests. AWS-01: interruption at 13 points of placement, a killed database session, and a lost response (AC-ORD-001) | — |
| FR-CHK-020 | No discounts in Release 1 | ordering | CheckoutRules | EP-CHK-02 | — | OrderRulesTest.totalsAreExactWithoutRounding | Implemented and verified | Tests | — |

### 3.8 Module 08 — Order Management (FR-ORD)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-ORD-001 | Order creation and unique reference | ordering | OrderService, OrderReferences | EP-CHK-03 | customer_order | OrderRulesTest.referencesAreTenCrockfordCharactersShownInThreeGroups, malformedReferencesAreRefused | Implemented and verified | Tests | — |
| FR-ORD-002 | Order snapshots | ordering | OrderService | EP-CHK-03 | order_line, order_address, order_pickup_location | CheckoutIT.orderSnapshotsAndHistoryCannotBeChangedOrDeleted; CatalogCheckoutConcurrencyIT.aCommittedPlacementIsNotRewrittenByALaterPriceChange | Implemented and verified | Tests | UBD-10 |
| FR-ORD-003 | Order confirmation outcome | ordering | CheckoutController | EP-CHK-03 | customer_order | CheckoutIT.aGuestPlacesADeliveryOrderAtomically | Implemented and verified | Tests | Frontend |
| FR-ORD-004 | Order lifecycle | ordering | OrderStates, OrderLifecycleService | — | customer_order | OrderRulesTest.onlyApprovedTransitionsExist, finalStatesHaveNoWayOut | Implemented and verified | Tests | — |
| FR-ORD-005 | Confirmation rule | ordering | OrderAdminService | EP-ORD-07 | customer_order | CheckoutIT.staffFindAndConfirmPlacedOrders | Implemented and verified | Tests; UBD-56 decided (staff confirm) | — |
| FR-ORD-006 | Independent lifecycles | ordering | OrderReader (separate states) | EP-ORD-02, EP-ORD-06 | customer_order, order_payment, fulfillment | CheckoutIT.customersSeeOnlyTheirOwnOrders; FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted | Implemented and verified | Tests | — |
| FR-ORD-007 | State change history | ordering | OrderLifecycleService | EP-ORD-06 | order_lifecycle_event | CheckoutIT.orderSnapshotsAndHistoryCannotBeChangedOrDeleted; AftersalesIT.aCustomersReturnRequestIsAttributedToTheCustomerAndPublishesEvents | Implemented and verified | Tests | — |
| FR-ORD-008 | Order completion | ordering, fulfillment | OrderLifecycleService.complete | EP-DLV-03, EP-PUP-03 | customer_order | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted, aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted | Implemented and verified | Tests | — |
| FR-ORD-009 | No modification and full fulfillment | ordering, fulfillment | Snapshot immutability; FulfillmentStates (full preparation) | — | order_line | CheckoutIT.orderSnapshotsAndHistoryCannotBeChangedOrDeleted; FulfillmentRulesTest.preparationIsCompleteOnlyWhenEveryLineIsPreparedInFull | Implemented and verified | Tests | — |
| FR-ORD-010 | Order retention and search | ordering | OrderAdminService | EP-ORD-05, EP-ORD-06 | customer_order | CheckoutIT.staffFindAndConfirmPlacedOrders | Implemented and verified | Tests. No retention period (UBD-29) | UBD-29 (retention) |
| FR-ORD-011 | Order exceptions | ordering | OrderAdminService | EP-ORD-08 to EP-ORD-10 | order_exception | FulfillmentIT.orderExceptionsAreRaisedListedAndResolved | Implemented and verified | Tests | — |
| FR-ORD-012 | Routing and order administration | ordering | OrderAdminService | EP-ORD-05 to EP-ORD-07 | customer_order | CheckoutIT.staffFindAndConfirmPlacedOrders, orderManagementNeedsOrderPermissions | Implemented and verified | Tests | F-16A-05 (role review) |

### 3.9 Module 09 — Home Delivery (FR-DLV)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-DLV-001 | Delivery service and area | configuration | FulfillmentSettingsService | EP-CFG-03 to EP-CFG-05 | service_area | FulfillmentSettingsIT.serviceAreasMatchProvincesAndOptionallyDistricts, serviceAreaInputIsValidated | Implemented and verified | Tests | UBD-12, UBD-13 (values) |
| FR-DLV-002 | Delivery preparation | fulfillment | FulfillmentService | EP-FUL-01 to EP-FUL-03 | fulfillment, fulfillment_line | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted | Implemented and verified | Tests | — |
| FR-DLV-003 | Manual delivery assignment | fulfillment | FulfillmentService | EP-DLV-01 | delivery_assignment | Same | Implemented and verified | Tests | UBD-12 |
| FR-DLV-004 | Delivery parties | fulfillment | DeliveryPartyService | EP-DLV-05 to EP-DLV-07; added GET by id | delivery_party | FulfillmentIT.deliveryPartiesAreValidatedAndNeverDeleted | Implemented and verified | Tests | UBD-12 |
| FR-DLV-005 | Dispatch and deduction | fulfillment, inventory | FulfillmentService | EP-DLV-02 | delivery_attempt, inventory_movement | FulfillmentIT.twoStaffDispatchingTheSameOrderDeductOnce, aFailureAfterConsumingOneReservationRollsBackTheWholeDispatch | Implemented and verified | Tests | — |
| FR-DLV-006 | Delivery progress | fulfillment, ordering | OrderReader | EP-ORD-02, EP-FUL-02 | order_lifecycle_event | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted | Implemented and verified | Tests | — |
| FR-DLV-007 | Delivery confirmation | fulfillment | FulfillmentService (requires PAID) | EP-DLV-03 | delivery_attempt | Same (PAYMENT_NOT_RECORDED before payment) | Implemented and verified | Tests | — |
| FR-DLV-008 | Failed delivery and review | fulfillment, aftersales | FulfillmentService, CancellationService (FAILED_DELIVERY) | EP-DLV-03, EP-CAN-03 | delivery_attempt, cancellation_request | FulfillmentIT.aFailedDeliveryKeepsTheDeductionAndIsRescheduledWithoutAnother; AftersalesIT.aCancelledFailedDeliveryIsRecoveredInPartsAndRestoredOnlyByInspection | Implemented and verified | Tests | Failure reason codes (open) |
| FR-DLV-009 | Rescheduling limits | fulfillment | Reschedule without a limit | EP-DLV-04 | delivery_attempt | FulfillmentIT.aFailedDeliveryKeepsTheDeductionAndIsRescheduledWithoutAnother | Blocked by business policy | Rescheduling verified; the limit is undecided | UBD-19 |
| FR-DLV-010 | Returned packages | aftersales, inventory | ReturnedGoodsService | EP-RET-05, EP-RET-06 | returned_goods_item | AftersalesIT.goodsAreReceivedOnlyForACancelledFailedDelivery | Implemented and verified | Tests | — |
| FR-DLV-011 | Delivery party reports | fulfillment | FulfillmentService (attempts by outcome) | EP-DLV-08 | delivery_attempt | FulfillmentIT.deliveryPartiesAreValidatedAndNeverDeleted | Partially implemented | Attempt counts only. No cash columns | UBD-19 (cash handover) |
| FR-DLV-012 | Fulfillment administration | fulfillment | FulfillmentController | EP-FUL-01, EP-FUL-02 | fulfillment | FulfillmentIT.confirmationCreatesOneFulfillmentAndDuplicatesAreIgnored, fulfillmentOperationsNeedTheirPermissions | Implemented and verified | Tests | — |
| FR-DLV-013 | Delivery provider integration | — | — | — | — | — | Not implemented | Release 2 in FR-001; no owner decision | UBD-12 |
| FR-DLV-014 | Fulfillment estimates | — | — | — | — | — | Blocked by business policy | 16A §7.3 | UBD-33, UBD-63 |

### 3.10 Module 10 — Store Pickup (FR-PUP)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-PUP-001 | Pickup orders | ordering, fulfillment | CheckoutService, PickupService | EP-CHK-03, EP-PUP-01 to EP-PUP-03 | fulfillment, order_pickup_location | FulfillmentIT.aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted | Implemented and verified | Tests. Signed-in customers only (owner interim) | UBD-25 (guests), UBD-32 |
| FR-PUP-002 | Pickup location information | configuration | FulfillmentSettingsService | EP-CFG-06, EP-CFG-07, EP-CFG-08 | pickup_location, order_pickup_location | FulfillmentSettingsIT.thereIsAtMostOneActivePickupLocation | Implemented and verified | Tests | UBD-32, UBD-33 (values) |
| FR-PUP-003 | Pickup preparation | fulfillment | FulfillmentService | EP-FUL-03 | fulfillment_line | FulfillmentIT.aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted | Implemented and verified | Tests | UBD-47 |
| FR-PUP-004 | Ready for pickup | fulfillment | PickupService | EP-PUP-01 | pickup_authorization | Same | Implemented and verified | Tests | — |
| FR-PUP-005 | Pickup code | fulfillment, shared/crypto | PickupService, PickupCodeFormat, SecretBox, KeyedHash | EP-PUP-01; added GET store pickup-code | pickup_authorization | FulfillmentRulesTest.pickupCodesAreEightRandomDigitsShownInTwoGroups; FulfillmentIT.aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted | Implemented and verified | Tests | — |
| FR-PUP-006 | Code verification and collection | fulfillment | PickupService | EP-PUP-02, EP-PUP-03 | pickup_authorization | FulfillmentIT.twoCollectionsOfTheSameOrderDeductOnce, anExpiredVerificationTokenNeedsANewVerification | Implemented and verified | Tests; BA-A06 decided | — |
| FR-PUP-007 | Payment before handover | fulfillment | PickupService (requires PAID) | EP-PUP-03, EP-ORD-11 | order_payment | FulfillmentIT.aPickupOrderIsSetAsideCollectedWithItsCodeAndCompleted | Implemented and verified | Tests | — |
| FR-PUP-008 | Pickup progress | fulfillment | FulfillmentController | EP-FUL-01 | fulfillment | FulfillmentIT.confirmationCreatesOneFulfillmentAndDuplicatesAreIgnored | Implemented and verified | Tests | — |
| FR-PUP-009 | Uncollected order visibility | fulfillment | FulfillmentService (sort by waiting) | EP-FUL-01 | pickup_follow_up | FulfillmentIT.anUncollectedOrderWaitsWithoutDeadlineAndCanStillBeCollected | Implemented and verified | Tests | — |
| FR-PUP-010 | No automatic pickup cancellation | fulfillment | No expiry job | — | — | Same (clock +365 days) | Implemented and verified | Tests | — |
| FR-PUP-011 | Uncollected reminders | fulfillment, notification | PickupService, OrderMessages | EP-PUP-04 | pickup_follow_up, notification | Same; FulfillmentMessagesIT.aPickupCustomerIsToldWhereToCollectAndRemindedButNeverSentTheCode | Implemented and verified | Tests; BA-A04 decided | — |
| FR-PUP-012 | Uncollected order review | fulfillment, aftersales | PickupService, CancellationService | EP-PUP-05 | pickup_follow_up, cancellation_request | AftersalesIT.anUncollectedPickupIsCancelledAfterReviewAndItsOpenRequestIsApprovedByIt, cancellingAReadyPickupOrderInvalidatesItsCodeAndReleasesTheReservation | Implemented and verified | Tests | — |

### 3.11 Module 11 — Cancellation and Returns (FR-RET)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-RET-001 | Cancellation request | aftersales | CancellationService | EP-ORD-03, EP-CAN-04 | cancellation_request | AftersalesIT.aCustomerRequestChangesNothingUntilStaffApproveAndThenReleasesTheReservationOnce | Implemented and verified | Tests | UBD-25 (guests, FR-ACC-010) |
| FR-RET-002 | A request changes nothing | aftersales | CancellationService | EP-ORD-03 | cancellation_request | Same; aRejectedRequestLeavesTheOrderAndStockUnchanged | Implemented and verified | Tests | — |
| FR-RET-003 | No request after handover | aftersales | CancellationService (ORDER_HANDED_OVER) | EP-ORD-03 | — | AftersalesIT.aRequestAfterDispatchIsRefusedWithTheReturnRouteAndAPendingOneCannotBeApproved | Implemented and verified | Tests | — |
| FR-RET-004 | Cancellation decision | aftersales | CancellationService | EP-CAN-01 to EP-CAN-03 | cancellation_request | AftersalesIT.aRejectedRequestLeavesTheOrderAndStockUnchanged, staffCancelAPlacedOrderOnTheirOwnDecision | Implemented and verified | Tests | — |
| FR-RET-005 | Effects of cancellation | aftersales, fulfillment, inventory | CancellationService, FulfillmentCancellationService | EP-CAN-02, EP-CAN-03 | customer_order, inventory_reservation | AftersalesIT.twoApprovalsOfTheSameRequestReleaseOnce, cancellationAndDispatchOfTheSameOrderNeverBothSucceed | Implemented and verified | Tests | — |
| FR-RET-006 | Cancelling a paid order | aftersales | Refused with PAYMENT_RECORDED_REFUND_REQUIRED | EP-CAN-02, EP-CAN-03 | — | AftersalesIT.aPaidOrderIsNotCancelledUntilRefundsExist | Blocked by business policy | Interim refusal verified (owner, 18A §13) | UBD-21, UBD-44; refunds deferred by owner |
| FR-RET-007 | Return request | aftersales | ReturnService, ReturnPeriod | EP-ORD-04, EP-RET-02 | return_request, return_line | AftersalesIT.aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund, returnsAreRefusedUntilAReturnPeriodIsSet, concurrentReturnRequestsCannotClaimMoreThanWasSupplied | Implemented and verified | Tests. Refused until `returns.period_days` is set | UBD-20 (period value) |
| FR-RET-008 | Return decision and eligibility | aftersales | ReturnService | EP-RET-01, EP-RET-03 | return_request | Same; returnsAreRefusedOnceThePeriodFromCompletionHasEnded; ReturnPeriodTest | Implemented and verified | Tests; RETURN_DECIDE to Order Manager (owner) | UBD-20 (value), UBD-27 (confirmed for now) |
| FR-RET-009 | Returned goods receipt | aftersales, inventory | ReturnService, ReturnedStockService | EP-RET-04 | returned_goods_item | AftersalesIT.aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund | Implemented and verified | Tests | — |
| FR-RET-010 | Inspection and classification | aftersales, inventory | ReturnedGoodsService, ReturnedStock.classify | EP-RET-06, EP-RET-07 | returned_goods_item, inventory_movement | AftersalesIT.twoInspectionsOfTheSameItemRestoreOnce | Implemented and verified | Tests | — |
| FR-RET-011 | A return is not a refund | aftersales | No payment change | — | — | AftersalesIT.aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund | Implemented and verified | Tests | — |
| FR-RET-012 | Return and refund history | aftersales | AftersalesQueryService | Added GET store orders/{ref}/after-sales | return_request, cancellation_request | AftersalesIT.afterSalesHistoryCannotBeRewrittenByTheApplication | Partially implemented | Return history verified. Refund history cannot exist | Refunds deferred by owner |

### 3.12 Module 12 — Customer Support (FR-SPT)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-SPT-001 | Contact form | support | InquiryService, InquiryController | EP-SPT-01 | customer_inquiry | SupportIT.aVisitorSendsAnInquiryThatSupportHandlesAndClosesWithAnOutcome, theContactFormIsLimitedPerNetworkAddressAndInquiriesNeedSupportHandle | Implemented and verified | Tests | — |
| FR-SPT-002 | Contact channels | configuration | SettingsService (`business.contact_channels`) | EP-CFG-08 (built in Task 14, not 15A as 18A §2 states) | business_setting | SettingValidatorTest.contactChannelsAreTypedAndLimited; ConfigurationIT.invalidValuesAreRefusedWithFieldErrors | Implemented and verified | Tests | Channel values (business) |
| FR-SPT-003 | Inquiry handling | support | InquiryService | EP-SPT-02 to EP-SPT-05 | customer_inquiry, inquiry_note | SupportIT.staffLinkAnOrderAfterCheckingItAndASignedInSenderIsRecognised; InquiryRulesTest | Implemented and verified | Tests. Customer threads deferred by owner (18A) | — |

### 3.13 Module 13 — Notifications (FR-NOT)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-NOT-001 | Order confirmation notification | notification | OrderMessages, NotificationOutbox | — | notification | OrderMessagesIT.customersAreToldWhenTheirOrderIsPlacedAndConfirmed | Implemented and verified | Tests (registered customers) | UBD-25 (guests); email provider (F-19A-06) |
| FR-NOT-002 | Payment confirmation notification | notification | OrderMessages | — | notification | FulfillmentMessagesIT.aDeliveryCustomerIsToldOfEachDispatchAndOfTheDelivery | Implemented and verified | Tests (offline payment recorded) | Online payment deferred |
| FR-NOT-003 | Order status notifications | notification | OrderMessages, AfterSalesMessages | — | notification | FulfillmentMessagesIT.aCustomerIsToldOnceThatTheOrderWasCancelledAndWhy; CancellationTemplateTest; AfterSalesMessagesIT | Implemented and verified | Tests | — |
| FR-NOT-004 | Delivery notifications | notification | OrderMessages | — | notification | FulfillmentMessagesIT.aDeliveryCustomerIsToldOfEachDispatchAndOfTheDelivery | Implemented and verified | Tests | UBD-12 |
| FR-NOT-005 | Ready-for-pickup notification | notification | OrderMessages | — | notification | FulfillmentMessagesIT.aPickupCustomerIsToldWhereToCollectAndRemindedButNeverSentTheCode | Implemented and verified | Tests | UBD-33 |
| FR-NOT-006 | Refund notification | — | — | — | — | — | Explicitly deferred | Refunds deferred by owner | UBD-21 |
| FR-NOT-007 | In-app notifications | — | — | EP-ACC-09, EP-ACC-10 not built | — | — | Explicitly deferred (owner decision 2026-12-08, Task 20A) | No endpoint. Deferred by the project owner on 2026-12-08 (Task 20A); previously silently omitted (Section 4) | Owner scheduling |
| FR-NOT-008 | External notifications | notification | EmailSender: MailpitEmailSender (development), SmtpEmailSender (production SMTP, Amazon SES approved AWS-01) | — | notification | MailpitIntegrationTest base; NotificationOutboxIT; SmtpEmailSenderIT (2, STARTTLS + AUTH server) | Partially implemented | AWS-01: email to customers through SES SMTP prepared and tested locally (not against SES). Guests still receive no message (no channel for a phone number) | UBD-25 (guest channel, contact verification); SES delivery verified in AWS-08 |
| FR-NOT-009 | Notification language | notification | MessageTemplates (order or account locale) | — | notification | AfterSalesMessagesIT.anApprovedReturnIsEmailedOnceInTheOrdersLanguage; CustomerRecoveryIT.duplicateRegistrationNotifiesTheAddressHolderInTheirLanguage | Implemented and verified | Tests. Khmer drafts unreviewed (F-07) | Khmer review |
| FR-NOT-010 | Notification content | notification | MessageTemplates, AfterSalesMessages | — | notification | AfterSalesTemplatesTest.destinationsAreMasked, theInquiryMessageNeedsNoPayload; FulfillmentMessagesIT (never the code) | Implemented and verified | Tests | — |
| FR-NOT-011 | One notification per event | notification | AfterSalesMessages (key EVENT:subjectId), NotificationOutbox | — | notification | AfterSalesMessagesIT.anApprovedReturnIsEmailedOnceInTheOrdersLanguage; NotificationOutboxIT.concurrentWorkersClaimEachMessageOnce | Implemented and verified | Tests; at least once at SMTP level | — |
| FR-NOT-012 | Notification failure independence | notification | Transactional outbox, DeliveryWorker | — | notification, notification_attempt | NotificationOutboxIT.messagesAreQueuedOnlyInsideATransactionAndDisappearWithItsRollback, failedDeliveriesAreRetriedThenGivenUpWithoutKeepingTheSecret | Implemented and verified | Tests | — |
| FR-NOT-013 | Failed notifications visible | notification | NotificationAdminService | EP-NOT-01, EP-NOT-02 | notification_attempt | NotificationAdminIT (6) | Implemented and verified | Tests | — |

### 3.14 Module 14 — Administration and Reporting (FR-ADM)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-ADM-001 | Administration Dashboard access | shared/security, identity | SecurityConfiguration, StaffAuthController | EP-AUT-08 to EP-AUT-11 | staff_account | SecurityBoundaryIT.anonymousApiRequestIsUnauthenticatedProblemWithoutBrowserChallenge | Implemented and verified | Tests | — |
| FR-ADM-002 | Operational overview | reporting | DashboardService | EP-RPT-01 | report_* views | ReportingIT.permissionsFollowTheOwnerDecisions | Implemented but not fully verified | Test checks sections by permission, not the figures. Figures checked only by the 19A smoke test | — |
| FR-ADM-003 | Staff alerts | reporting | DashboardService (alerts) | EP-RPT-05 | report_* views | ReportingIT.permissionsFollowTheOwnerDecisions | Implemented but not fully verified | Alert codes per permission tested. Trigger conditions not asserted | Alert channel (UBD-25) |
| FR-ADM-004 | Customer administration | — | — | EP-CUS-01 to EP-CUS-03 not built | — | — | Explicitly deferred (owner decision 2026-12-08, Task 20A) | No customers controller. Deferred by the project owner on 2026-12-08 (Task 20A); previously silently omitted (Section 4) | Owner scheduling; UBD-29 (data scope) |
| FR-ADM-005 | Business settings | configuration | SettingsService, FulfillmentSettingsService | EP-CFG-01 to EP-CFG-08 | business_setting, service_area, pickup_location | ConfigurationIT (8), FulfillmentSettingsIT (4) | Implemented and verified | Tests | — |
| FR-ADM-006 | Operational reports | reporting | OperationsReports, ReportService | EP-RPT-02 (11 codes) | report_* views | ReportingIT.theOrdersReportCountsByPlacementInTheReportingZone, requestsAreValidatedAgainstAllowlists | Implemented but not fully verified | ORDERS figures asserted. FULFILLMENT, STOCK_MOVEMENTS and CANCELLATIONS_RETURNS figures have no automated assertion | UBD-19, UBD-21 |
| FR-ADM-007 | Sales, payment, and refund reports | reporting | BusinessReports | EP-RPT-04 | report_order | ReportingIT.theSalesReportShowsOperationalFiguresOnly | Partially implemented | Operational figures only (owner, 19A §4). No accounting revenue or refunds | UBD-59; refunds deferred |
| FR-ADM-008 | Performance summary | reporting | BusinessReports | EP-RPT-03 | report_* views | ReportingIT.performanceComparesWithThePreviousPeriod | Implemented and verified | Tests | UBD-34 |
| FR-ADM-009 | Audit review | audit | AuditReviewService | EP-AUD-01, EP-AUD-02 | audit_record | AuditIT.reviewersSeeOthersRecordsButNeverTheirOwn | Implemented and verified | Tests | — |
| FR-ADM-010 | Report access | reporting, access | ReportService permission checks; REPORT_EXPORT | EP-RPT-01 to EP-RPT-05; export endpoints | permission | ReportingIT.permissionsFollowTheOwnerDecisions, anExportIsCsvAndAudited | Implemented and verified | Tests | — |
| FR-ADM-011 | Retention and personal data reduction | — | — | — | — | — | Blocked by business policy | No retention period approved | UBD-29 |

### 3.15 Module 15 — Localization and Configuration (FR-LOC)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-LOC-001 | Khmer and English storefront | catalog, notification | Bilingual translations, `locale` parameter, km/en templates | EP-CAT-01, EP-PRD-01, EP-PRD-02 | category_translation, product_translation | PublicCatalogIT; CatalogRulesTest.labelsNeedBothLanguages | Implemented and verified | Tests (backend part) | Frontend; Khmer review (F-07) |
| FR-LOC-002 | Language switching | identity, catalog | Locale per request and per account; order locale stored | EP-ACC-02, public reads | customer_account, customer_order | PublicCatalogIT; AfterSalesMessagesIT.anApprovedReturnIsEmailedOnceInTheOrdersLanguage | Implemented and verified | Tests (backend part) | Frontend |
| FR-LOC-003 | Bilingual published content | catalog | PublicationRules | EP-PRD-08 | product_translation | CatalogRulesTest.publicationNeedsContentInBothLanguagesAndASellableSku | Implemented and verified | Tests | UBD-50 |
| FR-LOC-004 | No silent substitution | catalog | PublicCatalogService (`translationMissing`) | EP-PRD-01, EP-PRD-02 | product_translation | PublicCatalogIT | Implemented and verified | Tests | — |
| FR-LOC-005 | Localized messages | shared/web, notification | GlobalProblemHandler (stable codes), MessageTemplates | All | — | ProblemDetailsIT.validationFailureListsFieldErrorsWithStableCodes; AfterSalesTemplatesTest.everyAfterSalesMessageNamesTheOrderInBothLanguages | Implemented and verified | Tests (backend gives stable codes; text rendering is the frontend's job, ADR-008) | Frontend; F-07 |
| FR-LOC-006 | Bilingual content maintenance | catalog | ProductService, CategoryService | EP-PRD-05, EP-PRD-07, EP-CAT-03, EP-CAT-04 | *_translation | CatalogAdminIT; CatalogRulesTest.labelsNeedBothLanguages | Implemented and verified | Tests | UBD-50 |
| FR-LOC-007 | Currency presentation | — | USD only | — | — | — | Blocked by business policy | KHR display undecided | UBD-09, UBD-54 |
| FR-LOC-008 | Cambodian contact and address formats | shared/text | CambodianPhones, CambodianAddress, Phones | EP-ACC-05, EP-CHK-03, EP-SPT-01 | customer_address, order_address | CambodianAddressTest, PhonesTest, OrderRulesTest.contactNeedsANameAndACambodianPhone, InquiryRulesTest | Implemented and verified | Tests | UBD-13 |
| FR-LOC-009 | English dashboard, ready for localization | — | Frontend (`apps/admin/messages`) | — | — | Frontend tests (M1 §3.1) | Not applicable | Frontend-only | — |
| FR-LOC-010 | Khmer Unicode text | shared/text, catalog | Texts (NFC normalization), search indexes | All text inputs | — | CsvTest.aTableIsUtf8WithAByteOrderMarkAndCrlf; PasswordPolicyTest.normalizationMakesComposedAndDecomposedFormsEqual; Khmer fixtures in CatalogFixture | Implemented but not fully verified | Storage verified. Khmer search without segmentation (F-15A-06) | — |

### 3.16 Module 16 — Data Migration and Operational Setup (FR-MIG)

Module `setup` contains only `package-info.java`. No EP-MIG endpoint and no import table exists.

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-MIG-001 | Initial catalog setup | setup | — | EP-MIG-01 to EP-MIG-03 not built | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-002 | Import validation | setup | — | EP-MIG-04 not built | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-003 | Duplicate detection | setup | — | — | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-004 | Opening count | setup | — | — | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-005 | Initial online allocation | setup | — | — | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-006 | Opening stock approval | setup, approval | — | EP-MIG-05 not built | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-007 | Migration verification report | setup | — | EP-MIG-06 not built | — | — | Explicitly deferred (owner decision 2026-12-08, AWS-01) | The business starts with an empty database and enters catalog and opening stock by hand (catalog API, goods receipts); import, opening-count approval and migration report deferred | — |
| FR-MIG-008 | No existing electronic source | catalog, inventory | Manual entry: catalog administration API and goods receipts | EP-CAT-*, EP-REC-* (goods receipts) | — | CatalogAdminIT, InventoryIT; Task 20A HTTP acceptance and AWS-01 rehearsal set up from manual entry only | Implemented and verified | AWS-01: owner decision to start empty; no existing electronic source is needed | — |
| FR-MIG-009 | Historical and customer data | — | — | — | — | — | Blocked by business policy | Conditional | UBD-04, UBD-29 |

### 3.17 Module 17 — Payment and Currency Boundaries (FR-PAY)

Module `payment` contains only `package-info.java`. The offline payment record lives in `ordering` (`order_payment`).

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| FR-PAY-001 | Approved payment methods | ordering | CheckoutRules (cash on delivery, pay at pickup) | EP-CHK-01 | order_payment | OrderRulesTest.eachFulfillmentMethodHasItsOfflinePaymentMethod | Partially implemented | Offline methods verified. Online methods deferred | Online payment (owner); UBD-11 |
| FR-PAY-002 | Online payment | — | — | EP-PAY-01, EP-PAY-02 not built | — | — | Explicitly deferred | Owner, DEVELOPMENT_PLAN §2.1 | UBD-10, UBD-11 |
| FR-PAY-003 | Payment verification and records | — | — | — | — | — | Explicitly deferred | Online verification | UBD-11 |
| FR-PAY-004 | Amount and currency check | — | — | — | — | — | Explicitly deferred | Online payment | UBD-10 |
| FR-PAY-005 | Payment lifecycle | ordering, aftersales | AWAITING_PAYMENT → PAID; → NOT_REQUIRED on cancellation | EP-ORD-11 | order_payment | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted; AftersalesIT.aCustomerRequestChangesNothingUntilStaffApproveAndThenReleasesTheReservationOnce | Partially implemented | Offline subset of SM-03 only | Online payment (owner); UBD-15 |
| FR-PAY-006 | No duplicate charge or duplicate effect | ordering | Idempotent EP-ORD-11 | EP-ORD-11 | order_payment, idempotency_record | FulfillmentIT (replay header in the completion tests) | Partially implemented | Offline record once. No charges exist | Online payment (owner) |
| FR-PAY-007 | Failed or abandoned payment | — | — | — | — | — | Explicitly deferred | Online payment | UBD-15, UBD-25 |
| FR-PAY-008 | Payment retry | — | — | — | — | — | Explicitly deferred | Online payment | UBD-11, UBD-15 |
| FR-PAY-009 | Unpaid expiry | — | — | — | — | — | Explicitly deferred | 19A §12.4 | UBD-11, UBD-15 |
| FR-PAY-010 | Pending payments block release | — | — | — | — | — | Explicitly deferred | Online-paid orders only | — |
| FR-PAY-011 | Offline payment recording | ordering | OrderAdminService (full amount once, at handover) | EP-ORD-11 | order_payment | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted (AMOUNT_MISMATCH, replay) | Implemented and verified | Tests; UBD-19 minimal (owner) | UBD-19 remainder |
| FR-PAY-012 | Cash handover | — | — | — | — | — | Blocked by business policy | 17A §13 | UBD-19, UBD-46 |
| FR-PAY-013 | Payment exceptions | — | — | — | — | — | Blocked by business policy | Maturity "Deferred" in FR-001 | UBD-11, UBD-15, UBD-57 |
| FR-PAY-014 | Financial traceability | ordering, reporting | paid_at and recorder on order_payment; sales report figures | EP-ORD-06, EP-RPT-04 | order_payment | ReportingIT.theSalesReportShowsOperationalFiguresOnly | Partially implemented | Collected and outstanding amounts kept. Settled and refunded amounts do not exist | UBD-59; refunds deferred |
| FR-PAY-015 | Reconciliation | — | — | — | — | — | Blocked by business policy | — | UBD-10, UBD-19, UBD-23, UBD-46 |
| FR-PAY-016 | Settlement and fees | — | — | — | — | — | Blocked by business policy | — | UBD-10, UBD-11 |
| FR-PAY-017 | Tax and invoices | — | No tax applied | — | — | — | Blocked by business policy | — | UBD-22, UBD-23 |
| FR-PAY-018 | Refund request | — | — | EP-PAY-03 not built | — | — | Explicitly deferred | Refunds deferred by owner | UBD-21 |
| FR-PAY-019 | Refund approval and execution | — | — | — | — | — | Explicitly deferred | Same | UBD-21, UBD-44 |
| FR-PAY-020 | Refundable amount and duplicates | — | — | — | — | — | Explicitly deferred | Same | — |
| FR-PAY-021 | Refund completion | — | — | — | — | — | Explicitly deferred | Same | UBD-11, UBD-21 |
| FR-PAY-022 | Refund method rules | — | — | — | — | — | Explicitly deferred | Same | UBD-11, UBD-14, UBD-21 |
| FR-PAY-023 | Currencies and KHR derivation | — | — | — | — | — | Blocked by business policy | USD only | UBD-09 |
| FR-PAY-024 | Exchange rate control | — | — | EP-PAY-04 not built | — | — | Blocked by business policy | — | UBD-07, UBD-08 |
| FR-PAY-025 | Rate source and rounding | — | — | — | — | — | Blocked by business policy | — | UBD-07, UBD-08, UBD-09 |
| FR-PAY-026 | Exact arithmetic and preserved rates | shared/money | Money (decimal) | — | — | MoneyTest; OrderRulesTest.totalsAreExactWithoutRounding | Partially implemented | Exact arithmetic verified. No rates to preserve (USD only) | UBD-07 to UBD-09 |
| FR-PAY-027 | Transaction currency | — | USD only | — | — | — | Blocked by business policy | — | UBD-10, UBD-11, UBD-54 |
| FR-PAY-028 | Currencies not mixed in reports | reporting | Currency stated; other currencies counted separately | EP-RPT-01, EP-RPT-04 | report_order | ReportingIT.permissionsFollowTheOwnerDecisions (`payments.currency` = USD) | Implemented and verified | Tests | UBD-59 |
| FR-PAY-029 | Payment administration | ordering | Offline record; payment state in order views | EP-ORD-06, EP-ORD-11 | order_payment | FulfillmentIT (completion tests) | Partially implemented | Viewing and recording verified. Refunds deferred | Refunds deferred; UBD-44 |

### 3.18 Non-Functional Requirements — Not Applicable to the Backend

**Not applicable to the backend (29).** Frontend-only: NFR-USA-001, NFR-USA-002, NFR-USA-004, NFR-USA-006, NFR-USA-008, NFR-USA-009, NFR-USA-010; NFR-ACC-001 to NFR-ACC-013; NFR-CMP-001 to NFR-CMP-005; NFR-PER-003; NFR-LOC-002, NFR-LOC-006. Also not applicable: NFR-SEC-035 (no payment instrument is handled; reassess with online payment, which the owner deferred). They are counted as "Not applicable" in Section 2 and are not repeated below.

### 3.19 Security (NFR-SEC)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-SEC-001 | Adaptive password hashing | shared/security | PasswordHashing (Argon2id) | EP-AUT-01 | customer_account, staff_account | PasswordHashingTest (3, including concurrentHashingIsBoundedAndAnsweredWithTryAgainWhenFull, Task 20A); CustomerIdentityIT.registrationCreatesAnAccountWithAnArgon2idHashAndNoSession | Implemented and verified | Tests. Task 20A (SR-04): at most max(2, processor count) concurrent hashes, 10 s wait, then 503 TRY_AGAIN. Load test sign-in burst: 0 server errors | — |
| NFR-SEC-002 | Password rules | identity | PasswordPolicy | EP-AUT-01, EP-ACC-03 | — | PasswordPolicyTest (6); CustomerIdentityIT.passwordRulesAreEnforcedWithoutCompositionRulesOrTruncation | Implemented and verified | Tests | TGT-21 (proposed) |
| NFR-SEC-003 | Credential confidentiality | notification, shared | SecretBox, outbox secret erasure | — | notification | NotificationOutboxIT.secretsAreEncryptedAtRestDeliveredOnceAndThenErased; SessionSecurityIT.sessionIdentifiersAreNotStoredInTheClear | Implemented and verified | Tests | — |
| NFR-SEC-004 | Account and order enumeration prevention | identity, ordering | Neutral responses; random references; 404 for foreign orders | EP-AUT-01, EP-AUT-02, EP-AUT-04, EP-ORD-02 | — | CustomerIdentityIT.wrongPasswordAndUnknownAddressFailIdentically; CustomerRecoveryIT.requestsForUnknownAddressesLookTheSameAndSendNothing; StaffIdentityIT.staffSignInFailuresRevealNothingAndAreDelayedPerAccountAndPerSource | Implemented and verified | Tests | UBD-25 (guest lookup) |
| NFR-SEC-005 | Sign-in abuse protection | identity | Throttle, RequestLimitsService | EP-AUT-02, EP-AUT-08 | request_throttle | CustomerIdentityIT.repeatedSignInFailuresAreDelayedPerAccountAndPerSource; StaffIdentityIT (same); CustomerIdentityIT.concurrentWrongPasswordsCannotExceedTheAccountLimit (Task 20A) | Implemented and verified | Tests. Task 20A (SR-03): attempts are reserved before verification; the new test fails on the old code. HTTP acceptance throttling checks passed | — |
| NFR-SEC-006 | Account recovery security | identity | Challenges | EP-AUT-04, EP-AUT-05 | verification_challenge | CustomerRecoveryIT (8) | Implemented and verified | Tests | — |
| NFR-SEC-007 | Compromised account handling | access, identity | Staff deactivation and session revocation | EP-STF-05; EP-CUS-05 not built | — | StaffAdministrationIT.deactivationEndsSessionsAndBlocksSignIn, revokingSessionsEndsThemAll | Explicitly deferred (owner decision 2026-12-08, Task 20A) | Staff part implemented and verified. Forcing a customer password reset (EP-CUS-05) is part of FR-ADM-004, deferred by the owner on 2026-12-08 | Owner scheduling of FR-ADM-004 |
| NFR-SEC-008 | Stronger staff authentication | access, identity | SecondFactorService (TOTP), `APP_STAFF_SECOND_FACTOR` | EP-AUT-09, EP-AUT-12 | staff_account, staff_recovery_code | StaffIdentityIT.enrolledStaffReceiveNoPermissionUntilTheSecondFactorSucceeds; TotpTest; ProductionSafetyCheckTest.requiresAnExplicitStaffSecondFactorPolicy | Implemented and verified | Tests | Scope decision (all staff or sensitive only) pending |
| NFR-SEC-009 | Session identifier protection | shared/security | AudienceSessionIdResolver, Spring Session JDBC | — | spring_session | SessionSecurityIT.sessionCookiesAreHostOnlySecureHttpOnlyAndLax, signInIssuesANewSessionIdentifier; AudienceSessionIdResolverTest | Implemented and verified | Tests | — |
| NFR-SEC-010 | Customer session expiry | shared/security | Session policies | — | spring_session | SessionSecurityIT.anIdleSessionExpires, aSessionEndsAtItsAbsoluteLifetimeEvenWhenActive | Implemented and verified | Tests | TGT-15 to TGT-17 (proposed) |
| NFR-SEC-011 | Staff session expiry | shared/security | Session policies | — | spring_session | SessionSecurityIT.staffSessionsEndAfterTheirShorterAbsoluteLifetime, staffSessionsEndAfterTheirShorterIdlePeriod | Implemented and verified | Tests | Same |
| NFR-SEC-012 | Session revocation | identity, access | SessionRegistry, StaffSessionRevoker | — | spring_session | CustomerIdentityIT.passwordChangeNeedsTheCurrentPasswordAndEndsOtherSessions; StaffAdministrationIT.aPermissionRemovedMidSessionStopsApplyingAtTheNextRequest | Implemented and verified | Tests. Task 20A (SR-08): the current-password check of a password change counts against the sign-in account limit | — |
| NFR-SEC-013 | Deny by default | shared/security | SecurityConfiguration | All | — | SecurityBoundaryIT.authenticatedRequestToEndpointWithoutRuleIsRefused | Implemented and verified | Tests | — |
| NFR-SEC-014 | Server-side enforcement | all | Service-level permission checks | All | — | `…NeedTheirPermissions` tests in every module (e.g. AftersalesIT.afterSalesOperationsNeedTheirPermissions) | Implemented and verified | Tests | — |
| NFR-SEC-015 | Object-level authorization | ordering, identity, aftersales, fulfillment | Owner checks; no identifiers in self paths | EP-ORD-02, EP-ACC-04 to EP-ACC-07, pickup-code | — | CheckoutIT.customersSeeOnlyTheirOwnOrders; CustomerAddressIT.addressesAreValidatedAndPrivate; AftersalesIT.returnsAreOnlyForTheOwnersCompletedOrders | Implemented and verified | Tests; HTTP acceptance BOLA checks (Task 20A): other customers' orders, addresses and returns answer 404 | — |
| NFR-SEC-016 | Privilege escalation prevention | approval, access | ApprovalService, StaffManagementService | EP-STF-06 | approval_request | ApprovalIT.nobodyDecidesOrExecutesAChangeToTheirOwnAccess; StaffAdministrationIT.nobodyDisablesOrChangesTheirOwnAccess; ApprovalIT.sensitiveAccountTakeoverPathsNeedIndependentApproval, nobodyApprovesTheWideningOfARoleTheyHold (Task 20A) | Implemented and verified | Tests. Task 20A fixed SR-01 (account takeover paths) and SR-02 (approver holding the role) | — |
| NFR-SEC-017 | Independent approval enforcement | approval | ApprovalService; database constraints | EP-APR-03, EP-APR-04 | approval_request | ApprovalIT.holdingSeveralRolesDoesNotLetAPersonApproveTheirOwnRequestOrExecuteTheirOwnApproval; InventoryIT.nobodyApprovesTheirOwnAdjustmentAndRejectionChangesNothing; ApprovalIT.nobodyApprovesTheWideningOfARoleTheyHold (Task 20A) | Implemented and verified | Tests. Task 20A (SR-02): an approver holding a role cannot approve widening it (403); execution refused (409) if the approver gained the role after deciding | — |
| NFR-SEC-018 | Injection prevention | all, reporting | Bound JDBC parameters; sort allowlists; CSV formula guard | All | — | ReportingIT.requestsAreValidatedAgainstAllowlists; CsvTest.textIsQuotedWhenNeededAndFormulasAreDefused | Implemented but not fully verified | No systematic injection test or dynamic scan. Task 20A HTTP acceptance checked sort allowlists, path traversal, malformed JSON and the CSV formula guard | Security review before launch |
| NFR-SEC-019 | Cross-site scripting prevention | shared/security, catalog | Strict CSP on the API; images served with nosniff and a sandbox | — | — | SecurityBoundaryIT.securityHeadersAreSet; MediaIT.aRealImageIsStoredUnderAServerGeneratedKeyAndServedSafely | Implemented but not fully verified | Rendering is the frontend's part | Frontend |
| NFR-SEC-020 | Cross-site request forgery prevention | shared/security | AudienceCsrfTokenRepository, OriginCheckFilter | All state-changing | — | SecurityBoundaryIT.stateChangingRequestWithoutCsrfTokenIsRefused; SessionSecurityIT.theStorefrontCsrfTokenDoesNotWorkForTheDashboard; CheckoutIT.cartChangesNeedCsrfAndATrustedOrigin | Implemented and verified | Tests; HTTP acceptance CSRF and Origin checks (Task 20A) | — |
| NFR-SEC-021 | Safe file upload | catalog | ImageInspector, MediaService, RequestSizeLimitFilter | EP-MED-01 | product_media | MediaIT.theTypeComesFromTheContentNotTheNameOrDeclaredType, oversizedUploadsAreRefused; ImageInspectorTest | Implemented and verified | Tests | TGT-29 (proposed) |
| NFR-SEC-022 | Outbound request restriction | notification | Only the configured SMTP target. No user-supplied URL is fetched | — | — | — | Partially implemented | Code review. Network egress allowlist is deployment work | AWS deployment |
| NFR-SEC-023 | Automated abuse protection | identity, ordering, support, fulfillment | Throttle scopes | EP-AUT-02, EP-AUT-04, EP-CHK-03, EP-SPT-01, EP-PUP-02 | request_throttle | CheckoutIT.placementIsRateLimitedPerSource; SupportIT.theContactFormIsLimitedPerNetworkAddressAndInquiriesNeedSupportHandle; CustomerRecoveryIT.recoveryRequestsAreLimitedPerAddress; FulfillmentIT.wrongPickupCodesAreLimitedPerOrderAndPerStaffMember; CustomerIdentityIT.concurrentWrongPasswordsCannotExceedTheAccountLimit (Task 20A) | Implemented and verified | Tests; HTTP acceptance throttling checks (Task 20A). Trade-off of SR-03: in-flight attempts from one source count toward the source window (42 of 2,949 burst sign-ins from one address got 429 in the load test) | Engineering limits (F-15A-01) |
| NFR-SEC-024 | Error and information disclosure | shared/web | GlobalProblemHandler, ProblemErrorController | All | — | ProblemDetailsIT.unexpectedErrorRevealsNoInternalDetails | Implemented and verified | Tests | — |
| NFR-SEC-025 | Dependency vulnerability management | build | `.github/workflows/security.yml` (dependency review, CodeQL, gitleaks) | — | — | — | Implemented but not fully verified | Remote CI not run since Task 14. Task 20A: OSV scan of 188 Maven packages, 0 known advisories; Alpine base image 18 advisories, 0 after the Dockerfile fix; no committed secrets in the git history | CI/CD deferred by owner |
| NFR-SEC-026 | Secure configuration | shared/config | ProductionSafetyCheck, RequiredProductionSettings | — | — | ProductionSafetyCheckTest (12, including refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime, Task 20A); RequiredProductionSettingsTest (6); SecurityBoundaryIT.noDefaultUserOrGeneratedPasswordExists; HealthEndpointIT.otherActuatorEndpointsAreNotReachable | Implemented and verified | Tests. Task 20A container check: production start without settings fails listing every missing setting; info, env, metrics, prometheus, api-docs and swagger answer 401; security headers present | — |
| NFR-SEC-027 | Encryption in transit | shared/config | HTTPS origins and links required in production; Secure cookies | — | — | ProductionSafetyCheckTest.requiresHttpsOriginsAndLinks | Partially implemented | TLS termination and database TLS are deployment work | AWS deployment |
| NFR-SEC-028 | Protection at rest | shared/crypto | SecretBox (TOTP secrets, pickup codes, outbox secrets) | — | staff_account, pickup_authorization, notification | NotificationOutboxIT.secretsAreEncryptedAtRestDeliveredOnceAndThenErased | Partially implemented | Field encryption verified. Storage encryption is deployment work | AWS deployment |
| NFR-SEC-029 | Secret management | shared/config | Environment variables; gitleaks | — | — | RequiredProductionSettingsTest | Partially implemented | No lookup-key rotation (M1 §12; the data key has retired-key decryption). Task 20A (G-09): equal data and lookup keys refuse start-up | Secret store (deployment) |
| NFR-SEC-030 | Environment separation | shared/config | Profiles; development adapters refused in production | — | — | ProductionSafetyCheckTest.refusesDevelopmentProfilesAlongsideProduction, refusesTheDevelopmentMediaStorage, refusesTheDevelopmentMailProfile; refusesUnknownStorageSharedKeysAndTheMigrationRoleAtRuntime (Task 20A) | Partially implemented | Code safeguards verified; Task 20A adds G-02 (unknown storage value) and G-06 (migration user at runtime). Environments not provisioned | AWS deployment |
| NFR-SEC-031 | Production access control | — | — | — | — | — | Not implemented | Infrastructure | AWS deployment |
| NFR-SEC-032 | External integration security | notification | SMTP with required STARTTLS and authentication; S3 through the EC2 role (no keys), TLS-only bucket policy; production start-up refuses emulator settings | — | — | SmtpEmailSenderIT, S3MediaIT, ProductionSafetyCheckTest | Implemented but not fully verified | AWS-01; verified locally against emulators only | AWS-05, AWS-08; online payment deferred |
| NFR-SEC-033 | Guest verification security | — | — | EP-GST not built | — | — | Blocked by business policy | — | UBD-25 |
| NFR-SEC-034 | Pickup code security | fulfillment | PickupService, KeyedHash, SecretBox | EP-PUP-02 | pickup_authorization | FulfillmentIT.wrongPickupCodesAreLimitedPerOrderAndPerStaffMember, concurrentWrongCodesAreAllCounted; FulfillmentRulesTest.pickupCodesAreEightRandomDigitsShownInTwoGroups | Implemented and verified | Tests | TGT-20 (proposed) |

### 3.20 Privacy (NFR-PRV)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-PRV-001 | Data minimization | ordering, identity | Checkout collects name and phone only | EP-CHK-03 | order_address | OrderRulesTest.contactNeedsANameAndACambodianPhone | Implemented but not fully verified | Design property; no data review | — |
| NFR-PRV-002 | Purpose limitation | notification | Order messages only; no decision texts or notes in payloads | — | notification | AfterSalesTemplatesTest.destinationsAreMasked, theInquiryMessageNeedsNoPayload | Implemented but not fully verified | Tests plus the 19A smoke check | — |
| NFR-PRV-003 | Restricted and recorded access to personal information | access, audit | Permission gating | — | audit_record | NotificationAdminIT.supportSeesAMaskedLogAndResendsAFailedMessageOnce | Explicitly deferred (owner decision 2026-12-08, Task 20A) | Permission gating verified for existing data. Recording access to customer records needs EP-CUS (FR-ADM-004), deferred by the owner on 2026-12-08 | Owner scheduling of FR-ADM-004 |
| NFR-PRV-004 | Privacy-aware logging | audit, shared | Redaction; IDs only in logs | — | audit_record | RedactionTest; AuditIT.secretLookingValuesAreRedacted | Implemented and verified | Tests | — |
| NFR-PRV-005 | Account closure | identity | — | EP-ACC-08 not built | customer_account | — | Explicitly deferred (owner decision 2026-12-08, Task 20A) | See FR-ACC-013, deferred by the owner on 2026-12-08 | Owner scheduling; UBD-29 |
| NFR-PRV-006 | Closed-account email address | identity | Email stays unique (reserved) | — | customer_account | — | Blocked by business policy | PROJECT_STATUS §11 item 7 | BA-A03 |
| NFR-PRV-007 | Correction of personal information | identity | Self-service correction | EP-ACC-02; EP-CUS-03 not built | customer_account | CustomerIdentityIT.profileUpdateIsVersionedValidatedAndAudited | Explicitly deferred (owner decision 2026-12-08, Task 20A) | Self-service correction verified. Staff correction (EP-CUS-03, FR-ADM-004) deferred by the owner on 2026-12-08 | Owner scheduling of FR-ADM-004 |
| NFR-PRV-008 | Configurable retention and reduction | — | — | — | — | — | Blocked by business policy | — | UBD-29 |
| NFR-PRV-009 | Authorized export and deletion | — | — | — | — | — | Blocked by business policy | Legal obligations unconfirmed | UBD-29 |

### 3.21 Performance (NFR-PER)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-PER-001 | Response targets for performance-sensitive operations | all | Bounded, batched queries; indexes | — | — | CatalogAdminIT.listsAreBoundedAndBatched | Implemented but not fully verified | Synthetic report timing (19A §17.3). Task 20A load test on one laptop (not production capacity): anonymous browsing p95 27 ms, signed-in customers p95 18 ms, staff dashboards p95 19 ms | Load test environment |
| NFR-PER-002 | Separated measurement | — | — | — | — | — | Not implemented | No metrics export (19A §24) | Observability (deployment) |
| NFR-PER-004 | Efficient media delivery | catalog | Original served to the storefront image optimizer (EP-MED-04) | EP-MED-04 | product_media | MediaIT.theInternalOriginalIsServedOnlyForPublishedProducts | Partially implemented | Sizing is left to the frontend optimizer | Frontend |
| NFR-PER-005 | Reporting isolation | reporting | Read-only snapshot transaction, statement timeout, report views | EP-RPT-01 to EP-RPT-05 | report_* views | ReportingIT.reportsReadInAReadOnlyTransactionWithATimeout | Implemented but not fully verified | Mechanism verified. Isolation under load (AC-RPT-004) not tested | Load test |
| NFR-PER-006 | Payment provider time | — | — | — | — | — | Explicitly deferred | Online payment | Owner deferral |
| NFR-PER-007 | Error rate under load | — | — | — | — | — | Implemented but not fully verified | Task 20A load test on one laptop (not production capacity): 0 server errors in 220,509 requests over four scenarios | Load test environment (production-like) |

### 3.22 Scalability (NFR-SCL)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-SCL-001 | Growth without rule change | all | Settings and tables, no hard-coded volumes | — | — | — | Implemented but not fully verified | Design review | — |
| NFR-SCL-002 | Bounded data retrieval | shared/web | PageRequests, PageResponse; limits | All lists | — | CatalogAdminIT.listsAreBoundedAndBatched; InventoryIT.movementHistoryPagesWithACursor | Implemented and verified | Tests | — |
| NFR-SCL-003 | History growth | inventory, ordering, audit | Cursor paging; period indexes | EP-INV-03, EP-AUD-01 | inventory_movement, order_lifecycle_event, audit_record | InventoryIT.movementHistoryPagesWithACursor | Implemented but not fully verified | Volume behaviour not measured | Load test |
| NFR-SCL-004 | Instance independence | shared, notification | JDBC sessions; SKIP LOCKED claims; idempotent jobs | — | spring_session, notification | NotificationOutboxIT.concurrentWorkersClaimEachMessageOnce; ScheduledJobsIT.aSingleInstanceJobRunsOncePerTickAcrossInstances (Task 20A) | Implemented but not fully verified | Task 20A fixed F-19A-03: the two integrity checks claim each tick once across instances. Not tested with two running application instances; job status rows still mix instances (F-20A-10); hashing and denial-audit bounds are per instance | — |
| NFR-SCL-005 | Location as an explicit attribute | inventory | location_id on balances and movements | EP-INV-05 | inventory_location, inventory_balance | InventoryIT.thereIsExactlyOneActiveLocation | Implemented and verified | Tests | — |
| NFR-SCL-006 | Notification volume | notification | Batches of 20, lease, retry budget | — | notification | NotificationOutboxIT.concurrentWorkersClaimEachMessageOnce | Implemented but not fully verified | Volume not measured | Provider rate limits (F-19A-06) |

### 3.23 Availability (NFR-AVL)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-AVL-001 | Availability objective | — | — | — | — | — | Not implemented | Deployment target | AWS deployment |
| NFR-AVL-002 | Critical capability priority | notification, reporting | Outbox decouples messages; report timeout | — | — | NotificationOutboxIT.messagesAreQueuedOnlyInsideATransactionAndDisappearWithItsRollback; ReportingIT.reportsReadInAReadOnlyTransactionWithATimeout | Partially implemented | No load shedding or priority under load | Deployment |
| NFR-AVL-003 | Planned maintenance | — | — | — | — | — | Not implemented | Operations procedure | AWS deployment |
| NFR-AVL-004 | Graceful degradation | identity, catalog, notification | 503 for missing channel or storage; outbox queueing | — | — | CustomerIdentityIT.recoveryIsUnavailableWithoutADeliveryChannel; NotificationOutboxIT.failedDeliveriesAreRetriedThenGivenUpWithoutKeepingTheSecret | Implemented but not fully verified | No production dependencies yet | Providers |
| NFR-AVL-005 | Restart without repair | shared, notification | Flyway; leases; idempotent jobs | — | scheduled_job_status | NotificationAdminIT.aClaimThatRanOutAfterTheLastAttemptFailsAsInterrupted; ScheduledJobsIT.runsAreRecordedAndFailuresCounted | Implemented but not fully verified | No restart test | — |

### 3.24 Reliability (NFR-REL)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-REL-001 | Atomic order placement | ordering, inventory | OrderService (one transaction) | EP-CHK-03 | customer_order, inventory_reservation | CheckoutIT.aGuestPlacesADeliveryOrderAtomically, anOrderIsReservedInFullOrNotAtAll; FulfillmentIT.aFailureAfterConsumingOneReservationRollsBackTheWholeDispatch | Implemented and verified | Tests | — |
| NFR-REL-002 | Safe repetition | shared/idempotency | IdempotencyService | Creating endpoints | idempotency_record | CheckoutIT.theSameSubmissionCreatesOneOrder; StaffAdministrationIT.creatingStaffIsIdempotentAndGrantsNoRole | Implemented and verified | Tests | — |
| NFR-REL-003 | Knowable outcome after interruption | ordering | Idempotent replay returns the same order | EP-CHK-03 | idempotency_record | CheckoutIT.theSameSubmissionCreatesOneOrder; OrderPlacementCrashIT.aLostResponseAfterCommitIsRecoveredByResubmittingWithoutADuplicate, anInterruptionAtAnyStepLeavesNothingAndTheSameSubmissionThenSucceedsOnce, aKilledDatabaseSessionMidTransactionLeavesNothing | Implemented and verified | AWS-01 crash-point verification (AC-ORD-001). A JVM kill is represented by killing the database session; not a kill of the running process | — |
| NFR-REL-004 | Durable confirmation | ordering | Commit before response | EP-CHK-03 | customer_order | — | Implemented but not fully verified | Design property | — |
| NFR-REL-005 | Valid and consistent transitions | ordering, fulfillment, catalog | OrderStates, FulfillmentStates; conditional updates | — | — | OrderRulesTest.onlyApprovedTransitionsExist; FulfillmentRulesTest.deliveryFollowsSm05, pickupFollowsSm06; CatalogAdminIT.lifecycleFollowsSm01AndArchivedIsFinal | Implemented and verified | Tests | — |
| NFR-REL-006 | Cancellation and handover race | aftersales, fulfillment | Row locks in a fixed order | EP-CAN-03, EP-DLV-02 | — | AftersalesIT.cancellationAndDispatchOfTheSameOrderNeverBothSucceed; FulfillmentIT.releaseAndDispatchOfTheSameOrderNeverBothSucceed | Implemented and verified | Tests | — |
| NFR-REL-007 | Bounded external calls | notification | Development SMTP adapter only | — | — | — | Partially implemented | Production sender not built | F-19A-06 |
| NFR-REL-008 | Safe retries | notification | Retry budget, claim-safe outcomes | EP-NOT-02 | notification_attempt | NotificationAdminIT.failedAttemptsAreRecordedAndRetriedAtMostThreeTimes, concurrentResendsQueueTheMessageOnce; NotificationOutboxIT.aPermanentFailureIsNotRetried (Task 20A) | Partially implemented | Notification part verified. Payment part deferred by owner | Online payment |
| NFR-REL-009 | Duplicate and out-of-order provider messages | — | — | EP-PAY-02 not built | — | — | Explicitly deferred | Payment callbacks | Owner deferral |
| NFR-REL-010 | Delayed payment response | — | — | — | — | — | Explicitly deferred | Online payment | Owner deferral |
| NFR-REL-011 | Notification outage | notification | Outbox; retries; terminal FAILED | — | notification | NotificationOutboxIT.failedDeliveriesAreRetriedThenGivenUpWithoutKeepingTheSecret; NotificationOutboxIT.aPermanentFailureIsNotRetried (Task 20A) | Implemented and verified | Tests. Task 20A: a permanent transport failure ends FAILED after one attempt with the secret erased | — |
| NFR-REL-012 | Failure isolation | reporting, shared/jobs | Report timeouts; job recorder | — | scheduled_job_status | ReportingIT.reportsReadInAReadOnlyTransactionWithATimeout; ScheduledJobsIT.runsAreRecordedAndFailuresCounted | Implemented but not fully verified | No fault-injection test | — |
| NFR-REL-013 | External data validation | catalog | ImageInspector (uploads) | EP-MED-01 | — | ImageInspectorTest.refusesFilesWithAnImageSignatureThatDoNotDecode | Partially implemented | No provider data exists | Online payment deferred |

### 3.25 Data Integrity and Concurrency (NFR-INT)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-INT-001 | Inventory equation always holds | inventory | StockLedger; CHECK constraints; ledger check | EP-INV-04 | inventory_balance | InventoryIT; ledger check in the concurrency tests | Implemented and verified | Tests | — |
| NFR-INT-002 | No overselling under contention | inventory | Global lock order | EP-CHK-03, EP-INV-07 | inventory_balance | CheckoutIT.theLastUnitIsSoldOnceUnderConcurrentPlacement; InventoryIT.concurrentTransfersCannotOversell | Implemented and verified | Tests | — |
| NFR-INT-003 | One reservation per order line | inventory | UNIQUE (order_line_id) | — | inventory_reservation | CheckoutIT.concurrentDuplicateSubmissionsCreateOneOrder | Implemented and verified | Tests and constraint | — |
| NFR-INT-004 | Deduction and consumption once | fulfillment, inventory | Conditional consumption | EP-DLV-02, EP-PUP-03 | inventory_reservation | FulfillmentIT.twoStaffDispatchingTheSameOrderDeductOnce, twoCollectionsOfTheSameOrderDeductOnce | Implemented and verified | Tests | — |
| NFR-INT-005 | Terminal reservation states | inventory | Trigger | — | inventory_reservation | CheckoutIT.reservationsEndOnceByReleaseOrConsumption | Implemented and verified | Tests | — |
| NFR-INT-006 | Fulfillment stock integrity | fulfillment, aftersales, inventory | Deduction kept on failure; restore only by inspection | — | inventory_movement | FulfillmentIT.aFailedDeliveryKeepsTheDeductionAndIsRescheduledWithoutAnother; AftersalesIT.twoInspectionsOfTheSameItemRestoreOnce | Implemented and verified | Tests | — |
| NFR-INT-007 | Quantities agree with movements | inventory | Ledger check | EP-INV-04 | inventory_movement | InventoryIT.theMovementLedgerIsAppendOnly | Implemented and verified | Tests | — |
| NFR-INT-008 | Authorized movements only | inventory | Permissions; append-only grants | — | inventory_movement | InventoryIT.inventoryNeedsInventoryPermissions; FlywayMigrationIT.inventoryLedgerAndPriceHistoryAreAppendOnlyForTheRuntimeRole | Implemented and verified | Tests | — |
| NFR-INT-009 | Physical discrepancy handling | inventory | StockControlService | EP-REC-01 to EP-REC-04 | stock_count | InventoryIT.countsRecordDiscrepanciesWithoutChangingStock, reservedStockCannotBeAdjustedAwayAndTheRequestStaysApproved; InventoryExceptionIT | Implemented and verified | Tests. AWS-01: affected orders recorded as order exceptions (FR-INV-011) | — |
| NFR-INT-010 | Sales hold during discrepancy | inventory | StockControlService | EP-REC-05, EP-REC-06 | sales_hold | InventoryIT.aSalesHoldStopsSellingUntilLifted | Implemented and verified | Tests | — |
| NFR-INT-011 | Historical order preservation | ordering | Snapshot tables, append-only grants | — | order_line, order_address | CheckoutIT.orderSnapshotsAndHistoryCannotBeChangedOrDeleted; FlywayMigrationIT.orderSnapshotsAreAppendOnlyAndOrdersAreNeverDeletedByTheRuntimeRole | Implemented and verified | Tests | — |
| NFR-INT-012 | Record integrity | all | Constraints, foreign keys, optimistic versions | — | — | StaffAdministrationIT.concurrentEditsDoNotOverwriteEachOther; ConfigurationIT.aStaleVersionIsRefused; SupportIT.deletingAnInquiryRemovesItsNotesThroughTheForeignKey | Implemented and verified | Tests | — |
| NFR-INT-013 | Exact monetary values | shared/money | Money (decimal) | — | numeric columns | MoneyTest; OrderRulesTest.totalsAreExactWithoutRounding | Implemented and verified | Tests | — |
| NFR-INT-014 | No duplicate financial effect | ordering | Idempotent offline record | EP-ORD-11 | order_payment | FulfillmentIT (replay) | Partially implemented | Refunds deferred by owner | Refunds |
| NFR-INT-015 | Verified financial transitions | ordering | Full-amount check (AMOUNT_MISMATCH) | EP-ORD-11 | order_payment | FulfillmentIT (completion tests) | Partially implemented | Provider verification deferred | Online payment |
| NFR-INT-016 | Immutable financial and stock records | inventory, ordering, aftersales, fulfillment | Append-only grants and triggers | — | inventory_movement, sku_price_change, order_lifecycle_event | FlywayMigrationIT (append-only tests); AftersalesIT.afterSalesHistoryCannotBeRewrittenByTheApplication; FulfillmentIT.fulfillmentHistoryCannotBeRewrittenByTheApplication | Implemented and verified | Tests | — |

### 3.26 Backup and Recovery (NFR-REC)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-REC-001 | Database backup | — | — | — | — | — | Not implemented | Deployment phase | AWS deployment |
| NFR-REC-002 | Recovery time | — | — | — | — | — | Not implemented | Same | AWS deployment |
| NFR-REC-003 | Media recovery | — | S3 versioning and lifecycle (documented), orphan clean-up keeps referenced keys | — | — | S3MediaIT.orphanCleanUpRemovesOnlyUnreferencedApplicationObjects | Partially implemented | AWS-01 guide Sections 7 and 13; no restore on AWS yet | AWS-05 |
| NFR-REC-004 | Configuration recovery | configuration | Business settings and history stored in the database | EP-CFG-01 | business_setting | ConfigurationIT.aValidValueIsSavedVersionedAndAudited | Partially implemented | Settings recoverable with the database. Deployment definitions not in version control (no IaC, owner) | AWS deployment |
| NFR-REC-005 | Backup confidentiality and separation | — | — | — | — | — | Not implemented | Deployment phase | AWS deployment |
| NFR-REC-006 | Backup verification | — | — | — | — | — | Partially implemented | Task 20A rehearsal on disposable databases: per-table count and md5 fingerprints identical for 67 of 68 tables (`scheduled_job_status` changed after the dump). No production backups | AWS deployment |
| NFR-REC-007 | Restoration testing | — | — | — | — | — | Partially implemented | Task 20A restore rehearsal (local, disposable databases): pg_dump restored; 40 Flyway rows, 0 failed; ledger mismatches 0; grants preserved; the application started, validated the schema, and the audit-chain and ledger jobs succeeded. Not on AWS | AWS deployment |
| NFR-REC-008 | Recovery procedures | — | — | — | — | — | Not implemented | No runbook | AWS deployment |
| NFR-REC-009 | Authorized recovery | — | — | — | — | — | Not implemented | Same | AWS deployment |
| NFR-REC-010 | Reconciliation after restoration | — | — | — | — | — | Explicitly deferred | Payment reconciliation | Online payment, refunds |
| NFR-REC-011 | Operational and legal retention kept apart | — | — | — | — | — | Blocked by business policy | Legal retention undecided | UBD-29 |

### 3.27 Observability and Auditability (NFR-OBS)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-OBS-001 | Structured logging with correlation | shared/web | CorrelationIdFilter; structured logging in the production profile | — | — | CorrelationIdFilterTest; AuditIT.recordsCarryTheRequestCorrelationIdentifier | Implemented but not fully verified | The JSON log format is not tested | — |
| NFR-OBS-002 | Structured error reporting | shared/web, shared/jobs | Problem codes; job failure categories | — | scheduled_job_status | ProblemDetailsIT (7); ScheduledJobsIT.runsAreRecordedAndFailuresCounted | Implemented but not fully verified | No error-reporting service | Deployment |
| NFR-OBS-003 | Health visibility | shared/web | Actuator health and probes | /actuator/health | — | HealthEndpointIT (4) | Implemented and verified | Tests | — |
| NFR-OBS-004 | Performance and capacity metrics | — | — | — | — | — | Not implemented | No metrics export | Deployment |
| NFR-OBS-005 | Security event visibility | shared/security, audit | SecurityEventRecorder, AccessDeniedAuditRecorder | — | audit_record | AuditIT.aRolledBackActionLeavesNoAuditRecordButAnIndependentDenialStays; FulfillmentIT.wrongPickupCodesAreLimitedPerOrderAndPerStaffMember; AuditIT.refusedRequestsAreAuditedWithinABoundPerPrincipal (Task 20A) | Implemented and verified | Tests. Task 20A (SR-05): at most 10 ACCESS_DENIED records per principal per 10 minutes per instance; every request still refused | — |
| NFR-OBS-006 | Critical failure alerts | reporting, shared/jobs | SCHEDULED_JOBS_FAILING and NOTIFICATIONS_FAILED dashboard alerts | EP-RPT-05 | scheduled_job_status | ReportingIT.permissionsFollowTheOwnerDecisions | Partially implemented | Dashboard only; no external alerting | Deployment |
| NFR-OBS-007 | External dependency monitoring | notification | Attempt history and statistics | EP-NOT-01 | notification_attempt | NotificationAdminIT.failedAttemptsAreRecordedAndRetriedAtMostThreeTimes | Partially implemented | Email only. No response-time metrics | Providers |
| NFR-OBS-008 | Audit records distinct from technical logs | audit | Separate table and permission; hash chain | EP-AUD-01 | audit_record | AuditIT; AuditChainVerifier | Partially implemented | Audit retention missing (M1 §3.2) | UBD-29 |
| NFR-OBS-009 | Audit coverage | all | Audit calls in services | — | audit_record | ReportingIT.anExportIsCsvAndAudited; CatalogAdminIT.codeCorrectionNeedsAReasonAndKeepsTheOldCodeInTheAuditLog; StaffAdministrationIT.removingARoleAppliesAtOnceAndIsAudited | Implemented but not fully verified | No systematic coverage test across all listed actions | — |
| NFR-OBS-010 | Audit integrity and access | audit | Append-only grant; chain verifier | EP-AUD-01 | audit_record | FlywayMigrationIT.auditRecordIsAppendOnlyForTheRuntimeRole; AuditIT.theApplicationRoleCannotChangeOrRemoveRecords | Implemented and verified | Tests | — |
| NFR-OBS-011 | Audit traceability | audit | Correlation identifier on records | — | audit_record | AuditIT.recordsCarryTheRequestCorrelationIdentifier | Implemented and verified | Tests | — |

### 3.28 Maintainability (NFR-MNT)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-MNT-001 | Module responsibility boundaries | all | Spring Modulith modules | — | — | ModularityTest.moduleBoundariesAreRespected | Implemented and verified | Tests | — |
| NFR-MNT-002 | Business rule traceability | all | Requirement IDs in Javadoc | — | — | — | Implemented but not fully verified | Code review; coverage uneven | — |
| NFR-MNT-003 | Consistent conventions | build | Conventions documented | — | — | — | Implemented but not fully verified | No formatter or style check in `pom.xml` | — |
| NFR-MNT-004 | Controlled dependencies | build | Maven Enforcer; module verification | — | — | ModularityTest.moduleBoundariesAreRespected | Implemented and verified | Tests | — |
| NFR-MNT-005 | Database change discipline | shared/config | Flyway versioned migrations; schema validator | — | flyway history | FlywayMigrationIT (13) | Implemented and verified | Tests | — |
| NFR-MNT-006 | Compatible changes | shared/config | Additive migrations | — | — | DatabaseUpgradeIT (6 upgrades) | Implemented and verified | Tests. No upgrade test from a 19A database yet (19A §22 item 5) | — |
| NFR-MNT-007 | Documentation | docs | Task reports, API specification | — | — | — | Implemented but not fully verified | API catalogue not reconciled with the controllers (19A §22 item 7) | — |
| NFR-MNT-008 | Change traceability | — | Conventional commits | — | — | — | Partially implemented | Task 19A committed as `1650636`; Task 20A changes uncommitted at the time of writing | Commit |

### 3.29 Testability and Quality Assurance (NFR-TST)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-TST-001 | Testable without production | test | Testcontainers PostgreSQL; TestClock; Mailpit | — | — | PostgresIntegrationTest base; CommerceApplicationIT | Implemented and verified | Suite runs locally | — |
| NFR-TST-002 | Critical rule verification gate | build | Local `./mvnw verify` | — | — | Full suite | Partially implemented | No enforced CI gate | CI/CD deferred by owner |
| NFR-TST-003 | Test levels | test | Unit and integration | — | — | 73 test classes | Partially implemented | No end-to-end tests for Milestone 2 to 5 features | Frontend |
| NFR-TST-004 | Critical journey tests | test | HTTP-level journeys in the IT classes | — | — | FulfillmentIT.aDeliveryOrderIsPreparedDispatchedDeliveredAndCompleted; AftersalesIT.aReturnIsRequestedDecidedReceivedAndInspectedWithoutAnyRefund | Partially implemented | No browser journeys beyond Milestone 1 | Frontend |
| NFR-TST-005 | Authorization tests | test | Per-module permission tests | — | — | `…NeedTheirPermissions`, ReportingIT.permissionsFollowTheOwnerDecisions | Implemented and verified | Tests | — |
| NFR-TST-006 | Concurrency and integrity tests | test | Concurrency ITs | — | — | CheckoutIT, FulfillmentIT, AftersalesIT, InventoryIT, CatalogCheckoutConcurrencyIT | Implemented and verified | Tests | Payment cases deferred |
| NFR-TST-007 | Security testing | test | Security ITs | — | — | SecurityBoundaryIT, SessionSecurityIT, ProblemDetailsIT | Partially implemented | No dynamic scan or penetration test. Task 20A: HTTP acceptance security checks (124/124 overall) and dependency and image scans | Before launch |
| NFR-TST-008 | Performance testing | — | — | — | — | — | Partially implemented | Task 20A ran one load test on a laptop (backend, PostgreSQL in Docker and load generator on one machine); the load script is not in the repository. Not production-like | Load test environment |
| NFR-TST-009 | Regression testing | test | Full suite (389 at 19A; 397 at Task 20A) | — | — | All | Partially implemented | Local only; remote CI not run. Task 20A: `./mvnw -B -ntp verify` exit 0, 397 tests (117 unit, 280 integration), 0 failures (55 s) | CI/CD deferred by owner |
| NFR-TST-010 | Coverage as information, not a gate | — | — | — | — | — | Not implemented | No coverage tool in `pom.xml` | — |
| NFR-TST-011 | Release acceptance gate | — | — | — | — | — | Partially implemented | Task 20A collected backend acceptance evidence (regression, HTTP acceptance 124/124, load test, restore rehearsal, container checks, scans). Owner acceptance not given | Owner acceptance |

### 3.30 Usability, Localization, Deployability, Configuration, Resources (backend-applicable parts)

| ID | Requirement | Module | Implementation | API | Tables | Tests | Status | Evidence | Dependency |
|---|---|---|---|---|---|---|---|---|---|
| NFR-USA-003 | Understandable feedback | shared/web | Problem details with stable codes and field errors | All | — | ProblemDetailsIT.validationFailureListsFieldErrorsWithStableCodes | Implemented and verified | Tests (backend part) | Frontend |
| NFR-USA-005 | Duplicate action prevention | shared/idempotency | Idempotency keys; `If-Match` | Creating endpoints | idempotency_record | CheckoutIT.concurrentDuplicateSubmissionsCreateOneOrder; NotificationAdminIT.concurrentResendsQueueTheMessageOnce | Implemented and verified | Tests (backend part) | Frontend |
| NFR-USA-007 | Clear availability and status | inventory, ordering | IN_STOCK/OUT_OF_STOCK; separate order, payment and fulfillment states | EP-PRD-03, EP-ORD-02 | — | InventoryIT.stockMakesTheProductAvailableWithoutRevealingQuantities; CheckoutIT.customersSeeOnlyTheirOwnOrders | Implemented and verified | Tests (backend part) | Frontend wording |
| NFR-LOC-001 | Khmer and English rendering | notification, catalog | UTF-8 storage; km/en templates | — | — | AfterSalesTemplatesTest.everyAfterSalesMessageNamesTheOrderInBothLanguages | Implemented but not fully verified | Khmer drafts unreviewed (F-07) | Khmer review; frontend |
| NFR-LOC-003 | Bilingual content integrity | catalog | PublicationRules; `translationMissing` | EP-PRD-08 | *_translation | CatalogRulesTest.publicationNeedsContentInBothLanguagesAndASellableSku; PublicCatalogIT | Implemented and verified | Tests | — |
| NFR-LOC-004 | Consistent language switching and persistence | identity, ordering, notification | Account and order locale | EP-ACC-02 | customer_account, customer_order | AfterSalesMessagesIT.anApprovedReturnIsEmailedOnceInTheOrdersLanguage | Implemented and verified | Tests (backend part) | Frontend |
| NFR-LOC-005 | Localized messages and notifications | notification | MessageTemplates | — | notification | AfterSalesTemplatesTest; CancellationTemplateTest | Implemented but not fully verified | Khmer drafts unreviewed (F-07) | Khmer review |
| NFR-LOC-007 | Date and time presentation | reporting, shared | UTC instants; Asia/Phnom_Penh reporting zone | EP-RPT-* | — | ReportPeriodTest.daysAreReadInTheReportingZoneAsAHalfOpenInterval | Implemented and verified | Tests (backend part) | Frontend |
| NFR-LOC-008 | Externalized text | notification | Templates in a Java class (MessageTemplates) | — | — | — | Partially implemented | Backend message text sits in code, not in resource files | — |
| NFR-LOC-009 | Currency presentation deferred | — | USD only | — | — | — | Partially implemented | USD only, as required. KHR presentation open | UBD-09, UBD-54 |
| NFR-DEP-001 | Reproducible builds | build | Maven Wrapper, Enforcer, Dockerfiles | — | — | — | Implemented but not fully verified | Remote CI not run | CI/CD deferred by owner |
| NFR-DEP-002 | Local development environment | scripts | docker-compose.yml, scripts/dev.sh | — | — | — | Implemented but not fully verified | Used in 17A to 19A smoke tests | — |
| NFR-DEP-003 | Environment set | — | — | — | — | — | Not implemented | No test or production environment | AWS deployment |
| NFR-DEP-004 | Repeatable deployment | — | — | — | — | — | Explicitly deferred | Owner: manual deployment, no IaC, CI/CD deferred (DEVELOPMENT_PLAN §2.1) | Owner |
| NFR-DEP-005 | Migration verification in deployment | shared/config | Separate migration task; FlywaySchemaValidator | — | — | ProductionSafetyCheckTest.migrationRunsOnlyInTheMigrationTask; FlywayMigrationIT.hibernateNeverModifiesTheSchema | Partially implemented | Task 20A: the migration task (profiles production,migrate) applied 39 versioned migrations to a disposable database. Deployment pipeline missing | AWS deployment |
| NFR-DEP-006 | Health-checked release | shared/web | Liveness and readiness probes | /actuator/health | — | HealthEndpointIT.livenessAndReadinessProbesAreUp | Partially implemented | Task 20A: container HEALTHCHECK liveness; readiness 200; healthy in 6 s; graceful shutdown. No release process | AWS deployment |
| NFR-DEP-007 | Deployment failure recovery | — | — | — | — | — | Not implemented | — | AWS deployment |
| NFR-DEP-008 | Release authorization | — | — | — | — | — | Not implemented | — | Owner process |
| NFR-CFG-001 | Configurable business values | configuration | SettingDefinition, SettingsService | EP-CFG-01, EP-CFG-02 | business_setting | ConfigurationIT.aValidValueIsSavedVersionedAndAudited | Implemented and verified | Tests | Owner values |
| NFR-CFG-002 | No silent defaults for undecided policy | configuration, aftersales | Unset settings refuse dependent operations | EP-CFG-02 | business_setting | ConfigurationIT.theCodeAndTheDatabaseListTheSameKeysAndNoValueIsSeeded, settingsThatNeedABusinessDecisionCannotBeEdited; AftersalesIT.returnsAreRefusedUntilAReturnPeriodIsSet | Implemented and verified | Tests. Engineering limits are unapproved (F-15A-01) | F-15A-01 |
| NFR-CFG-003 | Validated and audited configuration | configuration | SettingValidator; audit | EP-CFG-02 | business_setting, audit_record | ConfigurationIT.invalidValuesAreRefusedWithFieldErrors; SettingValidatorTest | Implemented and verified | Tests | — |
| NFR-CFG-004 | Technical and business configuration separated | configuration | Settings defined in code; technical values in the environment | — | business_setting | ConfigurationIT.arbitraryKeysDoNotExist | Implemented and verified | Tests | — |
| NFR-RES-001 | Resource-conscious local development | scripts | Compose profiles | — | — | — | Implemented but not fully verified | Not measured | — |
| NFR-RES-002 | Correctness without optional components | all | PostgreSQL only; mail optional through the outbox | — | — | NotificationOutboxIT | Implemented but not fully verified | Design property | — |
| NFR-RES-003 | Bounded database use | reporting, shared | Statement timeouts; paging | — | — | ReportingIT.reportsReadInAReadOnlyTransactionWithATimeout | Implemented but not fully verified | Pool sizing not reviewed. Task 20A load test: at most 11 database connections (Hikari default 10 plus monitoring) | — |
| NFR-RES-004 | Media storage efficiency | catalog | One original; size limit; orphan cleanup | EP-MED-01 | product_media | MediaIT.oversizedUploadsAreRefused, orphanedObjectsAreRemovedAfterTheGracePeriod | Partially implemented | Sized versions are not stored by the backend | Frontend optimizer |
| NFR-RES-005 | Efficient background and external work | shared/jobs | Scheduled batches | — | scheduled_job_status | ScheduledJobsIT | Not implemented | Jobs poll on fixed intervals. Provider rate limits not handled (no provider) | Providers |
| NFR-RES-006 | Storage growth visibility | — | — | — | — | — | Not implemented | No storage metrics | Deployment |

## 4. Silently Omitted Requirements

### 4.1 Omitted Without Any Record

These requirements fall within a milestone whose backend was reported delivered. They are neither implemented, nor recorded as blocked or deferred, in the reports for that milestone.

| ID | Milestone (DEVELOPMENT_PLAN) | What is missing | Evidence | Related |
|---|---|---|---|---|
| — | — | None remaining. AWS-01 implemented the FR-INV-011 part (affected orders recorded as order exceptions) | InventoryExceptionIT | — |

**No longer silently omitted.** Version 1.0 listed three more requirements here. The project owner deferred them on 2026-12-08 (Task 20A); they are now "Explicitly deferred" (Section 5.2):

| ID | What is missing | Dependent rows, also counted as deferred |
|---|---|---|
| FR-ACC-013 | Customer and staff closure of an account (EP-ACC-08, EP-CUS-04). The CLOSED status exists in `customer_account`, but nothing sets it | NFR-PRV-005 |
| FR-ADM-004 | Customer search, details and corrections for staff (EP-CUS-01 to EP-CUS-03) | FR-ACC-005 (staff part), FR-STA-009, NFR-SEC-007 (customer reset, EP-CUS-05), NFR-PRV-003, NFR-PRV-007 |
| FR-NOT-007 | Customer in-app notification list and read marker (EP-ACC-09, EP-ACC-10) | — |

### 4.2 Recorded as Not Done, Without a Blocking Decision or an Owner Deferral

These are recorded as outstanding. No business decision blocks them, and the owner has not deferred them. They are open backlog, not deferrals.

| ID | Recorded where | State |
|---|---|---|
| FR-MIG-001 to FR-MIG-008 | 15A §1 and §11 | **Resolved in AWS-01.** Owner decision 2026-12-08: start with an empty database; FR-MIG-001 to 007 explicitly deferred, FR-MIG-008 met by manual entry |
| FR-STA-005 (sensitive-operation configuration, EP-ROL-06) | M1 §3.1 Partial | **Resolved in AWS-01.** Owner decision 2026-12-08: deferred; the fixed list of sensitive operations stays |
| NFR-REL-003 / AC-ORD-001 crash-point test | DEVELOPMENT_PLAN §4.5 | **Resolved in AWS-01.** OrderPlacementCrashIT (13 interruption points, killed database session, lost response) |
| S3 media adapter (FR-CAT-008 production storage) | 15A §11; F-15A-02 | **Resolved in AWS-01.** S3MediaStorage, verified against an S3-compatible emulator; Amazon S3 verification in AWS-05 |

## 5. Blocked and Deferred List

### 5.1 Blocked by Business Policy

| Requirement(s) | Decision needed | Interim behaviour |
|---|---|---|
| FR-ACC-002, FR-ACC-009, FR-ACC-010, FR-ACC-011, NFR-SEC-033; guest part of FR-STO-006 and FR-NOT-001 to FR-NOT-005 | UBD-25 (verification and notification channel) | No guest access or messages. Pickup only for signed-in customers |
| FR-NOT-008, NFR-SEC-032 | UBD-25; production email provider (F-19A-06) | Development Mailpit adapter only. Messages wait in the outbox |
| FR-STA-008 | BA-A02 (oversight arrangement) | Not built |
| FR-CHK-011, FR-DLV-014 | UBD-33, UBD-63 (estimates) | `estimate` is null |
| FR-CHK-016 | UBD-29 (terms) | `termsRequired` is false |
| FR-DLV-009 | UBD-19 (rescheduling limit) | Unlimited reschedules |
| FR-RET-006 | UBD-21, UBD-44 (refunds) | Paid orders refused with 409 (owner) |
| FR-ADM-011, NFR-PRV-008, NFR-PRV-009, NFR-REC-011, FR-MIG-009 | UBD-29 (retention, personal data); UBD-04 for FR-MIG-009 | Nothing is deleted or reduced |
| NFR-PRV-006 | BA-A03 (closed-account email reuse) | Email stays reserved |
| FR-LOC-007, FR-PAY-023 to FR-PAY-025, FR-PAY-027 | UBD-07 to UBD-10, UBD-54 (currency, rates) | USD only |
| FR-PAY-012, FR-PAY-015, FR-PAY-016 | UBD-19 remainder, UBD-10, UBD-11, UBD-23, UBD-46 | Full-amount offline record only |
| FR-PAY-013 | UBD-11, UBD-15, UBD-57 | None |
| FR-PAY-017 | UBD-22, UBD-23 | No tax applied |

**Implemented, but waiting for a business value** (counted as implemented; not usable until the value is set): FR-RET-007 and FR-RET-008 (`returns.period_days`, UBD-20; requests answer 409 until set); FR-CHK-009 and FR-DLV-001 (service areas, UBD-13); FR-CHK-010 and FR-PUP-002 (pickup location, UBD-32, UBD-33); FR-STO-007 and FR-SPT-002 (policy texts and contact channels); NFR-SEC-008 (second-factor scope); all proposed engineering limits (F-15A-01); Khmer message review (F-07).

### 5.2 Explicitly Deferred by the Project Owner

| Requirement(s) | Deferral | Source |
|---|---|---|
| FR-PAY-002 to FR-PAY-004, FR-PAY-007 to FR-PAY-010, FR-INV-019, FR-INV-023, NFR-PER-006, NFR-REL-009, NFR-REL-010 | Online payment | DEVELOPMENT_PLAN §2.1; 19A §12.4 |
| FR-MIG-001 to FR-MIG-007 | Data import, opening-count approval and migration report: the business starts with an empty database and enters data by hand | AWS-01 owner decision 2026-12-08 |
| FR-STA-005 (configuring which operations are sensitive, EP-ROL-06) | Fixed list in code and migrations stays | AWS-01 owner decision 2026-12-08 |
| FR-PAY-018 to FR-PAY-022, FR-NOT-006, NFR-REC-010 | Refunds | DEVELOPMENT_PLAN §4.7; 18A §13; PROJECT_STATUS §2 |
| FR-CAT-012 | Product reviews (UBD-38, UBD-62 remain open) | Task 18A §13 |
| Support threads, attachments, escalation (part of the support scope) | Contact form only | Task 18A §13 |
| NFR-DEP-004 (and the CI parts of NFR-SEC-025, NFR-TST-002, NFR-TST-009, NFR-DEP-001) | CI/CD; manual deployment without IaC | DEVELOPMENT_PLAN §2.1 |
| FR-ACC-013, NFR-PRV-005 | Account closure | Owner decision 2026-12-08 (Task 20A) |
| FR-ADM-004; staff part of FR-ACC-005, FR-STA-009, NFR-SEC-007, NFR-PRV-003, NFR-PRV-007 | Staff customer administration (EP-CUS-01 to EP-CUS-03, EP-CUS-05) | Owner decision 2026-12-08 (Task 20A) |
| FR-NOT-007 | In-app notifications (EP-ACC-09, EP-ACC-10) | Owner decision 2026-12-08 (Task 20A) |

**Release 2 items with no owner deferral** (classified "Not implemented"): FR-CAT-013, FR-SUP-006, FR-DLV-013.

## 6. Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-08 | Initial backend requirements traceability matrix for Task 20A. Not approved. |
| 1.2 | 2026-12-08 | AWS-01. FR-INV-011 and NFR-REL-003 implemented and verified (InventoryExceptionIT, OrderPlacementCrashIT); FR-MIG-001 to FR-MIG-007 and FR-STA-005 explicitly deferred (owner decisions 2026-12-08); FR-MIG-008 verified (manual entry); FR-CAT-008, FR-NOT-008, NFR-SEC-032, NFR-REC-003, FR-CHK-019, NFR-INT-009 updated for the S3 and SMTP adapters. Final regression 422 tests (119 unit, 303 integration). Summary counts recomputed by script from the rows. Not approved. |
| 1.1 | 2026-12-08 | Task 20A results. FR-ACC-013, FR-ADM-004, FR-NOT-007 and the dependent FR-ACC-005, FR-STA-009, NFR-SEC-007, NFR-PRV-003, NFR-PRV-005, NFR-PRV-007 changed from "Not implemented" or "Partially implemented" to "Explicitly deferred (owner decision 2026-12-08)". New test evidence for the security fixes (SR-01 to SR-05, SR-08), the role assignability decision, single-run integrity jobs and production configuration checks. Load test, restore rehearsal, container checks and the final regression (397 tests) added to the performance, recovery, deployment and testing rows. FR-MIG-001 to FR-MIG-008, FR-STA-005, the FR-INV-011 part and AC-ORD-001 unchanged (not implemented, no owner decision). Summary counts recomputed by script from the rows. Not approved. |
