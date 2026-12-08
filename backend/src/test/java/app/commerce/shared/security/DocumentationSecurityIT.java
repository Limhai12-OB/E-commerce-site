package app.commerce.shared.security;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * With API documentation enabled (local development only), Swagger UI loads: its page gets a policy that allows its
 * own same-origin scripts and styles. API responses keep the strict policy, and the documentation is read-only.
 */
@TestPropertySource(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
class DocumentationSecurityIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void swaggerUiLoadsItsOwnScriptsWhileTheApiKeepsTheStrictPolicy() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk())
            .andExpect(header().string("Content-Security-Policy", SecurityConfiguration.DOCUMENTATION_POLICY))
            .andExpect(header().string("X-Frame-Options", "DENY"));
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        mvc.perform(post("/v3/api-docs")).andExpect(status().isForbidden());
        // AWS-07.1 (test 13): local development keeps open documentation, every group, and the CSRF helper.
        for (String group : new String[] {"public", "store", "admin"}) {
            mvc.perform(get("/v3/api-docs/" + group)).andExpect(status().isOk());
        }
        mvc.perform(get("/swagger-ui/swagger-initializer.js")).andExpect(status().isOk())
            .andExpect(content().string(containsString("ADM-XSRF-TOKEN")));
        mvc.perform(get("/api/v1/public/products/no-such-product"))
            .andExpect(header().string("Content-Security-Policy", SecurityConfiguration.API_POLICY));
    }
}
