package app.commerce.shared.text;

import java.text.Normalizer;
import java.util.Locale;

/** Text input rules of API_SPECIFICATION.md Section 3.8: trimmed and normalized to Unicode NFC (FR-LOC-010). */
public final class Texts {

    private Texts() {
    }

    /** NFC-normalized and trimmed; {@code null} stays {@code null}. */
    public static String clean(String value) {
        return value == null ? null : Normalizer.normalize(value, Normalizer.Form.NFC).strip();
    }

    /** Clean text, or {@code null} when nothing is left. */
    public static String cleanOrNull(String value) {
        String cleaned = clean(value);
        return cleaned == null || cleaned.isEmpty() ? null : cleaned;
    }

    /**
     * Email addresses are compared without regard to case (the columns are {@code citext}); they are stored trimmed,
     * NFC-normalized, and in lower case so that what the user sees is consistent.
     */
    public static String email(String value) {
        String cleaned = clean(value);
        return cleaned == null ? null : cleaned.toLowerCase(Locale.ROOT);
    }

    /** Number of Unicode code points, the unit in which password lengths are counted. */
    public static int codePoints(String value) {
        return value.codePointCount(0, value.length());
    }
}
