package com.videoapp.backend.domain.model;

import java.time.LocalDateTime;

public record User(
        Long id,
        String fullName,
        String email,
        String password,
        Role role,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public boolean hasRole(RoleType roleType) {
        return role != null && role.name() == roleType;
    }
}
