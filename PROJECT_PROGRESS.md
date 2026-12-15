# HireFlow — Project Progress Tracker

## Completed Modules
- **Phase 1 — Planning & Architecture**: Finalized requirements, role permissions matrix, system architecture, 22-table database overview, folder structure, and acceptance criteria.
- **Repository Baseline**: Added `.gitignore`, `.env.example`, `LICENSE` (MIT), and `PROJECT_PROGRESS.md`.

## Pending Modules
- **Phase 2 — Database Design**: Mermaid ERD, relational schema explanation, Flyway SQL migrations.
- **Phase 3 — Backend Foundation**: Spring Boot 3.x initialization with Maven Wrapper (`mvnw.cmd`), Java 21, PostgreSQL + Flyway config, base entities, global exception handling, OpenAPI.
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
- Pending initial structure commit.

## Tests Executed
- Environment verification: Java 21.0.13.1 LTS (`javac 21.0.13.1`), Node `v24.13.0`, npm `11.6.2`, PostgreSQL 18 service running.

## Known Issues
- `JAVA_HOME` is not present in the default inherited shell session environment; scripts set `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot` explicitly when invoking `mvnw.cmd`.

## Next Development Milestone
- Initialize Spring Boot 3.x backend with Maven Wrapper (`mvnw.cmd`) and Java 21, design the full PostgreSQL schema & Flyway migrations, and verify the backend builds cleanly.
