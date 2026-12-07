package app.commerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.modulith.Modulithic;

/**
 * Commerce platform backend: a modular monolith. Each direct sub-package of {@code app.commerce} is an application
 * module (docs/04-system-architecture/MODULE_DESIGN.md). The root package name is neutral because the business name
 * is pending (UBD-37).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Modulithic(systemName = "Commerce Platform", sharedModules = "shared")
public class CommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommerceApplication.class, args);
    }
}
