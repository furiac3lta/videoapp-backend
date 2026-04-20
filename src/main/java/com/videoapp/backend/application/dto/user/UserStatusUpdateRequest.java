package com.videoapp.backend.application.dto.user;

import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
