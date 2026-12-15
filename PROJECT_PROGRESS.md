# HireFlow — Project Progress Tracker

## Completed Modules
- **Phase 1 — Planning & Architecture**: Finalized requirements, role permissions matrix, system architecture, database overview, folder structure, and acceptance criteria.
- **Repository Baseline** (`4488fe0`): Added `.gitignore`, `.env.example`, `LICENSE` (MIT), and `PROJECT_PROGRESS.md`.
- **Phase 2 — Database Design & Flyway Migrations** (`9f39513`): Created Mermaid ER diagram in `docs/database-erd.md` and PostgreSQL migrations `V1__init_schema.sql` (23 tables, indexes, constraints) and `V2__seed_reference_data.sql`.
- **Phase 3 (Init) — Spring Boot & Maven Wrapper**: Configured Spring Boot `3.5.3` with Java 21, Maven Wrapper (`mvnw.cmd` / Maven `3.10.2`), PostgreSQL, Flyway, Spring Security, JJWT `0.12.6`, SpringDoc OpenAPI `2.8.6`, and verified `clean test` build.

## Pending Modules
- **Phase 3 (Core) — Layered Foundation & Entities**: JPA entities matching Flyway schema, enums, `ApiResponse<T>`, `GlobalExceptionHandler`, OpenAPI configuration.
- **Phase 4 — Authentication & Security**: Registration, login, JWT access + rotating refresh tokens, logout revocation, BCrypt, rate limiting, audit logging.
- **Phase 5 — Candidate Module**: Candidate profile, education, experience, certifications, skills, secure PDF resume upload/download.
- **Phase 6 — Recruiter & Company Module**: Company management, job CRUD, dynamic search/filtering, admin moderation & category management.
- **Phase 7 — Applications & Pipeline**: Application workflow, duplicate guard, status history, recruiter notes.
- **Phase 8 — Smart Features**: Weighted job matching engine, notifications, conflict-checked interview scheduling.
- **Phase 9 — Frontend**: React + TypeScript + Vite + Tailwind CSS application.
- **Phase 10 — Testing**: Backend & frontend automated test suites.
- **Phase 11 — Docker & CI/CD**: Dockerfiles, Docker Compose, GitHub Actions.
- **Phase 12 — Documentation & Final Polish**: Complete README, API & architecture docs, screenshots.
- **Phase 13 — Interview Preparation**: Technical defense guide.

## Latest Commit
- `feat(backend): initialize Spring Boot 3.5.3 with Maven Wrapper and Java 21` (preceded by `9f39513` and `4488fe0`).

## Tests Executed
- `.\mvnw.cmd clean test` (Java 21.0.13.1, Maven 3.10.2): `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS` in 56.850 s).

## Known Issues
- `JAVA_HOME` is not present in the inherited shell session environment; terminal commands set `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` explicitly when running `mvnw.cmd`.

## Next Development Milestone
- Implement Phase 3 core backend foundation: enums, JPA entities (verified against PostgreSQL schema), `ApiResponse<T>`, custom exceptions, `GlobalExceptionHandler`, and OpenAPI config.
