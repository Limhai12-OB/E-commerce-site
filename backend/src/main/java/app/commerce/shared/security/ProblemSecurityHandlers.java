package app.commerce.shared.security;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.web.ProblemFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/**
 * Writes 401 and 403 responses as problem documents. No {@code WWW-Authenticate} challenge is sent: the application
 * has no HTTP Basic or form login, and browsers must not show a credentials dialog. Refusals of signed-in principals
 * are recorded as security events (FR-STA-006).
 */
@Component
class ProblemSecurityHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ProblemFactory problems;
    private final JsonMapper json;
    private final ObjectProvider<SecurityEventRecorder> recorder;

    ProblemSecurityHandlers(ProblemFactory problems, JsonMapper json, ObjectProvider<SecurityEventRecorder> recorder) {
        this.problems = problems;
        this.json = json;
        this.recorder = recorder;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException {
        if (Boolean.TRUE.equals(request.getAttribute(SessionPrincipalFilter.SESSION_ENDED))) {
            write(request, response, HttpStatus.UNAUTHORIZED, ProblemCodes.SESSION_EXPIRED,
                    "The session has ended. Sign in again.");
            return;
        }
        write(request, response, HttpStatus.UNAUTHORIZED, ProblemCodes.UNAUTHENTICATED,
                "Authentication is required.");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException exception) throws IOException {
        if (exception instanceof CsrfException) {
            write(request, response, HttpStatus.FORBIDDEN, ProblemCodes.CSRF_TOKEN_INVALID,
                    "The request could not be verified. Reload the page and try again.");
            return;
        }
        if (OriginCheckFilter.REASON.equals(exception.getMessage())) {
            write(request, response, HttpStatus.FORBIDDEN, ProblemCodes.ORIGIN_NOT_ALLOWED,
                    "Requests from this origin are not accepted.");
            return;
        }
        if (SecurityContextHolder.getContext().getAuthentication() instanceof PrincipalAuthentication principal) {
            recorder.ifAvailable(r -> r.accessDenied(request, principal));
        }
        write(request, response, HttpStatus.FORBIDDEN, ProblemCodes.FORBIDDEN, "The request is not permitted.");
    }

    private void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String code,
            String detail) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        ProblemDetail problem = problems.complete(problems.create(status, code, detail), request);
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(response.getOutputStream(), problems.toMap(problem));
    }
}
