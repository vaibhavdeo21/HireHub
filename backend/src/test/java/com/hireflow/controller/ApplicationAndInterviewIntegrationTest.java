package com.hireflow.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireflow.TestDatabaseCleaner;
import com.hireflow.dto.request.*;
import com.hireflow.enums.*;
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

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationAndInterviewIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private TestDatabaseCleaner databaseCleaner;

    @BeforeEach
    void cleanDb() {
        databaseCleaner.cleanAll();
    }

    @Test
    void endToEndApplicationPipelineNotesInterviewsAndNotifications() throws Exception {
        String rec1Token = register("hr@alpha.dev", Role.RECRUITER, "Alpha HR", "Alpha Systems");
        String rec2Token = register("hr@beta.dev", Role.RECRUITER, "Beta HR", "Beta Corp");
        String candToken = register("dev@hireflow.dev", Role.CANDIDATE, "Sam Developer", null);

        // Candidate adds skill + uploads PDF resume
        mockMvc.perform(post("/api/v1/candidates/me/skills")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CandidateSkillRequest("Java", SkillProficiency.ADVANCED, 3))))
                .andExpect(status().isCreated());

        MockMultipartFile pdf = new MockMultipartFile(
                "file", "sam_resume.pdf", "application/pdf", "%PDF-1.4\nresume".getBytes(StandardCharsets.UTF_8));
        MvcResult resumeRes = mockMvc.perform(multipart("/api/v1/candidates/me/resumes")
                        .file(pdf)
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isCreated())
                .andReturn();
        long resumeId = objectMapper.readTree(resumeRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Recruiter 1 posts two jobs
        long job1Id = createJob(rec1Token, "Java Developer");
        long job2Id = createJob(rec1Token, "Platform Engineer");

        // Candidate views recommendations
        mockMvc.perform(get("/api/v1/candidates/me/recommendations")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // Candidate applies to job 1
        MvcResult applyRes = mockMvc.perform(post("/api/v1/jobs/" + job1Id + "/applications")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new JobApplicationRequest(resumeId, "Excited to contribute to Alpha Systems."))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("APPLIED"))
                .andExpect(jsonPath("$.data.matchScoreSnapshot").isNumber())
                .andReturn();
        long app1Id = objectMapper.readTree(applyRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Duplicate application blocked (409)
        mockMvc.perform(post("/api/v1/jobs/" + job1Id + "/applications")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new JobApplicationRequest(resumeId, "Duplicate"))))
                .andExpect(status().isConflict());

        // Authorized recruiter downloads applicant's resume (200); unrelated recruiter gets 403
        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + rec1Token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/resumes/" + resumeId + "/download")
                        .header("Authorization", "Bearer " + rec2Token))
                .andExpect(status().isForbidden());

        // Recruiter 1 adds private note; candidate cannot see it
        mockMvc.perform(post("/api/v1/applications/" + app1Id + "/notes")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RecruiterNoteRequest("Strong Java fundamentals"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/applications/" + app1Id)
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recruiterNotes.length()").value(0))
                .andExpect(jsonPath("$.data.history.length()").value(1));

        mockMvc.perform(get("/api/v1/applications/" + app1Id)
                        .header("Authorization", "Bearer " + rec1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recruiterNotes.length()").value(1));

        // Invalid status jump APPLIED -> SELECTED blocked (409)
        mockMvc.perform(patch("/api/v1/applications/" + app1Id + "/status")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ApplicationStatusUpdateRequest(ApplicationStatus.SELECTED, "Skip"))))
                .andExpect(status().isConflict());

        // Valid transition APPLIED -> SHORTLISTED
        mockMvc.perform(patch("/api/v1/applications/" + app1Id + "/status")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ApplicationStatusUpdateRequest(ApplicationStatus.SHORTLISTED, "Good profile"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SHORTLISTED"));

        // Schedule interview -> succeeds & moves application to INTERVIEW_SCHEDULED
        Instant start = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant end = start.plus(1, ChronoUnit.HOURS);
        mockMvc.perform(post("/api/v1/interviews")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new InterviewRequests.CreateInterview(
                                app1Id, start, end, InterviewType.VIDEO, "https://meet.example.com/abc", "Technical"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("SCHEDULED"));

        // Candidate applies to job 2, then recruiter tries overlapping interview -> 409 Conflict!
        MvcResult apply2Res = mockMvc.perform(post("/api/v1/jobs/" + job2Id + "/applications")
                        .header("Authorization", "Bearer " + candToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new JobApplicationRequest(resumeId, "Job 2"))))
                .andExpect(status().isCreated())
                .andReturn();
        long app2Id = objectMapper.readTree(apply2Res.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/interviews")
                        .header("Authorization", "Bearer " + rec1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new InterviewRequests.CreateInterview(
                                app2Id, start.plus(15, ChronoUnit.MINUTES), end.plus(15, ChronoUnit.MINUTES),
                                InterviewType.PHONE, "+1-555-0199", "Conflict"))))
                .andExpect(status().isConflict());

        // Candidate withdraws application 2
        mockMvc.perform(patch("/api/v1/applications/" + app2Id + "/withdraw")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WITHDRAWN"));

        // Candidate checks notifications & marks all read
        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(4));

        mockMvc.perform(patch("/api/v1/notifications/read-all")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(4));

        // Recruiter analytics & candidate dashboard
        mockMvc.perform(get("/api/v1/recruiters/analytics")
                        .header("Authorization", "Bearer " + rec1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalApplications").value(2))
                .andExpect(jsonPath("$.data.upcomingInterviews").value(1));

        mockMvc.perform(get("/api/v1/candidates/me/dashboard")
                        .header("Authorization", "Bearer " + candToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalApplications").value(2))
                .andExpect(jsonPath("$.data.upcomingInterviews").value(1));
    }

    private long createJob(String recToken, String title) throws Exception {
        JobRequest jobReq = new JobRequest(
                title,
                "Develop production REST APIs and relational schemas in Java 21.",
                "Java 21 and Spring Boot",
                "Remote",
                WorkMode.REMOTE,
                EmploymentType.FULL_TIME,
                ExperienceLevel.MID,
                1, 4,
                null, null, "USD", null, null, JobStatus.OPEN,
                List.of(new JobRequest.JobSkillItem("Java", true))
        );
        MvcResult res = mockMvc.perform(post("/api/v1/recruiters/jobs")
                        .header("Authorization", "Bearer " + recToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asLong();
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
}
