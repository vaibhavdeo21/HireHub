package com.hireflow.repository;

import com.hireflow.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByCandidateIdOrderByIssueDateDesc(Long candidateId);
    Optional<Certification> findByIdAndCandidateId(Long id, Long candidateId);
}
