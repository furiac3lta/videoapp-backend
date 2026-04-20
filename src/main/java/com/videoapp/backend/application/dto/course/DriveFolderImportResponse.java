package com.videoapp.backend.application.dto.course;

public record DriveFolderImportResponse(
        Long courseId,
        String courseName,
        int importedCount
) {
}
