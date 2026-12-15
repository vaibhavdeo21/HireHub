package com.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyRequest(
        @NotBlank(message = "Company name is required")
        @Size(min = 2, max = 200)
        String name,

        @Size(max = 4000)
        String description,

        @Size(max = 300)
        String website,

        @Size(max = 120)
        String industry,

        @Size(max = 50)
        String companySize,

        @Size(max = 150)
        String location
) {
}
