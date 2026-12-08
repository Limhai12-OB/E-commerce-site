package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import jakarta.servlet.http.Cookie;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;
import app.commerce.TestClock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Session and request protections (NFR-SEC-005, NFR-SEC-006, NFR-SEC-012, TGT-15, TGT-16): cookies, fixation, idle
 * and absolute expiry, CSRF, origin checks, and cache headers.
 */
class SessionSecurityIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestClock clock;

    Browser customerSession() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        return browser;
    }

    @Test
    void sessionCookiesAreHostOnlySecureHttpOnlyAndLax() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        MockHttpServletResponse response = browser.post("/api/v1/store/auth/sessions",
                StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD)).andReturn().getResponse();
        String setCookie = response.getHeaders("Set-Cookie").stream().filter(c -> c.startsWith("__Host-sf_session="))
            .findFirst().orElseThrow();
        assertThat(setCookie).contains("Path=/").contains("Secure").contains("HttpOnly").containsIgnoringCase(
            "SameSite=Lax").doesNotContain("Domain=");
        assertThat(response.getHeaders("Set-Cookie").stream().filter(c -> c.startsWith("XSRF-TOKEN=")).findFirst())
            .hasValueSatisfying(c -> assertThat(c).doesNotContain("HttpOnly"));
    }

    @Test
    void signInIssuesANewSessionIdentifier() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        browser.get("/api/v1/store/session").andExpect(status().isOk());
        browser.setCookie(Browser.STORE_SESSION, "attacker-chosen-session-id");
        browser.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        assertThat(browser.cookie(Browser.STORE_SESSION)).isNotEqualTo("attacker-chosen-session-id");
        assertThat(jdbc.sql("select count(*) from spring_session where session_id = 'attacker-chosen-session-id'")
            .query(Integer.class).single()).isZero();
    }

    @Test
    void sessionIdentifiersAreNotStoredInTheClear() throws Exception {
        Browser browser = customerSession();
        String raw = browser.cookie(Browser.STORE_SESSION);
        assertThat(jdbc.sql("select count(*) from spring_session where session_id = :raw").param("raw", raw)
            .query(Integer.class).single()).isZero();
    }

    @Test
    void anIdleSessionExpires() throws Exception {
        TestAccounts.Customer customer = accounts.customer();
        Browser browser = Browser.storefront(mvc);
        browser.post("/api/v1/store/auth/sessions", StaffLogin.credentials(customer.email(), TestAccounts.PASSWORD))
            .andExpect(status().isNoContent());
        browser.get("/api/v1/store/account").andExpect(status().isOk());
        // Spring Session measures inactivity against the wall clock: move the last access back 61 minutes instead.
        assertThat(jdbc.sql("update spring_session set last_access_time = last_access_time - 3660000"
                + " where principal_name = :name").param("name", "customer:" + customer.id()).update()).isEqualTo(1);
        browser.get("/api/v1/store/account").andExpect(status().isUnauthorized());
    }

    @Test
    void aSessionEndsAtItsAbsoluteLifetimeEvenWhenActive() throws Exception {
        Browser browser = customerSession();
        clock.advance(Duration.ofHours(24).plusMinutes(1));
        browser.get("/api/v1/store/account").andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("SESSION_EXPIRED"));
    }

    @Test
    void staffSessionsEndAfterTheirShorterAbsoluteLifetime() throws Exception {
        Browser browser = StaffLogin.full(mvc, accounts, accounts.staffWithoutSensitivePermissions(), null);
        clock.advance(Duration.ofHours(8).plusMinutes(1));
        browser.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
    }

    @Test
    void staffSessionsEndAfterTheirShorterIdlePeriod() throws Exception {
        // AC-SEC-007, TGT-16 (proposed): 15 minutes idle for staff, against 60 minutes for customers.
        TestAccounts.Staff staff = accounts.staffWithoutSensitivePermissions();
        Browser browser = StaffLogin.full(mvc, accounts, staff, null);
        // Spring Session measures inactivity against the wall clock: move the last access back instead of waiting.
        jdbc.sql("update spring_session set last_access_time = last_access_time - 840000 where principal_name = :name")
            .param("name", "staff:" + staff.id()).update();
        browser.get("/api/v1/admin/me").andExpect(status().isOk());
        assertThat(jdbc.sql("update spring_session set last_access_time = last_access_time - 960000"
                + " where principal_name = :name").param("name", "staff:" + staff.id()).update()).isEqualTo(1);
        browser.get("/api/v1/admin/me").andExpect(status().isUnauthorized());
    }

    @Test
    void stateChangingRequestsNeedAMatchingCsrfToken() throws Exception {
        Browser browser = customerSession();
        String etag = browser.get("/api/v1/store/account").andReturn().getResponse().getHeader("ETag");
        browser.withoutCsrf().patch("/api/v1/store/account", etag, "{\"fullName\":\"Changed\"}")
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        browser.perform(MockMvcRequestBuilders.patch("/api/v1/store/account").contentType("application/merge-patch+json")
                .content("{\"fullName\":\"Changed\"}").header("If-Match", etag).header("X-XSRF-TOKEN", "not-the-token"))
            .andExpect(status().isForbidden());
        browser.withCsrf().patch("/api/v1/store/account", etag, "{\"fullName\":\"Changed Name\"}").andExpect(status().isOk());
    }

    @Test
    void theStorefrontCsrfTokenDoesNotWorkForTheDashboard() throws Exception {
        Browser browser = Browser.dashboard(mvc);
        browser.get("/api/v1/store/session");
        String storeToken = browser.cookie("XSRF-TOKEN");
        browser.perform(MockMvcRequestBuilders.post("/api/v1/admin/auth/sessions").contentType("application/json")
                .content(StaffLogin.credentials("a@example.test", "whatever passphrase"))
                .cookie(new Cookie("XSRF-TOKEN", storeToken)).header("X-XSRF-TOKEN", storeToken))
            .andExpect(status().isForbidden());
    }

    @Test
    void requestsFromForeignOriginsAreRefused() throws Exception {
        Browser browser = customerSession();
        browser.origin("https://evil.example").patch("/api/v1/store/account", "\"v0\"", "{\"fullName\":\"x\"}")
            .andExpect(status().isForbidden());
        Browser staff = Browser.dashboard(mvc).origin("https://admin.example.test.evil.example");
        staff.post("/api/v1/admin/auth/sessions", StaffLogin.credentials("a@example.test", "whatever passphrase"))
            .andExpect(status().isForbidden());
        // No CORS headers are ever granted.
        browser.origin("https://evil.example").get("/api/v1/store/session")
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void authenticatedResponsesAreNotCached() throws Exception {
        Browser browser = customerSession();
        browser.get("/api/v1/store/account").andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"));
    }

    @Test
    void signOutEndsTheSessionOnTheServer() throws Exception {
        Browser browser = customerSession();
        String cookie = browser.cookie(Browser.STORE_SESSION);
        browser.delete("/api/v1/store/auth/sessions/current").andExpect(status().isNoContent());
        Browser replay = Browser.storefront(mvc);
        replay.setCookie(Browser.STORE_SESSION, cookie);
        replay.get("/api/v1/store/account").andExpect(status().isUnauthorized());
    }

    @Test
    void oversizedBodiesAreRefused() throws Exception {
        Browser browser = Browser.storefront(mvc);
        String huge = "{\"email\":\"" + "a".repeat(1_100_000) + "\"}";
        browser.post("/api/v1/store/auth/recovery-requests", huge).andExpect(status().isPayloadTooLarge());
    }
}
