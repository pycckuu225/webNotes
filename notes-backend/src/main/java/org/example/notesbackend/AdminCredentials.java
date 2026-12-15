package org.example.notesbackend;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
class AdminCredentials {

    private static final String USERNAME = "admin";
    private static final Base64.Encoder ENCODER = Base64.getEncoder();
    private static final Base64.Decoder DECODER = Base64.getDecoder();
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Path file;
    private PasswordHash password;

    AdminCredentials(@Value("${notes.auth.file:./data/admin-password}") String filename) throws IOException {
        file = Path.of(filename).toAbsolutePath();
        try {
            String[] parts = Files.readString(file).strip().split(":", -1);
            if (parts.length != 2) {
                throw new IOException("Invalid password file: " + file);
            }
            byte[] salt = DECODER.decode(parts[0]);
            byte[] hash = DECODER.decode(parts[1]);
            if (salt.length != 16 || hash.length != 32) {
                throw new IOException("Invalid password file: " + file);
            }
            password = new PasswordHash(salt, hash);
        } catch (java.nio.file.NoSuchFileException missingFile) {
            savePassword("admin");
        }
    }

    synchronized boolean accepts(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            return false;
        }
        try {
            String login = new String(DECODER.decode(authorization.substring(6)), StandardCharsets.UTF_8);
            int separator = login.indexOf(':');
            return separator >= 0
                    && USERNAME.equals(login.substring(0, separator))
                    && matches(login.substring(separator + 1));
        } catch (IllegalArgumentException invalidEncoding) {
            return false;
        }
    }

    synchronized boolean change(String current, String replacement) throws IOException {
        if (!matches(current)) {
            return false;
        }
        savePassword(replacement);
        return true;
    }

    private boolean matches(String candidate) {
        return candidate != null && candidate.length() <= 128
                && MessageDigest.isEqual(password.hash(), derive(candidate, password.salt()));
    }

    private void savePassword(String replacement) throws IOException {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = derive(replacement, salt);
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "admin-password-", ".tmp");
        try {
            Files.writeString(temporary, ENCODER.encodeToString(salt) + ":" + ENCODER.encodeToString(hash) + "\n");
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            password = new PasswordHash(salt, hash);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static byte[] derive(String value, byte[] salt) {
        var spec = new PBEKeySpec(value.toCharArray(), salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Could not derive the password hash", error);
        } finally {
            spec.clearPassword();
        }
    }

    private record PasswordHash(byte[] salt, byte[] hash) {}
}
