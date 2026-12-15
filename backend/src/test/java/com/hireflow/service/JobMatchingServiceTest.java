package com.hireflow.service;

import com.hireflow.TestDatabaseCleaner;
import com.hireflow.dto.response.RecruitmentResponses;
import com.hireflow.entity.*;
import com.hireflow.enums.*;
import com.hireflow.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class JobMatchingServiceTest {

    @Autowired private TestDatabaseCleaner databaseCleaner;
    @Autowired private JobMatchingService jobMatchingService;
    @Autowired private JobSkillRepository jobSkillRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private CandidateSkillRepository candidateSkillRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private CandidateProfileRepository candidateProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        databaseCleaner.cleanAll();
    }

    @Test
    void ranksStrongSkillAndExperienceMatchAboveWeakMatch() {
        User candUser = userRepository.save(User.builder()
                .email("match-cand@hireflow.dev").passwordHash("hash")
                .fullName("Match Candidate").role(Role.CANDIDATE).status(UserStatus.ACTIVE).build());
        CandidateProfile candidate = candidateProfileRepository.save(CandidateProfile.builder()
                .user(candUser).location("Bengaluru").yearsOfExperience(3)
                .preferredWorkMode(WorkMode.REMOTE).preferredEmploymentType(EmploymentType.FULL_TIME).build());

        Skill java = skillRepository.save(Skill.builder().name("Java").normalizedName("java").build());
        Skill spring = skillRepository.save(Skill.builder().name("Spring Boot").normalizedName("spring boot").build());
        Skill python = skillRepository.save(Skill.builder().name("Python").normalizedName("python").build());

        candidateSkillRepository.save(CandidateSkill.builder().candidate(candidate).skill(java).build());
        candidateSkillRepository.save(CandidateSkill.builder().candidate(candidate).skill(spring).build());

        User recUser = userRepository.save(User.builder()
                .email("match-rec@hireflow.dev").passwordHash("hash")
                .fullName("Match Recruiter").role(Role.RECRUITER).status(UserStatus.ACTIVE).build());
        Company company = companyRepository.save(Company.builder()
                .name("Match Corp").slug("match-corp").verificationStatus(VerificationStatus.VERIFIED).build());
        RecruiterProfile recruiter = recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(recUser).company(company).build());

        Job strongJob = jobRepository.save(Job.builder()
                .company(company).recruiter(recruiter).title("Java Spring Engineer")
                .description("Backend role").location("Bengaluru").workMode(WorkMode.REMOTE)
                .employmentType(EmploymentType.FULL_TIME).experienceLevel(ExperienceLevel.MID)
                .minExperienceYears(2).maxExperienceYears(5).salaryMin(new BigDecimal("100000"))
                .status(JobStatus.OPEN).build());
        jobSkillRepository.save(JobSkill.builder().job(strongJob).skill(java).required(true).build());
        jobSkillRepository.save(JobSkill.builder().job(strongJob).skill(spring).required(true).build());

        Job weakJob = jobRepository.save(Job.builder()
                .company(company).recruiter(recruiter).title("Senior Python Data Engineer")
                .description("Python data role").location("London").workMode(WorkMode.ONSITE)
                .employmentType(EmploymentType.CONTRACT).experienceLevel(ExperienceLevel.SENIOR)
                .minExperienceYears(7).maxExperienceYears(10).status(JobStatus.OPEN).build());
        jobSkillRepository.save(JobSkill.builder().job(weakJob).skill(python).required(true).build());

        List<RecruitmentResponses.JobMatchResponse> recs =
                jobMatchingService.getRecommendationsForCandidate(candUser.getId(), 10);

        assertThat(recs).hasSize(2);
        assertThat(recs.get(0).job().title()).isEqualTo("Java Spring Engineer");
        assertThat(recs.get(0).overallMatchPercentage()).isEqualTo(100.0);
        assertThat(recs.get(0).matchingSkills()).containsExactlyInAnyOrder("Java", "Spring Boot");
        assertThat(recs.get(0).missingSkills()).isEmpty();

        assertThat(recs.get(1).job().title()).isEqualTo("Senior Python Data Engineer");
        assertThat(recs.get(1).overallMatchPercentage()).isLessThan(30.0);
        assertThat(recs.get(1).missingSkills()).containsExactly("Python");
    }
}
