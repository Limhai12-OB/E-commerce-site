package app.commerce.cart.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.commerce.cart.CartOwner;
import app.commerce.shared.ProblemException;

import org.junit.jupiter.api.Test;

/** Unit tests of cart quantities and ownership (Task 16A). */
class CartRulesTest {

    @Test
    void quantitiesAreWholeNumbersWithinTheTechnicalLimit() {
        assertThat(CartService.quantity(1, 1)).isEqualTo(1);
        assertThat(CartService.quantity(999, 1)).isEqualTo(999);
        assertThat(CartService.quantity(0, 0)).isZero();
        assertThatThrownBy(() -> CartService.quantity(0, 1)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CartService.quantity(-1, 0)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CartService.quantity(1000, 1)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CartService.quantity(Integer.MAX_VALUE, 1)).isInstanceOf(ProblemException.class);
        assertThatThrownBy(() -> CartService.quantity(null, 1)).isInstanceOf(ProblemException.class);
    }

    @Test
    void ownersAreCustomersOrGuestsWithDistinctScopes() {
        java.util.UUID id = java.util.UUID.randomUUID();
        CartOwner customer = CartOwner.customer(id);
        CartOwner guest = CartOwner.guest(new byte[] {1, 2, 3});
        assertThat(customer.isCustomer()).isTrue();
        assertThat(customer.known()).isTrue();
        assertThat(guest.isCustomer()).isFalse();
        assertThat(guest.known()).isTrue();
        assertThat(CartOwner.none().known()).isFalse();
        assertThat(customer.scopeKey()).isEqualTo("customer:" + id);
        assertThat(guest.scopeKey()).startsWith("guest:").isNotEqualTo(customer.scopeKey());
    }
}
