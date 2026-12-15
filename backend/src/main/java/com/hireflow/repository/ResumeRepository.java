package com.hireflow.repository;

import com.hireflow.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByCandidateIdOrderByUploadedAtDesc(Long candidateId);
    Optional<Resume> findByIdAndCandidateId(Long id, Long candidateId);
    Optional<Resume> findFirstByCandidateIdAndIsDefaultTrue(Long candidateId);

    @Modifying
    @Query("UPDATE Resume r SET r.isDefault = false WHERE r.candidate.id = :candidateId")
    int clearDefaultForCandidate(@Param("candidateId") Long candidateId);
}
