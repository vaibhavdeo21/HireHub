package com.hireflow.repository;

import com.hireflow.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {
    List<Education> findByCandidateIdOrderByStartDateDesc(Long candidateId);
    Optional<Education> findByIdAndCandidateId(Long id, Long candidateId);
}
