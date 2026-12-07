# Milestone 1 Acceptance Report

## Document Control

| Field | Value |
|---|---|
| Document ID | DEV-003 |
| Title | Milestone 1 — Platform Foundation: Acceptance Report |
| Version | 1.0 |
| Status | Draft — For Human Milestone Acceptance |
| Date | 2026-12-07 |
| Scope | Task 14 (commit `28b7e00`) and the Task 14.1 verification and remediation (uncommitted at the time of writing) |
| Sources | DEVELOPMENT_PLAN.md Section 4.2 (Milestone 1 scope), FUNCTIONAL_REQUIREMENTS.md, NON_FUNCTIONAL_REQUIREMENTS.md, ACCEPTANCE_CRITERIA.md, SECURITY_ARCHITECTURE.md Section 15, API_SPECIFICATION.md Section 7A, DATA_DICTIONARY.md Section 6.1, TESTING_STRATEGY.md Section 9A |
| Approval | Not accepted. This report recommends a decision; acceptance is a human decision that has not been made. |

## 1. Executive Summary

Milestone 1 delivers the platform foundation: customer accounts, staff accounts with a second factor, roles and permissions, independent approval of access changes, an append-only audit log, typed business settings, a notification outbox, and the storefront and dashboard screens for them. It contains no catalog, inventory, cart, checkout, order, or payment function.

Every executable check passed on the final working tree (Section 11 lists the commands): 190 backend tests, 150 frontend tests, 44 end-to-end tests (1 skipped by design), container builds and health checks, production start-up safeguards, workflow linting, dependency and secret scans. The four GitHub Actions workflows passed on commit `28b7e00`.

Task 14.1 found and fixed two defects (rate-limit blocks were not recorded as security events, NFR-SEC-005; a development profile next to `production` was refused only after Flyway had started, so a misconfigured start could have migrated the database first) and closed four test gaps (staff sign-in enumeration and throttling, staff idle expiry, second-factor secret and recovery-code storage). No critical or high-severity security defect is open.

**Recommendation: accept Milestone 1 as the platform foundation for development**, with the conditions in Section 13. Milestone 1 is not production-ready: the staff second-factor policy, the notification channel, the Khmer review, and other business decisions remain open, and are recorded as such.

## 2. Implementation Coverage

| Area | Delivered | Evidence |
|---|---|---|
| Customer identity | Registration (neutral answer, no enumeration), sign-in, sign-out, profile, password change, recovery through one-time links | `identity` module; `CustomerIdentityIT`, `CustomerRecoveryIT`; E2E `01-customer` |
| Staff identity | Bootstrap command for the first Business Owner and Administrator; one-time setup links; TOTP second factor with 10 single-use recovery codes; staged sign-in (`SECOND_FACTOR`, `ENROLLMENT`, `FULL`) | `identity`, `access`; `StaffIdentityIT`, `BootstrapCommandIT`; E2E `02-staff` |
| Sessions | Spring Session JDBC; separate storefront and dashboard cookies; idle and absolute limits; rotation at sign-in and stage change; server-side revocation | `shared/security`; `SessionSecurityIT`, `AudienceSessionIdResolverTest` |
| Roles and permissions | Permission catalogue, reference roles, multiple roles per person, server-side enforcement, role creation (empty) and widening through approval | `access`; `StaffAdministrationIT`, `ApprovalIT` |
| Staff management | Create, edit, deactivate, reactivate, end sessions, issue setup links, request role changes and second-factor resets | `StaffAdministrationIT`; E2E `02-staff`, `04-security` |
| Approval | Request, decision, execution, withdrawal for `ACCESS_GRANT` and `STAFF_MFA_RESET`; separation of people; proposal hash; stale and concurrent execution protection | `approval`; `ApprovalIT`; E2E `03-approval` |
| Audit | Append-only, hash-chained, redacted records; reviewer cannot see own actions; nightly chain verification | `audit`; `AuditIT`, `RedactionTest`, `FlywayMigrationIT` |
| Configuration | Settings defined in code with value schemas; versioned, validated, audited; undecided policy refused | `configuration`; `ConfigurationIT`, `SettingValidatorTest` |
| Notification | Transactional outbox, encrypted one-time secrets erased after delivery, retries, single claim per message; Mailpit adapter in development only | `notification`; `NotificationOutboxIT` |
| Storefront screens | Home, register, sign in, account, account recovery; Khmer default and English | `apps/storefront`; E2E `01-customer`, `storefront` |
| Dashboard screens | Sign in, second factor, enrolment, credential setup, overview, staff list, detail, new staff, roles, role detail, approvals, approval detail, audit, audit record, settings, setting detail, own account | `apps/admin`; E2E `02-staff`, `03-approval`, `04-security` |
| API | 47 endpoints (37 from the catalogue, 10 added) | API_SPECIFICATION.md Section 7A |

