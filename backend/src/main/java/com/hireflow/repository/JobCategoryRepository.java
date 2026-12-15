package com.hireflow.repository;

import com.hireflow.entity.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobCategoryRepository extends JpaRepository<JobCategory, Long> {
    List<JobCategory> findByActiveTrueOrderByNameAsc();
    Optional<JobCategory> findBySlug(String slug);
    boolean existsByNameIgnoreCase(String name);
}
