package app.commerce.approval;

import java.util.UUID;

/**
 * A request for a sensitive operation, made by the owning module after it has checked the requester's permission and
 * validated the proposal. The proposal must hold only what the executor needs (identifiers, codes, versions); it is
 * stored unchanged and its SHA-256 hash binds the approval to it.
 */
public record NewApprovalRequest(String operationType, String subjectType, UUID subjectId, Object proposal,
        String reason) {
}
