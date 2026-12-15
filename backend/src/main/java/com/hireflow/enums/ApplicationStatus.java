package com.hireflow.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Defines recruitment pipeline stages and enforces valid state transitions.
 */
public enum ApplicationStatus {
    APPLIED,
    UNDER_REVIEW,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    SELECTED,
    REJECTED,
    WITHDRAWN;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> RECRUITER_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        RECRUITER_TRANSITIONS.put(APPLIED, EnumSet.of(UNDER_REVIEW, SHORTLISTED, INTERVIEW_SCHEDULED, REJECTED));
        RECRUITER_TRANSITIONS.put(UNDER_REVIEW, EnumSet.of(SHORTLISTED, INTERVIEW_SCHEDULED, SELECTED, REJECTED));
        RECRUITER_TRANSITIONS.put(SHORTLISTED, EnumSet.of(INTERVIEW_SCHEDULED, SELECTED, REJECTED));
        RECRUITER_TRANSITIONS.put(INTERVIEW_SCHEDULED, EnumSet.of(SHORTLISTED, SELECTED, REJECTED));
        RECRUITER_TRANSITIONS.put(SELECTED, EnumSet.noneOf(ApplicationStatus.class));
        RECRUITER_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
        RECRUITER_TRANSITIONS.put(WITHDRAWN, EnumSet.noneOf(ApplicationStatus.class));
    }

    public boolean canRecruiterTransitionTo(ApplicationStatus target) {
        return RECRUITER_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(ApplicationStatus.class)).contains(target);
    }

    public boolean canCandidateWithdraw() {
        return this == APPLIED || this == UNDER_REVIEW || this == SHORTLISTED || this == INTERVIEW_SCHEDULED;
    }
}
