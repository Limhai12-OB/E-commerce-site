package app.commerce.shared.web;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/** Health probes are public and reveal nothing beyond the overall status. */
class HealthEndpointIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void healthIsUpWithoutDetails() throws Exception {
        mvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.components").doesNotExist())
            .andExpect(jsonPath("$.details").doesNotExist())
            .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    void livenessAndReadinessProbesAreUp() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
        // Readiness includes the database connection.
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void otherActuatorEndpointsAreNotReachable() throws Exception {
        for (String path : new String[] {"/actuator", "/actuator/env", "/actuator/configprops", "/actuator/heapdump",
            "/actuator/beans", "/actuator/info"}) {
            mvc.perform(get(path)).andExpect(status().is(not(200)));
        }
    }

    @Test
    @WithMockUser
    void otherActuatorEndpointsStayClosedEvenWhenAuthenticated() throws Exception {
        mvc.perform(get("/actuator/env")).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/heapdump")).andExpect(status().isForbidden());
    }
}
