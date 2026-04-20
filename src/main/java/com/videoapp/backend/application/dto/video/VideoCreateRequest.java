package com.videoapp.backend.application.dto.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VideoCreateRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 160, message = "Title must have at most 160 characters")
        String title,
        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must have at most 1000 characters")
        String description,
        @NotBlank(message = "Google Drive URL is required")
        String googleDriveUrl,
        @NotBlank(message = "Thumbnail URL is required")
        String thumbnailUrl,
        @NotBlank(message = "Category is required")
        @Size(max = 80, message = "Category must have at most 80 characters")
        String category,
        @NotNull(message = "Course is required")
        Long courseId,
        @NotNull(message = "isActive is required")
        Boolean isActive
) {
}
