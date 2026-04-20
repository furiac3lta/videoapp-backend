package com.videoapp.backend.infrastructure.rest.controller;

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
import com.videoapp.backend.application.usecase.course.ListCourseVideosUseCase;
import com.videoapp.backend.application.usecase.course.ListCoursesUseCase;
import com.videoapp.backend.application.usecase.course.UpdateCourseStatusUseCase;
import com.videoapp.backend.application.usecase.course.UpdateCourseUseCase;
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CreateCourseUseCase createCourseUseCase;
    private final CreateCourseFromDriveFolderUseCase createCourseFromDriveFolderUseCase;
    private final ListCoursesUseCase listCoursesUseCase;
    private final ListCourseVideosUseCase listCourseVideosUseCase;
    private final ImportDriveFolderUseCase importDriveFolderUseCase;
    private final UpdateCourseStatusUseCase updateCourseStatusUseCase;
    private final UpdateCourseUseCase updateCourseUseCase;
    private final UserRepositoryPort userRepository;

    public CourseController(
            CreateCourseUseCase createCourseUseCase,
            CreateCourseFromDriveFolderUseCase createCourseFromDriveFolderUseCase,
            ListCoursesUseCase listCoursesUseCase,
            ListCourseVideosUseCase listCourseVideosUseCase,
            ImportDriveFolderUseCase importDriveFolderUseCase,
            UpdateCourseStatusUseCase updateCourseStatusUseCase,
            UpdateCourseUseCase updateCourseUseCase,
            UserRepositoryPort userRepository
    ) {
        this.createCourseUseCase = createCourseUseCase;
        this.createCourseFromDriveFolderUseCase = createCourseFromDriveFolderUseCase;
        this.listCoursesUseCase = listCoursesUseCase;
        this.listCourseVideosUseCase = listCourseVideosUseCase;
        this.importDriveFolderUseCase = importDriveFolderUseCase;
        this.updateCourseStatusUseCase = updateCourseStatusUseCase;
        this.updateCourseUseCase = updateCourseUseCase;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAll(Authentication authentication) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(listCoursesUseCase.execute(activeOnly));
    }

    @GetMapping("/{id}/videos")
    public ResponseEntity<PagedResponse<VideoResponse>> getVideosByCourse(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            Authentication authentication
    ) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(listCourseVideosUseCase.execute(id, page, size, activeOnly));
    }

    @PostMapping
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createCourseUseCase.execute(request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<CourseResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody CourseStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(updateCourseStatusUseCase.execute(id, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CourseUpdateRequest request
    ) {
        return ResponseEntity.ok(updateCourseUseCase.execute(id, request));
    }

    @PostMapping("/import-drive-folder")
    public ResponseEntity<DriveFolderImportResponse> createFromFolder(
            @Valid @RequestBody DriveFolderImportRequest request,
            Authentication authentication
    ) {
        String requesterEmail = authentication.getName();
        Long actorId = userRepository.findByEmail(requesterEmail).orElseThrow().id();
        return ResponseEntity.status(HttpStatus.CREATED).body(createCourseFromDriveFolderUseCase.execute(request, actorId, requesterEmail));
    }

    @PostMapping("/{id}/import-drive-folder")
    public ResponseEntity<DriveFolderImportResponse> importFolder(
            @PathVariable Long id,
            @Valid @RequestBody DriveFolderImportRequest request,
            Authentication authentication
    ) {
        String requesterEmail = authentication.getName();
        Long actorId = userRepository.findByEmail(requesterEmail).orElseThrow().id();
        return ResponseEntity.ok(importDriveFolderUseCase.execute(id, request, actorId, requesterEmail));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals(RoleType.ROLE_ADMIN.name()));
    }
}
