package com.hireflow.service;

import com.hireflow.dto.request.InterviewRequests;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.entity.*;
import com.hireflow.enums.*;
import com.hireflow.exception.BadRequestException;
import com.hireflow.exception.ConflictException;
import com.hireflow.exception.ForbiddenOperationException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.*;
import com.hireflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private static final List<InterviewStatus> ACTIVE_STATUSES =
            List.of(InterviewStatus.SCHEDULED, InterviewStatus.RESCHEDULED);

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final ApplicationStatusHistoryRepository statusHistoryRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final NotificationService notificationService;

    @Transactional
    public RecruitmentResponses.InterviewItem scheduleInterview(
            Long recruiterUserId, InterviewRequests.CreateInterview request) {
        validateTimeWindow(request.scheduledStart(), request.scheduledEnd());

        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        JobApplication application = jobApplicationRepository.findWithDetailsById(request.applicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only schedule interviews for your own company.");
        }
        if (application.getStatus() == ApplicationStatus.REJECTED
                || application.getStatus() == ApplicationStatus.WITHDRAWN
                || application.getStatus() == ApplicationStatus.SELECTED) {
            throw new ConflictException(
                    "Cannot schedule interview for application in status " + application.getStatus() + ".");
        }

        checkConflicts(rp.getId(), application.getCandidate().getId(),
                request.scheduledStart(), request.scheduledEnd(), null);

        Interview interview = Interview.builder()
                .application(application)
                .recruiter(rp)
                .candidate(application.getCandidate())
                .scheduledStart(request.scheduledStart())
                .scheduledEnd(request.scheduledEnd())
                .interviewType(request.interviewType())
                .meetingLinkOrLocation(request.meetingLinkOrLocation().trim())
                .status(InterviewStatus.SCHEDULED)
                .notes(request.notes() != null ? request.notes().trim() : null)
                .build();
        interview = interviewRepository.save(interview);

        if (application.getStatus() != ApplicationStatus.INTERVIEW_SCHEDULED
                && application.getStatus().canRecruiterTransitionTo(ApplicationStatus.INTERVIEW_SCHEDULED)) {
            ApplicationStatus prev = application.getStatus();
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            jobApplicationRepository.save(application);
            statusHistoryRepository.save(ApplicationStatusHistory.builder()
                    .application(application)
                    .previousStatus(prev)
                    .newStatus(ApplicationStatus.INTERVIEW_SCHEDULED)
                    .changedBy(rp.getUser())
                    .comment("Interview scheduled for " + request.scheduledStart())
                    .build());
        }

        notificationService.notifyUser(
                application.getCandidate().getUser(),
                NotificationType.INTERVIEW_SCHEDULED,
                "Interview scheduled: " + application.getJob().getTitle(),
                "An interview (" + request.interviewType() + ") is scheduled for " + request.scheduledStart() + ".",
                "Interview",
                interview.getId()
        );

        return RecruitmentResponses.InterviewItem.from(interview);
    }

    @Transactional
    public RecruitmentResponses.InterviewItem updateInterview(
            Long recruiterUserId, Long interviewId, InterviewRequests.UpdateInterview request) {
        validateTimeWindow(request.scheduledStart(), request.scheduledEnd());

        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        Interview interview = interviewRepository.findWithDetailsById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        if (!interview.getApplication().getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only update interviews belonging to your company.");
        }

        InterviewStatus targetStatus = request.status() != null
                ? request.status()
                : InterviewStatus.RESCHEDULED;

        if (targetStatus != InterviewStatus.CANCELLED && targetStatus != InterviewStatus.COMPLETED) {
            checkConflicts(interview.getRecruiter().getId(), interview.getCandidate().getId(),
                    request.scheduledStart(), request.scheduledEnd(), interview.getId());
        }

        interview.setScheduledStart(request.scheduledStart());
        interview.setScheduledEnd(request.scheduledEnd());
        interview.setInterviewType(request.interviewType());
        interview.setMeetingLinkOrLocation(request.meetingLinkOrLocation().trim());
        interview.setStatus(targetStatus);
        interview.setNotes(request.notes() != null ? request.notes().trim() : null);
        interview = interviewRepository.save(interview);

        notificationService.notifyUser(
                interview.getCandidate().getUser(),
                NotificationType.INTERVIEW_UPDATED,
                "Interview updated: " + interview.getApplication().getJob().getTitle(),
                "Your interview details were updated. Status: " + targetStatus + ".",
                "Interview",
                interview.getId()
        );

        return RecruitmentResponses.InterviewItem.from(interview);
    }

    @Transactional
    public void cancelInterview(Long recruiterUserId, Long interviewId) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        Interview interview = interviewRepository.findWithDetailsById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));

        if (!interview.getApplication().getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only cancel interviews belonging to your company.");
        }

        interview.setStatus(InterviewStatus.CANCELLED);
        interviewRepository.save(interview);

        notificationService.notifyUser(
                interview.getCandidate().getUser(),
                NotificationType.INTERVIEW_CANCELLED,
                "Interview cancelled: " + interview.getApplication().getJob().getTitle(),
                "Your scheduled interview was cancelled by the recruiter.",
                "Interview",
                interview.getId()
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecruitmentResponses.InterviewItem> getMyCandidateInterviews(
            Long candidateUserId, Pageable pageable) {
        CandidateProfile cp = candidateProfileRepository.findByUserId(candidateUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Page<Interview> page = interviewRepository.findByCandidateIdOrderByScheduledStartAsc(cp.getId(), pageable);
        return PagedResponse.from(page.map(RecruitmentResponses.InterviewItem::from));
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecruitmentResponses.InterviewItem> getCompanyInterviews(
            Long recruiterUserId, Pageable pageable) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        Page<Interview> page = interviewRepository
                .findByRecruiterCompanyIdOrderByScheduledStartAsc(rp.getCompany().getId(), pageable);
        return PagedResponse.from(page.map(RecruitmentResponses.InterviewItem::from));
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.InterviewItem getInterviewById(Long interviewId, UserPrincipal currentUser) {
        Interview interview = interviewRepository.findWithDetailsById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));
        if (currentUser.getRole() == Role.CANDIDATE) {
            if (!interview.getCandidate().getUser().getId().equals(currentUser.getId())) {
                throw new ForbiddenOperationException("Access denied.");
            }
        } else if (currentUser.getRole() == Role.RECRUITER) {
            RecruiterProfile rp = requireRecruiterWithCompany(currentUser.getId());
            if (!interview.getApplication().getJob().getCompany().getId().equals(rp.getCompany().getId())) {
                throw new ForbiddenOperationException("Access denied.");
            }
        }
        return RecruitmentResponses.InterviewItem.from(interview);
    }

    private void checkConflicts(
            Long recruiterId, Long candidateId, Instant start, Instant end, Long excludeInterviewId) {
        // Acquire locks in deterministic order (recruiter -> candidate) to serialize concurrent scheduling checks.
        recruiterProfileRepository.findLockedById(recruiterId);
        candidateProfileRepository.findLockedById(candidateId);
        if (interviewRepository.hasRecruiterConflict(recruiterId, ACTIVE_STATUSES, start, end, excludeInterviewId)) {
            throw new ConflictException("Recruiter already has another interview scheduled in this time slot.");
        }
        if (interviewRepository.hasCandidateConflict(candidateId, ACTIVE_STATUSES, start, end, excludeInterviewId)) {
            throw new ConflictException("Candidate already has another interview scheduled in this time slot.");
        }
    }

    private void validateTimeWindow(Instant start, Instant end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BadRequestException("Interview end time must be after start time.");
        }
    }

    private RecruiterProfile requireRecruiterWithCompany(Long userId) {
        RecruiterProfile rp = recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
        if (rp.getCompany() == null) {
            throw new BadRequestException("Please configure your company profile first.");
        }
        return rp;
    }
}
