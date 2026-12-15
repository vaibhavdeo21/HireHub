package com.hireflow.repository;

import com.hireflow.entity.JobApplication;
import com.hireflow.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long>, JpaSpecificationExecutor<JobApplication> {

    @Override
    @EntityGraph(attributePaths = {"job", "job.company", "candidate", "candidate.user", "resume"})
    Page<JobApplication> findAll(Specification<JobApplication> spec, Pageable pageable);

    boolean existsByCandidateIdAndJobCompanyId(Long candidateId, Long companyId);

    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    boolean existsByResumeIdAndCandidateId(Long resumeId, Long candidateId);

    @EntityGraph(attributePaths = {"job", "job.company", "candidate", "candidate.user", "resume"})
    Optional<JobApplication> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"job", "job.company", "resume"})
    Page<JobApplication> findByCandidateIdOrderByAppliedAtDesc(Long candidateId, Pageable pageable);

    @EntityGraph(attributePaths = {"candidate", "candidate.user", "resume", "job"})
    Page<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId, Pageable pageable);

    long countByCandidateId(Long candidateId);

    long countByCandidateIdAndStatus(Long candidateId, ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM JobApplication a WHERE a.job.company.id = :companyId")
    long countByCompanyId(@Param("companyId") Long companyId);

    @Query("SELECT a.status, COUNT(a) FROM JobApplication a WHERE a.job.company.id = :companyId GROUP BY a.status")
    List<Object[]> countGroupedByStatusForCompany(@Param("companyId") Long companyId);

    @Query("SELECT COUNT(a) > 0 FROM JobApplication a WHERE a.resume.id = :resumeId AND a.job.company.id = :companyId")
    boolean existsResumeForCompanyApplication(@Param("resumeId") Long resumeId, @Param("companyId") Long companyId);
}
