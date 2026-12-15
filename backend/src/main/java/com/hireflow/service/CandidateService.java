package com.hireflow.service;

import com.hireflow.dto.request.*;
import com.hireflow.dto.response.*;
import com.hireflow.entity.*;
import com.hireflow.enums.SkillProficiency;
import com.hireflow.exception.BadRequestException;
import com.hireflow.exception.ConflictException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final EducationRepository educationRepository;
    private final ExperienceRepository experienceRepository;
    private final CertificationRepository certificationRepository;
    private final SkillRepository skillRepository;
    private final CandidateSkillRepository candidateSkillRepository;
    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile(Long userId) {
        CandidateProfile profile = findProfileByUserId(userId);
        return buildFullResponse(profile);
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getProfileById(Long candidateProfileId) {
        CandidateProfile profile = candidateProfileRepository.findById(candidateProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        return buildFullResponse(profile);
    }

    @Transactional
    public CandidateProfileResponse updateMyProfile(Long userId, CandidateProfileUpdateRequest request) {
        CandidateProfile profile = findProfileByUserId(userId);
        User user = profile.getUser();

        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone() != null ? request.phone().trim() : null);
        userRepository.save(user);

        profile.setHeadline(trimOrNull(request.headline()));
        profile.setSummary(trimOrNull(request.summary()));
        profile.setLocation(trimOrNull(request.location()));
        if (request.yearsOfExperience() != null) {
            profile.setYearsOfExperience(request.yearsOfExperience());
        }
        profile.setPreferredWorkMode(request.preferredWorkMode());
        profile.setPreferredEmploymentType(request.preferredEmploymentType());
        profile.setExpectedSalary(request.expectedSalary());
        if (request.openToWork() != null) {
            profile.setOpenToWork(request.openToWork());
        }
        candidateProfileRepository.save(profile);

        return buildFullResponse(profile);
    }

    @Transactional
    public UserSummaryResponse uploadProfilePicture(Long userId, MultipartFile file) {
        CandidateProfile profile = findProfileByUserId(userId);
        User user = profile.getUser();

        String oldUrl = user.getProfilePictureUrl();
        FileStorageService.StoredFile stored = fileStorageService.storeImage(file, "avatars");
        user.setProfilePictureUrl("/api/v1/files/" + stored.storagePath());
        user = userRepository.save(user);

        if (oldUrl != null && oldUrl.startsWith("/api/v1/files/")) {
            fileStorageService.deleteQuietly(oldUrl.substring("/api/v1/files/".length()));
        }
        return UserSummaryResponse.from(user);
    }

    @Transactional
    public EducationResponse addEducation(Long userId, EducationRequest request) {
        validateDateRange(request.startDate(), request.endDate(), "Education end date cannot precede start date.");
        CandidateProfile profile = findProfileByUserId(userId);
        Education education = Education.builder()
                .candidate(profile)
                .institution(request.institution().trim())
                .degree(request.degree().trim())
                .fieldOfStudy(trimOrNull(request.fieldOfStudy()))
                .startDate(request.startDate())
                .endDate(request.endDate())
                .grade(trimOrNull(request.grade()))
                .description(trimOrNull(request.description()))
                .build();
        return EducationResponse.from(educationRepository.save(education));
    }

    @Transactional
    public EducationResponse updateEducation(Long userId, Long educationId, EducationRequest request) {
        validateDateRange(request.startDate(), request.endDate(), "Education end date cannot precede start date.");
        CandidateProfile profile = findProfileByUserId(userId);
        Education education = educationRepository.findByIdAndCandidateId(educationId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record not found."));

        education.setInstitution(request.institution().trim());
        education.setDegree(request.degree().trim());
        education.setFieldOfStudy(trimOrNull(request.fieldOfStudy()));
        education.setStartDate(request.startDate());
        education.setEndDate(request.endDate());
        education.setGrade(trimOrNull(request.grade()));
        education.setDescription(trimOrNull(request.description()));
        return EducationResponse.from(educationRepository.save(education));
    }

    @Transactional
    public void deleteEducation(Long userId, Long educationId) {
        CandidateProfile profile = findProfileByUserId(userId);
        Education education = educationRepository.findByIdAndCandidateId(educationId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Education record not found."));
        educationRepository.delete(education);
    }

    @Transactional
    public ExperienceResponse addExperience(Long userId, ExperienceRequest request) {
        if (!request.current()) {
            validateDateRange(request.startDate(), request.endDate(), "Experience end date cannot precede start date.");
        }
        CandidateProfile profile = findProfileByUserId(userId);
        Experience experience = Experience.builder()
                .candidate(profile)
                .companyName(request.companyName().trim())
                .jobTitle(request.jobTitle().trim())
                .location(trimOrNull(request.location()))
                .startDate(request.startDate())
                .endDate(request.current() ? null : request.endDate())
                .current(request.current())
                .description(trimOrNull(request.description()))
                .build();
        return ExperienceResponse.from(experienceRepository.save(experience));
    }

    @Transactional
    public ExperienceResponse updateExperience(Long userId, Long experienceId, ExperienceRequest request) {
        if (!request.current()) {
            validateDateRange(request.startDate(), request.endDate(), "Experience end date cannot precede start date.");
        }
        CandidateProfile profile = findProfileByUserId(userId);
        Experience experience = experienceRepository.findByIdAndCandidateId(experienceId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Experience record not found."));

        experience.setCompanyName(request.companyName().trim());
        experience.setJobTitle(request.jobTitle().trim());
        experience.setLocation(trimOrNull(request.location()));
        experience.setStartDate(request.startDate());
        experience.setCurrent(request.current());
        experience.setEndDate(request.current() ? null : request.endDate());
        experience.setDescription(trimOrNull(request.description()));
        return ExperienceResponse.from(experienceRepository.save(experience));
    }

    @Transactional
    public void deleteExperience(Long userId, Long experienceId) {
        CandidateProfile profile = findProfileByUserId(userId);
        Experience experience = experienceRepository.findByIdAndCandidateId(experienceId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Experience record not found."));
        experienceRepository.delete(experience);
    }

    @Transactional
    public CertificationResponse addCertification(Long userId, CertificationRequest request) {
        validateDateRange(request.issueDate(), request.expiryDate(),
                "Certification expiry date cannot precede issue date.");
        CandidateProfile profile = findProfileByUserId(userId);
        Certification cert = Certification.builder()
                .candidate(profile)
                .name(request.name().trim())
                .issuingOrganization(request.issuingOrganization().trim())
                .issueDate(request.issueDate())
                .expiryDate(request.expiryDate())
                .credentialId(trimOrNull(request.credentialId()))
                .credentialUrl(trimOrNull(request.credentialUrl()))
                .build();
        return CertificationResponse.from(certificationRepository.save(cert));
    }

    @Transactional
    public CertificationResponse updateCertification(Long userId, Long certId, CertificationRequest request) {
        validateDateRange(request.issueDate(), request.expiryDate(),
                "Certification expiry date cannot precede issue date.");
        CandidateProfile profile = findProfileByUserId(userId);
        Certification cert = certificationRepository.findByIdAndCandidateId(certId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Certification record not found."));

        cert.setName(request.name().trim());
        cert.setIssuingOrganization(request.issuingOrganization().trim());
        cert.setIssueDate(request.issueDate());
        cert.setExpiryDate(request.expiryDate());
        cert.setCredentialId(trimOrNull(request.credentialId()));
        cert.setCredentialUrl(trimOrNull(request.credentialUrl()));
        return CertificationResponse.from(certificationRepository.save(cert));
    }

    @Transactional
    public void deleteCertification(Long userId, Long certId) {
        CandidateProfile profile = findProfileByUserId(userId);
        Certification cert = certificationRepository.findByIdAndCandidateId(certId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Certification record not found."));
        certificationRepository.delete(cert);
    }

    @Transactional
    public CandidateSkillResponse addSkill(Long userId, CandidateSkillRequest request) {
        CandidateProfile profile = findProfileByUserId(userId);
        String cleanName = request.skillName().trim();
        String normalized = cleanName.toLowerCase(Locale.ROOT);

        Skill skill = skillRepository.findByNormalizedName(normalized)
                .orElseGet(() -> skillRepository.save(Skill.builder()
                        .name(cleanName)
                        .normalizedName(normalized)
                        .build()));

        if (candidateSkillRepository.findByCandidateIdAndSkillId(profile.getId(), skill.getId()).isPresent()) {
            throw new ConflictException("Skill '" + skill.getName() + "' is already added to your profile.");
        }

        CandidateSkill candidateSkill = CandidateSkill.builder()
                .candidate(profile)
                .skill(skill)
                .proficiencyLevel(request.proficiencyLevel() != null
                        ? request.proficiencyLevel() : SkillProficiency.INTERMEDIATE)
                .yearsOfExperience(request.yearsOfExperience() != null ? request.yearsOfExperience() : 1)
                .build();
        return CandidateSkillResponse.from(candidateSkillRepository.save(candidateSkill));
    }

    @Transactional
    public void removeSkill(Long userId, Long candidateSkillId) {
        CandidateProfile profile = findProfileByUserId(userId);
        CandidateSkill cs = candidateSkillRepository.findByIdAndCandidateId(candidateSkillId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate skill not found."));
        candidateSkillRepository.delete(cs);
    }

    public CandidateProfile findProfileByUserId(Long userId) {
        return candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
    }

    private CandidateProfileResponse buildFullResponse(CandidateProfile profile) {
        Long cid = profile.getId();
        List<EducationResponse> educations = educationRepository.findByCandidateIdOrderByStartDateDesc(cid)
                .stream().map(EducationResponse::from).toList();
        List<ExperienceResponse> experiences = experienceRepository.findByCandidateIdOrderByStartDateDesc(cid)
                .stream().map(ExperienceResponse::from).toList();
        List<CertificationResponse> certifications = certificationRepository.findByCandidateIdOrderByIssueDateDesc(cid)
                .stream().map(CertificationResponse::from).toList();
        List<CandidateSkillResponse> skills = candidateSkillRepository.findByCandidateIdOrderBySkillNameAsc(cid)
                .stream().map(CandidateSkillResponse::from).toList();
        List<ResumeResponse> resumes = resumeRepository.findByCandidateIdOrderByUploadedAtDesc(cid)
                .stream().map(ResumeResponse::from).toList();

        return CandidateProfileResponse.of(profile, educations, experiences, certifications, skills, resumes);
    }

    private void validateDateRange(java.time.LocalDate start, java.time.LocalDate end, String message) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new BadRequestException(message);
        }
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
