package app.commerce.shared.security;

import java.net.URI;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import app.commerce.shared.config.ApiDocsAccess;
import app.commerce.shared.config.AppProperties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.session.web.http.HttpSessionIdResolver;

/**
 * Deny-by-default security (NFR-SEC-013, docs/04-system-architecture/SECURITY_ARCHITECTURE.md Section 3): one filter
 * chain per audience, each with its own session cookie, CSRF cookie, and realm check.
 *
 * <ul>
 * <li>{@code /api/v1/admin/**}: staff. Only sign-in, the session summary, and credential setup are public. A session
 * waiting for the second factor reaches only the second-factor endpoint; a session that must first enrol reaches only
 * enrollment, its profile, and sign-out. Everything else requires a full staff session, and each operation checks its
 * permission on the service method.</li>
 * <li>{@code /api/v1/store/**} and {@code /api/v1/public/**}: customers and visitors.</li>
 * <li>Everything else: health probes, API documentation where enabled (openly in local development, or behind a
 * network allowlist and dedicated credentials in the restricted mode of AWS-07.1, or through the private listener and
 * dedicated credentials in the private-tunnel mode of AWS-07.2), and the error page; the rest is refused.</li>
 * </ul>
 *
 * No HTTP Basic (except the protected documentation chain's own documentation user), form login, default user, or
 * CORS. CSRF protection stays on everywhere: the token comes in a cookie
 * and returns in the {@code X-XSRF-TOKEN} header; state-changing requests from foreign origins are refused as well.
 */
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@EnableMethodSecurity
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
class SecurityConfiguration {

    static final String[] HEALTH_ENDPOINTS = {"/actuator/health", "/actuator/health/liveness",
        "/actuator/health/readiness"};
    /** Every springdoc path: the documents (all groups, the YAML form, the Swagger UI configuration) and the UI. */
    static final String[] DOCUMENTATION_ENDPOINTS = {"/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml",
        "/swagger-ui.html", "/swagger-ui/**"};

    static final String ADMIN = "/api/v1/admin";
    static final String STORE = "/api/v1/store";

    private static final String FULL_STAFF = AuthStage.FULL.authority();

