package com.gym.crm.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

    // Fixed: we pass a secure mock key to satisfy the constructor settings (Resolves compile error)
    private final JwtTokenUtil jwtTokenUtil = new JwtTokenUtil(
            "mySuperSecretKeyThatIsAtLeast256BitsLongAndSecureToSatisfyHS256AlgorithmRule"
    );

    @Test
    void testTokenGenerationAndValidation() {
        String username = "John.Doe";
        String token = jwtTokenUtil.generateToken(username);

        assertNotNull(token);
        assertEquals(username, jwtTokenUtil.getUsernameFromToken(token));
        assertTrue(jwtTokenUtil.validateToken(token, username));
        assertFalse(jwtTokenUtil.validateToken(token, "wrongUser"));
    }
}