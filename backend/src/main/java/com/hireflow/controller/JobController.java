package com.hireflow.controller;

import com.hireflow.dto.request.JobReportRequest;
import com.hireflow.dto.request.JobRequest;
import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.JobDetailResponse;
import com.hireflow.dto.response.JobSummaryResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.WorkMode;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Public job discovery, search, reporting, and recruiter job management")
public class JobController {

    private final JobService jobService;

    @GetMapping({"", "/search"})
    @Operation(summary = "Browse and filter open job postings")
    public ResponseEntity<ApiResponse<PagedResponse<JobSummaryResponse>>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) WorkMode workMode,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(required = false) ExperienceLevel experienceLevel,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) String skill,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.searchPublicJobs(
                keyword, location, workMode, employmentType, experienceLevel,
                categoryId, companyId, minSalary, maxSalary, skill, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job details by ID")
    public ResponseEntity<ApiResponse<JobDetailResponse>> getJob(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.getJobDetails(id, currentUser)));
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Create a job posting (Recruiter)")
    public ResponseEntity<ApiResponse<JobDetailResponse>> createJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job posted successfully.", jobService.createJob(currentUser.getId(), request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update a job posting (Recruiter owner company)")
    public ResponseEntity<ApiResponse<JobDetailResponse>> updateJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Job updated.",
                jobService.updateJob(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Close a job posting (Recruiter owner company)")
    public ResponseEntity<ApiResponse<Void>> closeJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        jobService.closeOrDeleteJob(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Job closed successfully."));
    }

    @PostMapping("/{id}/report")
    @Operation(summary = "Report a fraudulent or inappropriate job posting")
    public ResponseEntity<ApiResponse<Void>> reportJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody JobReportRequest request) {
        jobService.reportJob(currentUser.getId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.message("Report submitted for administrator review."));
    }
}
