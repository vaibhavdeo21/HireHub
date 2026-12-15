package com.hireflow.dto.response;

import com.hireflow.entity.CandidateSkill;
import com.hireflow.enums.SkillProficiency;

public record CandidateSkillResponse(
        Long id,
        Long skillId,
        String skillName,
        SkillProficiency proficiencyLevel,
        Integer yearsOfExperience
) {
    public static CandidateSkillResponse from(CandidateSkill cs) {
        return new CandidateSkillResponse(
                cs.getId(),
                cs.getSkill().getId(),
                cs.getSkill().getName(),
                cs.getProficiencyLevel(),
                cs.getYearsOfExperience()
        );
    }
}
