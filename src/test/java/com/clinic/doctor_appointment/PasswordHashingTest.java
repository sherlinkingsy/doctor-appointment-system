package com.clinic.doctor_appointment;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashingTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void samePasswordGivesDifferentHashes() {
        String first = encoder.encode("MySecret123");
        String second = encoder.encode("MySecret123");

        assertNotEquals(first, second);
    }

    @Test
    void matchesAcceptsCorrectPasswordOnly() {
        String hash = encoder.encode("MySecret123");

        assertTrue(encoder.matches("MySecret123", hash));
        assertFalse(encoder.matches("WrongPassword", hash));
    }

    @Test
    void hashLooksLikeBcrypt() {
        String hash = encoder.encode("anything");

        assertEquals(60, hash.length());
        assertTrue(hash.startsWith("$2"));
        assertNotEquals("anything", hash);
    }
}