package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import com.jayway.jsonpath.JsonPath;

import app.commerce.Browser;
import app.commerce.PostgresIntegrationTest;
import app.commerce.StaffLogin;
import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * AWS-07.2: private-tunnel API documentation, at the level of the security chain. In production Tomcat derives the
 * client address, port and scheme from the pinned Nginx container's forwarded headers (see
 * {@link PrivateTunnelForwardedHeadersIT} for that part with a real Tomcat); here each request states them directly.
 * A request through the private listener comes from the Docker gateway {@value #GATEWAY}, over HTTPS, on port 8443.
 */
@TestPropertySource(properties = {"app.api-docs.mode=private-tunnel",
    "app.api-docs.tunnel-client-addresses=" + PrivateTunnelDocumentationIT.GATEWAY + "/32",
    "app.api-docs.tunnel-port=8443", "app.api-docs.username=api-docs",
    "app.api-docs.origin=" + PrivateTunnelDocumentationIT.DOCS_ORIGIN})
class PrivateTunnelDocumentationIT extends PostgresIntegrationTest {

    static final String GATEWAY = "172.30.0.1";
    static final String DOCS_ORIGIN = "https://api.example.test:8443";
    /** Random per run; nothing is stored in the repository. */
    static final String PASSWORD = "docs-" + UUID.randomUUID() + UUID.randomUUID();

    static final String[] DOCUMENTATION_PATHS = {"/swagger-ui/index.html", "/swagger-ui.html", "/v3/api-docs",
        "/v3/api-docs/admin", "/v3/api-docs/swagger-config", "/v3/api-docs.yaml"};

    @DynamicPropertySource
    static void documentationPassword(DynamicPropertyRegistry registry) {
        registry.add("app.api-docs.password", () -> PASSWORD);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    TestAccounts accounts;

    private static RequestPostProcessor developer() {
        return httpBasic("api-docs", PASSWORD);
    }

    /** A request as the private listener forwards it. */
    private static RequestPostProcessor tunnel() {
        return listener(GATEWAY, 8443, true);
    }

    private static RequestPostProcessor listener(String address, int port, boolean secure) {
        return request -> {
            request.setRemoteAddr(address);
            request.setServerPort(port);
            request.setSecure(secure);
            request.setScheme(secure ? "https" : "http");
            request.setServerName("api.example.test");
            return request;
        };
    }

    @Test
    void validPrivateRequestsLoadSwaggerUiAndEveryDocument() throws Exception {
        mvc.perform(get("/swagger-ui/index.html").with(tunnel()).with(developer())).andExpect(status().isOk())
            .andExpect(header().string("Content-Security-Policy", SecurityConfiguration.DOCUMENTATION_POLICY));
        mvc.perform(get("/swagger-ui.html").with(tunnel()).with(developer())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/swagger-initializer.js").with(tunnel()).with(developer()))
            .andExpect(status().isOk()).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .content().string(containsString("ADM-XSRF-TOKEN")));
        // Relative URLs only: Swagger UI loads its configuration and documents from the private origin it came from.
        String config = mvc.perform(get("/v3/api-docs/swagger-config").with(tunnel()).with(developer()))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(config, "$.configUrl")).startsWith("/v3/api-docs");
        assertThat(JsonPath.<java.util.List<String>>read(config, "$.urls[*].url"))
            .allSatisfy(url -> assertThat(url).startsWith("/v3/api-docs/"));
        // The only absolute URL (OAuth2 redirect, unused) keeps the private origin and port, never the public one.
        assertThat(config).doesNotContain("http://");
        assertThat(JsonPath.<String>read(config, "$.oauth2RedirectUrl"))
            .startsWith(DOCS_ORIGIN + "/swagger-ui/");
        assertThat(config.replace(DOCS_ORIGIN + "/", "")).doesNotContain("https://");
        for (String group : new String[] {"public", "store", "admin"}) {
            mvc.perform(get("/v3/api-docs/" + group).with(tunnel()).with(developer())).andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("/"));
        }
        mvc.perform(get("/v3/api-docs.yaml").with(tunnel()).with(developer())).andExpect(status().isOk());
    }

    @Test
    void privateRequestsWithoutOrWithInvalidCredentialsAreRefused() throws Exception {
        for (RequestPostProcessor credentials : new RequestPostProcessor[] {request -> request,
            httpBasic("api-docs", "wrong-password-wrong-password-wrong"), httpBasic("someone", PASSWORD),
            httpBasic("api-docs", PASSWORD + "x"), httpBasic(TestAccounts.PASSWORD, TestAccounts.PASSWORD)}) {
            for (String path : DOCUMENTATION_PATHS) {
                mvc.perform(get(path).with(tunnel()).with(credentials)).andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic realm=")))
                    .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON));
            }
        }
    }

    /**
     * Requests that did not come through the private listener from a tunnel client address are refused before any
     * credentials are asked for: the public listener (443), plain HTTP, the backend's own port, other addresses
     * (including the Nginx container itself and loopback), and public developer addresses.
     */
    @Test
    void requestsOutsideThePrivateListenerAreRefusedEvenWithValidCredentials() throws Exception {
        RequestPostProcessor[] outside = {listener(GATEWAY, 443, true), listener(GATEWAY, 8443, false),
            listener(GATEWAY, 8080, false), listener("172.30.0.10", 8443, true), listener("172.30.0.2", 8443, true),
            listener("127.0.0.1", 8443, true), listener("203.0.113.10", 8443, true), listener("203.0.113.10", 443, true),
            listener("::1", 8443, true)};
        for (RequestPostProcessor client : outside) {
            for (String path : DOCUMENTATION_PATHS) {
                mvc.perform(get(path).with(client).with(developer())).andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                    .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE));
            }
        }
    }

    /** The application never reads forwarded headers itself; only Tomcat does, for the pinned proxy. */
    @Test
    void spoofedForwardingHeadersDoNotOpenTheDocumentation() throws Exception {
        mvc.perform(get("/v3/api-docs").with(listener("203.0.113.10", 443, true)).with(developer())
                .header("X-Forwarded-For", GATEWAY).header("X-Forwarded-Port", "8443")
                .header("X-Forwarded-Proto", "https").header("X-Forwarded-Host", "api.example.test")
                .header("X-Real-IP", GATEWAY).header("Forwarded", "for=" + GATEWAY + ";proto=https"))
            .andExpect(status().isForbidden());
    }

    @Test
    void documentationIsReadOnly() throws Exception {
        for (String path : new String[] {"/v3/api-docs", "/swagger-ui/index.html"}) {
            mvc.perform(post(path).with(tunnel()).with(developer())).andExpect(status().isForbidden());
        }
    }

    @Test
    void documentationCredentialsCannotAuthenticateBusinessApis() throws Exception {
        for (String path : new String[] {"/api/v1/admin/me", "/api/v1/admin/orders", "/api/v1/store/orders",
            "/api/v1/store/account"}) {
            mvc.perform(get(path).with(tunnel()).with(developer())).andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE));
        }
        var docs = mvc.perform(get("/v3/api-docs").with(tunnel()).with(developer())).andExpect(status().isOk())
            .andReturn();
        assertThat(docs.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
            .noneMatch(cookie -> cookie.contains("_session"));
        assertThat(docs.getRequest().getSession(false)).isNull();
    }

    @Test
    void publicBusinessEndpointsAndHealthAreUnchanged() throws Exception {
        for (RequestPostProcessor client : new RequestPostProcessor[] {listener("203.0.113.10", 443, true),
            tunnel()}) {
            mvc.perform(get("/api/v1/public/categories").with(client)).andExpect(status().isOk());
            mvc.perform(get("/actuator/health/readiness").with(client)).andExpect(status().isOk());
        }
        mvc.perform(get("/api/v1/admin/me").with(listener("203.0.113.10", 443, true)))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    /**
     * "Try it out" from the private origin: CSRF, the origin check and the staff second factor apply exactly as for
     * the real frontends; a foreign origin stays refused.
     */
    @Test
    void tryItOutUsesTheApplicationsOwnSessionCsrfAndSecondFactor() throws Exception {
        mvc.perform(post("/api/v1/store/auth/sessions").with(tunnel()).header("Origin", DOCS_ORIGIN)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        new Browser(mvc, "https://api.example.test:9443").post("/api/v1/store/auth/sessions", "{}")
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ORIGIN_NOT_ALLOWED"));

        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        Browser swagger = new Browser(mvc, DOCS_ORIGIN);
        String stage = JsonPath.read(swagger.post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(), "$.stage");
        assertThat(stage).isEqualTo("SECOND_FACTOR");
        // Before the second factor the staff session grants nothing.
        swagger.get("/api/v1/admin/orders").andExpect(status().isForbidden());
        swagger.post("/api/v1/admin/auth/sessions/current/second-factor",
                "{\"code\":\"" + accounts.nextCode(secret) + "\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        swagger.get("/api/v1/admin/me").andExpect(status().isOk());
        swagger.withoutCsrf().delete("/api/v1/admin/auth/sessions/current").andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        swagger.withCsrf().delete("/api/v1/admin/auth/sessions/current").andExpect(status().is2xxSuccessful());
    }
}
