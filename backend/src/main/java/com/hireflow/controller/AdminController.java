package com.hireflow.controller;

import com.hireflow.dto.request.AdminRequests;
import com.hireflow.dto.request.CategoryRequest;
import com.hireflow.dto.response.*;
import com.hireflow.enums.ReportStatus;
import com.hireflow.enums.Role;
import com.hireflow.enums.UserStatus;
import com.hireflow.enums.VerificationStatus;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.AdminService;
import com.hireflow.service.JobService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Administration", description = "Platform governance, moderation, verification, categories, and audit logs")
public class AdminController {

    private final AdminService adminService;
    private final JobService jobService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminResponses.DashboardStats>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PagedResponse<UserSummaryResponse>>> listUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listUsers(role, status, pageable)));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> updateUserStatus(
            @AuthenticationPrincipal UserPrincipal admin,
            @PathVariable Long id,
            @Valid @RequestBody AdminRequests.UserStatusUpdate request,
            HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("User status updated.",
                adminService.updateUserStatus(admin.getId(), id, request.status(), http.getRemoteAddr())));
    }

    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyResponse>>> listCompanies(
            @RequestParam(required = false) VerificationStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listCompanies(status, pageable)));
    }

    @PatchMapping("/companies/{id}/verification")
    public ResponseEntity<ApiResponse<CompanyResponse>> verifyCompany(
            @AuthenticationPrincipal UserPrincipal admin,
            @PathVariable Long id,
            @Valid @RequestBody AdminRequests.CompanyVerificationUpdate request,
            HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("Company verification updated.",
                adminService.updateCompanyVerification(
                        admin.getId(), id, request.verificationStatus(), http.getRemoteAddr())));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<PagedResponse<JobSummaryResponse>>> listAllJobs(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listAllJobsForModeration(pageable, jobService)));
    }

    @PatchMapping("/jobs/{id}/remove")
    public ResponseEntity<ApiResponse<Void>> removeJob(
            @AuthenticationPrincipal UserPrincipal admin,
            @PathVariable Long id,
            HttpServletRequest http) {
        adminService.removeJob(admin.getId(), id, http.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.message("Job listing removed."));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<PagedResponse<AdminResponses.JobReportItem>>> listReports(
            @RequestParam(required = false) ReportStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listReports(status, pageable)));
    }

    @PatchMapping("/reports/{id}/resolve")
    public ResponseEntity<ApiResponse<AdminResponses.JobReportItem>> resolveReport(
            @AuthenticationPrincipal UserPrincipal admin,
            @PathVariable Long id,
            @Valid @RequestBody AdminRequests.ReportResolutionUpdate request,
            HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("Report updated.",
                adminService.resolveReport(admin.getId(), id, request, http.getRemoteAddr())));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<JobCategoryResponse>>> listCategories() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listAllCategories()));
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<JobCategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created.", adminService.createCategory(request)));
    }

    @PatchMapping("/categories/{id}/toggle")
    public ResponseEntity<ApiResponse<JobCategoryResponse>> toggleCategory(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Category toggled.", adminService.toggleCategory(id)));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<PagedResponse<AdminResponses.AuditLogItem>>> listAuditLogs(
            @RequestParam(required = false) String action,
            @PageableDefault(size = 25) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listAuditLogs(action, pageable)));
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<List<AdminResponses.PlatformSettingItem>>> listSettings() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.listSettings()));
    }

    @PutMapping("/settings/{key}")
    public ResponseEntity<ApiResponse<AdminResponses.PlatformSettingItem>> updateSetting(
            @AuthenticationPrincipal UserPrincipal admin,
            @PathVariable String key,
            @Valid @RequestBody AdminRequests.SettingUpdate request,
            HttpServletRequest http) {
        return ResponseEntity.ok(ApiResponse.ok("Setting updated.",
                adminService.updateSetting(admin.getId(), key, request.value(), http.getRemoteAddr())));
    }
}
