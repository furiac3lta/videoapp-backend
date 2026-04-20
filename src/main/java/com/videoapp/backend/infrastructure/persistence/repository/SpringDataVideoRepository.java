package com.videoapp.backend.infrastructure.persistence.repository;

import com.videoapp.backend.infrastructure.persistence.entity.VideoJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataVideoRepository extends JpaRepository<VideoJpaEntity, Long> {

    Page<VideoJpaEntity> findByActive(boolean active, Pageable pageable);

    Page<VideoJpaEntity> findByActiveAndCourseActive(boolean active, boolean courseActive, Pageable pageable);

    Page<VideoJpaEntity> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<VideoJpaEntity> findByTitleContainingIgnoreCaseAndActive(String title, boolean active, Pageable pageable);

    Page<VideoJpaEntity> findByTitleContainingIgnoreCaseAndActiveAndCourseActive(
            String title,
            boolean active,
            boolean courseActive,
            Pageable pageable
    );

    Page<VideoJpaEntity> findByCategoryIgnoreCase(String category, Pageable pageable);

    Page<VideoJpaEntity> findByCategoryIgnoreCaseAndActive(String category, boolean active, Pageable pageable);

    Page<VideoJpaEntity> findByCategoryIgnoreCaseAndActiveAndCourseActive(
            String category,
            boolean active,
            boolean courseActive,
            Pageable pageable
    );

    Page<VideoJpaEntity> findByCourseId(Long courseId, Pageable pageable);

    List<VideoJpaEntity> findByCourseId(Long courseId);

    Page<VideoJpaEntity> findByCourseIdAndActiveAndCourseActive(Long courseId, boolean active, boolean courseActive, Pageable pageable);

    long countByCourseId(Long courseId);

    long countByCourseIdAndActiveAndCourseActive(Long courseId, boolean active, boolean courseActive);

    Optional<VideoJpaEntity> findTopByCourseIdOrderByCreatedAtDesc(Long courseId);

    Optional<VideoJpaEntity> findTopByCourseIdAndActiveAndCourseActiveOrderByCreatedAtDesc(Long courseId, boolean active, boolean courseActive);

    Optional<VideoJpaEntity> findByIdAndActive(Long id, boolean active);

    Optional<VideoJpaEntity> findByIdAndActiveAndCourseActive(Long id, boolean active, boolean courseActive);
}
