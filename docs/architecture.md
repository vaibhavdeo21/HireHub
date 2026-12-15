# HireFlow — System Architecture & Security Guide

## 1. High-Level Architecture

HireFlow follows a decoupled **SPA + Modular Monolith REST API** architecture:

```mermaid
flowchart LR
    Browser["React 18 + TypeScript SPA\n(Vite / Tailwind / Recharts)"] -->|"REST JSON + Bearer JWT"| Security["Spring Security Filter Chain\n(AuthRateLimitFilter -> JwtAuthenticationFilter)"]
    Security --> Controllers["REST Controllers (/api/v1/**)\n(Bean Validation + OpenAPI 3)"]
    Controllers --> Services["Service Layer (@Transactional)\n(Business Rules, Matching Engine, State Machine)"]
    Services --> Repos["Spring Data JPA & Specifications"]
    Services --> Storage["LocalFileStorageService\n(Non-public PDF & Image Storage)"]
    Services --> Audit["AuditLogService & NotificationService"]
    Repos --> PG[("PostgreSQL 16/18\n(Flyway Migrations V1..V2)")]
```

## 2. Authentication & Refresh Token Flow

```mermaid
sequenceDiagram
    participant U as User (SPA)
    participant A as AuthController
    participant S as AuthService
    participant DB as PostgreSQL

    U->>A: POST /api/v1/auth/login (email, password)
    A->>S: authenticate via AuthenticationManager (BCrypt 12)
    S->>DB: Save SHA-256(refreshToken) in refresh_tokens
    S-->>U: Access JWT (15m) + Opaque Refresh Token (7d)
    U->>A: GET /api/v1/candidates/me (Authorization: Bearer JWT)
    Note over U,A: When JWT expires -> 401 Unauthorized
    U->>A: POST /api/v1/auth/refresh (refreshToken)
    A->>S: Verify SHA-256 hash & not revoked
    alt Token already revoked (Replay Attack!)
        S->>DB: Revoke ALL active tokens for user + log AUDIT event
        S-->>U: 401 Unauthorized
    else Valid token
        S->>DB: Mark old token revoked, issue replacement token
        S-->>U: New Access JWT + New Refresh Token
    end
```

## 3. Weighted Job Matching Algorithm

Calculated transparently in `JobMatchingService` (weights configurable in `platform_settings`):

| Dimension | Default Weight | Scoring Formula |
| :--- | :---: | :--- |
| **Skills Overlap** | **50%** | Required skills weighted `2.0`, preferred skills weighted `1.0` |
| **Experience** | **25%** | `1.0` inside `[min, max]`; `0.70` if 1 yr under; `0.40` if 2 yrs under; `0.85` if overqualified |
| **Location & Work Mode** | **15%** | `1.0` for Remote match or exact location+mode; `0.65` for partial; `0.20` otherwise |
| **Employment Type** | **10%** | `1.0` if candidate preference matches or unset; `0.30` otherwise |

No protected personal attributes (age, gender, race, religion, etc.) are ever collected or used in matching.

## 4. Security Controls Implemented
- **No public admin registration**: `AuthService.register` rejects `Role.ADMIN` with `403 Forbidden`.
- **Company multi-tenant isolation**: Recruiters can only view/edit/manage jobs, applicants, private notes, interviews, and candidate profiles linked to their own `company_id`.
- **Resume download protection**: PDFs are stored outside the static web root with UUID filenames, validated for `%PDF-` magic bytes and size (`<= 5 MB`), and downloadable only by the owning candidate, a recruiter of a company the candidate applied to, or an admin.
- **Rate limiting**: `AuthRateLimitFilter` enforces sliding-window per-IP throttling (`429 Too Many Requests`) on `/api/v1/auth/login`, `/register`, and `/refresh`.
