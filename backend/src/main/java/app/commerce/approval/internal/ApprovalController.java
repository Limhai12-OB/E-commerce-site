package app.commerce.approval.internal;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import app.commerce.approval.ApprovalState;
import app.commerce.approval.ApprovalView;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * EP-APR-01 to EP-APR-05 and EP-ROL-05 (API_SPECIFICATION.md Section 6.3). Decisions, executions, and withdrawals
 * require {@code If-Match} with the request's version, so that a person acts only on the state they saw. The required
 * permissions depend on the operation type and are checked in {@link ApprovalService}; the service compares people,
 * not roles. There is no endpoint that executes an arbitrary operation: execution runs the registered executor of the
 * request's own operation type with its stored, hash-checked proposal.
 */
@RestController
@RequestMapping("/api/v1/admin")
class ApprovalController {

    private final ApprovalService approvals;

    ApprovalController(ApprovalService approvals) {
        this.approvals = approvals;
    }

    record DecisionRequest(@NotNull @Pattern(regexp = "APPROVE|REJECT") String decision,
            @Size(max = 1000) String reason) {
    }

    @GetMapping("/approvals")
    PageResponse<ApprovalView> list(@RequestParam(defaultValue = "ALL") ApprovalService.Queue queue,
            @RequestParam(required = false) ApprovalState state, @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return approvals.list(queue, state, type, PageRequests.page(page), PageRequests.size(size));
    }

    @GetMapping("/approvals/{id}")
    ResponseEntity<ApprovalView> get(@PathVariable UUID id) {
        ApprovalView view = approvals.get(id);
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @PostMapping("/approvals/{id}/decision")
    ResponseEntity<ApprovalView> decide(@PathVariable UUID id, @RequestHeader(value = "If-Match", required = false)
            String ifMatch, @Valid @RequestBody DecisionRequest body) {
        ApprovalView view = approvals.decide(id, "APPROVE".equals(body.decision()), body.reason(),
                Versions.required(ifMatch));
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @PostMapping("/approvals/{id}/execution")
    ResponseEntity<Map<String, Object>> execute(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        ApprovalService.ExecutionResult result = approvals.execute(id, Versions.required(ifMatch));
        // A result may carry a one-time secret (an approved setup link, Task 20A SR-01): never stored by caches.
        return ResponseEntity.ok().eTag(Versions.etag(result.request().version())).header("Cache-Control", "no-store")
            .body(Map.of("request", result.request(), "state", result.request().state(), "result", result.result()));
    }

    @PostMapping("/approvals/{id}/withdrawal")
    ResponseEntity<ApprovalView> withdraw(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch) {
        ApprovalView view = approvals.withdraw(id, Versions.required(ifMatch));
        return ResponseEntity.ok().eTag(Versions.etag(view.version())).body(view);
    }

    @GetMapping("/approval-policies")
    @PreAuthorize("hasAnyAuthority('STAFF_MANAGE', 'ACCESS_APPROVE')")
    List<ApprovalService.PolicyView> policies() {
        return approvals.policyViews();
    }
}
