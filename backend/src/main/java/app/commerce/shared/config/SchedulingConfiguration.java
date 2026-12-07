package app.commerce.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Background jobs: notification delivery, audit chain verification, and clean-up of expired records. Every job is
 * safe to run on several instances at once (row locks with SKIP LOCKED, or idempotent deletes). Tests that drive jobs
 * directly switch scheduling off with {@code app.scheduling.enabled=false}.
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
class SchedulingConfiguration {
}
