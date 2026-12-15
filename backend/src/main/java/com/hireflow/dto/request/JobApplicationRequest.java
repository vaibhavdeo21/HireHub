package com.hireflow.dto.request;

import jakarta.validation.constraints.Size;

public record JobApplicationRequest(
        Long resumeId,

        @Size(max = 5000, message = "Cover letter must not exceed 5000 characters")
        String coverLetter
) {
}
