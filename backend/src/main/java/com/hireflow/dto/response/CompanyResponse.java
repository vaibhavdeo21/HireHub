package com.hireflow.dto.response;

import com.hireflow.entity.Company;
import com.hireflow.enums.VerificationStatus;

import java.time.Instant;

public record CompanyResponse(
        Long id,
        String name,
        String slug,
        String description,
        String logoUrl,
        String website,
        String industry,
        String companySize,
        String location,
        VerificationStatus verificationStatus,
        Instant verifiedAt,
        Instant createdAt
) {
    public static CompanyResponse from(Company c) {
        return new CompanyResponse(
                c.getId(), c.getName(), c.getSlug(), c.getDescription(),
                c.getLogoUrl(), c.getWebsite(), c.getIndustry(), c.getCompanySize(),
                c.getLocation(), c.getVerificationStatus(), c.getVerifiedAt(), c.getCreatedAt()
        );
    }
}
