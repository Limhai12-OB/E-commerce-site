package app.commerce.shared.web;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import app.commerce.shared.ProblemException;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only endpoints that trigger each kind of failure, so the problem response mapping can be verified before any
 * business endpoint exists. They exist only on the test classpath and are reachable only through a test-only filter
 * chain; the application's own chain keeps refusing everything else.
 */
@TestConfiguration(proxyBeanMethods = false)
public class ProblemTestFixtures {

    public static final String BASE = "/test-fixture";
    public static final String ADMIN_BASE = "/api/v1/admin/test-fixture";

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    SecurityFilterChain testFixtureSecurity(HttpSecurity http) throws Exception {
        http.securityMatcher(BASE + "/**", ADMIN_BASE + "/**")
            .authorizeHttpRequests(requests -> requests.anyRequest().permitAll());
        return http.build();
    }

    public record CreateRequest(@NotBlank String name, @Min(1) int quantity) {
    }

    /** Picked up by component scanning of the test classpath. */
    @RestController
    static class FixtureController {

        @PostMapping(BASE + "/validated")
        Map<String, Object> validated(@Valid @RequestBody CreateRequest request) {
            return Map.of("name", request.name());
        }

        @GetMapping(BASE + "/unexpected")
        Map<String, Object> unexpected() {
            throw new IllegalStateException("connection to db-internal.example failed for user secret-user");
        }

        @GetMapping(BASE + "/conflict")
        Map<String, Object> conflict() {
            throw new ProblemException(HttpStatus.CONFLICT, "INVALID_STATE", "The order was already dispatched.",
                    Map.of("currentState", "OUT_FOR_DELIVERY"));
        }

        @GetMapping({BASE + "/session", ADMIN_BASE + "/session"})
        Map<String, Object> session(HttpServletRequest request) {
            request.getSession(true).setAttribute("fixture", "value");
            return Map.of("created", true);
        }
    }
}
