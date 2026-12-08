package app.commerce.notification.internal;

import java.time.LocalDate;
import java.util.UUID;

import app.commerce.shared.web.PageResponse;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Notification administration (API_SPECIFICATION.md Section 7: EP-NOT-01 and EP-NOT-02, with the Task 19A detail
 * and statistics additions). SUPPORT_HANDLE, checked on the service. Never cached.
 */
@RestController
class NotificationAdminController {

    private static final String BASE = "/api/v1/admin/notifications";

    private final NotificationAdminService notifications;

    NotificationAdminController(NotificationAdminService notifications) {
        this.notifications = notifications;
    }

    @GetMapping(BASE)
    ResponseEntity<PageResponse<NotificationAdminService.Summary>> list(@RequestParam(required = false) String state,
            @RequestParam(required = false) String eventType, @RequestParam(required = false) String recipientType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(notifications.list(state, eventType, recipientType, from, to, page, size));
    }

    @GetMapping(BASE + "/statistics")
    ResponseEntity<NotificationAdminService.Statistics> statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(notifications.statistics(from, to));
    }

    @GetMapping(BASE + "/{id}")
    ResponseEntity<NotificationAdminService.Detail> get(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(notifications.get(id));
    }

    @PostMapping(BASE + "/{id}/resend")
    ResponseEntity<NotificationAdminService.Detail> resend(@PathVariable UUID id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(notifications.resend(id));
    }
}
