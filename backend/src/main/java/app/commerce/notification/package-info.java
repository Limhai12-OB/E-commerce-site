/**
 * Notifications.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 5.
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Notifications", allowedDependencies = {"shared", "audit", "identity", "configuration", "ordering", "fulfillment", "aftersales", "support"})
package app.commerce.notification;

import org.springframework.modulith.ApplicationModule;
