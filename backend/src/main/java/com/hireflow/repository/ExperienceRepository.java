package com.hireflow.repository;

import com.hireflow.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {
    List<Experience> findByCandidateIdOrderByStartDateDesc(Long candidateId);
    Optional<Experience> findByIdAndCandidateId(Long id, Long candidateId);
}
