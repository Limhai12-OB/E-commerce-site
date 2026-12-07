package app.commerce.shared.security;

import java.util.Optional;

/**
 * Re-reads the state of a signed-in account on every request (authorization freshness, NFR-SEC-012). Implemented by the
 * identity module. An empty result means the session must end (account disabled, closed, or no longer eligible).
 */
public interface PrincipalRefresher {

    Optional<PrincipalAuthentication> refresh(AuthenticatedPrincipal principal);
}
