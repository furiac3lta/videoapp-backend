package com.videoapp.backend.domain.model;

import java.time.LocalDateTime;

public record Course(
        Long id,
        String name,
        String description,
        String googleDriveFolderUrl,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
