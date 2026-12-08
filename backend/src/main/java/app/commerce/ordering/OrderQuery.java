package app.commerce.ordering;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Read access to orders for later modules (fulfillment, after-sales, support): state and lines, no contact data. */
public interface OrderQuery {

    Optional<OrderSummary> summary(UUID orderId);

    record OrderSummary(UUID id, String reference, UUID customerId, String state, String fulfillmentMethod,
            String paymentState, List<Line> lines, long version) {
    }

    record Line(UUID orderLineId, UUID skuId, int quantity) {
    }
}
