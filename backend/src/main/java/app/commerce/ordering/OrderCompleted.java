package app.commerce.ordering;

import java.util.UUID;

/** Published in the transaction that completes an order (SM-02 IN_FULFILLMENT to COMPLETED). */
public record OrderCompleted(UUID orderId, String reference, UUID customerId, String locale,
        String fulfillmentMethod) {
}
