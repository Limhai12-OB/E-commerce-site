package app.commerce.shared.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI document groups per audience (docs/07-api/API_SPECIFICATION.md Section 7). Active only where
 * {@code springdoc.api-docs.enabled=true}, which only the local profile sets; production refuses it.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true")
class OpenApiConfiguration {

    @Bean
    OpenAPI commerceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Commerce Platform API")
                .version("v1")
                .description("Development documentation generated from the running code. Endpoints are added "
                        + "milestone by milestone; this is not a published contract."));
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
}
