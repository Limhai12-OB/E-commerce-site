package app.commerce.approval;

import java.util.UUID;

/**
 * Published synchronously, inside the transaction that changed the request, whenever an approval request is decided,
 * withdrawn, or executed. Owning modules that keep their own copy of the state (for example a stock adjustment) update
 * it in the same transaction, so both always agree. No event publication table is needed: listeners run in-process.
 */
public record ApprovalStateChanged(UUID approvalRequestId, String operationType, String subjectType, UUID subjectId,
        ApprovalState state) {
}
