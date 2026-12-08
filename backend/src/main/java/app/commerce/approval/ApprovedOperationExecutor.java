package app.commerce.approval;

import java.util.Map;
import java.util.UUID;

/**
 * Executes one sensitive operation type after an independent approval (MODULE_DESIGN.md Section 3.2 rule 4,
 * SECURITY_ARCHITECTURE.md Section 7). Implemented by the module that owns the operation; the approval module calls it
 * inside the execution transaction, after it has checked state, permissions, separation, and the proposal hash.
 *
 * <p>The executor must re-check the target's current state against the proposal (stale approvals) and the business
 * invariants, lock what it changes, apply only what the stored proposal describes, and write its own audit records.
 * To refuse, it throws a {@code ProblemException}; the transaction then rolls back and the request stays APPROVED.
 */
public interface ApprovedOperationExecutor {

    /** The operation type, matching a row of {@code approval_policy}. */
    String operationType();

    /** Applies the approved proposal and returns a summary of the result for the response and the audit record. */
    Map<String, Object> execute(ApprovedOperation operation);

    /**
     * Checks, before an approval decision is recorded, rules about the approver that only the owning module can see
     * (for example that the approver does not benefit from the change: Task 20A, SR-02). To refuse, throw a
     * {@code ProblemException}; the decision is then not recorded. The default accepts every approver.
     *
     * @param approver the staff member deciding
     * @param subjectType the request's subject type
     * @param subjectId the request's subject
     * @param operation the stored proposal; {@code decidedBy} and {@code executedBy} are not yet set
     */
    default void checkApprover(UUID approver, String subjectType, UUID subjectId, ApprovedOperation operation) {
    }
}
