package com.hireflow.dto.response;

import com.hireflow.entity.CandidateProfile;
import com.hireflow.entity.User;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.WorkMode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CandidateProfileResponse(
        Long id,
        Long userId,
        String email,
        String fullName,
        String phone,
        String profilePictureUrl,
        String headline,
        String summary,
        String location,
        Integer yearsOfExperience,
        WorkMode preferredWorkMode,
        EmploymentType preferredEmploymentType,
        BigDecimal expectedSalary,
        boolean openToWork,
        Instant updatedAt,
        List<EducationResponse> educations,
        List<ExperienceResponse> experiences,
        List<CertificationResponse> certifications,
        List<CandidateSkillResponse> skills,
        List<ResumeResponse> resumes
) {
    public static CandidateProfileResponse of(
            CandidateProfile profile,
            List<EducationResponse> educations,
            List<ExperienceResponse> experiences,
            List<CertificationResponse> certifications,
            List<CandidateSkillResponse> skills,
            List<ResumeResponse> resumes) {
        User u = profile.getUser();
        return new CandidateProfileResponse(
                profile.getId(),
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                u.getProfilePictureUrl(),
                profile.getHeadline(),
                profile.getSummary(),
                profile.getLocation(),
                profile.getYearsOfExperience(),
                profile.getPreferredWorkMode(),
                profile.getPreferredEmploymentType(),
                profile.getExpectedSalary(),
                profile.isOpenToWork(),
                profile.getUpdatedAt(),
                educations,
                experiences,
                certifications,
                skills,
                resumes
        );
    }
}
