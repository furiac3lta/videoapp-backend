package com.videoapp.backend.application.dto.course;

import jakarta.validation.constraints.NotNull;

public record CourseStatusUpdateRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
