/**
 * Identity, customer accounts, and sessions.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 1.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Identity, customer accounts, and sessions", allowedDependencies = {"shared", "audit", "access"})
package app.commerce.identity;

import org.springframework.modulith.ApplicationModule;
