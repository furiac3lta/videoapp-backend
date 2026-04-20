package com.videoapp.backend.application.usecase.user;

import com.videoapp.backend.application.dto.user.UserResponse;

import java.util.List;

public interface ListAuthorizedUsersUseCase {

    List<UserResponse> execute();
}
