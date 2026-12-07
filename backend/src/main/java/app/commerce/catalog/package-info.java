/**
 * Product catalog.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 2.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Product catalog", allowedDependencies = {"shared", "audit", "access", "configuration"})
package app.commerce.catalog;

import org.springframework.modulith.ApplicationModule;
