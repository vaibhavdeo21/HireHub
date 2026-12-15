package com.hireflow.repository;

import com.hireflow.entity.RecruiterProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecruiterProfileRepository extends JpaRepository<RecruiterProfile, Long> {
    @EntityGraph(attributePaths = {"user", "company"})
    Optional<RecruiterProfile> findByUserId(Long userId);
}