    @Bean
    @Order(1)
    SecurityFilterChain adminSecurity(HttpSecurity http, Common common, PrincipalRefresher refresher, Clock clock)
            throws Exception {
        http.securityMatcher(ADMIN + "/**")
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.POST, ADMIN + "/auth/sessions").permitAll()
                .requestMatchers(HttpMethod.GET, ADMIN + "/auth/session").permitAll()
                .requestMatchers(HttpMethod.POST, ADMIN + "/auth/credential-setups").permitAll()
                .requestMatchers(HttpMethod.POST, ADMIN + "/auth/sessions/current/second-factor")
                    .hasAuthority(AuthStage.SECOND_FACTOR.authority())
                .requestMatchers(HttpMethod.DELETE, ADMIN + "/auth/sessions/current")
                    .hasAuthority(Realm.STAFF.authority())
                .requestMatchers(HttpMethod.GET, ADMIN + "/me").hasAnyAuthority(FULL_STAFF,
                    AuthStage.ENROLLMENT.authority())
                .requestMatchers(ADMIN + "/me/second-factor-enrollment", ADMIN + "/me/second-factor-enrollment/**")
                    .hasAnyAuthority(FULL_STAFF, AuthStage.ENROLLMENT.authority())
                .anyRequest().hasAuthority(FULL_STAFF))
            .addFilterAfter(new SessionPrincipalFilter(Realm.STAFF, refresher, clock), SecurityContextHolderFilter.class);
        return common.apply(http).build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain storeSecurity(HttpSecurity http, Common common, PrincipalRefresher refresher, Clock clock)
            throws Exception {
        String customer = Realm.CUSTOMER.authority();
        http.securityMatcher(STORE + "/**", "/api/v1/public/**")
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.GET, "/api/v1/public/**").permitAll()
                .requestMatchers(HttpMethod.GET, STORE + "/session").permitAll()
                .requestMatchers(HttpMethod.POST, STORE + "/auth/registrations", STORE + "/auth/sessions",
                    STORE + "/auth/recovery-requests", STORE + "/auth/recovery-completions").permitAll()
                .requestMatchers(HttpMethod.DELETE, STORE + "/auth/sessions/current").hasAuthority(customer)
                .requestMatchers(STORE + "/account", STORE + "/account/**").hasAuthority(customer)
                // Task 16A: carts and checkout serve guests and customers (FR-CHK-006); the cart is found from the
                // session or the guest cookie, never from a client-supplied identifier.
                .requestMatchers(STORE + "/cart", STORE + "/cart/**", STORE + "/checkout/**").permitAll()
                .requestMatchers(HttpMethod.POST, STORE + "/orders").permitAll()
                .requestMatchers(HttpMethod.GET, STORE + "/orders", STORE + "/orders/**").hasAuthority(customer)
                // Task 18A: cancellation and return requests by the signed-in owner (guests wait for UBD-25); the
                // public contact form, throttled per network address.
                .requestMatchers(HttpMethod.POST, STORE + "/orders/*/cancellation-requests",
                    STORE + "/orders/*/return-requests").hasAuthority(customer)
                .requestMatchers(HttpMethod.POST, STORE + "/inquiries").permitAll()
                .anyRequest().denyAll())
            .addFilterAfter(new SessionPrincipalFilter(Realm.CUSTOMER, refresher, clock),
                SecurityContextHolderFilter.class);
        return common.apply(http).build();
    }

    /**
     * API documentation, only where springdoc is enabled: openly in the local profile (production refuses that), or
     * in the restricted mode of AWS-07.1 ({@code app.api-docs.mode=restricted}) or the private-tunnel mode of AWS-07.2
     * ({@code app.api-docs.mode=private-tunnel}), where a request must come from an admitted client (allowed network,
     * or private listener and tunnel client address: {@link DocumentationAccess.NetworkFilter}, 403 otherwise) and carry
     * the dedicated documentation
     * credentials (HTTP Basic, this chain only; 401 with a challenge otherwise). That authentication lives for the
     * request only, is never kept in a session, and grants nothing outside these paths.
     *
     * <p>Swagger UI is a page with its own scripts and styles, which the API-wide policy {@code default-src 'none'}
     * blocks, leaving a blank page. This chain allows same-origin scripts, styles (Swagger UI sets some inline), images,
     * and fetches for these paths only; everything else keeps the strict policy. Read-only: other methods are refused.
     */
    @Bean
    @Order(3)
    @ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true")
    SecurityFilterChain documentationSecurity(HttpSecurity http, Common common, ProblemSecurityHandlers problems)
            throws Exception {
        AppProperties.ApiDocs settings = common.properties().apiDocs();
        boolean protectedDocs = settings.published();
        http.securityMatcher(DOCUMENTATION_ENDPOINTS)
            .authorizeHttpRequests(requests -> {
                if (protectedDocs) {
                    requests.requestMatchers(HttpMethod.GET, DOCUMENTATION_ENDPOINTS)
                        .hasAuthority(DocumentationAccess.AUTHORITY);
                } else {
                    requests.requestMatchers(HttpMethod.GET, DOCUMENTATION_ENDPOINTS).permitAll();
                }
                requests.anyRequest().denyAll();
            });
        common.apply(http, DOCUMENTATION_POLICY);
        if (protectedDocs) {
            ApiDocsAccess access = ApiDocsAccess.of(settings);
            http.httpBasic(basic -> basic.realmName(DocumentationAccess.REALM)
                    .authenticationEntryPoint(DocumentationAccess.challenge(problems)))
                .authenticationManager(new ProviderManager(new DocumentationAccess.CredentialsProvider(settings)))
                .securityContext(context -> context.securityContextRepository(
                    new RequestAttributeSecurityContextRepository()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(DocumentationAccess.challenge(problems)))
                .addFilterBefore(new DocumentationAccess.NetworkFilter(access, problems),
                    SecurityContextHolderFilter.class);
        }
        return http.build();
    }

    static final String DOCUMENTATION_POLICY = "default-src 'none'; script-src 'self'; style-src 'self' 'unsafe-inline'; "
            + "img-src 'self' data:; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'none'";

    @Bean
    @Order(4)
    SecurityFilterChain applicationSecurity(HttpSecurity http, Common common) throws Exception {
        http.authorizeHttpRequests(requests -> {
            requests.requestMatchers(HttpMethod.GET, HEALTH_ENDPOINTS).permitAll();
            // EP-MED-04: originals of published products' images for the storefront image optimizer. The load balancer
            // must not route /api/v1/internal from the internet (SECURITY_ARCHITECTURE.md Section 10).
            requests.requestMatchers(HttpMethod.GET, "/api/v1/internal/media/*/original").permitAll();
            // Error rendering for requests that were already authorized or refused.
            requests.requestMatchers("/error").permitAll();
            requests.anyRequest().denyAll();
        });
        return common.apply(http).build();
    }

    @Bean
    Common commonSecurity(ProblemSecurityHandlers problemHandlers, AudienceCsrfTokenRepository csrfTokens,
            SecurityContextRepository contexts, AppProperties properties) {
        return new Common(problemHandlers, csrfTokens, contexts, properties);
    }

    @Bean
    AudienceCsrfTokenRepository audienceCsrfTokenRepository(AppProperties properties) {
        return new AudienceCsrfTokenRepository(properties.security().cookieSecure());
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(new RequestAttributeSecurityContextRepository(),
            new HttpSessionSecurityContextRepository());
    }

    @Bean
    HttpSessionIdResolver httpSessionIdResolver(AppProperties properties) {
        return new AudienceSessionIdResolver(properties.security().cookieSecure());
    }

    /** For JSON responses: nothing may be loaded or framed. */
    static final String API_POLICY = "default-src 'none'; frame-ancestors 'none'";

    /** Settings shared by every chain. */
    record Common(ProblemSecurityHandlers problemHandlers, AudienceCsrfTokenRepository csrfTokens,
            SecurityContextRepository contexts, AppProperties properties) {

        HttpSecurity apply(HttpSecurity http) throws Exception {
            return apply(http, API_POLICY);
        }

        /**
         * The storefront and dashboard origins, plus, while protected documentation is on (AWS-07.1 restricted or
         * AWS-07.2 private-tunnel), the origin serving Swagger UI, so that its "Try it out" requests carry a session
         * and CSRF token like any client. The private listener's origin ({@code https://host:8443}) is reachable only
         * through the tunnel.
         */
        List<URI> allowedOrigins() {
            List<URI> origins = new ArrayList<>(properties.security().allowedOrigins());
            AppProperties.ApiDocs docs = properties.apiDocs();
            if (docs.published() && docs.origin() != null) {
                origins.add(docs.origin());
            }
            return List.copyOf(origins);
        }

        HttpSecurity apply(HttpSecurity http, String contentSecurityPolicy) throws Exception {
            return http
                .securityContext(context -> context.securityContextRepository(contexts))
                .csrf(csrf -> csrf
                    .csrfTokenRepository(csrfTokens)
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .addFilterBefore(new OriginCheckFilter(allowedOrigins(), problemHandlers), CsrfFilter.class)
                .addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class)
                .sessionManagement(session -> session.sessionFixation(fixation -> fixation.none()))
                .cors(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .anonymous(anonymous -> { })
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))
                .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(problemHandlers)
                    .accessDeniedHandler(problemHandlers))
                .headers(headers -> {
                    headers.frameOptions(frame -> frame.deny())
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER))
                        .addHeaderWriter(
                            new ContentSecurityPolicyHeaderWriter(contentSecurityPolicy));
                    if (properties.security().cookieSecure()) {
                        headers.httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true)
                            .maxAgeInSeconds(31_536_000));
                    }
                });
        }
    }
}
