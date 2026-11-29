package org.delcom.ifs25021springbootcashflow.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Hash dan verifikasi password dengan SHA-256 (hex). */
public final class PasswordHasher {
    private PasswordHasher() {}

    public static String hash(String rawPassword) {
        return hash(rawPassword, "SHA-256");
    }

    static String hash(String rawPassword, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] bytes = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(algorithm + " tidak tersedia", e);
        }
    }

    public static boolean matches(String rawPassword, String hash) {
        return hash(rawPassword).equals(hash);
    }
}
