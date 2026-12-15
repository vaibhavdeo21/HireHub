package com.hireflow.dto.response;

import com.hireflow.entity.User;
import com.hireflow.enums.Role;
import com.hireflow.enums.UserStatus;

import java.time.Instant;

public record UserSummaryResponse(
        Long id,
        String email,
        String fullName,
        String phone,
        String profilePictureUrl,
        Role role,
        UserStatus status,
        Instant lastLoginAt,
        Instant createdAt
) {
    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getProfilePictureUrl(),
                user.getRole(),
                user.getStatus(),
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }
}
