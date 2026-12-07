/**
 * Shared kernel.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md. Implemented in Task 13 (kernel).
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Shared kernel", allowedDependencies = {})
package app.commerce.shared;

import org.springframework.modulith.ApplicationModule;
