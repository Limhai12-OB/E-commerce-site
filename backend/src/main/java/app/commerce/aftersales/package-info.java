/**
 * Cancellation and returns.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 5.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Cancellation and returns", allowedDependencies = {"shared", "audit", "approval", "access", "catalog", "inventory", "ordering", "fulfillment", "configuration"})
package app.commerce.aftersales;

import org.springframework.modulith.ApplicationModule;
