package app.commerce.ordering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Read access to orders for later modules (fulfillment, after-sales, support), from the order's own snapshots. */
public interface OrderQuery {

    Optional<OrderSummary> summary(UUID orderId);

    /** The order with this reference, in display or compact form, case ignored; empty when it is not one. */
    Optional<OrderSummary> findByReference(String reference);

    /**
     * What staff need to prepare and hand over an order (Task 17A): contact, delivery address or pickup location
     * snapshot, and lines with their names. Personal data: only for callers that checked the staff permission.
     */
    Optional<OrderDetails> details(UUID orderId);

    /**
     * @param locale      the order's language (FR-NOT-009)
     * @param completedAt when the order was completed (delivered or collected); null otherwise. Task 19A: the return
     *                    period (UBD-20) is measured from it.
     */
    record OrderSummary(UUID id, String reference, UUID customerId, String state, String fulfillmentMethod,
            String paymentState, List<Line> lines, long version, String locale, Instant completedAt) {
    }

    record Line(UUID orderLineId, UUID skuId, int quantity) {
    }

    /**
     * @param pickupLocation   the snapshot taken at placement, or for orders placed before Task 17A the current
     *                         location ({@code source} tells which)
     */
    record OrderDetails(UUID id, String reference, UUID customerId, String locale, String state,
            String fulfillmentMethod, String paymentMethod, String paymentState, BigDecimal amountDue,
            String currency, String contactName, String contactPhone, DeliveryAddress deliveryAddress,
            PickupLocation pickupLocation, List<DetailLine> lines) {
    }

    record DeliveryAddress(String recipientName, String recipientPhone, String addressLine, String commune,
            String district, String province, String landmark) {
    }

    /** @param source {@code ORDER_SNAPSHOT} or {@code CURRENT_LOCATION} (orders placed before the snapshot existed) */
    record PickupLocation(UUID id, Map<String, String> name, Map<String, String> address,
            Map<String, String> collectionHours, String source) {
    }

    record DetailLine(UUID orderLineId, int lineNumber, UUID skuId, String skuCode, Map<String, String> productName,
            int quantity) {
    }
}
