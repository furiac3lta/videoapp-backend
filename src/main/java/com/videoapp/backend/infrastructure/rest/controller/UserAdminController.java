package com.videoapp.backend.infrastructure.rest.controller;

import com.videoapp.backend.application.dto.user.UserCreateRequest;
import com.videoapp.backend.application.dto.user.UserResponse;
import com.videoapp.backend.application.dto.user.UserStatusUpdateRequest;
import com.videoapp.backend.application.usecase.user.CreateAuthorizedUserUseCase;
import com.videoapp.backend.application.usecase.user.ListAuthorizedUsersUseCase;
import com.videoapp.backend.application.usecase.user.UpdateUserStatusUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserAdminController {

    private final ListAuthorizedUsersUseCase listAuthorizedUsersUseCase;
    private final CreateAuthorizedUserUseCase createAuthorizedUserUseCase;
    private final UpdateUserStatusUseCase updateUserStatusUseCase;

    public UserAdminController(
            ListAuthorizedUsersUseCase listAuthorizedUsersUseCase,
            CreateAuthorizedUserUseCase createAuthorizedUserUseCase,
            UpdateUserStatusUseCase updateUserStatusUseCase
    ) {
        this.listAuthorizedUsersUseCase = listAuthorizedUsersUseCase;
        this.createAuthorizedUserUseCase = createAuthorizedUserUseCase;
        this.updateUserStatusUseCase = updateUserStatusUseCase;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(listAuthorizedUsersUseCase.execute());
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createAuthorizedUserUseCase.execute(request));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(updateUserStatusUseCase.execute(id, request));
    }
}
