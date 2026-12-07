package app.commerce.audit;

import java.time.Instant;
import java.util.UUID;

import tools.jackson.databind.JsonNode;

/** An audit record as shown to an authorized reviewer (SCR-A-027). */
public record AuditRecordView(UUID id, long sequenceNumber, Instant occurredAt, ActorType actorType, UUID actorId,
        String actorName, String action, AuditOutcome outcome, String resourceType, String resourceId,
        JsonNode previousValues, JsonNode newValues, String reason, UUID approvalRequestId, String correlationId) {
}
