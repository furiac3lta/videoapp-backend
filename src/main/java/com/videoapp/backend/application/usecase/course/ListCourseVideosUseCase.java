package com.videoapp.backend.application.usecase.course;

import com.videoapp.backend.application.dto.video.PagedResponse;
import com.videoapp.backend.application.dto.video.VideoResponse;

public interface ListCourseVideosUseCase {

    PagedResponse<VideoResponse> execute(Long courseId, int page, int size, boolean activeOnly);
}
