package app.commerce.shared;

import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;

/**
 * An expected failure that maps to an RFC 9457 problem response with a stable error code
 * (docs/07-api/API_SPECIFICATION.md Section 3.6). Modules throw this type, or subclasses of it, instead of building
 * HTTP responses themselves. The detail text must not contain personal data, secrets, or internal identifiers.
 */
public class ProblemException extends RuntimeException {

    /** Problem property whose value, in seconds, is also sent as the {@code Retry-After} header. */
    public static final String RETRY_AFTER = "retryAfterSeconds";

    private final HttpStatus status;
    private final String code;
    private final Map<String, Object> properties;

    public ProblemException(HttpStatus status, String code, String detail) {
        this(status, code, detail, Map.of());
    }

    public ProblemException(HttpStatus status, String code, String detail, Map<String, Object> properties) {
        super(detail);
        this.status = Objects.requireNonNull(status, "status");
        this.code = ProblemCodes.requireValid(code);
        this.properties = Map.copyOf(properties);
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }

    /** Additional problem members, for example the current state for {@code INVALID_STATE}. */
    public Map<String, Object> properties() {
        return properties;
    }
}
