package com.videoapp.backend.application.usecase.video;

import com.videoapp.backend.application.dto.video.VideoCreateRequest;
import com.videoapp.backend.application.dto.video.VideoResponse;

public interface CreateVideoUseCase {

    VideoResponse execute(VideoCreateRequest request, Long actorId);
}
