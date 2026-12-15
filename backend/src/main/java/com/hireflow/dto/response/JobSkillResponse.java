package com.hireflow.dto.response;

import com.hireflow.entity.JobSkill;

public record JobSkillResponse(
        Long skillId,
        String skillName,
        boolean required
) {
    public static JobSkillResponse from(JobSkill js) {
        return new JobSkillResponse(js.getSkill().getId(), js.getSkill().getName(), js.isRequired());
    }
}
