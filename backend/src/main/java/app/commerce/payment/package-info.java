/**
 * Payment and currency boundary (deferred).
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Milestone 6 (deferred).
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Payment and currency boundary (deferred)", allowedDependencies = {"shared", "audit", "approval", "access", "ordering"})
package app.commerce.payment;

import org.springframework.modulith.ApplicationModule;
