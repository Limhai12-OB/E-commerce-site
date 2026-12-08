package app.commerce.catalog.internal;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;

import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;

/**
 * SKU code standard (UBD-06, approved by the project owner on 2026-12-08): upper-case Latin letters and digits in
 * groups separated by single hyphens, unique across the whole catalog including archived items (FR-CAT-004). Codes
 * are entered by staff or generated. Input is upper-cased before it is checked, so "ab-12" is stored as "AB-12".
 */
final class SkuCodes {

    /** Technical limit; the standard itself sets no length. */
    static final int MAX_LENGTH = 64;
    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]+(-[A-Z0-9]+)*");
    /** Crockford Base32 without I, L, O, U: no letters that read as digits, no accidental words. */
    private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private SkuCodes() {
    }

    static String normalize(String field, String input) {
        String code = Texts.cleanOrNull(input);
        if (code == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A SKU code is required, or ask for one to be generated.");
        }
        code = code.toUpperCase(Locale.ROOT);
        if (!valid(code)) {
            throw FieldErrors.invalid(field, "INVALID_SKU_CODE",
                    "A SKU code has upper-case letters and digits in groups separated by single hyphens, at most "
                            + MAX_LENGTH + " characters.");
        }
        return code;
    }

    static boolean valid(String code) {
        return code != null && code.length() <= MAX_LENGTH && FORMAT.matcher(code).matches();
    }

    /** A generated code such as {@code 7KQ4M-2XD9P}: 50 random bits, so collisions are rare and retried. */
    static String generate() {
        StringBuilder code = new StringBuilder(11);
        for (int i = 0; i < 10; i++) {
            if (i == 5) {
                code.append('-');
            }
            code.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        }
        return code.toString();
    }
}
