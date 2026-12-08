package app.commerce.ordering.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import app.commerce.shared.ProblemException;
import app.commerce.shared.money.Money;

import org.junit.jupiter.api.Test;

/** Unit tests of the order lifecycle (SM-02), references, totals, and payment pairing (Task 16A). */
class OrderRulesTest {

    // ---- SM-02 -------------------------------------------------------------------------------------------------

    @Test
    void onlyApprovedTransitionsExist() {
        assertThat(OrderStates.allowed("PLACED", "CONFIRMED")).isTrue();
        assertThat(OrderStates.allowed("PLACED", "EXPIRED")).isTrue();
        assertThat(OrderStates.allowed("PLACED", "CANCELLED")).isTrue();
        assertThat(OrderStates.allowed("CONFIRMED", "IN_FULFILLMENT")).isTrue();
        assertThat(OrderStates.allowed("CONFIRMED", "CANCELLED")).isTrue();
        assertThat(OrderStates.allowed("IN_FULFILLMENT", "COMPLETED")).isTrue();
        assertThat(OrderStates.allowed("IN_FULFILLMENT", "CANCELLED")).isTrue();

        assertThat(OrderStates.allowed("PLACED", "COMPLETED")).isFalse();
        assertThat(OrderStates.allowed("PLACED", "IN_FULFILLMENT")).isFalse();
        assertThat(OrderStates.allowed("CONFIRMED", "PLACED")).isFalse();
        assertThat(OrderStates.allowed("CONFIRMED", "EXPIRED")).isFalse();
        assertThat(OrderStates.allowed("CONFIRMED", "CONFIRMED")).isFalse();
        assertThat(OrderStates.allowed("UNKNOWN", "CONFIRMED")).isFalse();
    }

    @Test
    void finalStatesHaveNoWayOut() {
        for (String terminal : List.of("COMPLETED", "CANCELLED", "EXPIRED")) {
            assertThat(OrderStates.terminal(terminal)).isTrue();
            for (String to : OrderService.STATES) {
                assertThat(OrderStates.allowed(terminal, to)).as(terminal + " -> " + to).isFalse();
            }
        }
        assertThat(OrderStates.terminal("PLACED")).isFalse();
        assertThat(OrderService.STATES).isEqualTo(
                Set.of("PLACED", "CONFIRMED", "IN_FULFILLMENT", "COMPLETED", "CANCELLED", "EXPIRED"));
    }

    // ---- references --------------------------------------------------------------------------------------------

    @Test
    void referencesAreTenCrockfordCharactersShownInThreeGroups() {
        for (int i = 0; i < 200; i++) {
            String reference = OrderReferences.generate();
            assertThat(reference).matches("[0-9A-HJKMNP-TV-Z]{10}");
            String shown = OrderReferences.display(reference);
            assertThat(shown).matches("[0-9A-Z]{4}-[0-9A-Z]{4}-[0-9A-Z]{2}");
            assertThat(OrderReferences.parse(shown)).contains(reference);
            assertThat(OrderReferences.parse(shown.toLowerCase())).contains(reference);
        }
    }

    @Test
    void malformedReferencesAreRefused() {
        assertThat(OrderReferences.parse(null)).isEmpty();
        assertThat(OrderReferences.parse("")).isEmpty();
        assertThat(OrderReferences.parse("7KQ4-M2XD-9")).isEmpty();
        assertThat(OrderReferences.parse("7KQ4-M2XD-9PP")).isEmpty();
        assertThat(OrderReferences.parse("7KQ4-M2XD-9U")).isEmpty();
        assertThat(OrderReferences.parse("7KQ4-M2XD-9I")).isEmpty();
        assertThat(OrderReferences.parse("' or 1=1 --")).isEmpty();
        assertThat(OrderReferences.parse("x".repeat(500))).isEmpty();
        assertThat(OrderReferences.parse("7KQ4-M2XD-9P")).contains("7KQ4M2XD9P");
    }

    // ---- totals ------------------------------------------------------------------------------------------------

