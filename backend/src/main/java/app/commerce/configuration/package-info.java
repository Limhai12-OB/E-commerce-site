/**
 * Business configuration.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 1.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Business configuration", allowedDependencies = {"shared", "audit", "access"})
package app.commerce.configuration;

import org.springframework.modulith.ApplicationModule;
