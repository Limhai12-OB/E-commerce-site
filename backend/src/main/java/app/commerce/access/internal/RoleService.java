package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.access.AccessCodes;
import app.commerce.approval.ApprovalView;
import app.commerce.approval.Approvals;
import app.commerce.approval.NewApprovalRequest;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.Versions;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Roles and their permissions (FR-STA-004, FR-STA-005, EP-ROL-01 to EP-ROL-04). Roles are configurable; the permission
 * catalogue is fixed. A new role starts without permissions. Adding permissions to a role widens the access of everyone
 * holding it, so it is an ACCESS_GRANT approval request; removing permissions applies at once. Permissions whose
 * business decision is open (Conditional or Deferred in SECURITY_ARCHITECTURE.md Section 6.2) cannot be added to any
 * role until the decision is made.
 */
@Service
class RoleService {

    /**
     * Permissions that may not be granted, with the open decision. Task 20A (owner decision of 2026-12-08): the
     * permissions whose decisions were made (SALES_HOLD_MANAGE BA-A05, RETURN_DECIDE 18A, PAYMENT_RECORD UBD-19 minimal)
     * are assignable through the approved role workflow; TRANSFER_APPROVE stays locked as reserved, because UBD-61
     * decided that transfers need no second approval and nothing checks it.
     */
    static final Map<Permission, String> NOT_YET_ASSIGNABLE = Map.ofEntries(
            Map.entry(Permission.TRANSFER_APPROVE, "reserved: UBD-61 decided no transfer approval"),
            Map.entry(Permission.OVERSIGHT_CONFIGURE, "BA-A02"),
            Map.entry(Permission.PAYMENT_VIEW, "payment decisions"),
            Map.entry(Permission.REFUND_REQUEST, "UBD-44"),
            Map.entry(Permission.REFUND_APPROVE, "UBD-44"),
            Map.entry(Permission.REFUND_EXECUTE, "UBD-44"),
            Map.entry(Permission.FINANCE_RECONCILE, "UBD-46"));

    private final JdbcClient jdbc;
    private final StaffQueries queries;
    private final AccessGuards guards;
    private final AuditLog audit;
    private final Approvals approvals;
    private final Clock clock;

    RoleService(JdbcClient jdbc, StaffQueries queries, AccessGuards guards, AuditLog audit, Approvals approvals,
            Clock clock) {
        this.jdbc = jdbc;
        this.queries = queries;
        this.guards = guards;
        this.audit = audit;
        this.approvals = approvals;
        this.clock = clock;
    }

    record RoleRow(UUID id, String code, String name, String description, long version) {
    }

    record RoleView(UUID id, String code, String name, String description, List<String> permissions,
            long activeHolders, long version) {
    }

    record PermissionView(String code, String group, String description, boolean sensitive, boolean assignable,
            String pendingDecision) {
    }

    record PermissionChangeResult(RoleView role, List<String> removed, ApprovalView grantRequest) {
    }

    @PreAuthorize("hasAnyAuthority('STAFF_MANAGE', 'ACCESS_APPROVE')")
    @Transactional(readOnly = true)
    public List<RoleView> list() {
        return jdbc.sql("select id, code, name, description, version from role order by name")
            .query(RoleService::mapRole).list().stream().map(this::view).toList();
    }

    @PreAuthorize("hasAnyAuthority('STAFF_MANAGE', 'ACCESS_APPROVE')")
    @Transactional(readOnly = true)
    public RoleView get(UUID id) {
        return view(findRole(jdbc, id).orElseThrow(RoleService::roleNotFound));
    }

