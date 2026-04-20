package com.videoapp.backend.application.service;

import com.videoapp.backend.application.dto.video.PagedResponse;
import com.videoapp.backend.application.dto.video.VideoCreateRequest;
import com.videoapp.backend.application.dto.video.VideoResponse;
import com.videoapp.backend.application.dto.video.VideoUpdateRequest;
import com.videoapp.backend.application.usecase.video.CreateVideoUseCase;
import com.videoapp.backend.application.usecase.video.DeleteVideoUseCase;
import com.videoapp.backend.application.usecase.video.GetVideoByIdUseCase;
import com.videoapp.backend.application.usecase.video.ListVideosUseCase;
import com.videoapp.backend.application.usecase.video.SearchVideosUseCase;
import com.videoapp.backend.application.usecase.video.UpdateVideoUseCase;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.exception.ResourceNotFoundException;
import com.videoapp.backend.domain.model.Course;
import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.domain.port.CourseRepositoryPort;
import com.videoapp.backend.domain.port.VideoRepositoryPort;
import com.videoapp.backend.infrastructure.rest.mapper.VideoResponseMapper;
import com.videoapp.backend.infrastructure.util.GoogleDriveUrlHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class VideoApplicationService implements
        CreateVideoUseCase,
        UpdateVideoUseCase,
        DeleteVideoUseCase,
        GetVideoByIdUseCase,
        ListVideosUseCase,
        SearchVideosUseCase {

    private final VideoRepositoryPort videoRepository;
    private final CourseRepositoryPort courseRepository;
    private final VideoResponseMapper videoResponseMapper;

    public VideoApplicationService(
            VideoRepositoryPort videoRepository,
            CourseRepositoryPort courseRepository,
            VideoResponseMapper videoResponseMapper
    ) {
        this.videoRepository = videoRepository;
        this.courseRepository = courseRepository;
        this.videoResponseMapper = videoResponseMapper;
    }

    @Override
    public VideoResponse execute(VideoCreateRequest request, Long actorId) {
        validateGoogleDriveUrl(request.googleDriveUrl());
        Course course = getCourse(request.courseId());

        Video video = new Video(
                null,
                request.title().trim(),
                request.description().trim(),
                request.googleDriveUrl().trim(),
                request.thumbnailUrl().trim(),
                request.category().trim(),
                Boolean.TRUE.equals(request.isActive()),
                LocalDateTime.now(),
                LocalDateTime.now(),
                actorId,
                course.id(),
                course.name()
        );

        return videoResponseMapper.toResponse(videoRepository.save(video));
    }

    @Override
    public VideoResponse execute(Long id, VideoUpdateRequest request) {
        validateGoogleDriveUrl(request.googleDriveUrl());
        Course course = getCourse(request.courseId());

        Video current = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id " + id));

        Video updated = new Video(
                current.id(),
                request.title().trim(),
                request.description().trim(),
                request.googleDriveUrl().trim(),
                request.thumbnailUrl().trim(),
                request.category().trim(),
                Boolean.TRUE.equals(request.isActive()),
                current.createdAt(),
                LocalDateTime.now(),
                current.createdBy(),
                course.id(),
                course.name()
        );

        return videoResponseMapper.toResponse(videoRepository.save(updated));
    }

    @Override
    public void execute(Long id) {
        videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id " + id));
        videoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public VideoResponse execute(Long id, boolean activeOnly) {
        Video video = videoRepository.findById(id, activeOnly)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id " + id));

        return videoResponseMapper.toResponse(video);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<VideoResponse> execute(int page, int size, boolean activeOnly) {
        Page<Video> videos = videoRepository.findAll(buildPageable(page, size), activeOnly);
        return mapPage(videos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<VideoResponse> byTitle(String title, int page, int size, boolean activeOnly) {
        Page<Video> videos = videoRepository.searchByTitle(title.trim(), buildPageable(page, size), activeOnly);
        return mapPage(videos);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<VideoResponse> byCategory(String category, int page, int size, boolean activeOnly) {
        Page<Video> videos = videoRepository.findByCategory(category.trim(), buildPageable(page, size), activeOnly);
        return mapPage(videos);
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private PagedResponse<VideoResponse> mapPage(Page<Video> page) {
        return new PagedResponse<>(
                page.map(videoResponseMapper::toResponse).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    private void validateGoogleDriveUrl(String googleDriveUrl) {
        if (GoogleDriveUrlHelper.extractFileId(googleDriveUrl).isEmpty()) {
            throw new DomainException("Google Drive URL is invalid or unsupported");
        }
    }

    private Course getCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));
    }
}
