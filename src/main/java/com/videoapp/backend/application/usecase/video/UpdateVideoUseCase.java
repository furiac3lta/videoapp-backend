package com.videoapp.backend.application.usecase.video;

import com.videoapp.backend.application.dto.video.VideoResponse;
import com.videoapp.backend.application.dto.video.VideoUpdateRequest;

public interface UpdateVideoUseCase {

    VideoResponse execute(Long id, VideoUpdateRequest request);
}
