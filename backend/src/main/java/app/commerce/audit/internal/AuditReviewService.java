package app.commerce.audit.internal;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.ActorType;
import app.commerce.audit.AuditOutcome;
import app.commerce.audit.AuditRecordView;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.security.StaffNameDirectory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/**
 * Audit review (FR-ADM-009, SCR-A-027): filters by period, person, action, record, and outcome; cursor pages in
 * reverse chronological order. A reviewer never sees records of their own actions (PG-AUD, SECURITY_ARCHITECTURE.md
 * Section 6.3).
 */
@Service
class AuditReviewService implements app.commerce.audit.AuditHistory {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final ObjectProvider<StaffNameDirectory> names;

    AuditReviewService(JdbcClient jdbc, JsonMapper json, ObjectProvider<StaffNameDirectory> names) {
        this.jdbc = jdbc;
        this.json = json;
        this.names = names;
    }

    record Filter(Instant from, Instant to, UUID actorId, String action, String resourceType, String resourceId,
            AuditOutcome outcome) {
    }

    record CursorPage(List<AuditRecordView> items, String nextCursor) {
    }

    @PreAuthorize("hasAuthority('AUDIT_VIEW')")
    @Transactional(readOnly = true)
    public CursorPage list(Filter filter, Long before, int size) {
        CurrentPrincipal.require(Permission.AUDIT_VIEW);
        UUID viewer = CurrentPrincipal.staffId();
        StringBuilder sql = new StringBuilder("""
                select * from audit_record
                where (actor_id is null or actor_id <> :viewer)""");
        Map<String, Object> params = new java.util.HashMap<>();
        params.put("viewer", viewer);
        if (before != null) {
            sql.append(" and sequence_number < :before");
            params.put("before", before);
        }
        if (filter.from() != null) {
            sql.append(" and occurred_at >= :from");
            params.put("from", Timestamp.from(filter.from()));
        }
        if (filter.to() != null) {
            sql.append(" and occurred_at < :to");
            params.put("to", Timestamp.from(filter.to()));
        }
        if (filter.actorId() != null) {
            sql.append(" and actor_id = :actorId");
            params.put("actorId", filter.actorId());
        }
        if (filter.action() != null) {
            sql.append(" and action = :action");
            params.put("action", filter.action());
        }
        if (filter.resourceType() != null) {
            sql.append(" and resource_type = :resourceType");
            params.put("resourceType", filter.resourceType());
        }
        if (filter.resourceId() != null) {
            sql.append(" and resource_id = :resourceId");
            params.put("resourceId", filter.resourceId());
        }
        if (filter.outcome() != null) {
            sql.append(" and outcome = :outcome");
            params.put("outcome", filter.outcome().name());
        }
        sql.append(" order by sequence_number desc limit :limit");
        params.put("limit", size + 1);
        List<Row> rows = new ArrayList<>(jdbc.sql(sql.toString()).params(params).query(this::row).list());
        String next = null;
        if (rows.size() > size) {
            rows = new ArrayList<>(rows.subList(0, size));
            next = Long.toString(rows.getLast().sequenceNumber());
        }
        return new CursorPage(views(rows), next);
    }

    @PreAuthorize("hasAuthority('AUDIT_VIEW')")
    @Transactional(readOnly = true)
    public Optional<AuditRecordView> get(UUID id) {
        CurrentPrincipal.require(Permission.AUDIT_VIEW);
        UUID viewer = CurrentPrincipal.staffId();
        return jdbc.sql("select * from audit_record where id = :id and (actor_id is null or actor_id <> :viewer)")
            .param("id", id).param("viewer", viewer)
            .query(this::row).optional()
            .map(row -> views(List.of(row)).getFirst());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditRecordView> of(String resourceType, String resourceId, int limit) {
        return views(jdbc.sql("""
                select * from audit_record where resource_type = :type and resource_id = :id
                order by sequence_number desc limit :limit""")
            .param("type", resourceType).param("id", resourceId).param("limit", Math.min(Math.max(limit, 1), 200))
            .query(this::row).list());
    }

    private record Row(long sequenceNumber, AuditRecordView partial) {
    }

    private Row row(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        String pv = rs.getString("previous_values");
        String nv = rs.getString("new_values");
        return new Row(rs.getLong("sequence_number"), new AuditRecordView(rs.getObject("id", UUID.class),
                rs.getLong("sequence_number"), rs.getTimestamp("occurred_at").toInstant(),
                ActorType.valueOf(rs.getString("actor_type")), rs.getObject("actor_id", UUID.class), null,
                rs.getString("action"), AuditOutcome.valueOf(rs.getString("outcome")), rs.getString("resource_type"),
                rs.getString("resource_id"), pv == null ? null : json.readTree(pv),
                nv == null ? null : json.readTree(nv), rs.getString("reason"),
                rs.getObject("approval_request_id", UUID.class), rs.getString("correlation_id")));
    }

    private List<AuditRecordView> views(List<Row> rows) {
        Set<UUID> staff = new HashSet<>();
        rows.forEach(r -> {
            if (r.partial().actorType() == ActorType.STAFF) {
                staff.add(r.partial().actorId());
            }
        });
        Map<UUID, String> resolved = staff.isEmpty() ? Map.of()
                : names.getIfAvailable(() -> ids -> Map.of()).namesOf(staff);
        return rows.stream().map(Row::partial).map(v -> new AuditRecordView(v.id(), v.sequenceNumber(),
                v.occurredAt(), v.actorType(), v.actorId(),
                v.actorType() == ActorType.STAFF ? resolved.get(v.actorId()) : null, v.action(), v.outcome(),
                v.resourceType(), v.resourceId(), v.previousValues(), v.newValues(), v.reason(),
                v.approvalRequestId(), v.correlationId())).toList();
    }
}
