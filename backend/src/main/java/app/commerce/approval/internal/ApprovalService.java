package app.commerce.approval.internal;

import java.security.MessageDigest;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import app.commerce.approval.ApprovalCodes;
import app.commerce.approval.ApprovalState;
import app.commerce.approval.ApprovalView;
import app.commerce.approval.ApprovedOperation;
import app.commerce.approval.ApprovedOperationExecutor;
import app.commerce.approval.Approvals;
import app.commerce.approval.NewApprovalRequest;
import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.json.CanonicalJson;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.security.Permission;
import app.commerce.shared.security.StaffNameDirectory;
import app.commerce.shared.text.Texts;
import app.commerce.shared.web.PageResponse;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Request, decision, execution, and withdrawal of sensitive operations (WF-16, SECURITY_ARCHITECTURE.md Section 7,
 * ADR-012). People are compared, not roles: one person holding several roles still cannot approve their own request or
 * execute what they approved (NFR-SEC-017). There is no bypass; the oversight arrangement (FR-STA-008) is Milestone 5
 * and Conditional, so it is not available. The same separation rules are CHECK constraints on {@code approval_request}.
 */
@Service
class ApprovalService implements Approvals {

    static final int MAX_REASON = 1000;

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final Clock clock;
    private final AuditLog audit;
    private final Map<String, ApprovedOperationExecutor> executors;
    private final ObjectProvider<StaffNameDirectory> names;
    private final ApplicationEventPublisher events;

    ApprovalService(JdbcClient jdbc, JsonMapper json, Clock clock, AuditLog audit,
            List<ApprovedOperationExecutor> executors, ObjectProvider<StaffNameDirectory> names,
            ApplicationEventPublisher events) {
        this.jdbc = jdbc;
        this.json = json;
        this.clock = clock;
        this.audit = audit;
        this.executors = executors.stream()
            .collect(Collectors.toUnmodifiableMap(ApprovedOperationExecutor::operationType, Function.identity()));
        this.names = names;
        this.events = events;
    }

    private void announce(Row row, ApprovalState state) {
        events.publishEvent(new app.commerce.approval.ApprovalStateChanged(row.id(), row.operationType(),
                row.subjectType(), row.subjectId(), state));
    }

    record Policy(String operationType, Boolean requiresApproval, Permission approve, Permission execute,
            boolean distinctExecutorRequired) {
    }

    record Row(UUID id, String operationType, String subjectType, UUID subjectId, JsonNode proposal,
            byte[] proposalHash, boolean distinctExecutorRequired, String reason, ApprovalState state,
            UUID requestedBy, java.time.Instant requestedAt, UUID decidedBy, java.time.Instant decidedAt,
            String decisionReason, UUID executedBy, java.time.Instant executedAt, long version) {
    }

    // ---- request -------------------------------------------------------------------------------------------