    @Test
    void totalsAreExactWithoutRounding() {
        assertThat(CheckoutRules.lineTotal(new BigDecimal("12.50"), 3)).isEqualByComparingTo("37.50");
        assertThat(CheckoutRules.lineTotal(new BigDecimal("0.01"), 999)).isEqualByComparingTo("9.99");
        CheckoutRules.Totals delivery = CheckoutRules.totals(
                List.of(new BigDecimal("37.50"), new BigDecimal("0.10")), new BigDecimal("0"));
        assertThat(delivery.subtotal()).isEqualByComparingTo("37.60");
        assertThat(delivery.deliveryCharge()).isEqualByComparingTo("0.00");
        assertThat(delivery.total()).isEqualByComparingTo("37.60");
        CheckoutRules.Totals pickup = CheckoutRules.totals(List.of(new BigDecimal("5.00")), null);
        assertThat(pickup.deliveryCharge()).isNull();
        assertThat(pickup.total()).isEqualByComparingTo("5.00");
    }

    @Test
    void invalidLinesAreRefused() {
        assertThatThrownBy(() -> CheckoutRules.lineTotal(BigDecimal.ZERO, 1))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CheckoutRules.lineTotal(new BigDecimal("1.00"), 0))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CheckoutRules.lineTotal(new BigDecimal("1.005"), 1))
            .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void theConfirmedTotalMustMatchExactlyAndInUsd() {
        BigDecimal total = new BigDecimal("37.50");
        assertThat(CheckoutRules.confirmedTotalMatches(new Money("37.50", "USD"), total)).isTrue();
        assertThat(CheckoutRules.confirmedTotalMatches(new Money("37.5", "USD"), total)).isTrue();
        assertThat(CheckoutRules.confirmedTotalMatches(new Money("37.49", "USD"), total)).isFalse();
        assertThat(CheckoutRules.confirmedTotalMatches(new Money("37.50", "KHR"), total)).isFalse();
        assertThat(CheckoutRules.confirmedTotalMatches(null, total)).isFalse();
        assertThatThrownBy(() -> CheckoutRules.confirmedTotalMatches(new Money("-37.50", "USD"), total))
            .isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CheckoutRules.confirmedTotalMatches(new Money("3.75e1", "USD"), total))
            .isInstanceOf(ProblemException.class);
    }

    @Test
    void eachFulfillmentMethodHasItsOfflinePaymentMethod() {
        assertThat(CheckoutRules.paymentMethodAllowed("DELIVERY", "CASH_ON_DELIVERY")).isTrue();
        assertThat(CheckoutRules.paymentMethodAllowed("PICKUP", "PAY_AT_PICKUP")).isTrue();
        assertThat(CheckoutRules.paymentMethodAllowed("DELIVERY", "PAY_AT_PICKUP")).isFalse();
        assertThat(CheckoutRules.paymentMethodAllowed("PICKUP", "CASH_ON_DELIVERY")).isFalse();
        assertThat(CheckoutRules.paymentMethodAllowed("DELIVERY", "CARD")).isFalse();
        assertThat(CheckoutRules.paymentMethodAllowed("DELIVERY", null)).isFalse();
        assertThat(CheckoutRules.paymentMethodAllowed(null, "CASH_ON_DELIVERY")).isFalse();
    }

    // ---- contact -----------------------------------------------------------------------------------------------

    @Test
    void contactNeedsANameAndACambodianPhone() {
        CheckoutService.ContactInput contact = CheckoutService.contact(
                new CheckoutService.ContactInput("  Sok  Dara ", "012 345 678"));
        assertThat(contact.phone()).isEqualTo("+85512345678");
        assertThat(contact.name()).isNotBlank();
        assertThatThrownBy(() -> CheckoutService.contact(null)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CheckoutService.contact(new CheckoutService.ContactInput("", "012345678")))
            .isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CheckoutService.contact(new CheckoutService.ContactInput("Dara", "+14155550100")))
            .isInstanceOf(ProblemException.class);
        assertThat(CheckoutService.locale(null)).isEqualTo("km");
        assertThatThrownBy(() -> CheckoutService.locale("fr")).isInstanceOf(ProblemException.class);
    }
}
