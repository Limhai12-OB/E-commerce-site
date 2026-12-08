package app.commerce.fulfillment.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.fulfillment.FulfillmentEvent;
import app.commerce.ordering.OrderConfirmed;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.crypto.KeyedHash;
import app.commerce.shared.crypto.SecretBox;
import app.commerce.shared.security.CurrentPrincipal;
import app.commerce.shared.web.FieldErrors;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fulfillment of confirmed orders (Task 17A): initialization, work queues, preparation, delivery assignment, dispatch,
 * delivery outcomes, rescheduling, ready for pickup, reminders, and reviews (FR-DLV-002 to FR-DLV-012, FR-PUP-001 to
 * FR-PUP-012, WF-11 to WF-13). Collection is in {@link PickupService}.
 *
 * <p>Each staff operation is an explicit business step with its own permission, a state guard, and the fulfillment
 * version in {@code If-Match}. There is no endpoint that sets a state directly.
 */
@Service
class FulfillmentService {

    static final String DELIVERED = "DELIVERED";
    static final String FAILED = "FAILED";

    private final JdbcClient jdbc;
    private final FulfillmentStore store;
    private final OrderQuery orderQuery;
    private final OrderLifecycle orders;
    private final KeyedHash keyedHash;
    private final SecretBox secretBox;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    FulfillmentService(JdbcClient jdbc, FulfillmentStore store, OrderQuery orderQuery, OrderLifecycle orders,
            KeyedHash keyedHash, SecretBox secretBox, AuditLog audit, ApplicationEventPublisher events, Clock clock) {
        this.jdbc = jdbc;
        this.store = store;
        this.orderQuery = orderQuery;
        this.orders = orders;
        this.keyedHash = keyedHash;
        this.secretBox = secretBox;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    // ---- initialization -----------------------------------------------------------------------------------------

    /**
     * Creates the fulfillment record of a confirmed order (SM-02 side effect "fulfillment record created", FR-ORD-012),
     * inside the confirmation transaction. If this fails, the confirmation rolls back, so no confirmed order is left
     * without a fulfillment. A repeated event inserts nothing (unique order identifier).
     */
    @EventListener
    void onOrderConfirmed(OrderConfirmed event) {
        initialize(event.orderId(), null);
    }

    /** Returns true when the record was created now, false when it already existed. */
    boolean initialize(UUID orderId, UUID staffId) {
        OrderQuery.OrderSummary order = orderQuery.summary(orderId)
            .orElseThrow(() -> new IllegalStateException("Unknown order " + orderId));
        if (!"CONFIRMED".equals(order.state()) && !"IN_FULFILLMENT".equals(order.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "Only a confirmed order has a fulfillment.", Map.of("orderState", order.state()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        Optional<UUID> created = jdbc.sql("""
                insert into fulfillment (order_id, order_reference, method, state, created_at, updated_at)
                values (:order, :reference, :method, 'AWAITING_PREPARATION', :now, :now)
                on conflict (order_id) do nothing returning id""")
            .param("order", orderId).param("reference", order.reference().replace("-", ""))
            .param("method", order.fulfillmentMethod()).param("now", now).query(UUID.class).optional();
        if (created.isEmpty()) {
            return false;
        }
        for (OrderQuery.Line line : order.lines()) {
            jdbc.sql("insert into fulfillment_line (fulfillment_id, order_line_id, quantity) values (:f, :l, :q)")
                .param("f", created.get()).param("l", line.orderLineId()).param("q", line.quantity()).update();
        }
        orders.recordHistory(orderId, "FULFILLMENT", null, FulfillmentStates.AWAITING_PREPARATION, staffId, null);
        audit.record((staffId == null ? AuditEntry.system("FULFILLMENT_INITIALIZED")
                : AuditEntry.staff(staffId, "FULFILLMENT_INITIALIZED")).resource("FULFILLMENT", created.get())
            .next(Map.of("orderId", orderId.toString(), "method", order.fulfillmentMethod(),
                    "state", FulfillmentStates.AWAITING_PREPARATION))
            .build());
        return true;
    }

    record InitializeInput(String orderReference) {
    }

    record Initialized(DetailView view, boolean created) {
    }

    /**
     * Recovery step: creates the fulfillment of a confirmed order that has none. Normally confirmation creates it in
     * the same transaction; this is the safety net the task asks for, and it is idempotent.
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public Initialized initializeFor(InitializeInput input) {
        String reference = input == null ? null : input.orderReference();
        OrderQuery.OrderSummary order = orderQuery.findByReference(reference)
            .orElseThrow(() -> FieldErrors.invalid("orderReference", "UNKNOWN", "Unknown order."));
        orders.lock(order.id());
        boolean created = initialize(order.id(), CurrentPrincipal.staffId());
        return new Initialized(detail(store.byOrder(order.id()).orElseThrow()), created);
    }

    // ---- views --------------------------------------------------------------------------------------------------

    record Summary(UUID id, UUID orderId, String orderReference, String method, String state, Instant createdAt,
            Instant readyAt, Long waitingSeconds, Instant stockDeductedAt, Instant completedAt, String deliveryParty,
            boolean pickupCodeFlagged, long version) {
    }

    record LineView(UUID orderLineId, int lineNumber, String skuCode, Map<String, String> productName, int quantity,
            int preparedQuantity) {
    }

    record AssignmentView(UUID id, UUID deliveryPartyId, String deliveryPartyName, String kind, UUID assignedBy,
            Instant assignedAt, boolean current) {
    }

    record AttemptView(UUID id, int attemptNumber, UUID deliveryPartyId, String deliveryPartyName, UUID startedBy,
            Instant startedAt, String outcome, String failureReason, String note, UUID outcomeRecordedBy,
            Instant outcomeRecordedAt, String reviewDecision, UUID reviewedBy, Instant reviewedAt) {
    }

    record FollowUpView(UUID id, String kind, String decision, String note, UUID staffId, Instant occurredAt) {
    }

    /** The pickup code itself is never shown to staff (SECURITY_ARCHITECTURE.md Section 6). */
    record PickupCodeView(Instant issuedAt, int failedAttempts, Instant flaggedAt, Instant consumedAt,
            Instant invalidatedAt) {
    }

    record OrderView(String state, String paymentMethod, String paymentState,
            app.commerce.shared.money.Money amountDue, String contactName, String contactPhone,
            OrderQuery.DeliveryAddress deliveryAddress, OrderQuery.PickupLocation pickupLocation, String locale) {
    }

    record DetailView(UUID id, UUID orderId, String orderReference, String method, String state,
            Instant preparationStartedAt, UUID preparationStartedBy, Instant preparedAt, UUID preparedBy,
            Instant readyAt, Long waitingSeconds, Instant stockDeductedAt, UUID handoverBy, String collectorName,
            Instant completedAt, OrderView order, List<LineView> lines, AssignmentView currentAssignment,
            List<AttemptView> attempts, PickupCodeView pickupCode, List<FollowUpView> followUps,
            List<String> allowedActions, Instant createdAt, Instant updatedAt, long version) {
    }

    record HistoryView(UUID id, String orderReference, List<AssignmentView> assignments, List<AttemptView> attempts,
            List<FollowUpView> followUps) {
    }

    static final Set<String> SORTS = Set.of("createdAt,asc", "createdAt,desc", "waiting");

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public PageResponse<Summary> list(String method, String state, String reference, String sort, Integer page,
            Integer size) {
        int p = PageRequests.page(page);
        int s = PageRequests.size(size);
        StringBuilder where = new StringBuilder(" where true");
        Map<String, Object> params = new HashMap<>();
        if (method != null && !method.isBlank()) {
            if (!Set.of(FulfillmentStates.DELIVERY, FulfillmentStates.PICKUP).contains(method)) {
                throw FieldErrors.invalid("method", "INVALID_FILTER", "Use DELIVERY or PICKUP.");
            }
            where.append(" and f.method = :method");
            params.put("method", method);
        }
        if (state != null && !state.isBlank()) {
            List<String> states = List.of(state.split(","));
            Set<String> known = new java.util.HashSet<>(FulfillmentStates.states(FulfillmentStates.DELIVERY));
            known.addAll(FulfillmentStates.states(FulfillmentStates.PICKUP));
            if (!known.containsAll(states)) {
                throw FieldErrors.invalid("state", "INVALID_FILTER", "Unknown fulfillment state.");
            }
            where.append(" and f.state = any(:states)");
            params.put("states", states.toArray(String[]::new));
        }
        if (reference != null && !reference.isBlank()) {
            String compact = reference.replace("-", "").toUpperCase(java.util.Locale.ROOT);
            where.append(" and f.order_reference = :reference");
            params.put("reference", compact);
        }
        String order = switch (sort == null ? "createdAt,asc" : sort) {
            case "createdAt,asc" -> " order by f.created_at asc, f.id asc";
            case "createdAt,desc" -> " order by f.created_at desc, f.id desc";
            // FR-PUP-009: ready pickup orders by how long they have waited, longest first.
            case "waiting" -> " order by f.ready_at asc nulls last, f.id asc";
            default -> throw FieldErrors.invalid("sort", "UNSUPPORTED_SORT", "Unsupported sort.");
        };
        var count = jdbc.sql("select count(*) from fulfillment f" + where);
        var list = jdbc.sql("""
                select f.*, dp.name as party_name, (pa.flagged_at is not null) as flagged
                from fulfillment f
                left join delivery_assignment da on da.fulfillment_id = f.id and da.is_current
                left join delivery_party dp on dp.id = da.delivery_party_id
                left join pickup_authorization pa on pa.fulfillment_id = f.id""" + where + order
                + " limit :l offset :o").param("l", s).param("o", (long) p * s);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            count = count.param(e.getKey(), e.getValue());
            list = list.param(e.getKey(), e.getValue());
        }
        Instant now = clock.instant();
        long total = count.query(Long.class).single();
        return PageResponse.of(list.query((rs, n) -> {
            FulfillmentStore.Row r = FulfillmentStore.row(rs, n);
            return new Summary(r.id(), r.orderId(), FulfillmentStore.display(r.reference()), r.method(), r.state(),
                    r.createdAt(), r.readyAt(), waiting(r, now), r.stockDeductedAt(), r.completedAt(),
                    rs.getString("party_name"), rs.getBoolean("flagged"), r.version());
        }).list(), p, s, total);
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public DetailView get(UUID id) {
        return detail(store.byId(id).orElseThrow(FulfillmentStore::notFound));
    }

    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Transactional(readOnly = true)
    public HistoryView history(UUID id) {
        FulfillmentStore.Row r = store.byId(id).orElseThrow(FulfillmentStore::notFound);
        return new HistoryView(r.id(), FulfillmentStore.display(r.reference()), assignments(r.id()), attempts(r.id()),
                followUps(r.id()));
    }

    DetailView detail(FulfillmentStore.Row r) {
        OrderQuery.OrderDetails o = orderQuery.details(r.orderId()).orElseThrow();
        Map<UUID, int[]> prepared = new HashMap<>();
        jdbc.sql("select order_line_id, quantity, prepared_quantity from fulfillment_line where fulfillment_id = :id")
            .param("id", r.id())
            .query((rs, n) -> prepared.put(rs.getObject(1, UUID.class), new int[] {rs.getInt(2), rs.getInt(3)}))
            .list();
        List<LineView> lines = o.lines().stream().map(l -> new LineView(l.orderLineId(), l.lineNumber(), l.skuCode(),
                l.productName(), l.quantity(), prepared.getOrDefault(l.orderLineId(), new int[] {0, 0})[1])).toList();
        List<AssignmentView> assignments = assignments(r.id());
        List<AttemptView> attempts = attempts(r.id());
        PickupCodeView code = jdbc.sql("""
                select issued_at, failed_attempts, flagged_at, consumed_at, invalidated_at from pickup_authorization
                where fulfillment_id = :id""").param("id", r.id())
            .query((rs, n) -> new PickupCodeView(FulfillmentStore.instant(rs, "issued_at"), rs.getInt("failed_attempts"),
                    FulfillmentStore.instant(rs, "flagged_at"), FulfillmentStore.instant(rs, "consumed_at"),
                    FulfillmentStore.instant(rs, "invalidated_at")))
            .optional().orElse(null);
        boolean failureReviewed = attempts.isEmpty() || attempts.getLast().reviewDecision() != null;
        List<String> actions = FulfillmentStates.actions(r.method(), r.state(), r.preparationStartedAt() != null,
                FulfillmentStates.fullyPrepared(new ArrayList<>(prepared.values())), failureReviewed);
        OrderView order = new OrderView(o.state(), o.paymentMethod(), o.paymentState(),
                app.commerce.shared.money.Money.usd(o.amountDue()), o.contactName(), o.contactPhone(),
                o.deliveryAddress(), o.pickupLocation(), o.locale());
        return new DetailView(r.id(), r.orderId(), FulfillmentStore.display(r.reference()), r.method(), r.state(),
                r.preparationStartedAt(), r.preparationStartedBy(), r.preparedAt(), r.preparedBy(), r.readyAt(),
                waiting(r, clock.instant()), r.stockDeductedAt(), r.handoverBy(), r.collectorName(), r.completedAt(),
                order, lines, assignments.stream().filter(AssignmentView::current).findFirst().orElse(null), attempts,
                code, followUps(r.id()), actions, r.createdAt(), r.updatedAt(), r.version());
    }

    private static Long waiting(FulfillmentStore.Row r, Instant now) {
        return r.readyAt() != null && FulfillmentStates.COLLECTABLE.contains(r.state())
                ? Duration.between(r.readyAt(), now).toSeconds() : null;
    }

    private List<AssignmentView> assignments(UUID fulfillmentId) {
        return jdbc.sql("""
                select a.*, p.name, p.kind from delivery_assignment a join delivery_party p on p.id = a.delivery_party_id
                where a.fulfillment_id = :id order by a.assigned_at, a.id""").param("id", fulfillmentId)
            .query((rs, n) -> new AssignmentView(rs.getObject("id", UUID.class),
                    rs.getObject("delivery_party_id", UUID.class), rs.getString("name"), rs.getString("kind"),
                    rs.getObject("assigned_by", UUID.class), FulfillmentStore.instant(rs, "assigned_at"),
                    rs.getBoolean("is_current")))
            .list();
    }

    private List<AttemptView> attempts(UUID fulfillmentId) {
        return jdbc.sql("""
                select a.*, p.name from delivery_attempt a join delivery_party p on p.id = a.delivery_party_id
                where a.fulfillment_id = :id order by a.attempt_number""").param("id", fulfillmentId)
            .query((rs, n) -> attempt(rs)).list();
    }

    private static AttemptView attempt(ResultSet rs) throws SQLException {
        return new AttemptView(rs.getObject("id", UUID.class), rs.getInt("attempt_number"),
                rs.getObject("delivery_party_id", UUID.class), rs.getString("name"),
                rs.getObject("started_by", UUID.class), FulfillmentStore.instant(rs, "started_at"),
                rs.getString("outcome"), rs.getString("failure_reason"), rs.getString("note"),
                rs.getObject("outcome_recorded_by", UUID.class), FulfillmentStore.instant(rs, "outcome_recorded_at"),
                rs.getString("review_decision"), rs.getObject("reviewed_by", UUID.class),
                FulfillmentStore.instant(rs, "reviewed_at"));
    }

    private List<FollowUpView> followUps(UUID fulfillmentId) {
        return jdbc.sql("select * from pickup_follow_up where fulfillment_id = :id order by occurred_at, id")
            .param("id", fulfillmentId)
            .query((rs, n) -> new FollowUpView(rs.getObject("id", UUID.class), rs.getString("kind"),
                    rs.getString("decision"), rs.getString("note"), rs.getObject("staff_id", UUID.class),
                    FulfillmentStore.instant(rs, "occurred_at")))
            .list();
    }

    // ---- preparation --------------------------------------------------------------------------------------------

    /** SM-02 CONFIRMED to IN_FULFILLMENT: staff start preparing the order (FR-DLV-002, FR-PUP-003). */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView startPreparation(UUID id, String ifMatch) {
        long expected = Versions.required(ifMatch);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.AWAITING_PREPARATION.equals(r.state()) || r.preparationStartedAt() != null) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        store.ensurePreparationStarted(locked, staff, now);
        store.touch(r.id(), now);
        audit.record(AuditEntry.staff(staff, "FULFILLMENT_PREPARATION_STARTED").resource("FULFILLMENT", r.id())
            .next(Map.of("orderState", "IN_FULFILLMENT")).build());
        return detail(store.byId(id).orElseThrow());
    }

    record LineInput(Integer preparedQuantity) {
    }

    /**
     * Records how many units of a line are picked (delivery) or set aside (pickup). Never more than ordered, and no
     * substitution: the line and its snapshot are those of the order (FR-ORD-002, FR-ORD-009).
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView recordLine(UUID id, UUID orderLineId, String ifMatch, LineInput input) {
        long expected = Versions.required(ifMatch);
        if (input == null || input.preparedQuantity() == null) {
            throw FieldErrors.invalid("preparedQuantity", "REQUIRED", "The prepared quantity is required.");
        }
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.AWAITING_PREPARATION.equals(r.state())) {
            throw FulfillmentStore.invalidState(r.state());
        }
        Integer ordered = jdbc.sql("""
                select quantity from fulfillment_line where fulfillment_id = :f and order_line_id = :l""")
            .param("f", r.id()).param("l", orderLineId).query(Integer.class).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, FulfillmentCodes.LINE_NOT_FOUND,
                    "The order has no such line."));
        int quantity = input.preparedQuantity();
        if (quantity < 0 || quantity > ordered) {
            throw FieldErrors.invalid("preparedQuantity", "OUT_OF_RANGE",
                    "Between 0 and the ordered quantity, " + ordered + ".");
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        store.ensurePreparationStarted(locked, staff, now);
        jdbc.sql("""
                update fulfillment_line set prepared_quantity = :q, updated_by = :staff, updated_at = :now
                where fulfillment_id = :f and order_line_id = :l""")
            .param("q", quantity).param("staff", staff).param("now", now).param("f", r.id()).param("l", orderLineId)
            .update();
        store.touch(r.id(), now);
        audit.record(AuditEntry.staff(staff, "FULFILLMENT_LINE_PREPARED").resource("FULFILLMENT", r.id())
            .next(Map.of("orderLineId", orderLineId.toString(), "preparedQuantity", quantity, "quantity", ordered))
            .build());
        return detail(store.byId(id).orElseThrow());
    }

    /** AWAITING_PREPARATION to PREPARED for a delivery order, only with every line picked in full (FR-DLV-002). */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView markPrepared(UUID id, String ifMatch) {
        long expected = Versions.required(ifMatch);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.DELIVERY);
        FulfillmentStore.requireActiveOrder(locked.order());
        FulfillmentStore.requireTransition(r, FulfillmentStates.PREPARED);
        requireFullyPrepared(r.id());
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        store.ensurePreparationStarted(locked, staff, now);
        store.transition(r, FulfillmentStates.PREPARED, staff, null,
                ", prepared_at = :now, prepared_by = :staff", Map.of("staff", staff), now);
        audit.record(AuditEntry.staff(staff, "DELIVERY_PREPARED").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state())).next(Map.of("state", FulfillmentStates.PREPARED)).build());
        return detail(store.byId(id).orElseThrow());
    }

