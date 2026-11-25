package com.internshiptracking.services;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final int SALT_SIZE = 16;
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;

    private PasswordHasher() {
    }

    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }
        byte[] salt = new byte[SALT_SIZE];
        new SecureRandom().nextBytes(salt);
        try {
            return encode(salt, derive(salt, password));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password hashing is unavailable.", exception);
        }
    }

    public static boolean matches(String password, String encoded) {
        if (password == null || encoded == null) {
            return false;
        }
        try {
            byte[] values = Base64.getDecoder().decode(encoded);
            if (values.length < SALT_SIZE + 1) {
                return false;
            }
            byte[] salt = new byte[SALT_SIZE];
            System.arraycopy(values, 0, salt, 0, SALT_SIZE);
            byte[] expected = derive(salt, password);
            byte[] actual = new byte[values.length - SALT_SIZE];
            System.arraycopy(values, SALT_SIZE, actual, 0, actual.length);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException | GeneralSecurityException exception) {
            return false;
        }
    }

    private static byte[] derive(byte[] salt, String password) throws GeneralSecurityException {
        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(specification).getEncoded();
        } finally {
            specification.clearPassword();
        }
    }

    private static String encode(byte[] salt, byte[] hash) {
        byte[] result = new byte[salt.length + hash.length];
        System.arraycopy(salt, 0, result, 0, salt.length);
        System.arraycopy(hash, 0, result, salt.length, hash.length);
        return Base64.getEncoder().encodeToString(result);
    }
}
