package com.hireflow.controller;

import com.hireflow.dto.request.ApplicationStatusUpdateRequest;
import com.hireflow.dto.request.JobApplicationRequest;
import com.hireflow.dto.request.RecruiterNoteRequest;
import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Job application submission, pipeline tracking, and recruiter notes")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/jobs/{jobId}/applications")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Submit a job application (Candidate)")
    public ResponseEntity<ApiResponse<RecruitmentResponses.ApplicationDetail>> apply(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long jobId,
            @Valid @RequestBody(required = false) JobApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted.",
                        applicationService.applyForJob(currentUser.getId(), jobId, request)));
    }

    @GetMapping("/applications/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "List current candidate's applications")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.ApplicationSummary>>> myApplications(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 15) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getMyApplications(currentUser.getId(), pageable)));
    }

    @GetMapping("/applications/{id}")
    @Operation(summary = "Get application details and status timeline")
    public ResponseEntity<ApiResponse<RecruitmentResponses.ApplicationDetail>> getApplication(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getApplicationDetail(id, currentUser)));
    }

    @PatchMapping("/applications/{id}/withdraw")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Withdraw an eligible job application (Candidate)")
    public ResponseEntity<ApiResponse<RecruitmentResponses.ApplicationDetail>> withdraw(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn.",
                applicationService.withdrawApplication(currentUser.getId(), id)));
    }

    @PatchMapping("/applications/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Transition application pipeline status (Recruiter)")
    public ResponseEntity<ApiResponse<RecruitmentResponses.ApplicationDetail>> updateStatus(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Application status updated.",
                applicationService.updateStatusByRecruiter(currentUser.getId(), id, request)));
    }

    @GetMapping("/applications/{id}/notes")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "List private recruiter notes for an application")
    public ResponseEntity<ApiResponse<List<RecruitmentResponses.RecruiterNoteItem>>> listNotes(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getRecruiterNotes(currentUser.getId(), id)));
    }

    @PostMapping("/applications/{id}/notes")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Add a private recruiter note to an application")
    public ResponseEntity<ApiResponse<RecruitmentResponses.RecruiterNoteItem>> addNote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody RecruiterNoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Note added.",
                        applicationService.addRecruiterNote(currentUser.getId(), id, request)));
    }
}
