package app.commerce;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Module boundaries of docs/04-system-architecture/MODULE_DESIGN.md: the 17 modules exist, dependencies form an
 * acyclic graph, modules use only each other's public API, and each module depends only on the modules its
 * {@code package-info.java} allows.
 */
class ModularityTest {

    static final ApplicationModules MODULES = ApplicationModules.of(CommerceApplication.class);

    @Test
    void containsTheDocumentedModules() {
        assertThat(MODULES.stream().map(ApplicationModule::getIdentifier).map(Object::toString))
            .containsExactlyInAnyOrder("shared", "audit", "approval", "access", "identity", "configuration",
                "catalog", "inventory", "setup", "cart", "ordering", "fulfillment", "aftersales", "support",
                "notification", "reporting", "payment");
    }

    @Test
    void moduleBoundariesAreRespected() {
        MODULES.verify();
    }

    @Test
    void writesModuleDocumentation() {
        // Output in target/spring-modulith-docs (component diagrams and module canvases) for review.
        new Documenter(MODULES).writeDocumentation();
    }
}
