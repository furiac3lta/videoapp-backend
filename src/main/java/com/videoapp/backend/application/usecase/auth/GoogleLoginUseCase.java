package com.videoapp.backend.application.usecase.auth;

import com.videoapp.backend.application.dto.auth.AuthResponse;
import com.videoapp.backend.application.dto.auth.GoogleAuthRequest;

public interface GoogleLoginUseCase {

    AuthResponse execute(GoogleAuthRequest request);
}
