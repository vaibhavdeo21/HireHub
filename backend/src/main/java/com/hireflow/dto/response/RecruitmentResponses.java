package com.hireflow.dto.response;

import com.hireflow.entity.*;
import com.hireflow.enums.ApplicationStatus;
import com.hireflow.enums.InterviewStatus;
import com.hireflow.enums.InterviewType;
import com.hireflow.enums.NotificationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class RecruitmentResponses {
    private RecruitmentResponses() {
    }

    public record StatusHistoryItem(
            Long id,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            String changedByName,
            String comment,
            Instant changedAt
    ) {
        public static StatusHistoryItem from(ApplicationStatusHistory h) {
            return new StatusHistoryItem(
                    h.getId(),
                    h.getPreviousStatus(),
                    h.getNewStatus(),
                    h.getChangedBy().getFullName(),
                    h.getComment(),
                    h.getChangedAt()
            );
        }
    }

    public record RecruiterNoteItem(
            Long id,
            Long recruiterId,
            String recruiterName,
            String noteText,
            Instant createdAt
    ) {
        public static RecruiterNoteItem from(RecruiterNote n) {
            return new RecruiterNoteItem(
                    n.getId(),
                    n.getRecruiter().getId(),
                    n.getRecruiter().getUser().getFullName(),
                    n.getNoteText(),
                    n.getCreatedAt()
            );
        }
    }

    public record ApplicationSummary(
            Long id,
            Long jobId,
            String jobTitle,
            Long companyId,
            String companyName,
            Long candidateId,
            String candidateName,
            String candidateEmail,
            String candidateHeadline,
            Long resumeId,
            String resumeFilename,
            ApplicationStatus status,
            BigDecimal matchScoreSnapshot,
            Instant appliedAt,
            Instant updatedAt
    ) {
        public static ApplicationSummary from(JobApplication a) {
            return new ApplicationSummary(
                    a.getId(),
                    a.getJob().getId(),
                    a.getJob().getTitle(),
                    a.getJob().getCompany().getId(),
                    a.getJob().getCompany().getName(),
                    a.getCandidate().getId(),
                    a.getCandidate().getUser().getFullName(),
                    a.getCandidate().getUser().getEmail(),
                    a.getCandidate().getHeadline(),
                    a.getResume() != null ? a.getResume().getId() : null,
                    a.getResume() != null ? a.getResume().getOriginalFilename() : null,
                    a.getStatus(),
                    a.getMatchScoreSnapshot(),
                    a.getAppliedAt(),
                    a.getUpdatedAt()
            );
        }
    }

    public record ApplicationDetail(
            Long id,
            Long jobId,
            String jobTitle,
            Long companyId,
            String companyName,
            Long candidateId,
            String candidateName,
            String candidateEmail,
            String candidateHeadline,
            Long resumeId,
            String resumeFilename,
            ApplicationStatus status,
            String coverLetter,
            BigDecimal matchScoreSnapshot,
            Instant appliedAt,
            Instant updatedAt,
            List<StatusHistoryItem> history,
            List<RecruiterNoteItem> recruiterNotes
    ) {
    }

    public record JobMatchResponse(
            JobSummaryResponse job,
            double overallMatchPercentage,
            List<String> matchingSkills,
            List<String> missingSkills,
            String experienceCompatibility,
            String locationCompatibility,
            double skillsScore,
            double experienceScore,
            double locationScore,
            double employmentTypeScore
    ) {
    }

    public record InterviewItem(
            Long id,
            Long applicationId,
            Long jobId,
            String jobTitle,
            String companyName,
            Long candidateId,
            String candidateName,
            Long recruiterId,
            String recruiterName,
            Instant scheduledStart,
            Instant scheduledEnd,
            InterviewType interviewType,
            String meetingLinkOrLocation,
            InterviewStatus status,
            String notes,
            Instant createdAt
    ) {
        public static InterviewItem from(Interview i) {
            return new InterviewItem(
                    i.getId(),
                    i.getApplication().getId(),
                    i.getApplication().getJob().getId(),
                    i.getApplication().getJob().getTitle(),
                    i.getApplication().getJob().getCompany().getName(),
                    i.getCandidate().getId(),
                    i.getCandidate().getUser().getFullName(),
                    i.getRecruiter().getId(),
                    i.getRecruiter().getUser().getFullName(),
                    i.getScheduledStart(),
                    i.getScheduledEnd(),
                    i.getInterviewType(),
                    i.getMeetingLinkOrLocation(),
                    i.getStatus(),
                    i.getNotes(),
                    i.getCreatedAt()
            );
        }
    }

    public record NotificationItem(
            Long id,
            NotificationType type,
            String title,
            String message,
            String referenceType,
            Long referenceId,
            boolean read,
            Instant readAt,
            Instant createdAt
    ) {
        public static NotificationItem from(Notification n) {
            return new NotificationItem(
                    n.getId(),
                    n.getType(),
                    n.getTitle(),
                    n.getMessage(),
                    n.getReferenceType(),
                    n.getReferenceId(),
                    n.isRead(),
                    n.getReadAt(),
                    n.getCreatedAt()
            );
        }
    }

    public record CandidateDashboard(
            long totalApplications,
            long shortlistedApplications,
            long upcomingInterviews,
            long savedJobsCount,
            long unreadNotifications,
            List<JobMatchResponse> topRecommendations
    ) {
    }

    public record RecruiterAnalytics(
            long totalJobs,
            long openJobs,
            long totalApplications,
            long upcomingInterviews,
            Map<ApplicationStatus, Long> pipelineBreakdown,
            double selectionRatePercentage
    ) {
    }
}
