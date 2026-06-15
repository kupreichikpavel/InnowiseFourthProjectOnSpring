package com.example.innowisefourthprojectonspring.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomPasswordEncoderTest {

    private final CustomPasswordEncoder passwordEncoder = new CustomPasswordEncoder();

    @Test
    void encodeShouldCreateBCryptPassword() {
        String encodedPassword = passwordEncoder.encode("password");

        assertNotNull(encodedPassword);
        assertTrue(encodedPassword.startsWith("$2a$")
                || encodedPassword.startsWith("$2b$")
                || encodedPassword.startsWith("$2y$"));
    }

    @Test
    void matchesShouldReturnTrueForCorrectBCryptPassword() {
        String encodedPassword = passwordEncoder.encode("password");

        boolean result = passwordEncoder.matches("password", encodedPassword);

        assertTrue(result);
    }

    @Test
    void matchesShouldReturnFalseForWrongBCryptPassword() {
        String encodedPassword = passwordEncoder.encode("password");

        boolean result = passwordEncoder.matches("wrong-password", encodedPassword);

        assertFalse(result);
    }

    @Test
    void matchesShouldReturnTrueForOldSha256Password() {
        String oldAdminPasswordHash = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";

        boolean result = passwordEncoder.matches("admin", oldAdminPasswordHash);

        assertTrue(result);
    }

    @Test
    void matchesShouldReturnFalseForWrongSha256Password() {
        String oldAdminPasswordHash = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";

        boolean result = passwordEncoder.matches("wrong-password", oldAdminPasswordHash);

        assertFalse(result);
    }

    @Test
    void matchesShouldReturnFalseWhenEncodedPasswordIsNull() {
        boolean result = passwordEncoder.matches("password", null);

        assertFalse(result);
    }
}