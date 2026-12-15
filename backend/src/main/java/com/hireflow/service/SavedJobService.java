package com.hireflow.service;

import com.hireflow.dto.response.JobSkillResponse;
import com.hireflow.dto.response.JobSummaryResponse;
import com.hireflow.dto.response.PagedResponse;
import com.hireflow.entity.CandidateProfile;
import com.hireflow.entity.Job;
import com.hireflow.entity.SavedJob;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.CandidateProfileRepository;
import com.hireflow.repository.JobRepository;
import com.hireflow.repository.JobSkillRepository;
import com.hireflow.repository.SavedJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;

    @Transactional(readOnly = true)
    public PagedResponse<JobSummaryResponse> listSavedJobs(Long userId, Pageable pageable) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Page<SavedJob> savedPage = savedJobRepository.findByCandidateIdOrderBySavedAtDesc(candidate.getId(), pageable);

        List<Long> jobIds = savedPage.getContent().stream().map(sj -> sj.getJob().getId()).toList();
        Map<Long, List<JobSkillResponse>> skillsByJob = jobIds.isEmpty()
                ? Map.of()
                : jobSkillRepository.findByJobIdIn(jobIds).stream()
                        .collect(Collectors.groupingBy(
                                js -> js.getJob().getId(),
                                Collectors.mapping(JobSkillResponse::from, Collectors.toList())
                        ));

        Page<JobSummaryResponse> mapped = savedPage.map(sj ->
                JobSummaryResponse.of(sj.getJob(), skillsByJob.getOrDefault(sj.getJob().getId(), List.of())));
        return PagedResponse.from(mapped);
    }

    @Transactional
    public void saveJob(Long userId, Long jobId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));

        if (!savedJobRepository.existsByCandidateIdAndJobId(candidate.getId(), jobId)) {
            savedJobRepository.save(SavedJob.builder().candidate(candidate).job(job).build());
        }
    }

    @Transactional
    public void unsaveJob(Long userId, Long jobId) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found."));
        savedJobRepository.findByCandidateIdAndJobId(candidate.getId(), jobId)
                .ifPresent(savedJobRepository::delete);
    }
}
