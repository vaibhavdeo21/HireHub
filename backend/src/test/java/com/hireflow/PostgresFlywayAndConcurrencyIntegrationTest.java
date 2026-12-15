package com.hireflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hireflow.dto.request.InterviewRequests;
import com.hireflow.dto.request.JobApplicationRequest;
import com.hireflow.dto.request.JobRequest;
import com.hireflow.dto.request.RefreshTokenRequest;
import com.hireflow.dto.request.RegisterRequest;
import com.hireflow.enums.EmploymentType;
import com.hireflow.enums.ExperienceLevel;
import com.hireflow.enums.InterviewType;
import com.hireflow.enums.JobStatus;
import com.hireflow.enums.Role;
import com.hireflow.enums.WorkMode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PostgresFlywayAndConcurrencyIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("hireflow_it")
            .withUsername("hireflow_test")
            .withPassword("hireflow_test_pw");

    @DynamicPropertySource
    static void registerPostgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("app.jwt.secret",
                () -> "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItaGlyZWZsb3ctcG9zdGdyZXMtaW50ZWdyYXRpb24tMjU2");
        registry.add("app.storage.upload-dir", () -> "./target/pg-it-uploads");
        registry.add("app.rate-limit.auth-requests-per-minute", () -> "1000");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    @Test
    void flywayMigrationsSeedDataAndHealthVerifiedOnPostgreSQL() throws Exception {
        List<Map<String, Object>> history = jdbcTemplate.queryForList(
                "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).get("version")).isEqualTo("1");
        assertThat(history.get(0).get("success")).isEqualTo(true);
        assertThat(history.get(1).get("version")).isEqualTo("2");
        assertThat(history.get(1).get("success")).isEqualTo(true);

        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE'",
                Integer.class);
        assertThat(tableCount).isEqualTo(24); // 23 domain tables + flyway_schema_history

        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM job_categories", Integer.class)).isEqualTo(10);
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM skills", Integer.class)).isEqualTo(16);
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM platform_settings", Integer.class)).isEqualTo(6);

        HttpResponse<String> health = get("/actuator/health", null);
        assertThat(health.statusCode()).isEqualTo(200);
        assertThat(objectMapper.readTree(health.body()).path("status").asText()).isEqualTo("UP");
    }

    @Test
    void concurrentDuplicateApplicationsEnforcedByPostgreSQL() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String recToken = register("rec-app-" + suffix + "@hireflow.dev", Role.RECRUITER, "Rec App", "AppCorp " + suffix)
                .path("accessToken").asText();
        JsonNode candData = register("cand-app-" + suffix + "@hireflow.dev", Role.CANDIDATE, "Cand App", null);
        String candToken = candData.path("accessToken").asText();

        long jobId = createJob(recToken, "Backend Engineer " + suffix);

        int threads = 6;
        List<Integer> statuses = runConcurrently(threads, i -> {
            HttpResponse<String> res = postJson(
                    "/api/v1/jobs/" + jobId + "/applications",
                    new JobApplicationRequest(null, "Concurrent apply attempt " + i),
                    candToken
            );
            return res.statusCode();
        });

        long createdCount = statuses.stream().filter(s -> s == 201).count();
        long conflictCount = statuses.stream().filter(s -> s == 409).count();
        assertThat(createdCount).isEqualTo(1);
        assertThat(conflictCount).isEqualTo(threads - 1);

        Integer persisted = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM job_applications WHERE job_id = ?",
                Integer.class, jobId);
        assertThat(persisted).isEqualTo(1);
    }

    @Test
    void concurrentInterviewSchedulingPreventsDoubleBooking() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String recToken = register("rec-int-" + suffix + "@hireflow.dev", Role.RECRUITER, "Rec Int", "IntCorp " + suffix)
                .path("accessToken").asText();
        String candToken = register("cand-int-" + suffix + "@hireflow.dev", Role.CANDIDATE, "Cand Int", null)
                .path("accessToken").asText();

        long job1Id = createJob(recToken, "Platform Role A " + suffix);
        long job2Id = createJob(recToken, "Platform Role B " + suffix);

        long app1Id = applyForJob(candToken, job1Id);
        long app2Id = applyForJob(candToken, job2Id);

        Instant start = Instant.now().plus(3, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        Instant end = start.plus(1, ChronoUnit.HOURS);

        List<Long> appIds = List.of(app1Id, app2Id);
        List<Integer> statuses = runConcurrently(2, i -> {
            long targetAppId = appIds.get(i);
            HttpResponse<String> res = postJson(
                    "/api/v1/interviews",
                    new InterviewRequests.CreateInterview(
                            targetAppId, start, end, InterviewType.VIDEO,
                            "https://meet.example.com/" + suffix + "-" + i, "Concurrent schedule check"),
                    recToken
            );
            return res.statusCode();
        });

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);

        Integer persisted = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM interviews WHERE application_id IN (?, ?)",
                Integer.class, app1Id, app2Id);
        assertThat(persisted).isEqualTo(1);
    }

    @Test
    void concurrentRefreshTokenRotationDetectsReuseAndRevokesSession() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        JsonNode authData = register("refresh-" + suffix + "@hireflow.dev", Role.CANDIDATE, "Refresh User", null);
        String refreshToken = authData.path("refreshToken").asText();

        List<HttpResponse<String>> responses = runConcurrently(2, i ->
                postJson("/api/v1/auth/refresh", new RefreshTokenRequest(refreshToken), null));

        List<Integer> statuses = responses.stream().map(HttpResponse::statusCode).toList();
        assertThat(statuses).containsExactlyInAnyOrder(200, 401);

        String rotatedToken = responses.stream()
                .filter(r -> r.statusCode() == 200)
                .findFirst()
                .orElseThrow()
                .body();
        String newRefreshToken = objectMapper.readTree(rotatedToken).path("data").path("refreshToken").asText();

        // Because the losing concurrent thread hit the already-revoked token, reuse detection revoked all user tokens
        HttpResponse<String> followUp = postJson(
                "/api/v1/auth/refresh", new RefreshTokenRequest(newRefreshToken), null);
        assertThat(followUp.statusCode()).isEqualTo(401);
    }

    @Test
    void concurrentDuplicateRegistrationEnforcedByLowerEmailIndex() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        List<String> emails = List.of(
                "Race." + suffix + "@hireflow.dev",
                "race." + suffix + "@hireflow.dev",
                "RACE." + suffix + "@HIREFLOW.DEV",
                "RaCe." + suffix + "@HireFlow.dev"
        );

        List<Integer> statuses = runConcurrently(emails.size(), i ->
                postJson("/api/v1/auth/register",
                        new RegisterRequest(emails.get(i), "SecurePass1", "Race User", null, Role.CANDIDATE, null, null),
                        null).statusCode());

        assertThat(statuses.stream().filter(s -> s == 201).count()).isEqualTo(1);
        assertThat(statuses.stream().filter(s -> s == 409).count()).isEqualTo(3);

        Integer userCount = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM users WHERE LOWER(email) = ?",
                Integer.class, ("race." + suffix + "@hireflow.dev").toLowerCase());
        assertThat(userCount).isEqualTo(1);
    }

    private JsonNode register(String email, Role role, String fullName, String companyName) throws Exception {
        RegisterRequest req = new RegisterRequest(email, "SecurePass1", fullName, null, role, companyName, null);
        HttpResponse<String> res = postJson("/api/v1/auth/register", req, null);
        assertThat(res.statusCode()).isEqualTo(201);
        return objectMapper.readTree(res.body()).path("data");
    }

    private long createJob(String recruiterToken, String title) throws Exception {
        JobRequest jobReq = new JobRequest(
                title,
                "Build production PostgreSQL-backed REST services with Java 21 and Spring Boot.",
                "Java 21, Spring Boot, PostgreSQL",
                "Remote",
                WorkMode.REMOTE,
                EmploymentType.FULL_TIME,
                ExperienceLevel.MID,
                1, 5,
                null, null, "USD", null, null, JobStatus.OPEN,
                List.of(new JobRequest.JobSkillItem("Java", true))
        );
        HttpResponse<String> res = postJson("/api/v1/recruiters/jobs", jobReq, recruiterToken);
        assertThat(res.statusCode()).isEqualTo(201);
        return objectMapper.readTree(res.body()).path("data").path("id").asLong();
    }

    private long applyForJob(String candidateToken, long jobId) throws Exception {
        HttpResponse<String> res = postJson(
                "/api/v1/jobs/" + jobId + "/applications",
                new JobApplicationRequest(null, "Interested in this position."),
                candidateToken
        );
        assertThat(res.statusCode()).isEqualTo(201);
        return objectMapper.readTree(res.body()).path("data").path("id").asLong();
    }

    private HttpResponse<String> get(String path, String bearerToken) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (bearerToken != null) {
            builder.header("Authorization", "Bearer " + bearerToken);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postJson(String path, Object body, String bearerToken) throws Exception {
        String json = objectMapper.writeValueAsString(body);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (bearerToken != null) {
            builder.header("Authorization", "Bearer " + bearerToken);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    @FunctionalInterface
    private interface IndexedTask<T> {
        T run(int index) throws Exception;
    }

    private <T> List<T> runConcurrently(int count, IndexedTask<T> task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(count);
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < count; i++) {
                final int idx = i;
                Callable<T> callable = () -> {
                    ready.countDown();
                    if (!start.await(15, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting for concurrent start barrier");
                    }
                    return task.run(idx);
                };
                futures.add(pool.submit(callable));
            }
            assertThat(ready.await(15, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<T> results = new ArrayList<>(count);
            for (Future<T> f : futures) {
                results.add(f.get(30, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
