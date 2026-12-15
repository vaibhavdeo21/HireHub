package com.hireflow.dto.response;

import com.hireflow.entity.Skill;

public record SkillResponse(
        Long id,
        String name,
        String normalizedName
) {
    public static SkillResponse from(Skill s) {
        return new SkillResponse(s.getId(), s.getName(), s.getNormalizedName());
    }
}
