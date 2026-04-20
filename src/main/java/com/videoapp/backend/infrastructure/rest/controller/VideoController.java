package com.videoapp.backend.infrastructure.rest.controller;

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
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final CreateVideoUseCase createVideoUseCase;
    private final UpdateVideoUseCase updateVideoUseCase;
    private final DeleteVideoUseCase deleteVideoUseCase;
    private final GetVideoByIdUseCase getVideoByIdUseCase;
    private final ListVideosUseCase listVideosUseCase;
    private final SearchVideosUseCase searchVideosUseCase;
    private final UserRepositoryPort userRepository;

    public VideoController(
            CreateVideoUseCase createVideoUseCase,
            UpdateVideoUseCase updateVideoUseCase,
            DeleteVideoUseCase deleteVideoUseCase,
            GetVideoByIdUseCase getVideoByIdUseCase,
            ListVideosUseCase listVideosUseCase,
            SearchVideosUseCase searchVideosUseCase,
            UserRepositoryPort userRepository
    ) {
        this.createVideoUseCase = createVideoUseCase;
        this.updateVideoUseCase = updateVideoUseCase;
        this.deleteVideoUseCase = deleteVideoUseCase;
        this.getVideoByIdUseCase = getVideoByIdUseCase;
        this.listVideosUseCase = listVideosUseCase;
        this.searchVideosUseCase = searchVideosUseCase;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<VideoResponse>> getAll(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(listVideosUseCase.execute(page, size, activeOnly));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getById(@PathVariable Long id, Authentication authentication) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(getVideoByIdUseCase.execute(id, activeOnly));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<VideoResponse>> searchByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(searchVideosUseCase.byTitle(title, page, size, activeOnly));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<PagedResponse<VideoResponse>> getByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        boolean activeOnly = !isAdmin(authentication);
        return ResponseEntity.ok(searchVideosUseCase.byCategory(category, page, size, activeOnly));
    }

    @PostMapping
    public ResponseEntity<VideoResponse> create(
            @Valid @RequestBody VideoCreateRequest request,
            Authentication authentication
    ) {
        Long actorId = userRepository.findByEmail(authentication.getName())
                .orElseThrow()
                .id();
        return ResponseEntity.status(HttpStatus.CREATED).body(createVideoUseCase.execute(request, actorId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VideoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody VideoUpdateRequest request
    ) {
        return ResponseEntity.ok(updateVideoUseCase.execute(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteVideoUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals(RoleType.ROLE_ADMIN.name()));
    }
}
