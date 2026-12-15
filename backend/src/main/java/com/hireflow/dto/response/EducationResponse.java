package com.hireflow.dto.response;

import com.hireflow.entity.Education;

import java.time.LocalDate;

public record EducationResponse(
        Long id,
        String institution,
        String degree,
        String fieldOfStudy,
        LocalDate startDate,
        LocalDate endDate,
        String grade,
        String description
) {
    public static EducationResponse from(Education e) {
        return new EducationResponse(
                e.getId(), e.getInstitution(), e.getDegree(), e.getFieldOfStudy(),
                e.getStartDate(), e.getEndDate(), e.getGrade(), e.getDescription()
        );
    }
}
