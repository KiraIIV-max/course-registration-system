# University Course Registration System

A microservices-based university course registration platform built using Spring Boot, Spring Cloud, PostgreSQL, and React.

**Course:** Software Engineering II

**Architecture:** Microservices Architecture

**Project Status:** Active Development

**Active Branch:** development

**Last Updated:** December 4, 2026

**Current Milestone:** Discovery Server, API Gateway and Auth Service verified in Docker; remaining services and full-system integration pending.

## 1. Project Overview

The University Course Registration System is a web-based application designed to manage university courses, student enrollment, authentication, and academic grades.

The system follows a Microservices Architecture, where independent services handle different business responsibilities and communicate through REST APIs.

The project demonstrates software engineering principles, distributed systems, secure authentication, business-rule enforcement, database management, and containerized deployment.

For current implementation progress and individual contributions, see [Team Progress Tracker](docs/PROGRESS.md).

## 2. Project Objectives

- Build a modular and maintainable university registration platform.
- Apply Microservices Architecture and separation of concerns.
- Implement secure authentication and role-based authorization.
- Manage university courses and academic information.
- Allow students to register for available courses.
- Enforce business rules and data validation.
- Implement service discovery and API routing.
- Implement client-side load balancing.
- Apply Aspect-Oriented Programming (AOP).
- Apply Object Constraint Language (OCL).
- Document and test REST APIs.
- Containerize the application using Docker.
- Support collaborative development using Git and GitHub.

## 3. Main Features

### Authentication and Authorization

- Student registration.
- User login.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based access control.
- Student profile management.
- Protected API endpoints.

### Course Management

- Create courses.
- Update course information.
- Delete courses according to business rules.
- View available courses.
- Manage course capacity.
- Check course availability.
- Search and filter courses, subject to approved requirements.

### Student Enrollment

- Register students in available courses.
- Prevent duplicate enrollment.
- Validate available course capacity.
- Validate enrollment eligibility.
- View student enrollments.
- Withdraw from courses according to business rules.

### Grade Management

- Assign student grades.
- Update grades.
- Retrieve student grades.
- Validate grade ranges.
- Verify enrollment before assigning grades.
- Calculate GPA, subject to approved requirements.

### Frontend

- Login and registration pages.
- Student Dashboard.
- Administrator Dashboard.
- Course management.
- Student enrollment management.
- Grade management.
- Responsive user interface.
- Role-based navigation.

Authentication and student profile management are implemented in Auth Service. Course, enrollment, grade and frontend features represent the planned scope; their implementation status has not been verified in this milestone. See the Team Progress Tracker.

## 4. System Architecture

The application consists of four business microservices, a Discovery Server, an API Gateway, a React frontend, and PostgreSQL data storage.

### Architecture Components

| Component | Responsibility |
|---|---|
| React Frontend | User interface |
| API Gateway | Client entry point and request routing |
| Eureka Discovery Server | Service registration and discovery |
| Auth Service | Authentication and student management |
| Course Service | Course management and availability |
| Enrollment Service | Student course registration |
| Grade Service | Academic grade management |
| PostgreSQL | Persistent relational data storage |

### Communication

- Frontend requests are sent through the API Gateway.
- API Gateway routes requests to the appropriate microservice.
- Business microservices register with Eureka.
- Spring Cloud LoadBalancer selects available service instances.
- OpenFeign is planned for selected synchronous inter-service communication; actual inter-service calls remain pending verification.
- Each business microservice owns its data.

The finalized architecture diagram will be maintained in the architecture documentation.

See [Architecture Documentation](docs/architecture/ARCHITECTURE.md).

## 5. Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 25 LTS | Backend programming language |
| Spring Boot | Backend application framework |
| Spring Cloud Gateway WebFlux | API Gateway |
| Netflix Eureka | Service discovery |
| Spring Cloud OpenFeign | Inter-service communication |
| Spring Cloud LoadBalancer | Client-side load balancing |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL | Relational database |
| Flyway | Database migrations, subject to team approval |
| Jakarta Bean Validation | Input validation |
| Spring AOP | Cross-cutting concerns |
| Maven | Build and dependency management |
| JUnit | Unit testing |
| Mockito | Dependency mocking |
| springdoc OpenAPI | API documentation |

