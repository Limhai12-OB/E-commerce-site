package app.commerce.audit;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * One audit record to write (FR-STA-010, NFR-OBS-009, NFR-OBS-011). Values hold only what identifies the change
 * (FR-STA-012): identifiers and changed fields, never passwords, secrets, codes, tokens, or session identifiers. Keys
 * that look like secrets are redacted before writing as a last line of defence.
 *
 * @param actorType       who acted
 * @param actorId         staff or customer identifier; {@code null} for guests and the system
 * @param action          action code, for example {@code STAFF_CREATED}
 * @param outcome         success, failure, or refusal
 * @param resourceType    kind of record affected, for example {@code STAFF_ACCOUNT}
 * @param resourceId      identifier of the record, if any
 * @param previousValues  changed fields before
 * @param newValues       changed fields after
 * @param reason          stated reason where one is required
 * @param approvalRequestId related approval, if any
 */
public record AuditEntry(ActorType actorType, UUID actorId, String action, AuditOutcome outcome, String resourceType,
        String resourceId, Map<String, ?> previousValues, Map<String, ?> newValues, String reason,
        UUID approvalRequestId) {

    public AuditEntry {
        Objects.requireNonNull(actorType, "actorType");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(resourceType, "resourceType");
        if ((actorType == ActorType.STAFF || actorType == ActorType.CUSTOMER) && actorId == null) {
            throw new IllegalArgumentException("A staff or customer actor needs an identifier");
        }
    }

    public static Builder staff(UUID staffId, String action) {
        return new Builder(ActorType.STAFF, staffId, action);
    }

    public static Builder customer(UUID customerId, String action) {
        return new Builder(ActorType.CUSTOMER, customerId, action);
    }

    public static Builder guest(String action) {
        return new Builder(ActorType.GUEST, null, action);
    }

    public static Builder system(String action) {
        return new Builder(ActorType.SYSTEM, null, action);
    }

    public static final class Builder {
        private final ActorType actorType;
        private final UUID actorId;
        private final String action;
        private AuditOutcome outcome = AuditOutcome.SUCCESS;
        private String resourceType;
        private String resourceId;
        private Map<String, ?> previousValues;
        private Map<String, ?> newValues;
        private String reason;
        private UUID approvalRequestId;

        private Builder(ActorType actorType, UUID actorId, String action) {
            this.actorType = actorType;
            this.actorId = actorId;
            this.action = action;
        }

        public Builder resource(String type, Object id) {
            this.resourceType = type;
            this.resourceId = id == null ? null : id.toString();
            return this;
        }

        public Builder outcome(AuditOutcome value) {
            this.outcome = value;
            return this;
        }

        public Builder previous(Map<String, ?> values) {
            this.previousValues = values;
            return this;
        }

        public Builder next(Map<String, ?> values) {
            this.newValues = values;
            return this;
        }

        public Builder reason(String value) {
            this.reason = value;
            return this;
        }

        public Builder approval(UUID id) {
            this.approvalRequestId = id;
            return this;
        }

        public AuditEntry build() {
            return new AuditEntry(actorType, actorId, action, outcome, resourceType, resourceId, previousValues,
                    newValues, reason, approvalRequestId);
        }
    }
}