## 3. Requirements Traceability

Scope: the requirements and acceptance criteria assigned to Milestone 1 in DEVELOPMENT_PLAN.md Section 4.2. Priorities are unchanged. Status values: **Verified** (implemented and verified by an automated test), **Unverified** (implemented, no automated test), **Partial** (part of the requirement is in Milestone 1 scope or built), **Deferred** (by the approved plan to a later milestone), **Blocked** (by a business decision).

### 3.1 Functional Requirements

| Requirement | Status | Evidence and notes |
|---|---|---|
| FR-ACC-001 Customer registration | Verified | `CustomerIdentityIT.registrationCreatesAnAccount…`, `duplicateRegistrationAnswersExactlyLikeANewOne…`, `concurrentRegistrationsOfOneAddressCreateOneAccount`; E2E `01-customer` |
| FR-ACC-003 Sign-in and sign-out | Verified | `CustomerIdentityIT.signInStartsANewServerSession…`, `signOutDeletesTheServerSession…`; E2E `01-customer`, `04-security` |
| FR-STA-001 Individual staff accounts, inactive sessions end | Verified | `StaffIdentityIT`; `SessionSecurityIT.staffSessionsEndAfterTheirShorterIdlePeriod` (added in 14.1) |
| FR-STA-002 Staff account lifecycle | Verified | `StaffAdministrationIT.deactivationEndsSessionsAndBlocksSignIn`, `creatingStaffIsIdempotent…`; E2E `02-staff` |
| FR-STA-003 Access approval | Verified | `ApprovalIT.aGrantTakesEffectOnlyAfterAnIndependentApprovalAndExecution`; E2E `02-staff`, `03-approval`. The approver is the holder of `ACCESS_APPROVE` (Business Owner role); who the business appoints is its decision |
| FR-STA-004 Multiple roles | Verified | `StaffAdministrationIT.permissionsAreTheUnionOfAllRoles`; E2E `03-approval` (Kosal holds two roles) |
| FR-STA-005 Configurable roles and sensitive operations | Partial | Role creation and permission changes (widening through approval) are built. Changing which operations are sensitive (EP-ROL-06, approval-policy change) is not built; policies are the migration rows |
| FR-STA-006 Permission enforcement | Verified | `StaffAdministrationIT.operationsWithoutThePermissionAreRefused`, `AuditIT.aRolledBackActionLeavesNoAuditRecordButAnIndependentDenialStays`; E2E `04-security` |
| FR-STA-007 Sensitive operation approval and separation | Verified for Milestone 1 operations | `ApprovalIT` (15 tests). Further sensitive operations (adjustments, refunds, price changes) use the same mechanism in their milestones |
| FR-STA-008 Oversight arrangement | Blocked | Conditional on BA-A02; not built |
| FR-STA-009 Restricted personal and financial information | Partial | Permissions exist (`CUSTOMER_VIEW`, financial groups); no dashboard function shows customer or financial data yet |
| FR-STA-010 Administrative audit record | Verified | `AuditIT`; actor, action, resource, time, previous and new values, reason |
| FR-STA-011 Reasons for sensitive actions | Partial | Reasons are required for deactivation, session revocation, setup links, role changes, rejection; the listed actions (adjustments, cancellations, refunds, price changes) come in later milestones |
| FR-STA-012 Audit records limit exposure | Verified | `RedactionTest`, `AuditIT.secretLookingValuesAreRedacted` |
| FR-ADM-001 Dashboard access | Verified | `SecurityBoundaryIT`; E2E `04-security` (pages and APIs refuse visitors) |
| FR-ADM-005 Business settings | Verified | `ConfigurationIT` |
| FR-ADM-009 Audit review | Verified | `AuditIT.reviewersSeeOthersRecordsButNeverTheirOwn`; filters by period, person, action (API_SPECIFICATION.md 7A.1) |
| FR-LOC-001 Khmer and English storefront | Verified (functional); linguistic review pending | E2E `storefront` (Khmer first, font rendering); all strings in both catalogs (`messages.test.ts`). Khmer text is a draft (`messages/REVIEW.md`) |
| FR-LOC-002 Language switching | Verified | E2E `storefront`, `01-customer` (page, query, anchor kept; tokens dropped); `SiteHeader.test.tsx`. Cart and checkout do not exist yet |
| FR-LOC-009 English dashboard ready for localization | Verified | All dashboard text in `apps/admin/messages/en.json` through next-intl |

