package app.commerce.shared.text;

import app.commerce.shared.web.FieldErrors;

/**
 * Cambodian mobile and landline numbers (FR-LOC-008): accepted as typed with spaces, hyphens, dots, or parentheses, in
 * national form ({@code 012 345 678}) or international form ({@code +855 12 345 678}); stored as E.164
 * ({@code +85512345678}). Shared by customer accounts, saved addresses, and checkout.
 */
public final class CambodianPhones {

    private CambodianPhones() {
    }

    /** The E.164 form, or {@code null} for blank input; 400 {@code PHONE_INVALID} on {@code field} otherwise. */
    public static String normalize(String field, String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String digits = input.strip().replaceAll("[\\s.\\-()]", "");
        String national;
        if (digits.startsWith("+855")) {
            national = digits.substring(4);
        } else if (digits.startsWith("00855")) {
            national = digits.substring(5);
        } else if (digits.startsWith("0")) {
            national = digits.substring(1);
        } else {
            throw invalid(field);
        }
        if (national.startsWith("0")) {
            national = national.substring(1);
        }
        String result = "+855" + national;
        if (!result.matches("\\+855[1-9][0-9]{7,8}")) {
            throw invalid(field);
        }
        return result;
    }

    private static RuntimeException invalid(String field) {
        return FieldErrors.invalid(field, "PHONE_INVALID", "Enter a Cambodian phone number.");
    }
}
