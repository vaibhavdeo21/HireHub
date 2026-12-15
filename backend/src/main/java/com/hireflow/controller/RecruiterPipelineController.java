package com.hireflow.controller;

import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.CandidateProfileResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.enums.ApplicationStatus;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.ApplicationService;
import com.hireflow.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/recruiters")
@RequiredArgsConstructor
@Tag(name = "Recruiter Pipeline & Analytics", description = "Recruiter applicant review, pipeline, interviews, and analytics")
public class RecruiterPipelineController {

    private final ApplicationService applicationService;
    private final InterviewService interviewService;

    @GetMapping({"/dashboard", "/analytics"})
    @Operation(summary = "Get recruiter company dashboard and hiring pipeline analytics")
    public ResponseEntity<ApiResponse<RecruitmentResponses.RecruiterAnalytics>> analytics(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getRecruiterAnalytics(currentUser.getId())));
    }

    @GetMapping("/applications")
    @Operation(summary = "Search and filter all applicants across the recruiter's company")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.ApplicationSummary>>> listAllApplicants(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                applicationService.getCompanyApplications(currentUser.getId(), jobId, status, keyword, pageable)));
    }

    @GetMapping("/jobs/{jobId}/applications")
    @Operation(summary = "List applicants for a specific company job")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.ApplicationSummary>>> listJobApplicants(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "appliedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                applicationService.getCompanyApplications(currentUser.getId(), jobId, status, keyword, pageable)));
    }

    @GetMapping("/candidates/{candidateProfileId}")
    @Operation(summary = "View full profile of a candidate who applied to the recruiter's company")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> viewApplicantProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long candidateProfileId) {
        return ResponseEntity.ok(ApiResponse.ok(
                applicationService.getApplicantCandidateProfile(currentUser.getId(), candidateProfileId)));
    }

    @GetMapping("/interviews")
    @Operation(summary = "List interviews scheduled by the recruiter's company")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.InterviewItem>>> listCompanyInterviews(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(interviewService.getCompanyInterviews(currentUser.getId(), pageable)));
    }
}
