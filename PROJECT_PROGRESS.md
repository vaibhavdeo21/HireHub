# HireFlow — Project Progress Tracker

## Completed Modules
- **Phase 1 — Planning & Architecture**: Finalized requirements, role permissions matrix, system architecture, database overview, folder structure, and acceptance criteria.
- **Repository Baseline** (`4488fe0`): Added `.gitignore`, `.env.example`, `LICENSE` (MIT), and `PROJECT_PROGRESS.md`.
- **Phase 2 — Database Design & Flyway Migrations** (`9f39513`): Created Mermaid ER diagram in `docs/database-erd.md` and PostgreSQL migrations `V1__init_schema.sql` and `V2__seed_reference_data.sql`.
- **Phase 3 — Backend Foundation & JPA Entities** (`4d12595`, `1c7df42`): Configured Spring Boot `3.5.3` with Java 21 & Maven Wrapper (`mvnw.cmd`), 13 enums, `ApiResponse<T>`, `PagedResponse<T>`, `GlobalExceptionHandler`, `OpenApiConfig`, 23 JPA entities, and 23 Spring Data JPA repositories.
- **Phase 4 — Authentication & Security**: Implemented registration (`CANDIDATE`/`RECRUITER`, blocking public `ADMIN`), login, JWT access tokens, SHA-256 hashed refresh token rotation with reuse detection, logout revocation, BCrypt(12), CORS, per-IP auth rate limiting, and audit logging.

## Pending Modules
- **Phase 5 — Candidate Module**: Candidate profile, education, experience, certifications, skills, secure PDF resume upload/download, profile picture upload.
- **Phase 6 — Recruiter & Company Module**: Company management, job CRUD, dynamic search/filtering, admin moderation & category management.
- **Phase 7 — Applications & Pipeline**: Application workflow, duplicate guard, status history, recruiter notes.
- **Phase 8 — Smart Features**: Weighted job matching engine, notifications, conflict-checked interview scheduling.
- **Phase 9 — Frontend**: React + TypeScript + Vite + Tailwind CSS application.
- **Phase 10 — Testing**: Backend & frontend automated test suites.
- **Phase 11 — Docker & CI/CD**: Dockerfiles, Docker Compose, GitHub Actions.
- **Phase 12 — Documentation & Final Polish**: Complete README, API & architecture docs, screenshots.
- **Phase 13 — Interview Preparation**: Technical defense guide.

## Latest Commit
- `feat(auth): implement JWT authentication, refresh rotation, and security`

## Tests Executed
- `.\mvnw.cmd test` (Java 21.0.13.1): `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` (`HireFlowApplicationTests`, `JwtServiceTest`, `AuthIntegrationTest`, `BUILD SUCCESS` in `29.383 s`).

## Known Issues
- `JAVA_HOME` is not present in the inherited shell session environment; terminal commands set `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` explicitly when running `mvnw.cmd`.

## Next Development Milestone
- Implement Phase 5 Candidate Module: Candidate profile CRUD, Education/Experience/Certification/Skill management, and secure PDF resume upload/download with path-traversal and magic-byte validation.
