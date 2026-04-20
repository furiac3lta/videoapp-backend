package com.videoapp.backend.application.usecase.video;

import com.videoapp.backend.application.dto.video.VideoResponse;

public interface GetVideoByIdUseCase {

    VideoResponse execute(Long id, boolean activeOnly);
}
