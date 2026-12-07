/**
 * Customer support.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 5.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Customer support", allowedDependencies = {"shared", "audit", "access", "identity", "ordering"})
package app.commerce.support;

import org.springframework.modulith.ApplicationModule;
