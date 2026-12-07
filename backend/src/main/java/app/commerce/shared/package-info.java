/**
 * Shared kernel.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md: technical building blocks used by every module
 * (problem responses, correlation identifiers, the permission catalogue, the authenticated principal, cryptographic
 * helpers, idempotency). It is an open module: its sub-packages are part of its public API, because every other module
 * builds on them. It depends on no other module.
 */
@ApplicationModule(displayName = "Shared kernel", allowedDependencies = {}, type = ApplicationModule.Type.OPEN)
package app.commerce.shared;

import org.springframework.modulith.ApplicationModule;
