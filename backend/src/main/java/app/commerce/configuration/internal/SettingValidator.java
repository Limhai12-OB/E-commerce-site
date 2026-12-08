package app.commerce.configuration.internal;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Validates and normalizes setting values against their schema. Text is NFC-normalized and trimmed; unknown members
 * are refused. Returns the normalized value, or field errors with stable codes.
 */
final class SettingValidator {

    record Result(JsonNode value, List<Map<String, Object>> errors) {

        boolean valid() {
            return errors.isEmpty();
        }
    }

    static final Set<String> CHANNEL_TYPES = Set.of("PHONE", "EMAIL", "URL");
    static final Set<String> POLICY_KEYS = Set.of("terms", "privacy", "delivery", "returns");

    private final JsonMapper json;
    private final List<Map<String, Object>> errors = new ArrayList<>();

    private SettingValidator(JsonMapper json) {
        this.json = json;
    }

    static Result validate(JsonMapper json, SettingDefinition definition, JsonNode value) {
        SettingValidator validator = new SettingValidator(json);
        JsonNode normalized = switch (definition.schema()) {
            case "localized-text-v1" -> validator.localized("value", value, 100);
            case "contact-channels-v1" -> validator.channels(value);
            case "policy-links-v1" -> validator.policyLinks(value);
            case "positive-hours-v1" -> validator.positiveHours(value);
            case "positive-days-v1" -> validator.positiveDays(value);
            default -> {
                validator.error("value", "NOT_EDITABLE");
                yield null;
            }
        };
        return new Result(normalized, List.copyOf(validator.errors));
    }

    private JsonNode localized(String field, JsonNode value, int max) {
        if (value == null || !value.isObject()) {
            error(field, "INVALID_TYPE");
            return null;
        }
        ObjectNode out = json.createObjectNode();
        for (Iterator<String> names = value.propertyNames().iterator(); names.hasNext();) {
            String name = names.next();
            if (!name.equals("km") && !name.equals("en")) {
                error(field + "." + name, "UNKNOWN_FIELD");
            }
        }
        for (String locale : List.of("km", "en")) {
            String text = text(value.get(locale));
            if (text == null) {
                error(field + "." + locale, "REQUIRED");
            } else if (text.codePointCount(0, text.length()) > max) {
                error(field + "." + locale, "TOO_LONG");
            } else {
                out.put(locale, text);
            }
        }
        return out;
    }

    private JsonNode channels(JsonNode value) {
        if (value == null || !value.isArray()) {
            error("value", "INVALID_TYPE");
            return null;
        }
        if (value.isEmpty() || value.size() > 10) {
            error("value", value.isEmpty() ? "REQUIRED" : "TOO_MANY");
            return null;
        }
        ArrayNode out = json.createArrayNode();
        int i = 0;
        for (JsonNode item : value) {
            String field = "value[" + i++ + "]";
            if (!item.isObject()) {
                error(field, "INVALID_TYPE");
                continue;
            }
            for (Iterator<String> names = item.propertyNames().iterator(); names.hasNext();) {
                String name = names.next();
                if (!Set.of("type", "value", "label").contains(name)) {
                    error(field + "." + name, "UNKNOWN_FIELD");
                }
            }
            String type = text(item.get("type"));
            String raw = text(item.get("value"));
            if (type == null || !CHANNEL_TYPES.contains(type)) {
                error(field + ".type", "INVALID");
                continue;
            }
            String normalized = switch (type) {
                case "PHONE" -> phone(raw);
                case "EMAIL" -> raw != null && raw.length() <= 254 && raw.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                        ? raw.toLowerCase(java.util.Locale.ROOT) : null;
                default -> raw != null && SettingDefinition.httpsUrl(json.getNodeFactory().stringNode(raw)) ? raw : null;
            };
            if (normalized == null) {
                error(field + ".value", type.equals("URL") ? "HTTPS_URL_REQUIRED" : type + "_INVALID");
                continue;
            }
            ObjectNode channel = json.createObjectNode();
            channel.put("type", type);
            channel.put("value", normalized);
            channel.set("label", localized(field + ".label", item.get("label"), 60));
            out.add(channel);
        }
        return out;
    }

    private JsonNode policyLinks(JsonNode value) {
        if (value == null || !value.isObject() || value.isEmpty()) {
            error("value", value != null && value.isObject() ? "REQUIRED" : "INVALID_TYPE");
            return null;
        }
        ObjectNode out = json.createObjectNode();
        Map<String, JsonNode> sorted = new LinkedHashMap<>();
        value.properties().forEach(e -> sorted.put(e.getKey(), e.getValue()));
        sorted.forEach((name, link) -> {
            if (!POLICY_KEYS.contains(name)) {
                error("value." + name, "UNKNOWN_FIELD");
            } else if (!link.isObject()) {
                error("value." + name, "INVALID_TYPE");
            } else {
                ObjectNode localized = json.createObjectNode();
                for (String locale : List.of("km", "en")) {
                    JsonNode url = link.get(locale);
                    if (!SettingDefinition.httpsUrl(url)) {
                        error("value." + name + "." + locale, "HTTPS_URL_REQUIRED");
                    } else {
                        localized.put(locale, url.asString());
                    }
                }
                out.set(name, localized);
            }
        });
        return out;
    }

    /** Whole days, 1 to 3650 (engineering bound); the business chooses the value (UBD-20). */
    private JsonNode positiveDays(JsonNode value) {
        if (value == null || !value.isIntegralNumber() || value.asLong() < 1 || value.asLong() > 3650) {
            error("value", "OUT_OF_RANGE");
            return null;
        }
        return value;
    }

    private JsonNode positiveHours(JsonNode value) {
        if (value == null || !value.isIntegralNumber() || value.asLong() < 1 || value.asLong() > 8760) {
            error("value", "OUT_OF_RANGE");
            return null;
        }
        return value;
    }

    private static String phone(String raw) {
        if (raw == null) {
            return null;
        }
        String digits = raw.replaceAll("[\\s.\\-()]", "");
        String national = digits.startsWith("+855") ? digits.substring(4)
                : digits.startsWith("0") ? digits.substring(1) : null;
        if (national == null) {
            return null;
        }
        String e164 = "+855" + (national.startsWith("0") ? national.substring(1) : national);
        return e164.matches("\\+855[1-9][0-9]{7,8}") ? e164 : null;
    }

    private static String text(JsonNode node) {
        if (node == null || !node.isString()) {
            return null;
        }
        String text = Normalizer.normalize(node.asString(), Normalizer.Form.NFC).strip();
        return text.isEmpty() ? null : text;
    }

    private void error(String field, String code) {
        errors.add(Map.of("field", field, "code", code));
    }
}
