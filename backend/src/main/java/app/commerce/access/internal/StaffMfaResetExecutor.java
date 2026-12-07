package app.commerce.access.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;

import app.commerce.access.StaffSessionRevoker;
import app.commerce.approval.ApprovedOperation;
import app.commerce.approval.ApprovedOperationExecutor;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Executes an approved STAFF_MFA_RESET (SECURITY_ARCHITECTURE.md Section 7): removes the staff member's TOTP secret
 * and recovery codes and ends their sessions. At the next sign-in they must enrol again before anything else. Bound
 * to the enrollment that was approved for reset: if the person re-enrolled meanwhile, the request is stale.
 */
@Component
class StaffMfaResetExecutor implements ApprovedOperationExecutor {

    static final String KIND = "STAFF_MFA_RESET";

    private final JdbcClient jdbc;
    private final AuditLog audit;
    private final StaffSessionRevoker sessions;
    private final Clock clock;

    StaffMfaResetExecutor(JdbcClient jdbc, AuditLog audit, StaffSessionRevoker sessions, Clock clock) {
        this.jdbc = jdbc;
        this.audit = audit;
        this.sessions = sessions;
        this.clock = clock;
    }

    @Override
    public String operationType() {
        return StaffManagementService.MFA_RESET;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Map<String, Object> execute(ApprovedOperation operation) {
        UUID staffId = operation.subjectId();
        Timestamp enrolledAt = jdbc.sql("select mfa_enrolled_at from staff_account where id = :id for update")
            .param("id", staffId).query(Timestamp.class).optional().orElse(null);
        String approvedEnrollment = operation.proposal().path("enrolledAt").asString();
        if (enrolledAt == null || !enrolledAt.toInstant().toString().equals(approvedEnrollment)) {
            throw AccessGrantExecutor.stale("The second factor changed after the request was made.");
        }
        jdbc.sql("""
                update staff_account set mfa_secret_ciphertext = null, mfa_enrolled_at = null, mfa_last_used_step = null,
                    mfa_pending_ciphertext = null, mfa_pending_created_at = null, updated_at = :now,
                    version = version + 1 where id = :id""")
            .param("now", Timestamp.from(clock.instant())).param("id", staffId).update();
        jdbc.sql("delete from staff_recovery_code where staff_id = :id").param("id", staffId).update();
        int ended = sessions.revokeAll(staffId);
        audit.record(AuditEntry.staff(operation.executedBy(), "STAFF_SECOND_FACTOR_RESET")
            .resource("STAFF_ACCOUNT", staffId).previous(Map.of("secondFactorEnrolled", true))
            .next(Map.of("secondFactorEnrolled", false, "sessionsEnded", ended))
            .approval(operation.approvalRequestId()).build());
        return Map.of("staffId", staffId.toString(), "secondFactorEnrolled", false, "sessionsEnded", ended);
    }
}
