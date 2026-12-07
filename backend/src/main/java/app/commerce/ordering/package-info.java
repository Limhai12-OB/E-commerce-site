/**
 * Checkout and orders.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 4.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Checkout and orders", allowedDependencies = {"shared", "audit", "access", "identity", "configuration", "catalog", "inventory", "cart"})
package app.commerce.ordering;

import org.springframework.modulith.ApplicationModule;
