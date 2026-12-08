package app.commerce.ordering;

import java.util.UUID;

/**
 * Order lifecycle steps taken by other modules (MODULE_DESIGN.md Section 4.11): fulfillment now, after-sales in
 * Task 18A. Every method joins the caller's transaction (MANDATORY), so the order changes together with the operation
 * that caused it, or not at all. After-sales (Task 18A) adds cancellation. Each transition is checked against SM-02 and recorded in the order history.
 */
public interface OrderLifecycle {

    /** Problem code: the payment is not recorded yet (FR-DLV-007, FR-PUP-007). */
    String PAYMENT_NOT_RECORDED = "PAYMENT_NOT_RECORDED";

    /**
     * Problem code: a paid order is not cancelled while refunds do not exist (owner decision of 2026-12-08; FR-RET-006
     * is deferred with UBD-21 and UBD-44).
     */
    String PAYMENT_RECORDED_REFUND_REQUIRED = "PAYMENT_RECORDED_REFUND_REQUIRED";

    /** Payment states in which money may have been taken: cancellation is refused in them. */
    java.util.Set<String> MONEY_TAKEN = java.util.Set.of("PAID", "PENDING_VERIFICATION", "PARTLY_REFUNDED", "REFUNDED");

    /**
     * Locks the order row (step 1 of the lock order, DATABASE_DESIGN.md Section 9.3) and returns its current state.
     * Uses {@code FOR NO KEY UPDATE}, so rows that only reference the order (history, exceptions) can still be
     * written by other transactions.
     */
    OrderQuery.OrderSummary lock(UUID orderId);

    /** SM-02 CONFIRMED to IN_FULFILLMENT, "preparation started"; 409 {@code INVALID_STATE} from any other state. */
    void markInFulfillment(UUID orderId, UUID staffId);

    /**
     * SM-02 IN_FULFILLMENT to COMPLETED when the goods were delivered or collected. Refused with 409
     * {@code PAYMENT_NOT_RECORDED} unless the payment is PAID (FR-DLV-007, FR-PUP-007), and with 409
     * {@code INVALID_STATE} from any state other than IN_FULFILLMENT. Publishes {@link OrderCompleted}.
     */
    void complete(UUID orderId, UUID staffId);

    /**
     * SM-02 PLACED, CONFIRMED, or IN_FULFILLMENT to CANCELLED (Task 18A, OP-03, OP-06), with the staff reason.
     * Refused with 409 {@code INVALID_STATE} from any other state and with 409
     * {@code PAYMENT_RECORDED_REFUND_REQUIRED} when money may have been taken ({@link #MONEY_TAKEN}). An unpaid payment
     * becomes NOT_REQUIRED (OP-03 step 4). Publishes {@link OrderCancelled}. The caller has already ended the
     * reservations and the fulfillment in the same transaction.
     */
    void cancel(UUID orderId, UUID staffId, String reason);

    /**
     * Records a fulfillment (SM-05, SM-06), reservation (SM-04), or return (SM-07) transition in the order's
     * append-only history.
     *
     * @param staffId null for the system
     */
    void recordHistory(UUID orderId, String lifecycle, String fromState, String toState, UUID staffId, String reason);

    /**
     * Task 19A: as {@link #recordHistory}, for a transition the signed-in customer caused (a return request), so the
     * history names the customer instead of the system.
     */
    void recordCustomerHistory(UUID orderId, String lifecycle, String fromState, String toState, UUID customerId,
            String reason);

    /** Raises an order exception (FR-ORD-011) from another module: {@code DELIVERY} or {@code PICKUP_CODE}. */
    UUID raiseException(UUID orderId, String source, String description);
}
