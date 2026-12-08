package app.commerce.inventory.internal;

import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;

/** Text rules of the inventory module. */
final class InventoryText {

    static final int REASON_MAX = 1000;

    private InventoryText() {
    }

    /** A required reason of 1 to 1000 characters. */
    static String reason(String field, String value) {
        String text = value == null ? null : Texts.cleanOrNull(value);
        if (text == null || text.isEmpty()) {
            throw FieldErrors.invalid(field, "REQUIRED", "A reason is required.");
        }
        if (Texts.codePoints(text) > REASON_MAX) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most " + REASON_MAX + " characters.");
        }
        return text;
    }
}
