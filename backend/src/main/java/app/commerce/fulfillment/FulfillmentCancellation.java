package app.commerce.fulfillment;

import java.util.UUID;

/**
 * The fulfillment steps of a cancellation and of failed-delivery recovery (Task 18A, OP-03, OP-06, SM-05, SM-06), used
 * by after-sales. Every method joins the caller's transaction (MANDATORY) and expects the caller to hold the order row
 * lock already (step 1 of the lock order, DATABASE_DESIGN.md Section 9.3); the fulfillment row is locked next.
 */
public interface FulfillmentCancellation {

    /** Problem code: the goods were handed over (dispatched or collected), so the order cannot be cancelled. */
    String ORDER_HANDED_OVER = "ORDER_HANDED_OVER";

    /**
     * Ends the fulfillment for a cancelled order and says what happens to the stock:
     * <ul>
     * <li>before handover (AWAITING_PREPARATION, PREPARED, ASSIGNED, READY_FOR_PICKUP): CANCELLED, the pickup code is
     * invalidated; the caller releases the reservations ({@link Outcome#CANCELLED});</li>
     * <li>UNCOLLECTED: RETURNED_TO_STOCK with a review recorded as CANCEL_ORDER, the code invalidated; the caller
     * releases the reservations ({@link Outcome#RETURNED_TO_STOCK});</li>
     * <li>FAILED with an unreviewed attempt: the attempt is reviewed as CANCELLED and the state stays FAILED until the
     * goods come back; nothing is released, because the stock was deducted at dispatch
     * ({@link Outcome#AWAITING_GOODS_RETURN});</li>
     * <li>no fulfillment yet (order not confirmed): {@link Outcome#NO_FULFILLMENT}.</li>
     * </ul>
     * Any other state (out for delivery, delivered, collected, already ended) is refused with 409
     * {@link #ORDER_HANDED_OVER} or {@code INVALID_STATE}, and nothing changes.
     */
    Result cancel(UUID orderId, UUID staffId, String reason);

    /**
     * The package of a cancelled failed delivery came back (FR-DLV-010): FAILED to RETURNED_TO_BUSINESS. A second call
     * changes nothing. Refused with 409 {@code INVALID_STATE} unless the failed delivery was reviewed as CANCELLED.
     *
     * @return whether the state changed now
     */
    boolean markGoodsReturned(UUID orderId, UUID staffId);

    enum Outcome {
        NO_FULFILLMENT, CANCELLED, RETURNED_TO_STOCK, AWAITING_GOODS_RETURN
    }

    /** @param fulfillmentId null for {@link Outcome#NO_FULFILLMENT} */
    record Result(Outcome outcome, UUID fulfillmentId, String previousState) {
    }
}