### 3.2 Non-Functional Requirements

| Requirement | Status | Evidence and notes |
|---|---|---|
| NFR-SEC-001 Adaptive password hashing | Verified | Argon2id with parameters stored in the hash and upgraded on sign-in; `PasswordHashingTest` (verification median 20.4 ms in the final run, 21.0 ms and 21.9 ms in earlier runs; development computer, Apple silicon) |
| NFR-SEC-002 Password rules | Verified | `PasswordPolicyTest`, `CustomerIdentityIT.passwordRulesAreEnforced…`. The blocklist is a local common-password list; no breached-password service is used (none approved) |
| NFR-SEC-003 Credential confidentiality | Verified for Milestone 1 flows | Tokens only in URL fragments; `NotificationOutboxIT.secretsAreEncryptedAtRest…`; log scan in Section 4 |
| NFR-SEC-004 Enumeration prevention | Verified | `CustomerIdentityIT.wrongPasswordAndUnknownAddressFailIdentically`, `duplicateRegistration…`, `CustomerRecoveryIT.requestsForUnknownAddressesLookTheSame…`; staff: `StaffIdentityIT.staffSignInFailuresRevealNothing…` (added in 14.1). Guest verification is Milestone 4 |
| NFR-SEC-005 Sign-in abuse protection | Verified (fixed in 14.1) | Delays per account and per source, never a permanent lock; blocks are now recorded as `REQUEST_THROTTLE_BLOCKED` security events (Section 10, T14.1-D01) |
| NFR-SEC-006 Account recovery security | Verified | `CustomerRecoveryIT` (single use, expiry, replacement, all sessions end) |
| NFR-SEC-007 Compromised account handling | Partial | Staff: deactivation and session revocation with immediate effect (verified). Customer: staff-initiated session end and forced reset (EP-CUS-05) belong to customer administration, not built |
| NFR-SEC-008 Stronger staff authentication | Verified; policy Blocked | TOTP for staff holding sensitive permissions (`StaffIdentityIT`). Whether it is mandatory for all staff or only sensitive groups is a pending decision; `APP_STAFF_SECOND_FACTOR` must be set explicitly in production |
| NFR-SEC-009 Session identifier protection | Verified | `SessionSecurityIT` (host-only, Secure, HttpOnly, not stored in the clear, rotated); `StaffIdentityIT` (rotation at stage change) |
| NFR-SEC-010 Customer session expiry | Verified | `SessionSecurityIT.anIdleSessionExpires`, `aSessionEndsAtItsAbsoluteLifetime…` |
| NFR-SEC-011 Staff session expiry | Verified | `SessionSecurityIT.staffSessionsEndAfterTheirShorterIdlePeriod` (added in 14.1), `staffSessionsEndAfterTheirShorterAbsoluteLifetime` |
| NFR-SEC-012 Session revocation | Verified | `CustomerIdentityIT.passwordChangeNeedsTheCurrentPasswordAndEndsOtherSessions`, `StaffAdministrationIT.aPermissionRemovedMidSession…`, `revokingSessionsEndsThemAll`; E2E `04-security` |
| NFR-SEC-013 Deny by default | Verified | `SecurityBoundaryIT.authenticatedRequestToEndpointWithoutRuleIsRefused` |
| NFR-SEC-014 Server-side enforcement | Verified | Direct API calls in `StaffAdministrationIT` and E2E `04-security` |
| NFR-SEC-015 Object-level authorization | Verified for Milestone 1 records | Customers reach only their own account (no identifier in the path); staff records need `STAFF_MANAGE`. Orders, addresses, inquiries, returns come later |
| NFR-SEC-016 Privilege escalation prevention | Verified | `ApprovalIT.nobodyDecidesOrExecutesAChangeToTheirOwnAccess`, `StaffAdministrationIT.nobodyDisablesOrChangesTheirOwnAccess` |
| NFR-SEC-017 Independent approval enforcement | Verified | `ApprovalIT.holdingSeveralRolesDoesNotLetAPersonApprove…`, `thereIsNoEndpointThatExecutesAnArbitraryOperation`; E2E `03-approval` |
| NFR-OBS-008 Audit separate from logs | Partial | Separate table and permission; integrity chain. Retention is not implemented because no retention period is approved |
| NFR-OBS-009 Audit coverage | Partial (as planned) | Staff permission changes, staff lifecycle, sign-in events, settings, approvals. The other listed actions belong to later milestones |
| NFR-OBS-010 Audit integrity and access | Verified | `FlywayMigrationIT.auditRecordIsAppendOnlyForTheRuntimeRole`, `AuditIT.theApplicationRoleCannotChangeOrRemoveRecords`, chain verifier. Not tamper-proof against a database administrator |
| NFR-OBS-011 Audit traceability | Verified | `AuditIT.recordsCarryTheRequestCorrelationIdentifier` |
| NFR-CFG-001 Configurable business values | Partial (as planned) | Settings framework and the Milestone 1 keys; values for later features arrive with them |
| NFR-CFG-002 No silent defaults | Verified for Milestone 1 | No value is seeded (`ConfigurationIT.theCodeAndTheDatabaseListTheSameKeysAndNoValueIsSeeded`); `delivery.pricing` is `UNDECIDED` and refuses changes. The dependent operation (checkout) does not exist yet |
| NFR-CFG-003 Validated and audited configuration | Verified | `ConfigurationIT.aValidValueIsSavedVersionedAndAudited`, `invalidValuesAreRefusedWithFieldErrors` |
| NFR-CFG-004 Technical and business configuration separated | Verified | `ConfigurationIT.arbitraryKeysDoNotExist`; technical settings only in environment variables |

