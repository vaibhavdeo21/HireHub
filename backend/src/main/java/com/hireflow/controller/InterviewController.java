package com.hireflow.controller;

import com.hireflow.dto.request.InterviewRequests;
import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.enums.Role;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.InterviewService;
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

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "Interview scheduling and conflict-checked management")
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Schedule an interview with conflict detection (Recruiter)")
    public ResponseEntity<ApiResponse<RecruitmentResponses.InterviewItem>> schedule(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody InterviewRequests.CreateInterview request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview scheduled.",
                        interviewService.scheduleInterview(currentUser.getId(), request)));
    }

    @GetMapping("/me")
    @Operation(summary = "Get interviews for current candidate or recruiter company")
    public ResponseEntity<ApiResponse<PagedResponse<RecruitmentResponses.InterviewItem>>> myInterviews(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable) {
        PagedResponse<RecruitmentResponses.InterviewItem> page = currentUser.getRole() == Role.RECRUITER
                ? interviewService.getCompanyInterviews(currentUser.getId(), pageable)
                : interviewService.getMyCandidateInterviews(currentUser.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.ok(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get interview details")
    public ResponseEntity<ApiResponse<RecruitmentResponses.InterviewItem>> getById(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(interviewService.getInterviewById(id, currentUser)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update or reschedule an interview (Recruiter)")
    public ResponseEntity<ApiResponse<RecruitmentResponses.InterviewItem>> update(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequests.UpdateInterview request) {
        return ResponseEntity.ok(ApiResponse.ok("Interview updated.",
                interviewService.updateInterview(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Cancel a scheduled interview (Recruiter)")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        interviewService.cancelInterview(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Interview cancelled."));
    }
}
