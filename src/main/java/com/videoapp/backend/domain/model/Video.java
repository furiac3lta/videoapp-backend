package com.videoapp.backend.domain.model;

import java.time.LocalDateTime;

public record Video(
        Long id,
        String title,
        String description,
        String googleDriveUrl,
        String thumbnailUrl,
        String category,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long createdBy,
        Long courseId,
        String courseName
) {
}
