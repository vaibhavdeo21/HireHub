package com.hireflow.repository;

import com.hireflow.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNormalizedName(String normalizedName);
    List<Skill> findTop20ByNameContainingIgnoreCaseOrderByNameAsc(String query);
}
