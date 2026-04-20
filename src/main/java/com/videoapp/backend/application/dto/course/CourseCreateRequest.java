package com.videoapp.backend.application.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseCreateRequest(
        @NotBlank(message = "Course name is required")
        @Size(max = 120, message = "Course name must have at most 120 characters")
        String name,
        @NotBlank(message = "Course description is required")
        @Size(max = 1000, message = "Course description must have at most 1000 characters")
        String description,
        String googleDriveFolderUrl,
        Boolean isActive
) {
}
