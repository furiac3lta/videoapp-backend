package com.videoapp.backend.application.usecase.video;

import com.videoapp.backend.application.dto.video.PagedResponse;
import com.videoapp.backend.application.dto.video.VideoResponse;

public interface ListVideosUseCase {

    PagedResponse<VideoResponse> execute(int page, int size, boolean activeOnly);
}
