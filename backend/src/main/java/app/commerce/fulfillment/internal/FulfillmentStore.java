package app.commerce.fulfillment.internal;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import app.commerce.fulfillment.FulfillmentStatus;
import app.commerce.inventory.InventoryReservations;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fulfillment rows, the lock sequence, and the steps shared by delivery and pickup. Locks follow DATABASE_DESIGN.md
 * Section 9.3: the order row (through {@link OrderLifecycle#lock}), then the fulfillment row, then its pickup
 * authorization or attempts, then reservations and balances (inside {@link InventoryReservations}). Every state change
 * is a conditional update on the expected state, so a second, concurrent request changes nothing and is refused.
 */
@Component
class FulfillmentStore implements FulfillmentStatus {

    private final JdbcClient jdbc;
    private final OrderLifecycle orders;
    private final InventoryReservations reservations;

    FulfillmentStore(JdbcClient jdbc, OrderLifecycle orders, InventoryReservations reservations) {
        this.jdbc = jdbc;
        this.orders = orders;
        this.reservations = reservations;
    }

    record Row(UUID id, UUID orderId, String reference, String method, String state, Instant preparationStartedAt,
            UUID preparationStartedBy, Instant preparedAt, UUID preparedBy, Instant readyAt, Instant stockDeductedAt,
            UUID handoverBy, String collectorName, Instant completedAt, Instant createdAt, Instant updatedAt,
            long version) {
    }

    /** The order (locked) and the fulfillment (locked), read in the lock order. */
    record Locked(OrderQuery.OrderSummary order, Row fulfillment) {
    }

    Optional<Row> byId(UUID id) {
        return jdbc.sql("select * from fulfillment where id = :id").param("id", id).query(FulfillmentStore::row)
            .optional();
    }

    Optional<Row> byOrder(UUID orderId) {
        return jdbc.sql("select * from fulfillment where order_id = :id").param("id", orderId)
            .query(FulfillmentStore::row).optional();
    }

    /** Locks the order and then the fulfillment; 404 for an unknown fulfillment. */
    Locked lock(UUID fulfillmentId) {
        UUID orderId = jdbc.sql("select order_id from fulfillment where id = :id").param("id", fulfillmentId)
            .query(UUID.class).optional().orElseThrow(FulfillmentStore::notFound);
        OrderQuery.OrderSummary order = orders.lock(orderId);
        Row row = jdbc.sql("select * from fulfillment where id = :id for no key update").param("id", fulfillmentId)
            .query(FulfillmentStore::row).single();
        return new Locked(order, row);
    }

    /** Refuses an operation of the other method: delivery orders never go through pickup endpoints and vice versa. */
    static void requireMethod(Row row, String method) {
        if (!method.equals(row.method())) {
            throw new ProblemException(HttpStatus.CONFLICT, FulfillmentCodes.FULFILLMENT_METHOD_MISMATCH,
                    DELIVERY_TEXT.get(method), Map.of("method", row.method()));
        }
    }

    private static final Map<String, String> DELIVERY_TEXT = Map.of(
            FulfillmentStates.DELIVERY, "This operation applies to delivery orders only.",
            FulfillmentStates.PICKUP, "This operation applies to pickup orders only.");

    /** Orders that are not active (cancelled, expired, completed) are not changed through fulfillment endpoints. */
    static void requireActiveOrder(OrderQuery.OrderSummary order) {
        if (!"CONFIRMED".equals(order.state()) && !"IN_FULFILLMENT".equals(order.state())) {
            throw new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                    "The order is not open for fulfillment.", Map.of("orderState", order.state()));
        }
    }

    static void requireTransition(Row row, String to) {
        if (!FulfillmentStates.allowed(row.method(), row.state(), to)) {
            throw invalidState(row.state());
        }
    }

    static ProblemException invalidState(String current) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                "The fulfillment is not in a state that allows this.", Map.of("currentState", current));
    }

    /**
     * Moves the fulfillment from its current state to {@code to}, with optional extra assignments, and records the
     * transition in the order history. Zero rows updated means a concurrent change: refused, nothing written.
     */
    void transition(Row row, String to, UUID staffId, String reason, String extraSet, Map<String, Object> params,
            Timestamp now) {
        var statement = jdbc.sql("update fulfillment set state = :to, updated_at = :now, version = version + 1"
                + extraSet + " where id = :id and state = :from")
            .param("to", to).param("now", now).param("id", row.id()).param("from", row.state());
        for (Map.Entry<String, Object> e : params.entrySet()) {
            statement = statement.param(e.getKey(), e.getValue());
        }
        if (statement.update() != 1) {
            throw invalidState(row.state());
        }
        orders.recordHistory(row.orderId(), "FULFILLMENT", row.state(), to, staffId, reason);
    }

    /** A change that is not a state transition still moves the version, so stale edits are refused (412). */
    void touch(UUID fulfillmentId, Timestamp now) {
        jdbc.sql("update fulfillment set updated_at = :now, version = version + 1 where id = :id")
            .param("now", now).param("id", fulfillmentId).update();
    }

    /**
     * Preparation started (SM-02 CONFIRMED to IN_FULFILLMENT): recorded once, with the first preparation step of any
     * kind.
     */
    void ensurePreparationStarted(Locked locked, UUID staffId, Timestamp now) {
        if ("CONFIRMED".equals(locked.order().state())) {
            orders.markInFulfillment(locked.order().id(), staffId);
        }
        if (locked.fulfillment().preparationStartedAt() == null) {
            jdbc.sql("""
                    update fulfillment set preparation_started_at = :now, preparation_started_by = :staff
                    where id = :id and preparation_started_at is null""")
                .param("now", now).param("staff", staffId).param("id", locked.fulfillment().id()).update();
        }
    }

    /** Ordered and prepared quantities of each line, as {ordered, prepared}. */
    List<int[]> quantities(UUID fulfillmentId) {
        return jdbc.sql("select quantity, prepared_quantity from fulfillment_line where fulfillment_id = :id")
            .param("id", fulfillmentId).query((rs, n) -> new int[] {rs.getInt(1), rs.getInt(2)}).list();
    }

    /**
     * Deducts the order's units and consumes its reservations at handover (FR-INV-021), through the inventory module,
     * line by line in ascending order line identifier (step 4 of the lock order). A reservation that already ended
     * fails the whole operation with 409 {@code RESERVATION_ENDED}, so nothing is deducted twice or in part.
     */
    void consumeReservations(OrderQuery.OrderSummary order, String reason, UUID staffId) {
        InventoryReservations.Actor actor = new InventoryReservations.Actor(app.commerce.audit.ActorType.STAFF, staffId);
        order.lines().stream().sorted(Comparator.comparing(l -> l.orderLineId().toString()))
            .forEach(line -> reservations.consume(line.orderLineId(), reason, actor));
        orders.recordHistory(order.id(), "RESERVATION", "ACTIVE", "CONSUMED", staffId, reason);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Status> forOrder(UUID orderId) {
        return byOrder(orderId).map(r -> new Status(r.id(), r.orderId(), r.method(), r.state(), r.stockDeductedAt(),
                r.completedAt(), r.version()));
    }

    static ProblemException notFound() {
        return new ProblemException(HttpStatus.NOT_FOUND, FulfillmentCodes.FULFILLMENT_NOT_FOUND,
                "The fulfillment does not exist.");
    }

    static Row row(ResultSet rs, int n) throws SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("order_id", UUID.class),
                rs.getString("order_reference"), rs.getString("method"), rs.getString("state"),
                instant(rs, "preparation_started_at"), rs.getObject("preparation_started_by", UUID.class),
                instant(rs, "prepared_at"), rs.getObject("prepared_by", UUID.class), instant(rs, "ready_at"),
                instant(rs, "stock_deducted_at"), rs.getObject("handover_by", UUID.class),
                rs.getString("collector_name"), instant(rs, "completed_at"), instant(rs, "created_at"),
                instant(rs, "updated_at"), rs.getLong("version"));
    }

    static Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp t = rs.getTimestamp(column);
        return t == null ? null : t.toInstant();
    }

    /** {@code ABCD-EFGH-JK}, as everywhere else. */
    static String display(String reference) {
        return reference.substring(0, 4) + "-" + reference.substring(4, 8) + "-" + reference.substring(8);
    }
}
