package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.access.AccessCodes;
import app.commerce.access.StaffCredentialIssuer;
import app.commerce.access.StaffSessionRevoker;
import app.commerce.approval.ApprovalView;
import app.commerce.approval.Approvals;
import app.commerce.approval.NewApprovalRequest;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.idempotency.IdempotencyService;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Staff account management (FR-STA-001 to FR-STA-004, SCR-A-025). Accounts are never deleted; they are disabled and
 * stay attributable. Widening access is always a request for independent approval; narrowing applies at once. Nobody
 * can change their own access, and no change may leave the platform without an active holder of {@code ACCESS_APPROVE}
 * or {@code STAFF_MANAGE}.
 */
@Service
class StaffManagementService {

    static final String GRANT = "ACCESS_GRANT";
    static final String MFA_RESET = "STAFF_MFA_RESET";

    private final JdbcClient jdbc;
    private final StaffQueries queries;
    private final AccessGuards guards;
    private final AuditLog audit;
    private final Approvals approvals;
    private final IdempotencyService idempotency;
    private final StaffSessionRevoker sessions;
    private final StaffCredentialIssuer credentials;
    private final Clock clock;

    StaffManagementService(JdbcClient jdbc, StaffQueries queries, AccessGuards guards, AuditLog audit,
            Approvals approvals, IdempotencyService idempotency, StaffSessionRevoker sessions,
            StaffCredentialIssuer credentials, Clock clock) {
        this.jdbc = jdbc;
        this.queries = queries;
        this.guards = guards;
        this.audit = audit;
        this.approvals = approvals;
        this.idempotency = idempotency;
        this.sessions = sessions;
        this.credentials = credentials;
        this.clock = clock;
    }

    // ---- views -------------------------------------------------------------------------------------------------

    record StaffSummary(UUID id, String email, String fullName, String status, List<RoleSummary> roles,
            boolean passwordSet, boolean secondFactorEnrolled, Instant lastSignInAt) {
    }

    record RoleSummary(UUID id, String code, String name) {
    }

    record StaffDetail(UUID id, String email, String fullName, String status, boolean passwordSet,
            boolean secondFactorEnrolled, Instant lastSignInAt, Instant createdAt, long version,
            List<RoleAssignment> roles, List<String> effectivePermissions, int activeSessions, boolean self) {
    }

    record RoleAssignment(UUID roleId, String code, String name, Instant grantedAt, UUID approvalRequestId) {
    }

    record CreatedStaff(StaffDetail staff, StaffCredentialIssuer.SetupLink setupLink) {
    }

