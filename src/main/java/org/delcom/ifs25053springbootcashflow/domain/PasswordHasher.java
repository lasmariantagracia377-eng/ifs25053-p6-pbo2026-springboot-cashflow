package org.delcom.ifs25053springbootcashflow.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PasswordHasher {
    private PasswordHasher() {}

    public static String hash(String raw) { return hash(raw, "SHA-256"); }

    static String hash(String raw, String algorithm) {
        try {
            byte[] digest = MessageDigest.getInstance(algorithm).digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(algorithm + " tidak tersedia", e);
        }
    }

    public static boolean matches(String raw, String hash) { return hash(raw).equals(hash); }
}