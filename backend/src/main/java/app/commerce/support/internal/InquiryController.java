package app.commerce.support.internal;

import java.util.UUID;

import app.commerce.identity.RequestLimits;
import app.commerce.shared.security.ClientAddress;
import app.commerce.shared.web.PageResponse;
import app.commerce.shared.web.Versions;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Customer support API (API_SPECIFICATION.md Section 7F): EP-SPT-01 (public contact form, throttled) and EP-SPT-02 to
 * EP-SPT-05 (SUPPORT_HANDLE, checked on the service). Responses carry personal data and are never cached.
 */
@RestController
class InquiryController {

    private static final String ADMIN = "/api/v1/admin/inquiries";

    private final InquiryService inquiries;
    private final RequestLimits limits;

    InquiryController(InquiryService inquiries, RequestLimits limits) {
        this.inquiries = inquiries;
        this.limits = limits;
    }

    @PostMapping("/api/v1/store/inquiries")
    ResponseEntity<InquiryService.Receipt> submit(@RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody(required = false) InquiryService.InquiryInput input, HttpServletRequest request) {
        String address = ClientAddress.of(request);
        limits.countInquiry(address);
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
            .body(inquiries.submit(key, address, input));
    }

    @GetMapping(ADMIN)
    ResponseEntity<PageResponse<InquiryService.Summary>> list(@RequestParam(required = false) String state,
            @RequestParam(required = false) UUID assignedTo, @RequestParam(required = false) Boolean mine,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(inquiries.list(state, assignedTo, mine, page, size));
    }

    @GetMapping(ADMIN + "/{id}")
    ResponseEntity<InquiryService.Detail> get(@PathVariable UUID id) {
        return view(inquiries.get(id));
    }

    @PostMapping(ADMIN + "/{id}/notes")
    ResponseEntity<InquiryService.Detail> addNote(@PathVariable UUID id,
            @RequestBody(required = false) InquiryService.NoteInput input) {
        return view(inquiries.addNote(id, input));
    }

    @PatchMapping(ADMIN + "/{id}")
    ResponseEntity<InquiryService.Detail> update(@PathVariable UUID id,
            @RequestHeader(value = "If-Match", required = false) String ifMatch,
            @RequestBody(required = false) InquiryService.UpdateInput input) {
        return view(inquiries.update(id, ifMatch, input));
    }

    private static ResponseEntity<InquiryService.Detail> view(InquiryService.Detail detail) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).eTag(Versions.etag(detail.version()))
            .body(detail);
    }
}
