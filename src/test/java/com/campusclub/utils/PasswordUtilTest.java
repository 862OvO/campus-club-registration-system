package com.campusclub.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {
    @Test
    void hashesAndVerifiesPassword() {
        String hash = PasswordUtil.hash("student123");

        assertNotEquals("student123", hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordUtil.matches("student123", hash));
        assertFalse(PasswordUtil.matches("wrong-password", hash));
    }

    @Test
    void rejectsMissingOrInvalidHash() {
        assertFalse(PasswordUtil.matches(null, "$2a$10$invalid"));
        assertFalse(PasswordUtil.matches("password", null));
        assertFalse(PasswordUtil.matches("password", "plain-text"));
    }
}
