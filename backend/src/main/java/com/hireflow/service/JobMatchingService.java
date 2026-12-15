package com.hireflow.service;

import com.hireflow.dto.response.JobSkillResponse;
import com.hireflow.dto.response.JobSummaryResponse;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.entity.*;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.WorkMode;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Transparent weighted job matching engine comparing candidate profile
 * (skills, years of experience, work mode/location, employment type) against open jobs.
 * Never uses protected personal attributes.
 */
@Service
@RequiredArgsConstructor
public class JobMatchingService {

    private static final double DEFAULT_WEIGHT_SKILLS = 0.50;
    private static final double DEFAULT_WEIGHT_EXPERIENCE = 0.25;
    private static final double DEFAULT_WEIGHT_LOCATION = 0.15;
    private static final double DEFAULT_WEIGHT_EMP_TYPE = 0.10;

    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateSkillRepository candidateSkillRepository;
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final PlatformSettingRepository platformSettingRepository;

    @Transactional(readOnly = true)
    public List<RecruitmentResponses.JobMatchResponse> getRecommendationsForCandidate(Long userId, int limit) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));

        Set<String> candidateSkills = loadCandidateSkillSet(candidate.getId());
        Weights weights = loadWeights();

        List<Job> openJobs = jobRepository.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN);
        if (openJobs.isEmpty()) {
            return List.of();
        }

        List<Long> jobIds = openJobs.stream().map(Job::getId).toList();
        Map<Long, List<JobSkill>> skillsByJob = jobSkillRepository.findByJobIdIn(jobIds).stream()
                .collect(Collectors.groupingBy(js -> js.getJob().getId()));

        return openJobs.stream()
                .map(job -> evaluateMatch(candidate, candidateSkills, job,
                        skillsByJob.getOrDefault(job.getId(), List.of()), weights))
                .sorted(Comparator.comparingDouble(RecruitmentResponses.JobMatchResponse::overallMatchPercentage).reversed())
                .limit(limit)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.JobMatchResponse calculateMatchForJob(Long userId, Long jobId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Job job = jobRepository.findWithDetailsById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        return calculateMatchForCandidateAndJob(candidate, job);
    }

    @Transactional(readOnly = true)
    public RecruitmentResponses.JobMatchResponse calculateMatchForCandidateAndJob(
            CandidateProfile candidate, Job job) {
        Set<String> candidateSkills = loadCandidateSkillSet(candidate.getId());
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());
        return evaluateMatch(candidate, candidateSkills, job, jobSkills, loadWeights());
    }

    private RecruitmentResponses.JobMatchResponse evaluateMatch(
            CandidateProfile candidate,
            Set<String> candidateSkillsNormalized,
            Job job,
            List<JobSkill> jobSkills,
            Weights weights) {

        List<String> matchingSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        double totalSkillWeight = 0.0;
        double matchedSkillWeight = 0.0;
        for (JobSkill js : jobSkills) {
            double w = js.isRequired() ? 2.0 : 1.0;
            totalSkillWeight += w;
            if (candidateSkillsNormalized.contains(js.getSkill().getNormalizedName())) {
                matchedSkillWeight += w;
                matchingSkills.add(js.getSkill().getName());
            } else {
                missingSkills.add(js.getSkill().getName());
            }
        }
        double skillsScore = totalSkillWeight == 0.0 ? 1.0 : (matchedSkillWeight / totalSkillWeight);

        int candidateYoe = candidate.getYearsOfExperience() != null ? candidate.getYearsOfExperience() : 0;
        int minYoe = job.getMinExperienceYears() != null ? job.getMinExperienceYears() : 0;
        Integer maxYoe = job.getMaxExperienceYears();

        double experienceScore;
        String expLabel;
        if (candidateYoe >= minYoe && (maxYoe == null || candidateYoe <= maxYoe)) {
            experienceScore = 1.0;
            expLabel = "IDEAL_MATCH";
        } else if (candidateYoe < minYoe) {
            int gap = minYoe - candidateYoe;
            if (gap == 1) {
                experienceScore = 0.70;
                expLabel = "SLIGHTLY_UNDERQUALIFIED";
            } else if (gap == 2) {
                experienceScore = 0.40;
                expLabel = "UNDERQUALIFIED";
            } else {
                experienceScore = 0.15;
                expLabel = "UNDERQUALIFIED";
            }
        } else {
            experienceScore = 0.85;
            expLabel = "OVERQUALIFIED";
        }

        double locationScore;
        String locLabel;
        boolean workModeMatch = candidate.getPreferredWorkMode() == null
                || candidate.getPreferredWorkMode() == job.getWorkMode();
        boolean locationMatch = candidate.getLocation() != null && job.getLocation() != null
                && (job.getLocation().toLowerCase(Locale.ROOT).contains(candidate.getLocation().toLowerCase(Locale.ROOT))
                || candidate.getLocation().toLowerCase(Locale.ROOT).contains(job.getLocation().toLowerCase(Locale.ROOT)));

        if (job.getWorkMode() == WorkMode.REMOTE && workModeMatch) {
            locationScore = 1.0;
            locLabel = "REMOTE_COMPATIBLE";
        } else if (locationMatch && workModeMatch) {
            locationScore = 1.0;
            locLabel = "EXACT_MATCH";
        } else if (locationMatch || workModeMatch) {
            locationScore = 0.65;
            locLabel = "PARTIAL_MATCH";
        } else {
            locationScore = 0.20;
            locLabel = "DIFFERENT_LOCATION";
        }

        double empTypeScore = (candidate.getPreferredEmploymentType() == null
                || candidate.getPreferredEmploymentType() == job.getEmploymentType()) ? 1.0 : 0.30;

        double totalWeight = weights.skills + weights.experience + weights.location + weights.employmentType;
        double weighted = (skillsScore * weights.skills
                + experienceScore * weights.experience
                + locationScore * weights.location
                + empTypeScore * weights.employmentType) / (totalWeight > 0 ? totalWeight : 1.0);

        double overallPct = Math.round(weighted * 1000.0) / 10.0;
        List<JobSkillResponse> skillResponses = jobSkills.stream().map(JobSkillResponse::from).toList();

        return new RecruitmentResponses.JobMatchResponse(
                JobSummaryResponse.of(job, skillResponses),
                overallPct,
                matchingSkills,
                missingSkills,
                expLabel,
                locLabel,
                Math.round(skillsScore * 1000.0) / 10.0,
                Math.round(experienceScore * 1000.0) / 10.0,
                Math.round(locationScore * 1000.0) / 10.0,
                Math.round(empTypeScore * 1000.0) / 10.0
        );
    }

    private Set<String> loadCandidateSkillSet(Long candidateId) {
        return candidateSkillRepository.findByCandidateIdOrderBySkillNameAsc(candidateId)
                .stream()
                .map(cs -> cs.getSkill().getNormalizedName())
                .collect(Collectors.toSet());
    }

    private Weights loadWeights() {
        return new Weights(
                parseWeight("matching.weight.skills", DEFAULT_WEIGHT_SKILLS),
                parseWeight("matching.weight.experience", DEFAULT_WEIGHT_EXPERIENCE),
                parseWeight("matching.weight.location", DEFAULT_WEIGHT_LOCATION),
                parseWeight("matching.weight.employment_type", DEFAULT_WEIGHT_EMP_TYPE)
        );
    }

    private double parseWeight(String key, double fallback) {
        return platformSettingRepository.findById(key)
                .map(s -> {
                    try {
                        return Double.parseDouble(s.getSettingValue());
                    } catch (NumberFormatException ex) {
                        return fallback;
                    }
                })
                .orElse(fallback);
    }

    private record Weights(double skills, double experience, double location, double employmentType) {
    }
}