    // ---- queries -----------------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional(readOnly = true)
    public PageResponse<StaffSummary> list(String query, String status, UUID roleId, int page, int size) {
        StringBuilder where = new StringBuilder("true");
        Map<String, Object> params = new HashMap<>();
        if (query != null && !query.isBlank()) {
            where.append(" and (s.full_name ilike :q or s.email::text ilike :q)");
            params.put("q", "%" + query.strip().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
        }
        if (status != null) {
            if (!status.equals("ACTIVE") && !status.equals("DISABLED")) {
                throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "Unknown status.");
            }
            where.append(" and s.status = :status");
            params.put("status", status);
        }
        if (roleId != null) {
            where.append(" and exists (select 1 from staff_role_assignment a where a.staff_id = s.id and a.role_id = :role)");
            params.put("role", roleId);
        }
        long total = jdbc.sql("select count(*) from staff_account s where " + where).params(params)
            .query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<StaffRow> rows = jdbc.sql("select " + StaffRow.COLUMNS.replace("id,", "s.id,")
                + " from staff_account s where " + where + " order by s.full_name, s.id limit :limit offset :offset")
            .params(params).query(StaffRow::map).list();
        List<StaffSummary> items = new ArrayList<>();
        for (StaffRow row : rows) {
            items.add(new StaffSummary(row.id(), row.email(), row.fullName(), row.status(),
                    queries.roles(row.id()).stream().map(r -> new RoleSummary(r.id(), r.code(), r.name())).toList(),
                    row.passwordSet(), row.mfaEnrolledAt() != null, row.lastSignInAt()));
        }
        return PageResponse.of(items, page, size, total);
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional(readOnly = true)
    public StaffDetail get(UUID id) {
        return detail(queries.find(id).orElseThrow(StaffManagementService::notFound));
    }

    // ---- account lifecycle -------------------------------------------------------------------------------------

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public CreatedStaff create(String idempotencyKey, String emailInput, String fullNameInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String email = Texts.email(emailInput);
        String fullName = Texts.clean(fullNameInput);
        StaffCredentialIssuer.SetupLink[] link = {null};
        IdempotencyService.Outcome outcome = idempotency.execute("CREATE_STAFF:" + actor, idempotencyKey,
                email + "\n" + fullName, "STAFF_ACCOUNT", 201, () -> {
                    UUID id;
                    try {
                        id = jdbc.sql("insert into staff_account (email, full_name) values (:email, :name) returning id")
                            .param("email", email).param("name", fullName).query(UUID.class).single();
                    } catch (DuplicateKeyException e) {
                        throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.EMAIL_IN_USE,
                                "A staff account with this email address already exists.");
                    }
                    audit.record(AuditEntry.staff(actor, "STAFF_CREATED").resource("STAFF_ACCOUNT", id)
                        .next(Map.of("email", email, "fullName", fullName, "status", "ACTIVE")).build());
                    link[0] = credentials.issue(id);
                    return id;
                });
        StaffDetail detail = get(outcome.resourceId());
        // A replay does not repeat the link: it was shown once. A new link can be issued explicitly.
        return new CreatedStaff(detail, link[0]);
    }

