package app.commerce.audit.internal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;

import app.commerce.shared.json.CanonicalJson;

import org.slf4j.MDC;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Appends records to {@code audit_record} with a hash chain (NFR-OBS-010). Appends are serialized by a transaction-level
 * advisory lock, so each record's {@code previous_hash} is the hash of the record committed just before it and the
 * {@code sequence_number} order is the commit order. The runtime role can only insert and read the table, and a
 * trigger refuses updates and deletes; the chain makes changes by a privileged database user detectable.
 */
@Service
class JdbcAuditLog implements AuditLog {

    /** Advisory lock key of the audit chain ("AUDT"). */
    static final long CHAIN_LOCK = 0x41554454L;

    /** Bound to a transaction that holds the chain lock. */
    private static final Object LOCK_HELD = new Object();

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final Clock clock;
    private final TransactionTemplate independent;

    JdbcAuditLog(JdbcClient jdbc, JsonMapper json, Clock clock, PlatformTransactionManager transactions) {
        this.jdbc = jdbc;
        this.json = json;
        this.clock = clock;
        this.independent = new TransactionTemplate(transactions);
        this.independent.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(AuditEntry entry) {
        append(entry);
    }

    /**
     * Writes in a transaction of its own. When the caller's transaction already holds the chain lock (it has recorded
     * something), a second transaction would wait for that lock forever; the record is then written as soon as the
     * caller's transaction ends, whether it commits or rolls back.
     */
    @Override
    public void recordIndependently(AuditEntry entry) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.hasResource(LOCK_HELD)) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    independent.executeWithoutResult(s -> append(entry));
                }
            });
            return;
        }
        independent.executeWithoutResult(s -> append(entry));
    }

    private void append(AuditEntry entry) {
        jdbc.sql("select pg_advisory_xact_lock(:key)").param("key", CHAIN_LOCK).query(Object.class).single();
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && !TransactionSynchronizationManager.hasResource(LOCK_HELD)) {
            TransactionSynchronizationManager.bindResource(LOCK_HELD, Boolean.TRUE);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void suspend() {
                    TransactionSynchronizationManager.unbindResourceIfPossible(LOCK_HELD);
                }

                @Override
                public void resume() {
                    TransactionSynchronizationManager.bindResource(LOCK_HELD, Boolean.TRUE);
                }

                @Override
                public void afterCompletion(int status) {
                    TransactionSynchronizationManager.unbindResourceIfPossible(LOCK_HELD);
                }
            });
        }
        byte[] previousHash = jdbc.sql("select record_hash from audit_record order by sequence_number desc limit 1")
            .query(byte[].class).optional().orElse(null);

        UUID id = UUID.randomUUID();
        Instant occurredAt = clock.instant().truncatedTo(ChronoUnit.MICROS);
        JsonNode previous = toJson(Redaction.redact(entry.previousValues()));
        JsonNode next = toJson(Redaction.redact(entry.newValues()));
        String correlationId = MDC.get("correlationId");
        String reason = entry.reason() == null ? null : entry.reason().strip();

        ChainFields fields = new ChainFields(id, occurredAt, entry.actorType().name(), entry.actorId(), entry.action(),
                entry.outcome().name(), entry.resourceType(), entry.resourceId(), CanonicalJson.of(json, previous),
                CanonicalJson.of(json, next), reason, entry.approvalRequestId(), false, correlationId, previousHash);

        jdbc.sql("""
                insert into audit_record (id, occurred_at, actor_type, actor_id, action, outcome, resource_type,
                    resource_id, previous_values, new_values, reason, approval_request_id, under_oversight,
                    correlation_id, previous_hash, record_hash)
                values (:id, :occurredAt, :actorType, :actorId, :action, :outcome, :resourceType, :resourceId,
                    cast(:previousValues as jsonb), cast(:newValues as jsonb), :reason, :approvalRequestId, false,
                    :correlationId, :previousHash, :recordHash)""")
            .param("id", id)
            .param("occurredAt", Timestamp.from(occurredAt))
            .param("actorType", entry.actorType().name())
            .param("actorId", entry.actorId())
            .param("action", entry.action())
            .param("outcome", entry.outcome().name())
            .param("resourceType", entry.resourceType())
            .param("resourceId", entry.resourceId())
            .param("previousValues", previous == null ? null : json.writeValueAsString(previous))
            .param("newValues", next == null ? null : json.writeValueAsString(next))
            .param("reason", reason)
            .param("approvalRequestId", entry.approvalRequestId())
            .param("correlationId", correlationId)
            .param("previousHash", previousHash)
            .param("recordHash", fields.hash())
            .update();
    }

    private JsonNode toJson(Map<String, Object> values) {
        return values == null ? null : json.valueToTree(values);
    }

    /** The fields covered by the record hash, in a fixed order (also used by {@link AuditChainVerifier}). */
    record ChainFields(UUID id, Instant occurredAt, String actorType, UUID actorId, String action, String outcome,
            String resourceType, String resourceId, String previousValues, String newValues, String reason,
            UUID approvalRequestId, boolean underOversight, String correlationId, byte[] previousHash) {

        byte[] hash() {
            String canonical = String.join("\u001f",
                    id.toString(),
                    occurredAt.truncatedTo(ChronoUnit.MICROS).toString(),
                    actorType,
                    actorId == null ? "" : actorId.toString(),
                    action,
                    outcome,
                    resourceType,
                    resourceId == null ? "" : resourceId,
                    previousValues,
                    newValues,
                    reason == null ? "" : reason,
                    approvalRequestId == null ? "" : approvalRequestId.toString(),
                    Boolean.toString(underOversight),
                    correlationId == null ? "" : correlationId,
                    previousHash == null ? "" : HexFormat.of().formatHex(previousHash));
            try {
                return MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
