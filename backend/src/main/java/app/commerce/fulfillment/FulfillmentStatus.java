package app.commerce.fulfillment;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Read access to an order's fulfillment for after-sales (Task 18A): cancellation is refused once stock was deducted
 * (FR-RET-003) and needs the fulfillment state to choose its path. The cancellation step is {@link FulfillmentCancellation}.
 */
public interface FulfillmentStatus {

    Optional<Status> forOrder(UUID orderId);

    /** @param stockDeductedAt set once, at dispatch or collection; null before handover */
    record Status(UUID fulfillmentId, UUID orderId, String method, String state, Instant stockDeductedAt,
            Instant completedAt, long version) {
    }
}
