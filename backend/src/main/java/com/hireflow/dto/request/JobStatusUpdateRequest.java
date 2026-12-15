package com.hireflow.dto.request;

import com.hireflow.enums.JobStatus;
import jakarta.validation.constraints.NotNull;

public record JobStatusUpdateRequest(
        @NotNull(message = "Job status is required")
        JobStatus status
) {
}
