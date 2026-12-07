/**
 * Sensitive operation approval.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 1.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Sensitive operation approval", allowedDependencies = {"shared", "audit"})
package app.commerce.approval;

import org.springframework.modulith.ApplicationModule;
