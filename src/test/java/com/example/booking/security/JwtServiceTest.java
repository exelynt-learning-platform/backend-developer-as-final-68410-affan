package com.example.booking.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void tokenContainsUsernameAndValidates() {
        JwtService s = new JwtService("test-secret-key-that-is-at-least-32-characters-long", 3600000);
        String t = s.generate("user", "USER");
        assertTrue(s.valid(t));
        assertEquals("user", s.extractUsername(t));
    }
}
