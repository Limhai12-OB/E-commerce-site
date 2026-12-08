package app.commerce.fulfillment.internal;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.fulfillment.FulfillmentCancellation;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** {@link FulfillmentCancellation} (Task 18A). Conditional updates on the expected state, as everywhere else. */
@Service
class FulfillmentCancellationService implements FulfillmentCancellation {

    /** States before handover that end in CANCELLED (SM-05, SM-06). */
    static final Set<String> BEFORE_HANDOVER = Set.of(FulfillmentStates.AWAITING_PREPARATION,
            FulfillmentStates.PREPARED, FulfillmentStates.ASSIGNED, FulfillmentStates.READY_FOR_PICKUP);

    private final JdbcClient jdbc;
    private final FulfillmentStore store;
    private final AuditLog audit;
    private final Clock clock;

    FulfillmentCancellationService(JdbcClient jdbc, FulfillmentStore store, AuditLog audit, Clock clock) {
        this.jdbc = jdbc;
        this.store = store;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Result cancel(UUID orderId, UUID staffId, String reason) {
        FulfillmentStore.Row r = lockByOrder(orderId);
        if (r == null) {
            return new Result(Outcome.NO_FULFILLMENT, null, null);
        }
        Timestamp now = Timestamp.from(clock.instant());
        Outcome outcome;
        if (BEFORE_HANDOVER.contains(r.state()) && r.stockDeductedAt() == null) {
            store.transition(r, FulfillmentStates.CANCELLED, staffId, reason, "", Map.of(), now);
            invalidateCode(r.id(), now);
            outcome = Outcome.CANCELLED;
        } else if (FulfillmentStates.UNCOLLECTED.equals(r.state()) && r.stockDeductedAt() == null) {
            jdbc.sql("""
                    insert into pickup_follow_up (fulfillment_id, kind, decision, note, staff_id, occurred_at)
                    values (:f, 'REVIEW', 'CANCEL_ORDER', :note, :staff, :now)""")
                .param("f", r.id()).param("note", reason).param("staff", staffId).param("now", now).update();
            store.transition(r, FulfillmentStates.RETURNED_TO_STOCK, staffId, reason, "", Map.of(), now);
            invalidateCode(r.id(), now);
            outcome = Outcome.RETURNED_TO_STOCK;
        } else if (FulfillmentStates.FAILED.equals(r.state())) {
            int reviewed = jdbc.sql("""
                    update delivery_attempt set review_decision = 'CANCELLED', reviewed_by = :staff, reviewed_at = :now
                    where fulfillment_id = :f and outcome = 'FAILED' and review_decision is null
                        and attempt_number = (select max(attempt_number) from delivery_attempt where fulfillment_id = :f)""")
                .param("staff", staffId).param("now", now).param("f", r.id()).update();
            if (reviewed != 1) {
                throw FulfillmentStore.invalidState(r.state());
            }
            store.touch(r.id(), now);
            outcome = Outcome.AWAITING_GOODS_RETURN;
        } else if (FulfillmentStates.DEDUCTED.contains(r.state()) || r.stockDeductedAt() != null) {
            throw new ProblemException(HttpStatus.CONFLICT, ORDER_HANDED_OVER,
                    "The goods were already dispatched or collected. Use a return instead.",
                    Map.of("fulfillmentState", r.state()));
        } else {
            throw FulfillmentStore.invalidState(r.state());
        }
        audit.record(AuditEntry.staff(staffId, "FULFILLMENT_CANCELLED").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state())).next(Map.of("outcome", outcome.name())).reason(reason).build());
        return new Result(outcome, r.id(), r.state());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean markGoodsReturned(UUID orderId, UUID staffId) {
        FulfillmentStore.Row r = lockByOrder(orderId);
        if (r == null) {
            throw FulfillmentStore.notFound();
        }
        if (FulfillmentStates.RETURNED_TO_BUSINESS.equals(r.state())) {
            return false;
        }
        boolean cancelled = FulfillmentStates.FAILED.equals(r.state()) && jdbc.sql("""
                select review_decision = 'CANCELLED' from delivery_attempt where fulfillment_id = :f
                order by attempt_number desc limit 1""").param("f", r.id()).query(Boolean.class).optional()
            .orElse(false);
        if (!cancelled) {
            throw FulfillmentStore.invalidState(r.state());
        }
        Timestamp now = Timestamp.from(clock.instant());
        store.transition(r, FulfillmentStates.RETURNED_TO_BUSINESS, staffId, "Package received back", "", Map.of(),
                now);
        audit.record(AuditEntry.staff(staffId, "DELIVERY_RETURNED_TO_BUSINESS").resource("FULFILLMENT", r.id())
            .previous(Map.of("state", r.state())).next(Map.of("state", FulfillmentStates.RETURNED_TO_BUSINESS))
            .build());
        return true;
    }

    /** The caller holds the order lock; this locks the fulfillment row next. */
    private FulfillmentStore.Row lockByOrder(UUID orderId) {
        return jdbc.sql("select * from fulfillment where order_id = :o for no key update").param("o", orderId)
            .query(FulfillmentStore::row).optional().orElse(null);
    }

    private void invalidateCode(UUID fulfillmentId, Timestamp now) {
        jdbc.sql("""
                update pickup_authorization set invalidated_at = :now
                where fulfillment_id = :f and consumed_at is null and invalidated_at is null""")
            .param("now", now).param("f", fulfillmentId).update();
    }
}
