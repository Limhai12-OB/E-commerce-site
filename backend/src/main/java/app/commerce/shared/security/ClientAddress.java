package app.commerce.shared.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * The client address used for per-source abuse limits (NFR-SEC-005, NFR-SEC-023). It is the connection's remote
 * address. Forwarded headers are honoured only where the server is configured to trust its proxy (production, through
 * {@code server.forward-headers-strategy=native} and the load balancer's private addresses); a client-supplied
 * {@code X-Forwarded-For} is otherwise ignored. The address itself is never stored: callers keep only a keyed hash.
 */
public final class ClientAddress {

    private ClientAddress() {
    }

    public static String of(HttpServletRequest request) {
        String address = request.getRemoteAddr();
        return address == null || address.isBlank() ? "unknown" : address;
    }
}
