package com.skillmatch.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "this-is-a-test-secret-at-least-32-bytes-long",
            3600000L);

    @Test
    void generatedTokenContainsEmailAndIsValid() {
        String token = jwtService.generateToken("test@example.com");

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("test@example.com", jwtService.extractEmail(token));
    }
}
