package com.hireflow.dto.response;

import com.hireflow.entity.Job;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.WorkMode;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record JobDetailResponse(
        Long id,
        String title,
        String description,
        String requirements,
        String location,
        WorkMode workMode,
        EmploymentType employmentType,
        ExperienceLevel experienceLevel,
        Integer minExperienceYears,
        Integer maxExperienceYears,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String currency,
        JobStatus status,
        LocalDate closingDate,
        Instant createdAt,
        Instant updatedAt,
        CompanyResponse company,
        JobCategoryResponse category,
        List<JobSkillResponse> skills,
        boolean savedByCurrentCandidate,
        boolean appliedByCurrentCandidate
) {
    public static JobDetailResponse of(
            Job job,
            List<JobSkillResponse> skills,
            boolean saved,
            boolean applied) {
        return new JobDetailResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getRequirements(),
                job.getLocation(),
                job.getWorkMode(),
                job.getEmploymentType(),
                job.getExperienceLevel(),
                job.getMinExperienceYears(),
                job.getMaxExperienceYears(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getCurrency(),
                job.getStatus(),
                job.getClosingDate(),
                job.getCreatedAt(),
                job.getUpdatedAt(),
                CompanyResponse.from(job.getCompany()),
                job.getCategory() != null ? JobCategoryResponse.from(job.getCategory()) : null,
                skills,
                saved,
                applied
        );
    }
}
