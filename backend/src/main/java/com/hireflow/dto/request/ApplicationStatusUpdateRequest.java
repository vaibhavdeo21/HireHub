package com.hireflow.dto.request;

import com.hireflow.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationStatusUpdateRequest(
        @NotNull(message = "Target status is required")
        ApplicationStatus status,

        @Size(max = 2000)
        String comment
) {
}
