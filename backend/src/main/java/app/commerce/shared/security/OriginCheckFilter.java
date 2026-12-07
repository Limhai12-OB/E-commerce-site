package app.commerce.shared.security;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Second CSRF defence next to the token (SECURITY_ARCHITECTURE.md Section 9): a state-changing request whose
 * {@code Origin} is not one of the platform's own origins, or that a browser marks as cross-site, is refused with 403
 * {@code ORIGIN_NOT_ALLOWED}. Requests without both headers (non-browser clients) rely on the CSRF token alone. There
 * is no CORS configuration, so browsers also refuse to let other sites read responses.
 */
public final class OriginCheckFilter extends OncePerRequestFilter {

    static final String REASON = "ORIGIN_NOT_ALLOWED";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    private final Set<String> allowedOrigins;
    private final AccessDeniedHandler deniedHandler;

    public OriginCheckFilter(List<URI> allowedOrigins, AccessDeniedHandler deniedHandler) {
        this.allowedOrigins = allowedOrigins.stream().map(OriginCheckFilter::normalize).collect(Collectors.toSet());
        this.deniedHandler = deniedHandler;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!SAFE_METHODS.contains(request.getMethod()) && !allowed(request)) {
            deniedHandler.handle(request, response, new AccessDeniedException(REASON));
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean allowed(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null) {
            return allowedOrigins.contains(normalize(origin));
        }
        String fetchSite = request.getHeader("Sec-Fetch-Site");
        return fetchSite == null || !"cross-site".equalsIgnoreCase(fetchSite);
    }

    static String normalize(Object origin) {
        String text = origin.toString().trim().toLowerCase(Locale.ROOT);
        return text.endsWith("/") ? text.substring(0, text.length() - 1) : text;
    }
}
