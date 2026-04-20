package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.course.CourseResponse;

import java.util.List;

public interface ListCoursesUseCase {

    List<CourseResponse> execute(boolean activeOnly);
}
