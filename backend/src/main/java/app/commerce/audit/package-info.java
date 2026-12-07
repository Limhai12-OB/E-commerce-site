/**
 * Audit.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 1.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Audit", allowedDependencies = {"shared"})
package app.commerce.audit;

import org.springframework.modulith.ApplicationModule;
