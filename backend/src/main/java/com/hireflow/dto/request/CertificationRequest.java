package com.hireflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CertificationRequest(
        @NotBlank(message = "Certification name is required")
        @Size(max = 200)
        String name,

        @NotBlank(message = "Issuing organization is required")
        @Size(max = 200)
        String issuingOrganization,

        LocalDate issueDate,

        LocalDate expiryDate,

        @Size(max = 120)
        String credentialId,

        @Size(max = 500)
        String credentialUrl
) {
}
