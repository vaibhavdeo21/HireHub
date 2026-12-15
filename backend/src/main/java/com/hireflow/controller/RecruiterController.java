package com.hireflow.controller;

import com.hireflow.dto.request.CompanyRequest;
import com.hireflow.dto.request.JobRequest;
import com.hireflow.dto.request.JobStatusUpdateRequest;
import com.hireflow.dto.request.RecruiterProfileUpdateRequest;
import com.hireflow.dto.response.*;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.CompanyService;
import com.hireflow.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/recruiters")
@RequiredArgsConstructor
@Tag(name = "Recruiter Workspace", description = "Recruiter profile, company management, and company job postings")
public class RecruiterController {

    private final CompanyService companyService;
    private final JobService jobService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<RecruiterProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(companyService.getMyRecruiterProfile(currentUser.getId())));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<RecruiterProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody RecruiterProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Recruiter profile updated.",
                companyService.updateMyRecruiterProfile(currentUser.getId(), request)));
    }

    @GetMapping("/company")
    public ResponseEntity<ApiResponse<CompanyResponse>> getMyCompany(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(companyService.getMyCompany(currentUser.getId())));
    }

    @PutMapping("/company")
    @Operation(summary = "Create or update recruiter's company profile")
    public ResponseEntity<ApiResponse<CompanyResponse>> upsertMyCompany(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Company profile saved.",
                companyService.upsertMyCompany(currentUser.getId(), request)));
    }

    @PostMapping(value = "/company/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CompanyResponse>> uploadCompanyLogo(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Company logo updated.",
                companyService.uploadCompanyLogo(currentUser.getId(), file)));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<PagedResponse<JobSummaryResponse>>> getMyJobs(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.getMyCompanyJobs(currentUser.getId(), pageable)));
    }

    @PostMapping("/jobs")
    public ResponseEntity<ApiResponse<JobDetailResponse>> createJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job created.", jobService.createJob(currentUser.getId(), request)));
    }

    @PutMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<JobDetailResponse>> updateJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Job updated.",
                jobService.updateJob(currentUser.getId(), id, request)));
    }

    @PatchMapping("/jobs/{id}/status")
    public ResponseEntity<ApiResponse<JobDetailResponse>> updateJobStatus(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody JobStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Job status updated.",
                jobService.updateJobStatus(currentUser.getId(), id, request.status())));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<Void>> closeJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        jobService.closeOrDeleteJob(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Job closed."));
    }
}
