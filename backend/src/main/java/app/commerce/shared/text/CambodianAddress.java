package app.commerce.shared.text;

import app.commerce.shared.web.FieldErrors;

/**
 * A delivery address in the form used in Cambodia (FR-LOC-008): recipient, phone, house and street, commune (sangkat),
 * district (khan), province or city, and an optional landmark. Used for saved addresses and checkout, so both accept
 * the same input.
 */
public record CambodianAddress(String recipientName, String recipientPhone, String addressLine, String commune,
        String district, String province, String landmark) {

    /** Cleans and validates every field; errors name {@code prefix + "." + field}. */
    public static CambodianAddress validated(String prefix, CambodianAddress input) {
        if (input == null) {
            throw FieldErrors.invalid(prefix, "REQUIRED", "An address is required.");
        }
        return new CambodianAddress(
                required(prefix + ".recipientName", input.recipientName(), 100),
                phone(prefix + ".recipientPhone", input.recipientPhone()),
                required(prefix + ".addressLine", input.addressLine(), 300),
                optional(prefix + ".commune", input.commune(), 100),
                optional(prefix + ".district", input.district(), 100),
                required(prefix + ".province", input.province(), 100),
                optional(prefix + ".landmark", input.landmark(), 300));
    }

    public static String required(String field, String value, int max) {
        String text = Texts.cleanOrNull(value);
        if (text == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "This field is required.");
        }
        return limit(field, text, max);
    }

    public static String optional(String field, String value, int max) {
        String text = Texts.cleanOrNull(value);
        return text == null ? null : limit(field, text, max);
    }

    public static String phone(String field, String value) {
        String phone = CambodianPhones.normalize(field, value);
        if (phone == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A phone number is required.");
        }
        return phone;
    }

    private static String limit(String field, String text, int max) {
        if (Texts.codePoints(text) > max) {
            throw FieldErrors.invalid(field, "TOO_LONG", "At most " + max + " characters.");
        }
        return text;
    }
}
