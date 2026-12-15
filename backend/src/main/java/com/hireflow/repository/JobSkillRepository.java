package com.hireflow.repository;

import com.hireflow.entity.JobSkill;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobSkillRepository extends JpaRepository<JobSkill, Long> {
    @EntityGraph(attributePaths = "skill")
    List<JobSkill> findByJobId(Long jobId);

    @EntityGraph(attributePaths = "skill")
    List<JobSkill> findByJobIdIn(List<Long> jobIds);

    void deleteByJobId(Long jobId);
}
