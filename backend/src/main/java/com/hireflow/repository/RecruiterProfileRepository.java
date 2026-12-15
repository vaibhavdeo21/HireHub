package com.hireflow.repository;

import com.hireflow.entity.RecruiterProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RecruiterProfileRepository extends JpaRepository<RecruiterProfile, Long> {
    @EntityGraph(attributePaths = {"user", "company"})
    Optional<RecruiterProfile> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RecruiterProfile r WHERE r.id = :id")
    Optional<RecruiterProfile> findLockedById(@Param("id") Long id);
}
