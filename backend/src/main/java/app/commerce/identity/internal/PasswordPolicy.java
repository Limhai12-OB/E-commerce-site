package app.commerce.identity.internal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.commerce.identity.IdentityCodes;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.config.AppProperties;
import app.commerce.shared.text.Texts;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Password rules (NFR-SEC-002, TGT-21 proposed): a minimum and a maximum length counted in Unicode code points after
 * NFC normalization, no composition rules, and refusal of predictable passwords. Pasting and password managers are not
 * restricted. The password is compared and hashed exactly as normalized here; it is never trimmed or truncated.
 *
 * <p>Predictability checks, without an external service: the bundled list {@code common-passwords.txt} (patterns that
 * reach the minimum length, maintained in this repository), a single repeated character or short repeated unit, a
 * plain ascending or descending run, and a password that contains the account's email address or name. A breached
 * password service (for example a k-anonymity range API) would need a decision on an external dependency; it is
 * recorded as an open item in SECURITY_ARCHITECTURE.md.
 */
@Component
class PasswordPolicy {

    private final int minLength;
    private final int maxLength;
    private final Set<String> common;

    PasswordPolicy(AppProperties properties) {
        this.minLength = properties.credentials().passwordMinLength();
        this.maxLength = properties.credentials().passwordMaxLength();
        this.common = load();
    }

    int minLength() {
        return minLength;
    }

    int maxLength() {
        return maxLength;
    }

    /** NFC normalization, the form in which passwords are hashed and compared. */
    static String normalize(String password) {
        return password == null ? null : Normalizer.normalize(password, Normalizer.Form.NFC);
    }

    /** Whether the input is too long to be worth hashing (sign-in and other comparisons refuse it without work). */
    boolean exceedsMaximum(String password) {
        return password != null && (password.length() > maxLength * 2 || Texts.codePoints(password) > maxLength);
    }

    /** Checks a new password and throws {@code VALIDATION_FAILED} with a field error when it is refused. */
    void check(String field, String password, String email, String name) {
        String code = violation(password, email, name);
        if (code != null) {
            Map<String, Object> error = code.equals(IdentityCodes.PASSWORD_TOO_SHORT)
                    ? Map.of("field", field, "code", code, "minLength", minLength)
                    : code.equals(IdentityCodes.PASSWORD_TOO_LONG)
                            ? Map.of("field", field, "code", code, "maxLength", maxLength)
                            : Map.of("field", field, "code", code);
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "The password does not meet the password rules.", Map.of("errors", List.of(error)));
        }
    }

    String violation(String password, String email, String name) {
        if (password == null) {
            return IdentityCodes.PASSWORD_TOO_SHORT;
        }
        int length = Texts.codePoints(password);
        if (length < minLength) {
            return IdentityCodes.PASSWORD_TOO_SHORT;
        }
        if (length > maxLength) {
            return IdentityCodes.PASSWORD_TOO_LONG;
        }
        String folded = fold(password);
        if (common.contains(folded) || repetitive(folded) || sequential(folded)) {
            return IdentityCodes.PASSWORD_TOO_COMMON;
        }
        if (containsAccountDetail(folded, email, name)) {
            return IdentityCodes.PASSWORD_CONTAINS_ACCOUNT_DETAILS;
        }
        return null;
    }

    /** Lower case without spaces, so that "Password Password" matches "passwordpassword". */
    static String fold(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    /** True when the password is one short unit (up to 4 characters) repeated, for example "abcabcabcabcabc". */
    static boolean repetitive(String folded) {
        int[] cps = folded.codePoints().toArray();
        for (int unit = 1; unit <= 4 && unit < cps.length; unit++) {
            boolean repeats = true;
            for (int i = unit; i < cps.length && repeats; i++) {
                repeats = cps[i] == cps[i % unit];
            }
            if (repeats) {
                return true;
            }
        }
        return false;
    }

    /** True for a plain run such as "123456789012345" or "abcdefghijklmno" (wrapping digits count as a run). */
    static boolean sequential(String folded) {
        int[] cps = folded.codePoints().toArray();
        if (cps.length < 2) {
            return true;
        }
        for (int step : new int[] {1, -1}) {
            boolean run = true;
            for (int i = 1; i < cps.length && run; i++) {
                int expected = cps[i - 1] + step;
                if (Character.isDigit(cps[i - 1])) {
                    expected = '0' + Math.floorMod(cps[i - 1] - '0' + step, 10);
                }
                run = cps[i] == expected;
            }
            if (run) {
                return true;
            }
        }
        return false;
    }

    static boolean containsAccountDetail(String folded, String email, String name) {
        List<String> parts = new ArrayList<>();
        if (email != null) {
            String e = fold(email);
            parts.add(e);
            int at = e.indexOf('@');
            if (at > 0) {
                parts.add(e.substring(0, at));
            }
        }
        if (name != null) {
            parts.add(fold(name));
            for (String word : name.split("\\s+")) {
                parts.add(fold(word));
            }
        }
        return parts.stream().filter(p -> p.codePointCount(0, p.length()) >= 4).anyMatch(folded::contains);
    }

    private static Set<String> load() {
        Set<String> result = new HashSet<>();
        try (InputStream in = PasswordPolicy.class.getResourceAsStream("common-passwords.txt")) {
            if (in == null) {
                throw new IllegalStateException("common-passwords.txt is missing");
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    result.add(fold(line.strip()));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return Set.copyOf(result);
    }
}
