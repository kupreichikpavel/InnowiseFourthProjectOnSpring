package com.example.innowisefourthprojectonspring.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class CustomPasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bcryptPasswordEncoder = new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence rawPassword) {
        return bcryptPasswordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }

        String passwordFromDb = encodedPassword.trim();

        if (isBCrypt(passwordFromDb)) {
            return bcryptPasswordEncoder.matches(rawPassword, passwordFromDb);
        }

        String rawPasswordHash = sha256(rawPassword.toString());

        return rawPasswordHash.equalsIgnoreCase(passwordFromDb);
    }

    private boolean isBCrypt(String passwordFromDb) {
        return passwordFromDb.startsWith("$2a$")
                || passwordFromDb.startsWith("$2b$")
                || passwordFromDb.startsWith("$2y$");
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not found", e);
        }
    }
}