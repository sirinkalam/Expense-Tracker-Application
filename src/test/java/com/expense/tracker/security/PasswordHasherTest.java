package com.expense.tracker.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashesAndVerifiesPassword() {
        String salt = hasher.generateSalt();
        String hash = hasher.hashPassword("secret123", salt);

        assertTrue(hasher.verifyPassword("secret123", salt, hash));
        assertFalse(hasher.verifyPassword("wrong", salt, hash));
    }

    @Test
    void producesDifferentHashesForDifferentSalts() {
        String saltOne = hasher.generateSalt();
        String saltTwo = hasher.generateSalt();
        String hashOne = hasher.hashPassword("samePass", saltOne);
        String hashTwo = hasher.hashPassword("samePass", saltTwo);

        assertNotEquals(hashOne, hashTwo);
    }
}
