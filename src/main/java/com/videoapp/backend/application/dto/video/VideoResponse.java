package com.videoapp.backend.application.dto.video;

import java.time.LocalDateTime;

public record VideoResponse(
        Long id,
        String title,
        String description,
        String googleDriveUrl,
        String embedUrl,
        String thumbnailUrl,
        String category,
        Long courseId,
        String courseName,
        boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