### 3.3 Acceptance Criteria

| Criterion | Status | Evidence and notes |
|---|---|---|
| AC-SEC-001 | Verified | `CustomerIdentityIT.duplicateRegistrationAnswersExactlyLikeANewOneAndCreatesNothing` |
| AC-SEC-002 | Verified | `CustomerIdentityIT.registrationCreatesAnAccountWithAnArgon2idHash…`, `PasswordHashingTest` |
| AC-SEC-003 | Verified | `PasswordPolicyTest`; pasting allowed (no paste blocking in the forms) |
| AC-SEC-004 | Verified | `CustomerIdentityIT.repeatedSignInFailuresAreDelayed…`, `StaffIdentityIT.staffSignInFailuresRevealNothing…` |
| AC-SEC-007 | Verified | `SessionSecurityIT.staffSessionsEndAfterTheirShorterIdlePeriod` (added in 14.1) |
| AC-SEC-008 | Deferred | Names stock adjustment, refund, and price change requests, which do not exist before Milestones 2 and 6. Deny-by-default for unknown operations is verified (NFR-SEC-013) |
| AC-SEC-010 | Verified for access grants; Deferred for stock adjustments | The same rule is verified with `ACCESS_GRANT` (`ApprovalIT`, E2E `03-approval`); the stock-adjustment case is Milestone 2 |
| AC-SEC-011 | Verified | `ApprovalIT.nobodyDecidesOrExecutesAChangeToTheirOwnAccess`; refusals are audited |
| AC-SEC-012 | Verified | `StaffAdministrationIT.deactivationEndsSessionsAndBlocksSignIn` |
| AC-SEC-017 | Verified; policy Blocked | Applies "when enabled"; `StaffIdentityIT.enrolledStaffReceiveNoPermissionUntilTheSecondFactorSucceeds` |
| AC-SEC-018 | Partial | Sign-in and recovery covered (log scan in Section 4; outbox erases secrets). Guest verification and pickup are later milestones; analytics and error reporting are not configured |
| AC-AUD-001 | Partial (as planned) | Milestone 1 actions audited; others arrive with their milestones |
| AC-AUD-002 | Verified | `AuditIT.theApplicationRoleCannotChangeOrRemoveRecords`; viewing needs `AUDIT_VIEW` (`StaffAdministrationIT`) |
| AC-AUD-003 | Verified | Approval detail shows requester, approver, executor, times, and reasons (`ApprovalIT`; dashboard approval detail page) |
| AC-AUD-004 | Verified (completed in 14.1) | Failed sign-ins, denials, and now throttle blocks are recorded with the request correlation identifier |
| AC-CFG-002 | Partial | The undecided value cannot be set; the dependent operation (checkout pricing) is Milestone 3 and 4 |
| AC-LOC-001 | Verified for Milestone 1 pages | E2E `storefront` and `01-customer`; the checkout part is later |
| AC-LOC-006 | Verified | Dashboard fully in English; text in message catalogs |

## 4. Security Verification

