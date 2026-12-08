package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.access.AccessCodes;
import app.commerce.access.StaffCredentialIssuer;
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
    /** Task 20A (SR-01): account changes that would hand over or restore sensitive access. */
    static final String STAFF_EMAIL_CHANGE = "STAFF_EMAIL_CHANGE";
    static final String STAFF_REACTIVATION = "STAFF_REACTIVATION";
    static final String STAFF_CREDENTIAL_SETUP = "STAFF_CREDENTIAL_SETUP";

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final Clock clock;
    private final StaffCredentialIssuer credentials;

    AccessGrantExecutor(JdbcClient jdbc, AuditLog audit, Clock clock, StaffCredentialIssuer credentials) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.clock = clock;
        this.credentials = credentials;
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
            case STAFF_EMAIL_CHANGE, STAFF_REACTIVATION, STAFF_CREDENTIAL_SETUP -> changeAccount(operation, proposal);
            default -> throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "Unknown proposal kind.");
        };
    }

    /**
     * Task 20A (SR-02): nobody may approve a widening of a role they hold, as nobody may request or execute one
     * (RoleService.setPermissions, {@link #widenRole}). Otherwise an approver holding the role would grant
     * themselves the added permissions.
     */
    @Override
    public void checkApprover(UUID approver, String subjectType, UUID subjectId, ApprovedOperation operation) {
        String kind = operation.proposal().path("kind").asString();
        if (ROLE_PERMISSION_GRANT.equals(kind) && holdsRole(approver, subjectId)) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot approve a change that widens a role you hold.");
        }
        if ((STAFF_ROLE_GRANT.equals(kind) || isAccountChange(kind)) && approver.equals(subjectId)) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot approve a change to your own account.");
        }
    }

    private static boolean isAccountChange(String kind) {
        return STAFF_EMAIL_CHANGE.equals(kind) || STAFF_REACTIVATION.equals(kind) || STAFF_CREDENTIAL_SETUP.equals(kind);
    }

    /**
     * Task 20A (SR-01): applies an approved account change. The proposal is bound to the account's version, so any
     * change to the account after the request (another email change, a deactivation, a reactivation) makes it stale.
     */
    private Map<String, Object> changeAccount(ApprovedOperation operation, JsonNode proposal) {
        String kind = proposal.path("kind").asString();
        UUID staffId = UUID.fromString(proposal.path("staffId").asString());
        if (!staffId.equals(operation.subjectId())) {
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "The proposal does not match its subject.");
        }
        if (staffId.equals(operation.executedBy()) || staffId.equals(operation.decidedBy())) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "A change to your own account needs other people to approve and carry it out.");
        }
        Map<String, Object> account = jdbc.sql("select status, version from staff_account where id = :id for update")
            .param("id", staffId).query().listOfRows().stream().findFirst()
            .orElseThrow(() -> stale("The staff account no longer exists."));
        if (((Number) account.get("version")).longValue() != proposal.path("staffVersion").asLong()) {
            throw stale("The staff account changed after the request was made.");
        }
        String status = (String) account.get("status");
        Timestamp now = Timestamp.from(clock.instant());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("staffId", staffId.toString());
        Map<String, Object> approvalNote = Map.of("requestedBy", operation.requestedBy().toString(),
                "approvedBy", operation.decidedBy().toString());
        switch (kind) {
            case STAFF_EMAIL_CHANGE -> {
                String email = proposal.path("toEmail").asString();
                try {
                    jdbc.sql("update staff_account set email = :email, updated_at = :now, version = version + 1 where id = :id")
                        .param("email", email).param("now", now).param("id", staffId).update();
                } catch (org.springframework.dao.DuplicateKeyException e) {
                    throw new ProblemException(HttpStatus.CONFLICT, AccessCodes.EMAIL_IN_USE,
                            "A staff account with this email address already exists.");
                }
                Map<String, Object> next = new LinkedHashMap<>(approvalNote);
                next.put("email", email);
                audit.record(AuditEntry.staff(operation.executedBy(), "STAFF_UPDATED").resource("STAFF_ACCOUNT", staffId)
                    .previous(Map.of("email", proposal.path("fromEmail").asString())).next(next)
                    .approval(operation.approvalRequestId()).build());
                result.put("email", email);
            }
            case STAFF_REACTIVATION -> {
                if ("ACTIVE".equals(status)) {
                    throw stale("The staff account is already active.");
                }
                jdbc.sql("update staff_account set status = 'ACTIVE', updated_at = :now, version = version + 1 where id = :id")
                    .param("now", now).param("id", staffId).update();
                Map<String, Object> next = new LinkedHashMap<>(approvalNote);
                next.put("status", "ACTIVE");
                audit.record(AuditEntry.staff(operation.executedBy(), "STAFF_REACTIVATED").resource("STAFF_ACCOUNT", staffId)
                    .previous(Map.of("status", status)).next(next).approval(operation.approvalRequestId()).build());
                result.put("status", "ACTIVE");
            }
            default -> {
                if (!"ACTIVE".equals(status)) {
                    throw stale("The staff account is disabled.");
                }
                StaffCredentialIssuer.SetupLink link = credentials.issue(staffId);
                Map<String, Object> next = new LinkedHashMap<>(approvalNote);
                next.put("expiresAt", link.expiresAt().toString());
                audit.record(AuditEntry.staff(operation.executedBy(), "STAFF_CREDENTIAL_SETUP_ISSUED")
                    .resource("STAFF_ACCOUNT", staffId).next(next).approval(operation.approvalRequestId()).build());
                // Shown once to the executor; the key marks it as a secret, so audit records keep only a marker.
                result.put("setupToken", Map.of("url", link.url(), "expiresAt", link.expiresAt().toString()));
            }
        }
        return result;
    }

    private boolean holdsRole(UUID staffId, UUID roleId) {
        return jdbc.sql("select exists (select 1 from staff_role_assignment where staff_id = :s and role_id = :r)")
            .param("s", staffId).param("r", roleId).query(Boolean.class).single();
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
        if (holdsRole(operation.executedBy(), roleId)) {
            throw new ProblemException(HttpStatus.FORBIDDEN, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot execute a change that widens a role you hold.");
        }
        // Task 20A (SR-02): also refused when the approver has come to hold the role since the decision.
        if (holdsRole(operation.decidedBy(), roleId)) {
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "The approver now holds this role; the change needs a new, independent approval.");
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
