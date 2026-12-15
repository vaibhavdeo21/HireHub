package com.hireflow.repository;

import com.hireflow.entity.CandidateProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<CandidateProfile> findByUserId(Long userId);
}
