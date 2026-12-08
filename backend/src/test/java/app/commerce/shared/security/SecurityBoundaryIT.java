package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import jakarta.servlet.http.Cookie;

import app.commerce.PostgresIntegrationTest;
import app.commerce.shared.web.ProblemTestFixtures;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.session.web.http.HttpSessionIdResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Deny-by-default security foundation (docs/04-system-architecture/SECURITY_ARCHITECTURE.md). */
class SecurityBoundaryIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void anonymousApiRequestIsUnauthenticatedProblemWithoutBrowserChallenge() throws Exception {
        MvcResult result = mvc.perform(get("/api/v1/store/orders"))
            .andExpect(status().isUnauthorized())
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
            .andExpect(header().doesNotExist("WWW-Authenticate"))
            .andReturn();
        assertThat(result.getResponse().getContentAsString())
            .contains(result.getResponse().getHeader("X-Request-Id"));
    }

    @Test
    @WithMockUser
    void authenticatedRequestToEndpointWithoutRuleIsRefused() throws Exception {
        mvc.perform(get("/api/v1/admin/orders"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void stateChangingRequestWithoutCsrfTokenIsRefused() throws Exception {
        // A specific code, so the frontends can fetch a fresh token and retry once (API_SPECIFICATION.md Section 4).
        mvc.perform(post("/api/v1/store/orders").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    @Test
    void csrfTokenIsIssuedAsReadableCookieAndAcceptedFromHeader() throws Exception {
        MvcResult first = mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andReturn();
        Cookie token = first.getResponse().getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();
        assertThat(token.isHttpOnly()).as("the frontend must be able to read the token").isFalse();
        assertThat(token.getSecure()).isTrue();
        assertThat(token.getPath()).isEqualTo("/");
        assertThat(token.getAttribute("SameSite")).isEqualTo("Lax");

        // With a valid token the request passes CSRF protection and reaches authorization (still refused: no rule).
        // Task 16A made POST /api/v1/store/orders a real endpoint, so a store path that still has no rule is used.
        mvc.perform(post("/api/v1/store/reviews").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());

        // A wrong token is refused.
        mvc.perform(post("/api/v1/store/reviews").cookie(token).header("X-XSRF-TOKEN", "wrong")
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void crossOriginPreflightIsNotAllowed() throws Exception {
        mvc.perform(options("/api/v1/store/orders")
                .header("Origin", "https://attacker.example")
                .header("Access-Control-Request-Method", "POST"))
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
            .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
    }

    @Test
    void apiDocumentationIsNotPublishedOutsideDevelopment() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isUnauthorized());
    }

    @Test
    void securityHeadersAreSet() throws Exception {
        mvc.perform(get("/api/v1/public/products/no-such-product"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"))
            .andExpect(header().string("Cache-Control", containsString("no-store")))
            .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"));
    }

    /** The catalog listing is cacheable briefly (EP-PRD-01), but only by the visitor's own browser. */
    @Test
    void publicCatalogIsCachedOnlyPrivately() throws Exception {
        mvc.perform(get("/api/v1/public/products"))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", containsString("private")))
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.not(containsString("public"))))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"));
    }

    @Test
    void noDefaultUserOrGeneratedPasswordExists() {
        assertThat(context.getBeanNamesForType(UserDetailsService.class)).isEmpty();
    }

    @Test
    void sessionsUseOneSecureCookiePerAudienceAndAreStoredInPostgres() throws Exception {
        assertThat(context.getBean(HttpSessionIdResolver.class)).isInstanceOf(AudienceSessionIdResolver.class);
        int before = jdbc.queryForObject("select count(*) from spring_session", Integer.class);

        String store = setCookie(mvc.perform(get(ProblemTestFixtures.BASE + "/session"))
            .andExpect(status().isOk()).andReturn(), "__Host-sf_session");
        assertThat(store).contains("Path=/").contains("Secure").contains("HttpOnly").contains("SameSite=Lax")
            .doesNotContain("Domain=");

        String admin = setCookie(mvc.perform(get(ProblemTestFixtures.ADMIN_BASE + "/session"))
            .andExpect(status().isOk()).andReturn(), "__Host-adm_session");
        assertThat(admin).contains("Secure").contains("HttpOnly").contains("SameSite=Lax");

        int after = jdbc.queryForObject("select count(*) from spring_session", Integer.class);
        assertThat(after).isEqualTo(before + 2);
    }

    private static String setCookie(MvcResult result, String name) {
        return Arrays.stream(result.getResponse().getHeaders("Set-Cookie").toArray(String[]::new))
            .filter(value -> value.startsWith(name + "="))
            .findFirst()
            .orElseThrow(() -> new AssertionError("No Set-Cookie for " + name + " in "
                + result.getResponse().getHeaders("Set-Cookie")));
    }
}
