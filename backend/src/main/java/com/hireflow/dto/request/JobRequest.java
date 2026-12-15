package com.hireflow.dto.request;

import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.WorkMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record JobRequest(
        @NotBlank(message = "Job title is required")
        @Size(min = 3, max = 200)
        String title,

        @NotBlank(message = "Job description is required")
        @Size(min = 20, max = 15000)
        String description,

        @Size(max = 10000)
        String requirements,

        @NotBlank(message = "Location is required")
        @Size(max = 150)
        String location,

        @NotNull(message = "Work mode is required")
        WorkMode workMode,

        @NotNull(message = "Employment type is required")
        EmploymentType employmentType,

        @NotNull(message = "Experience level is required")
        ExperienceLevel experienceLevel,

        @Min(0)
        @Max(50)
        Integer minExperienceYears,

        @Min(0)
        @Max(60)
        Integer maxExperienceYears,

        @DecimalMin("0.00")
        BigDecimal salaryMin,

        @DecimalMin("0.00")
        BigDecimal salaryMax,

        @Size(max = 10)
        String currency,

        Long categoryId,

        LocalDate closingDate,

        JobStatus status,

        @Valid
        List<JobSkillItem> skills
) {
    public record JobSkillItem(
            @NotBlank(message = "Skill name is required")
            @Size(max = 100)
            String skillName,
            boolean required
    ) {
    }
}
