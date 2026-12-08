package app.commerce.catalog.internal;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import app.commerce.shared.text.Texts;
import app.commerce.shared.web.FieldErrors;

/**
 * Input rules for catalog text (API_SPECIFICATION.md Section 3.8): NFC and trimmed (FR-LOC-010); the two content
 * languages are Khmer and English (FR-LOC-001); a missing language is reported, never substituted (FR-LOC-004).
 */
final class CatalogText {

    static final List<String> LOCALES = List.of("km", "en");
    static final int NAME_MAX = 200;
    static final int DESCRIPTION_MAX = 5000;
    static final int LABEL_MAX = 100;
    static final int REASON_MAX = 1000;

    private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    private CatalogText() {
    }

    static void requireLocale(String field, String locale) {
        if (!LOCALES.contains(locale)) {
            throw FieldErrors.invalid(field, "UNSUPPORTED_LOCALE", "The language must be km or en.");
        }
    }

    /** Optional text: cleaned, {@code null} when empty, refused when longer than {@code max} code points. */
    static String optional(String field, String value, int max) {
        String cleaned = Texts.cleanOrNull(value);
        if (cleaned != null && Texts.codePoints(cleaned) > max) {
            throw FieldErrors.invalid(field, "TOO_LONG", "The value is too long.");
        }
        return cleaned;
    }

    static String required(String field, String value, int max) {
        String cleaned = optional(field, value, max);
        if (cleaned == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A value is required.");
        }
        return cleaned;
    }

    /**
     * A short label in both languages, such as an option name or value: both {@code km} and {@code en} are required
     * because the label is shown to customers as it is (FR-LOC-003).
     */
    static Map<String, String> label(String field, Map<String, String> value) {
        if (value == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A label in Khmer and English is required.");
        }
        for (String key : value.keySet()) {
            requireLocale(field + "." + key, key);
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (String locale : LOCALES) {
            result.put(locale, required(field + "." + locale, value.get(locale), LABEL_MAX));
        }
        return result;
    }

    /** Text alternatives of an image per language; both optional (empty strings are dropped). */
    static Map<String, String> altText(String field, Map<String, String> value) {
        Map<String, String> result = new LinkedHashMap<>();
        if (value == null) {
            return result;
        }
        for (Map.Entry<String, String> entry : value.entrySet()) {
            requireLocale(field + "." + entry.getKey(), entry.getKey());
            String text = optional(field + "." + entry.getKey(), entry.getValue(), 300);
            if (text != null) {
                result.put(entry.getKey(), text);
            }
        }
        return result;
    }

    static String slug(String field, String value, int max) {
        String cleaned = Texts.cleanOrNull(value);
        if (cleaned == null) {
            throw FieldErrors.invalid(field, "REQUIRED", "A slug is required.");
        }
        cleaned = cleaned.toLowerCase(Locale.ROOT);
        if (cleaned.length() > max || !SLUG.matcher(cleaned).matches()) {
            throw FieldErrors.invalid(field, "INVALID_SLUG",
                    "A slug has lower-case Latin letters and digits separated by single hyphens.");
        }
        return cleaned;
    }

    /**
     * A slug derived from a name (DATABASE_DESIGN.md Section 5: lower-case Latin transliteration): accents removed,
     * anything else outside a to z and 0 to 9 becomes a hyphen. Empty when the name has no Latin letters or digits,
     * for example a Khmer-only name; the caller then uses the product identifier.
     */
    static String deriveSlug(String name, int max) {
        if (name == null) {
            return "";
        }
        String ascii = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        if (ascii.length() > max) {
            ascii = ascii.substring(0, max).replaceAll("-+$", "");
        }
        return ascii;
    }
}
