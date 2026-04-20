package com.videoapp.backend.application.dto.course;

import java.time.LocalDateTime;

public record CourseResponse(
        Long id,
        String name,
        String description,
        String googleDriveFolderUrl,
        String coverThumbnailUrl,
        long videoCount,
        boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
