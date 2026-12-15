package com.hireflow.dto.request;

import com.hireflow.enums.SkillProficiency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CandidateSkillRequest(
        @NotBlank(message = "Skill name is required")
        @Size(max = 100)
        String skillName,

        SkillProficiency proficiencyLevel,

        @Min(0)
        @Max(50)
        Integer yearsOfExperience
) {
}
