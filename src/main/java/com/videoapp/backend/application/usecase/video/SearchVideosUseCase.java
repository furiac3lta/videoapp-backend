package com.videoapp.backend.application.usecase.video;

import com.videoapp.backend.application.dto.video.PagedResponse;
import com.videoapp.backend.application.dto.video.VideoResponse;

public interface SearchVideosUseCase {

    PagedResponse<VideoResponse> byTitle(String title, int page, int size, boolean activeOnly);

    PagedResponse<VideoResponse> byCategory(String category, int page, int size, boolean activeOnly);
}
