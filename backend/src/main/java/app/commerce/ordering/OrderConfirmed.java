package app.commerce.ordering;

import java.util.UUID;

/**
 * Published when an order is confirmed (SM-02 PLACED to CONFIRMED), in the same transaction. The fulfillment module
 * (later milestone) will create the order's fulfillment record from it; the notification module queues a message.
 */
public record OrderConfirmed(UUID orderId, String reference, UUID customerId, String locale,
        String fulfillmentMethod) {
}
