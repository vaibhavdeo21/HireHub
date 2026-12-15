package com.hireflow.repository;

import com.hireflow.entity.Interview;
import com.hireflow.enums.InterviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    @EntityGraph(attributePaths = {"application", "application.job", "application.job.company", "recruiter", "recruiter.user", "candidate", "candidate.user"})
    Optional<Interview> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"application", "application.job", "application.job.company", "recruiter", "recruiter.user"})
    Page<Interview> findByCandidateIdOrderByScheduledStartAsc(Long candidateId, Pageable pageable);

    @EntityGraph(attributePaths = {"application", "application.job", "candidate", "candidate.user"})
    Page<Interview> findByRecruiterCompanyIdOrderByScheduledStartAsc(Long companyId, Pageable pageable);

    @Query("""
            SELECT COUNT(i) > 0 FROM Interview i
            WHERE i.recruiter.id = :recruiterId
              AND i.status IN :activeStatuses
              AND (:excludeId IS NULL OR i.id <> :excludeId)
              AND i.scheduledStart < :end
              AND i.scheduledEnd > :start
            """)
    boolean hasRecruiterConflict(
            @Param("recruiterId") Long recruiterId,
            @Param("activeStatuses") Collection<InterviewStatus> activeStatuses,
            @Param("start") Instant start,
            @Param("end") Instant end,
            @Param("excludeId") Long excludeId);

    @Query("""
            SELECT COUNT(i) > 0 FROM Interview i
            WHERE i.candidate.id = :candidateId
              AND i.status IN :activeStatuses
              AND (:excludeId IS NULL OR i.id <> :excludeId)
              AND i.scheduledStart < :end
              AND i.scheduledEnd > :start
            """)
    boolean hasCandidateConflict(
            @Param("candidateId") Long candidateId,
            @Param("activeStatuses") Collection<InterviewStatus> activeStatuses,
            @Param("start") Instant start,
            @Param("end") Instant end,
            @Param("excludeId") Long excludeId);

    List<Interview> findByApplicationIdOrderByScheduledStartAsc(Long applicationId);
    long countByCandidateIdAndStatusIn(Long candidateId, Collection<InterviewStatus> statuses);
}
