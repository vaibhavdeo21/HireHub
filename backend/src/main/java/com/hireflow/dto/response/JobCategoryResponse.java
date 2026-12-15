package com.hireflow.dto.response;

import com.hireflow.entity.JobCategory;

public record JobCategoryResponse(
        Long id,
        String name,
        String slug,
        boolean active
) {
    public static JobCategoryResponse from(JobCategory c) {
        return new JobCategoryResponse(c.getId(), c.getName(), c.getSlug(), c.isActive());
    }
}
