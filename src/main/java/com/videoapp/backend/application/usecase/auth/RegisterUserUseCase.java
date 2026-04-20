package com.videoapp.backend.application.usecase.auth;

import com.videoapp.backend.application.dto.auth.AuthResponse;
import com.videoapp.backend.application.dto.auth.RegisterRequest;

public interface RegisterUserUseCase {

    AuthResponse execute(RegisterRequest request);
}