| Control | Implementation | Tests | Result |
|---|---|---|---|
| Customer and staff session isolation | Separate cookies, CSRF tokens, principal realms | `AudienceSessionIdResolverTest`, `StaffIdentityIT.oneBrowserKeepsSeparateCustomerAndStaffSessions`, `customerAndStaffCredentialsBelongToSeparateRealms`, `SessionSecurityIT.theStorefrontCsrfTokenDoesNotWorkForTheDashboard`; E2E `04-security` | Pass |
| Session fixation | New identifier at sign-in and every stage change | `SessionSecurityIT.signInIssuesANewSessionIdentifier`, `CustomerIdentityIT.signInStartsANewServerSession…`, `StaffIdentityIT` (cookie changes after second factor) | Pass |
| Session expiry and revocation | Idle and absolute limits; sign-out, password change, deactivation, role removal | `SessionSecurityIT` (5 tests), `StaffAdministrationIT`, `CustomerIdentityIT`; E2E `04-security` | Pass |
| CSRF and origin | Cookie-to-header token per audience; allowed-origin list | `SecurityBoundaryIT`, `SessionSecurityIT`, `csrf.test.ts`; E2E `04-security`, `backend.spec` | Pass |
| Password hashing and policy | Argon2id; 15 to 256 code points, NFC, common list, no account details | `PasswordHashingTest`, `PasswordPolicyTest` | Pass |
| Enumeration resistance | Identical answers and equal work for unknown accounts | Section 3.2 NFR-SEC-004 | Pass |
| Rate limiting | Database counters per account and per source; security event per block | `CustomerIdentityIT`, `CustomerRecoveryIT.recoveryRequestsAreLimitedPerAddress`, `StaffIdentityIT.secondFactorAttemptsAreLimited`, `staffSignInFailuresRevealNothing…` | Pass (defect D01 fixed) |
| Second-factor secret protection and replay | AES-256-GCM at rest under `APP_DATA_KEY`; time step accepted once | `StaffIdentityIT.aCodeIsAcceptedOnlyOnce`, enrolment test (stored ciphertext assertions added in 14.1), `TotpTest` | Pass |
| Recovery codes single use | Argon2id hashes, consumed on use | `StaffIdentityIT.recoveryCodesWorkOnceAndRegenerationReplacesThem` (storage assertions added in 14.1) | Pass |
| Staff permission enforcement | Service-layer checks | `StaffAdministrationIT`, `ConfigurationIT.staffWithoutThePermissionCannotReadOrChangeSettings` | Pass |
| Privilege escalation | Own-access changes refused; last privileged holder kept | `ApprovalIT`, `StaffAdministrationIT.theLastActiveHolderOfAccessApprovalCannotBeDisabled` | Pass |
| Independent approval | Person comparison at each step | `ApprovalIT` | Pass |
| Concurrent approval execution | Conditional state update | `ApprovalIT.concurrentExecutionsExecuteOnce`; E2E `03-approval` (second execution refused) | Pass |
| Approval payload integrity | SHA-256 of canonical proposal re-checked | `ApprovalIT.aTamperedProposalIsNotExecuted`, `aRoleChangedAfterTheRequestMakesTheApprovalStale…` | Pass |
| Audit immutability and redaction | No update or delete for the runtime role; hash chain; redaction | `FlywayMigrationIT`, `AuditIT`, `RedactionTest` | Pass |
| Production safeguards | Start-up refuses missing or unsafe settings | `ProductionSafetyCheckTest`, `RequiredProductionSettingsTest`; container checks in Section 11 | Pass |
| Notification outbox | Transactional, encrypted secrets, single claim, retries | `NotificationOutboxIT` | Pass |
| Frontend CSP and protected routes | Nonce CSP from the proxy; server-side guard per page | `csp.test.ts`, `proxy.test.ts`, `AdminShell.test.tsx`; E2E `04-security`, `admin.spec` | Pass |
| Sensitive values in logs | Not logged | Service logs of the full E2E run searched for passwords, tokens, secrets, provisioning URIs, cookies: 0 matches; production container log searched for key and password values: 0 matches | Pass |

Not done: dynamic scanning (OWASP ZAP), manual ASVS review, and penetration testing (planned before launch, TESTING_STRATEGY.md Section 3).

## 5. Database Verification

| Check | Result |
|---|---|
| Migrations | Task 14 added `V202612071000` to `V202612071070` (8 files); Task 13 migrations unchanged (`FlywayMigrationIT.baselineMigrationsAreAppliedAndValid` checks the exact list) |
| Clean installation | `FlywayMigrationIT` on an empty PostgreSQL 18 container; every E2E run on a fresh `commerce_e2e` database |
| Upgrade from Task 13 | `DatabaseUpgradeIT.aTask13DatabaseUpgradesInPlace` (data kept, no migration re-run, no account created) |
| Runtime privileges | `FlywayMigrationIT`: runtime role cannot change the schema, rewrite migration history, update or delete audit records, or change the permission catalogue |
| Query plans (synthetic volume, rolled back) | 2,000 staff, 500,000 audit records, 50,000 sessions: staff directory page 0.3 ms and search 1.0 ms (sequential scan and top-N sort; no index needed at this size); audit newest page 0.02 ms and cursor page 0.06 ms (backward index scan); resource history 0.15 ms (composite index); session lookup 0.1 ms (unique index); sessions of one person 0.03 ms (index) |

