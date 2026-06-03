package com.smarthospital.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "SmartHospitalSecretKeyForJWTTokenGenerationMustBe256BitsLong!!",
                3600000,
                86400000);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateAccessToken("user@test.com", 42L, "PATIENT");
        assertNotNull(token);
        assertEquals("user@test.com", jwtService.extractEmail(token));
        assertEquals(42L, jwtService.extractUserId(token));
        assertTrue(jwtService.isTokenValid(token, "user@test.com"));
        assertFalse(jwtService.isTokenValid(token, "other@test.com"));
    }
}
