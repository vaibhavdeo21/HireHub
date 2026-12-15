package com.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecruiterProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 150)
        String fullName,

        @Size(max = 30)
        String phone,

        @Size(max = 150)
        String jobTitle,

        @Size(max = 120)
        String department
) {
}
