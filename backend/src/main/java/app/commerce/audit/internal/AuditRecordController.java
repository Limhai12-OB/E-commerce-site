package app.commerce.audit.internal;

import java.time.Instant;
import java.util.UUID;

import app.commerce.audit.AuditOutcome;
import app.commerce.audit.AuditRecordView;
import app.commerce.shared.ProblemCodes;
import app.commerce.shared.ProblemException;
import app.commerce.shared.web.PageRequests;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** EP-AUD-01 and EP-AUD-02 (API_SPECIFICATION.md Section 6.9). Permission {@code AUDIT_VIEW}. */
@RestController
@RequestMapping("/api/v1/admin/audit-records")
class AuditRecordController {

    private final AuditReviewService review;

    AuditRecordController(AuditReviewService review) {
        this.review = review;
    }

    @GetMapping
    AuditReviewService.CursorPage list(@RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to, @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) String action, @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String resourceId, @RequestParam(required = false) AuditOutcome outcome,
            @RequestParam(required = false) String cursor, @RequestParam(required = false) Integer size) {
        Long before = null;
        if (cursor != null && !cursor.isBlank()) {
            try {
                before = Long.parseLong(cursor);
            } catch (NumberFormatException e) {
                throw new ProblemException(HttpStatus.BAD_REQUEST, ProblemCodes.VALIDATION_FAILED,
                        "The cursor is not valid.");
            }
        }
        String actionFilter = action == null || action.isBlank() ? null : action.strip();
        return review.list(new AuditReviewService.Filter(from, to, actorId, actionFilter, blankToNull(resourceType),
                blankToNull(resourceId), outcome), before, PageRequests.size(size));
    }

    @GetMapping("/{id}")
    AuditRecordView get(@PathVariable UUID id) {
        return review.get(id).orElseThrow(() -> new ProblemException(HttpStatus.NOT_FOUND, ProblemCodes.NOT_FOUND,
                "The audit record does not exist or is not visible to you."));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
