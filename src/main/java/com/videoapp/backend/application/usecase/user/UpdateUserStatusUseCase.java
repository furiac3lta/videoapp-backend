package com.videoapp.backend.application.usecase.user;

import com.videoapp.backend.application.dto.user.UserResponse;
import com.videoapp.backend.application.dto.user.UserStatusUpdateRequest;

public interface UpdateUserStatusUseCase {

    UserResponse execute(Long id, UserStatusUpdateRequest request);
}
