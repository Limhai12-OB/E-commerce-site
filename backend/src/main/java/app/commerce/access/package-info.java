/**
 * Staff and authorization.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 1.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Staff and authorization", allowedDependencies = {"shared", "audit", "approval"})
package app.commerce.access;

import org.springframework.modulith.ApplicationModule;
