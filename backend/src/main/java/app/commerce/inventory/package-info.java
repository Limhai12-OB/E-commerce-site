/**
 * Inventory and receiving.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 2.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Inventory and receiving", allowedDependencies = {"shared", "audit", "approval", "access", "configuration", "catalog"})
package app.commerce.inventory;

import org.springframework.modulith.ApplicationModule;
