package app.commerce.shared;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatusCode;

/**
 * Stable, client-translatable error codes (UPPER_SNAKE). Codes for business rules are added by the modules that own
 * those rules; this class holds only the generic codes used for HTTP-level failures.
 */
public final class ProblemCodes {

    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
    public static final String UNAUTHENTICATED = "UNAUTHENTICATED";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
    public static final String NOT_ACCEPTABLE = "NOT_ACCEPTABLE";
    public static final String CONFLICT = "CONFLICT";
    public static final String VERSION_CONFLICT = "VERSION_CONFLICT";
    public static final String PAYLOAD_TOO_LARGE = "PAYLOAD_TOO_LARGE";
    public static final String UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";
    public static final String PRECONDITION_REQUIRED = "PRECONDITION_REQUIRED";
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
    public static final String TRY_AGAIN = "TRY_AGAIN";
    public static final String REQUEST_FAILED = "REQUEST_FAILED";

    // Authentication and browser security (SECURITY_ARCHITECTURE.md, API_SPECIFICATION.md Section 3.6)
    /** One neutral code for every failed sign-in, recovery, or verification (NFR-SEC-004). */
    public static final String NOT_VERIFIED = "NOT_VERIFIED";
    public static final String SESSION_EXPIRED = "SESSION_EXPIRED";
    public static final String CSRF_TOKEN_INVALID = "CSRF_TOKEN_INVALID";
    public static final String ORIGIN_NOT_ALLOWED = "ORIGIN_NOT_ALLOWED";

    // State and policy
    public static final String INVALID_STATE = "INVALID_STATE";
    public static final String POLICY_NOT_CONFIGURED = "POLICY_NOT_CONFIGURED";
    public static final String IDEMPOTENCY_KEY_REUSED = "IDEMPOTENCY_KEY_REUSED";
    /** A required external capability (for example a message delivery channel) is not configured (UBD-25). */
    public static final String CHANNEL_NOT_CONFIGURED = "CHANNEL_NOT_CONFIGURED";

    private static final Pattern CODE = Pattern.compile("[A-Z][A-Z0-9]*(_[A-Z0-9]+)*");

    private ProblemCodes() {
    }

    /** The generic code for an HTTP status, used when no more specific code applies. */
    public static String forStatus(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> MALFORMED_REQUEST;
            case 401 -> UNAUTHENTICATED;
            case 403 -> FORBIDDEN;
            case 404 -> NOT_FOUND;
            case 405 -> METHOD_NOT_ALLOWED;
            case 406 -> NOT_ACCEPTABLE;
            case 409 -> CONFLICT;
            case 412 -> VERSION_CONFLICT;
            case 413 -> PAYLOAD_TOO_LARGE;
            case 415 -> UNSUPPORTED_MEDIA_TYPE;
            case 428 -> PRECONDITION_REQUIRED;
            case 429 -> RATE_LIMITED;
            case 503 -> TRY_AGAIN;
            default -> status.is5xxServerError() ? INTERNAL_ERROR : REQUEST_FAILED;
        };
    }

    static String requireValid(String code) {
        if (code == null || !CODE.matcher(code).matches()) {
            throw new IllegalArgumentException("Problem code must be UPPER_SNAKE: " + code);
        }
        return code;
    }
}
