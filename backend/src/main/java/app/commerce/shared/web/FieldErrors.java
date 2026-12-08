package app.commerce.shared.web;

import java.util.List;
import java.util.Map;

import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;

/** A 400 {@code VALIDATION_FAILED} problem naming one field, as Bean Validation failures do (Section 3.8). */
public final class FieldErrors {

    private FieldErrors() {
    }

    public static ProblemException invalid(String field, String code, String detail) {
        return new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED, detail,
                Map.of(ProblemFactory.ERRORS, List.of(Map.of("field", field, "code", code))));
    }
}
