package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.DriveFolderImportRequest;
import com.videoapp.backend.application.dto.course.DriveFolderImportResponse;

public interface ImportDriveFolderUseCase {

    DriveFolderImportResponse execute(Long courseId, DriveFolderImportRequest request, Long actorId, String requesterEmail);
}
