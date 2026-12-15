# HireFlow — Project Progress Tracker

## Completed Modules
- **Phase 1 — Planning & Architecture**: Finalized requirements, role permissions matrix, system architecture, database overview, folder structure, and acceptance criteria.
- **Repository Baseline** (`4488fe0`): Added `.gitignore`, `.env.example`, `LICENSE` (MIT), and `PROJECT_PROGRESS.md`.
- **Phase 2 — Database Design & Flyway Migrations** (`9f39513`): Created Mermaid ER diagram in `docs/database-erd.md` and PostgreSQL migrations `V1__init_schema.sql` and `V2__seed_reference_data.sql`.
- **Phase 3 — Backend Foundation & JPA Entities** (`4d12595`, `1c7df42`): Configured Spring Boot `3.5.3` with Java 21 & Maven Wrapper (`mvnw.cmd`), 13 enums, `ApiResponse<T>`, `PagedResponse<T>`, `GlobalExceptionHandler`, `OpenApiConfig`, 23 JPA entities, and 23 Spring Data JPA repositories.
- **Phase 4 — Authentication & Security** (`f649823`): Implemented registration (`CANDIDATE`/`RECRUITER`), login, JWT access tokens, SHA-256 hashed refresh token rotation with reuse detection, logout revocation, BCrypt(12), CORS, per-IP auth rate limiting, and audit logging.
- **Phase 5 — Candidate Module & Resume Security** (`bdf9645`): Implemented candidate profile CRUD, avatar uploads, Education/Experience/Certification/Skill management, `LocalFileStorageService` with PDF magic-byte & path-traversal checks, and authorized `/api/v1/resumes/{id}/download`.
- **Phase 6 — Recruiter, Company, Jobs & Admin Governance**: Implemented Company CRUD & logo upload, Recruiter job CRUD with company isolation, dynamic `JobSpecification` search & filtering, Saved Jobs, Job Reporting, and Admin dashboard/user/verification/moderation/category/audit/settings APIs.

## Pending Modules
- **Phase 7 — Applications & Pipeline**: Application submission, duplicate guard, status transitions & history, recruiter private notes, recruiter dashboard & analytics.
- **Phase 8 — Smart Features**: Weighted job matching engine & recommendations, in-app notifications, conflict-checked interview scheduling.
- **Phase 9 — Frontend**: React + TypeScript + Vite + Tailwind CSS application.
- **Phase 10 — Testing**: Backend & frontend automated test suites.
- **Phase 11 — Docker & CI/CD**: Dockerfiles, Docker Compose, GitHub Actions.
- **Phase 12 — Documentation & Final Polish**: Complete README, API & architecture docs, screenshots.
- **Phase 13 — Interview Preparation**: Technical defense guide.

## Latest Commit
- `feat(jobs): implement company management, job search, saved jobs, and admin governance`

## Tests Executed
- `.\mvnw.cmd test` (Java 21.0.13.1): `Tests run: 10, Failures: 0, Errors: 0, Skipped: 0` (`HireFlowApplicationTests`, `JwtServiceTest`, `AuthIntegrationTest`, `LocalFileStorageServiceTest`, `CandidateModuleIntegrationTest`, `JobAndAdminIntegrationTest`, `BUILD SUCCESS` in `21.228 s`).

## Known Issues
- `JAVA_HOME` is not present in the inherited shell session environment; terminal commands set `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` explicitly when running `mvnw.cmd`.

## Next Development Milestone
- Implement Phase 7 (Job Applications, Pipeline State Machine, Status History, Recruiter Notes & Analytics) and Phase 8 (Smart Job Matching, Notifications, and Conflict-Checked Interview Scheduling).
