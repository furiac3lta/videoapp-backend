package com.videoapp.backend.infrastructure.persistence.repository;

import com.videoapp.backend.infrastructure.persistence.entity.CourseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataCourseRepository extends JpaRepository<CourseJpaEntity, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<CourseJpaEntity> findByActive(boolean active);
}
