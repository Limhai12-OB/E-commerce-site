/**
 * Reporting.
 *
 * <p>Module boundary from docs/04-system-architecture/MODULE_DESIGN.md (Task 19A). Reads only through the read-only
 * {@code report_*} views that the owning modules publish (migrations V202612081400 to V202612081500), never their
 * tables or repositories, and writes nothing except the audit record of an export (hence the audit dependency).
 * Allowed dependencies are verified by Spring Modulith ({@code ModularityTest}).
 */
@ApplicationModule(displayName = "Reporting", allowedDependencies = {"shared", "audit", "catalog", "inventory", "ordering", "fulfillment", "aftersales", "approval"})
package app.commerce.reporting;

import org.springframework.modulith.ApplicationModule;
