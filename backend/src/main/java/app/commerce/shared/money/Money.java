package app.commerce.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.web.ProblemFactory;

import org.springframework.http.HttpStatus;

/**
 * A monetary value as the API exchanges it (API_SPECIFICATION.md Section 3.10): the amount as a decimal string, never a
 * floating-point number, with its ISO 4217 currency. Release 1 prices are USD only (FR-CAT-011, DATABASE_DESIGN.md
 * Section 6); amounts are {@code numeric(12,2)} in the database and {@link BigDecimal} in Java.
 */
public record Money(String amount, String currency) {

    public static final String USD = "USD";

    /** Up to 10 integer digits and 2 decimals: the range of {@code numeric(12,2)}, never negative. */
    private static final Pattern AMOUNT = Pattern.compile("(0|[1-9][0-9]{0,9})(\\.[0-9]{1,2})?");

    public static Money of(BigDecimal amount, String currency) {
        return amount == null ? null : new Money(amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString(), currency);
    }

    public static Money usd(BigDecimal amount) {
        return of(amount, USD);
    }

    /**
     * Parses a non-negative amount given as a decimal string with at most two decimals. Anything else, including
     * exponents, signs, separators, and more decimals, is refused rather than rounded.
     */
    public static BigDecimal parse(String field, String text) {
        if (text == null || !AMOUNT.matcher(text).matches()) {
            throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                    "Amounts are decimal strings with at most two decimals, for example \"12.50\".",
                    Map.of(ProblemFactory.ERRORS, List.of(Map.of("field", field, "code", "INVALID_AMOUNT"))));
        }
        return new BigDecimal(text).setScale(2, RoundingMode.UNNECESSARY);
    }
}
