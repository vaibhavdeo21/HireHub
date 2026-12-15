package com.hireflow.repository;

import com.hireflow.entity.CandidateProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<CandidateProfile> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CandidateProfile c WHERE c.id = :id")
    Optional<CandidateProfile> findLockedById(@Param("id") Long id);
}