## 6. Backend Test Results

Command: `cd backend && ./mvnw -B -ntp verify` (Java 21.0.13, PostgreSQL 18.7 through Testcontainers).

| Suite | Tests | Failures | Errors | Skipped |
|---|---|---|---|---|
| Unit (Surefire) | 61 | 0 | 0 | 0 |
| Integration (Failsafe, PostgreSQL) | 129 | 0 | 0 | 0 |
| Module verification | Included (`ModularityTest`) | 0 | — | — |

Result: BUILD SUCCESS, exit 0 (final run inside `scripts/dev.sh verify`). Task 14.1 added two integration tests and one unit test, and strengthened one integration test (Section 10). Error lines in the log come from tests that exercise refusals and delivery failures with fictitious values.

## 7. Frontend Test Results

Command: `cd frontend && pnpm format:check && pnpm lint && pnpm typecheck && pnpm test`.

| Package | Tests |
|---|---|
| tokens | 9 |
| validation | 3 |
| api-client | 20 |
| ui | 18 |
| storefront | 43 |
| admin | 57 |
| **Total** | **150, 0 failures** |

Formatting, ESLint (zero warnings allowed), and TypeScript: exit 0. Both production builds: exit 0.

## 8. End-to-End Test Results

Command: `scripts/e2e-stack.sh` (also run by `scripts/dev.sh verify` and the `End-to-end` workflow).

| Project | Passed | Failed | Skipped |
|---|---|---|---|
| desktop-chromium (smoke and full-stack) | 31 | 0 | 0 |
| mobile-chromium (smoke only) | 13 | 0 | 1 |
| **Total** | **44** | **0** | **1** |

The skipped test is the keyboard skip-link test on mobile (`storefront.spec.ts`, "Keyboard navigation is checked on desktop"), skipped by design since Task 13. No test skips because a service is missing: the global setup fails the run instead.

Full-stack journeys are listed in TESTING_STRATEGY.md Section 9A. While stabilizing the suite, the end-to-end tests found three application defects, fixed in Task 14: empty 202 responses rejected by the API client, a contrast failure in the dashboard sidebar, and recovery links ignored when opened on an already open recovery page.

## 9. Task 13 Findings Closure

The findings are those recorded in the Task 14 brief, Section 6 (review of Task 13).

| ID | Original finding | Status | Evidence | Source files | Tests | Remaining limitations |
|---|---|---|---|---|---|---|
| F-01 | No Content Security Policy for the Next.js applications; security headers needed | Resolved | Nonce-based CSP per request with `strict-dynamic`, no `unsafe-eval` in production; frame, form, base, object restrictions; nosniff, Referrer-Policy, frame protection, Permissions-Policy; HSTS over HTTPS | `frontend/packages/config/security/csp.ts`, `apps/*/src/proxy.ts` | `csp.test.ts`, `proxy.test.ts`; E2E `04-security` "production builds send a nonce-based Content Security Policy…"; container check (Section 11) | `style-src-attr 'unsafe-inline'`; pages rendered per request; static storefront root not-found page (SECURITY_ARCHITECTURE.md 15.5) |
| F-02 | Remote CI never executed; workflows must run the real suites | Resolved | Backend, Frontend, Security, End-to-end workflows passed on GitHub for `28b7e00` | `.github/workflows/*.yml` | Runs 47852339287, 47852339566, 47852339296, 47852339507 | Dependency review runs on pull requests only; Task 14.1 changes not yet run remotely |
| F-03 | Backend-dependent E2E tests skipped silently when the backend was absent | Resolved | Global setup fails the run without backend, Mailpit, or credentials; fresh database and real services per run | `frontend/e2e/global-setup.ts`, `scripts/e2e-stack.sh` | E2E suite (0 service-related skips) | None |
| F-04 | Staff second factor missing | Resolved (capability); policy open | TOTP enrolment, verification, replay protection, recovery codes, reset through approval; explicit policy required in production | `access/internal/SecondFactorService.java`, `identity/internal/StaffAuthenticationService.java` | `StaffIdentityIT`, `ApprovalIT.secondFactorResetNeedsApproval…`, `TotpTest`; E2E `02-staff` | Mandatory scope (NFR-SEC-008) awaits business approval |
| F-05 | Language switch lost query parameters and fragment | Resolved | Keeps path, safe query values, in-page anchor; drops token-like values; same-site only | `apps/storefront/src/components/LanguageSwitcher.tsx` | `SiteHeader.test.tsx`; E2E `01-customer`, `storefront` | None |
| F-06 | Mobile dashboard navigation was a disclosure, not the specified drawer | Resolved | Modal dialog drawer with focus management, Escape and backdrop dismissal, permission-aware links, current page marked | `apps/admin/src/components/AdminShell.tsx`, `Sidebar.tsx`, `lib/navigation.ts` | `AdminShell.test.tsx` (7), `navigation.test.ts` (5) | No mobile E2E of the dashboard |
| F-07 | Khmer strings unreviewed | Documented, not resolved | Every Khmer string listed with its English source; terms used consistently; Unicode and catalog parity checked | `apps/storefront/messages/km.json`, `messages/REVIEW.md` | `messages.test.ts`; E2E Khmer rendering | Needs a qualified Khmer reviewer; no native-language validation is claimed |
| F-08 | Project status stale | Resolved | PROJECT_STATUS.md Section 14 (Task 14) and this report | `docs/PROJECT_STATUS.md` | — | Final commit hash of Task 14.1 is recorded only after it is committed |

