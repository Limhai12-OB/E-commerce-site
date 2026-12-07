package app.commerce.approval;

import java.util.UUID;

import tools.jackson.databind.JsonNode;

/** An approved request handed to its executor: the stored proposal and the people involved. */
public record ApprovedOperation(UUID approvalRequestId, String operationType, String subjectType, UUID subjectId,
        JsonNode proposal, UUID requestedBy, UUID decidedBy, UUID executedBy) {
}
