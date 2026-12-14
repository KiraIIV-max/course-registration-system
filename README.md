# UniFlow — University Course Registration System

Software Engineering II | Microservices architecture | UniFlow V2.2 | Development branch

UniFlow connects students and administrators to a university course catalog, enrollment workflow and academic grades through a responsive React interface, an Nginx reverse proxy and a Spring Cloud API Gateway. This README describes the implementation at code baseline `b0bec74` (13 December 2026).

## Quick start (Windows / Docker Desktop)

Install Git and Docker Desktop with Linux containers enabled. For source development, install Java 25 and Node.js 22; the backend includes Maven wrappers.

```cmd
git clone -b development https://github.com/KiraIIV-max/course-registration-system.git
cd course-registration-system
```

For a fresh installation, run the setup script from the repository root. It generates a local `.env` with database credentials, JWT signing secret, internal API key and administrator credentials. Do not overwrite an existing configured `.env` or commit it.

```cmd
powershell -ExecutionPolicy Bypass -File .\setup-local.ps1
docker compose -f compose.full.yaml config --quiet
docker compose -f compose.full.yaml up -d --build --wait
docker compose -f compose.full.yaml ps
```

Open the frontend, sign in with the configured administrator email/password, and register a separate student. After initial administrator creation, set `ADMIN_BOOTSTRAP_ENABLED=false` in `.env` and recreate auth-service if desired. Existing database volumes retain accounts. Allow Eureka registration to settle before sending requests.

Optional local database access (DBeaver): use `-f compose.db-access.yaml` alongside the full compose file. Use the same file combination for subsequent commands.

```cmd
docker compose -f compose.full.yaml -f compose.db-access.yaml up -d --wait
```

Stop without deleting database volumes:

```cmd
docker compose -f compose.full.yaml down
```

Do not use `down -v` unless intentionally resetting all stored data. Do not mix the standalone service compose files with the full stack.

## Services and ports

| Component | Port | Responsibility |
|---|---:|---|
| React frontend | 5173 (host), 80 (container) | Student and administrator UI |
| API Gateway | 8090 | Public API entry, routing, active-account checks |
| Eureka discovery-server | 8761 | Service registry |
| auth-service | 8081 (internal) | Authentication and accounts |
| course-service | 8082 (internal) | Catalog, schedules, registration periods, seats |
| enrollment-service | 8083 (internal) | Enrollment requests, approval, withdrawal |
| grade-service | 8084 (internal) | Grades and GPA |
| PostgreSQL | 5432 (each container) | Independent database per business service |

Optional database host ports: Auth 5433, Course 5434, Enrollment 5435, Grade 5436. All published ports in the local configuration bind to loopback.

- Frontend: http://localhost:5173
- Gateway: http://localhost:8090
- Eureka: http://localhost:8761
- Swagger UI: http://localhost:8090/swagger-ui/index.html

## Architecture

```mermaid
flowchart TD
    UI[React browser UI] --> N[Nginx :5173 host / :80 container]
    N --> GW[API Gateway :8090]
    GW -->|Account validation| A
    GW --> A[Auth :8081]
    GW --> C[Course :8082]
    GW --> E[Enrollment :8083]
    GW --> G[Grade :8084]
    C -->|Enrollment dependency check| E
    C -->|Grade dependency check| G
    E --> A
    E --> C
    G --> A
    G --> E
    G --> C
    A --> AD[(auth_db)]
    C --> CD[(course_db)]
    E --> ED[(enrollment_db)]
    G --> GD[(grade_db)]
    GW -. discovery .-> D[Eureka :8761]
    A -. registration .-> D
    C -. registration .-> D
    E -. registration .-> D
    G -. registration .-> D
```

Each service is a separate Spring Boot project with controller, service, repository and DTO layers. Gateway routes resolve service names via Eureka; OpenFeign handles business-service calls and a load-balanced WebClient supports gateway account validation. Course Service uses DiscoveryClient and RestClient to check enrollment and grade dependencies, forwarding the administrator JWT. Nginx resolves the gateway through Docker DNS (127.0.0.11, five-second DNS cache validity), preserves the request URI and forwards Authorization. Temporary errors remain possible while the gateway is restarting. Services own their databases and exchange logical identifiers, not cross-database foreign keys.

