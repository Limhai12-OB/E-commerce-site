package app.commerce.cart;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** The cart module's interface for checkout (MODULE_DESIGN.md Section 4.10: CartQuery and CartCommands). */
public interface Carts {

    /**
     * The caller's cart owner. For a signed-in customer whose browser still carries a guest cart, the guest cart is
     * merged into the customer's cart first and the guest cookie is removed (UBD-58, owner decision of 2026-12-08).
     */
    CartOwner resolve(HttpServletRequest request, HttpServletResponse response);

    /** The owner's cart and lines, read without locks (for a quote). */
    Optional<CheckoutCart> read(CartOwner owner);

    /**
     * The owner's cart, locked for the placement transaction (MANDATORY): a second placement from the same cart waits
     * and then sees the lines the first one removed.
     */
    Optional<CheckoutCart> lockForCheckout(CartOwner owner);

    /** Removes the ordered SKUs from the cart after placement (MANDATORY); lines not ordered stay. */
    void removeOrderedLines(UUID cartId, Collection<UUID> skuIds);

    record CheckoutCart(UUID id, String locale, List<Line> lines) {
    }

    record Line(UUID itemId, UUID skuId, int quantity) {
    }
}
