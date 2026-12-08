package app.commerce.ordering.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.ordering.OrderCancelled;
import app.commerce.ordering.OrderCompleted;
import app.commerce.ordering.OrderLifecycle;
import app.commerce.ordering.OrderQuery;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link OrderLifecycle} for the fulfillment module (Task 17A) and, later, after-sales. Every change is a conditional
 * update on the expected state under the order row lock, so a stale caller changes nothing.
 */
@Service
class OrderLifecycleService implements OrderLifecycle {

    static final Set<String> HISTORY_LIFECYCLES = Set.of("FULFILLMENT", "RESERVATION", "RETURN");
    static final Set<String> EXCEPTION_SOURCES = Set.of("DELIVERY", "PICKUP_CODE");

    private final JdbcClient jdbc;
    private final OrderReader reader;
    private final AuditLog audit;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    OrderLifecycleService(JdbcClient jdbc, OrderReader reader, AuditLog audit, ApplicationEventPublisher events,
            Clock clock) {
        this.jdbc = jdbc;
        this.reader = reader;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public OrderQuery.OrderSummary lock(UUID orderId) {
        jdbc.sql("select id from customer_order where id = :id for no key update").param("id", orderId)
            .query(UUID.class).optional().orElseThrow(OrderService::notFound);
        return reader.byId(orderId).map(reader::toSummary).orElseThrow(OrderService::notFound);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markInFulfillment(UUID orderId, UUID staffId) {
        transition(orderId, OrderStates.CONFIRMED, OrderStates.IN_FULFILLMENT, staffId, "", "ORDER_IN_FULFILLMENT");
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void complete(UUID orderId, UUID staffId) {
        OrderReader.Row o = reader.byId(orderId).orElseThrow(OrderService::notFound);
        if (!OrderStates.allowed(o.state(), OrderStates.COMPLETED)) {
            throw invalid(o.state());
        }
        // FR-DLV-007, FR-PUP-007: goods handed over only with the payment recorded; completion never marks it paid.
        if (!"PAID".equals(o.paymentState())) {
            throw new ProblemException(HttpStatus.CONFLICT, PAYMENT_NOT_RECORDED,
                    "The payment for this order has not been recorded.", Map.of("paymentState", o.paymentState()));
        }
        transition(orderId, OrderStates.IN_FULFILLMENT, OrderStates.COMPLETED, staffId, ", completed_at = :now",
                "ORDER_COMPLETED");
        events.publishEvent(new OrderCompleted(o.id(), OrderReferences.display(o.reference()), o.customerId(),
                o.locale(), o.fulfillmentMethod()));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void cancel(UUID orderId, UUID staffId, String reason) {
        if (staffId == null || reason == null || reason.isBlank() || reason.length() > 500) {
            throw new IllegalArgumentException("A cancellation needs the deciding staff member and a reason");
        }
        OrderReader.Row o = reader.byId(orderId).orElseThrow(OrderService::notFound);
        if (!OrderStates.allowed(o.state(), OrderStates.CANCELLED)) {
            throw invalid(o.state());
        }
        if (MONEY_TAKEN.contains(o.paymentState())) {
            throw new ProblemException(HttpStatus.CONFLICT, PAYMENT_RECORDED_REFUND_REQUIRED,
                    "A payment is recorded for this order. It cannot be cancelled until refunds are available.",
                    Map.of("paymentState", o.paymentState()));
        }
        Timestamp now = Timestamp.from(clock.instant());
        if (!"NOT_REQUIRED".equals(o.paymentState())) {
            int updated = jdbc.sql("""
                    update order_payment set state = 'NOT_REQUIRED', updated_at = :now, version = version + 1
                    where order_id = :id and state = :from""")
                .param("now", now).param("id", orderId).param("from", o.paymentState()).update();
            if (updated != 1) {
                throw invalid(o.state());
            }
            insertHistory(orderId, "PAYMENT", o.paymentState(), "NOT_REQUIRED", staffId, "Order cancelled", now);
        }
        int updated = jdbc.sql("""
                update customer_order set state = 'CANCELLED', closed_at = :now, close_reason = :reason,
                    updated_at = :now, version = version + 1
                where id = :id and state = :from""")
            .param("now", now).param("reason", reason).param("id", orderId).param("from", o.state()).update();
        if (updated != 1) {
            throw invalid(reader.byId(orderId).map(OrderReader.Row::state).orElse(null));
        }
        insertHistory(orderId, "ORDER", o.state(), OrderStates.CANCELLED, staffId, reason, now);
        audit.record(AuditEntry.staff(staffId, "ORDER_CANCELLED").resource("ORDER", orderId)
            .previous(Map.of("state", o.state(), "paymentState", o.paymentState()))
            .next(Map.of("state", OrderStates.CANCELLED, "paymentState", "NOT_REQUIRED")).reason(reason).build());
        events.publishEvent(new OrderCancelled(o.id(), OrderReferences.display(o.reference()), o.customerId(),
                o.locale(), reason));
    }

    private void transition(UUID orderId, String from, String to, UUID staffId, String extraSet, String action) {
        Timestamp now = Timestamp.from(clock.instant());
        int updated = jdbc.sql("update customer_order set state = :to, updated_at = :now, version = version + 1"
                + extraSet + " where id = :id and state = :from")
            .param("to", to).param("now", now).param("id", orderId).param("from", from).update();
        if (updated != 1) {
            throw invalid(reader.byId(orderId).map(OrderReader.Row::state).orElse(null));
        }
        insertHistory(orderId, "ORDER", from, to, staffId, null, now);
        audit.record(actor(staffId, action).resource("ORDER", orderId).previous(Map.of("state", from))
            .next(Map.of("state", to)).build());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordHistory(UUID orderId, String lifecycle, String fromState, String toState, UUID staffId,
            String reason) {
        if (!HISTORY_LIFECYCLES.contains(lifecycle)) {
            throw new IllegalArgumentException("Lifecycle not recorded by other modules: " + lifecycle);
        }
        insertHistory(orderId, lifecycle, fromState, toState, staffId, reason, Timestamp.from(clock.instant()));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordCustomerHistory(UUID orderId, String lifecycle, String fromState, String toState,
            UUID customerId, String reason) {
        if (!HISTORY_LIFECYCLES.contains(lifecycle)) {
            throw new IllegalArgumentException("Lifecycle not recorded by other modules: " + lifecycle);
        }
        if (customerId == null) {
            throw new IllegalArgumentException("A customer transition needs the customer");
        }
        insertHistory(orderId, lifecycle, fromState, toState, "CUSTOMER", customerId, reason,
                Timestamp.from(clock.instant()));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public UUID raiseException(UUID orderId, String source, String description) {
        if (!EXCEPTION_SOURCES.contains(source)) {
            throw new IllegalArgumentException("Unknown exception source " + source);
        }
        UUID id = jdbc.sql("""
                insert into order_exception (order_id, source, description, raised_at) values (:o, :s, :d, :now)
                returning id""").param("o", orderId).param("s", source).param("d", description)
            .param("now", Timestamp.from(clock.instant())).query(UUID.class).single();
        audit.record(AuditEntry.system("ORDER_EXCEPTION_RAISED").resource("ORDER_EXCEPTION", id)
            .next(Map.of("orderId", orderId.toString(), "source", source)).build());
        return id;
    }

    private void insertHistory(UUID orderId, String lifecycle, String from, String to, UUID staffId, String reason,
            Timestamp now) {
        insertHistory(orderId, lifecycle, from, to, staffId == null ? "SYSTEM" : "STAFF", staffId, reason, now);
    }

    private void insertHistory(UUID orderId, String lifecycle, String from, String to, String actorType,
            UUID actorId, String reason, Timestamp now) {
        jdbc.sql("""
                insert into order_lifecycle_event (order_id, lifecycle, from_state, to_state, actor_type, actor_id,
                    reason, occurred_at) values (:order, :lifecycle, :from, :to, :type, :actor, :reason, :now)""")
            .param("order", orderId).param("lifecycle", lifecycle).param("from", from).param("to", to)
            .param("type", actorType).param("actor", actorId).param("reason", reason)
            .param("now", now).update();
    }

    private static AuditEntry.Builder actor(UUID staffId, String action) {
        return staffId == null ? AuditEntry.system(action) : AuditEntry.staff(staffId, action);
    }

    static ProblemException invalid(String current) {
        return new ProblemException(HttpStatus.CONFLICT, ProblemCodes.INVALID_STATE,
                "The order is not in a state that allows this.",
                current == null ? Map.of() : Map.of("currentState", current));
    }
}
