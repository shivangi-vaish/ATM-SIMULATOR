package com.atm.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Hashes PINs with SHA-256 so the database never stores the real PIN.
 * The output (64 lowercase hex characters) matches MySQL's SHA2(pin, 256).
 */
public final class PinHasher {

    private PinHasher() {
    }

    public static String hash(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public static boolean matches(String pin, String storedHash) {
        // constant-time comparison so timing does not reveal how much of the hash matched
        return MessageDigest.isEqual(
                hash(pin).getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }
}
