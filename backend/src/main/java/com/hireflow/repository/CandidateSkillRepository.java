package com.hireflow.repository;

import com.hireflow.entity.CandidateSkill;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateSkillRepository extends JpaRepository<CandidateSkill, Long> {
    @EntityGraph(attributePaths = "skill")
    List<CandidateSkill> findByCandidateIdOrderBySkillNameAsc(Long candidateId);

    Optional<CandidateSkill> findByCandidateIdAndSkillId(Long candidateId, Long skillId);
    Optional<CandidateSkill> findByIdAndCandidateId(Long id, Long candidateId);
}