### Frontend

| Technology | Purpose |
|---|---|
| React | User interface development |
| Vite | Frontend build tooling |
| JavaScript | Frontend programming |
| HTML | Page structure |
| CSS | Styling and responsive design |
| Axios or Fetch API | HTTP communication |

### Development Tools

| Tool | Purpose |
|---|---|
| VS Code | Development environment |
| Git | Version control |
| GitHub | Team collaboration |
| Postman | API testing |
| Swagger UI | Interactive API documentation |
| DBeaver | Database management |
| Docker | Containerization |
| Docker Compose | Multi-container orchestration |
| draw.io | UML and architecture diagrams |

### Technology Versions

| Technology | Recorded Team Version |
|---|---|
| Java JDK | 25.0.1 |
| Maven | 3.10.1 |
| Maven Wrapper (infrastructure and Auth) | 3.3.4 |
| Docker Java JDK / JRE | Eclipse Temurin 25.0.5.1+2 |
| Spring Boot | 4.1.3 |
| Spring Cloud | 2025.1.5 |
| PostgreSQL | 18.7 |
| Node.js | 22.16.0 |
| npm | 10.9.2 |
| Docker Engine | 29.8.0 |
| Docker Compose | 5.5.1 |
| Git | 2.49.0 |

All team members should use the agreed technology baseline. Docker Engine 29.9.3 and Docker Compose 5.7.0 (Docker Desktop 4.99.0) were tested locally on 26 November 2026; adoption as the shared baseline is pending team approval. The recorded team versions above remain unchanged until agreed.

Spring Boot and Spring Cloud dependencies should be managed through Spring Boot dependency management and the Spring Cloud BOM.

Each service should include only the dependencies required for its responsibilities.

