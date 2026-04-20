package com.videoapp.backend.application.dto.course;

import jakarta.validation.constraints.NotBlank;

public record DriveFolderImportRequest(
        @NotBlank(message = "Google Drive folder URL is required")
        String folderUrl,
        String courseName,
        Boolean isActive
) {
}
