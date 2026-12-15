package com.hireflow.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireflow.dto.request.*;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.Role;
import com.hireflow.enums.SkillProficiency;
import com.hireflow.enums.WorkMode;
import com.hireflow.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CandidateModuleIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private CandidateSkillRepository candidateSkillRepository;
    @Autowired private EducationRepository educationRepository;
    @Autowired private ExperienceRepository experienceRepository;
    @Autowired private CertificationRepository certificationRepository;
    @Autowired private CandidateProfileRepository candidateProfileRepository;
    @Autowired private RecruiterProfileRepository recruiterProfileRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void cleanDb() {
        auditLogRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        resumeRepository.deleteAll();
        candidateSkillRepository.deleteAll();
        educationRepository.deleteAll();
        experienceRepository.deleteAll();
        certificationRepository.deleteAll();
        candidateProfileRepository.deleteAll();
        recruiterProfileRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void candidateProfileSectionsAndResumeSecurityFlow() throws Exception {
        String candidate1Token = registerAndGetToken("cand1@hireflow.dev", Role.CANDIDATE, "Candidate One");
        String candidate2Token = registerAndGetToken("cand2@hireflow.dev", Role.CANDIDATE, "Candidate Two");
        String recruiterToken = registerAndGetToken("rec@hireflow.dev", Role.RECRUITER, "Recruiter One");

        // Recruiter cannot access candidate endpoints
        mockMvc.perform(get("/api/v1/candidates/me")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isForbidden());

        // Update profile
        CandidateProfileUpdateRequest profileReq = new CandidateProfileUpdateRequest(
                "Candidate One Updated", "+1-555-2222", "Java Backend Developer",
                "Spring Boot & PostgreSQL engineer", "Bengaluru, India", 2,
                WorkMode.HYBRID, EmploymentType.FULL_TIME, new BigDecimal("120000"), true);

        mockMvc.perform(put("/api/v1/candidates/me")
                        .header("Authorization", "Bearer " + candidate1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.headline").value("Java Backend Developer"))
                .andExpect(jsonPath("$.data.yearsOfExperience").value(2));

        // Add education & skill (duplicate skill -> 409)
        EducationRequest eduReq = new EducationRequest(
                "National Institute of Technology", "B.Tech", "Computer Science",
                LocalDate.of(2022, 8, 1), LocalDate.of(2026, 5, 30), "8.9 CGPA", null);
        mockMvc.perform(post("/api/v1/candidates/me/educations")
                        .header("Authorization", "Bearer " + candidate1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eduReq)))
                .andExpect(status().isCreated());

        CandidateSkillRequest skillReq = new CandidateSkillRequest("Spring Boot", SkillProficiency.ADVANCED, 2);
        mockMvc.perform(post("/api/v1/candidates/me/skills")
                        .header("Authorization", "Bearer " + candidate1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(skillReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.skillName").value("Spring Boot"));

        mockMvc.perform(post("/api/v1/candidates/me/skills")
                        .header("Authorization", "Bearer " + candidate1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(skillReq)))
                .andExpect(status().isConflict());

        // Upload valid PDF resume
        byte[] pdfBytes = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile resumeFile = new MockMultipartFile(
                "file", "candidate_resume.pdf", "application/pdf", pdfBytes);

        MvcResult uploadResult = mockMvc.perform(multipart("/api/v1/candidates/me/resumes")
                        .file(resumeFile)
                        .header("Authorization", "Bearer " + candidate1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isDefault").value(true))
                .andReturn();

        long resumeId = objectMapper.readTree(uploadResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Owner can download
        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + candidate1Token))
                .andExpect(status().isOk());

        // Another candidate cannot download
        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + candidate2Token))
                .andExpect(status().isForbidden());

        // Unrelated recruiter cannot download
        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isForbidden());

        // Spoofed PDF rejected
        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "not-a-pdf".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/candidates/me/resumes")
                        .file(spoofed)
                        .header("Authorization", "Bearer " + candidate1Token))
                .andExpect(status().isBadRequest());
    }

    private String registerAndGetToken(String email, Role role, String name) throws Exception {
        RegisterRequest req = new RegisterRequest(
                email, "SecurePass1", name, null, role,
                role == Role.RECRUITER ? "TestOrg" : null, null);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
