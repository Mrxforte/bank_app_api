package com.example.bankapp.common.util;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CardNumberEncryption {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String ALGORITHM = "AES";
    private static final String KEY_ENV = "CARD_ENCRYPTION_KEY";
    private static final int NONCE_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CardNumberEncryption() {
    }

    public static String encrypt(String plainText) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(resolveEncryptionKey(), ALGORITHM);
            byte[] nonce = new byte[NONCE_LENGTH];
            SECURE_RANDOM.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_BITS, nonce));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            byte[] payload = new byte[NONCE_LENGTH + encrypted.length];
            System.arraycopy(nonce, 0, payload, 0, NONCE_LENGTH);
            System.arraycopy(encrypted, 0, payload, NONCE_LENGTH, encrypted.length);
            return Base64.getEncoder().encodeToString(payload);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot encrypt card number", e);
        }
    }

    public static String decrypt(String encryptedText) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(resolveEncryptionKey(), ALGORITHM);
            byte[] decoded = Base64.getDecoder().decode(encryptedText);

            if (decoded.length <= NONCE_LENGTH) {
                throw new IllegalStateException("Encrypted card payload is invalid");
            }

            byte[] nonce = new byte[NONCE_LENGTH];
            byte[] cipherText = new byte[decoded.length - NONCE_LENGTH];
            System.arraycopy(decoded, 0, nonce, 0, NONCE_LENGTH);
            System.arraycopy(decoded, NONCE_LENGTH, cipherText, 0, cipherText.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_BITS, nonce));
            byte[] decrypted = cipher.doFinal(cipherText);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot decrypt card number", e);
        }
    }

    private static byte[] resolveEncryptionKey() {
        String env = System.getenv(KEY_ENV);
        byte[] keyBytes;

        if (env != null && !env.isBlank()) {
            try {
                keyBytes = Base64.getDecoder().decode(env);
            } catch (IllegalArgumentException ex) {
                keyBytes = env.getBytes(StandardCharsets.UTF_8);
            }
        } else {
            keyBytes = "ChangeMeCardEncryptionKeyInProduction".getBytes(StandardCharsets.UTF_8);
        }

        return normalizeAesKey(keyBytes);
    }

    private static byte[] normalizeAesKey(byte[] raw) {
        if (raw.length == 16 || raw.length == 24 || raw.length == 32) {
            return raw;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot derive AES key", ex);
        }
    }
}
