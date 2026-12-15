package com.hireflow;

import com.hireflow.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TestDatabaseCleaner {

    @Autowired private InterviewRepository interviewRepository;
    @Autowired private RecruiterNoteRepository recruiterNoteRepository;
    @Autowired private ApplicationStatusHistoryRepository statusHistoryRepository;
    @Autowired private JobApplicationRepository jobApplicationRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private JobReportRepository jobReportRepository;
    @Autowired private SavedJobRepository savedJobRepository;
    @Autowired private JobSkillRepository jobSkillRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private JobCategoryRepository jobCategoryRepository;
    @Autowired private CandidateSkillRepository candidateSkillRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private CertificationRepository certificationRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private CandidateProfileRepository candidateProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private UserRepository userRepository;

    public void cleanAll() {
        interviewRepository.deleteAll();
        recruiterNoteRepository.deleteAll();
        statusHistoryRepository.deleteAll();
        jobApplicationRepository.deleteAll();
        notificationRepository.deleteAll();
        jobReportRepository.deleteAll();
        savedJobRepository.deleteAll();
        jobSkillRepository.deleteAll();
        jobRepository.deleteAll();
        jobCategoryRepository.deleteAll();
        candidateSkillRepository.deleteAll();
        educationRepository.deleteAll();
        experienceRepository.deleteAll();
        certificationRepository.deleteAll();
        resumeRepository.deleteAll();
        skillRepository.deleteAll();
        auditLogRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        candidateProfileRepository.deleteAll();
        recruiterProfileRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();
    }
}
