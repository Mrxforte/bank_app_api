package com.example.bankapp.common.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public final class CardNumberHashing {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HASH_SECRET_ENV = "CARD_HASH_SECRET";
    private static final String DEFAULT_HASH_SECRET = "ChangeMeCardHashSecretForProduction";

    private CardNumberHashing() {
    }

    public static String hash(String cardNumber) {
        try {
            String secret = resolveHashSecret();
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = mac.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash card number", ex);
        }
    }

    private static String resolveHashSecret() {
        String envSecret = System.getenv(HASH_SECRET_ENV);
        if (envSecret != null && !envSecret.isBlank()) {
            return envSecret;
        }
        return DEFAULT_HASH_SECRET;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