    private void requireFullyPrepared(UUID fulfillmentId) {
        List<Map<String, Object>> missing = jdbc.sql("""
                select order_line_id, quantity, prepared_quantity from fulfillment_line
                where fulfillment_id = :id and prepared_quantity < quantity order by order_line_id""")
            .param("id", fulfillmentId)
            .query((rs, n) -> Map.<String, Object>of("orderLineId", rs.getObject(1, UUID.class).toString(),
                    "quantity", rs.getInt(2), "preparedQuantity", rs.getInt(3)))
            .list();
        if (!missing.isEmpty()) {
            throw new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.PREPARATION_INCOMPLETE,
                    "Every line must be prepared in full first.", Map.of("lines", missing));
        }
    }

    // ---- delivery -----------------------------------------------------------------------------------------------

    record AssignInput(UUID deliveryPartyId) {
    }

    /**
     * Manual assignment to one delivery party (FR-DLV-003, SEL-14): PREPARED to ASSIGNED, or a change of party while
     * ASSIGNED, before dispatch. Every assignment is kept; only one is current.
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView assign(UUID id, String ifMatch, AssignInput input) {
        long expected = Versions.required(ifMatch);
        UUID party = activeParty(input == null ? null : input.deliveryPartyId(), "deliveryPartyId");
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.DELIVERY);
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.PREPARED.equals(r.state()) && !FulfillmentStates.ASSIGNED.equals(r.state())) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        UUID previous = replaceAssignment(r.id(), party, staff, now);
        if (FulfillmentStates.PREPARED.equals(r.state())) {
            store.transition(r, FulfillmentStates.ASSIGNED, staff, null, "", Map.of(), now);
        } else {
            store.touch(r.id(), now);
        }
        Map<String, Object> prev = new LinkedHashMap<>();
        prev.put("state", r.state());
        if (previous != null) {
            prev.put("deliveryPartyId", previous.toString());
        }
        audit.record(AuditEntry.staff(staff, previous == null ? "DELIVERY_ASSIGNED" : "DELIVERY_REASSIGNED")
            .resource("FULFILLMENT", r.id()).previous(prev)
            .next(Map.of("state", FulfillmentStates.ASSIGNED, "deliveryPartyId", party.toString())).build());
        return detail(store.byId(id).orElseThrow());
    }

    /** Ends the current assignment, if any, and makes {@code party} current; returns the previous party. */
    private UUID replaceAssignment(UUID fulfillmentId, UUID party, UUID staff, Timestamp now) {
        UUID previous = jdbc.sql("""
                update delivery_assignment set is_current = false where fulfillment_id = :f and is_current
                returning delivery_party_id""").param("f", fulfillmentId).query(UUID.class).optional().orElse(null);
        jdbc.sql("""
                insert into delivery_assignment (fulfillment_id, delivery_party_id, assigned_by, assigned_at)
                values (:f, :p, :staff, :now)""")
            .param("f", fulfillmentId).param("p", party).param("staff", staff).param("now", now).update();
        return previous;
    }

    private UUID activeParty(UUID partyId, String field) {
        if (partyId == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "Choose a delivery party.");
        }
        Boolean active = jdbc.sql("select is_active from delivery_party where id = :id").param("id", partyId)
            .query(Boolean.class).optional()
            .orElseThrow(() -> FieldErrors.invalid(field, "UNKNOWN", "Unknown delivery party."));
        if (!active) {
            throw FieldErrors.invalid(field, "INACTIVE", "This delivery party is not active.");
        }
        return partyId;
    }

    /**
     * Dispatch (OP-04, WF-11, FR-DLV-005, FR-INV-021): ASSIGNED to OUT_FOR_DELIVERY, consuming every reservation and
     * deducting the units once, in one transaction with the history, audit, and outbox rows. A concurrent or repeated
     * dispatch finds the state changed (or the version moved) and changes nothing; the conditional
     * {@code stock_deducted_at IS NULL} update and the reservation state are further barriers.
     *
     * <p>Payment: dispatch requires an online-paid order to be Paid (FR-DLV-005, AC-PAY-006). Release 1 has only cash
     * on delivery and pay at pickup, collected at handover, so no payment check applies here.
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView dispatch(UUID id, String ifMatch) {
        long expected = Versions.required(ifMatch);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.DELIVERY);
        FulfillmentStore.requireActiveOrder(locked.order());
        FulfillmentStore.requireTransition(r, FulfillmentStates.OUT_FOR_DELIVERY);
        if (!FulfillmentStates.ASSIGNED.equals(r.state())) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID party = currentParty(r.id());
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        store.consumeReservations(locked.order(), "DISPATCHED", staff);
        store.transition(r, FulfillmentStates.OUT_FOR_DELIVERY, staff, null,
                ", stock_deducted_at = :now, handover_by = :staff",
                Map.of("staff", staff), now);
        int attempt = startAttempt(r.id(), party, staff, now);
        audit.record(AuditEntry.staff(staff, "ORDER_DISPATCHED").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state()))
            .next(Map.of("state", FulfillmentStates.OUT_FOR_DELIVERY, "attemptNumber", attempt,
                    "deliveryPartyId", party.toString()))
            .build());
        publish(locked.order(), d -> new FulfillmentEvent.OrderDispatched(d.id(), d.reference(), d.customerId(),
                d.locale(), attempt));
        return detail(store.byId(id).orElseThrow());
    }

    private UUID currentParty(UUID fulfillmentId) {
        return jdbc.sql("select delivery_party_id from delivery_assignment where fulfillment_id = :f and is_current")
            .param("f", fulfillmentId).query(UUID.class).optional()
            .orElseThrow(() -> new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The delivery is not assigned."));
    }

    private int startAttempt(UUID fulfillmentId, UUID party, UUID staff, Timestamp now) {
        return jdbc.sql("""
                insert into delivery_attempt (fulfillment_id, attempt_number, delivery_party_id, started_by, started_at)
                select :f, coalesce(max(attempt_number), 0) + 1, :p, :staff, :now from delivery_attempt
                where fulfillment_id = :f returning attempt_number""")
            .param("f", fulfillmentId).param("p", party).param("staff", staff).param("now", now)
            .query(Integer.class).single();
    }

    record OutcomeInput(String outcome, String failureReason, String note) {
    }

    /**
     * Delivery outcome (EP-DLV-03). DELIVERED (FR-DLV-007): staff confirm, and only once the collected cash is recorded
     * (EP-ORD-11); the order is then completed. Nothing is deducted again. FAILED (FR-DLV-008): a reason is required;
     * the goods stay deducted (they left the store) until they are recovered and inspected (after-sales, EP-RET-05 and
     * EP-RET-07); staff review the failure by rescheduling or by cancelling the order (EP-CAN-03, FAILED_DELIVERY).
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView recordOutcome(UUID id, String ifMatch, OutcomeInput input) {
        long expected = Versions.required(ifMatch);
        String outcome = input == null ? null : input.outcome();
        if (!DELIVERED.equals(outcome) && !FAILED.equals(outcome)) {
            throw FieldErrors.invalid("outcome", outcome == null ? "REQUIRED" : "INVALID", "Use DELIVERED or FAILED.");
        }
        String reason = FAILED.equals(outcome) ? text("failureReason", input.failureReason(), 500, true) : null;
        if (DELIVERED.equals(outcome) && input.failureReason() != null) {
            throw FieldErrors.invalid("failureReason", "CONFLICTING_INPUT", "A delivered order has no failure reason.");
        }
        String note = text("note", input.note(), 1000, false);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.DELIVERY);
        FulfillmentStore.requireActiveOrder(locked.order());
        FulfillmentStore.requireTransition(r, outcome);
        if (DELIVERED.equals(outcome) && !"PAID".equals(locked.order().paymentState())) {
            throw new ProblemException(HttpStatus.CONFLICT, OrderLifecycle.PAYMENT_NOT_RECORDED,
                    "Record the cash collected before confirming delivery.",
                    Map.of("paymentState", locked.order().paymentState()));
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        int attempt = jdbc.sql("""
                update delivery_attempt set outcome = :outcome, failure_reason = :reason, note = :note,
                    outcome_recorded_by = :staff, outcome_recorded_at = :now
                where fulfillment_id = :f and outcome is null returning attempt_number""")
            .param("outcome", outcome).param("reason", reason).param("note", note).param("staff", staff)
            .param("now", now).param("f", r.id()).query(Integer.class).optional()
            .orElseThrow(() -> FulfillmentStore.invalidState(r.state()));
        if (DELIVERED.equals(outcome)) {
            store.transition(r, FulfillmentStates.DELIVERED, staff, null, ", completed_at = :now", Map.of(), now);
            orders.complete(r.orderId(), staff);
            audit.record(AuditEntry.staff(staff, "DELIVERY_CONFIRMED").resource("FULFILLMENT", r.id())
                .previous(Map.of("state", r.state()))
                .next(Map.of("state", FulfillmentStates.DELIVERED, "attemptNumber", attempt)).build());
            publish(locked.order(), d -> new FulfillmentEvent.OrderDelivered(d.id(), d.reference(), d.customerId(),
                    d.locale()));
        } else {
            store.transition(r, FulfillmentStates.FAILED, staff, reason, "", Map.of(), now);
            audit.record(AuditEntry.staff(staff, "DELIVERY_FAILED").resource("FULFILLMENT", r.id())
                .previous(Map.of("state", r.state()))
                .next(Map.of("state", FulfillmentStates.FAILED, "attemptNumber", attempt)).reason(reason).build());
            publish(locked.order(), d -> new FulfillmentEvent.DeliveryFailed(d.id(), d.reference(), d.customerId(),
                    d.locale(), attempt));
        }
        return detail(store.byId(id).orElseThrow());
    }

    record RescheduleInput(UUID deliveryPartyId, String note) {
    }

    /**
     * Review of a failed delivery by rescheduling (FR-DLV-008, EP-DLV-04): FAILED to OUT_FOR_DELIVERY with a new attempt,
     * optionally with another party. No further deduction: the stock was deducted at the first dispatch
     * (FR-INV-021). Attempt limits and costs await UBD-19 (FR-DLV-009); none is applied. A failure reviewed as
     * CANCELLED (EP-CAN-03) cannot be rescheduled.
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView reschedule(UUID id, String ifMatch, RescheduleInput input) {
        long expected = Versions.required(ifMatch);
        UUID newParty = input == null || input.deliveryPartyId() == null ? null
                : activeParty(input.deliveryPartyId(), "deliveryPartyId");
        String note = text("note", input == null ? null : input.note(), 1000, false);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.DELIVERY);
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.FAILED.equals(r.state()) || r.stockDeductedAt() == null) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        int reviewed = jdbc.sql("""
                update delivery_attempt set review_decision = 'RESCHEDULED', reviewed_by = :staff, reviewed_at = :now,
                    note = coalesce(:note, note)
                where fulfillment_id = :f and outcome = 'FAILED' and review_decision is null
                    and attempt_number = (select max(attempt_number) from delivery_attempt where fulfillment_id = :f)""")
            .param("staff", staff).param("now", now).param("note", note).param("f", r.id()).update();
        if (reviewed != 1) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID party = currentParty(r.id());
        if (newParty != null && !newParty.equals(party)) {
            replaceAssignment(r.id(), newParty, staff, now);
            party = newParty;
        }
        store.transition(r, FulfillmentStates.OUT_FOR_DELIVERY, staff, "Rescheduled after a failed attempt", "",
                Map.of(), now);
        int attempt = startAttempt(r.id(), party, staff, now);
        audit.record(AuditEntry.staff(staff, "DELIVERY_RESCHEDULED").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state()))
            .next(Map.of("state", FulfillmentStates.OUT_FOR_DELIVERY, "attemptNumber", attempt,
                    "deliveryPartyId", party.toString()))
            .build());
        publish(locked.order(), d -> new FulfillmentEvent.OrderDispatched(d.id(), d.reference(), d.customerId(),
                d.locale(), attempt));
        return detail(store.byId(id).orElseThrow());
    }

    // ---- pickup readiness and follow-up -------------------------------------------------------------------------

    /**
     * Ready for pickup (FR-PUP-004, FR-PUP-005, EP-PUP-01): only with every line set aside; issues the pickup code in
     * the same transaction (Security Architecture Section 8, ADR-009). The customer is told after commit, without the
     * code (FR-NOT-005).
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView markReady(UUID id, String ifMatch) {
        long expected = Versions.required(ifMatch);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.PICKUP);
        FulfillmentStore.requireActiveOrder(locked.order());
        FulfillmentStore.requireTransition(r, FulfillmentStates.READY_FOR_PICKUP);
        requireFullyPrepared(r.id());
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        store.ensurePreparationStarted(locked, staff, now);
        store.transition(r, FulfillmentStates.READY_FOR_PICKUP, staff, null,
                ", ready_at = :now, prepared_at = :now, prepared_by = :staff", Map.of("staff", staff), now);
        issueCode(r.id(), now);
        audit.record(AuditEntry.staff(staff, "PICKUP_READY").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state())).next(Map.of("state", FulfillmentStates.READY_FOR_PICKUP))
            .build());
        publish(locked.order(), d -> new FulfillmentEvent.OrderReadyForPickup(d.id(), d.reference(), d.customerId(),
                d.locale()));
        return detail(store.byId(id).orElseThrow());
    }

    /**
     * Stores the code twice (ADR-009): an AES-256-GCM ciphertext bound to this fulfillment, for showing it again to its
     * customer, and an HMAC for verification and uniqueness among live codes. A collision with a live code inserts
     * nothing and is retried with a new code. The code is never logged or audited.
     */
    void issueCode(UUID fulfillmentId, Timestamp now) {
        for (int attempt = 0; attempt < 5; attempt++) {
            String code = PickupCodeFormat.generate();
            byte[] sealed = secretBox.encrypt(code.getBytes(java.nio.charset.StandardCharsets.US_ASCII),
                    PickupService.aad(fulfillmentId));
            int inserted = jdbc.sql("""
                    insert into pickup_authorization (fulfillment_id, code_ciphertext, code_key_version,
                        code_lookup_hmac, issued_at)
                    values (:f, :sealed, :version, :hmac, :now)
                    on conflict (code_lookup_hmac) where consumed_at is null and invalidated_at is null do nothing""")
                .param("f", fulfillmentId).param("sealed", sealed).param("version", Byte.toUnsignedInt(sealed[0]))
                .param("hmac", keyedHash.of(PickupService.CODE_PURPOSE, code)).param("now", now).update();
            if (inserted == 1) {
                return;
            }
        }
        throw new IllegalStateException("Could not issue a unique pickup code");
    }

    record FollowUpInput(String note) {
    }

    /**
     * Uncollected reminder (FR-PUP-011, EP-PUP-04), recorded with sender and time. Owner decision of 2026-12-08
     * (BA-A04): the first reminder moves a ready order to UNCOLLECTED. No time threshold changes anything
     * (FR-PUP-010) and the reservation stays (FR-INV-022).
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView remind(UUID id, String ifMatch, FollowUpInput input) {
        long expected = Versions.required(ifMatch);
        String note = text("note", input == null ? null : input.note(), 1000, false);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.PICKUP);
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.COLLECTABLE.contains(r.state())) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        UUID followUp = jdbc.sql("""
                insert into pickup_follow_up (fulfillment_id, kind, note, staff_id, occurred_at)
                values (:f, 'REMINDER', :note, :staff, :now) returning id""")
            .param("f", r.id()).param("note", note).param("staff", staff).param("now", now).query(UUID.class)
            .single();
        if (FulfillmentStates.READY_FOR_PICKUP.equals(r.state())) {
            store.transition(r, FulfillmentStates.UNCOLLECTED, staff, "First reminder sent (BA-A04)", "", Map.of(),
                    now);
        } else {
            store.touch(r.id(), now);
        }
        audit.record(AuditEntry.staff(staff, "PICKUP_REMINDER_SENT").resource("FULFILLMENT", r.id())
            .next(Map.of("followUpId", followUp.toString(), "state", FulfillmentStates.UNCOLLECTED)).build());
        publish(locked.order(), d -> new FulfillmentEvent.PickupReminderRequested(d.id(), d.reference(),
                d.customerId(), d.locale(), followUp));
        return detail(store.byId(id).orElseThrow());
    }

    record ReviewInput(String decision, String note) {
    }

    /**
     * Review of an uncollected order (FR-PUP-012, EP-PUP-05). Here staff can only record KEEP_WAITING; cancellation that
     * releases the reservation is decided through after-sales (EP-CAN-03, UNCOLLECTED_PICKUP), which records the review
     * as CANCEL_ORDER.
     */
    @PreAuthorize("hasAuthority('FULFILLMENT_MANAGE')")
    @Transactional
    public DetailView review(UUID id, String ifMatch, ReviewInput input) {
        long expected = Versions.required(ifMatch);
        String decision = input == null ? null : input.decision();
        if (!"KEEP_WAITING".equals(decision)) {
            throw FieldErrors.invalid("decision", decision == null ? "REQUIRED" : "INVALID",
                    "Use KEEP_WAITING; cancellation is requested through order cancellation.");
        }
        String note = text("note", input.note(), 1000, false);
        FulfillmentStore.Locked locked = store.lock(id);
        FulfillmentStore.Row r = locked.fulfillment();
        Versions.check(expected, r.version());
        FulfillmentStore.requireMethod(r, FulfillmentStates.PICKUP);
        FulfillmentStore.requireActiveOrder(locked.order());
        if (!FulfillmentStates.UNCOLLECTED.equals(r.state())) {
            throw FulfillmentStore.invalidState(r.state());
        }
        UUID staff = CurrentPrincipal.staffId();
        Timestamp now = Timestamp.from(clock.instant());
        jdbc.sql("""
                insert into pickup_follow_up (fulfillment_id, kind, decision, note, staff_id, occurred_at)
                values (:f, 'REVIEW', :d, :note, :staff, :now)""")
            .param("f", r.id()).param("d", decision).param("note", note).param("staff", staff).param("now", now)
            .update();
        store.touch(r.id(), now);
        audit.record(AuditEntry.staff(staff, "PICKUP_REVIEWED").resource("FULFILLMENT", r.id())
            .next(Map.of("decision", decision)).build());
        return detail(store.byId(id).orElseThrow());
    }

    // ---- helpers ------------------------------------------------------------------------------------------------

    private void publish(OrderQuery.OrderSummary order,
            java.util.function.Function<OrderQuery.OrderDetails, FulfillmentEvent> event) {
        events.publishEvent(event.apply(orderQuery.details(order.id()).orElseThrow()));
    }

    static String text(String field, String value, int max, boolean required) {
        if (value == null || value.isBlank()) {
            if (required) {
                throw FieldErrors.invalid(field, "REQUIRED", "This text is required.");
            }
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.length() > max) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most " + max + " characters.");
        }
        return trimmed;
    }
}
