package com.videoapp.backend.domain.port;

import com.videoapp.backend.domain.model.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface VideoRepositoryPort {

    Video save(Video video);

    Page<Video> findAll(Pageable pageable, boolean activeOnly);

    Optional<Video> findById(Long id);

    Optional<Video> findById(Long id, boolean activeOnly);

    Page<Video> searchByTitle(String title, Pageable pageable, boolean activeOnly);

    Page<Video> findByCategory(String category, Pageable pageable, boolean activeOnly);

    Page<Video> findByCourseId(Long courseId, Pageable pageable, boolean activeOnly);

    List<Video> findByCourseId(Long courseId);

    long countByCourseId(Long courseId, boolean activeOnly);

    Optional<Video> findLatestByCourseId(Long courseId, boolean activeOnly);

    void deleteById(Long id);
}
