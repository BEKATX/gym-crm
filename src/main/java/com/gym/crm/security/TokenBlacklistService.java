package com.gym.crm.security;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    public void blacklistToken(String token, long expirationTimeMs) {
        blacklist.put(token, expirationTimeMs);
    }

    public boolean isBlacklisted(String token) {
        if (token == null) return false;
        Long expiry = blacklist.get(token);
        if (expiry != null) {
            if (System.currentTimeMillis() > expiry) {
                blacklist.remove(token); // Cleanup expired tokens automatically
                return false;
            }
            return true;
        }
        return false;
    }
}