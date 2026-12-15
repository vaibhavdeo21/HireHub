package com.hireflow.service;

import com.hireflow.dto.response.ResumeResponse;
import com.hireflow.entity.CandidateProfile;
import com.hireflow.entity.RecruiterProfile;
import com.hireflow.entity.Resume;
import com.hireflow.enums.Role;
import com.hireflow.exception.ConflictException;
import com.hireflow.exception.ForbiddenOperationException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.CandidateProfileRepository;
import com.hireflow.repository.JobApplicationRepository;
import com.hireflow.repository.RecruiterProfileRepository;
import com.hireflow.repository.ResumeRepository;
import com.hireflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    public record ResumeDownload(Resource resource, String originalFilename, String contentType) {
    }

    private final ResumeRepository resumeRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public ResumeResponse uploadResume(Long userId, MultipartFile file, boolean makeDefault) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));

        FileStorageService.StoredFile stored = fileStorageService.storePdfResume(file);

        List<Resume> existing = resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidate.getId());
        boolean shouldBeDefault = makeDefault || existing.isEmpty();
        if (shouldBeDefault && !existing.isEmpty()) {
            resumeRepository.clearDefaultForCandidate(candidate.getId());
        }

        Resume resume = Resume.builder()
                .candidate(candidate)
                .originalFilename(stored.originalFilename())
                .storedFilename(stored.storedFilename())
                .storagePath(stored.storagePath())
                .contentType(stored.contentType())
                .fileSize(stored.size())
                .isDefault(shouldBeDefault)
                .build();

        return ResumeResponse.from(resumeRepository.save(resume));
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> listMyResumes(Long userId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        return resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidate.getId())
                .stream().map(ResumeResponse::from).toList();
    }

    @Transactional
    public ResumeResponse setDefaultResume(Long userId, Long resumeId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Resume resume = resumeRepository.findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        resumeRepository.clearDefaultForCandidate(candidate.getId());
        resume.setDefault(true);
        return ResumeResponse.from(resumeRepository.save(resume));
    }

    @Transactional
    public void deleteResume(Long userId, Long resumeId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Resume resume = resumeRepository.findByIdAndCandidateId(resumeId, candidate.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        if (jobApplicationRepository.existsByResumeIdAndCandidateId(resumeId, candidate.getId())) {
            throw new ConflictException("Cannot delete a resume that is attached to existing job applications.");
        }

        String path = resume.getStoragePath();
        boolean wasDefault = resume.isDefault();
        resumeRepository.delete(resume);
        fileStorageService.deleteQuietly(path);

        if (wasDefault) {
            resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidate.getId())
                    .stream().findFirst().ifPresent(next -> {
                        next.setDefault(true);
                        resumeRepository.save(next);
                    });
        }
    }

    @Transactional(readOnly = true)
    public ResumeDownload downloadResume(Long resumeId, UserPrincipal currentUser) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        boolean authorized = isAuthorizedToDownload(resume, currentUser);
        if (!authorized) {
            throw new ForbiddenOperationException("You are not authorized to download this resume.");
        }

        Resource resource = fileStorageService.loadAsResource(resume.getStoragePath());
        return new ResumeDownload(resource, resume.getOriginalFilename(), resume.getContentType());
    }

    private boolean isAuthorizedToDownload(Resume resume, UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return true;
        }
        if (currentUser.getRole() == Role.CANDIDATE) {
            return resume.getCandidate().getUser().getId().equals(currentUser.getId());
        }
        if (currentUser.getRole() == Role.RECRUITER) {
            RecruiterProfile recruiter = recruiterProfileRepository.findByUserId(currentUser.getId())
                    .orElse(null);
            if (recruiter == null || recruiter.getCompany() == null) {
                return false;
            }
            return jobApplicationRepository.existsResumeForCompanyApplication(
                    resume.getId(), recruiter.getCompany().getId());
        }
        return false;
    }
}
