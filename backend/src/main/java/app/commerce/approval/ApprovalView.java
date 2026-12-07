package app.commerce.approval;

import java.time.Instant;
import java.util.UUID;

import tools.jackson.databind.JsonNode;

/** An approval request as shown in the dashboard (SCR-A-020). */
public record ApprovalView(UUID id, String operationType, String subjectType, UUID subjectId, JsonNode proposal,
        String reason, ApprovalState state, Person requestedBy, Instant requestedAt, Person decidedBy,
        Instant decidedAt, String decisionReason, Person executedBy, Instant executedAt,
        boolean distinctExecutorRequired, long version, AllowedActions allowedActions) {

    public record Person(UUID id, String name) {
    }

    /** What the viewer may do now. A hint for the screen; the server checks every action again. */
    public record AllowedActions(boolean approve, boolean reject, boolean execute, boolean withdraw) {
    }
}
