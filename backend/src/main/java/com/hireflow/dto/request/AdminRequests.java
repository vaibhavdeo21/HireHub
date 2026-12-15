package com.hireflow.dto.request;

import com.hireflow.enums.ReportStatus;
import com.hireflow.enums.UserStatus;
import com.hireflow.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AdminRequests {
    private AdminRequests() {
    }

    public record UserStatusUpdate(@NotNull UserStatus status) {
    }

    public record CompanyVerificationUpdate(@NotNull VerificationStatus verificationStatus) {
    }

    public record ReportResolutionUpdate(
            @NotNull ReportStatus status,
            @Size(max = 1000) String resolutionNote
    ) {
    }

    public record SettingUpdate(@NotBlank @Size(max = 500) String value) {
    }
}
