package com.hireflow.service;

import com.hireflow.dto.request.JobReportRequest;
import com.hireflow.dto.request.JobRequest;
import com.hireflow.dto.response.*;
import com.hireflow.entity.*;
import com.hireflow.enums.*;
import com.hireflow.exception.BadRequestException;
import com.hireflow.exception.ForbiddenOperationException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.*;
import com.hireflow.security.UserPrincipal;
import com.hireflow.specification.JobSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final SkillRepository skillRepository;
    private final JobCategoryRepository jobCategoryRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final SavedJobRepository savedJobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final JobReportRepository jobReportRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PagedResponse<JobSummaryResponse> searchPublicJobs(
            String keyword,
            String location,
            WorkMode workMode,
            EmploymentType employmentType,
            ExperienceLevel experienceLevel,
            Long categoryId,
            Long companyId,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            String skill,
            Pageable pageable) {

        Specification<Job> spec = JobSpecification.searchPublicJobs(
                keyword, location, workMode, employmentType, experienceLevel,
                categoryId, companyId, minSalary, maxSalary, skill);

        Page<Job> jobsPage = jobRepository.findAll(spec, pageable);
        return mapJobSummaryPage(jobsPage);
    }

    @Transactional(readOnly = true)
    public JobDetailResponse getJobDetails(Long jobId, UserPrincipal currentUser) {
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));

        if (job.getStatus() == JobStatus.REMOVED || job.getStatus() == JobStatus.DRAFT) {
            boolean isOwnerRecruiter = currentUser != null && currentUser.getRole() == Role.RECRUITER
                    && recruiterBelongsToCompany(currentUser.getId(), job.getCompany().getId());
            boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;
            if (!isOwnerRecruiter && !isAdmin) {
                throw new ResourceNotFoundException("Job posting not found.");
            }
        }

        List<JobSkillResponse> skills = jobSkillRepository.findByJobId(jobId)
                .stream().map(JobSkillResponse::from).toList();

        boolean saved = false;
        boolean applied = false;
        if (currentUser != null && currentUser.getRole() == Role.CANDIDATE) {
            Optional<CandidateProfile> cpOpt = candidateProfileRepository.findByUserId(currentUser.getId());
            if (cpOpt.isPresent()) {
                Long cid = cpOpt.get().getId();
                saved = savedJobRepository.existsByCandidateIdAndJobId(cid, jobId);
                applied = jobApplicationRepository.existsByJobIdAndCandidateId(jobId, cid);
            }
        }

        return JobDetailResponse.of(job, skills, saved, applied);
    }

    @Transactional(readOnly = true)
    public PagedResponse<JobSummaryResponse> getMyCompanyJobs(Long userId, Pageable pageable) {
        RecruiterProfile rp = requireRecruiterWithCompany(userId);
        Page<Job> page = jobRepository.findByCompanyIdOrderByCreatedAtDesc(rp.getCompany().getId(), pageable);
        return mapJobSummaryPage(page);
    }

    @Transactional
    public JobDetailResponse createJob(Long userId, JobRequest request) {
        RecruiterProfile rp = requireRecruiterWithCompany(userId);
        validateJobRanges(request);

        JobCategory category = resolveCategory(request.categoryId());
        JobStatus initialStatus = request.status() == JobStatus.DRAFT ? JobStatus.DRAFT : JobStatus.OPEN;

        Job job = Job.builder()
                .company(rp.getCompany())
                .recruiter(rp)
                .category(category)
                .title(request.title().trim())
                .description(request.description().trim())
                .requirements(request.requirements() != null ? request.requirements().trim() : null)
                .location(request.location().trim())
                .workMode(request.workMode())
                .employmentType(request.employmentType())
                .experienceLevel(request.experienceLevel())
                .minExperienceYears(request.minExperienceYears() != null ? request.minExperienceYears() : 0)
                .maxExperienceYears(request.maxExperienceYears())
                .salaryMin(request.salaryMin())
                .salaryMax(request.salaryMax())
                .currency(request.currency() != null && !request.currency().isBlank()
                        ? request.currency().trim().toUpperCase(Locale.ROOT) : "USD")
                .status(initialStatus)
                .closingDate(request.closingDate())
                .build();
        job = jobRepository.save(job);

        List<JobSkillResponse> skills = syncJobSkills(job, request.skills());
        return JobDetailResponse.of(job, skills, false, false);
    }

    @Transactional
    public JobDetailResponse updateJob(Long userId, Long jobId, JobRequest request) {
        RecruiterProfile rp = requireRecruiterWithCompany(userId);
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyCompanyOwnership(rp, job);

        if (job.getStatus() == JobStatus.REMOVED) {
            throw new ForbiddenOperationException("Removed jobs cannot be edited.");
        }
        validateJobRanges(request);

        job.setCategory(resolveCategory(request.categoryId()));
        job.setTitle(request.title().trim());
        job.setDescription(request.description().trim());
        job.setRequirements(request.requirements() != null ? request.requirements().trim() : null);
        job.setLocation(request.location().trim());
        job.setWorkMode(request.workMode());
        job.setEmploymentType(request.employmentType());
        job.setExperienceLevel(request.experienceLevel());
        job.setMinExperienceYears(request.minExperienceYears() != null ? request.minExperienceYears() : 0);
        job.setMaxExperienceYears(request.maxExperienceYears());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        if (request.currency() != null && !request.currency().isBlank()) {
            job.setCurrency(request.currency().trim().toUpperCase(Locale.ROOT));
        }
        if (request.status() != null && request.status() != JobStatus.REMOVED) {
            job.setStatus(request.status());
        }
        job.setClosingDate(request.closingDate());
        job = jobRepository.save(job);

        List<JobSkillResponse> skills = syncJobSkills(job, request.skills());
        return JobDetailResponse.of(job, skills, false, false);
    }

    @Transactional
    public JobDetailResponse updateJobStatus(Long userId, Long jobId, JobStatus newStatus) {
        if (newStatus == JobStatus.REMOVED) {
            throw new ForbiddenOperationException("Only platform administrators can mark a job as REMOVED.");
        }
        RecruiterProfile rp = requireRecruiterWithCompany(userId);
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyCompanyOwnership(rp, job);

        if (job.getStatus() == JobStatus.REMOVED) {
            throw new ForbiddenOperationException("Removed jobs cannot be reopened.");
        }

        job.setStatus(newStatus);
        job = jobRepository.save(job);
        List<JobSkillResponse> skills = jobSkillRepository.findByJobId(jobId)
                .stream().map(JobSkillResponse::from).toList();
        return JobDetailResponse.of(job, skills, false, false);
    }

    @Transactional
    public void closeOrDeleteJob(Long userId, Long jobId) {
        RecruiterProfile rp = requireRecruiterWithCompany(userId);
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyCompanyOwnership(rp, job);

        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }

    @Transactional
    public void reportJob(Long userId, Long jobId, JobReportRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        JobReport report = JobReport.builder()
                .job(job)
                .reportedBy(reporter)
                .reason(request.reason().trim())
                .details(request.details() != null ? request.details().trim() : null)
                .status(ReportStatus.PENDING)
                .build();
        jobReportRepository.save(report);
    }

    public PagedResponse<JobSummaryResponse> mapJobSummaryPage(Page<Job> page) {
        List<Long> jobIds = page.getContent().stream().map(Job::getId).toList();
        Map<Long, List<JobSkillResponse>> skillsByJob = jobIds.isEmpty()
                ? Map.of()
                : jobSkillRepository.findByJobIdIn(jobIds).stream()
                        .collect(Collectors.groupingBy(
                                js -> js.getJob().getId(),
                                Collectors.mapping(JobSkillResponse::from, Collectors.toList())
                        ));

        Page<JobSummaryResponse> mapped = page.map(job ->
                JobSummaryResponse.of(job, skillsByJob.getOrDefault(job.getId(), List.of())));
        return PagedResponse.from(mapped);
    }

    private List<JobSkillResponse> syncJobSkills(Job job, List<JobRequest.JobSkillItem> skillItems) {
        jobSkillRepository.deleteByJobId(job.getId());
        jobSkillRepository.flush();
        if (skillItems == null || skillItems.isEmpty()) {
            return List.of();
        }

        Map<String, JobRequest.JobSkillItem> deduped = new LinkedHashMap<>();
        for (JobRequest.JobSkillItem item : skillItems) {
            if (item.skillName() != null && !item.skillName().isBlank()) {
                String normalized = item.skillName().trim().toLowerCase(Locale.ROOT);
                deduped.merge(normalized, item, (existing, incoming) ->
                        new JobRequest.JobSkillItem(existing.skillName(), existing.required() || incoming.required()));
            }
        }

        List<JobSkill> saved = new ArrayList<>();
        for (Map.Entry<String, JobRequest.JobSkillItem> entry : deduped.entrySet()) {
            String normalized = entry.getKey();
            String displayName = entry.getValue().skillName().trim();
            Skill skill = skillRepository.findByNormalizedName(normalized)
                    .orElseGet(() -> skillRepository.save(Skill.builder()
                            .name(displayName)
                            .normalizedName(normalized)
                            .build()));

            saved.add(jobSkillRepository.save(JobSkill.builder()
                    .job(job)
                    .skill(skill)
                    .required(entry.getValue().required())
                    .build()));
        }

        return saved.stream().map(JobSkillResponse::from).toList();
    }

    private JobCategory resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return jobCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Job category not found."));
    }

    private void validateJobRanges(JobRequest request) {
        if (request.salaryMin() != null && request.salaryMax() != null
                && request.salaryMax().compareTo(request.salaryMin()) < 0) {
            throw new BadRequestException("Maximum salary cannot be less than minimum salary.");
        }
        if (request.minExperienceYears() != null && request.maxExperienceYears() != null
                && request.maxExperienceYears() < request.minExperienceYears()) {
            throw new BadRequestException("Maximum experience years cannot be less than minimum experience years.");
        }
    }

    private RecruiterProfile requireRecruiterWithCompany(Long userId) {
        RecruiterProfile rp = recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
        if (rp.getCompany() == null) {
            throw new BadRequestException("Please create your company profile before posting or managing jobs.");
        }
        return rp;
    }

    private void verifyCompanyOwnership(RecruiterProfile rp, Job job) {
        if (!job.getCompany().getId().equals(rp.getCompany().getId())) {
            throw new ForbiddenOperationException("You can only manage jobs belonging to your own company.");
        }
    }

    private boolean recruiterBelongsToCompany(Long userId, Long companyId) {
        return recruiterProfileRepository.findByUserId(userId)
                .map(rp -> rp.getCompany() != null && rp.getCompany().getId().equals(companyId))
                .orElse(false);
    }
}
