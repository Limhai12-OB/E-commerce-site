/**
 * Shopping cart.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 3.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Shopping cart", allowedDependencies = {"shared", "identity", "configuration", "catalog", "inventory"})
package app.commerce.cart;

import org.springframework.modulith.ApplicationModule;
