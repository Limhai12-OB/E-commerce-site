package app.commerce.shared.json;

import java.util.Map;
import java.util.TreeMap;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Canonical JSON text for hashes (audit chain, approval proposals): object keys sorted, no insignificant whitespace. The same text is produced
 * from the values before writing and from the stored {@code jsonb} when the chain is verified.
 */
public final class CanonicalJson {

    private CanonicalJson() {
    }

    public static String of(JsonMapper json, JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return "";
        }
        return json.writeValueAsString(sorted(json, node));
    }

    /** SHA-256 of the canonical text. */
    public static byte[] sha256(JsonMapper json, JsonNode node) {
        try {
            return java.security.MessageDigest.getInstance("SHA-256")
                .digest(of(json, node).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonNode sorted(JsonMapper json, JsonNode node) {
        if (node.isObject()) {
            Map<String, JsonNode> entries = new TreeMap<>();
            node.properties().forEach(e -> entries.put(e.getKey(), sorted(json, e.getValue())));
            ObjectNode result = json.createObjectNode();
            entries.forEach(result::set);
            return result;
        }
        if (node.isArray()) {
            var array = json.createArrayNode();
            node.forEach(child -> array.add(sorted(json, child)));
            return array;
        }
        return node;
    }
}
