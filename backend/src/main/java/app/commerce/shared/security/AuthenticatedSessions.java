package app.commerce.shared.security;

import java.time.Duration;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;

/**
 * Starts, upgrades, and ends server-side sessions (NFR-SEC-009, NFR-SEC-012). Every change of authentication state
 * issues a new session identifier (session fixation protection) and a new CSRF token. The session is stored by Spring
 * Session JDBC; the browser receives only the opaque identifier in an HttpOnly cookie.
 */
@Component
public class AuthenticatedSessions {

    private final SecurityContextRepository contexts;
    private final AudienceCsrfTokenRepository csrfTokens;

    AuthenticatedSessions(SecurityContextRepository contexts, AudienceCsrfTokenRepository csrfTokens) {
        this.contexts = contexts;
        this.csrfTokens = csrfTokens;
    }

    /** Ends any session of this audience and starts a new one for the principal. */
    public void start(HttpServletRequest request, HttpServletResponse response, AuthenticatedPrincipal principal,
            Set<Permission> permissions, Duration idleTimeout) {
        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(Math.toIntExact(idleTimeout.toSeconds()));
        save(request, response, principal, permissions);
    }

    /** Moves the current session to a new stage (for example after the second factor) under a new identifier. */
    public void upgrade(HttpServletRequest request, HttpServletResponse response, AuthenticatedPrincipal principal,
            Set<Permission> permissions, Duration idleTimeout) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            start(request, response, principal, permissions, idleTimeout);
            return;
        }
        request.changeSessionId();
        session.setMaxInactiveInterval(Math.toIntExact(idleTimeout.toSeconds()));
        save(request, response, principal, permissions);
    }

    /** Deletes the server-side session of this audience and clears its cookie; the other audience is not touched. */
    public void end(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        csrfTokens.rotate(request, response);
    }

    private void save(HttpServletRequest request, HttpServletResponse response, AuthenticatedPrincipal principal,
            Set<Permission> permissions) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(PrincipalAuthentication.of(principal, permissions));
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        csrfTokens.rotate(request, response);
    }
}
