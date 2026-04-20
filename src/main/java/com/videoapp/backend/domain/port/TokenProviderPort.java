package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.User;

public interface TokenProviderPort {

    String generateAccessToken(User user);

    String extractUsername(String token);

    boolean isTokenValid(String token, String username);
}
