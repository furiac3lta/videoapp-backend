package com.videoapp.backend.application.service;

import com.videoapp.backend.application.dto.user.UserCreateRequest;
import com.videoapp.backend.application.dto.user.UserResponse;
import com.videoapp.backend.application.dto.user.UserStatusUpdateRequest;
import com.videoapp.backend.application.usecase.user.CreateAuthorizedUserUseCase;
import com.videoapp.backend.application.usecase.user.ListAuthorizedUsersUseCase;
import com.videoapp.backend.application.usecase.user.UpdateUserStatusUseCase;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.exception.ResourceNotFoundException;
import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.model.User;
import com.videoapp.backend.domain.port.PasswordEncoderPort;
import com.videoapp.backend.domain.port.RoleRepositoryPort;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserAdministrationService implements CreateAuthorizedUserUseCase, ListAuthorizedUsersUseCase, UpdateUserStatusUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoderPort passwordEncoder;

    public UserAdministrationService(
            UserRepositoryPort userRepository,
            RoleRepositoryPort roleRepository,
            PasswordEncoderPort passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse execute(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new DomainException("Ya existe un usuario con ese email");
        }

        RoleType roleType = parseRole(request.role());
        Role role = roleRepository.findByName(roleType)
                .orElseThrow(() -> new DomainException("El rol solicitado no existe"));

        User user = userRepository.save(new User(
                null,
                request.fullName().trim(),
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(UUID.randomUUID().toString()),
                role,
                Boolean.TRUE.equals(request.active()),
                LocalDateTime.now(),
                LocalDateTime.now()
        ));

        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> execute() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public UserResponse execute(Long id, UserStatusUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));

        User updated = userRepository.save(new User(
                user.id(),
                user.fullName(),
                user.email(),
                user.password(),
                user.role(),
                Boolean.TRUE.equals(request.active()),
                user.createdAt(),
                LocalDateTime.now()
        ));

        return toResponse(updated);
    }

    private RoleType parseRole(String rawRole) {
        try {
            return RoleType.valueOf(rawRole.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new DomainException("Rol inválido. Usá ROLE_ADMIN o ROLE_USER");
        }
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.id(),
                user.fullName(),
                user.email(),
                user.role().name().name(),
                user.active(),
                user.createdAt(),
                user.updatedAt()
        );
    }
}
