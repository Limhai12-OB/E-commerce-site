package app.commerce.configuration;

import java.util.Optional;

import tools.jackson.databind.JsonNode;

/**
 * Read access to business settings for other modules. An empty result means the business has not set the value;
 * dependent operations then refuse with {@code POLICY_NOT_CONFIGURED} (NFR-CFG-002) instead of assuming a default.
 */
public interface BusinessSettings {

    Optional<JsonNode> value(String key);
}
