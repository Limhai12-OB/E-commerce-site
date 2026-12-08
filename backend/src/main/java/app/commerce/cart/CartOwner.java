package app.commerce.cart;

import java.util.HexFormat;
import java.util.UUID;

/**
 * Whose cart a request addresses: the signed-in customer, or a guest browser identified by the keyed hash of its
 * cart cookie. A guest without a cookie has no cart yet ({@link #none()}). The cart is never chosen by an identifier in
 * the request, so no one can address another person's cart (IDOR).
 */
public record CartOwner(UUID customerId, byte[] guestTokenHmac) {

    public static CartOwner customer(UUID id) {
        return new CartOwner(id, null);
    }

    public static CartOwner guest(byte[] hmac) {
        return new CartOwner(null, hmac);
    }

    public static CartOwner none() {
        return new CartOwner(null, null);
    }

    public boolean isCustomer() {
        return customerId != null;
    }

    public boolean known() {
        return customerId != null || guestTokenHmac != null;
    }

    /** A stable, non-secret key for idempotency scopes: the customer id, or the hex form of the guest hash. */
    public String scopeKey() {
        if (customerId != null) {
            return "customer:" + customerId;
        }
        return guestTokenHmac == null ? "none" : "guest:" + HexFormat.of().formatHex(guestTokenHmac);
    }
}