    @Override
    @Transactional
    public ApprovalView request(NewApprovalRequest request) {
        UUID requester = CurrentPrincipal.staffId();
        Policy policy = policy(request.operationType())
            .orElseThrow(() -> unavailable(request.operationType()));
        if (policy.requiresApproval() == null) {
            throw new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ProblemCodes.POLICY_NOT_CONFIGURED,
                    "Whether this operation needs approval has not been decided, so it cannot be requested.");
        }
        if (!policy.requiresApproval() || !executors.containsKey(policy.operationType())) {
            throw unavailable(request.operationType());
        }
        String reason = requireReason(request.reason());
        JsonNode proposal = json.valueToTree(request.proposal());
        byte[] hash = CanonicalJson.sha256(json, proposal);
        UUID id = jdbc.sql("""
                insert into approval_request (operation_type, subject_type, subject_id, proposal, proposal_hash,
                    distinct_executor_required, reason, requested_by, requested_at)
                values (:type, :subjectType, :subjectId, cast(:proposal as jsonb), :hash, :distinct, :reason,
                    :requester, :now)
                returning id""")
            .param("type", policy.operationType()).param("subjectType", request.subjectType())
            .param("subjectId", request.subjectId()).param("proposal", json.writeValueAsString(proposal))
            .param("hash", hash).param("distinct", policy.distinctExecutorRequired()).param("reason", reason)
            .param("requester", requester).param("now", Timestamp.from(clock.instant()))
            .query(UUID.class).single();
        audit.record(AuditEntry.staff(requester, "APPROVAL_REQUESTED")
            .resource("APPROVAL_REQUEST", id)
            .next(Map.of("operationType", policy.operationType(), "subjectType", request.subjectType(),
                "subjectId", request.subjectId().toString(), "proposal", json.convertValue(proposal, Map.class)))
            .reason(reason).approval(id).build());
        return view(load(id, false).orElseThrow(), requester);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean available(String operationType) {
        return policy(operationType).map(p -> Boolean.TRUE.equals(p.requiresApproval())
                && executors.containsKey(operationType)).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Boolean> requiresApproval(String operationType) {
        return policy(operationType).map(Policy::requiresApproval);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean openRequestExists(String operationType, String subjectType, UUID subjectId) {
        return jdbc.sql("""
                select exists (select 1 from approval_request where operation_type = :type
                    and subject_type = :subjectType and subject_id = :subjectId and state in ('PENDING', 'APPROVED'))""")
            .param("type", operationType).param("subjectType", subjectType).param("subjectId", subjectId)
            .query(Boolean.class).single();
    }

    // ---- decision --------------------------------------------------------------------------------------------

    @Transactional
    public ApprovalView decide(UUID id, boolean approve, String reasonText, long expectedVersion) {
        UUID approver = CurrentPrincipal.staffId();
        Row row = visibleForUpdate(id, approver);
        Policy policy = policy(row.operationType()).orElseThrow(() -> unavailable(row.operationType()));
        String action = approve ? "APPROVAL_APPROVED" : "APPROVAL_REJECTED";
        if (!CurrentPrincipal.has(policy.approve())) {
            throw denied(row, approver, action, ProblemCodes.FORBIDDEN, "You may not decide this request.");
        }
        if (approver.equals(row.requestedBy())) {
            throw denied(row, approver, action, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot decide a request you made.");
        }
        if ("STAFF".equals(row.subjectType()) && approver.equals(row.subjectId())) {
            throw denied(row, approver, action, ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot decide a request that changes your own access.");
        }
        requireState(row, ApprovalState.PENDING);
        checkVersion(row, expectedVersion);
        if (approve) {
            ApprovedOperationExecutor handler = executors.get(row.operationType());
            if (handler != null) {
                try {
                    handler.checkApprover(approver, row.subjectType(), row.subjectId(), new ApprovedOperation(row.id(),
                            row.operationType(), row.subjectType(), row.subjectId(), row.proposal(), row.requestedBy(),
                            null, null));
                } catch (ProblemException refused) {
                    audit.recordIndependently(AuditEntry.staff(approver, action).outcome(AuditOutcome.FAILURE)
                        .resource("APPROVAL_REQUEST", id).approval(id).build());
                    throw refused;
                }
            }
        }
        String reason = Texts.cleanOrNull(reasonText);
        if (!approve && reason == null) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "A reason is required to reject a request.",
                    Map.of("errors", List.of(Map.of("field", "reason", "code", "REQUIRED"))));
        }
        if (reason != null && reason.length() > MAX_REASON) {
            throw tooLong("reason");
        }
        jdbc.sql("""
                update approval_request set state = :state, decided_by = :approver, decided_at = :now,
                    decision_reason = :reason, version = version + 1
                where id = :id and state = 'PENDING'""")
            .param("state", approve ? "APPROVED" : "REJECTED").param("approver", approver)
            .param("now", Timestamp.from(clock.instant())).param("reason", reason).param("id", id).update();
        audit.record(AuditEntry.staff(approver, action).resource("APPROVAL_REQUEST", id)
            .previous(Map.of("state", "PENDING")).next(Map.of("state", approve ? "APPROVED" : "REJECTED"))
            .reason(reason).approval(id).build());
        announce(row, approve ? ApprovalState.APPROVED : ApprovalState.REJECTED);
        return view(load(id, false).orElseThrow(), approver);
    }

    // ---- execution -------------------------------------------------------------------------------------------

    @Transactional
    public ExecutionResult execute(UUID id, long expectedVersion) {
        UUID executor = CurrentPrincipal.staffId();
        Row row = visibleForUpdate(id, executor);
        Policy policy = policy(row.operationType()).orElseThrow(() -> unavailable(row.operationType()));
        if (!CurrentPrincipal.has(policy.execute())) {
            throw denied(row, executor, "APPROVAL_EXECUTED", ProblemCodes.FORBIDDEN,
                    "You may not execute this request.");
        }
        requireState(row, ApprovalState.APPROVED);
        checkVersion(row, expectedVersion);
        if (executor.equals(row.decidedBy())) {
            throw denied(row, executor, "APPROVAL_EXECUTED", ApprovalCodes.APPROVER_CANNOT_EXECUTE,
                    "The person who approved a request cannot execute it.");
        }
        if (row.distinctExecutorRequired() && executor.equals(row.requestedBy())) {
            throw denied(row, executor, "APPROVAL_EXECUTED", ApprovalCodes.REQUESTER_CANNOT_EXECUTE,
                    "For this operation the requester cannot execute the request.");
        }
        if ("STAFF".equals(row.subjectType()) && executor.equals(row.subjectId())) {
            throw denied(row, executor, "APPROVAL_EXECUTED", ApprovalCodes.SELF_APPROVAL_NOT_ALLOWED,
                    "You cannot execute a request that changes your own access.");
        }
        if (!MessageDigest.isEqual(CanonicalJson.sha256(json, row.proposal()), row.proposalHash())) {
            audit.recordIndependently(AuditEntry.staff(executor, "APPROVAL_INTEGRITY_FAILED")
                .outcome(AuditOutcome.FAILURE).resource("APPROVAL_REQUEST", id).approval(id).build());
            throw new ProblemException(HttpStatus.CONFLICT, ApprovalCodes.PROPOSAL_INTEGRITY_FAILED,
                    "The stored proposal does not match its approval and cannot be executed.");
        }
        ApprovedOperationExecutor handler = executors.get(row.operationType());
        if (handler == null) {
            throw unavailable(row.operationType());
        }
        Map<String, Object> result = handler.execute(new ApprovedOperation(id, row.operationType(),
                row.subjectType(), row.subjectId(), row.proposal(), row.requestedBy(), row.decidedBy(), executor));
        int updated = jdbc.sql("""
                update approval_request set state = 'EXECUTED', executed_by = :executor, executed_at = :now,
                    version = version + 1
                where id = :id and state = 'APPROVED'""")
            .param("executor", executor).param("now", Timestamp.from(clock.instant())).param("id", id).update();
        if (updated != 1) {
            throw new IllegalStateException("Approval request changed while locked");
        }
        audit.record(AuditEntry.staff(executor, "APPROVAL_EXECUTED").resource("APPROVAL_REQUEST", id)
            .previous(Map.of("state", "APPROVED")).next(Map.of("state", "EXECUTED", "result", result))
            .approval(id).build());
        announce(row, ApprovalState.EXECUTED);
        return new ExecutionResult(view(load(id, false).orElseThrow(), executor), result);
    }

    record ExecutionResult(ApprovalView request, Map<String, Object> result) {
    }

    // ---- withdrawal ------------------------------------------------------------------------------------------

    @Transactional
    public ApprovalView withdraw(UUID id, long expectedVersion) {
        UUID actor = CurrentPrincipal.staffId();
        Row row = visibleForUpdate(id, actor);
        if (!actor.equals(row.requestedBy())) {
            throw denied(row, actor, "APPROVAL_WITHDRAWN", ProblemCodes.FORBIDDEN,
                    "Only the requester can withdraw a request.");
        }
        if (row.state() != ApprovalState.PENDING && row.state() != ApprovalState.APPROVED) {
            throw invalidState(row);
        }
        checkVersion(row, expectedVersion);
        jdbc.sql("update approval_request set state = 'WITHDRAWN', version = version + 1 where id = :id")
            .param("id", id).update();
        audit.record(AuditEntry.staff(actor, "APPROVAL_WITHDRAWN").resource("APPROVAL_REQUEST", id)
            .previous(Map.of("state", row.state().name())).next(Map.of("state", "WITHDRAWN")).approval(id).build());
        announce(row, ApprovalState.WITHDRAWN);
        return view(load(id, false).orElseThrow(), actor);
    }

    // ---- queries ---------------------------------------------------------------------------------------------

    enum Queue {
        /** Pending requests the viewer may decide (not their own). */
        AWAITING_MY_DECISION,
        /** Requests the viewer made. */
        MINE,
        /** Approved requests the viewer may execute. */
        AWAITING_EXECUTION,
        /** Everything visible to the viewer. */
        ALL
    }

    @Transactional(readOnly = true)
    public PageResponse<ApprovalView> list(Queue queue, ApprovalState state, String operationType, int page, int size) {
        UUID viewer = CurrentPrincipal.staffId();
        Set<Permission> permissions = CurrentPrincipal.permissions();
        List<Policy> policies = policies();
        List<String> decidable = policies.stream().filter(p -> permissions.contains(p.approve()))
            .map(Policy::operationType).toList();
        List<String> executable = policies.stream().filter(p -> permissions.contains(p.execute()))
            .map(Policy::operationType).toList();
        Set<String> visible = new HashSet<>(decidable);
        visible.addAll(executable);

        StringBuilder where = new StringBuilder();
        Map<String, Object> params = new HashMap<>();
        params.put("viewer", viewer);
        params.put("visible", visible.isEmpty() ? List.of("-") : List.copyOf(visible));
        switch (queue) {
            case AWAITING_MY_DECISION -> {
                where.append("state = 'PENDING' and requested_by <> :viewer and operation_type in (:decidable)"
                        + " and not (subject_type = 'STAFF' and subject_id = :viewer)");
                params.put("decidable", decidable.isEmpty() ? List.of("-") : decidable);
            }
            case MINE -> where.append("requested_by = :viewer");
            case AWAITING_EXECUTION -> {
                where.append("state = 'APPROVED' and decided_by <> :viewer and operation_type in (:executable)"
                        + " and not (subject_type = 'STAFF' and subject_id = :viewer)");
                params.put("executable", executable.isEmpty() ? List.of("-") : executable);
            }
            case ALL -> where.append("(requested_by = :viewer or operation_type in (:visible))");
        }
        if (state != null) {
            where.append(" and state = :state");
            params.put("state", state.name());
        }
        if (operationType != null) {
            where.append(" and operation_type = :type");
            params.put("type", operationType);
        }
        long total = jdbc.sql("select count(*) from approval_request where " + where).params(params)
            .query(Long.class).single();
        params.put("limit", size);
        params.put("offset", (long) page * size);
        List<Row> rows = jdbc.sql("select * from approval_request where " + where
                + " order by requested_at desc, id desc limit :limit offset :offset")
            .params(params).query(this::row).list();
        return PageResponse.of(views(rows, viewer), page, size, total);
    }

    @Transactional(readOnly = true)
    public ApprovalView get(UUID id) {
        UUID viewer = CurrentPrincipal.staffId();
        Row row = load(id, false).filter(r -> visibleTo(r, viewer)).orElseThrow(ApprovalService::notFound);
        return view(row, viewer);
    }

    @Transactional(readOnly = true)
    public List<PolicyView> policyViews() {
        return policies().stream().map(p -> new PolicyView(p.operationType(), p.requiresApproval(), p.approve().name(),
                p.execute().name(), p.distinctExecutorRequired(), executors.containsKey(p.operationType()))).toList();
    }

    record PolicyView(String operationType, Boolean requiresApproval, String approvePermission,
            String executePermission, boolean distinctExecutorRequired, boolean implemented) {
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    private Row visibleForUpdate(UUID id, UUID viewer) {
        Row row = load(id, true).orElseThrow(ApprovalService::notFound);
        if (!visibleTo(row, viewer)) {
            throw notFound();
        }
        return row;
    }

    private boolean visibleTo(Row row, UUID viewer) {
        if (viewer.equals(row.requestedBy())) {
            return true;
        }
        return policy(row.operationType())
            .map(p -> CurrentPrincipal.has(p.approve()) || CurrentPrincipal.has(p.execute())).orElse(false);
    }

    private Optional<Row> load(UUID id, boolean forUpdate) {
        return jdbc.sql("select * from approval_request where id = :id" + (forUpdate ? " for update" : ""))
            .param("id", id).query(this::row).optional();
    }

    private Optional<Policy> policy(String operationType) {
        return policies().stream().filter(p -> p.operationType().equals(operationType)).findFirst();
    }

    private List<Policy> policies() {
        return jdbc.sql("select * from approval_policy order by operation_type")
            .query((rs, n) -> new Policy(rs.getString("operation_type"),
                    (Boolean) rs.getObject("requires_approval"),
                    Permission.fromCode(rs.getString("approve_permission")).orElseThrow(),
                    Permission.fromCode(rs.getString("execute_permission")).orElseThrow(),
                    rs.getBoolean("distinct_executor_required")))
            .list();
    }

    private Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getString("operation_type"), rs.getString("subject_type"),
                rs.getObject("subject_id", UUID.class), json.readTree(rs.getString("proposal")),
                rs.getBytes("proposal_hash"), rs.getBoolean("distinct_executor_required"), rs.getString("reason"),
                ApprovalState.valueOf(rs.getString("state")), rs.getObject("requested_by", UUID.class),
                instant(rs, "requested_at"), rs.getObject("decided_by", UUID.class), instant(rs, "decided_at"),
                rs.getString("decision_reason"), rs.getObject("executed_by", UUID.class), instant(rs, "executed_at"),
                rs.getLong("version"));
    }

    private static java.time.Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }

