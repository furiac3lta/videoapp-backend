package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.DriveFolderImportRequest;
import com.videoapp.backend.application.dto.course.DriveFolderImportResponse;

public interface CreateCourseFromDriveFolderUseCase {

    DriveFolderImportResponse execute(DriveFolderImportRequest request, Long actorId, String requesterEmail);
}