## Features and roles

| Student | Administrator |
|---|---|
| Register, log in, change password | Log in, change password, manage administrators |
| View and update permitted profile fields | Create students, update profiles and account status |
| Browse/search courses and schedules | Manage catalog, capacity, schedules, registration periods and course archiving |
| Request enrollment and withdraw | Manage enrollment, approve or reject requests |
| View own grades and GPA | Create, update, delete and review grades and GPA |

Public registration creates STUDENT accounts only. Administrative actions require ADMIN. JWT user ID and student profile ID are distinct.

## Technology stack

Java 25, Spring Boot 4.1.3, Spring Cloud, Netflix Eureka, Spring Cloud Gateway WebFlux, OpenFeign, Spring Security, JWT, BCrypt, Spring Data JPA/Hibernate, Jakarta Validation, PostgreSQL 16 (Docker), Spring AOP, Maven, JUnit/Mockito, springdoc OpenAPI, React 18/Vite, React Router DOM 7.18.7, Nginx, Docker Compose, Git/GitHub and Postman. Local development uses VS Code and may use DBeaver.

## Frontend deployment

The frontend is built using Node.js 22 and Vite, then served by Nginx. It supports responsive desktop/mobile navigation and light/dark themes. Browser routing uses SPA fallback; `/api/` is proxied to the API Gateway. If only frontend files change, rebuild without recreating databases or backend services:

```cmd
docker compose -f compose.full.yaml up -d --build --no-deps --wait frontend
docker compose -f compose.full.yaml exec frontend nginx -t
```

Include the database-access overlay in these commands if it was used for the running stack.

## API documentation

Direct API clients use `http://localhost:8090`. The browser uses same-origin `/api/` requests through Nginx on port 5173, which forwards them to the gateway. Obtain a JWT via login and use `Authorization: Bearer <token>` for protected requests. Swagger's Authorize control accepts the access token. Internal endpoints are not part of the public API.