    private ApprovalView view(Row row, UUID viewer) {
        return views(List.of(row), viewer).getFirst();
    }

    private List<ApprovalView> views(List<Row> rows, UUID viewer) {
        Set<UUID> people = new HashSet<>();
        rows.forEach(r -> {
            people.add(r.requestedBy());
            if (r.decidedBy() != null) {
                people.add(r.decidedBy());
            }
            if (r.executedBy() != null) {
                people.add(r.executedBy());
            }
        });
        Map<UUID, String> resolved = names.getIfAvailable(() -> ids -> Map.of()).namesOf(people);
        Map<String, Policy> policies = new LinkedHashMap<>();
        policies().forEach(p -> policies.put(p.operationType(), p));
        List<ApprovalView> result = new ArrayList<>();
        for (Row r : rows) {
            Policy p = policies.get(r.operationType());
            boolean ownAccess = "STAFF".equals(r.subjectType()) && viewer.equals(r.subjectId());
            boolean canDecide = p != null && r.state() == ApprovalState.PENDING && !viewer.equals(r.requestedBy())
                    && !ownAccess && CurrentPrincipal.has(p.approve());
            boolean canExecute = p != null && r.state() == ApprovalState.APPROVED && !viewer.equals(r.decidedBy())
                    && !(r.distinctExecutorRequired() && viewer.equals(r.requestedBy())) && !ownAccess
                    && CurrentPrincipal.has(p.execute()) && executors.containsKey(r.operationType());
            boolean canWithdraw = viewer.equals(r.requestedBy())
                    && (r.state() == ApprovalState.PENDING || r.state() == ApprovalState.APPROVED);
            result.add(new ApprovalView(r.id(), r.operationType(), r.subjectType(), r.subjectId(), r.proposal(),
                    r.reason(), r.state(), person(r.requestedBy(), resolved), r.requestedAt(),
                    person(r.decidedBy(), resolved), r.decidedAt(), r.decisionReason(), person(r.executedBy(), resolved),
                    r.executedAt(), r.distinctExecutorRequired(), r.version(),
                    new ApprovalView.AllowedActions(canDecide, canDecide, canExecute, canWithdraw)));
        }
        return result;
    }

