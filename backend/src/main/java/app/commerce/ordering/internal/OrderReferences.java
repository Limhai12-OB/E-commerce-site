package app.commerce.ordering.internal;

import java.util.Locale;
import java.util.Optional;

import app.commerce.shared.crypto.SecureTokens;

/**
 * Order references (FR-ORD-001, RULE-GST-005): 10 random characters of Crockford Base32 (about 50 bits), stored
 * without separators and shown as {@code XXXX-XXXX-XX}. A reference is not a secret and never grants access by itself.
 */
final class OrderReferences {

    static final int LENGTH = 10;
    private static final String ALPHABET = "[0-9A-HJKMNP-TV-Z]";

    private OrderReferences() {
    }

    static String generate() {
        return SecureTokens.crockford(LENGTH);
    }

    static String display(String stored) {
        return stored.substring(0, 4) + "-" + stored.substring(4, 8) + "-" + stored.substring(8);
    }

    /** Accepts the shown or stored form, any case, with or without hyphens; empty for anything else. */
    static Optional<String> parse(String input) {
        if (input == null || input.length() > 20) {
            return Optional.empty();
        }
        String compact = input.replace("-", "").toUpperCase(Locale.ROOT);
        return compact.matches(ALPHABET + "{" + LENGTH + "}") ? Optional.of(compact) : Optional.empty();
    }
}
