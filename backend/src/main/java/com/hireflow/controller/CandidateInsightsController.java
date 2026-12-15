package com.hireflow.controller;

import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.ApplicationService;
import com.hireflow.service.JobMatchingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Candidate Insights", description = "Candidate dashboard, applications, and smart job recommendations")
public class CandidateInsightsController {

    private final ApplicationService applicationService;
    private final JobMatchingService jobMatchingService;

    @GetMapping("/candidates/me/dashboard")
    @Operation(summary = "Get personalized candidate dashboard KPIs and top recommendations")
    public ResponseEntity<ApiResponse<RecruitmentResponses.CandidateDashboard>> dashboard(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getCandidateDashboard(currentUser.getId())));
    }

    @GetMapping("/candidates/me/applications")
    @Operation(summary = "List candidate's job applications")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.ApplicationSummary>>> applications(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 15) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getMyApplications(currentUser.getId(), pageable)));
    }

    @GetMapping("/candidates/me/recommendations")
    @Operation(summary = "Get weighted smart job recommendations for current candidate")
    public ResponseEntity<ApiResponse<List<RecruitmentResponses.JobMatchResponse>>> recommendations(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "20") int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return ResponseEntity.ok(ApiResponse.ok(
                jobMatchingService.getRecommendationsForCandidate(currentUser.getId(), safeLimit)));
    }

    @GetMapping("/jobs/{jobId}/match")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Compute transparent job match breakdown for a specific job")
    public ResponseEntity<ApiResponse<RecruitmentResponses.JobMatchResponse>> matchForJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long jobId) {
        return ResponseEntity.ok(ApiResponse.ok(
                jobMatchingService.calculateMatchForJob(currentUser.getId(), jobId)));
    }
}
