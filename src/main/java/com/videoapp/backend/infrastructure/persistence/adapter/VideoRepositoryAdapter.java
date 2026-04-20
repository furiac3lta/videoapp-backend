package com.videoapp.backend.infrastructure.persistence.adapter;

import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.domain.port.VideoRepositoryPort;
import com.videoapp.backend.infrastructure.persistence.mapper.VideoPersistenceMapper;
import com.videoapp.backend.infrastructure.persistence.repository.SpringDataVideoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VideoRepositoryAdapter implements VideoRepositoryPort {

    private final SpringDataVideoRepository videoRepository;
    private final VideoPersistenceMapper videoMapper;

    public VideoRepositoryAdapter(SpringDataVideoRepository videoRepository, VideoPersistenceMapper videoMapper) {
        this.videoRepository = videoRepository;
        this.videoMapper = videoMapper;
    }

    @Override
    public Video save(Video video) {
        return videoMapper.toDomain(videoRepository.save(videoMapper.toEntity(video)));
    }

    @Override
    public Page<Video> findAll(Pageable pageable, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findByActiveAndCourseActive(true, true, pageable).map(videoMapper::toDomain);
        }
        return videoRepository.findAll(pageable).map(videoMapper::toDomain);
    }

    @Override
    public Optional<Video> findById(Long id) {
        return videoRepository.findById(id).map(videoMapper::toDomain);
    }

    @Override
    public Optional<Video> findById(Long id, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findByIdAndActiveAndCourseActive(id, true, true).map(videoMapper::toDomain);
        }
        return findById(id);
    }

    @Override
    public Page<Video> searchByTitle(String title, Pageable pageable, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findByTitleContainingIgnoreCaseAndActiveAndCourseActive(title, true, true, pageable)
                    .map(videoMapper::toDomain);
        }
        return videoRepository.findByTitleContainingIgnoreCase(title, pageable).map(videoMapper::toDomain);
    }

    @Override
    public Page<Video> findByCategory(String category, Pageable pageable, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findByCategoryIgnoreCaseAndActiveAndCourseActive(category, true, true, pageable)
                    .map(videoMapper::toDomain);
        }
        return videoRepository.findByCategoryIgnoreCase(category, pageable).map(videoMapper::toDomain);
    }

    @Override
    public Page<Video> findByCourseId(Long courseId, Pageable pageable, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findByCourseIdAndActiveAndCourseActive(courseId, true, true, pageable)
                    .map(videoMapper::toDomain);
        }
        return videoRepository.findByCourseId(courseId, pageable).map(videoMapper::toDomain);
    }

    @Override
    public List<Video> findByCourseId(Long courseId) {
        return videoRepository.findByCourseId(courseId).stream()
                .map(videoMapper::toDomain)
                .toList();
    }

    @Override
    public long countByCourseId(Long courseId, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.countByCourseIdAndActiveAndCourseActive(courseId, true, true);
        }
        return videoRepository.countByCourseId(courseId);
    }

    @Override
    public Optional<Video> findLatestByCourseId(Long courseId, boolean activeOnly) {
        if (activeOnly) {
            return videoRepository.findTopByCourseIdAndActiveAndCourseActiveOrderByCreatedAtDesc(courseId, true, true)
                    .map(videoMapper::toDomain);
        }
        return videoRepository.findTopByCourseIdOrderByCreatedAtDesc(courseId).map(videoMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        videoRepository.deleteById(id);
    }
}
