package app.commerce.shared.security;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.session.web.http.CookieHttpSessionIdResolver;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.HttpSessionIdResolver;

/**
 * One session cookie per audience (docs/04-system-architecture/SECURITY_ARCHITECTURE.md Section 3): requests to the
 * administrative API use the staff cookie, everything else the storefront cookie, so a session of one audience is
 * never presented to the other's API. Cookies are HttpOnly, SameSite=Lax, host-only, and path {@code /}. With
 * {@code secure} they carry the Secure attribute and the {@code __Host-} prefix; without it (local HTTP only) the
 * prefix is dropped because browsers reject {@code __Host-} cookies that are not Secure.
 */
public final class AudienceSessionIdResolver implements HttpSessionIdResolver {

    static final String ADMIN_API = "/api/v1/admin";
    static final String STORE_COOKIE = "sf_session";
    static final String ADMIN_COOKIE = "adm_session";

    private final CookieHttpSessionIdResolver store;
    private final CookieHttpSessionIdResolver admin;

    public AudienceSessionIdResolver(boolean secure) {
        this.store = resolver(cookieName(STORE_COOKIE, secure), secure);
        this.admin = resolver(cookieName(ADMIN_COOKIE, secure), secure);
    }

    public static String cookieName(String base, boolean secure) {
        return secure ? "__Host-" + base : base;
    }

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        return select(request).resolveSessionIds(request);
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        select(request).setSessionId(request, response, sessionId);
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        select(request).expireSession(request, response);
    }

    static boolean isAdminRequest(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.equals(ADMIN_API) || path.startsWith(ADMIN_API + "/");
    }

    private CookieHttpSessionIdResolver select(HttpServletRequest request) {
        return isAdminRequest(request) ? admin : store;
    }

    private static CookieHttpSessionIdResolver resolver(String name, boolean secure) {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName(name);
        serializer.setCookiePath("/");
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(secure);
        serializer.setSameSite("Lax");
        CookieHttpSessionIdResolver resolver = new CookieHttpSessionIdResolver();
        resolver.setCookieSerializer(serializer);
        return resolver;
    }
}