## 6. Repository Structure

    course-registration-system/
    |-- backend/
    |   |-- discovery-server/
    |   |   |-- Dockerfile
    |   |   `-- .dockerignore
    |   |-- api-gateway/
    |   |   |-- Dockerfile
    |   |   `-- .dockerignore
    |   |-- auth-service/
    |   |   |-- src/
    |   |   |-- pom.xml
    |   |   |-- Dockerfile
    |   |   |-- .dockerignore
    |   |   `-- README.md
    |   |-- course-service/
    |   |-- enrollment-service/
    |   `-- grade-service/
    |-- frontend/
    |-- docker/
    |-- docs/
    |   |-- requirements/
    |   |   `-- SRS.md
    |   |-- architecture/
    |   |   `-- ARCHITECTURE.md
    |   |-- uml/
    |   |-- database/
    |   |   `-- AUTH_DATABASE.md
    |   |-- api/
    |   |   |-- AUTH_API.md
    |   |   `-- postman/
    |   |-- OCL_CONSTRAINTS.md
    |   |-- API_STANDARDS.md
    |   |-- DEVELOPMENT_GUIDE.md
    |   `-- PROGRESS.md
    |-- .github/
    |   `-- workflows/
    |-- compose.yaml
    |-- compose.auth.yaml
    |-- .editorconfig
    |-- .gitignore
    `-- README.md

Some directories may contain placeholders until their assigned services or documentation are implemented.

## 7. Service Names and Ports

| Service | Application Name | Port |
|---|---|---:|
| Discovery Server | discovery-server | 8761 |
| API Gateway | api-gateway | 8090 |
| Auth Service | auth-service | 8081 |
| Course Service | course-service | 8082 |
| Enrollment Service | enrollment-service | 8083 |
| Grade Service | grade-service | 8084 |
| PostgreSQL | postgresql | 5432 |
| React Frontend | frontend | 5173 |

Ports 8761, 8090 and 8081 are verified in the current Docker deployment; host PostgreSQL uses 5432. Auth port 8081 is published only on loopback for development diagnostics and Swagger. The remaining ports are proposed assignments.

## 8. API Gateway and Routing

The API Gateway is the primary entry point for external clients.

**Base URL:** http://localhost:8090

### Configured Routes

| API Path | Destination |
|---|---|
| `/api/auth/**` | `lb://auth-service` |
| `/api/students/**` | `lb://auth-service` |
| `/api/courses/**` | `lb://course-service` |
| `/api/enrollments/**` | `lb://enrollment-service` |
| `/api/grades/**` | `lb://grade-service` |

The Gateway uses Eureka service discovery and Spring Cloud LoadBalancer.

External clients should communicate with business microservices through the Gateway.

Auth routing through the Gateway is verified: GET `/api/students/me` without a JWT returns the Auth Service error response HTTP 401. Routing to other business services and distribution across multiple instances remain pending.

### Implemented Auth API

| Method | Endpoint | Access | Success |
|---|---|---|---:|
| POST | `/api/auth/register` | Public | 201 |
| POST | `/api/auth/login` | Public | 200 |
| GET | `/api/students/me` | STUDENT | 200 |
| PUT | `/api/students/me` | STUDENT | 200 |
| GET | `/api/students` | ADMIN | 200 |
| GET | `/api/students/{studentId}` | ADMIN | 200 |
| PUT | `/api/students/{studentId}` | ADMIN | 200 |

See [Auth API contract](docs/api/AUTH_API.md).

## 9. User Roles and Permissions

### STUDENT

- Register and log in.
- View the personal profile and update the full name; department and academic level must remain unchanged.
- View available courses.
- Register for eligible courses.
- Withdraw from courses according to business rules.
- View personal enrollments and grades.

### ADMIN

- Manage course information.
- Manage course capacity.
- View all student profiles, retrieve a profile by its ID, and update full name, department and academic level.
- Manage enrollments.
- Assign and update grades.

The Auth Service implements ADMIN and STUDENT roles. Public registration creates only STUDENT accounts. Permissions in other services remain proposed and must match the approved Software Requirements Specification.

## 10. Business Rules and OCL

### Business Rules

1. A student cannot have duplicate active enrollments in the same course.
2. A course cannot exceed its maximum enrollment capacity.
3. Enrollment requires an authenticated student.
4. Students cannot access another student's private academic information without authorization.
5. Grades must satisfy the approved grading scale.
6. Grade assignment requires a valid enrollment.
7. Enrollment and grade operations must reference valid academic records.

Implemented Auth rules include unique normalized email and student number, positive academic level, registration password of at least eight characters and at most 72 UTF-8 bytes, transactional user/profile creation, and protection of student department and academic level from self-service changes. Other business rules remain subject to requirements review.

### Object Constraint Language

The project must include at least five OCL constraints covering invariants, preconditions, and postconditions.

Potential constraint areas include:

- Positive course capacity.
- Maximum enrollment capacity.
- Duplicate enrollment prevention.
- Valid grade ranges.
- Enrollment eligibility.
- Successful registration state.

Approved OCL constraints must be documented in the UML model and enforced in the implementation. [OCL business-rule traceability](docs/OCL_CONSTRAINTS.md) is a draft; formal expressions and UML consistency review remain pending.

## 11. Security and API Standards

The security architecture includes the following controls, implemented in Auth Service and planned for other business services as applicable:

- Spring Security.
- JWT authentication.
- BCrypt password hashing.
- Role-based authorization.
- Protected API endpoints.
- Resource ownership validation.
- Secure environment variables.
- Request DTO validation.
- Consistent exception handling.

Auth uses BCrypt strength 12, stateless HS256 JWTs with issuer `auth-service`, a 3600-second lifetime, and a Base64 signing secret decoding to at least 32 bytes. Protected endpoints validate JWTs and roles in Auth Service. Shared token validation, internal authentication, CORS and production security hardening remain pending.

Passwords, JWT signing secrets, and database credentials must never be committed to GitHub.

Business microservices should follow a layered architecture:

Controller → Service → Repository → Database

Entities must not be exposed directly through public APIs.

All members should review and follow the shared API standards after team approval.

See [API and Security Standards](docs/API_STANDARDS.md).

## 12. Aspect-Oriented Programming

The project must implement at least two AOP aspects.

### Logging Aspect

Records relevant method execution and application events using an appropriate advice type, such as @Before.

### Execution Time Aspect

Measures method execution duration using @Around.

Pointcuts, advice types, and execution results must be documented.

Sensitive information must not appear in application logs.

## 13. Database Architecture

PostgreSQL is the primary relational database.

Each business microservice should own its database or schema.

Database access is implemented using Spring Data JPA and Hibernate.

### Database Guidelines

- Define primary keys and appropriate constraints.
- Use consistent naming conventions.
- Use transactions where required.
- Prevent invalid and duplicate records.
- Avoid direct access to another service's database.
- Communicate through service APIs for cross-service operations.
- Store database credentials securely.
- Maintain database migration history when migrations are adopted.

Auth owns `auth_db` with `users` and `student_profiles` tables (one-to-zero-or-one relationship from user to profile). `auth_test_db` is separate and uses Hibernate create-drop for integration tests; development uses update. Never apply create-drop to development or production data. PostgreSQL 18.7 runs on the Windows host in the current deployment. See [Auth Database](docs/database/AUTH_DATABASE.md). Remaining database designs, migrations and final ERD remain pending.

## 14. API Documentation and Testing

### API Documentation

Each business microservice must provide Swagger/OpenAPI documentation covering:

- Endpoint paths.
- HTTP methods.
- Request and response DTOs.
- Authentication requirements.
- Request and response examples.
- HTTP status codes.
- Validation and error responses.

### Testing Strategy

**Unit Testing**

- JUnit.
- Mockito.
- Business logic tests.
- Validation tests.

**Integration Testing**

- Database integration.
- API endpoint behavior.
- Service communication.
- Authentication and authorization.
- Gateway routing.
- Service discovery.
- Load balancing.

**Manual Testing**

- Postman collections.
- Positive and negative test cases.
- Business-rule validation.
- Frontend integration.

All external API tests should use the API Gateway.

### Verified Auth Milestone (December 4, 2026)

| Test suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| AuthServiceTest | 8 | 0 | 0 | 0 |
| StudentServiceTest | 8 | 0 | 0 | 0 |
| AuthIntegrationTest | 12 | 0 | 0 | 0 |
| Total | 28 | 0 | 0 | 0 |

The selected Maven test run completed successfully in 26.954 seconds using the isolated test database. This does not establish that an unrestricted Maven test run or the complete system passes.

From `backend/auth-service`, after configuring database credentials and creating the isolated test database:

```cmd
mvnw.cmd clean test -Dtest=AuthServiceTest,StudentServiceTest,AuthIntegrationTest
```

Auth Swagger UI: http://localhost:8081/swagger-ui.html

Auth OpenAPI JSON: http://localhost:8081/v3/api-docs

The 17-request Auth Postman collection is prepared under `docs/api/postman/`. Import the collection and local environment, select the Gateway base URL `http://localhost:8090`, configure the actual administrator password locally, and run the collection once in order. The final collection run against Docker remains pending verification. Do not commit actual credentials or generated tokens.

Verified test results are recorded in [PROGRESS.md](docs/PROGRESS.md).

## 15. Local Development Setup

### Prerequisites

Install and configure:

- Java JDK 25.
- Apache Maven.
- PostgreSQL.
- Node.js and npm.
- Docker Desktop.
- Git.
- VS Code with Java and Spring Boot extensions.

### Clone the Repository

    git clone -b development https://github.com/KiraIIV-max/course-registration-system.git
    cd course-registration-system

### Verify the Environment

    java -version
    javac -version
    mvn -version
    node -v
    npm -v
    git --version
    docker --version
    docker compose version
    psql --version

Maven must use JDK 25 for the current backend configuration.

### Windows Java and Maven Configuration

If the wrong Java or Maven version is selected, configure the current Windows CMD session:

    set "JAVA_HOME=C:\Program Files\Java\jdk-25"
    set "MAVEN_HOME=C:\apache-maven-3.10.1"
    set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
Verify the configuration:

    java -version
    javac -version
    mvn -version

Adjust installation paths according to your computer.
These commands affect only the current CMD session.

## 16. Running the Backend Infrastructure Locally (Without Docker)

This is an alternative to Docker Compose (Section 17). Do not run both modes simultaneously on the same ports.

### Step 1 — Start Eureka Discovery Server

Open a terminal from the repository root:

    cd backend\discovery-server
    mvn clean verify
    mvn spring-boot:run

Open the Eureka Dashboard:

http://localhost:8761

Keep the Discovery Server running.

### Step 2 — Start API Gateway

Open a second terminal from the repository root:

    cd backend\api-gateway
    mvn clean verify
    mvn spring-boot:run

Ensure the correct Java and Maven versions are configured in this terminal.

### Step 3 — Verify API Gateway

Open:

http://localhost:8090/actuator/health

Expected HTTP status: 200 OK.

Expected health status: UP.

### Step 4 — Verify Eureka Registration

Open:

http://localhost:8761

The Eureka Dashboard should display API-GATEWAY with status UP after registration completes.

### Step 5 — Test Initial Gateway Routing

Open a third terminal:

    curl -i http://localhost:8090/api/auth/test
    curl -i http://localhost:8090/api/students
    curl -i http://localhost:8090/api/courses
    curl -i http://localhost:8090/api/enrollments
    curl -i http://localhost:8090/api/grades

HTTP 503 Service Unavailable is expected when no destination business-service instances are registered.

These initial checks do not establish successful business-service routing or load balancing.

### Step 6 — Start Auth Service Locally (Optional)

With Eureka and Gateway running locally, stop any container or process already using port 8081. Provision `auth_db` and `auth_test_db` as described in [Auth Database](docs/database/AUTH_DATABASE.md). From `backend/auth-service` in a separate Windows CMD window:

```cmd
set "DB_USERNAME=auth_user"
set "DB_PASSWORD=YOUR_ACTUAL_PASSWORD"
set "JWT_SECRET=YOUR_BASE64_SECRET"
set "EUREKA_INSTANCE_HOSTNAME=localhost"
set "ADMIN_BOOTSTRAP_ENABLED=false"
mvnw.cmd spring-boot:run
```

Replace placeholders with local values. If the Gateway runs inside Docker instead, use `host.docker.internal` as the Auth instance hostname. Do not run both Auth modes simultaneously. For a fresh database, follow the administrator initialization instructions in the Auth Service configuration and disable bootstrap after creation.

Verify `http://localhost:8081/actuator/health` and `http://localhost:8090/api/students/me` (expected 401 without a token after registration propagates).

### Step 7 — Stop the Services

Press Ctrl + C in each running terminal.

### Troubleshooting

If port 8090 is already in use:

    netstat -ano | findstr :8090

Check whether an existing Gateway instance is running:
    curl -i http://localhost:8090/actuator/health

Do not start duplicate instances on the same port.

If Eureka is unavailable, verify that the Discovery Server is running on port 8761.

## 17. Docker and Deployment

### Current Infrastructure Milestone

The root `compose.yaml` defines Discovery Server and API Gateway. The `compose.auth.yaml` overlay adds Auth Service. All three containers were verified healthy together on December 4, 2026. PostgreSQL remains on the Windows host.

| Service | Image | Host port |
|---|---|---:|
| Discovery Server | `course-registration/discovery-server:0.0.3` | 8761 |
| API Gateway | `course-registration/api-gateway:0.0.3` | 8090 |
| Auth Service | `course-registration/auth-service:0.0.1` | 127.0.0.1:8081 |

### Multi-Stage Docker Builds

All three implemented services have a Dockerfile and a `.dockerignore`. The builder uses Java 25 JDK and Maven Wrapper 3.3.4 with Maven 3.10.1 to package source code. The runtime stage copies the packaged JAR into a Java 25 JRE image. No prebuilt local `target/` directory is required. The three runtime stages install curl using APT with `--no-install-recommends` and remove package lists. The curl package version is not pinned. Tests are skipped during Docker packaging; run infrastructure verification and the selected Auth test command in Section 14 separately before integration. Auth runs as a non-root `spring` user.

The base images are pinned by digest:

- JDK: `eclipse-temurin:25-jdk@sha256:ce2ef9d2d67a68de5e196d4de9d743327c44a10b57fe02ec39f572c652cacfd3`
- JRE: `eclipse-temurin:25-jre@sha256:4ed132f6832e9804b123e89a849a7b4502756ae64a4ee08ebab939d9d5d0a9fa`

The Docker runtime uses Temurin 25.0.5.1+2, while the recorded local JDK baseline is 25.0.1. Both use Java 25. Review pinned images periodically for security updates.

### Start with Docker Compose

Start Docker Desktop in Linux container mode. From the repository root, ensure ports 8761 and 8090 are free and run:

```cmd
docker compose config
docker compose up --build -d --wait
docker compose ps
```

The Compose build uses the service source directories and creates a shared bridge network. The Gateway connects to Eureka using `http://discovery-server:8761/eureka/` inside Docker, not localhost. Both services use curl-based health checks against `/actuator/health`. The Gateway waits for Eureka to become healthy through `depends_on: condition: service_healthy`. Checks run every 10 seconds, with a 5-second timeout, 5 retries and a 40-second startup grace period. This controls initial startup, not ongoing dependency recovery or automatic restart on unhealthy status.

### Start Infrastructure and Auth Together (Current Verified Deployment)

Prerequisites: Docker Desktop running in Linux mode, PostgreSQL running on the host, `auth_db` provisioned with an authorized database role, and ports 8761, 8090 and 8081 available. For a fresh database, create the administrator separately using the configured bootstrap mechanism; the current Compose overlay disables bootstrap.

From the project root in Windows CMD, set local credentials and a signing secret (do not use the literal placeholders):

```cmd
set "DB_USERNAME=auth_user"
set "DB_PASSWORD=YOUR_ACTUAL_PASSWORD"
set "JWT_SECRET=YOUR_BASE64_SECRET"
docker compose -f compose.yaml -f compose.auth.yaml config --quiet
docker compose -f compose.yaml -f compose.auth.yaml up -d --build --wait
docker compose -f compose.yaml -f compose.auth.yaml ps
```

Generate a Base64 secret from at least 32 cryptographically random bytes and retain it securely for subsequent runs. Changing the secret invalidates previously issued tokens. Use the same Compose file pair for all commands managing this deployment. If the images are already built, `up -d --no-build` can be used instead.

Auth connects to `jdbc:postgresql://host.docker.internal:5432/auth_db`, registers with Eureka at `http://discovery-server:8761/eureka/`, and advertises the hostname `auth-service`. It shares the `course-registration-network` bridge and depends on healthy Eureka. Host PostgreSQL must accept the required connection; restrict access to authorized clients rather than broadly exposing the database.

```cmd
curl.exe -i http://localhost:8081/actuator/health
curl.exe -i http://localhost:8761/eureka/apps/AUTH-SERVICE
curl.exe -i http://localhost:8090/api/students/me
docker compose -f compose.yaml -f compose.auth.yaml logs --tail 100 auth-service
```

| Verification (December 4, 2026) | Result |
|---|---|
| Auth Docker image build | Successful |
| PostgreSQL connection | Connected to auth_db, PostgreSQL 18.7 |
| Eureka registration | HTTP 204 |
| Eureka registry | HTTP 200, AUTH-SERVICE UP |
| Auth health | HTTP 200, UP |
| Gateway protected route without token | Expected HTTP 401 |
| Compose health | All three containers healthy |
| Final Docker Postman collection | Pending verification |

An initial 503 resolved on a later request; registry/cache propagation delay is suspected, not proven. If it persists, inspect Eureka and Gateway logs and internal network connectivity. Health checks do not guarantee that every business operation works.

Stop the current deployment using:

```cmd
docker compose -f compose.yaml -f compose.auth.yaml stop
```

### Clean Build and Verify the Infrastructure

To rebuild without the build cache and recreate the containers:

```cmd
docker compose build --no-cache
docker compose up -d --force-recreate --wait
docker compose ps
docker inspect --format "{{.State.Health.Status}}" discovery-server
docker inspect --format "{{.State.Health.Status}}" api-gateway
```

Both containers should report `healthy`.

```cmd
curl -i http://localhost:8761/actuator/health
curl -i http://localhost:8090/actuator/health
curl -i -H "Accept: application/json" http://localhost:8761/eureka/apps/API-GATEWAY
docker compose logs api-gateway | findstr /C:"registration status"
curl -i http://localhost:8090/api/courses
```

Open the [Eureka Dashboard](http://localhost:8761) and verify that API-GATEWAY is UP.

| Test (26 November 2026) | Verified result |
|---|---|
| Compose configuration and image build | Passed |
| Clean build (both images, 0.0.3) | Passed, 143.6 seconds |
| Compose health checks | Both healthy |
| Health-dependent startup | Passed |
| Both containers and shared network | Running |
| Eureka health | HTTP 200, UP |
| Gateway health | HTTP 200, UP |
| Eureka registry query | HTTP 200, API-GATEWAY UP |
| Gateway registration | HTTP 204 |
| Course route without registered destination | HTTP 503 (expected) |

### Common Docker Commands (Base Infrastructure Only)

For the Auth deployment, use `docker compose -f compose.yaml -f compose.auth.yaml` in place of `docker compose` below, with the required environment variables set.

| Command | Purpose |
|---|---|
| `docker compose up --build -d --wait` | Build and start services |
| `docker compose up -d` | Start without explicitly requesting a rebuild |
| `docker compose ps` | Display service status |
| `docker compose logs --tail 30` | Display recent logs |
| `docker compose logs -f` | Follow logs |
| `docker compose stop` | Stop services |
| `docker compose down` | Remove Compose containers and its network |
| `docker compose restart` | Restart services |

### Remaining Deployment Work

The planned complete environment includes the remaining Course, Enrollment and Grade services, PostgreSQL container(s) or an approved host database configuration, and the React frontend if included in final deployment. Each backend service must provide a Dockerfile. The current development deployment has infrastructure ports published on all interfaces and Auth bound to loopback. Auth runs as a non-root user; infrastructure runtime permissions still require review. Final unified Compose configuration, cross-machine verification, shared JWT configuration, actual load distribution, database provisioning, production hardening and complete system testing remain pending.

## 18. Git Workflow and Team Responsibilities

### Branches

| Branch | Purpose |
|---|---|
| main | Stable and reviewed milestones |
| development | Active development and integration |

All team members should work on the shared development branch according to the agreed workflow.

### Start Working

    git switch development
    git pull --ff-only origin development
    git status

### Contribution Guidelines

- Coordinate task ownership before making changes.
- Avoid overwriting teammates' work.
- Test changes before committing.
- Use meaningful commit messages.
- Never commit credentials or generated build outputs.
- Update relevant documentation.
- Record completed work in PROGRESS.md.
- Resolve conflicts without discarding other members' contributions.
- Do not force-push the shared development branch.
- Merge stable milestones into main through reviewed Pull Requests.

### Example Commit Messages

    feat(auth): implement login endpoint
    feat(course): add course management
    fix(enrollment): prevent duplicate enrollment
    test(grade): add grade validation tests
    docs: update API documentation
    chore: configure Docker environment

### Team Responsibilities

| Member | Responsibility |
|---|---|
| Member 1 | Infrastructure and Integration |
| Member 2 | Authentication and Students |
| Member 3 | Course Management |
| Member 4 | Enrollment Management |
| Member 5 | Grades and AOP |
| Member 6 | Frontend and Documentation |

Detailed responsibilities, individual task checklists, contributions, blockers, and testing results are maintained in the Team Progress Tracker.

## 19. Project Documentation

| Document | Purpose |
|---|---|
| [README.md](README.md) | Project overview and startup instructions |
| [PROGRESS.md](docs/PROGRESS.md) | Team progress and individual contributions |
| [DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md) | Development setup and team workflow |
| [API_STANDARDS.md](docs/API_STANDARDS.md) | Shared API and security conventions |
| [SRS.md](docs/requirements/SRS.md) | Software Requirements Specification |
| [ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md) | System architecture |
| [Auth README](backend/auth-service/README.md) | Auth setup and implementation |
| [AUTH_API.md](docs/api/AUTH_API.md) | Auth endpoint contracts |
| [AUTH_DATABASE.md](docs/database/AUTH_DATABASE.md) | Auth persistence design |
| [OCL_CONSTRAINTS.md](docs/OCL_CONSTRAINTS.md) | Business-rule traceability draft |
| [Postman files](docs/api/postman/) | API test collection and environment |

### Required Project Deliverables

- Software Requirements Specification.
- Use Case Diagram and descriptions.
- Class Diagram.
- Sequence Diagram.
- Activity Diagram.
- Architecture Diagram.
- Entity Relationship Diagram.
- At least five OCL constraints.
- OCL enforcement documentation.
- AOP implementation and documentation.
- Swagger/OpenAPI documentation.
- Postman collection.
- Dockerfiles.
- Docker Compose configuration.
- Final project report.
- Individual member contributions.
- Project cover sheet.

All diagrams and documentation must remain consistent with the actual implementation.

## 20. Project Progress and Development Roadmap

### Development Roadmap

1. Environment and repository setup.
2. Requirements analysis and initial documentation.
3. Eureka Discovery Server.
4. API Gateway.
5. Shared API and security standards.
6. Infrastructure containerization.
7. Authentication and Students Service.
8. Course Service.
9. Enrollment Service.
10. Grade Service and AOP.
11. React Frontend.
12. Service integration and testing.
13. Complete Docker Compose environment.
14. Final documentation and project delivery.

### Infrastructure Checkpoint

The Eureka Discovery Server and API Gateway have been initialized, built, and verified locally.

Gateway registration, health checks, and initial unavailable-service routing behavior have been tested.

The initial Docker Compose environment, pinned multi-stage images, shared Docker network, Eureka registration, and both health endpoints have been verified. The initial milestone was published to development in commit `925337c`. Version 0.0.3 adds curl-based Compose health checks and health-dependent startup. Clean builds, both healthy containers, Eureka registration and the expected unavailable-course response were verified on 26 November 2026. The health-check milestone was published in commit `18dd7ee`.

### Auth Service Checkpoint

Auth core implementation, 28 selected automated tests, PostgreSQL connectivity, Docker image build, Eureka registration and protected Gateway routing were verified on December 4, 2026. The Auth milestone is pending repository review and publication. Final Docker Postman execution, formal OCL and UML review, shared security coordination and confirmation of actual individual contributions remain outstanding.

Remaining business-service routing, actual load distribution, cross-service communication, complete deployment and full system integration remain pending verification.

For the latest status of every task and team member, refer to:

**[Team Progress Tracker](docs/PROGRESS.md)**

This README should be updated when project architecture, setup instructions, dependencies, or major milestones change. Daily task updates should be recorded in PROGRESS.md.

---

**Project:** University Course Registration System

**Course:** Software Engineering II

**Architecture:** Microservices

**Repository:** https://github.com/KiraIIV-max/course-registration-system

**Documentation Status:** Active Development
