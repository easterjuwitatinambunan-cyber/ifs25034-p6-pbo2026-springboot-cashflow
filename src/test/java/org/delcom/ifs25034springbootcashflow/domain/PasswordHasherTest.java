package org.delcom.ifs25034springbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void hashesWithSha256Hex() {
        assertEquals("5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8",
                PasswordHasher.hash("password"));
    }

    @Test
    void nullIsTreatedAsEmptyString() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                PasswordHasher.hash(null));
    }

    @Test
    void verifyMatchesAndRejects() {
        String hash = PasswordHasher.hash("rahasia");
        assertTrue(PasswordHasher.verify("rahasia", hash));
        assertFalse(PasswordHasher.verify("salah", hash));
    }

    @Test
    void unknownAlgorithmFails() {
        assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("x", "BUKAN-ALGORITMA"));
    }
}
