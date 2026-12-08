/**
 * Delivery and pickup.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 4.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Delivery and pickup", allowedDependencies = {"shared", "audit", "access", "identity", "configuration", "inventory", "ordering"})
package app.commerce.fulfillment;

import org.springframework.modulith.ApplicationModule;
