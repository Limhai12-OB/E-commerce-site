package app.commerce.shared.crypto;

import java.security.SecureRandom;
import java.util.Base64;

/** Random secrets from {@link SecureRandom}. */
public final class SecureTokens {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] CROCKFORD = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();

    private SecureTokens() {
    }

    /** 256 random bits as URL-safe Base64 without padding (43 characters), for links. */
    public static String urlToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static byte[] bytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    /** Random characters of Crockford Base32 (no I, L, O, U), easy to read and type. */
    public static String crockford(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append(CROCKFORD[RANDOM.nextInt(CROCKFORD.length)]);
        }
        return text.toString();
    }
}
