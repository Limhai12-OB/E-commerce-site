package app.commerce.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
 * AWS-07.1: restricted API documentation. Only {@code app.api-docs.mode=restricted} is set; springdoc is switched on
 * by RestrictedApiDocumentation. MockMvc requests come from 127.0.0.1 unless a test chooses another client address
 * (outside production, loopback may be listed).
 */
@TestPropertySource(properties = {"app.api-docs.mode=restricted",
    "app.api-docs.allowed-cidrs=127.0.0.1/32, 2001:db8:1234::/48", "app.api-docs.username=api-docs",
    "app.api-docs.origin=" + RestrictedDocumentationIT.DOCS_ORIGIN})
class RestrictedDocumentationIT extends PostgresIntegrationTest {

    static final String DOCS_ORIGIN = "https://api.example.test";
    /** Random per run; nothing is stored in the repository. */
    static final String PASSWORD = "docs-" + UUID.randomUUID() + UUID.randomUUID();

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

    private static RequestPostProcessor from(String address) {
        return request -> {
            request.setRemoteAddr(address);
            return request;
        };
    }

    /** Tests 5 and 8: an allowed developer loads Swagger UI, its configuration, and every group's document. */
    @Test
    void authorizedDeveloperLoadsSwaggerUiAndEveryDocument() throws Exception {
        mvc.perform(get("/swagger-ui/index.html").with(developer())).andExpect(status().isOk())
            .andExpect(header().string("Content-Security-Policy", SecurityConfiguration.DOCUMENTATION_POLICY))
            .andExpect(header().string("X-Frame-Options", "DENY"));
        mvc.perform(get("/swagger-ui.html").with(developer())).andExpect(status().is3xxRedirection());
        // The interceptor that sends the CSRF token of the API a request goes to.
        mvc.perform(get("/swagger-ui/swagger-initializer.js").with(developer())).andExpect(status().isOk())
            .andExpect(content().string(containsString("ADM-XSRF-TOKEN")))
            .andExpect(content().string(containsString("X-XSRF-TOKEN")));
        mvc.perform(get("/v3/api-docs/swagger-config").with(developer())).andExpect(status().isOk())
            .andExpect(jsonPath("$.urls[*].name", org.hamcrest.Matchers.containsInAnyOrder("public", "store",
                "admin")));
        for (String group : new String[] {"public", "store", "admin"}) {
            String json = mvc.perform(get("/v3/api-docs/" + group).with(developer())).andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("/"))
                .andReturn().getResponse().getContentAsString();
            assertThat(JsonPath.<java.util.Map<String, Object>>read(json, "$.paths")).as(group).isNotEmpty();
            assertThat(JsonPath.<java.util.Map<String, Object>>read(json, "$.components.schemas")).as(group)
                .isNotEmpty();
        }
        // Request and response schemas, including the validation problem responses.
        String admin = mvc.perform(get("/v3/api-docs/admin").with(developer())).andReturn().getResponse()
            .getContentAsString();
        assertThat(admin).contains("/api/v1/admin/auth/sessions");
        mvc.perform(get("/v3/api-docs.yaml").with(developer())).andExpect(status().isOk());
    }

    /** Test 11: internal endpoints are in no document. */
    @Test
    void internalEndpointsAreNotDocumented() throws Exception {
        mvc.perform(get("/v3/api-docs").with(developer())).andExpect(status().isOk())
            .andExpect(content().string(not(containsString("/api/v1/internal"))))
            .andExpect(content().string(containsString("/api/v1/public/")));
    }

    /** Test 6: from outside the allowlist the documentation is refused, even with valid credentials. */
    @Test
    void requestsFromOutsideTheAllowlistAreRefused() throws Exception {
        for (String path : new String[] {"/swagger-ui/index.html", "/swagger-ui.html", "/v3/api-docs",
            "/v3/api-docs/admin", "/v3/api-docs/swagger-config", "/v3/api-docs.yaml"}) {
            mvc.perform(get(path).with(developer()).with(from("198.51.100.7"))).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE));
        }
        // A client cannot choose its address with a forwarded header: only the trusted proxy's is honoured, by
        // Tomcat in production (SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES), never by the application.
        mvc.perform(get("/v3/api-docs").with(developer()).with(from("198.51.100.7"))
                .header("X-Forwarded-For", "127.0.0.1").header("X-Real-IP", "127.0.0.1")
                .header("Forwarded", "for=127.0.0.1"))
            .andExpect(status().isForbidden());
        // IPv6 networks work as well.
        mvc.perform(get("/v3/api-docs").with(developer()).with(from("2001:db8:1234:5::9")))
            .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs").with(developer()).with(from("2001:db8:1235::9")))
            .andExpect(status().isForbidden());
    }

    /** Test 7: missing or wrong documentation credentials are refused with a challenge. */
    @Test
    void missingOrInvalidCredentialsAreRefused() throws Exception {
        for (RequestPostProcessor credentials : new RequestPostProcessor[] {request -> request,
            httpBasic("api-docs", "wrong-password-wrong-password-wrong"), httpBasic("someone", PASSWORD),
            httpBasic("api-docs", PASSWORD.substring(1)), httpBasic(TestAccounts.PASSWORD, TestAccounts.PASSWORD)}) {
            mvc.perform(get("/v3/api-docs").with(credentials)).andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic realm=")))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
            mvc.perform(get("/swagger-ui/index.html").with(credentials)).andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/v3/api-docs").header(HttpHeaders.AUTHORIZATION, "Bearer abc"))
            .andExpect(status().isUnauthorized());
    }

    /** Test 9: the documentation credentials grant nothing outside the documentation, and create no session. */
    @Test
    void documentationCredentialsCannotAuthorizeBusinessApis() throws Exception {
        mvc.perform(get("/api/v1/admin/me").with(developer())).andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
            .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE));
        mvc.perform(get("/api/v1/admin/orders").with(developer())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/store/orders").with(developer())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/store/account").with(developer())).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/info").with(developer())).andExpect(status().isUnauthorized());
        var docs = mvc.perform(get("/v3/api-docs").with(developer())).andExpect(status().isOk()).andReturn();
        assertThat(docs.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
            .noneMatch(cookie -> cookie.contains("_session"));
        assertThat(docs.getRequest().getSession(false)).isNull();
    }

    /** Test 10: the documentation is read-only and CSRF and origin checks stay on for the API. */
    @Test
    void csrfAndOriginChecksStayActive() throws Exception {
        mvc.perform(post("/v3/api-docs").with(developer())).andExpect(status().isForbidden());
        // No token: refused, whatever the documentation credentials.
        mvc.perform(post("/api/v1/store/auth/sessions").with(developer()).header("Origin", DOCS_ORIGIN)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        // A foreign origin stays refused.
        Browser foreign = new Browser(mvc, "https://attacker.example");
        foreign.post("/api/v1/store/auth/sessions", "{}").andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("ORIGIN_NOT_ALLOWED"));
    }

    /**
     * Section 5: from the Swagger UI origin, a developer signs in with the application's own session and CSRF
     * mechanisms (staff: password, then the second factor) and calls protected endpoints.
     */
    @Test
    void swaggerOriginUsesTheApplicationsOwnSessionAndCsrf() throws Exception {
        TestAccounts.Staff staff = accounts.staff("ORDER_MANAGER");
        byte[] secret = accounts.enrollSecondFactor(staff.id());
        Browser swagger = new Browser(mvc, DOCS_ORIGIN);
        String stage = JsonPath.read(swagger.post("/api/v1/admin/auth/sessions",
                StaffLogin.credentials(staff.email(), TestAccounts.PASSWORD)).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(), "$.stage");
        assertThat(stage).isEqualTo("SECOND_FACTOR");
        swagger.post("/api/v1/admin/auth/sessions/current/second-factor",
                "{\"code\":\"" + accounts.nextCode(secret) + "\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("FULL"));
        swagger.get("/api/v1/admin/me").andExpect(status().isOk());
        // Without the token, a state-changing request is still refused.
        swagger.withoutCsrf().delete("/api/v1/admin/auth/sessions/current").andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        swagger.withCsrf().delete("/api/v1/admin/auth/sessions/current").andExpect(status().is2xxSuccessful());
    }
}
