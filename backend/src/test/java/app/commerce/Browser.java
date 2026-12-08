package app.commerce;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import jakarta.servlet.http.Cookie;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * A browser for integration tests: keeps cookies between requests exactly as a browser would (by name, removed when
 * expired), sends the CSRF token from the audience's cookie in {@code X-XSRF-TOKEN}, sends an {@code Origin} header,
 * and uses its own client address so abuse counters of one test do not affect another.
 */
public final class Browser {

    public static final String STORE_SESSION = "__Host-sf_session";
    public static final String ADMIN_SESSION = "__Host-adm_session";
    public static final String STORE_CSRF = "XSRF-TOKEN";
    public static final String ADMIN_CSRF = "ADM-XSRF-TOKEN";

    private final MockMvc mvc;
    private final Map<String, String> cookies = new LinkedHashMap<>();
    private final String address;
    private String origin;
    private boolean sendCsrf = true;

    public Browser(MockMvc mvc, String origin) {
        this.mvc = mvc;
        this.origin = origin;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        this.address = "10." + random.nextInt(256) + "." + random.nextInt(256) + "." + (1 + random.nextInt(254));
    }

    public static Browser storefront(MockMvc mvc) {
        return new Browser(mvc, PostgresIntegrationTest.STOREFRONT_ORIGIN);
    }

    public static Browser dashboard(MockMvc mvc) {
        return new Browser(mvc, PostgresIntegrationTest.ADMIN_ORIGIN);
    }

    public Browser origin(String value) {
        this.origin = value;
        return this;
    }

    public Browser withoutCsrf() {
        this.sendCsrf = false;
        return this;
    }

    public Browser withCsrf() {
        this.sendCsrf = true;
        return this;
    }

    public String address() {
        return address;
    }

    public String cookie(String name) {
        return cookies.get(name);
    }

    public void setCookie(String name, String value) {
        cookies.put(name, value);
    }

    public Map<String, String> cookies() {
        return Map.copyOf(cookies);
    }

    public ResultActions get(String path) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(path));
    }

    public ResultActions post(String path, String json) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(path)
            .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    public ResultActions post(String path) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(path));
    }

    public ResultActions put(String path, String ifMatch, String json) throws Exception {
        MockHttpServletRequestBuilder builder = org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .put(path).contentType(MediaType.APPLICATION_JSON).content(json);
        if (ifMatch != null) {
            builder.header(HttpHeaders.IF_MATCH, ifMatch);
        }
        return perform(builder);
    }

    public ResultActions patch(String path, String ifMatch, String json) throws Exception {
        MockHttpServletRequestBuilder builder = org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .patch(path).contentType("application/merge-patch+json").content(json);
        if (ifMatch != null) {
            builder.header(HttpHeaders.IF_MATCH, ifMatch);
        }
        return perform(builder);
    }

    public ResultActions postWithIfMatch(String path, String ifMatch, String json) throws Exception {
        MockHttpServletRequestBuilder builder = org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .post(path).contentType(MediaType.APPLICATION_JSON).content(json == null ? "{}" : json);
        if (ifMatch != null) {
            builder.header(HttpHeaders.IF_MATCH, ifMatch);
        }
        return perform(builder);
    }

    public ResultActions delete(String path) throws Exception {
        return perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(path));
    }

    /** Sends a request as this browser and stores the cookies of the response. */
    public ResultActions perform(AbstractMockHttpServletRequestBuilder<?> builder) throws Exception {
        var probe = builder.buildRequest(new org.springframework.mock.web.MockServletContext());
        String method = probe.getMethod();
        String path = probe.getRequestURI();
        boolean admin = path.startsWith("/api/v1/admin");
        boolean unsafe = !Set.of("GET", "HEAD", "OPTIONS").contains(method.toUpperCase(Locale.ROOT));
        String csrfCookie = admin ? ADMIN_CSRF : STORE_CSRF;
        if (unsafe && sendCsrf && !cookies.containsKey(csrfCookie)) {
            perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                    admin ? "/api/v1/admin/auth/session" : "/api/v1/store/session"));
        }
        builder.with(request -> {
            request.setRemoteAddr(address);
            request.setSecure(true);
            return request;
        });
        if (!cookies.isEmpty()) {
            builder.cookie(cookies.entrySet().stream().map(e -> new Cookie(e.getKey(), e.getValue()))
                .toArray(Cookie[]::new));
        }
        if (origin != null && unsafe) {
            builder.header("Origin", origin);
        }
        if (unsafe && sendCsrf && cookies.containsKey(csrfCookie)) {
            builder.header("X-XSRF-TOKEN", cookies.get(csrfCookie));
        }
        ResultActions actions = mvc.perform(builder);
        MvcResult result = actions.andReturn();
        remember(result.getResponse());
        return actions;
    }

    private void remember(MockHttpServletResponse response) {
        for (String header : response.getHeaders(HttpHeaders.SET_COOKIE)) {
            String[] parts = header.split(";");
            String[] pair = parts[0].split("=", 2);
            String name = pair[0].trim();
            String value = pair.length > 1 ? pair[1].trim() : "";
            boolean expired = value.isEmpty();
            for (String attribute : parts) {
                String a = attribute.trim().toLowerCase(Locale.ROOT);
                if (a.equals("max-age=0") || a.startsWith("expires=thu, 01 jan 1970")) {
                    expired = true;
                }
            }
            if (expired) {
                cookies.remove(name);
            } else {
                cookies.put(name, value);
            }
        }
    }
}
