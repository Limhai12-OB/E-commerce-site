/**
 * Initial data setup.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 2.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Initial data setup", allowedDependencies = {"shared", "audit", "approval", "access", "catalog", "inventory"})
package app.commerce.setup;

import org.springframework.modulith.ApplicationModule;
