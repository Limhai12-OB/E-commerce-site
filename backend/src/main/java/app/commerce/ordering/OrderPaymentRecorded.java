package app.commerce.ordering;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Published in the transaction that records an offline payment (FR-PAY-011, EP-ORD-11), so the payment confirmation
 * message (FR-NOT-002) is queued exactly when the record exists.
 */
public record OrderPaymentRecorded(UUID orderId, String reference, UUID customerId, String locale, BigDecimal amount,
        String currency) {
}
