package app.commerce.ordering;

import java.util.UUID;

/**
 * Order lifecycle steps taken by other modules (MODULE_DESIGN.md Section 4.11): fulfillment now, after-sales in
 * Task 18A. Every method joins the caller's transaction (MANDATORY), so the order changes together with the operation
 * that caused it, or not at all. Each transition is checked against SM-02 and recorded in the order history.
 */
public interface OrderLifecycle {

    /** Problem code: the payment is not recorded yet (FR-DLV-007, FR-PUP-007). */
    String PAYMENT_NOT_RECORDED = "PAYMENT_NOT_RECORDED";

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
     * Records a fulfillment (SM-05, SM-06) or reservation (SM-04) transition in the order's append-only history.
     *
     * @param staffId null for the system
     */
    void recordHistory(UUID orderId, String lifecycle, String fromState, String toState, UUID staffId, String reason);

    /** Raises an order exception (FR-ORD-011) from another module: {@code DELIVERY} or {@code PICKUP_CODE}. */
    UUID raiseException(UUID orderId, String source, String description);
}
