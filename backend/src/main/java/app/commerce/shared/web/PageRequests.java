package app.commerce.shared.web;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;

/** Validation of {@code page} and {@code size} (API_SPECIFICATION.md Section 3.5: size default 20, maximum 100). */
public final class PageRequests {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private PageRequests() {
    }

    public static int page(Integer page) {
        if (page == null) {
            return 0;
        }
        if (page < 0) {
            throw invalid("page");
        }
        return page;
    }

    public static int size(Integer size) {
        if (size == null) {
            return DEFAULT_SIZE;
        }
        if (size < 1 || size > MAX_SIZE) {
            throw invalid("size");
        }
        return size;
    }

    private static ProblemException invalid(String field) {
        return new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                "The " + field + " parameter is out of range.",
                java.util.Map.of(ProblemFactory.ERRORS, java.util.List.of(java.util.Map.of("field", field, "code", "OUT_OF_RANGE"))));
    }
}
