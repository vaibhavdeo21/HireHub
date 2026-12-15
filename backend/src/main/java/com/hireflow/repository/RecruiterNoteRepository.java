package com.hireflow.repository;

import com.hireflow.entity.RecruiterNote;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecruiterNoteRepository extends JpaRepository<RecruiterNote, Long> {
    @EntityGraph(attributePaths = {"recruiter", "recruiter.user"})
    List<RecruiterNote> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}
