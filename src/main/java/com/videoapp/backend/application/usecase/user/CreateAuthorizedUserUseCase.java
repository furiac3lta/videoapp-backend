package com.videoapp.backend.application.usecase.user;

import com.videoapp.backend.application.dto.user.UserCreateRequest;
import com.videoapp.backend.application.dto.user.UserResponse;

public interface CreateAuthorizedUserUseCase {

    UserResponse execute(UserCreateRequest request);
}
