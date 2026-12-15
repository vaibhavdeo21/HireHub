package com.hireflow.service;

import com.hireflow.dto.request.ApplicationStatusUpdateRequest;
import com.hireflow.dto.request.JobApplicationRequest;
import com.hireflow.dto.request.RecruiterNoteRequest;
import com.hireflow.dto.response.CandidateProfileResponse;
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
import com.hireflow.specification.ApplicationSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final ApplicationStatusHistoryRepository statusHistoryRepository;
    private final RecruiterNoteRepository recruiterNoteRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final SavedJobRepository savedJobRepository;
    private final InterviewRepository interviewRepository;
    private final CandidateService candidateService;
    private final JobMatchingService jobMatchingService;
    private final NotificationService notificationService;

    @Transactional
    public RecruitmentResponses.ApplicationDetail applyForJob(
            Long userId, Long jobId, JobApplicationRequest request) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is not accepting applications.");
        }
        if (job.getClosingDate() != null && job.getClosingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("The application deadline for this job has passed.");
        }
        if (jobApplicationRepository.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
            throw new ConflictException("You have already applied for this job.");
        }

        Resume resume = resolveResume(candidate.getId(), request != null ? request.resumeId() : null);
        RecruitmentResponses.JobMatchResponse match =
                jobMatchingService.calculateMatchForCandidateAndJob(candidate, job);

        JobApplication application = JobApplication.builder()
                .job(job)
                .candidate(candidate)
                .resume(resume)
                .status(ApplicationStatus.APPLIED)
                .coverLetter(request != null && request.coverLetter() != null
                        ? request.coverLetter().trim() : null)
                .matchScoreSnapshot(BigDecimal.valueOf(match.overallMatchPercentage()))
                .build();
        application = jobApplicationRepository.save(application);

        ApplicationStatusHistory initialHistory = ApplicationStatusHistory.builder()
                .application(application)
                .previousStatus(null)
                .newStatus(ApplicationStatus.APPLIED)
                .changedBy(candidate.getUser())
                .comment("Application submitted.")
                .build();
        statusHistoryRepository.save(initialHistory);

        notificationService.notifyUser(
                candidate.getUser(),
                NotificationType.APPLICATION_SUBMITTED,
                "Application submitted",
                "Your application for '" + job.getTitle() + "' at " + job.getCompany().getName() + " was received.",
                "JobApplication",
                application.getId()
        );
        notificationService.notifyUser(
                job.getRecruiter().getUser(),
                NotificationType.APPLICATION_RECEIVED,
                "New applicant for " + job.getTitle(),
                candidate.getUser().getFullName() + " applied for '" + job.getTitle() + "'.",
                "JobApplication",
                application.getId()
        );

        return buildDetail(application, false);
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecruitmentResponses.ApplicationSummary> getMyApplications(
            Long userId, Pageable pageable) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Page<JobApplication> page = jobApplicationRepository
                .findByCandidateIdOrderByAppliedAtDesc(candidate.getId(), pageable);
        return PagedResponse.from(page.map(RecruitmentResponses.ApplicationSummary::from));
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.ApplicationDetail getApplicationDetail(
            Long applicationId, UserPrincipal currentUser) {
        JobApplication application = jobApplicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        boolean includeRecruiterNotes = false;
        if (currentUser.getRole() == Role.CANDIDATE) {
            if (!application.getCandidate().getUser().getId().equals(currentUser.getId())) {
                throw new ForbiddenOperationException("You can only view your own applications.");
            }
        } else if (currentUser.getRole() == Role.RECRUITER) {
            verifyRecruiterOwnsApplicationCompany(currentUser.getId(), application);
            includeRecruiterNotes = true;
        } else if (currentUser.getRole() == Role.ADMIN) {
            includeRecruiterNotes = true;
        }

        return buildDetail(application, includeRecruiterNotes);
    }

    @Transactional
    public RecruitmentResponses.ApplicationDetail withdrawApplication(Long userId, Long applicationId) {
        JobApplication application = jobApplicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getCandidate().getUser().getId().equals(userId)) {
            throw new ForbiddenOperationException("You can only withdraw your own applications.");
        }
        if (!application.getStatus().canCandidateWithdraw()) {
            throw new ConflictException("Application in status " + application.getStatus() + " cannot be withdrawn.");
        }

        ApplicationStatus previous = application.getStatus();
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application = jobApplicationRepository.save(application);

        statusHistoryRepository.save(ApplicationStatusHistory.builder()
                .application(application)
                .previousStatus(previous)
                .newStatus(ApplicationStatus.WITHDRAWN)
                .changedBy(application.getCandidate().getUser())
                .comment("Withdrawn by candidate.")
                .build());

        return buildDetail(application, false);
    }

    @Transactional(readOnly = true)
    public PagedResponse<RecruitmentResponses.ApplicationSummary> getCompanyApplications(
            Long recruiterUserId, Long jobId, ApplicationStatus status, String keyword, Pageable pageable) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        if (jobId != null) {
            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
            if (!job.getCompany().getId().equals(rp.getCompany().getId())) {
                throw new ForbiddenOperationException("You can only view applicants for your own company's jobs.");
            }
        }
        Page<JobApplication> page = jobApplicationRepository.findAll(
                ApplicationSpecification.forCompany(rp.getCompany().getId(), jobId, status, keyword),
                pageable
        );
        return PagedResponse.from(page.map(RecruitmentResponses.ApplicationSummary::from));
    }

    @Transactional
    public RecruitmentResponses.ApplicationDetail updateStatusByRecruiter(
            Long recruiterUserId, Long applicationId, ApplicationStatusUpdateRequest request) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        JobApplication application = jobApplicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only manage applications for your own company.");
        }

        ApplicationStatus previous = application.getStatus();
        ApplicationStatus target = request.status();
        if (!previous.canRecruiterTransitionTo(target)) {
            throw new ConflictException("Invalid pipeline transition from " + previous + " to " + target + ".");
        }

        application.setStatus(target);
        application = jobApplicationRepository.save(application);

        statusHistoryRepository.save(ApplicationStatusHistory.builder()
                .application(application)
                .previousStatus(previous)
                .newStatus(target)
                .changedBy(rp.getUser())
                .comment(request.comment() != null ? request.comment().trim() : null)
                .build());

        notificationService.notifyUser(
                application.getCandidate().getUser(),
                NotificationType.APPLICATION_STATUS_UPDATED,
                "Application status updated: " + application.getJob().getTitle(),
                "Your application status moved from " + previous + " to " + target + ".",
                "JobApplication",
                application.getId()
        );

        return buildDetail(application, true);
    }

    @Transactional
    public RecruitmentResponses.RecruiterNoteItem addRecruiterNote(
            Long recruiterUserId, Long applicationId, RecruiterNoteRequest request) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        JobApplication application = jobApplicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (!application.getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only add notes to your own company's applications.");
        }

        RecruiterNote note = RecruiterNote.builder()
                .application(application)
                .recruiter(rp)
                .noteText(request.noteText().trim())
                .build();
        return RecruitmentResponses.RecruiterNoteItem.from(recruiterNoteRepository.save(note));
    }

    @Transactional(readOnly = true)
    public List<RecruitmentResponses.RecruiterNoteItem> getRecruiterNotes(
            Long recruiterUserId, Long applicationId) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        JobApplication application = jobApplicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        if (!application.getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only view notes for your own company's applications.");
        }
        return recruiterNoteRepository.findByApplicationIdOrderByCreatedAtDesc(applicationId)
                .stream().map(RecruitmentResponses.RecruiterNoteItem::from).toList();
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getApplicantCandidateProfile(Long recruiterUserId, Long candidateProfileId) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        if (!jobApplicationRepository.existsByCandidateIdAndJobCompanyId(candidateProfileId, rp.getCompany().getId())) {
            throw new ForbiddenOperationException(
                    "You can only inspect profiles of candidates who applied to your company.");
        }
        return candidateService.getProfileById(candidateProfileId);
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.CandidateDashboard getCandidateDashboard(Long userId) {
        CandidateProfile cp = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        long totalApps = jobApplicationRepository.countByCandidateId(cp.getId());
        long shortlisted = jobApplicationRepository.countByCandidateIdAndStatus(
                cp.getId(), ApplicationStatus.SHORTLISTED);
        long upcomingInterviews = interviewRepository.countByCandidateIdAndStatusIn(
                cp.getId(), List.of(InterviewStatus.SCHEDULED, InterviewStatus.RESCHEDULED));
        long savedCount = savedJobRepository.countByCandidateId(cp.getId());
        long unreadNotifs = notificationService.getUnreadCount(userId);
        List<RecruitmentResponses.JobMatchResponse> topMatches =
                jobMatchingService.getRecommendationsForCandidate(userId, 5);

        return new RecruitmentResponses.CandidateDashboard(
                totalApps, shortlisted, upcomingInterviews, savedCount, unreadNotifs, topMatches);
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.RecruiterAnalytics getRecruiterAnalytics(Long recruiterUserId) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        Long companyId = rp.getCompany().getId();

        long totalJobs = jobRepository.countByCompanyId(companyId);
        long openJobs = jobRepository.countByCompanyIdAndStatus(companyId, JobStatus.OPEN);
        long totalApps = jobApplicationRepository.countByCompanyId(companyId);

        Map<ApplicationStatus, Long> breakdown = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            breakdown.put(s, 0L);
        }
        for (Object[] row : jobApplicationRepository.countGroupedByStatusForCompany(companyId)) {
            ApplicationStatus s = (ApplicationStatus) row[0];
            Long count = (Long) row[1];
            breakdown.put(s, count);
        }

        long upcomingInterviews = interviewRepository
                .findByRecruiterCompanyIdOrderByScheduledStartAsc(companyId, Pageable.unpaged())
                .stream()
                .filter(i -> i.getStatus() == InterviewStatus.SCHEDULED || i.getStatus() == InterviewStatus.RESCHEDULED)
                .count();

        long selected = breakdown.getOrDefault(ApplicationStatus.SELECTED, 0L);
        double selectionRate = totalApps == 0 ? 0.0 : Math.round((selected * 1000.0) / totalApps) / 10.0;

        return new RecruitmentResponses.RecruiterAnalytics(
                totalJobs, openJobs, totalApps, upcomingInterviews, breakdown, selectionRate);
    }

    private Resume resolveResume(Long candidateId, Long requestedResumeId) {
        if (requestedResumeId != null) {
            return resumeRepository.findByIdAndCandidateId(requestedResumeId, candidateId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected resume not found."));
        }
        return resumeRepository.findFirstByCandidateIdAndIsDefaultTrue(candidateId)
                .orElseGet(() -> resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidateId)
                        .stream().findFirst().orElse(null));
    }

    private RecruitmentResponses.ApplicationDetail buildDetail(
            JobApplication application, boolean includeRecruiterNotes) {
        List<RecruitmentResponses.StatusHistoryItem> history = statusHistoryRepository
                .findByApplicationIdOrderByChangedAtDesc(application.getId())
                .stream().map(RecruitmentResponses.StatusHistoryItem::from).toList();

        List<RecruitmentResponses.RecruiterNoteItem> notes = includeRecruiterNotes
                ? recruiterNoteRepository.findByApplicationIdOrderByCreatedAtDesc(application.getId())
                        .stream().map(RecruitmentResponses.RecruiterNoteItem::from).toList()
                : List.of();

        return new RecruitmentResponses.ApplicationDetail(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany().getId(),
                application.getJob().getCompany().getName(),
                application.getCandidate().getId(),
                application.getCandidate().getUser().getFullName(),
                application.getCandidate().getUser().getEmail(),
                application.getCandidate().getHeadline(),
                application.getResume() != null ? application.getResume().getId() : null,
                application.getResume() != null ? application.getResume().getOriginalFilename() : null,
                application.getStatus(),
                application.getCoverLetter(),
                application.getMatchScoreSnapshot(),
                application.getAppliedAt(),
                application.getUpdatedAt(),
                history,
                notes
        );
    }

    private RecruiterProfile requireRecruiterWithCompany(Long userId) {
        RecruiterProfile rp = recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
        if (rp.getCompany() == null) {
            throw new BadRequestException("Please configure your company profile first.");
        }
        return rp;
    }

    private void verifyRecruiterOwnsApplicationCompany(Long recruiterUserId, JobApplication application) {
        RecruiterProfile rp = requireRecruiterWithCompany(recruiterUserId);
        if (!application.getJob().getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You do not have access to this application.");
        }
    }
}
