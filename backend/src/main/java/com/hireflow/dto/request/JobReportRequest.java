package com.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobReportRequest(
        @NotBlank(message = "Reason is required")
        @Size(max = 120)
        String reason,

        @Size(max = 2000)
        String details
) {
}
