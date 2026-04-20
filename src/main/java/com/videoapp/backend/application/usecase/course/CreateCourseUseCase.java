package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.CourseCreateRequest;
import com.videoapp.backend.application.dto.course.CourseResponse;

public interface CreateCourseUseCase {

    CourseResponse execute(CourseCreateRequest request);
}
