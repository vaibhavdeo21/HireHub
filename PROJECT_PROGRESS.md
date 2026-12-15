# HireFlow — Project Progress Tracker

## Completed Modules
- **Phase 1 — Planning & Architecture**: Finalized requirements, role permissions matrix, system architecture, database overview, folder structure, and acceptance criteria.
- **Repository Baseline** (`4488fe0`): Added `.gitignore`, `.env.example`, `LICENSE` (MIT), and `PROJECT_PROGRESS.md`.
- **Phase 2 — Database Design & Flyway Migrations** (`9f39513`): Created Mermaid ER diagram in `docs/database-erd.md` and PostgreSQL migrations `V1__init_schema.sql` (23 tables) and `V2__seed_reference_data.sql`.
- **Phase 3 — Backend Foundation & JPA Entities** (`4d12595`, `1c7df42`): Configured Spring Boot `3.5.3` with Java 21 & Maven Wrapper (`mvnw.cmd`), 13 enums, `ApiResponse<T>`, `PagedResponse<T>`, `GlobalExceptionHandler`, `OpenApiConfig`, 23 JPA entities, and 23 Spring Data JPA repositories.
- **Phase 4 — Authentication & Security** (`f649823`): Implemented registration (`CANDIDATE`/`RECRUITER`), login, JWT access tokens, SHA-256 hashed refresh token rotation with reuse detection, logout revocation, BCrypt(12), CORS, per-IP auth rate limiting, and audit logging.
- **Phase 5 — Candidate Module & Resume Security** (`bdf9645`): Implemented candidate profile CRUD, avatar uploads, Education/Experience/Certification/Skill management, `LocalFileStorageService` with PDF magic-byte & path-traversal checks, and authorized `/api/v1/resumes/{id}/download`.
- **Phase 6 — Recruiter, Company, Jobs & Admin Governance** (`5b049e4`): Implemented Company CRUD & logo upload, Recruiter job CRUD with company isolation, dynamic `JobSpecification` search & filtering, Saved Jobs, Job Reporting, and Admin dashboard/user/verification/moderation/category/audit/settings APIs.
- **Phase 7 & 8 — Applications, Smart Matching, Interviews & Notifications** (`9815dd2`): Implemented application workflow, duplicate guard, pipeline state machine, `ApplicationStatusHistory`, private `RecruiterNote` isolation, configurable weighted `JobMatchingService`, conflict-checked `InterviewService`, and `NotificationService`.
- **Phase 9 & 10 — Frontend SPA & Automated Tests** (`25dd08d`): Built React + TypeScript + Vite + Tailwind CSS application (Public, Candidate, Recruiter, Admin views + Recharts analytics) with Vitest/RTL test coverage.
- **Phase 11 — Docker & CI/CD** (`4b1bca6`): Added multi-stage backend & frontend Dockerfiles, `nginx.conf`, `docker-compose.yml`, and `.github/workflows/ci.yml`.
- **Phase 12 & 13 — Documentation & Interview Prep**: Completed `README.md`, `CONTRIBUTING.md`, `docs/architecture.md`, and `docs/interview-prep.md`.
- **Phase 14 — Docker, PostgreSQL, Flyway & Concurrency Verification**: Verified Docker Compose PostgreSQL 16 (`postgres:16-alpine`) and containerized Spring Boot startup, validated Flyway `V1` & `V2` migrations and Hibernate `ddl-auto: validate` against PostgreSQL 16.16, added pessimistic row locking for concurrent interview scheduling and refresh token rotation, and added Testcontainers PostgreSQL integration & concurrency tests (`PostgresFlywayAndConcurrencyIntegrationTest`).

## Pending Modules
- None — all Phases 1 through 14 are complete.

## Latest Commit
- `test(postgres): verify Flyway migrations, pessimistic locking, and PostgreSQL concurrency`

## Tests Executed
- **Backend (`.\mvnw.cmd clean test`, Java 21.0.13.1 + Docker Engine 29.10.1 / Testcontainers `postgres:16-alpine`)**: `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS` — 12 unit/H2 tests + 5 PostgreSQL Flyway & concurrency tests).
- **Docker Compose Verification**: `hireflow-postgres` (`postgres:16-alpine`) and `hireflow-backend` (`hireflow-backend`) both started and reported `healthy`; Flyway `V1__init_schema.sql` and `V2__seed_reference_data.sql` applied cleanly (24 tables total: 23 domain tables + `flyway_schema_history`; 10 categories, 16 skills, 6 platform settings); `/actuator/health`, `/api/v1/categories`, `/api/v1/skills`, `/api/v1/jobs`, and `/v3/api-docs` verified live.
- **Frontend (`npm run build && npm test`)**: TypeScript & Vite production build passed; Vitest `Tests: 5 passed (5)`.

## Known Issues / Local Environment Notes
- On this Windows 11 host, ports `5432` (host `postgres` process) and `8080` (host `httpd` process) were already occupied, so the local git-ignored `.env` maps Docker PostgreSQL to `DB_PORT=5433` and backend HTTP to `SERVER_PORT=8081` (while keeping `5432` and `8080` as defaults in `.env.example` and `docker-compose.yml`).
- Docker Engine 29+ requires Docker API `>= 1.40`; `backend/src/test/resources/docker-java.properties` sets `api.version=1.44` so Testcontainers works out of the box.

## Next Development Milestone
- Project verified end-to-end with real PostgreSQL 16, Flyway, Docker Compose, and concurrency tests.
