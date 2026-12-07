package app.commerce.shared.crypto;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import app.commerce.shared.config.AppProperties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * Creates the cryptographic helpers from keys in the environment ({@code APP_DATA_KEY}, {@code APP_LOOKUP_KEY}). The
 * application refuses to start without valid keys; there is no built-in default key.
 */
@Configuration(proxyBeanMethods = false)
class CryptoConfiguration {

    @Bean
    @Lazy
    SecretBox secretBox(AppProperties properties) {
        AppProperties.Crypto crypto = properties.crypto();
        Map<Integer, SecretKey> keys = new HashMap<>();
        crypto.retiredDataKeys().forEach((id, value) -> keys.put(id, aesKey("app.crypto.retired-data-keys." + id, value)));
        keys.put(crypto.dataKeyId(), aesKey("app.crypto.data-key (APP_DATA_KEY)", crypto.dataKey()));
        return new SecretBox(crypto.dataKeyId(), keys, new SecureRandom());
    }

    @Bean
    @Lazy
    KeyedHash keyedHash(AppProperties properties) {
        byte[] key = decode("app.crypto.lookup-key (APP_LOOKUP_KEY)", properties.crypto().lookupKey());
        if (key.length < 32) {
            throw new IllegalStateException("app.crypto.lookup-key (APP_LOOKUP_KEY) must be at least 32 bytes");
        }
        return new KeyedHash(new SecretKeySpec(key, "HmacSHA256"));
    }

    private static SecretKey aesKey(String name, String value) {
        byte[] key = decode(name, value);
        if (key.length != 32) {
            throw new IllegalStateException(name + " must be 32 bytes (AES-256), Base64 encoded");
        }
        return new SecretKeySpec(key, "AES");
    }

    private static byte[] decode(String name, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " is not configured");
        }
        try {
            return Base64.getDecoder().decode(value.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(name + " is not valid Base64");
        }
    }
}
