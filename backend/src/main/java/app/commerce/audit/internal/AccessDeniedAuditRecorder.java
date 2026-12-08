package app.commerce.audit.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletRequest;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.shared.security.AuthenticatedPrincipal;
import app.commerce.shared.security.PrincipalAuthentication;
import app.commerce.shared.security.Realm;
import app.commerce.shared.security.SecurityEventRecorder;

import org.springframework.stereotype.Component;

/**
 * Records requests refused for lack of permission as {@code ACCESS_DENIED} (FR-STA-006, AC-SEC-008).
 *
 * <p>Task 20A (SR-05): at most {@link #LIMIT} records per principal in each {@link #WINDOW}, so a signed-in account
 * repeating refused requests cannot grow the hash-chained audit log without bound or keep its append lock busy. Further
 * refusals in the window are summarised by one warning in the application log (principal identifier only). The
 * counters are kept per application instance; with several instances the bound is per instance.
 */
@Component
class AccessDeniedAuditRecorder implements SecurityEventRecorder {

    static final int LIMIT = 10;
    static final Duration WINDOW = Duration.ofMinutes(10);
    private static final int MAX_TRACKED = 10_000;
    private static final Logger log = LoggerFactory.getLogger(AccessDeniedAuditRecorder.class);

    private final AuditLog audit;
    private final Clock clock;
    private final Map<UUID, Window> windows = new LinkedHashMap<>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<UUID, Window> eldest) {
            return size() > MAX_TRACKED;
        }
    };

    private static final class Window {
        Instant start;
        int count;
    }

    AccessDeniedAuditRecorder(AuditLog audit, Clock clock) {
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    public void accessDenied(HttpServletRequest request, PrincipalAuthentication authentication) {
        AuthenticatedPrincipal principal = authentication.getPrincipal();
        int count = countInWindow(principal.id());
        if (count > LIMIT) {
            if (count == LIMIT + 1) {
                log.warn("Further refused requests of principal {} in this {}-minute window are not audited",
                        principal.id(), WINDOW.toMinutes());
            }
            return;
        }
        AuditEntry.Builder entry = principal.realm() == Realm.STAFF
                ? AuditEntry.staff(principal.id(), "ACCESS_DENIED")
                : AuditEntry.customer(principal.id(), "ACCESS_DENIED");
        String path = request.getRequestURI();
        audit.recordIndependently(entry.outcome(AuditOutcome.DENIED)
            .resource("API_REQUEST", request.getMethod() + " " + (path.length() > 200 ? path.substring(0, 200) : path))
            .build());
    }

    /** This refusal's number within the principal's current window. */
    private synchronized int countInWindow(UUID principal) {
        Instant now = clock.instant();
        Window window = windows.computeIfAbsent(principal, id -> new Window());
        if (window.start == null || !now.isBefore(window.start.plus(WINDOW))) {
            window.start = now;
            window.count = 0;
        }
        return ++window.count;
    }
}
