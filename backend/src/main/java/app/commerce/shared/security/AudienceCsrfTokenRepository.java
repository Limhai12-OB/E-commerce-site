package app.commerce.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;

/**
 * CSRF tokens per audience (NFR-SEC-020): the storefront API uses the {@code XSRF-TOKEN} cookie and the administrative
 * API the {@code ADM-XSRF-TOKEN} cookie, so that signing in or out in one application never replaces the other's
 * token, even when both run on one host during development. In production the two applications are on different
 * hosts and the host-only cookies are separated by the browser as well. The token is returned in the
 * {@code X-XSRF-TOKEN} header.
 */
public final class AudienceCsrfTokenRepository implements CsrfTokenRepository {

    public static final String STORE_COOKIE = "XSRF-TOKEN";
    public static final String ADMIN_COOKIE = "ADM-XSRF-TOKEN";
    public static final String HEADER = "X-XSRF-TOKEN";

    private final CookieCsrfTokenRepository store;
    private final CookieCsrfTokenRepository admin;

    public AudienceCsrfTokenRepository(boolean secure) {
        this.store = repository(STORE_COOKIE, secure);
        this.admin = repository(ADMIN_COOKIE, secure);
    }

    @Override
    public CsrfToken generateToken(HttpServletRequest request) {
        return select(request).generateToken(request);
    }

    @Override
    public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        select(request).saveToken(token, request, response);
    }

    @Override
    public CsrfToken loadToken(HttpServletRequest request) {
        return select(request).loadToken(request);
    }

    /** Replaces the token after sign-in and sign-out, so that a token observed before cannot be reused. */
    public void rotate(HttpServletRequest request, HttpServletResponse response) {
        CookieCsrfTokenRepository repository = select(request);
        CsrfToken token = repository.generateToken(request);
        repository.saveToken(token, request, response);
        request.setAttribute(CsrfToken.class.getName(), token);
        request.setAttribute(token.getParameterName(), token);
    }

    private CookieCsrfTokenRepository select(HttpServletRequest request) {
        return AudienceSessionIdResolver.isAdminRequest(request) ? admin : store;
    }

    private static CookieCsrfTokenRepository repository(String cookieName, boolean secure) {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieName(cookieName);
        repository.setHeaderName(HEADER);
        repository.setCookieCustomizer(cookie -> cookie.path("/").sameSite("Lax").secure(secure));
        return repository;
    }
}
