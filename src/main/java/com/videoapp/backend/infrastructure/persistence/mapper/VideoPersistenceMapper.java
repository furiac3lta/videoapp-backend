package com.videoapp.backend.infrastructure.persistence.mapper;

import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.infrastructure.persistence.entity.CourseJpaEntity;
import com.videoapp.backend.infrastructure.persistence.entity.VideoJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class VideoPersistenceMapper {

    public Video toDomain(VideoJpaEntity entity) {
        return new Video(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getGoogleDriveUrl(),
                entity.getThumbnailUrl(),
                entity.getCategory(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy(),
                entity.getCourse() == null ? null : entity.getCourse().getId(),
                entity.getCourse() == null ? null : entity.getCourse().getName()
        );
    }

    public VideoJpaEntity toEntity(Video video) {
        VideoJpaEntity entity = new VideoJpaEntity();
        entity.setId(video.id());
        entity.setTitle(video.title());
        entity.setDescription(video.description());
        entity.setGoogleDriveUrl(video.googleDriveUrl());
        entity.setThumbnailUrl(video.thumbnailUrl());
        entity.setCategory(video.category());
        entity.setActive(video.active());
        entity.setCreatedAt(video.createdAt());
        entity.setUpdatedAt(video.updatedAt());
        entity.setCreatedBy(video.createdBy());
        if (video.courseId() != null) {
            CourseJpaEntity course = new CourseJpaEntity();
            course.setId(video.courseId());
            course.setName(video.courseName());
            entity.setCourse(course);
        }
        return entity;
    }
}
