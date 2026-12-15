package com.hireflow.dto.response;

import com.hireflow.entity.Experience;

import java.time.LocalDate;

public record ExperienceResponse(
        Long id,
        String companyName,
        String jobTitle,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        boolean current,
        String description
) {
    public static ExperienceResponse from(Experience ex) {
        return new ExperienceResponse(
                ex.getId(), ex.getCompanyName(), ex.getJobTitle(), ex.getLocation(),
                ex.getStartDate(), ex.getEndDate(), ex.isCurrent(), ex.getDescription()
        );
    }
}
