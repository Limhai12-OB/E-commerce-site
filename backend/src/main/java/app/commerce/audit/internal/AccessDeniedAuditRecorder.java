package app.commerce.audit.internal;

import jakarta.servlet.http.HttpServletRequest;

import app.commerce.audit.AuditEntry;
import app.commerce.audit.AuditLog;
import app.commerce.audit.AuditOutcome;
import app.commerce.shared.security.AuthenticatedPrincipal;
import app.commerce.shared.security.PrincipalAuthentication;
import app.commerce.shared.security.Realm;
import app.commerce.shared.security.SecurityEventRecorder;

import org.springframework.stereotype.Component;

/** Records requests refused for lack of permission as {@code ACCESS_DENIED} (FR-STA-006, AC-SEC-008). */
@Component
class AccessDeniedAuditRecorder implements SecurityEventRecorder {

    private final AuditLog audit;

    AccessDeniedAuditRecorder(AuditLog audit) {
        this.audit = audit;
    }

    @Override
    public void accessDenied(HttpServletRequest request, PrincipalAuthentication authentication) {
        AuthenticatedPrincipal principal = authentication.getPrincipal();
        AuditEntry.Builder entry = principal.realm() == Realm.STAFF
                ? AuditEntry.staff(principal.id(), "ACCESS_DENIED")
                : AuditEntry.customer(principal.id(), "ACCESS_DENIED");
        String path = request.getRequestURI();
        audit.recordIndependently(entry.outcome(AuditOutcome.DENIED)
            .resource("API_REQUEST", request.getMethod() + " " + (path.length() > 200 ? path.substring(0, 200) : path))
            .build());
    }
}
