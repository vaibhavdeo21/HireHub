package com.hireflow.controller;

import com.hireflow.dto.request.*;
import com.hireflow.dto.response.*;
import com.hireflow.security.UserPrincipal;
import com.hireflow.service.CandidateService;
import com.hireflow.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/candidates/me")
@RequiredArgsConstructor
@Tag(name = "Candidate Profile", description = "Candidate profile, education, experience, skills, and resumes")
public class CandidateController {

    private final CandidateService candidateService;
    private final ResumeService resumeService;

    @GetMapping
    @Operation(summary = "Get current candidate's full profile")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(candidateService.getMyProfile(currentUser.getId())));
    }

    @PutMapping
    @Operation(summary = "Update current candidate's profile")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CandidateProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated.",
                candidateService.updateMyProfile(currentUser.getId(), request)));
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload candidate profile picture")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> uploadAvatar(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Profile picture updated.",
                candidateService.uploadProfilePicture(currentUser.getId(), file)));
    }

    @PostMapping("/educations")
    public ResponseEntity<ApiResponse<EducationResponse>> addEducation(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody EducationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Education added.", candidateService.addEducation(currentUser.getId(), request)));
    }

    @PutMapping("/educations/{id}")
    public ResponseEntity<ApiResponse<EducationResponse>> updateEducation(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody EducationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Education updated.",
                candidateService.updateEducation(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/educations/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        candidateService.deleteEducation(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Education deleted."));
    }

    @PostMapping("/experiences")
    public ResponseEntity<ApiResponse<ExperienceResponse>> addExperience(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody ExperienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Experience added.", candidateService.addExperience(currentUser.getId(), request)));
    }

    @PutMapping("/experiences/{id}")
    public ResponseEntity<ApiResponse<ExperienceResponse>> updateExperience(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ExperienceRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Experience updated.",
                candidateService.updateExperience(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/experiences/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        candidateService.deleteExperience(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Experience deleted."));
    }

    @PostMapping("/certifications")
    public ResponseEntity<ApiResponse<CertificationResponse>> addCertification(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CertificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Certification added.",
                        candidateService.addCertification(currentUser.getId(), request)));
    }

    @PutMapping("/certifications/{id}")
    public ResponseEntity<ApiResponse<CertificationResponse>> updateCertification(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody CertificationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Certification updated.",
                candidateService.updateCertification(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/certifications/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCertification(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        candidateService.deleteCertification(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Certification deleted."));
    }

    @PostMapping("/skills")
    public ResponseEntity<ApiResponse<CandidateSkillResponse>> addSkill(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CandidateSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Skill added.", candidateService.addSkill(currentUser.getId(), request)));
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<ApiResponse<Void>> removeSkill(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        candidateService.removeSkill(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Skill removed."));
    }

    @GetMapping("/resumes")
    public ResponseEntity<ApiResponse<List<ResumeResponse>>> listResumes(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.listMyResumes(currentUser.getId())));
    }

    @PostMapping(value = "/resumes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a PDF resume")
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "makeDefault", defaultValue = "false") boolean makeDefault) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resume uploaded.",
                        resumeService.uploadResume(currentUser.getId(), file, makeDefault)));
    }

    @PatchMapping("/resumes/{id}/default")
    public ResponseEntity<ApiResponse<ResumeResponse>> setDefaultResume(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Default resume updated.",
                resumeService.setDefaultResume(currentUser.getId(), id)));
    }

    @DeleteMapping("/resumes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id) {
        resumeService.deleteResume(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.message("Resume deleted."));
    }
}
