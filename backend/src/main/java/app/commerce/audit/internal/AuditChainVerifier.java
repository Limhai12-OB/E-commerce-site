package app.commerce.audit.internal;

import java.security.MessageDigest;
import java.util.Optional;
import java.util.UUID;

import app.commerce.shared.json.CanonicalJson;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import app.commerce.shared.jobs.ScheduledJobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Recomputes the audit hash chain and reports the first record whose content or link does not match
 * (MODULE_DESIGN.md Section 4.2, "chain verification job reports breaks"). Detection only: nothing is corrected.
 */
@Service
public class AuditChainVerifier {

    private static final Logger log = LoggerFactory.getLogger(AuditChainVerifier.class);

    private final JdbcClient jdbc;
    private final JsonMapper json;

    private final ScheduledJobs jobs;

    AuditChainVerifier(JdbcClient jdbc, JsonMapper json, ScheduledJobs jobs) {
        this.jobs = jobs;
        this.jdbc = jdbc;
        this.json = json;
    }

    /** The sequence number of the first broken record, or empty when the whole chain verifies. */
    @Transactional(readOnly = true)
    public Optional<Long> firstBreak() {
        byte[][] previous = {null};
        Long[] broken = {null};
        jdbc.sql("""
                select sequence_number, id, occurred_at, actor_type, actor_id, action, outcome, resource_type,
                       resource_id, previous_values::text as pv, new_values::text as nv, reason, approval_request_id,
                       under_oversight, correlation_id, previous_hash, record_hash
                from audit_record order by sequence_number""")
            .query(rs -> {
                if (broken[0] != null) {
                    return;
                }
                byte[] storedPrevious = rs.getBytes("previous_hash");
                var fields = new JdbcAuditLog.ChainFields(rs.getObject("id", UUID.class),
                        rs.getTimestamp("occurred_at").toInstant(), rs.getString("actor_type"),
                        rs.getObject("actor_id", UUID.class), rs.getString("action"), rs.getString("outcome"),
                        rs.getString("resource_type"), rs.getString("resource_id"), canonical(rs.getString("pv")),
                        canonical(rs.getString("nv")), rs.getString("reason"),
                        rs.getObject("approval_request_id", UUID.class), rs.getBoolean("under_oversight"),
                        rs.getString("correlation_id"), storedPrevious);
                boolean linkOk = previous[0] == null ? storedPrevious == null
                        : storedPrevious != null && MessageDigest.isEqual(previous[0], storedPrevious);
                boolean hashOk = MessageDigest.isEqual(fields.hash(), rs.getBytes("record_hash"));
                if (!linkOk || !hashOk) {
                    broken[0] = rs.getLong("sequence_number");
                }
                previous[0] = rs.getBytes("record_hash");
            });
        return Optional.ofNullable(broken[0]);
    }

    @Scheduled(cron = "${app.audit.chain-verification-cron:0 30 2 * * *}", zone = "UTC")
    void verifyDaily() {
        jobs.runOnce("audit-chain-verification", java.time.Duration.ofMinutes(30), () -> {
            Optional<Long> broken = firstBreak();
            if (broken.isPresent()) {
                log.error("Audit chain verification failed at sequence number {}", broken.get());
                throw new ScheduledJobs.FindingException("audit chain broken");
            }
            log.info("Audit chain verified");
            return 0;
        });
    }

    private String canonical(String text) {
        if (text == null) {
            return "";
        }
        JsonNode node = json.readTree(text);
        return CanonicalJson.of(json, node);
    }
}
