package com.planchella.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JWTServiceTest {

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JWTService();
        ReflectionTestUtils.setField(jwtService, "secretKey",
                "c2FtcGxlLXNlY3JldC1rZXktZm9yLWRldmVsb3BtZW50LXB1cnBvc2VzLW9ubHktbm90LWZvci1wcm9kdWN0aW9u");
        jwtService.init();
    }

    @Test
    void generateAndExtractUserIdRoundTrip() {
        String token = jwtService.generateToken("42");

        assertEquals(42L, jwtService.extractUserId(token));
        assertFalse(jwtService.isTokenExpired(token));
    }
}
