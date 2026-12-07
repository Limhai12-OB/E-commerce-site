package app.commerce.shared.security;

import java.io.IOException;
import java.time.Clock;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Validates the principal loaded from the session before any authorization decision (SECURITY_ARCHITECTURE.md
 * Section 3):
 *
 * <ul>
 * <li>a principal of the other realm is ignored, so a customer session is never accepted by the staff API or the
 * reverse (the request continues as anonymous and is refused with 401 where authentication is required);</li>
 * <li>a session past its absolute lifetime is ended (401 {@code SESSION_EXPIRED});</li>
 * <li>the account's state and permissions are re-read from the database ({@link PrincipalRefresher}); a disabled or
 * closed account ends the session, and changed roles apply from this request.</li>
 * </ul>
 *
 * The refreshed authentication is used for this request only and is not written back to the session.
 */
public final class SessionPrincipalFilter extends OncePerRequestFilter {

    /** Request attribute telling the entry point that the session ended here, for the {@code SESSION_EXPIRED} code. */
    public static final String SESSION_ENDED = SessionPrincipalFilter.class.getName() + ".ended";

    private final Realm realm;
    private final PrincipalRefresher refresher;
    private final Clock clock;

    public SessionPrincipalFilter(Realm realm, PrincipalRefresher refresher, Clock clock) {
        this.realm = realm;
        this.refresher = refresher;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof PrincipalAuthentication current) {
            AuthenticatedPrincipal principal = current.getPrincipal();
            if (principal.realm() != realm) {
                SecurityContextHolder.clearContext();
            } else if (!clock.instant().isBefore(principal.absoluteExpiresAt())) {
                end(request);
            } else {
                Optional<PrincipalAuthentication> refreshed = refresher.refresh(principal);
                if (refreshed.isPresent()) {
                    SecurityContext context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(refreshed.get());
                    SecurityContextHolder.setContext(context);
                } else {
                    end(request);
                }
            }
        }
        chain.doFilter(request, response);
    }

    private static void end(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        request.setAttribute(SESSION_ENDED, Boolean.TRUE);
    }
}
