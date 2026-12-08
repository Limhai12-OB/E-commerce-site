package app.commerce.access.internal;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import app.commerce.access.StaffCredentialIssuer;
import app.commerce.approval.ApprovalView;
import app.commerce.shared.web.PageRequests;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff administration, EP-STF-01 to EP-STF-07 (API_SPECIFICATION.md Section 6.3) with the Task 14 amendments:
 * reactivation, session revocation, and re-issue of a credential setup link. Every operation requires
 * {@code STAFF_MANAGE}; the services check it again and refuse changes to one's own access.
 */
@RestController
@RequestMapping("/api/v1/admin/staff")
class StaffController {

    private final StaffManagementService staff;

    StaffController(StaffManagementService staff) {
        this.staff = staff;
    }

    record CreateStaff(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 200) String fullName) {
    }

    record UpdateStaff(@Email @Size(max = 254) String email, @Size(min = 1, max = 200) String fullName) {
    }

    record Reason(@NotBlank @Size(max = 1000) String reason) {
    }

    record RoleChange(List<UUID> grant, List<UUID> remove, @NotBlank @Size(max = 1000) String reason) {
    }

    @GetMapping
    PageResponse<StaffManagementService.StaffSummary> list(@RequestParam(required = false) String q,
            @RequestParam(required = false) String status, @RequestParam(required = false) UUID roleId,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return staff.list(q, status, roleId, PageRequests.page(page), PageRequests.size(size));
    }

    @PostMapping
    ResponseEntity<Map<String, Object>> create(@RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody CreateStaff body) {
        StaffManagementService.CreatedStaff created = staff.create(key, body.email(), body.fullName());
        StaffCredentialIssuer.SetupLink link = created.setupLink();
        return ResponseEntity.created(URI.create("/api/v1/admin/staff/" + created.staff().id()))
            .eTag(Versions.etag(created.staff().version()))
            .header("Cache-Control", "no-store")
            .body(link == null ? Map.of("staff", created.staff())
                    : Map.of("staff", created.staff(), "setupLink", link));
    }

    @GetMapping("/{id}")
    ResponseEntity<StaffManagementService.StaffDetail> get(@PathVariable UUID id) {
        var detail = staff.get(id);
        return ResponseEntity.ok().eTag(Versions.etag(detail.version())).body(detail);
    }

    /** Task 20A (SR-01): 202 with the approval request when an email change of a sensitive account needs one. */
    @PatchMapping("/{id}")
    ResponseEntity<?> update(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @Valid @RequestBody UpdateStaff body) {
        var result = staff.update(id, Versions.required(ifMatch), body.email(), body.fullName());
        var detail = result.staff();
        if (result.emailChangeRequest() != null) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).eTag(Versions.etag(detail.version()))
                .body(Map.of("staff", detail, "approvalRequest", result.emailChangeRequest()));
        }
        return ResponseEntity.ok().eTag(Versions.etag(detail.version())).body(detail);
    }

    @PostMapping("/{id}/deactivation")
    ResponseEntity<StaffManagementService.StaffDetail> deactivate(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @Valid @RequestBody Reason body) {
        var detail = staff.deactivate(id, Versions.required(ifMatch), body.reason());
        return ResponseEntity.ok().eTag(Versions.etag(detail.version())).body(detail);
    }

    /** Task 20A (SR-01): 202 with the approval request when the account holds sensitive permissions. */
    @PostMapping("/{id}/reactivation")
    ResponseEntity<?> reactivate(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch, @Valid @RequestBody Reason body) {
        var result = staff.reactivate(id, Versions.required(ifMatch), body.reason());
        if (result.request() != null) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result.request());
        }
        return ResponseEntity.ok().eTag(Versions.etag(result.staff().version())).body(result.staff());
    }

    @PostMapping("/{id}/session-revocations")
    Map<String, Object> revokeSessions(@PathVariable UUID id, @Valid @RequestBody Reason body) {
        return Map.of("sessionsEnded", staff.revokeSessions(id, body.reason()));
    }

    /** Task 20A (SR-01): 202 with the approval request when the account holds sensitive permissions. */
    @PostMapping("/{id}/credential-setups")
    ResponseEntity<?> issueSetupLink(@PathVariable UUID id, @Valid @RequestBody Reason body) {
        var result = staff.issueSetupLink(id, body.reason());
        if (result.request() != null) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result.request());
        }
        return ResponseEntity.status(HttpStatus.CREATED).header("Cache-Control", "no-store").body(result.link());
    }

    @PostMapping("/{id}/role-change-requests")
    ResponseEntity<StaffManagementService.RoleChangeResult> changeRoles(@PathVariable UUID id,
            @Valid @RequestBody RoleChange body) {
        var result = staff.changeRoles(id, body.grant(), body.remove(), body.reason());
        return ResponseEntity.status(result.grantRequests().isEmpty() ? HttpStatus.OK : HttpStatus.ACCEPTED)
            .body(result);
    }

    @PostMapping("/{id}/second-factor-reset-requests")
    ResponseEntity<ApprovalView> requestMfaReset(@PathVariable UUID id, @Valid @RequestBody Reason body) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(staff.requestSecondFactorReset(id, body.reason()));
    }
}
