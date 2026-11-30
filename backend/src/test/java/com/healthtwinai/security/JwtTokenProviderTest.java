package com.healthtwinai.security;

import com.healthtwinai.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenProviderTest {

    private static final String TEST_KEY = Base64.getEncoder().encodeToString(new byte[32]);
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    public void setup() {
        jwtTokenProvider = new JwtTokenProvider(TEST_KEY, 3600000L);
    }

    @Test
    public void testGenerateAndValidateToken() {
        UserPrincipal principal = new UserPrincipal(
                "user-123", "patient@healthtwin.ai", "hashed", "Test Patient", Role.ROLE_PATIENT, true
        );

        String token = jwtTokenProvider.generateToken(principal);
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("patient@healthtwin.ai", jwtTokenProvider.getUsernameFromJwt(token));
        assertFalse(jwtTokenProvider.validateToken(token + "tampered"));
    }

    @Test
    public void testInvalidTokenRejected() {
        assertFalse(jwtTokenProvider.validateToken("invalid.jwt.token"));
        assertFalse(jwtTokenProvider.validateToken(""));
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    public void testExpiredTokenRejected() {
        JwtTokenProvider expiredTokenProvider = new JwtTokenProvider(TEST_KEY, -1L);
        UserPrincipal principal = new UserPrincipal(
                "user-123", "patient@healthtwin.ai", "hashed", "Test Patient", Role.ROLE_PATIENT, true
        );

        assertFalse(expiredTokenProvider.validateToken(expiredTokenProvider.generateToken(principal)));
    }
}
