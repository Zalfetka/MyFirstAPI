package com.example.demoNegr.service;

import com.example.demoNegr.security.BearerTokenGenerator;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Service
public class TokenCacheService {

    private final BearerTokenGenerator bearerTokenGenerator;
    private final Map<String, String> tokenCache = new ConcurrentHashMap<>();

    @Cacheable(value = "tokens", key = "#username")
    public String getOrCreateToken (String username) {
        if (tokenCache.containsKey(username)) {
            String cachedToken = tokenCache.get(username);
            if (bearerTokenGenerator.validateToken(cachedToken)) {
                return cachedToken;
            }
        }
        String newToken = bearerTokenGenerator.generateToken(username);
        tokenCache.put(username, newToken);
        return newToken;
    }
}
