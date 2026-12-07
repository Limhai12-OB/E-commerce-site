package app.commerce.audit.internal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Last line of defence against secrets in audit values (NFR-PRV-004, FR-STA-012): any key whose name suggests a
 * credential is replaced by a marker, at any depth. Callers are expected never to pass such values in the first place.
 */
final class Redaction {

    static final String MARKER = "[REDACTED]";
    private static final List<String> SENSITIVE = List.of("password", "secret", "token", "recoverycode",
            "verificationcode", "otp", "sessionid", "cookie", "authorization", "ciphertext");

    private Redaction() {
    }

    static Map<String, Object> redact(Map<String, ?> values) {
        if (values == null) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        values.forEach((key, value) -> result.put(key, sensitive(key) ? MARKER : redactValue(value)));
        return result;
    }

    @SuppressWarnings("unchecked")
    private static Object redactValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            return redact((Map<String, ?>) map);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(Redaction::redactValue).toList();
        }
        return value;
    }

    static boolean sensitive(String key) {
        String normalized = key.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        return normalized.equals("code") || SENSITIVE.stream().anyMatch(normalized::contains);
    }
}