    @PreAuthorize("hasAnyAuthority('STAFF_MANAGE', 'ACCESS_APPROVE')")
    @Transactional(readOnly = true)
    public List<PermissionView> permissions() {
        return jdbc.sql("select code, permission_group, description from permission order by permission_group, code")
            .query((rs, n) -> {
                Permission p = Permission.fromCode(rs.getString("code")).orElseThrow();
                return new PermissionView(p.name(), rs.getString("permission_group"), rs.getString("description"),
                        p.sensitive(), !NOT_YET_ASSIGNABLE.containsKey(p), NOT_YET_ASSIGNABLE.get(p));
            }).list();
    }

    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public RoleView create(String codeInput, String nameInput, String descriptionInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String code = Texts.clean(codeInput);
        String name = Texts.clean(nameInput);
        String description = Texts.cleanOrNull(descriptionInput);
        UUID id;
        try {
            id = jdbc.sql("insert into role (code, name, description) values (:code, :name, :description) returning id")
                .param("code", code).param("name", name).param("description", description).query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.CONFLICT, "A role with this code exists.");
        }
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("roleCode", code);
        values.put("name", name);
        audit.record(AuditEntry.staff(actor, "ROLE_CREATED").resource("ROLE", id).next(values).build());
        return get(id);
    }

    /**
     * EP-ROL-03: sets the role's permissions. Removals apply now; additions become one approval request. Nobody can
     * widen a role they hold themselves.
     */
    @PreAuthorize("hasAuthority('STAFF_MANAGE')")
    @Transactional
    public PermissionChangeResult setPermissions(UUID roleId, long expectedVersion, List<String> codes, String reasonInput) {
        CurrentPrincipal.require(Permission.STAFF_MANAGE);
        UUID actor = CurrentPrincipal.staffId();
        String reason = StaffManagementService.requireReason(reasonInput);
        Set<Permission> desired = EnumSet.noneOf(Permission.class);
        for (String code : codes == null ? List.<String>of() : codes) {
            desired.add(Permission.fromCode(code).orElseThrow(() -> new ProblemException(HttpStatus.BAD_REQUEST,
                    ProblemCodes.VALIDATION_FAILED, "Unknown permission " + code + ".")));
        }
        guards.lock();
        RoleRow role = jdbc.sql("select id, code, name, description, version from role where id = :id for update")
            .param("id", roleId).query(RoleService::mapRole).optional().orElseThrow(RoleService::roleNotFound);
        Versions.check(expectedVersion, role.version());
        Set<Permission> current = queries.rolePermissions(roleId);
        Set<Permission> removals = EnumSet.copyOf(current.isEmpty() ? EnumSet.noneOf(Permission.class) : current);
        removals.removeAll(desired);
        Set<Permission> additions = EnumSet.copyOf(desired.isEmpty() ? EnumSet.noneOf(Permission.class) : desired);
        additions.removeAll(current);
        if (removals.isEmpty() && additions.isEmpty()) {
            return new PermissionChangeResult(view(role), List.of(), null);
        }
        for (Permission p : additions) {
            if (NOT_YET_ASSIGNABLE.containsKey(p)) {
                throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.POLICY_NOT_CONFIGURED,
                        p.name() + " cannot be granted (" + NOT_YET_ASSIGNABLE.get(p) + ").",
                        Map.of("permission", p.name()));
            }
        }
        boolean holdsRole = jdbc.sql("select exists (select 1 from staff_role_assignment where staff_id = :s and role_id = :r)")
            .param("s", actor).param("r", roleId).query(Boolean.class).single();
        if (holdsRole) {
            throw StaffManagementService.selfChange("You cannot change the permissions of a role you hold.");
        }
        List<String> removed = new ArrayList<>();
        if (!removals.isEmpty()) {
            jdbc.sql("delete from role_permission where role_id = :id and permission_code in (:codes)")
                .param("id", roleId).param("codes", removals.stream().map(Enum::name).toList()).update();
            jdbc.sql("update role set version = version + 1, updated_at = :now where id = :id")
                .param("now", Timestamp.from(clock.instant())).param("id", roleId).update();
            guards.requireEssentialHolders(removals);
            removals.stream().map(Enum::name).sorted().forEach(removed::add);
            audit.record(AuditEntry.staff(actor, "ROLE_PERMISSIONS_REMOVED").resource("ROLE", roleId)
                .previous(Map.of("permissions", current.stream().map(Enum::name).sorted().toList()))
                .next(Map.of("removed", removed)).reason(reason).build());
        }
        ApprovalView request = null;
        if (!additions.isEmpty()) {
            if (approvals.openRequestExists(StaffManagementService.GRANT, "ROLE", roleId)) {
                throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.REQUEST_ALREADY_OPEN,
                        "A request to widen this role is already open.");
            }
            long version = jdbc.sql("select version from role where id = :id").param("id", roleId)
                .query(Long.class).single();
            Map<String, Object> proposal = new LinkedHashMap<>();
            proposal.put("kind", AccessGrantExecutor.ROLE_PERMISSION_GRANT);
            proposal.put("roleId", roleId.toString());
            proposal.put("roleCode", role.code());
            proposal.put("roleVersion", version);
            proposal.put("addPermissions", additions.stream().map(Enum::name).sorted().toList());
            request = approvals.request(new NewApprovalRequest(StaffManagementService.GRANT, "ROLE", roleId, proposal,
                    reason));
        }
        return new PermissionChangeResult(get(roleId), removed, request);
    }

    private RoleView view(RoleRow role) {
        long holders = jdbc.sql("""
                select count(*) from staff_role_assignment a join staff_account s on s.id = a.staff_id
                where a.role_id = :id and s.status = 'ACTIVE'""")
            .param("id", role.id()).query(Long.class).single();
        return new RoleView(role.id(), role.code(), role.name(), role.description(),
                queries.rolePermissions(role.id()).stream().map(Enum::name).sorted().toList(), holders, role.version());
    }

    static Optional<RoleRow> findRole(JdbcClient jdbc, UUID id) {
        return jdbc.sql("select id, code, name, description, version from role where id = :id").param("id", id)
            .query(RoleService::mapRole).optional();
    }

    static RoleRow mapRole(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new RoleRow(rs.getObject("id", UUID.class), rs.getString("code"), rs.getString("name"),
                rs.getString("description"), rs.getLong("version"));
    }

    static ProblemException roleNotFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND, "The role does not exist.");
    }
}