| API group | Prefix | Public operations | OpenAPI JSON |
|---|---|---:|---|
| Auth | `/api/auth`, `/api/students` | 15 | [/v3/api-docs/auth](http://localhost:8090/v3/api-docs/auth) |
| Course | `/api/courses` | 10 | [/v3/api-docs/course](http://localhost:8090/v3/api-docs/course) |
| Enrollment | `/api/enrollments` | 10 | [/v3/api-docs/enrollment](http://localhost:8090/v3/api-docs/enrollment) |
| Grade | `/api/grades` | 10 | [/v3/api-docs/grade](http://localhost:8090/v3/api-docs/grade) |


### Auth endpoints

| Method | Path | Role | Success |
|---|---|---|---:|
| POST | `/api/auth/register` | Public | 201 |
| POST | `/api/auth/login` | Public | 200 |
| PUT | `/api/auth/change-password` | Both | 204 |
| POST | `/api/auth/admins` | Admin | 201 |
| GET | `/api/auth/admins` | Admin | 200 |
| GET | `/api/auth/admins/{adminId}` | Admin | 200 |
| DELETE | `/api/auth/admins/{adminId}` | Admin | 204 |
| POST | `/api/students` | Admin | 201 |
| GET | `/api/students` | Admin | 200 |
| GET | `/api/students/{studentId}` | Admin | 200 |
| GET | `/api/students/me` | Student | 200 |
| PUT | `/api/students/me` | Student | 200 |
| PUT | `/api/students/{studentId}` | Admin | 200 |
| GET | `/api/students/{studentId}/status` | Admin | 200 |
| PATCH | `/api/students/{studentId}/status` | Admin | 200 |

### Course endpoints

| Method | Path | Role | Success |
|---|---|---|---:|
| POST | `/api/courses` | Admin | 201 |
| GET | `/api/courses` | Both | 200 |
| GET | `/api/courses/{courseId}` | Both | 200 |
| PUT | `/api/courses/{courseId}` | Admin | 200 |
| DELETE | `/api/courses/{courseId}` | Admin | 204 |
| GET | `/api/courses/{courseId}/availability` | Both | 200 |
| GET | `/api/courses/{courseId}/schedule` | Both | 200 |
| PUT | `/api/courses/{courseId}/schedule` | Admin | 200 |
| GET | `/api/courses/{courseId}/registration-period` | Both | 200 |
| PUT | `/api/courses/{courseId}/registration-period` | Admin | 200 |

### Enrollment endpoints

| Method | Path | Role | Success |
|---|---|---|---:|
| POST | `/api/enrollments` | Both | 200 |
| DELETE | `/api/enrollments/withdraw` | Both | 204 |
| GET | `/api/enrollments/me` | Student | 200 |
| GET | `/api/enrollments` | Admin | 200 |
| GET | `/api/enrollments/{enrollmentId}` | Owner/Admin | 200 |
| GET | `/api/enrollments/student/{studentId}` | Admin | 200 |
| GET | `/api/enrollments/course/{courseId}` | Admin | 200 |
| GET | `/api/enrollments/requests` | Admin | 200 |
| POST | `/api/enrollments/{enrollmentId}/approve` | Admin | 200 |
| POST | `/api/enrollments/{enrollmentId}/reject` | Admin | 200 |

### Grade endpoints

| Method | Path | Role | Success |
|---|---|---|---:|
| POST | `/api/grades` | Admin | 201 |
| PUT | `/api/grades/{gradeId}` | Admin | 200 |
| DELETE | `/api/grades/{gradeId}` | Admin | 204 |
| GET | `/api/grades` | Admin | 200 |
| GET | `/api/grades/{gradeId}` | Owner/Admin | 200 |
| GET | `/api/grades/me` | Student | 200 |
| GET | `/api/grades/student/{studentId}` | Admin | 200 |
| GET | `/api/grades/course/{courseId}` | Admin | 200 |
| GET | `/api/grades/me/gpa` | Student | 200 |
| GET | `/api/grades/student/{studentId}/gpa` | Admin | 200 |

Both = ADMIN or STUDENT, subject to ownership and business rules. Common errors: 400 validation/business rule, 401 authentication, 403 authorization, 404 missing resource, 409 conflict, 502 invalid downstream response, 503 unavailable service (where applicable).

## Business rules and security

- Unique email, student number and course code; positive academic level, credit hours and capacity.
- Occupied seats cannot exceed capacity. Capacity cannot be lowered below occupied seats. Course deletion is a soft archive, not physical removal. Occupied seats, active reservations or existing enrollment records block archiving (409). Released reservation history alone does not block it. Archived courses are excluded from catalog search, cannot be edited or registered for, and remain retrievable by ID for historical grades and GPA. Course codes remain reserved; there is no restore endpoint.
- New credit-hour values must be between 1 and 18. Changes to credit hours or semester require no occupied seats, active reservations, enrollment records or grades; archived courses cannot be modified. Dependency failures block the operation (503) rather than bypassing checks.
- Registration window, schedule conflict and 18-credit semester limit are checked during enrollment eligibility. Student requests await administrator approval; confirmed enrollment requires a successful reservation. Stable reservation identifiers support idempotent retries.
- Grade scores are 0–100, with one grade per enrollment; creation requires confirmed enrollment. GPA uses credit-weighted grade points on a 4.00 scale.
- BCrypt strength 12; JWT issuer auth-service, role and user identity claims. Gateway checks current account status on protected requests. Service authorization and ownership checks remain authoritative.
- Secrets belong in `.env`, never in Git. Do not expose internal API keys to the frontend. Local JWT storage is suitable for the demo but requires additional hardening for production.

## Data ownership

| Database | Owned tables |
|---|---|
| auth_db | users, student_profiles |
| course_db | courses, course_seat_reservations |
| enrollment_db | enrollments |
| grade_db | grades |

Hibernate manages the local schema. The `courses.archived` boolean is non-null and defaults to false. For existing installations, back up all four databases before applying [course archive migration](docs/database/course-archive-v21.sql). The [enrollment status migration](docs/database/enrollment-status-v2.sql) applies when upgrading an older enrollment schema; inspect the existing schema first. Never delete volumes to perform an upgrade. Cross-service dependency checks are not atomic with other services' writes.

Local transactions and persistent reservation state support consistency, but do not create a distributed ACID transaction. Intermediate states may need retry; automatic reconciliation is not established.

## AOP

Grade Service implements `LoggingAspect` (`@Before`) and `ExecutionTimeAspect` (`@Around`). Both match `execution(public * com.courseregistration.grade.service..*(..))`. The first records method names; the second measures elapsed time, including exceptional exits. See [AOP documentation](docs/AOP.md) for pointcuts and recorded logs.

```cmd
docker logs --tail 200 grade-service 2>&1 | findstr /C:"[LOGGING AOP]" /C:"[EXECUTION TIME AOP]"
```

## Testing and verification

On 13 December 2026, the V2.2 Docker build completed for all seven application images. All 11 containers ran successfully (10 healthy backend/database containers and a running frontend). Gateway and Eureka health returned UP; frontend HTTP and all four gateway OpenAPI routes returned 200. The React production build passed and npm audit reported zero known vulnerabilities after the React Router upgrade. Four PostgreSQL custom-format backup files were created; restoration was not tested. The archive migration completed successfully (the column already existed).

The updated Course Service selected test suite passed 70/70 tests (25 service, 14 course integration, 19 reservation integration, 12 search integration; zero failures/errors/skips). Dependency checks were mocked in isolated integration tests. Run from the repository root with `powershell -ExecutionPolicy Bypass -File .\run-course-tests.ps1` using the separate local course test database.

Nginx configuration validation passed. Requests to `/api/courses` without a token returned 401 both before and after gateway recreation without restarting the frontend, confirming proxy connectivity after recreation. Manual authentication, student/course/enrollment/grade management, GPA, archiving and responsive UI checks were reported complete by the operator; individual assertion logs were not captured. These results do not establish exhaustive test coverage.

Earlier repository records report 188 selected passing automated tests (Auth 28, Course 64, Enrollment 44, Grade 52), and an earlier Enrollment E2E run with 27 requests and 65 successful assertions. These historical results are not a fresh full-suite run against V2.2 and should not be added to the current 70-test result.

For functional testing, import [combined Postman collection](docs/api/postman/UniFlow-Complete-E2E-Fixed.postman_collection.json) and [local environment](docs/api/postman/Local.postman_environment.json). Set the gateway base URL and local credentials, obtain tokens via login, and run valid and invalid scenarios using disposable test data. Review all collection variables before running cleanup requests.

```cmd
curl -s -o NUL -w "Auth: %{http_code}\n" http://localhost:8090/v3/api-docs/auth
curl -s -o NUL -w "Course: %{http_code}\n" http://localhost:8090/v3/api-docs/course
curl -s -o NUL -w "Enrollment: %{http_code}\n" http://localhost:8090/v3/api-docs/enrollment
curl -s -o NUL -w "Grade: %{http_code}\n" http://localhost:8090/v3/api-docs/grade
```

## Repository layout

```text
backend/
  discovery-server/  api-gateway/
  auth-service/      course-service/
  enrollment-service/ grade-service/
frontend/
docker/
docs/
  requirements/  architecture/  database/  uml/  api/postman/
  AOP.md  OCL_CONSTRAINTS.md  API_STANDARDS.md  PROGRESS.md
compose.full.yaml
compose.db-access.yaml
setup-local.ps1
README.md
```

## Documentation and submission

- [SRS](docs/requirements/SRS.md) — requires final alignment with implementation.
- [Architecture](docs/architecture/ARCHITECTURE.md)
- [OCL constraints](docs/OCL_CONSTRAINTS.md) — formal expressions require final UML alignment.
- [API documentation](docs/api/) and [database documentation](docs/database/)
- [UML folder](docs/uml/) — sequence guide is not a finished diagram set.
- [Final report](docs/FINAL_REPORT.pdf) — local report pending final update and commit.

Before submission: finalize all required diagrams, align the SRS and formal OCL with V2.2, complete team details and contribution records, review the Postman collection against current behavior, and record any remaining acceptance tests. Keep the development branch synchronized and do not commit secrets, database dumps or build outputs.
