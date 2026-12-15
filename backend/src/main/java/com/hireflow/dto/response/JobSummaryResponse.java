package com.hireflow.dto.response;

import com.hireflow.entity.Job;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.VerificationStatus;
import com.hireflow.enums.WorkMode;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record JobSummaryResponse(
        Long id,
        String title,
        Long companyId,
        String companyName,
        String companyLogoUrl,
        boolean companyVerified,
        Long categoryId,
        String categoryName,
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
        List<JobSkillResponse> skills
) {
    public static JobSummaryResponse of(Job job, List<JobSkillResponse> skills) {
        return new JobSummaryResponse(
                job.getId(),
                job.getTitle(),
                job.getCompany().getId(),
                job.getCompany().getName(),
                job.getCompany().getLogoUrl(),
                job.getCompany().getVerificationStatus() == VerificationStatus.VERIFIED,
                job.getCategory() != null ? job.getCategory().getId() : null,
                job.getCategory() != null ? job.getCategory().getName() : null,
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
                skills
        );
    }
}
