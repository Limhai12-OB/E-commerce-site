package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.approval.ApprovalCodes;
import app.commerce.approval.ApprovedOperation;
import app.commerce.approval.ApprovedOperationExecutor;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.security.Permission;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;

/**
 * Executes approved ACCESS_GRANT requests (FR-STA-003): a role granted to a staff member, or permissions added to a
 * role. The proposal is bound to the role's version: if the role's permissions changed after the request, the grant
 * would give something other than what was approved, so it is refused as stale and a new request is needed.
 */
@Component
class AccessGrantExecutor implements ApprovedOperationExecutor {

    static final String STAFF_ROLE_GRANT = "STAFF_ROLE_GRANT";
    static final String ROLE_PERMISSION_GRANT = "ROLE_PERMISSION_GRANT";

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;

    AccessGrantExecutor(JdbcClient jdbc, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    public String operationType() {
        return StaffManagementService.GRANT;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Map<String, Object> execute(ApprovedOperation operation) {
        JsonNode proposal = operation.proposal();
        return switch (proposal.path("kind").asString()) {
            case STAFF_ROLE_GRANT -> grantRole(operation, proposal);
            case ROLE_PERMISSION_GRANT -> widenRole(operation, proposal);
            default -> throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "Unknown proposal kind.");
        };
    }

    private Map<String, Object> grantRole(ApprovedOperation operation, JsonNode proposal) {
        UUID staffId = UUID.fromString(proposal.path("staffId").asString());
        UUID roleId = UUID.fromString(proposal.path("roleId").asString());
        if (!staffId.equals(operation.subjectId())) {
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "The proposal does not match its subject.");
        }
        String status = jdbc.sql("select status from staff_account where id = :id for update").param("id", staffId)
            .query(String.class).optional().orElseThrow(() -> stale("The staff account no longer exists."));
        if (!"ACTIVE".equals(status)) {
            throw stale("The staff account is disabled.");
        }
        long version = lockRole(roleId);
        if (version != proposal.path("roleVersion").asLong()) {
            throw stale("The role changed after the request was made.");
        }
        int inserted = jdbc.sql("""
                insert into staff_role_assignment (staff_id, role_id, approval_request_id, granted_at)
                values (:staff, :role, :approval, :now) on conflict do nothing""")
            .param("staff", staffId).param("role", roleId).param("approval", operation.approvalRequestId())
            .param("now", Timestamp.from(clock.instant())).update();
        if (inserted == 0) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The staff member already holds this role.");
        }
        String roleCode = proposal.path("roleCode").asString();
        audit.record(AuditEntry.staff(operation.executedBy(), "ROLE_GRANTED").resource("STAFF_ACCOUNT", staffId)
            .next(Map.of("roleCode", roleCode, "requestedBy", operation.requestedBy().toString(),
                "approvedBy", operation.decidedBy().toString()))
            .approval(operation.approvalRequestId()).build());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("staffId", staffId.toString());
        result.put("grantedRole", roleCode);
        return result;
    }

    private Map<String, Object> widenRole(ApprovedOperation operation, JsonNode proposal) {
        UUID roleId = UUID.fromString(proposal.path("roleId").asString());
        if (!roleId.equals(operation.subjectId())) {
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "The proposal does not match its subject.");
        }
        long version = lockRole(roleId);
        if (version != proposal.path("roleVersion").asLong()) {
            throw stale("The role changed after the request was made.");
        }
        boolean executorHoldsRole = jdbc.sql(
                "select exists (select 1 from staff_role_assignment where staff_id = :s and role_id = :r)")
            .param("s", operation.executedBy()).param("r", roleId).query(Boolean.class).single();
        if (executorHoldsRole) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot execute a change that widens a role you hold.");
        }
        Set<Permission> add = EnumSet.noneOf(Permission.class);
        proposal.path("addPermissions").forEach(node -> add.add(Permission.fromCode(node.asString())
            .orElseThrow(() -> stale("Unknown permission in the proposal."))));
        for (Permission permission : add) {
            if (RoleService.NOT_YET_ASSIGNABLE.containsKey(permission)) {
                throw stale(permission.name() + " can no longer be granted.");
            }
            jdbc.sql("insert into role_permission (role_id, permission_code, granted_at) values (:r, :p, :now)")
                .param("r", roleId).param("p", permission.name()).param("now", Timestamp.from(clock.instant()))
                .update();
        }
        jdbc.sql("update role set version = version + 1, updated_at = :now where id = :id")
            .param("now", Timestamp.from(clock.instant())).param("id", roleId).update();
        List<String> added = add.stream().map(Enum::name).sorted().toList();
        audit.record(AuditEntry.staff(operation.executedBy(), "ROLE_PERMISSIONS_ADDED").resource("ROLE", roleId)
            .next(Map.of("added", added, "requestedBy", operation.requestedBy().toString(),
                "approvedBy", operation.decidedBy().toString()))
            .approval(operation.approvalRequestId()).build());
        return Map.of("roleId", roleId.toString(), "addedPermissions", added);
    }

    private long lockRole(UUID roleId) {
        return jdbc.sql("select version from role where id = :id for update").param("id", roleId).query(Long.class)
            .optional().orElseThrow(() -> stale("The role no longer exists."));
    }

    static ProblemException stale(String detail) {
        return new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.APPROVAL_STALE, detail);
    }
}
