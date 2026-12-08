package app.commerce.approval;

import java.util.Optional;
import java.util.UUID;

/** Public API of the approval module used by owning modules (MODULE_DESIGN.md Section 4.3). */
public interface Approvals {

    /** Records a PENDING request by the current staff member in the caller's transaction. */
    ApprovalView request(NewApprovalRequest request);

    /** True when an executor is registered and the policy requires approval. */
    boolean available(String operationType);

    /**
     * Whether the business has decided that the operation needs an independent approval: empty when the policy is
     * undecided (null) or the operation type is unknown; dependent operations must then refuse.
     */
    Optional<Boolean> requiresApproval(String operationType);

    /** Whether a PENDING or APPROVED request exists for this operation and subject, to avoid duplicates. */
    boolean openRequestExists(String operationType, String subjectType, UUID subjectId);
}
