package com.hireflow.dto.request;

import com.hireflow.enums.InterviewStatus;
import com.hireflow.enums.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class InterviewRequests {
    private InterviewRequests() {
    }

    public record CreateInterview(
            @NotNull(message = "Application ID is required")
            Long applicationId,

            @NotNull(message = "Scheduled start time is required")
            @Future(message = "Interview start time must be in the future")
            Instant scheduledStart,

            @NotNull(message = "Scheduled end time is required")
            Instant scheduledEnd,

            @NotNull(message = "Interview type is required")
            InterviewType interviewType,

            @NotBlank(message = "Meeting link or location is required")
            @Size(max = 500)
            String meetingLinkOrLocation,

            @Size(max = 2000)
            String notes
    ) {
    }

    public record UpdateInterview(
            @NotNull(message = "Scheduled start time is required")
            Instant scheduledStart,

            @NotNull(message = "Scheduled end time is required")
            Instant scheduledEnd,

            @NotNull(message = "Interview type is required")
            InterviewType interviewType,

            @NotBlank(message = "Meeting link or location is required")
            @Size(max = 500)
            String meetingLinkOrLocation,

            InterviewStatus status,

            @Size(max = 2000)
            String notes
    ) {
    }
}
