package com.hsc.hospital.utils;

import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    @Test
    public void testGenerateAndVerifyToken() {
        Map<String, String> claims = new HashMap<>();
        claims.put("userId", "123");
        claims.put("role", "admin");

        String token = JwtUtil.generateToken(claims);
        assertNotNull(token);

        DecodedJWT decodedJWT = JwtUtil.verify(token);
        assertNotNull(decodedJWT);
        assertEquals("123", decodedJWT.getClaim("userId").asString());
        assertEquals("admin", decodedJWT.getClaim("role").asString());
    }

    @Test
    public void testVerifyInvalidToken() {
        assertThrows(Exception.class, () -> {
            JwtUtil.verify("invalid.token.string");
        });
    }
}
