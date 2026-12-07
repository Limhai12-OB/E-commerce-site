package app.commerce.shared.security;

import app.commerce.shared.config.AppProperties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.session.web.http.HttpSessionIdResolver;

/**
 * Deny-by-default security foundation (NFR-SEC-013, docs/04-system-architecture/SECURITY_ARCHITECTURE.md).
 *
 * <ul>
 * <li>Only the health probes are public, plus API documentation where a development profile enables it. Every other
 * request is refused. Milestone 1 adds the customer and staff authentication and the per-endpoint permission rules;
 * an endpoint without an explicit rule stays refused.</li>
 * <li>No HTTP Basic, form login, default user, or generated password.</li>
 * <li>CSRF protection stays on: the token is issued in the {@code XSRF-TOKEN} cookie and must be returned in the
 * {@code X-XSRF-TOKEN} header on state-changing requests.</li>
 * <li>No CORS: the browser reaches the API on the same origin as the frontend.</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class SecurityConfiguration {

    static final String[] HEALTH_ENDPOINTS = {"/actuator/health", "/actuator/health/liveness",
        "/actuator/health/readiness"};
    static final String[] DOCUMENTATION_ENDPOINTS = {"/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html",
        "/swagger-ui/**"};

    @Bean
    SecurityFilterChain applicationSecurity(HttpSecurity http, ProblemSecurityHandlers problemHandlers,
            AppProperties properties,
            @Value("${springdoc.api-docs.enabled:false}") boolean documentationEnabled) throws Exception {
        boolean secureCookies = properties.security().cookieSecure();

        CookieCsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokens.setCookieCustomizer(cookie -> cookie.path("/").sameSite("Lax").secure(secureCookies));

        http
            .authorizeHttpRequests(requests -> {
                requests.requestMatchers(HttpMethod.GET, HEALTH_ENDPOINTS).permitAll();
                if (documentationEnabled) {
                    requests.requestMatchers(HttpMethod.GET, DOCUMENTATION_ENDPOINTS).permitAll();
                }
                // Error rendering for requests that were already authorized or refused.
                requests.requestMatchers("/error").permitAll();
                requests.anyRequest().denyAll();
            })
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokens)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
            .cors(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .anonymous(anonymous -> { })
            .requestCache(cache -> cache.requestCache(new NullRequestCache()))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(problemHandlers)
                .accessDeniedHandler(problemHandlers))
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER))
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(
                    new OrRequestMatcher(
                        PathPatternRequestMatcher.pathPattern("/api/**"),
                        PathPatternRequestMatcher.pathPattern("/actuator/**")),
                    new ContentSecurityPolicyHeaderWriter("default-src 'none'; frame-ancestors 'none'"))));
        return http.build();
    }

    @Bean
    HttpSessionIdResolver httpSessionIdResolver(AppProperties properties) {
        return new AudienceSessionIdResolver(properties.security().cookieSecure());
    }
}
