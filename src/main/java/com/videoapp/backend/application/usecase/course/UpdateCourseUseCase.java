package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.CourseResponse;
import com.videoapp.backend.application.dto.course.CourseUpdateRequest;

public interface UpdateCourseUseCase {

    CourseResponse execute(Long id, CourseUpdateRequest request);
}
