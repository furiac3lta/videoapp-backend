package com.videoapp.backend.infrastructure.security;

import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GoogleDriveTokenStore {

    private final Map<String, StoredToken> tokensByEmail = new ConcurrentHashMap<>();

    public void save(String email, OAuth2AccessToken accessToken) {
        if (email == null || email.isBlank() || accessToken == null) {
            return;
        }
        tokensByEmail.put(email.trim().toLowerCase(), new StoredToken(
                accessToken.getTokenValue(),
                accessToken.getExpiresAt()
        ));
    }

    public Optional<String> findValidToken(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        StoredToken token = tokensByEmail.get(email.trim().toLowerCase());
        if (token == null || token.expired()) {
            tokensByEmail.remove(email.trim().toLowerCase());
            return Optional.empty();
        }

        return Optional.of(token.value());
    }

    private record StoredToken(String value, Instant expiresAt) {
        boolean expired() {
            return expiresAt != null && expiresAt.minusSeconds(30).isBefore(Instant.now());
        }
    }
}
