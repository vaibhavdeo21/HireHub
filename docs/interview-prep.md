# HireFlow — Technical Interview Preparation Guide

This guide helps you explain every architectural, security, database, and Java/Spring Boot design decision in HireFlow during Software Engineer / Java Backend / Full-Stack interviews.

---

## 1. Architecture & System Design Questions

**Q: Why did you choose a modular monolith over microservices?**
- A single Spring Boot modular monolith keeps domain boundaries clean (`controller`, `service`, `repository`, `specification`, `security`) while avoiding distributed-system overhead (network latency, eventual consistency across 23 tables, service discovery) for a recruitment platform at this scale. Transactions (`@Transactional`) guarantee ACID consistency when creating an application, recording `ApplicationStatusHistory`, and emitting notifications.

**Q: Why separate the React frontend and Spring Boot backend?**
- Decouples UI releases from API deployments, enforces a clean REST contract (`/api/v1/**` documented with OpenAPI/Swagger), and lets any client (web SPA, mobile app, CLI) consume the same stateless API.

---

## 2. Java 21 & Spring Boot Questions

**Q: Where did you use Java 21 features?**
- Immutable Java `record` types for all request/response DTOs (`RegisterRequest`, `ApiResponse<T>`, `JobDetailResponse`, `JobMatchResponse`) and internal value objects (`StoredFile`, `ResumeDownload`).
- Pattern matching / switch expressions (`LocalFileStorageService.storeImage`), `List.of` / `Map.of` / Stream collectors.

**Q: Why constructor-based dependency injection instead of `@Autowired` field injection?**
- Enforces immutability (`private final` fields via Lombok `@RequiredArgsConstructor`), makes dependencies explicit, prevents circular dependency surprises, and allows instantiating services directly in pure JUnit 5 unit tests without starting a Spring container.

**Q: How do you handle errors globally?**
- `@RestControllerAdvice` (`GlobalExceptionHandler`) maps domain exceptions (`ResourceNotFoundException` -> `404`, `ConflictException` -> `409`, `ForbiddenOperationException` -> `403`, `BadRequestException` -> `400`, `MethodArgumentNotValidException` -> `400` with `fieldErrors`) into a uniform `ApiResponse<ErrorDetails>` JSON envelope.

---

## 3. Database, JPA & SQL Questions

**Q: How did you prevent N+1 query problems in Hibernate?**
- Set all `@ManyToOne` and `@OneToOne` associations to `FetchType.LAZY` and disabled `spring.jpa.open-in-view=false`.
- Used `@EntityGraph` on detail and paginated specification queries (`JobRepository.findWithDetailsById`, `JobApplicationRepository.findAll(Specification, Pageable)`).
- Used batch `IN` loading (`JobSkillRepository.findByJobIdIn(jobIds)`) when mapping `Page<Job>` to `JobSummaryResponse`, turning $1 + N$ skill queries into $2$ total queries.

**Q: How do you enforce business invariants at the database layer?**
- Composite unique constraints such as `uq_job_applications_job_candidate (job_id, candidate_id)` prevent duplicate applications even under concurrent requests; `uq_users_email_lower` enforces case-insensitive email uniqueness; `CHECK` constraints validate salary ranges, interview time windows (`scheduled_end > scheduled_start`), and enum values; Flyway (`V1__init_schema.sql`, `V2__seed_reference_data.sql`) versions every schema change deterministically.

---

## 4. Security Questions

**Q: How does your JWT + Refresh Token flow work, and how do you handle token theft?**
- Access tokens are short-lived signed HS256 JWTs (`15m`). Refresh tokens are cryptographically random opaque strings stored in PostgreSQL as **SHA-256 hashes** (`refresh_tokens.token_hash`), so even a database read leak does not expose raw tokens.
- Every `/auth/refresh` call **rotates** the token (marks old token `revoked = true`, links `replaced_by_token_id`, issues a new token). If an already-revoked refresh token is presented again (replay/theft), `AuthService` immediately revokes **all active refresh tokens** for that user and logs `REFRESH_TOKEN_REUSE_DETECTED` in `audit_logs`.

**Q: How do you prevent IDOR (Insecure Direct Object Reference) vulnerabilities?**
- Every recruiter operation verifies company ownership (`job.company.id == recruiter.company.id`).
- Resumes are stored outside the static web root with UUID filenames, validated via `%PDF-` magic bytes, and `/api/v1/resumes/{id}/download` checks whether the caller is the owning candidate, a recruiter whose company received an application referencing that resume, or an admin.

---

## 5. Project-Specific Deep-Dive Questions

**Q: How does your Recruitment Pipeline prevent invalid transitions?**
- `ApplicationStatus` encapsulates an `EnumMap<ApplicationStatus, Set<ApplicationStatus>>` state machine (`canRecruiterTransitionTo` and `canCandidateWithdraw`). Skipping directly from `APPLIED` to `SELECTED` or modifying a `WITHDRAWN` application throws `ConflictException` (`409`). Every valid transition appends an immutable row to `application_status_history`.

**Q: How does conflict-checked interview scheduling work?**
- Before inserting or rescheduling an `Interview`, `InterviewRepository` executes overlap checks (`existing.start < newEnd AND existing.end > newStart` for `SCHEDULED`/`RESCHEDULED` statuses) for **both** the recruiter and the candidate, throwing `409 Conflict` if either party is busy.
