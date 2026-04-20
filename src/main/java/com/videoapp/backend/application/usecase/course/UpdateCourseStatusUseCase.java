package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.CourseResponse;
import com.videoapp.backend.application.dto.course.CourseStatusUpdateRequest;

public interface UpdateCourseStatusUseCase {

    CourseResponse execute(Long id, CourseStatusUpdateRequest request);
}
