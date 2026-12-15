package com.hireflow.dto.response;

import com.hireflow.entity.AuditLog;
import com.hireflow.entity.JobReport;
import com.hireflow.entity.PlatformSetting;
import com.hireflow.enums.ReportStatus;

import java.time.Instant;

public final class AdminResponses {
    private AdminResponses() {
    }

    public record DashboardStats(
            long totalUsers,
            long totalCandidates,
            long totalRecruiters,
            long suspendedUsers,
            long totalCompanies,
            long pendingCompanyVerifications,
            long openJobs,
            long totalApplications,
            long pendingReports
    ) {
    }

    public record JobReportItem(
            Long id,
            Long jobId,
            String jobTitle,
            String companyName,
            Long reportedByUserId,
            String reportedByEmail,
            String reason,
            String details,
            ReportStatus status,
            String resolutionNote,
            Instant createdAt,
            Instant reviewedAt
    ) {
        public static JobReportItem from(JobReport r) {
            return new JobReportItem(
                    r.getId(),
                    r.getJob().getId(),
                    r.getJob().getTitle(),
                    r.getJob().getCompany().getName(),
                    r.getReportedBy().getId(),
                    r.getReportedBy().getEmail(),
                    r.getReason(),
                    r.getDetails(),
                    r.getStatus(),
                    r.getResolutionNote(),
                    r.getCreatedAt(),
                    r.getReviewedAt()
            );
        }
    }

    public record AuditLogItem(
            Long id,
            Long actorUserId,
            String actorEmail,
            String action,
            String entityType,
            Long entityId,
            String ipAddress,
            String detailsJson,
            Instant createdAt
    ) {
        public static AuditLogItem from(AuditLog a) {
            return new AuditLogItem(
                    a.getId(),
                    a.getActor() != null ? a.getActor().getId() : null,
                    a.getActor() != null ? a.getActor().getEmail() : null,
                    a.getAction(),
                    a.getEntityType(),
                    a.getEntityId(),
                    a.getIpAddress(),
                    a.getDetailsJson(),
                    a.getCreatedAt()
            );
        }
    }

    public record PlatformSettingItem(
            String key,
            String value,
            String description,
            Instant updatedAt
    ) {
        public static PlatformSettingItem from(PlatformSetting s) {
            return new PlatformSettingItem(s.getSettingKey(), s.getSettingValue(), s.getDescription(), s.getUpdatedAt());
        }
    }
}
