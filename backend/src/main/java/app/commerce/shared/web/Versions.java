package app.commerce.shared.web;

import java.util.Map;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;

/**
 * Optimistic concurrency for staff edits (API_SPECIFICATION.md Section 3.9): the client sends the entity tag
 * {@code "v<version>"} in {@code If-Match}; a missing header is 428, a different version 412 with the current tag.
 */
public final class Versions {

    private Versions() {
    }

    public static String etag(long version) {
        return "\"v" + version + "\"";
    }

    public static long required(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank()) {
            throw new ProblemException(HttpStatus.PRECONDITION_REQUIRED, ProblemCodes.PRECONDITION_REQUIRED,
                    "The If-Match header with the current version is required.");
        }
        String value = ifMatch.trim();
        if (value.startsWith("W/")) {
            value = value.substring(2);
        }
        if (!value.matches("\"v[0-9]{1,18}\"")) {
            throw new ProblemException(HttpStatus.PRECONDITION_FAILED, ProblemCodes.VERSION_CONFLICT,
                    "The If-Match header is not a valid version.");
        }
        return Long.parseLong(value.substring(2, value.length() - 1));
    }

    public static void check(long expected, long current) {
        if (expected != current) {
            throw new ProblemException(HttpStatus.PRECONDITION_FAILED, ProblemCodes.VERSION_CONFLICT,
                    "The record was changed by someone else. Reload it and try again.",
                    Map.of("currentVersion", etag(current)));
        }
    }
}
