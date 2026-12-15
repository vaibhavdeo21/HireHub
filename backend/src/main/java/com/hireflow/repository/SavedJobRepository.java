package com.hireflow.repository;

import com.hireflow.entity.SavedJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    @EntityGraph(attributePaths = {"job", "job.company", "job.category"})
    Page<SavedJob> findByCandidateIdOrderBySavedAtDesc(Long candidateId, Pageable pageable);

    Optional<SavedJob> findByCandidateIdAndJobId(Long candidateId, Long jobId);
    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);
    long countByCandidateId(Long candidateId);
}
