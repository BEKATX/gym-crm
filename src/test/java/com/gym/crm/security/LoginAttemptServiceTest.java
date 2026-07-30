package com.gym.crm.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        service = new LoginAttemptService();
    }

    @Test
    void testLoginFlow() {
        String user = "testUser";
        assertFalse(service.isBlocked(user));

        service.loginFailed(user);
        assertFalse(service.isBlocked(user));

        service.loginFailed(user);
        assertFalse(service.isBlocked(user));

        service.loginFailed(user);
        assertTrue(service.isBlocked(user)); // Locked after 3 failures

        service.loginSucceeded(user);
        assertFalse(service.isBlocked(user)); // Reset after success
    }

    @Test
    void testBlockExpiry() throws Exception {
        String user = "testUser";
        service.loginFailed(user);
        service.loginFailed(user);
        service.loginFailed(user);
        assertTrue(service.isBlocked(user));

        // Use reflection to set the lock expiration time to the past (simulates 5 minutes passing)
        Field blockField = LoginAttemptService.class.getDeclaredField("blockCache");
        blockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> blockCache = (Map<String, Long>) blockField.get(service);
        blockCache.put(user, System.currentTimeMillis() - 1000);

        assertFalse(service.isBlocked(user)); // Automatically unblocked after time expiration
    }
}