## 10. Task 14 Findings Closure

| ID | Finding | Status | Resolution |
|---|---|---|---|
| T14-F01 | PROJECT_STATUS.md lacked Task 14 | Resolved | Section 14 added; Sections 2, 3, 9 updated; version 1.2 |
| T14-F02 | Verification not complete | Resolved | All checks run and recorded (Sections 6 to 8, 11) |
| T14-F03 | Task 13 findings closure | Resolved | Section 9 |
| T14-F04 | CI artifact security | Resolved | See below |
| T14.1-D01 | Rate-limit blocks were not recorded as security events (NFR-SEC-005, AC-AUD-004) | Fixed | `Throttle` records `REQUEST_THROTTLE_BLOCKED` once per block with scope, end time, attempts, and an 8-byte prefix of the keyed hash, never the email or network address. Regression test fails without the fix (checked) |
| T14.1-D02 | Production start-up with a development profile (`production,local`) or with Flyway enabled outside the migration task was refused by a bean created after Flyway; the container check showed Flyway connecting before the refusal | Fixed | `RequiredProductionSettings` (runs when the environment is prepared, before any bean) now refuses both; `ProductionSafetyCheck` repeats them. Unit test `developmentProfilesAndMigrationAreRefusedBeforeAnyBeanIsCreated`; container check shows the refusal message before any database connection |
| T14.1-G01 | Staff sign-in enumeration and throttling untested | Closed | `StaffIdentityIT.staffSignInFailuresRevealNothingAndAreDelayedPerAccountAndPerSource` |
| T14.1-G02 | Staff idle expiry untested (AC-SEC-007) | Closed | `SessionSecurityIT.staffSessionsEndAfterTheirShorterIdlePeriod` |
| T14.1-G03 | Storage of second-factor secrets and recovery codes untested | Closed | Enrolment test asserts ciphertext without the secret and Argon2id recovery-code hashes |
| T14.1-N01 | Test name said `Strict`; the design and assertion are `Lax` | Fixed | Renamed `sessionCookiesAreHostOnlySecureHttpOnlyAndLax` |

**CI artifact review (T14-F04).** Only the `End-to-end` and `Backend` workflows upload artifacts, only when a job fails, kept 7 days. The end-to-end artifact holds the Playwright report, traces, screenshots, and service logs, and excludes `.e2e-state.json` (bootstrap passwords and authenticator setup keys) and `.e2e-totp-steps.json`. Every credential in a run is disposable: `scripts/dev.sh setup` generates the database passwords and keys on the runner, the bootstrap passwords are random per run, and the database exists only on the runner. Traces of a failed test can still show values typed in that run (test passwords, codes) and the setup key shown on screen; these open nothing after the run. The service logs of a complete run contain no password, token, secret, provisioning URI, or cookie (searched). No repository secret is used by these workflows. The successful run of `28b7e00` uploaded no artifact.

## 11. CI Status and Verification Commands

