package com.hireflow.specification;

import com.hireflow.entity.CandidateProfile;
import com.hireflow.entity.JobApplication;
import com.hireflow.entity.User;
import com.hireflow.enums.ApplicationStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ApplicationSpecification {

    private ApplicationSpecification() {
    }

    public static Specification<JobApplication> forCompany(
            Long companyId, Long jobId, ApplicationStatus status, String keyword) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("job").get("company").get("id"), companyId));

            if (jobId != null) {
                predicates.add(cb.equal(root.get("job").get("id"), jobId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                Join<JobApplication, CandidateProfile> cpJoin = root.join("candidate", JoinType.INNER);
                Join<CandidateProfile, User> userJoin = cpJoin.join("user", JoinType.INNER);
                predicates.add(cb.or(
                        cb.like(cb.lower(userJoin.get("fullName")), pattern),
                        cb.like(cb.lower(userJoin.get("email")), pattern),
                        cb.like(cb.lower(cpJoin.get("headline")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
