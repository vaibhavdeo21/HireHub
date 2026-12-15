package com.hireflow.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireflow.dto.request.*;
import com.hireflow.entity.JobCategory;
import com.hireflow.entity.User;
import com.hireflow.enums.*;
import com.hireflow.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JobAndAdminIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private JobReportRepository jobReportRepository;
    @Autowired private SavedJobRepository savedJobRepository;
    @Autowired private JobSkillRepository jobSkillRepository;
    @Autowired private JobRepository jobRepository;
    @Autowired private JobCategoryRepository jobCategoryRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private CandidateSkillRepository candidateSkillRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private CertificationRepository certificationRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private CandidateProfileRepository candidateProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private UserRepository userRepository;

    private Long engineeringCatId;

    @BeforeEach
    void setup() {
        auditLogRepository.deleteAll();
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
        refreshTokenRepository.deleteAll();
        candidateProfileRepository.deleteAll();
        recruiterProfileRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();

        JobCategory cat = jobCategoryRepository.save(JobCategory.builder()
                .name("Backend Development")
                .slug("backend-development")
                .active(true)
                .build());
        engineeringCatId = cat.getId();
    }

    @Test
    void jobLifecycleSearchCompanyIsolationAndAdminModeration() throws Exception {
        String rec1Token = register("rec1@acme.dev", Role.RECRUITER, "Acme Recruiter", "Acme Tech");
        String rec2Token = register("rec2@other.dev", Role.RECRUITER, "Other Recruiter", "Other Inc");
        String candToken = register("cand@hireflow.dev", Role.CANDIDATE, "Alice Candidate", null);

        // Seed Admin directly in repository (never via public register)
        userRepository.save(User.builder()
                .email("admin@hireflow.dev")
                .passwordHash(passwordEncoder.encode("AdminPass1"))
                .fullName("Platform Admin")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build());
        String adminToken = login("admin@hireflow.dev", "AdminPass1");

        // Recruiter 1 updates company
        CompanyRequest compReq = new CompanyRequest(
                "Acme Cloud Technologies", "Cloud infrastructure leader",
                "https://acme.example.com", "Cloud Software", "200-500", "Remote");
        MvcResult compRes = mockMvc.perform(put("/api/v1/recruiters/company")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(compReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Acme Cloud Technologies"))
                .andReturn();
        long companyId = objectMapper.readTree(compRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Recruiter 1 creates a job
        JobRequest jobReq = new JobRequest(
                "Senior Java Backend Engineer",
                "Build scalable Spring Boot microservices and PostgreSQL pipelines for HireFlow.",
                "3+ years Java 21, Spring Boot, PostgreSQL",
                "Bengaluru",
                WorkMode.REMOTE,
                EmploymentType.FULL_TIME,
                ExperienceLevel.SENIOR,
                3, 7,
                new BigDecimal("110000"), new BigDecimal("150000"), "USD",
                engineeringCatId,
                LocalDate.now().plusDays(30),
                JobStatus.OPEN,
                List.of(
                        new JobRequest.JobSkillItem("Java", true),
                        new JobRequest.JobSkillItem("Spring Boot", true),
                        new JobRequest.JobSkillItem("Docker", false)
                )
        );

        MvcResult jobRes = mockMvc.perform(post("/api/v1/recruiters/jobs")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.skills.length()").value(3))
                .andReturn();
        long jobId = objectMapper.readTree(jobRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Recruiter 2 cannot modify Recruiter 1's job
        mockMvc.perform(put("/api/v1/recruiters/jobs/" + jobId)
                        .header("Authorization", "Bearer " + rec2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isForbidden());

        // Public search with filters
        mockMvc.perform(get("/api/v1/jobs/search")
                        .param("keyword", "Spring")
                        .param("workMode", "REMOTE")
                        .param("minSalary", "120000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].title").value("Senior Java Backend Engineer"));

        // Candidate saves & unsaves job
        mockMvc.perform(post("/api/v1/candidates/me/saved-jobs/" + jobId)
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/v1/candidates/me/saved-jobs")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        // Candidate cannot access admin endpoints
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isForbidden());

        // Admin verifies company
        mockMvc.perform(patch("/api/v1/admin/companies/" + companyId + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminRequests.CompanyVerificationUpdate(VerificationStatus.VERIFIED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"));

        // Candidate reports job -> Admin resolves and removes job
        mockMvc.perform(post("/api/v1/jobs/" + jobId + "/report")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new JobReportRequest("Misleading compensation", "Test moderation workflow"))))
                .andExpect(status().isCreated());

        MvcResult reportsRes = mockMvc.perform(get("/api/v1/admin/reports")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andReturn();
        long reportId = objectMapper.readTree(reportsRes.getResponse().getContentAsString())
                .path("data").path("content").get(0).path("id").asLong();

        mockMvc.perform(patch("/api/v1/admin/reports/" + reportId + "/resolve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AdminRequests.ReportResolutionUpdate(
                                        ReportStatus.RESOLVED_REMOVED, "Confirmed violation"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED_REMOVED"));

        // Removed job no longer appears in public search
        mockMvc.perform(get("/api/v1/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        // Admin dashboard & audit logs
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCompanies").value(2));
        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }

    private String register(String email, Role role, String name, String companyName) throws Exception {
        RegisterRequest req = new RegisterRequest(email, "SecurePass1", name, null, role, companyName, null);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    private String login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }
}
