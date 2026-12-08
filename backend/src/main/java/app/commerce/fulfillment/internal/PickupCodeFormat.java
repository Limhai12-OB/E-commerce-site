package app.commerce.fulfillment.internal;

import java.security.SecureRandom;
import java.util.Optional;

/**
 * Pickup code format (SECURITY_ARCHITECTURE.md Section 8, ADR-009): 8 decimal digits from {@link SecureRandom}, shown
 * as two groups of four. 10^8 values with at most 5 failed verifications per order before it is flagged give a chance
 * of guessing a given order's code of at most 5 in 10^8, within the proposed TGT-20 bound of 1 in 1,000,000. These
 * are technical security values from the design, not business policy.
 */
final class PickupCodeFormat {

    static final int DIGITS = 8;

    private static final SecureRandom RANDOM = new SecureRandom();

    private PickupCodeFormat() {
    }

    /** A new code, digits only, uniformly distributed over 00000000 to 99999999. */
    static String generate() {
        return String.format("%08d", RANDOM.nextInt(100_000_000));
    }

    /** {@code 12345678} shown as {@code 1234 5678}. */
    static String display(String code) {
        return code.substring(0, 4) + " " + code.substring(4);
    }

    /**
     * The digits of a presented code: spaces and hyphens are ignored. Empty when it is not 8 digits; such input is
     * refused before any lookup and counts as a failure like any other wrong code.
     */
    static Optional<String> normalize(String presented) {
        if (presented == null) {
            return Optional.empty();
        }
        String digits = presented.replace(" ", "").replace("-", "");
        return digits.matches("[0-9]{8}") ? Optional.of(digits) : Optional.empty();
    }
}
