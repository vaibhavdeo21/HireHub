package com.hireflow.dto.response;

import com.hireflow.entity.RecruiterProfile;
import com.hireflow.entity.User;

public record RecruiterProfileResponse(
        Long id,
        Long userId,
        String email,
        String fullName,
        String phone,
        String jobTitle,
        String department,
        boolean companyAdmin,
        CompanyResponse company
) {
    public static RecruiterProfileResponse from(RecruiterProfile rp) {
        User u = rp.getUser();
        return new RecruiterProfileResponse(
                rp.getId(),
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                rp.getJobTitle(),
                rp.getDepartment(),
                rp.isCompanyAdmin(),
                rp.getCompany() != null ? CompanyResponse.from(rp.getCompany()) : null
        );
    }
}
