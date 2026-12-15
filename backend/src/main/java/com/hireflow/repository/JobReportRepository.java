package com.hireflow.repository;

import com.hireflow.entity.JobReport;
import com.hireflow.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobReportRepository extends JpaRepository<JobReport, Long> {
    @EntityGraph(attributePaths = {"job", "job.company", "reportedBy"})
    Page<JobReport> findByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "job.company", "reportedBy"})
    Page<JobReport> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(ReportStatus status);
}
