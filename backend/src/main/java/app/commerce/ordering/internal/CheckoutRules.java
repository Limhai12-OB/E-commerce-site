package app.commerce.ordering.internal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

import app.commerce.shared.money.Money;

/**
 * Checkout arithmetic and pairings, without I/O (unit-tested). Amounts are {@link BigDecimal} with two decimals; a line
 * total is the unit price times a whole quantity, so no rounding ever happens (FR-PAY-026). No tax (UBD-22), no
 * discount (FR-CHK-020), USD only (UBD-10).
 */
final class CheckoutRules {

    static final String DELIVERY = "DELIVERY";
    static final String PICKUP = "PICKUP";
    static final String CASH_ON_DELIVERY = "CASH_ON_DELIVERY";
    static final String PAY_AT_PICKUP = "PAY_AT_PICKUP";

    /** The offline payment method approved for each fulfillment method (FR-PAY-001, RULE-CHK-007, DT-01). */
    static final Map<String, String> PAYMENT_METHOD = Map.of(DELIVERY, CASH_ON_DELIVERY, PICKUP, PAY_AT_PICKUP);

    private CheckoutRules() {
    }

    record Totals(BigDecimal subtotal, BigDecimal deliveryCharge, BigDecimal total) {
    }

    static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        if (unitPrice == null || unitPrice.signum() <= 0 || quantity < 1) {
            throw new IllegalArgumentException("A positive price and quantity are required");
        }
        return unitPrice.setScale(2, RoundingMode.UNNECESSARY).multiply(BigDecimal.valueOf(quantity));
    }

    /** @param deliveryCharge null for a pickup order */
    static Totals totals(Collection<BigDecimal> lineTotals, BigDecimal deliveryCharge) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        for (BigDecimal t : lineTotals) {
            subtotal = subtotal.add(t);
        }
        BigDecimal delivery = deliveryCharge == null ? null : deliveryCharge.setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal total = delivery == null ? subtotal : subtotal.add(delivery);
        return new Totals(subtotal, delivery, total);
    }

    /** Whether the total the customer confirmed equals the recalculated total, currency included (FR-CHK-015). */
    static boolean confirmedTotalMatches(Money expected, BigDecimal total) {
        if (expected == null || expected.amount() == null || !Money.USD.equals(expected.currency())) {
            return false;
        }
        BigDecimal amount = Money.parse("expectedTotal.amount", expected.amount());
        return amount.compareTo(total) == 0;
    }

    static Optional<String> paymentMethodFor(String fulfillmentMethod) {
        return Optional.ofNullable(fulfillmentMethod == null ? null : PAYMENT_METHOD.get(fulfillmentMethod));
    }

    static boolean paymentMethodAllowed(String fulfillmentMethod, String paymentMethod) {
        return paymentMethod != null && paymentMethodFor(fulfillmentMethod).map(paymentMethod::equals).orElse(false);
    }
}
