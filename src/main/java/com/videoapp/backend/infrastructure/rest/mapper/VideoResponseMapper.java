package com.videoapp.backend.infrastructure.rest.mapper;

import com.videoapp.backend.application.dto.video.VideoResponse;
import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.infrastructure.util.GoogleDriveUrlHelper;
import org.springframework.stereotype.Component;

@Component
public class VideoResponseMapper {

    public VideoResponse toResponse(Video video) {
        return new VideoResponse(
                video.id(),
                video.title(),
                video.description(),
                video.googleDriveUrl(),
                GoogleDriveUrlHelper.toEmbedUrl(video.googleDriveUrl()),
                video.thumbnailUrl(),
                video.category(),
                video.courseId(),
                video.courseName(),
                video.active(),
                video.createdAt(),
                video.updatedAt()
        );
    }
}
