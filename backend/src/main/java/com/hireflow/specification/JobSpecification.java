package com.hireflow.specification;

import com.hireflow.entity.Company;
import com.hireflow.entity.Job;
import com.hireflow.entity.JobSkill;
import com.hireflow.entity.Skill;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.WorkMode;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class JobSpecification {

    private JobSpecification() {
    }

    public static Specification<Job> searchPublicJobs(
            String keyword,
            String location,
            WorkMode workMode,
            EmploymentType employmentType,
            ExperienceLevel experienceLevel,
            Long categoryId,
            Long companyId,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            String skill) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                Join<Job, Company> companyJoin = root.join("company", JoinType.INNER);

                Subquery<Long> skillSubquery = query.subquery(Long.class);
                Root<JobSkill> jsRoot = skillSubquery.from(JobSkill.class);
                Join<JobSkill, Skill> sJoin = jsRoot.join("skill");
                skillSubquery.select(jsRoot.get("job").get("id"))
                        .where(cb.like(cb.lower(sJoin.get("name")), pattern));

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(companyJoin.get("name")), pattern),
                        root.get("id").in(skillSubquery)
                ));
            }

            if (location != null && !location.isBlank()) {
                String locPattern = "%" + location.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), locPattern));
            }

            if (workMode != null) {
                predicates.add(cb.equal(root.get("workMode"), workMode));
            }
            if (employmentType != null) {
                predicates.add(cb.equal(root.get("employmentType"), employmentType));
            }
            if (experienceLevel != null) {
                predicates.add(cb.equal(root.get("experienceLevel"), experienceLevel));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            if (minSalary != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("salaryMax"), minSalary));
            }
            if (maxSalary != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("salaryMin"), maxSalary));
            }

            if (skill != null && !skill.isBlank()) {
                String skillPattern = "%" + skill.trim().toLowerCase(Locale.ROOT) + "%";
                Subquery<Long> skillSub = query.subquery(Long.class);
                Root<JobSkill> jsRoot = skillSub.from(JobSkill.class);
                Join<JobSkill, Skill> sJoin = jsRoot.join("skill");
                skillSub.select(jsRoot.get("job").get("id"))
                        .where(cb.like(cb.lower(sJoin.get("name")), skillPattern));
                predicates.add(root.get("id").in(skillSub));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
