package app.commerce.shared.crypto;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Authenticated encryption of retrievable secrets (TOTP secrets, queued recovery links) with AES-256-GCM
 * (SECURITY_ARCHITECTURE.md Section 4). The key comes from the environment and is never stored in the database.
 *
 * <p>Format: one byte key identifier, 12-byte random nonce, ciphertext with the 16-byte tag. The caller passes
 * associated data (for example {@code "staff-mfa:" + staffId}), so a ciphertext copied to another row does not
 * decrypt.
 */
public final class SecretBox {

    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final int currentKeyId;
    private final Map<Integer, SecretKey> keys;
    private final SecureRandom random;

    SecretBox(int currentKeyId, Map<Integer, SecretKey> keys, SecureRandom random) {
        if (!keys.containsKey(currentKeyId)) {
            throw new IllegalArgumentException("The current data key is missing");
        }
        this.currentKeyId = currentKeyId;
        this.keys = Map.copyOf(keys);
        this.random = random;
    }

    public byte[] encrypt(byte[] plaintext, String associatedData) {
        byte[] nonce = new byte[NONCE_BYTES];
        random.nextBytes(nonce);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, keys.get(currentKeyId), new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(associatedData.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            byte[] sealed = cipher.doFinal(plaintext);
            return ByteBuffer.allocate(1 + NONCE_BYTES + sealed.length)
                .put((byte) currentKeyId).put(nonce).put(sealed).array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    public byte[] decrypt(byte[] box, String associatedData) {
        if (box == null || box.length < 1 + NONCE_BYTES + TAG_BITS / 8) {
            throw new IllegalArgumentException("Not a sealed value");
        }
        int keyId = Byte.toUnsignedInt(box[0]);
        SecretKey key = keys.get(keyId);
        if (key == null) {
            throw new IllegalStateException("Unknown data key " + keyId);
        }
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, box, 1, NONCE_BYTES));
            cipher.updateAAD(associatedData.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return cipher.doFinal(box, 1 + NONCE_BYTES, box.length - 1 - NONCE_BYTES);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }
}
