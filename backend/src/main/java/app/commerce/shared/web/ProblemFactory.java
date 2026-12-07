package app.commerce.shared.web;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.config.AppProperties;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/**
 * Builds RFC 9457 problem details in the shape fixed by docs/07-api/API_SPECIFICATION.md Section 3.6: standard
 * members plus {@code code} and {@code correlationId}, and {@code errors} for field errors.
 */
@Component
public class ProblemFactory {

    public static final String CODE = "code";
    public static final String CORRELATION_ID = "correlationId";
    public static final String ERRORS = "errors";

    private final String typeBase;

    ProblemFactory(AppProperties properties) {
        this.typeBase = properties.problem().typeBaseUri().toString();
    }

    public ProblemDetail create(HttpStatusCode status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        HttpStatus known = HttpStatus.resolve(status.value());
        problem.setTitle(known != null ? known.getReasonPhrase() : "Error");
        applyCode(problem, code);
        return problem;
    }

    /** Fills in the members every problem must carry, keeping values that are already set. */
    public ProblemDetail complete(ProblemDetail problem, HttpServletRequest request) {
        Map<String, Object> properties = problem.getProperties();
        if (properties == null || !properties.containsKey(CODE)) {
            applyCode(problem, ProblemCodes.forStatus(HttpStatusCode.valueOf(problem.getStatus())));
        }
        if (request != null) {
            if (problem.getInstance() == null) {
                problem.setInstance(URI.create(request.getRequestURI()));
            }
            problem.setProperty(CORRELATION_ID, CorrelationIdFilter.current(request));
        }
        return problem;
    }

    /** The problem as an ordered map, for writers outside Spring MVC (security filters). */
    public Map<String, Object> toMap(ProblemDetail problem) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", problem.getType().toString());
        map.put("title", problem.getTitle());
        map.put("status", problem.getStatus());
        if (problem.getDetail() != null) {
            map.put("detail", problem.getDetail());
        }
        if (problem.getInstance() != null) {
            map.put("instance", problem.getInstance().toString());
        }
        if (problem.getProperties() != null) {
            map.putAll(problem.getProperties());
        }
        return map;
    }

    private void applyCode(ProblemDetail problem, String code) {
        problem.setProperty(CODE, code);
        problem.setType(URI.create(typeBase + code.toLowerCase(Locale.ROOT).replace('_', '-')));
    }
}
