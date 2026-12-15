package com.hireflow.controller;

import com.hireflow.dto.response.ApiResponse;
import com.hireflow.dto.response.JobSummaryResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.SavedJobService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/candidates/me/saved-jobs")
@RequiredArgsConstructor
@Tag(name = "Saved Jobs", description = "Candidate favourite jobs")
public class SavedJobController {

    private final SavedJobService savedJobService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<JobSummaryResponse>>> listSavedJobs(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(savedJobService.listSavedJobs(currentUser.getId(), pageable)));
    }

    @PostMapping("/{jobId}")
    public ResponseEntity<ApiResponse<Void>> saveJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long jobId) {
        savedJobService.saveJob(currentUser.getId(), jobId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.message("Job saved to favourites."));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<ApiResponse<Void>> unsaveJob(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long jobId) {
        savedJobService.unsaveJob(currentUser.getId(), jobId);
        return ResponseEntity.ok(ApiResponse.message("Job removed from favourites."));
    }
}
