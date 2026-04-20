package com.videoapp.backend.application.usecase.auth;

import com.videoapp.backend.application.dto.auth.AuthResponse;
import com.videoapp.backend.application.dto.auth.LoginRequest;

public interface LoginUseCase {

    AuthResponse execute(LoginRequest request);
}
