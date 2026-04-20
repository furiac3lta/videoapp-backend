package com.videoapp.backend.application.service;

import com.videoapp.backend.application.dto.auth.AuthResponse;
import com.videoapp.backend.application.dto.auth.GoogleAuthRequest;
import com.videoapp.backend.application.dto.auth.LoginRequest;
import com.videoapp.backend.application.dto.auth.RegisterRequest;
import com.videoapp.backend.application.usecase.auth.GoogleLoginUseCase;
import com.videoapp.backend.application.usecase.auth.LoginUseCase;
import com.videoapp.backend.application.usecase.auth.RegisterUserUseCase;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.exception.UnauthorizedException;
import com.videoapp.backend.domain.model.Role;
import com.videoapp.backend.domain.model.RoleType;
import com.videoapp.backend.domain.model.User;
import com.videoapp.backend.domain.port.GoogleIdentityPort;
import com.videoapp.backend.domain.port.PasswordEncoderPort;
import com.videoapp.backend.domain.port.RoleRepositoryPort;
import com.videoapp.backend.domain.port.TokenProviderPort;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthApplicationService implements RegisterUserUseCase, LoginUseCase, GoogleLoginUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;
    private final GoogleIdentityPort googleIdentityPort;

    public AuthApplicationService(
            UserRepositoryPort userRepository,
            RoleRepositoryPort roleRepository,
            PasswordEncoderPort passwordEncoder,
            TokenProviderPort tokenProvider,
            GoogleIdentityPort googleIdentityPort
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.googleIdentityPort = googleIdentityPort;
    }

    @Override
    public AuthResponse execute(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new DomainException("Email is already in use");
        }

        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new DomainException("Default user role is not configured"));

        User savedUser = userRepository.save(new User(
                null,
                request.fullName().trim(),
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                userRole,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        ));

        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse execute(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!user.active()) {
            throw new UnauthorizedException("User is inactive");
        }

        if (!passwordEncoder.matches(request.password(), user.password())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return buildAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse execute(GoogleAuthRequest request) {
        var googleUser = googleIdentityPort.verify(request.idToken());

        User user = userRepository.findByEmail(googleUser.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Tu cuenta de Google no está autorizada en IrmaosVideo"));

        if (!user.active()) {
            throw new UnauthorizedException("Tu usuario está inactivo");
        }

        User syncedUser = userRepository.save(new User(
                user.id(),
                googleUser.fullName(),
                user.email(),
                user.password(),
                user.role(),
                true,
                user.createdAt(),
                LocalDateTime.now()
        ));

        return buildAuthResponse(syncedUser);
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
                tokenProvider.generateAccessToken(user),
                "Bearer",
                user.id(),
                user.fullName(),
                user.email(),
                user.role().name().name()
        );
    }
}
