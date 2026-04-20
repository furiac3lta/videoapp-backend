package com.videoapp.backend.application.service;

import com.videoapp.backend.application.dto.course.CourseCreateRequest;
import com.videoapp.backend.application.dto.course.CourseResponse;
import com.videoapp.backend.application.dto.course.CourseStatusUpdateRequest;
import com.videoapp.backend.application.dto.course.CourseUpdateRequest;
import com.videoapp.backend.application.dto.course.DriveFolderImportRequest;
import com.videoapp.backend.application.dto.course.DriveFolderImportResponse;
import com.videoapp.backend.application.dto.video.PagedResponse;
import com.videoapp.backend.application.dto.video.VideoResponse;
import com.videoapp.backend.application.usecase.course.CreateCourseUseCase;
import com.videoapp.backend.application.usecase.course.CreateCourseFromDriveFolderUseCase;
import com.videoapp.backend.application.usecase.course.ImportDriveFolderUseCase;
import com.videoapp.backend.application.usecase.course.ListCoursesUseCase;
import com.videoapp.backend.application.usecase.course.ListCourseVideosUseCase;
import com.videoapp.backend.application.usecase.course.UpdateCourseStatusUseCase;
import com.videoapp.backend.application.usecase.course.UpdateCourseUseCase;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.exception.ResourceNotFoundException;
import com.videoapp.backend.domain.model.Course;
import com.videoapp.backend.domain.model.DriveFolderContent;
import com.videoapp.backend.domain.model.DriveVideoFile;
import com.videoapp.backend.domain.model.Video;
import com.videoapp.backend.domain.port.CourseRepositoryPort;
import com.videoapp.backend.domain.port.DriveFolderImportPort;
import com.videoapp.backend.domain.port.VideoRepositoryPort;
import com.videoapp.backend.infrastructure.rest.mapper.VideoResponseMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CourseApplicationService implements
        CreateCourseUseCase,
        ListCoursesUseCase,
        ListCourseVideosUseCase,
        ImportDriveFolderUseCase,
        CreateCourseFromDriveFolderUseCase,
        UpdateCourseStatusUseCase,
        UpdateCourseUseCase {

    private final CourseRepositoryPort courseRepository;
    private final DriveFolderImportPort driveFolderImportPort;
    private final VideoRepositoryPort videoRepository;
    private final VideoResponseMapper videoResponseMapper;

    public CourseApplicationService(
            CourseRepositoryPort courseRepository,
            DriveFolderImportPort driveFolderImportPort,
            VideoRepositoryPort videoRepository,
            VideoResponseMapper videoResponseMapper
    ) {
        this.courseRepository = courseRepository;
        this.driveFolderImportPort = driveFolderImportPort;
        this.videoRepository = videoRepository;
        this.videoResponseMapper = videoResponseMapper;
    }

    @Override
    public CourseResponse execute(CourseCreateRequest request) {
        if (courseRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new DomainException("Course name is already in use");
        }

        Course course = courseRepository.save(new Course(
                null,
                request.name().trim(),
                request.description().trim(),
                request.googleDriveFolderUrl() == null ? null : request.googleDriveFolderUrl().trim(),
                request.isActive() == null || request.isActive(),
                LocalDateTime.now(),
                LocalDateTime.now()
        ));

        return toResponse(course, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> execute(boolean activeOnly) {
        return courseRepository.findAll(activeOnly).stream().map(course -> toResponse(course, activeOnly)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<VideoResponse> execute(Long courseId, int page, int size, boolean activeOnly) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id " + courseId));

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Video> videos = videoRepository.findByCourseId(courseId, pageable, activeOnly);

        return new PagedResponse<>(
                videos.map(videoResponseMapper::toResponse).getContent(),
                videos.getNumber(),
                videos.getSize(),
                videos.getTotalElements(),
                videos.getTotalPages(),
                videos.isFirst(),
                videos.isLast()
        );
    }

    @Override
    public CourseResponse execute(Long id, CourseStatusUpdateRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id " + id));

        Course updated = courseRepository.save(new Course(
                course.id(),
                course.name(),
                course.description(),
                course.googleDriveFolderUrl(),
                Boolean.TRUE.equals(request.active()),
                course.createdAt(),
                LocalDateTime.now()
        ));

        return toResponse(updated, false);
    }

    @Override
    public CourseResponse execute(Long id, CourseUpdateRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id " + id));

        String nextName = request.name().trim();
        if (!course.name().equalsIgnoreCase(nextName) && courseRepository.existsByNameIgnoreCase(nextName)) {
            throw new DomainException("Course name is already in use");
        }

        Course updatedCourse = courseRepository.save(new Course(
                course.id(),
                nextName,
                request.description().trim(),
                request.googleDriveFolderUrl() == null || request.googleDriveFolderUrl().isBlank()
                        ? null
                        : request.googleDriveFolderUrl().trim(),
                request.isActive() == null ? course.active() : request.isActive(),
                course.createdAt(),
                LocalDateTime.now()
        ));

        for (Video video : videoRepository.findByCourseId(course.id())) {
            String nextCategory = video.category();
            if (nextCategory == null || nextCategory.isBlank() || nextCategory.equalsIgnoreCase(course.name())) {
                nextCategory = nextName;
            }

            videoRepository.save(new Video(
                    video.id(),
                    video.title(),
                    video.description(),
                    video.googleDriveUrl(),
                    video.thumbnailUrl(),
                    nextCategory,
                    video.active(),
                    video.createdAt(),
                    LocalDateTime.now(),
                    video.createdBy(),
                    video.courseId(),
                    nextName
            ));
        }

        return toResponse(updatedCourse, false);
    }

    @Override
    public DriveFolderImportResponse execute(Long courseId, DriveFolderImportRequest request, Long actorId, String requesterEmail) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

        DriveFolderContent folderContent = driveFolderImportPort.getFolderContent(request.folderUrl().trim(), requesterEmail);
        List<DriveVideoFile> driveFiles = folderContent.files();
        if (driveFiles.isEmpty()) {
            throw new DomainException("No video files were found in the provided Google Drive folder");
        }

        String category = course.name();
        boolean active = request.isActive() == null || request.isActive();

        for (int index = 0; index < driveFiles.size(); index++) {
            DriveVideoFile file = driveFiles.get(index);
            videoRepository.save(new Video(
                null,
                buildImportedTitle(index + 1),
                "Imported automatically from Google Drive folder for course " + course.name(),
                file.webViewUrl(),
                file.thumbnailUrl() == null ? "" : file.thumbnailUrl(),
                category,
                active,
                LocalDateTime.now(),
                LocalDateTime.now(),
                actorId,
                course.id(),
                course.name()
            ));
        }

        courseRepository.save(new Course(
                course.id(),
                course.name(),
                course.description(),
                request.folderUrl().trim(),
                course.active(),
                course.createdAt(),
                LocalDateTime.now()
        ));

        return new DriveFolderImportResponse(course.id(), course.name(), driveFiles.size());
    }

    @Override
    public DriveFolderImportResponse execute(DriveFolderImportRequest request, Long actorId, String requesterEmail) {
        DriveFolderContent folderContent = driveFolderImportPort.getFolderContent(request.folderUrl().trim(), requesterEmail);
        if (folderContent.files().isEmpty()) {
            throw new DomainException("No se encontraron videos dentro de la carpeta de Google Drive");
        }

        String targetCourseName = request.courseName() == null || request.courseName().isBlank()
                ? folderContent.folderName().trim()
                : request.courseName().trim();

        if (courseRepository.existsByNameIgnoreCase(targetCourseName)) {
            throw new DomainException("Ya existe un curso con el nombre de esa carpeta");
        }

        Course course = courseRepository.save(new Course(
                null,
                targetCourseName,
                "Curso creado automáticamente desde la carpeta de Google Drive " + folderContent.folderName(),
                request.folderUrl().trim(),
                request.isActive() == null || request.isActive(),
                LocalDateTime.now(),
                LocalDateTime.now()
        ));

        String category = course.name();

        for (int index = 0; index < folderContent.files().size(); index++) {
            DriveVideoFile file = folderContent.files().get(index);
            videoRepository.save(new Video(
                null,
                buildImportedTitle(index + 1),
                "Importado automáticamente desde Google Drive para el curso " + course.name(),
                file.webViewUrl(),
                file.thumbnailUrl() == null ? "" : file.thumbnailUrl(),
                category,
                request.isActive() == null || request.isActive(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                actorId,
                course.id(),
                course.name()
            ));
        }

        return new DriveFolderImportResponse(course.id(), course.name(), folderContent.files().size());
    }

    private CourseResponse toResponse(Course course, boolean activeOnly) {
        long videoCount = videoRepository.countByCourseId(course.id(), activeOnly);
        String coverThumbnailUrl = videoRepository.findLatestByCourseId(course.id(), activeOnly)
                .map(video -> resolveCoverThumbnail(video.thumbnailUrl(), video.googleDriveUrl()))
                .orElse("");

        return new CourseResponse(
                course.id(),
                course.name(),
                course.description(),
                course.googleDriveFolderUrl(),
                coverThumbnailUrl,
                videoCount,
                course.active(),
                course.createdAt(),
                course.updatedAt()
        );
    }

    private String buildImportedTitle(int position) {
        return "Video %02d".formatted(position);
    }

    private String resolveCoverThumbnail(String thumbnailUrl, String googleDriveUrl) {
        if (thumbnailUrl != null && !thumbnailUrl.isBlank()) {
            return thumbnailUrl;
        }

        String fileId = extractGoogleDriveFileId(googleDriveUrl);
        return fileId.isBlank() ? "" : "https://drive.google.com/thumbnail?id=" + fileId + "&sz=w1000";
    }

    private String extractGoogleDriveFileId(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }

        java.util.regex.Matcher fileMatcher = java.util.regex.Pattern.compile("/d/([a-zA-Z0-9_-]+)").matcher(url);
        if (fileMatcher.find()) {
            return fileMatcher.group(1);
        }

        java.util.regex.Matcher openMatcher = java.util.regex.Pattern.compile("[?&]id=([a-zA-Z0-9_-]+)").matcher(url);
        if (openMatcher.find()) {
            return openMatcher.group(1);
        }

        return "";
    }
}
