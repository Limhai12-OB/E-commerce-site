/**
 * Reporting.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 5.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Reporting", allowedDependencies = {"shared", "catalog", "inventory", "ordering", "fulfillment", "aftersales", "approval"})
package app.commerce.reporting;

import org.springframework.modulith.ApplicationModule;
