package com.gym.crm.security;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAX_ATTEMPTS = 3;
    private static final long BLOCK_DURATION_MS = 5 * 60 * 1000; // 5 minutes

    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();
    private final Map<String, Long> blockCache = new ConcurrentHashMap<>();

    public void loginSucceeded(String username) {
        attemptsCache.remove(username);
        blockCache.remove(username);
    }

    public void loginFailed(String username) {
        int attempts = attemptsCache.getOrDefault(username, 0);
        attempts++;
        attemptsCache.put(username, attempts);

        if (attempts >= MAX_ATTEMPTS) {
            blockCache.put(username, System.currentTimeMillis() + BLOCK_DURATION_MS);
        }
    }

    public boolean isBlocked(String username) {
        if (!blockCache.containsKey(username)) {
            return false;
        }
        long blockExpiry = blockCache.get(username);
        if (System.currentTimeMillis() > blockExpiry) {
            blockCache.remove(username);
            attemptsCache.remove(username);
            return false;
        }
        return true;
    }
}