    /** EP-STF-03 result: the account, and the approval request for an email change that needs one (Task 20A, SR-01). */
    record UpdateResult(StaffDetail staff, ApprovalView emailChangeRequest) {
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public UpdateResult update(UUID id, long expectedVersion, String emailInput, String fullNameInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        Versions.check(expectedVersion, row.version());
        String fullName = fullNameInput == null ? row.fullName() : Texts.cleanOrNull(fullNameInput);
        String email = emailInput == null ? row.email() : Texts.email(emailInput);
        if (fullName == null) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "A name is required.",
                    Map.of("errors", List.of(Map.of("field", "fullName", "code", "REQUIRED"))));
        }
        Map<String, Object> previous = new LinkedHashMap<>();
        Map<String, Object> next = new LinkedHashMap<>();
        if (!fullName.equals(row.fullName())) {
            previous.put("fullName", row.fullName());
            next.put("fullName", fullName);
        }
        String requestedEmail = null;
        if (!email.equals(row.email())) {
            if (actor.equals(id)) {
                throw selfChange("Another administrator must change your sign-in email address.");
            }
            if (holdsSensitivePermission(id)) {
                // Task 20A (SR-01): a new sign-in address plus a setup link would hand over the account, so the change
                // waits for an independent approval; the name below still changes at once.
                if (jdbc.sql("select exists (select 1 from staff_account where email = :email)").param("email", email)
                        .query(Boolean.class).single()) {
                    throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.EMAIL_IN_USE,
                            "A staff account with this email address already exists.");
                }
                requestedEmail = email;
                email = row.email();
            } else {
                previous.put("email", row.email());
                next.put("email", email);
            }
        }
        if (!next.isEmpty()) {
            try {
                jdbc.sql("""
                        update staff_account set full_name = :name, email = :email, updated_at = :now,
                            version = version + 1 where id = :id""")
                    .param("name", fullName).param("email", email).param("now", Timestamp.from(clock.instant()))
                    .param("id", id).update();
            } catch (DuplicateKeyException e) {
                throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.EMAIL_IN_USE,
                        "A staff account with this email address already exists.");
            }
            audit.record(AuditEntry.staff(actor, "STAFF_UPDATED").resource("STAFF_ACCOUNT", id).previous(previous)
                .next(next).build());
        }
        ApprovalView emailRequest = null;
        if (requestedEmail != null) {
            // Bound to the version after the direct changes above, so only a later change makes it stale.
            StaffRow current = queries.find(id).orElseThrow(StaffManagementService::notFound);
            Map<String, Object> proposal = accountProposal(AccessGrantExecutor.STAFF_EMAIL_CHANGE, current);
            proposal.put("fromEmail", current.email());
            proposal.put("toEmail", requestedEmail);
            emailRequest = requestAccountChange(id, proposal, "Change of the sign-in email address");
        }
        return new UpdateResult(get(id), emailRequest);
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public StaffDetail deactivate(UUID id, long expectedVersion, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        if (actor.equals(id)) {
            throw selfChange("You cannot disable your own account.");
        }
        guards.lock();
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        Versions.check(expectedVersion, row.version());
        if (!row.active()) {
            throw invalidState(row.status());
        }
        Set<Permission> held = queries.permissions(id);
        jdbc.sql("update staff_account set status = 'DISABLED', updated_at = :now, version = version + 1 where id = :id")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        guards.requireEssentialHolders(held);
        int ended = sessions.revokeAll(id);
        audit.record(AuditEntry.staff(actor, "STAFF_DEACTIVATED").resource("STAFF_ACCOUNT", id)
            .previous(Map.of("status", "ACTIVE")).next(Map.of("status", "DISABLED", "sessionsEnded", ended))
            .reason(reason).build());
        return get(id);
    }

    /** EP-STF-05 result: the account, or the approval request when reactivation needs one (Task 20A, SR-01). */
    record ReactivationResult(StaffDetail staff, ApprovalView request) {
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public ReactivationResult reactivate(UUID id, long expectedVersion, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        Versions.check(expectedVersion, row.version());
        if (row.active()) {
            throw invalidState(row.status());
        }
        if (holdsSensitivePermission(id)) {
            // Task 20A (SR-01): reactivation restores every role the account still holds, so for sensitive access it
            // needs the same independent approval as granting those roles.
            return new ReactivationResult(get(id), requestAccountChange(id,
                    accountProposal(AccessGrantExecutor.STAFF_REACTIVATION, row), reason));
        }
        jdbc.sql("update staff_account set status = 'ACTIVE', updated_at = :now, version = version + 1 where id = :id")
            .param("now", Timestamp.from(clock.instant())).param("id", id).update();
        audit.record(AuditEntry.staff(actor, "STAFF_REACTIVATED").resource("STAFF_ACCOUNT", id)
            .previous(Map.of("status", "DISABLED")).next(Map.of("status", "ACTIVE")).reason(reason).build());
        return new ReactivationResult(get(id), null);
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public int revokeSessions(UUID id, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        queries.find(id).orElseThrow(StaffManagementService::notFound);
        int ended = sessions.revokeAll(id);
        audit.record(AuditEntry.staff(actor, "STAFF_SESSIONS_REVOKED").resource("STAFF_ACCOUNT", id)
            .next(Map.of("sessionsEnded", ended)).reason(reason).build());
        return ended;
    }

    /** EP-STF result: the setup link, or the approval request when issuing one needs it (Task 20A, SR-01). */
    record SetupLinkResult(StaffCredentialIssuer.SetupLink link, ApprovalView request) {
    }

    /**
     * Issues a new single-use setup link; the current password stops working only when the link is used. Task 20A
     * (SR-01): for an account holding sensitive permissions the link would let its holder take the account over, so
     * the request needs an independent ACCESS_APPROVE approval and the link is issued on execution.
     */
    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public SetupLinkResult issueSetupLink(UUID id, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        if (actor.equals(id)) {
            throw selfChange("Use the password change on your own account instead.");
        }
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        if (!row.active()) {
            throw invalidState(row.status());
        }
        if (holdsSensitivePermission(id)) {
            return new SetupLinkResult(null, requestAccountChange(id,
                    accountProposal(AccessGrantExecutor.STAFF_CREDENTIAL_SETUP, row), reason));
        }
        StaffCredentialIssuer.SetupLink link = credentials.issue(id);
        audit.record(AuditEntry.staff(actor, "STAFF_CREDENTIAL_SETUP_ISSUED").resource("STAFF_ACCOUNT", id)
            .next(Map.of("expiresAt", link.expiresAt().toString())).reason(reason).build());
        return new SetupLinkResult(link, null);
    }

    /** Whether the account holds a sensitive permission through any role (SECURITY_ARCHITECTURE.md Section 6). */
    private boolean holdsSensitivePermission(UUID staffId) {
        return queries.permissions(staffId).stream().anyMatch(Permission::sensitive);
    }

    private static Map<String, Object> accountProposal(String kind, StaffRow row) {
        Map<String, Object> proposal = new LinkedHashMap<>();
        proposal.put("kind", kind);
        proposal.put("staffId", row.id().toString());
        proposal.put("staffEmail", row.email());
        proposal.put("staffVersion", row.version());
        return proposal;
    }

    private ApprovalView requestAccountChange(UUID staffId, Map<String, Object> proposal, String reason) {
        boolean open = jdbc.sql("""
                select exists (select 1 from approval_request where operation_type = :type and subject_type = 'STAFF'
                    and subject_id = :staff and state in ('PENDING', 'APPROVED') and proposal ->> 'kind' = :kind)""")
            .param("type", GRANT).param("staff", staffId).param("kind", proposal.get("kind")).query(Boolean.class)
            .single();
        if (open) {
            throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.REQUEST_ALREADY_OPEN,
                    "The same change for this staff member is already waiting for approval.");
        }
        return approvals.request(new NewApprovalRequest(GRANT, "STAFF", staffId, proposal, reason));
    }

    // ---- roles -------------------------------------------------------------------------------------------------

    record RoleChangeResult(List<ApprovalView> grantRequests, List<String> removedRoles) {
    }

    /**
     * EP-STF-06: grants become one approval request per role (ACCESS_GRANT); removals apply at once. Sessions need
     * not be ended for a removal, because permissions are re-read from the database on every request.
     */
    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public RoleChangeResult changeRoles(UUID id, List<UUID> grant, List<UUID> remove, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        if (actor.equals(id)) {
            throw selfChange("You cannot change your own roles.");
        }
        List<UUID> grants = grant == null ? List.of() : grant.stream().distinct().toList();
        List<UUID> removals = remove == null ? List.of() : remove.stream().distinct().toList();
        if (grants.isEmpty() && removals.isEmpty()) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "No role change given.");
        }
        if (grants.stream().anyMatch(removals::contains)) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "A role cannot be granted and removed at once.");
        }
        guards.lock();
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        List<String> removed = new ArrayList<>();
        Set<Permission> affected = EnumSet.noneOf(Permission.class);
        for (UUID roleId : removals) {
            RoleService.RoleRow role = RoleService.findRole(jdbc, roleId).orElseThrow(RoleService::roleNotFound);
            int deleted = jdbc.sql("delete from staff_role_assignment where staff_id = :staff and role_id = :role")
                .param("staff", id).param("role", roleId).update();
            if (deleted == 0) {
                throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                        "The staff member does not hold role " + role.code() + ".");
            }
            affected.addAll(queries.rolePermissions(roleId));
            removed.add(role.code());
            audit.record(AuditEntry.staff(actor, "ROLE_REMOVED").resource("STAFF_ACCOUNT", id)
                .previous(Map.of("roleCode", role.code())).next(Map.of("roleCode", "")).reason(reason).build());
        }
        if (!removed.isEmpty()) {
            guards.requireEssentialHolders(affected);
        }
        List<ApprovalView> requests = new ArrayList<>();
        for (UUID roleId : grants) {
            if (!row.active()) {
                throw invalidState(row.status());
            }
            RoleService.RoleRow role = RoleService.findRole(jdbc, roleId).orElseThrow(RoleService::roleNotFound);
            boolean held = jdbc.sql("select exists (select 1 from staff_role_assignment where staff_id = :s and role_id = :r)")
                .param("s", id).param("r", roleId).query(Boolean.class).single();
            if (held) {
                throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                        "The staff member already holds role " + role.code() + ".");
            }
            Map<String, Object> proposal = new LinkedHashMap<>();
            proposal.put("kind", AccessGrantExecutor.STAFF_ROLE_GRANT);
            proposal.put("staffId", id.toString());
            proposal.put("staffEmail", row.email());
            proposal.put("roleId", roleId.toString());
            proposal.put("roleCode", role.code());
            proposal.put("roleVersion", role.version());
            proposal.put("permissions", queries.rolePermissions(roleId).stream().map(Enum::name).sorted().toList());
            if (openGrantExists(id, roleId)) {
                throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.REQUEST_ALREADY_OPEN,
                        "A request to grant role " + role.code() + " is already open.");
            }
            requests.add(approvals.request(new NewApprovalRequest(GRANT, "STAFF", id, proposal, reason)));
        }
        return new RoleChangeResult(requests, removed);
    }

    /** EP-STF-07: second-factor reset through independent approval (STAFF_MFA_RESET). */
    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public ApprovalView requestSecondFactorReset(UUID id, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = requireReason(reasonInput);
        if (actor.equals(id)) {
            throw selfChange("You cannot request a reset of your own second factor.");
        }
        StaffRow row = queries.lock(id).orElseThrow(StaffManagementService::notFound);
        if (row.mfaEnrolledAt() == null) {
            throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.SECOND_FACTOR_NOT_ENROLLED,
                    "The staff member has no second factor to reset.");
        }
        if (approvals.openRequestExists(MFA_RESET, "STAFF", id)) {
            throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.REQUEST_ALREADY_OPEN,
                    "A second-factor reset for this staff member is already open.");
        }
        Map<String, Object> proposal = new LinkedHashMap<>();
        proposal.put("kind", StaffMfaResetExecutor.KIND);
        proposal.put("staffId", id.toString());
        proposal.put("staffEmail", row.email());
        proposal.put("enrolledAt", row.mfaEnrolledAt().toString());
        return approvals.request(new NewApprovalRequest(MFA_RESET, "STAFF", id, proposal, reason));
    }

    private boolean openGrantExists(UUID staffId, UUID roleId) {
        return jdbc.sql("""
                select exists (select 1 from approval_request where operation_type = 'ACCESS_GRANT'
                    and subject_type = 'STAFF' and subject_id = :staff and state in ('PENDING', 'APPROVED')
                    and proposal ->> 'roleId' = :role)""")
            .param("staff", staffId).param("role", roleId.toString()).query(Boolean.class).single();
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    StaffDetail detail(StaffRow row) {
        List<RoleAssignment> roles = jdbc.sql("""
                select r.id, r.code, r.name, a.granted_at, a.approval_request_id from staff_role_assignment a
                join role r on r.id = a.role_id where a.staff_id = :id order by r.name""")
            .param("id", row.id())
            .query((rs, n) -> new RoleAssignment(rs.getObject("id", UUID.class), rs.getString("code"),
                    rs.getString("name"), rs.getTimestamp("granted_at").toInstant(),
                    rs.getObject("approval_request_id", UUID.class)))
            .list();
        List<String> permissions = queries.permissions(row.id()).stream().map(Enum::name).sorted().toList();
        boolean self = CurrentPrincipal.authentication().map(a -> a.getPrincipal().id().equals(row.id())).orElse(false);
        return new StaffDetail(row.id(), row.email(), row.fullName(), row.status(), row.passwordSet(),
                row.mfaEnrolledAt() != null, row.lastSignInAt(), row.createdAt(), row.version(), roles, permissions,
                sessions.activeSessions(row.id()), self);
    }

    static String requireReason(String value) {
        String reason = Texts.cleanOrNull(value);
        if (reason == null || reason.length() > 1000) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "A reason of at most 1000 characters is required.",
                    Map.of("errors", List.of(Map.of("field", "reason", "code", reason == null ? "REQUIRED" : "TOO_LONG"))));
        }
        return reason;
    }

    static ProblemException selfChange(String detail) {
        return new ProblemException(HttpStatus.FORBIDDEN, AccessCodes.SELF_ACCESS_CHANGE_NOT_ALLOWED, detail);
    }

    static ProblemException invalidState(String status) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE, "The account is " + status + ".",
                Map.of("currentState", status));
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The staff account does not exist.");
    }
}
