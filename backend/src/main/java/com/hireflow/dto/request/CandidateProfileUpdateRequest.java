package com.hireflow.dto.request;

import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.WorkMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CandidateProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 150)
        String fullName,

        @Size(max = 30)
        String phone,

        @Size(max = 200)
        String headline,

        @Size(max = 4000)
        String summary,

        @Size(max = 150)
        String location,

        @Min(0)
        @Max(60)
        Integer yearsOfExperience,

        WorkMode preferredWorkMode,

        EmploymentType preferredEmploymentType,

        @DecimalMin("0.00")
        BigDecimal expectedSalary,

        Boolean openToWork
) {
}
