package com.hireflow.repository;

import com.hireflow.entity.Job;
import com.hireflow.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    @EntityGraph(attributePaths = {"company", "category", "recruiter", "recruiter.user"})
    Optional<Job> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"company", "category"})
    Page<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId, Pageable pageable);

    @EntityGraph(attributePaths = {"company", "category"})
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);

    List<Job> findByStatusAndClosingDateBetween(JobStatus status, LocalDate start, LocalDate end);

    long countByStatus(JobStatus status);
    long countByCompanyId(Long companyId);
    long countByCompanyIdAndStatus(Long companyId, JobStatus status);
}
