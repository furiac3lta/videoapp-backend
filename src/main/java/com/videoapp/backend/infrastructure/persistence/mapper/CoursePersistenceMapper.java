package com.videoapp.backend.infrastructure.persistence.mapper;

import com.videoapp.backend.domain.model.Course;
import com.videoapp.backend.infrastructure.persistence.entity.CourseJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CoursePersistenceMapper {

    public Course toDomain(CourseJpaEntity entity) {
        return new Course(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getGoogleDriveFolderUrl(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public CourseJpaEntity toEntity(Course course) {
        CourseJpaEntity entity = new CourseJpaEntity();
        entity.setId(course.id());
        entity.setName(course.name());
        entity.setDescription(course.description());
        entity.setGoogleDriveFolderUrl(course.googleDriveFolderUrl());
        entity.setActive(course.active());
        entity.setCreatedAt(course.createdAt());
        entity.setUpdatedAt(course.updatedAt());
        return entity;
    }
}
