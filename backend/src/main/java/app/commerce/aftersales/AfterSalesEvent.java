package app.commerce.aftersales;

import java.util.UUID;

/**
 * After-sales events (Task 19A), published in the transaction that makes the change, so a message exists in the
 * outbox exactly when the change does. They carry identifiers, the order reference, and the order's language only:
 * never the customer's reason, staff decision text, or notes. {@code customerId} is null for guest orders, which are
 * not messaged (UBD-25).
 */
public sealed interface AfterSalesEvent {

    UUID subjectId();

    UUID orderId();

    String reference();

    UUID customerId();

    String locale();

    /** A cancellation request was received (customer or support on their behalf); nothing has changed yet. */
    record CancellationRequested(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    /** A cancellation request was rejected; the order continues. */
    record CancellationRejected(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    record ReturnRequested(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    record ReturnApproved(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    record ReturnRejected(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    /** The goods of a return arrived; they are not yet inspected. */
    record ReturnReceived(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }

    /** Every received item of a return was inspected. No refund is implied (UBD-21). */
    record ReturnInspected(UUID subjectId, UUID orderId, String reference, UUID customerId, String locale)
            implements AfterSalesEvent {
    }
}