| Check | Command | Result |
|---|---|---|
| Complete local workflow | `scripts/dev.sh verify` | Exit 0 (Compose configuration, backend, frontend, end-to-end) — run on `28b7e00` before the 14.1 changes, and again on the final tree |
| Backend | `./mvnw -B -ntp verify` | Exit 0; Section 6 |
| Frontend | `pnpm format:check && pnpm lint && pnpm typecheck && pnpm test`; `pnpm build` | Exit 0; Section 7 |
| End-to-end | `scripts/e2e-stack.sh` | Exit 0; Section 8 |
| Container images | `docker build` of the three Dockerfiles, then run on the Compose network | All built (arm64; backend 435 MB, storefront 291 MB, dashboard 292 MB), run as uid 10001, report healthy; production CSP with nonce on both applications; dashboard sends `X-Robots-Tag: noindex, nofollow` |
| Production safeguards | Backend image with the production profile and an unsafe or missing setting | Refused, exit 1, with a message naming the cause, for: a missing `APP_DATA_KEY`; the `local` profile (before any database connection, after fix D02); `APP_SECURITY_COOKIE_SECURE=false`; a plain-HTTP origin. `APP_COOKIE_SECURE` has no effect in production (hard-coded `true`; the container still sets `Secure` cookies). With complete settings it starts, readiness is `UP`, `/v3/api-docs` and `/actuator/env` answer 401, and its log contains no key or password value |
| Workflow validation | actionlint 1.7.12 | No findings |
| Dependencies | `pnpm audit` (production and all); OSV query of 130 backend runtime dependencies | No known vulnerabilities |
| Secrets | gitleaks 8.30.1 on the full history (14 commits) and on the staged changes | No leaks |
| GitHub Actions on `28b7e00` | Backend, Frontend, Security, End-to-end | All succeeded (2026-12-07). The Task 14.1 changes have not run remotely yet |

## 12. Remaining Risks and Limitations

| Item | Effect | Owner |
|---|---|---|
| Staff second-factor scope (NFR-SEC-008) not approved | Production must choose `SENSITIVE_PERMISSIONS` or `ALL_STAFF` explicitly | Business Owner, security owner |
| No production notification channel (UBD-25) | Customer recovery answers 503 `CHANNEL_NOT_CONFIGURED` in production; staff setup links are handed over by the administrator | Business Owner |
| Khmer text unreviewed | Must not reach customers before review | Business Owner (reviewer) |
| Proposed engineering values (TGT-15 to TGT-17, TGT-21) | Session limits, throttling, password length are proposals | Technical lead |
| One allowed-origin list for both audiences | Separate cookies and CSRF tokens still separate them | Technical lead |
| CSP allows inline style attributes | Lower protection against style injection | Technical lead |
| Audit retention not implemented | No approved retention period | Business Owner with legal input |
| Audit log not tamper-proof against database administrators | Detection only within the application role | Accepted design limit |
| First-owner bootstrap procedure (who runs it, identity check) undecided | Operational risk at installation | Business Owner |
| Encryption key rotation not built (`APP_DATA_KEY`, `APP_LOOKUP_KEY`) | A key change would make stored second-factor secrets unreadable | Technical lead (before production) |
| Local development: all browsers share one network address through the Next.js rewrite | Per-source limits apply jointly in development only | None for production |
| No dynamic security scan, manual accessibility assessment, or penetration test yet | Planned before launch | Security owner |
| Approval-policy changes (EP-ROL-06) and oversight arrangement (BA-A02) not built | Policies change only through a migration | Business Owner decision first |

## 13. Acceptance Recommendation

**Recommend acceptance of Milestone 1 as complete for development purposes**, on these conditions:

1. The Task 14.1 changes are committed and the four GitHub Actions workflows pass on that commit.
2. The open decisions in Section 12 stay recorded as open; none is treated as approved by this acceptance.
3. Milestone 1 is not represented as production-ready.

Reasons: all Milestone 1 deliverables in DEVELOPMENT_PLAN.md Section 4.2 exist; every in-scope requirement is verified, partial only where its remaining part belongs to a later milestone, or blocked by a recorded business decision; no critical or high-severity security defect is open; all executable checks pass locally and remotely.

## 14. Milestone 2 Readiness

| Dependency of Milestone 2 | State |
|---|---|
| Approval mechanism for stock adjustments and transfers | Ready: generic request, decision, execution with per-operation policies and executors; new operation types need a policy row and an executor |
| Audit for inventory actions | Ready |
| Permissions for catalog and inventory | Catalogue entries exist; some are "awaiting a business decision" and not assignable |
| Settings framework | Ready for new keys with schemas |
| `event_publication` table | Not created; add it with the first module event |
| Business decisions | UBD-06 (SKU standard), UBD-41 (minimum product information), UBD-45 (adjustment approver), UBD-61 (allocation and transfer policy), BA-A05 (sales hold) remain open |

Milestone 2 should start only after the human acceptance of Milestone 1.

## Revision History

| Version | Date | Description |
|---|---|---|
| 1.0 | 2026-12-07 | Created in Task 14.1. |