    private static ApprovalView.Person person(UUID id, Map<UUID, String> names) {
        return id == null ? null : new ApprovalView.Person(id, names.get(id));
    }

    private ProblemException denied(Row row, UUID actor, String action, String code, String detail) {
        audit.recordIndependently(AuditEntry.staff(actor, action).outcome(AuditOutcome.DENIED)
            .resource("APPROVAL_REQUEST", row.id()).next(Map.of("refusal", code)).approval(row.id()).build());
        return new ProblemException(HttpStatus.FORBIDDEN, code, detail);
    }

    private static void requireState(Row row, ApprovalState expected) {
        if (row.state() != expected) {
            throw invalidState(row);
        }
    }

    private static ProblemException invalidState(Row row) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                "The request is " + row.state().name().toLowerCase(java.util.Locale.ROOT) + ".",
                Map.of("currentState", row.state().name()));
    }

    private static void checkVersion(Row row, long expected) {
        if (expected >= 0 && expected != row.version()) {
            throw new ProblemException(HttpStatus.PRECONDITION_FAILED, ProblemCodes.VERSION_CONFLICT,
                    "The request was changed by someone else. Reload it and try again.",
                    Map.of("currentVersion", app.commerce.shared.web.Versions.etag(row.version())));
        }
    }

    static String requireReason(String value) {
        String reason = Texts.cleanOrNull(value);
        if (reason == null) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "A reason is required.",
                    Map.of("errors", List.of(Map.of("field", "reason", "code", "REQUIRED"))));
        }
        if (reason.length() > MAX_REASON) {
            throw tooLong("reason");
        }
        return reason;
    }

    private static ProblemException tooLong(String field) {
        return new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, "The value is too long.",
                Map.of("errors", List.of(Map.of("field", field, "code", "TOO_LONG"))));
    }

    private static ProblemException unavailable(String operationType) {
        return new ProblemException(HttpStatus.UNPROCESSABLE_CONTENT, ApprovalCodes.OPERATION_NOT_AVAILABLE,
                "Operation " + operationType + " is not available.");
    }

    private static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND,
                "The approval request does not exist or is not visible to you.");
    }
}
