package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class AudienceSessionIdResolverTest {

    @Test
    void productionCookiesAreHostPrefixedSecureHttpOnlyAndLax() {
        AudienceSessionIdResolver resolver = new AudienceSessionIdResolver(true);

        String store = setCookie(resolver, "/api/v1/store/cart");
        assertThat(store).startsWith("__Host-sf_session=").contains("; Path=/").contains("; Secure")
            .contains("; HttpOnly").contains("; SameSite=Lax").doesNotContain("Domain");

        String admin = setCookie(resolver, "/api/v1/admin/orders");
        assertThat(admin).startsWith("__Host-adm_session=").contains("; Secure").contains("; HttpOnly");
    }

    @Test
    void audienceIsChosenByApiPath() {
        assertThat(AudienceSessionIdResolver.isAdminRequest(request("/api/v1/admin"))).isTrue();
        assertThat(AudienceSessionIdResolver.isAdminRequest(request("/api/v1/admin/approvals/1"))).isTrue();
        assertThat(AudienceSessionIdResolver.isAdminRequest(request("/api/v1/administrator"))).isFalse();
        assertThat(AudienceSessionIdResolver.isAdminRequest(request("/api/v1/store/orders"))).isFalse();
        assertThat(AudienceSessionIdResolver.isAdminRequest(request("/api/v1/public/products"))).isFalse();
    }

    @Test
    void sessionCookieOfOneAudienceIsIgnoredByTheOther() {
        AudienceSessionIdResolver resolver = new AudienceSessionIdResolver(true);
        MockHttpServletRequest adminRequest = request("/api/v1/admin/orders");
        adminRequest.setCookies(new jakarta.servlet.http.Cookie("__Host-sf_session",
            java.util.Base64.getEncoder().encodeToString("store-session-id".getBytes())));
        assertThat(resolver.resolveSessionIds(adminRequest)).isEmpty();
    }

    @Test
    void localHttpCookiesDropPrefixAndSecure() {
        AudienceSessionIdResolver resolver = new AudienceSessionIdResolver(false);
        String store = setCookie(resolver, "/api/v1/store/cart");
        assertThat(store).startsWith("sf_session=").doesNotContain("Secure").contains("HttpOnly");
    }

    private static String setCookie(AudienceSessionIdResolver resolver, String path) {
        MockHttpServletResponse response = new MockHttpServletResponse();
        resolver.setSessionId(request(path), response, "session-id");
        return response.getHeader("Set-Cookie");
    }

    private static MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setSecure(true);
        return request;
    }
}
