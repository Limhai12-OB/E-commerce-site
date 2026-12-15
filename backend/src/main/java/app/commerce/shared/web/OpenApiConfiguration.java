package app.commerce.shared.web;

import java.util.List;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI document groups per audience (docs/07-api/API_SPECIFICATION.md Section 7). Active only where
 * {@code springdoc.api-docs.enabled=true}: openly in the local profile, or behind the allowlist and documentation
 * credentials of the restricted mode (AWS-07.1, {@code APP_API_DOCS_MODE=restricted}), or through the private listener
 * with those credentials in the private-tunnel mode (AWS-07.2, {@code APP_API_DOCS_MODE=private-tunnel}). The server
 * URL stays relative, so "Try it out" calls the origin that served Swagger UI, including the private listener's port
 * ({@code https://host:8443}), never the public origin where the documentation is closed. Production refuses open
 * documentation. Internal endpoints ({@code /api/v1/internal/**}) are in no group and excluded from the default
 * document ({@code springdoc.paths-to-exclude}).
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true")
class OpenApiConfiguration {

    static final String ADMIN_CSRF_COOKIE = "ADM-XSRF-TOKEN";
    static final String STORE_CSRF_COOKIE = "XSRF-TOKEN";
    static final String CSRF_HEADER = "X-XSRF-TOKEN";

    @Bean
    OpenAPI commerceOpenApi() {
        return new OpenAPI()
            // Relative: "Try it out" always calls the origin that served Swagger UI (HTTPS behind Nginx), never an
            // address guessed from forwarded headers.
            .servers(List.of(new Server().url("/").description("This server")))
            .info(new Info()
                .title("Commerce Platform API")
                .version("v1")
                .description("Development documentation generated from the running code; this is not a published "
                        + "contract. Protected endpoints use the application's own session cookies and CSRF token: "
                        + "sign in through the authentication endpoint of the group first (staff complete the second "
                        + "factor as well). Swagger UI sends the CSRF token of the group automatically once the "
                        + "token cookie exists (GET /api/v1/store/session or GET /api/v1/admin/auth/session)."));
    }

    @Bean
    GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder().group("public").pathsToMatch("/api/v1/public/**").build();
    }

    @Bean
    GroupedOpenApi storeApi() {
        return GroupedOpenApi.builder().group("store").pathsToMatch("/api/v1/store/**").build();
    }

    @Bean
    GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder().group("admin").pathsToMatch("/api/v1/admin/**").build();
    }

    /**
     * springdoc's CSRF support reads a single cookie, but the storefront and administrative APIs use different CSRF
     * cookies (AudienceCsrfTokenRepository). This replaces springdoc's request interceptor with one that sends, for a
     * same-origin request only, the token of the audience the request goes to. Needs
     * {@code springdoc.swagger-ui.csrf.enabled=true} (application.yml).
     */
    @Bean
    @ConditionalOnProperty(name = "springdoc.swagger-ui.enabled", havingValue = "true")
    SwaggerIndexTransformer indexPageTransformer(SwaggerUiConfigProperties config, SwaggerUiOAuthProperties oauth,
            SwaggerWelcomeCommon welcome, ObjectMapperProvider objectMapper) {
        return new AudienceCsrfIndexTransformer(config, oauth, welcome, objectMapper);
    }

    static final class AudienceCsrfIndexTransformer extends SwaggerIndexPageTransformer {

        static final String INTERCEPTOR = """
                requestInterceptor: (request) => {
                \t\t\tconst url = new URL(request.url, document.location.origin);
                \t\t\tif (url.origin === document.location.origin) {
                \t\t\t\tconst admin = url.pathname === '/api/v1/admin' || url.pathname.startsWith('/api/v1/admin/');
                \t\t\t\tconst name = admin ? '%s' : '%s';
                \t\t\t\tconst cookie = document.cookie.split('; ').find((c) => c.startsWith(name + '='));
                \t\t\t\tif (cookie) request.headers['%s'] = decodeURIComponent(cookie.substring(name.length + 1));
                \t\t\t}
                \t\t\treturn request;
                \t\t},
                \t\tpresets: [""".formatted(ADMIN_CSRF_COOKIE, STORE_CSRF_COOKIE, CSRF_HEADER);

        AudienceCsrfIndexTransformer(SwaggerUiConfigProperties config, SwaggerUiOAuthProperties oauth,
                SwaggerWelcomeCommon welcome, ObjectMapperProvider objectMapper) {
            super(config, oauth, welcome, objectMapper);
        }

        @Override
        protected String addCSRF(String html) {
            return html.replace("presets: [", INTERCEPTOR);
        }
    }
}
