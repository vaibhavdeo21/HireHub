package com.hireflow.service;

import com.hireflow.dto.request.AdminRequests;
import com.hireflow.dto.request.CategoryRequest;
import com.hireflow.dto.response.*;
import com.hireflow.entity.*;
import com.hireflow.enums.*;
import com.hireflow.exception.BadRequestException;
import com.hireflow.exception.ConflictException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.*;
import com.hireflow.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final JobReportRepository jobReportRepository;
    private final JobCategoryRepository jobCategoryRepository;
    private final AuditLogRepository auditLogRepository;
    private final PlatformSettingRepository platformSettingRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public AdminResponses.DashboardStats getDashboardStats() {
        return new AdminResponses.DashboardStats(
                userRepository.count(),
                userRepository.countByRole(Role.CANDIDATE),
                userRepository.countByRole(Role.RECRUITER),
                userRepository.countByStatus(UserStatus.SUSPENDED),
                companyRepository.count(),
                companyRepository.countByVerificationStatus(VerificationStatus.PENDING),
                jobRepository.countByStatus(JobStatus.OPEN),
                jobApplicationRepository.count(),
                jobReportRepository.countByStatus(ReportStatus.PENDING)
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserSummaryResponse> listUsers(Role role, UserStatus status, Pageable pageable) {
        Page<User> page;
        if (role != null && status != null) {
            page = userRepository.findByRoleAndStatus(role, status, pageable);
        } else if (role != null) {
            page = userRepository.findByRole(role, pageable);
        } else if (status != null) {
            page = userRepository.findByStatus(status, pageable);
        } else {
            page = userRepository.findAll(pageable);
        }
        return PagedResponse.from(page.map(UserSummaryResponse::from));
    }

    @Transactional
    public UserSummaryResponse updateUserStatus(Long adminUserId, Long targetUserId, UserStatus status, String ip) {
        if (adminUserId.equals(targetUserId) && status == UserStatus.SUSPENDED) {
            throw new BadRequestException("Administrators cannot suspend their own account.");
        }
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));

        target.setStatus(status);
        target = userRepository.save(target);
        if (status == UserStatus.SUSPENDED) {
            refreshTokenRepository.revokeAllActiveByUserId(targetUserId);
        }

        auditLogService.record(admin, "ADMIN_USER_STATUS_CHANGED", "User", targetUserId, ip,
                "{\"status\":\"" + status.name() + "\"}");
        return UserSummaryResponse.from(target);
    }

    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> listCompanies(VerificationStatus status, Pageable pageable) {
        Page<Company> page = status != null
                ? companyRepository.findByVerificationStatus(status, pageable)
                : companyRepository.findAll(pageable);
        return PagedResponse.from(page.map(CompanyResponse::from));
    }

    @Transactional
    public CompanyResponse updateCompanyVerification(
            Long adminUserId, Long companyId, VerificationStatus status, String ip) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found."));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));

        company.setVerificationStatus(status);
        company.setVerifiedBy(admin);
        company.setVerifiedAt(status == VerificationStatus.VERIFIED ? Instant.now() : null);
        company = companyRepository.save(company);

        auditLogService.record(admin, "ADMIN_COMPANY_VERIFICATION", "Company", companyId, ip,
                "{\"verificationStatus\":\"" + status.name() + "\"}");
        return CompanyResponse.from(company);
    }

    @Transactional(readOnly = true)
    public PagedResponse<JobSummaryResponse> listAllJobsForModeration(Pageable pageable, JobService jobService) {
        return jobService.mapJobSummaryPage(jobRepository.findAll(pageable));
    }

    @Transactional
    public void removeJob(Long adminUserId, Long jobId, String ip) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));

        job.setStatus(JobStatus.REMOVED);
        jobRepository.save(job);
        auditLogService.record(admin, "ADMIN_JOB_REMOVED", "Job", jobId, ip, null);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminResponses.JobReportItem> listReports(ReportStatus status, Pageable pageable) {
        Page<JobReport> page = status != null
                ? jobReportRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : jobReportRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(AdminResponses.JobReportItem::from));
    }

    @Transactional
    public AdminResponses.JobReportItem resolveReport(
            Long adminUserId, Long reportId, AdminRequests.ReportResolutionUpdate req, String ip) {
        JobReport report = jobReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));

        report.setStatus(req.status());
        report.setReviewedBy(admin);
        report.setReviewedAt(Instant.now());
        report.setResolutionNote(req.resolutionNote());

        if (req.status() == ReportStatus.RESOLVED_REMOVED) {
            Job job = report.getJob();
            job.setStatus(JobStatus.REMOVED);
            jobRepository.save(job);
        }

        report = jobReportRepository.save(report);
        auditLogService.record(admin, "ADMIN_REPORT_RESOLVED", "JobReport", reportId, ip,
                "{\"status\":\"" + req.status().name() + "\"}");
        return AdminResponses.JobReportItem.from(report);
    }

    @Transactional(readOnly = true)
    public List<JobCategoryResponse> listAllCategories() {
        return jobCategoryRepository.findAll().stream().map(JobCategoryResponse::from).toList();
    }

    @Transactional
    public JobCategoryResponse createCategory(CategoryRequest request) {
        if (jobCategoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ConflictException("Job category already exists.");
        }
        String baseSlug = SlugUtil.toSlug(request.name());
        String slug = jobCategoryRepository.findBySlug(baseSlug).isPresent()
                ? baseSlug + "-" + UUID.randomUUID().toString().substring(0, 4)
                : baseSlug;
        JobCategory cat = JobCategory.builder()
                .name(request.name().trim())
                .slug(slug)
                .active(true)
                .build();
        return JobCategoryResponse.from(jobCategoryRepository.save(cat));
    }

    @Transactional
    public JobCategoryResponse toggleCategory(Long categoryId) {
        JobCategory cat = jobCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found."));
        cat.setActive(!cat.isActive());
        return JobCategoryResponse.from(jobCategoryRepository.save(cat));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminResponses.AuditLogItem> listAuditLogs(String action, Pageable pageable) {
        Page<AuditLog> page = (action != null && !action.isBlank())
                ? auditLogRepository.findByActionContainingIgnoreCaseOrderByCreatedAtDesc(action.trim(), pageable)
                : auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(page.map(AdminResponses.AuditLogItem::from));
    }

    @Transactional(readOnly = true)
    public List<AdminResponses.PlatformSettingItem> listSettings() {
        return platformSettingRepository.findAll().stream().map(AdminResponses.PlatformSettingItem::from).toList();
    }

    @Transactional
    public AdminResponses.PlatformSettingItem updateSetting(Long adminUserId, String key, String value, String ip) {
        PlatformSetting setting = platformSettingRepository.findById(key)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found: " + key));
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found."));
        setting.setSettingValue(value.trim());
        setting.setUpdatedBy(admin);
        setting = platformSettingRepository.save(setting);
        auditLogService.record(admin, "ADMIN_SETTING_UPDATED", "PlatformSetting", null, ip,
                "{\"key\":\"" + key + "\"}");
        return AdminResponses.PlatformSettingItem.from(setting);
    }
}
