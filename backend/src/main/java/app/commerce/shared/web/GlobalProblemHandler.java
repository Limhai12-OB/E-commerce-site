package app.commerce.shared.web;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Maps exceptions to RFC 9457 problem responses (docs/04-system-architecture/ARCHITECTURE.md Section 10.3). Unexpected
 * exceptions are logged once with their stack trace and answered with a generic problem; the stack trace, exception
 * type, and message never reach the client (NFR-SEC-024).
 */
@RestControllerAdvice
class GlobalProblemHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalProblemHandler.class);

    private final ProblemFactory problems;

    GlobalProblemHandler(ProblemFactory problems) {
        this.problems = problems;
    }

    @ExceptionHandler(ProblemException.class)
    ResponseEntity<Object> handleProblem(ProblemException ex, WebRequest request) {
        ProblemDetail problem = problems.create(ex.status(), ex.code(), ex.getMessage());
        ex.properties().forEach(problem::setProperty);
        HttpHeaders headers = new HttpHeaders();
        if (ex.properties().get(ProblemException.RETRY_AFTER) instanceof Number seconds) {
            headers.set(HttpHeaders.RETRY_AFTER, Long.toString(Math.max(1, seconds.longValue())));
        }
        return handleExceptionInternal(ex, problem, headers, ex.status(), request);
    }

    /**
     * A unique or foreign key violation that a service did not translate: usually two concurrent requests creating the
     * same thing. The constraint name is not disclosed.
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    ResponseEntity<Object> handleIntegrity(Exception ex, WebRequest request) {
        log.warn("Data integrity violation: {}", ex.getClass().getSimpleName());
        ProblemDetail problem = problems.create(HttpStatus.CONFLICT, ProblemCodes.CONFLICT,
                "The request conflicts with the current state. Reload and try again.");
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    /**
     * A lock wait that timed out, a deadlock, or a serialization failure: the transaction was rolled back and the
     * request may be repeated (with the same idempotency key where one is used). API 5.4: 503 TRY_AGAIN.
     */
    @ExceptionHandler(org.springframework.dao.PessimisticLockingFailureException.class)
    ResponseEntity<Object> handleLockFailure(Exception ex, WebRequest request) {
        log.warn("Transient lock failure: {}", ex.getClass().getSimpleName());
        ProblemDetail problem = problems.create(HttpStatus.SERVICE_UNAVAILABLE, ProblemCodes.TRY_AGAIN,
                "The service is busy. Try again in a moment.");
        problem.setProperty(ProblemException.RETRY_AFTER, 1);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.RETRY_AFTER, "1");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.SERVICE_UNAVAILABLE, request);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
            // Left to Spring Security, which distinguishes anonymous (401) from authenticated (403) callers.
            throw ex;
        }
        log.error("Unexpected error", ex);
        ProblemDetail problem = problems.create(HttpStatus.INTERNAL_SERVER_ERROR, ProblemCodes.INTERNAL_ERROR,
                "An unexpected error occurred. Quote the correlation identifier when reporting it.");
        return handleExceptionInternal(ex, problem, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = problems.create(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                "The request contains invalid values.");
        List<Map<String, Object>> errors = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("field", error.getField());
            item.put("code", fieldCode(error));
            errors.add(item);
        }
        ex.getBindingResult().getGlobalErrors().forEach(error -> errors.add(
                Map.of("field", "", "code", toUpperSnake(error.getCode()))));
        problem.setProperty(ProblemFactory.ERRORS, errors);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = problems.create(HttpStatus.BAD_REQUEST, ProblemCodes.MALFORMED_REQUEST,
                "The request body could not be read.");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {
        ResponseEntity<Object> response = super.handleExceptionInternal(ex, body, headers, statusCode, request);
        if (response != null && response.getBody() instanceof ProblemDetail problem) {
            problems.complete(problem, servletRequest(request));
        }
        return response;
    }

    private static HttpServletRequest servletRequest(WebRequest request) {
        return request instanceof NativeWebRequest nativeRequest
                ? nativeRequest.getNativeRequest(HttpServletRequest.class)
                : null;
    }

    /** Bean Validation constraint name as a stable code, for example {@code NotBlank} becomes {@code NOT_BLANK}. */
    private static String fieldCode(FieldError error) {
        return error.isBindingFailure() ? "INVALID_TYPE" : toUpperSnake(error.getCode());
    }

    static String toUpperSnake(String name) {
        if (name == null || name.isBlank()) {
            return "INVALID";
        }
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(java.util.Locale.ROOT);
    }
}
