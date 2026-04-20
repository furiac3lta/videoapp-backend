package com.videoapp.backend.domain.model;

public record GoogleUserInfo(
        String email,
        String fullName,
        boolean emailVerified
) {
}
