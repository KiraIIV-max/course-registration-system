# System Architecture — University Course Registration System

**Version:** Draft 1.4

**Date:** December 4, 2026

**Status:** Infrastructure and Auth Service verified locally and in Docker Compose; remaining business services, frontend and final team approval pending.

## 1. Architecture Overview

The University Course Registration System follows a Microservices Architecture.

The system consists of a React frontend, an API Gateway, a Eureka Discovery Server, four independent business microservices, and PostgreSQL data storage.

The architecture separates business responsibilities into independent services to improve maintainability, modularity, scalability, and team collaboration.

The Eureka Discovery Server and API Gateway have been implemented and verified locally.

Containerized Eureka and API Gateway (0.0.3) and Auth Service (0.0.1) have been verified. Auth connects to PostgreSQL 18.7 on the Windows host and registers with Eureka. All three containers reported healthy on December 4, 2026. The protected Auth route through Gateway returned the expected HTTP 401 without a token. The 28 selected Auth automated tests passed. Remaining services, complete frontend integration and final system deployment remain pending.

## 2. Logical Architecture

The system follows the following communication structure:

- React Frontend communicates with the API Gateway.
- API Gateway routes requests to the four business microservices.
- Eureka Discovery Server provides service registration and discovery.
- Spring Cloud LoadBalancer resolves available service instances.
- OpenFeign supports selected inter-service communication.
- Each business microservice owns its database or schema.

### Architecture Diagram

The final Architecture Diagram must be prepared and reviewed by the team using draw.io.

It must include:

- React Frontend.
- API Gateway.
- Eureka Discovery Server.
- Auth Service.
- Course Service.
- Enrollment Service.
- Grade Service.
- PostgreSQL databases or isolated schemas.
- Service ports.
- Client request flows.
- Service registration and discovery.
- Inter-service communication.
- Docker containers and networking.

The diagram must remain consistent with the actual implementation.

## 3. Component Responsibilities

| Component | Responsibility |
|---|---|
| React Frontend | User interface for students and administrators |
| API Gateway | External entry point, request routing, and load balancing |
| Eureka Discovery Server | Service registration and discovery |
| Auth Service | User identity, authentication, student management, and authorization support |
| Course Service | Course catalog, course management, capacity, and availability |
| Enrollment Service | Student registration, withdrawal, and enrollment rules |
| Grade Service | Grade assignment, validation, and retrieval |
| PostgreSQL | Persistent relational data storage |

Current implementation status is maintained in [PROGRESS.md](../PROGRESS.md).

## 4. Backend Repository Layout

    backend/
    |-- discovery-server/
    |-- api-gateway/
    |-- auth-service/
    |-- course-service/
    |-- enrollment-service/
    `-- grade-service/

Additional project directories:

- frontend/
- docker/
- compose.yaml (repository root)
- docs/

Each backend service is maintained as an independent Spring Boot Maven project. Discovery Server, API Gateway and Auth Service contain a Dockerfile and .dockerignore. The root compose.auth.yaml overlay adds the Auth Service to compose.yaml.

## 5. Service Names and Ports

| Component | Application Name | Port |
|---|---|---:|
| Eureka Discovery Server | discovery-server | 8761 |
| API Gateway | api-gateway | 8090 |
| Auth Service | auth-service | 8081 |
| Course Service | course-service | 8082 |
| Enrollment Service | enrollment-service | 8083 |
| Grade Service | grade-service | 8084 |
| PostgreSQL | postgresql | 5432 |
| React Frontend | frontend | 5173 |

Discovery Server, Gateway and Auth Service ports have been verified locally and through Docker Compose. PostgreSQL runs on the Windows host on port 5432.

Remaining ports represent the proposed development assignments.

## 6. Communication Design

### 6.1 Client-to-Service Communication

The React frontend communicates with the API Gateway through REST APIs.

External clients must not bypass the Gateway to access business APIs directly.

Gateway base URL:

http://localhost:8090

Authentication and authorization must be enforced at appropriate backend boundaries.

### 6.2 Gateway Routing

The following routes are configured in the API Gateway:

| Route ID | Path | Destination |
|---|---|---|
| auth-route | /api/auth/** | lb://auth-service |
| students-route | /api/students/** | lb://auth-service |
| course-route | /api/courses/** | lb://course-service |
| enrollment-route | /api/enrollments/** | lb://enrollment-service |
| grade-route | /api/grades/** | lb://grade-service |

The lb:// scheme enables service-name-based routing through Spring Cloud LoadBalancer.

The configured routes preserve incoming request paths.
Business service endpoints must match the agreed route prefixes.

The students route has been verified against the Dockerized Auth Service: GET /api/students/me returned HTTP 401 with the Auth Service error response when no JWT was supplied. The initial HTTP 503 resolved on retry; registry/cache propagation delay is suspected, not proven. Successful authenticated operations through the Docker Gateway and all remaining business routes require final verification.

### 6.3 Service Discovery

Netflix Eureka provides service registration and discovery.

Discovery Server configuration:

- Application name: discovery-server.
- Port: 8761.
- Self-registration: disabled.
- Registry fetching: disabled.

Eureka Dashboard:

http://localhost:8761

Eureka Registry:

http://localhost:8761/eureka/

The API Gateway and Auth Service have successfully registered with Eureka. Auth registration returned HTTP 204; registry lookup returned HTTP 200 with AUTH-SERVICE UP, hostname auth-service and port 8081.

All business microservices must register using their assigned application names.

### 6.4 Inter-Service Communication

REST over HTTP is the planned communication mechanism.
Spring Cloud OpenFeign will support selected synchronous service calls.

Proposed service dependencies:

| Calling Service | Destination | Purpose |
|---|---|---|
| Enrollment Service | Auth Service | Verify student information |
| Enrollment Service | Course Service | Verify course availability and capacity |
| Grade Service | Enrollment Service | Verify valid student enrollment |

These dependencies are proposed and must be reviewed before implementation.

Inter-service communication must:

- Use service discovery where applicable.
- Avoid hardcoded service hostnames and ports.
- Apply appropriate authentication and authorization.
- Configure reasonable timeouts.
- Handle unavailable downstream services.
- Avoid uncontrolled retries.
- Avoid direct access to another service's database.

### 6.5 Load Balancing

Spring Cloud LoadBalancer is included in the API Gateway.

When multiple instances of a destination service are registered, the Gateway can resolve and select available instances.

Verification requires:

1. Start multiple instances of the same business microservice.
2. Configure different instance ports.
3. Register all instances using the same application name.
4. Send repeated requests through the API Gateway.
5. Verify that requests reach multiple instances.

Actual load distribution has not yet been verified.

## 7. Data Ownership

Each business microservice owns its entities and persistence schema.

Auth uses a dedicated PostgreSQL database, auth_db, owned by auth_user, and a separate auth_test_db for integration testing. The remaining services’ physical provisioning strategy remains subject to team approval.

| Service | Owned or Planned Data |
|---|---|
| Auth Service | Implemented: auth_db, users and student_profiles |
| Course Service | Courses, course capacity, and catalog information |
| Enrollment Service | Enrollment records and enrollment status |
| Grade Service | Grade records associated with valid enrollments |

### Database Architecture Rules

- Use PostgreSQL.
- Maintain independent database or schema ownership.
- Use Spring Data JPA and Hibernate.
- Define appropriate primary keys and constraints.
- Avoid direct cross-service database access.
- Use stable identifiers for cross-service references.
- Validate cross-service references through service APIs.
- Use transactions where required.
- Do not assume foreign keys across independent databases.
- Keep database credentials outside source control.

Auth database mappings and constraints are documented in [AUTH_DATABASE.md](../database/AUTH_DATABASE.md). The users table has an identity primary key, unique email, password_hash, role and creation timestamp. student_profiles has an identity primary key, unique student_number, unique foreign key user_id, full_name, department and positive academic_level. Registration creates the user and profile in one transaction. Admin initialization creates a user without a student profile. Development uses Hibernate update; integration testing uses create-drop exclusively in auth_test_db. Production migrations and remaining service database names and schemas are pending. Cross-service references must distinguish user IDs from student profile IDs.

## 8. Critical Business Flows

The Auth registration and login flows are implemented and tested at service level. The enrollment, withdrawal and grade flows below remain proposed until implemented and verified.

### 8.1 Student Registration and Authentication

1. A student submits registration information through the frontend.
2. The frontend sends the request to the API Gateway.
3. The Gateway routes the request to Auth Service.
4. Auth Service validates the submitted information.
5. Auth Service checks email and student-number uniqueness, hashes the password with BCrypt and persists the STUDENT user and profile in one transaction.
6. Registration returns HTTP 201 with a JWT and user DTO.
7. Login verifies credentials and returns HTTP 200 with a JWT and user DTO. Invalid credentials return HTTP 401.
8. Protected requests validate the JWT and enforce role restrictions. Students retrieve their own profile and may update their name but not their department or academic level; administrators manage student profiles.

### 8.2 Course Enrollment

1. An authenticated student submits an enrollment request through the Gateway.
2. Enrollment Service verifies authorization.
3. Enrollment Service validates the student and course.
4. Enrollment Service checks applicable enrollment rules.
5. Duplicate enrollment is prevented.
6. Course capacity is verified using the agreed consistency strategy.
7. A valid enrollment is persisted.
8. The service returns confirmation or an explicit rejection reason.

### Enrollment Consistency Risk

Checking course capacity in one service and creating enrollment records in another service can cause overbooking under concurrent requests.

The team must design an atomic capacity reservation or equivalent consistency mechanism.

The design must also handle failures occurring between capacity reservation and enrollment persistence.

The final strategy must be documented and tested.

### 8.3 Course Withdrawal

1. An authenticated student submits a withdrawal request.
2. Enrollment Service verifies ownership and enrollment status.
3. Applicable withdrawal rules are validated.
4. The enrollment is updated or removed according to the approved requirements.
5. Course capacity is adjusted using the agreed consistency strategy.
6. The service returns the result.

### 8.4 Grade Assignment

1. An authorized user submits a grade through the Gateway.
2. Grade Service verifies permissions.
3. Grade Service verifies the target enrollment.
4. The submitted grade is validated against the approved grading scale.
5. Grade Service stores the valid result.
6. The service returns an appropriate response.

Grade-entry permissions and grading rules must match the approved SRS.

## 9. Security Architecture

Auth Service implements Spring Security and JWT. Security integration in other services and shared policies remain pending.

### Authentication

Auth Service is responsible for:

- Student registration.
- Credential validation.
- BCrypt password hashing.
- JWT generation.
- User identity and role management.

### Authorization

The implemented Auth roles are:

- STUDENT.
- ADMIN.

Protected endpoints must enforce role-based authorization and resource ownership rules.

JWT validation responsibilities must be coordinated between the API Gateway and business microservices.

Business services must enforce their applicable authorization rules.

### Security Requirements

- Never store plaintext passwords.
- Never expose password hashes through APIs.
- Never commit JWT signing secrets or database credentials.
- Validate authentication tokens.
- Restrict access to private academic records.
- Prevent unauthorized grade modifications.
- Avoid logging passwords, tokens, and sensitive information.
- Configure an appropriate CORS policy.
- Secure internal service communication.

Current Auth implementation uses BCrypt strength 12, HS256 JWT signing, a Base64 secret decoding to at least 32 bytes, issuer auth-service, lifetime 3600 seconds, subject containing user ID and email and role claims. Auth validates signatures, expiry and issuer and maps the role claim to ROLE_ authorities. Public registration and login are permitted; student and administrator operations enforce their respective roles. The Gateway routes requests; it is not established as the sole JWT validation boundary. Shared token validation, audience policy, signing-key distribution or asymmetric signing, internal authentication and CORS require team review. No real secret belongs in source control. See [AUTH_API.md](../api/AUTH_API.md).

See [API and Security Standards](../API_STANDARDS.md).
## 10. Backend Layered Architecture

Business microservices should follow the following layered structure:

Controller → Service → Repository → Database

### Controller Layer

- Receives HTTP requests.
- Validates request DTOs.
- Delegates business operations.
- Returns appropriate HTTP responses.

### Service Layer

- Implements business logic.
- Enforces business rules.
- Coordinates transactions.
- Handles required inter-service communication.

### Repository Layer

- Handles database access.
- Uses Spring Data JPA.
- Executes persistence operations.

### DTO Layer

- Defines API request and response contracts.
- Prevents direct exposure of persistence entities.
- Supports input validation.

### Exception Handling

Business microservices should implement consistent exception handling using @RestControllerAdvice and appropriate security handlers.

Error responses must follow the approved shared API contract.

## 11. Cross-Cutting Concerns

The project will implement at least two Spring AOP aspects.

### Logging Aspect

Records relevant application events and selected method execution information.

An appropriate advice type, such as @Before, will be used.

### Execution Time Aspect

Measures the execution duration of selected operations using @Around.

### Additional Concerns

- Input validation.
- Global exception handling.
- Security.
- API documentation.
- Application health monitoring.
- Automated testing.
- Consistent error responses.

AOP pointcuts, advice types, and verified execution results must be documented.

## 12. OCL and Business Rule Enforcement

The project must document at least five OCL constraints.

The constraints must cover applicable:

- Invariants.
- Preconditions.
- Postconditions.

Auth business rules already implemented include unique email, unique student number, positive academic level, STUDENT-only public registration, and preservation of department and academic level for student self-updates. Business-rule traceability is recorded in [OCL_CONSTRAINTS.md](../OCL_CONSTRAINTS.md); formal OCL expressions and UML consistency remain pending team review.

Potential additional constraint areas include:

- Positive course capacity.
- Maximum enrollment capacity.
- Duplicate enrollment prevention.
- Valid grade ranges.
- Enrollment eligibility.
- Successful enrollment state.

Approved constraints must match the UML Class Diagram.
Their implementation must be enforced through appropriate mechanisms:

- Request validation.
- Service-layer business logic.
- Database constraints.
- Transaction and concurrency controls.

The final report must identify where each approved constraint is enforced.

## 13. Deployment Architecture

### 13.1 Current Deployment

The root `compose.yaml` manages the base infrastructure. The `compose.auth.yaml` overlay adds Auth Service. Both infrastructure images were previously built without cache; Auth image was subsequently built successfully. All three containers reported healthy together on December 4, 2026.

| Service | Image | Published port | Status |
|---|---|---:|---|
| discovery-server | course-registration/discovery-server:0.0.3 | 8761 | Verified |
| api-gateway | course-registration/api-gateway:0.0.3 | 8090 | Verified |
| auth-service | course-registration/auth-service:0.0.1 | 127.0.0.1:8081 | Verified |

PostgreSQL 18.7 currently runs outside Docker on the Windows host (port 5432). Auth uses jdbc:postgresql://host.docker.internal:5432/auth_db and environment-based credentials. This is a development topology, not the final portable deployment.

The Compose project is `course-registration-system`. All three services use the shared bridge network `course-registration-network` (generated name: `course-registration-system_course-registration-network`).

### 13.2 Build Architecture

All three Dockerfiles use a multi-stage build: a Java 25 JDK builder packages the source using Maven Wrapper 3.3.4 and Maven 3.10.1; a Java 25 JRE runtime receives the packaged JAR. The runtime uses Temurin 25.0.5.1+2. Local build output is excluded by `.dockerignore`. Tests are skipped during Docker packaging and must be run separately. The runtime stages install curl using apt-get with --no-install-recommends and remove package lists afterward. The curl package version is not pinned; pinned base images do not guarantee identical package versions on future builds.

Pinned base images:

- `eclipse-temurin:25-jdk@sha256:ce2ef9d2d67a68de5e196d4de9d743327c44a10b57fe02ec39f572c652cacfd3`
- `eclipse-temurin:25-jre@sha256:4ed132f6832e9804b123e89a849a7b4502756ae64a4ee08ebab939d9d5d0a9fa`

### 13.3 Docker Networking and Startup

The Gateway uses `http://discovery-server:8761/eureka/` inside Docker. Host-based development uses `http://localhost:8761/eureka/`. Container IP addresses must not be hardcoded.

Compose starts Eureka first and waits for its health check to pass before starting the Gateway, using `depends_on` with `condition: service_healthy`. Auth also depends on healthy Eureka and uses the same internal Eureka URL. Auth registers with hostname auth-service, uses a non-root runtime user and publishes its development port on localhost only. All three containers use curl against their own Actuator health endpoints.

| Health check setting | Value |
|---|---|
| Discovery Server endpoint | http://localhost:8761/actuator/health |
| API Gateway endpoint | http://localhost:8090/actuator/health |
| Auth Service endpoint | http://localhost:8081/actuator/health |
| Command | `curl -fsS` against the endpoint |
| Interval | 10 seconds |
| Timeout | 5 seconds |
| Retries | 5 |
| Start period | 40 seconds |

These checks verify HTTP health responses, not successful business-service routing or load distribution. The startup dependency does not continuously enforce downstream readiness, and an unhealthy status alone does not trigger an automatic restart. The current configuration publishes both infrastructure ports on all host interfaces and uses `restart: unless-stopped`. It is a development configuration, not a production-hardened deployment.

### 13.4 Planned Complete Deployment

| Container | Responsibility | Status |
|---|---|---|
| discovery-server | Eureka service registry | Verified |
| api-gateway | API routing and load balancing | Auth forwarding verified; multi-instance load distribution pending |
| auth-service | Authentication and student management | Core deployment verified; final Docker Postman run pending |
| course-service | Course management | Pending integration |
| enrollment-service | Enrollment management | Pending integration |
| grade-service | Grade management | Pending integration |
| PostgreSQL container or containers | Database persistence | Host PostgreSQL verified for Auth; container provisioning pending |
| frontend | React application, if included in deployment | Pending integration |

### 13.5 Deployment Requirements

- Dockerfile for each backend service.
- Compatible Java runtime images and reproducible builds.
- Environment-based configuration and secure credential management.
- Persistent database volumes.
- Appropriate health checks and readiness coordination.
- Verified Eureka registration and successful Gateway routing.
- Verified load balancing across multiple service instances.
- Review runtime permissions and exposed ports before production deployment.

The API Gateway should be the public entry point for business APIs. Other service ports should only be exposed when required for development or administration. Avoid fixed container names for services intended to be replicated.

## 14. Technology Baseline

| Technology | Version or Choice |
|---|---|
| Java JDK | 25.0.1 |
| Spring Boot | 4.1.3 |
| Spring Cloud | 2025.1.5 |
| Maven | 3.10.1 |
| Maven Wrapper (infrastructure) | 3.3.4 |
| Docker Java runtime | Temurin 25.0.5.1+2 |
| PostgreSQL | 18.7 |
| Node.js | 22.16.0 |
| npm | 10.9.2 |
| Docker Engine | 29.8.0 |
| Docker Compose | 5.5.1 |
| Frontend | React + Vite |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway Server WebFlux |
| Load Balancing | Spring Cloud LoadBalancer |
| Service Communication | OpenFeign |
| ORM | Spring Data JPA and Hibernate |
| Security | Spring Security, JWT, and BCrypt |
| Cross-Cutting Concerns | Spring AOP |
| API Documentation | springdoc OpenAPI and Swagger UI |

These technologies represent the recorded team baseline and intended architectural choices.

Not every component or dependency has been implemented or verified. Docker Engine 29.9.3 and Docker Compose 5.7.0 (Docker Desktop 4.99.0) were tested locally; the recorded team baseline remains unchanged pending team approval.

## 15. Implemented Infrastructure

### 15.1 Eureka Discovery Server

**Directory:** backend/discovery-server

**Main Class:** com.courseregistration.discovery.DiscoveryServerApplication

**Application Name:** discovery-server

**Port:** 8761

**Implementation Commit:** 4b8cd1f

Verified locally:

- Maven build.
- Automated application tests.
- Application startup.
- Eureka Dashboard.

### 15.2 API Gateway

**Directory:** backend/api-gateway

**Main Class:** com.courseregistration.gateway.ApiGatewayApplication

**Application Name:** api-gateway

**Port:** 8090

**Implementation Commit:** de72ed2

Configured dependencies:

- Spring Cloud Gateway Server WebFlux.
- Eureka Discovery Client.
- Spring Cloud LoadBalancer.
- Spring Boot Actuator.

Verified locally:

- Maven build.
- Automated application tests.
- Application startup.
- Eureka registration.
- Gateway health endpoint.
- Initial unavailable-service routing behavior.

Auth protected-route forwarding is verified. Routing to remaining services and actual multi-instance load distribution remain pending.

### 15.3 Auth Service

**Directory:** backend/auth-service

**Main Class:** com.courseregistration.auth.AuthServiceApplication

**Application Name:** auth-service

**Port:** 8081

**Implementation Commit:** Pending publication and contributor review.

Implemented: REST controllers, request and response DTOs, mappers, service and repository layers, JPA entities, validation, exception handling, BCrypt, JWT, role-based authorization, admin bootstrap, Swagger, Actuator and Eureka client.

Verified: 33 production source files compiled, 16 unit tests and 12 integration tests passed, Docker image built, host PostgreSQL connectivity established, Eureka registered and health endpoint returned HTTP 200 UP. See the [service README](../../backend/auth-service/README.md).

## 16. Architecture Verification

### Local Infrastructure Startup

Start Eureka from the repository root in the first CMD window:

    cd backend\discovery-server
    mvn clean verify
    mvn spring-boot:run

Start API Gateway from the repository root in a second CMD window:

    cd backend\api-gateway
    mvn clean verify
    mvn spring-boot:run

Verify the Gateway health endpoint:

    curl -i http://localhost:8090/actuator/health

Expected result: HTTP 200 with health status UP.

Verify Eureka registration through:

http://localhost:8761

### Initial Routing Verification

    curl -i http://localhost:8090/api/auth/test
    curl -i http://localhost:8090/api/students
    curl -i http://localhost:8090/api/courses
    curl -i http://localhost:8090/api/enrollments
    curl -i http://localhost:8090/api/grades

These historical checks apply when destination business services are unavailable. HTTP 503 is expected in that condition. With Auth running, its protected endpoint without a token should return HTTP 401 instead.

This does not confirm successful forwarding or load balancing.

### Docker Compose Verification

From the repository root, with local applications stopped:

```cmd
docker compose config --quiet
docker compose build --no-cache
docker compose up -d --force-recreate --wait
docker compose ps
docker inspect --format "{{.State.Health.Status}}" discovery-server
docker inspect --format "{{.State.Health.Status}}" api-gateway
curl -i http://localhost:8761/actuator/health
curl -i http://localhost:8090/actuator/health
curl -i -H "Accept: application/json" http://localhost:8761/eureka/apps/API-GATEWAY
docker compose logs api-gateway | findstr /C:"registration status"
curl -i http://localhost:8090/api/courses
```

| Test (November 26, 2026) | Result |
|---|---|
| Compose configuration | Passed |
| Clean Docker build (both images) | Passed, 143.6 seconds |
| Compose startup with --wait | Passed |
| Discovery Server container health | Healthy |
| API Gateway container health | Healthy |
| Shared network and container startup | Passed |
| Eureka health | HTTP 200, UP |
| Gateway health | HTTP 200, UP |
| Eureka registry lookup | HTTP 200, API-GATEWAY UP |
| Gateway registration | HTTP 204 |
| Course route without destination service | HTTP 503, expected |

A clean build on another team member's machine remains to be verified. The historical infrastructure tests above did not establish business-service forwarding or actual load distribution.

### Auth Deployment Verification (December 4, 2026)

With host PostgreSQL running, Auth database provisioned, local port 8081 free and DB_USERNAME, DB_PASSWORD and JWT_SECRET set in the CMD session:

```cmd
docker compose -f compose.yaml -f compose.auth.yaml config --quiet
docker compose -f compose.yaml -f compose.auth.yaml up -d --no-build
docker compose -f compose.yaml -f compose.auth.yaml ps
curl.exe -i http://localhost:8081/actuator/health
curl.exe -i http://localhost:8761/eureka/apps/AUTH-SERVICE
curl.exe -i http://localhost:8090/api/students/me
```

The --no-build command assumes the tagged images already exist locally. Build first on a new machine.

| Check | Verified result |
|---|---|
| Auth image | course-registration/auth-service:0.0.1 built |
| PostgreSQL | auth_db connected from Docker |
| Eureka registration | HTTP 204 |
| Eureka lookup | HTTP 200, AUTH-SERVICE UP |
| Auth health | HTTP 200, UP |
| Gateway protected route | Initial 503, subsequent expected 401 |
| Container health | All three healthy |
| AuthServiceTest | 8 passed |
| StudentServiceTest | 8 passed |
| AuthIntegrationTest | 12 passed against auth_test_db |
| Selected automated test total | 28 passed, zero failures, errors or skips |
| Final Docker Postman run | Pending evidence |

Automated tests ran separately on the host. Docker packaging skipped test execution. Multi-instance load balancing, cross-service Feign calls and full-system tests remain pending.

## 17. Architecture Decisions Requiring Approval

| Decision | Responsible Members |
|---|---|
| Final user roles and permissions | Member 2 and Team |
| JWT validation and signing strategy | Members 1 and 2 |
| API contracts and endpoint definitions | Backend Members |
| Enrollment capacity consistency | Members 3 and 4 |
| Grade and enrollment relationships | Members 4 and 5 |
| Database isolation and migrations | Backend Members |
| Internal authentication strategy | Members 1 and 2 |
| Timeout and retry policies | Backend Members |
| CORS configuration | Members 1, 2, and 6 |
| Docker deployment topology | Member 1 |
| Final Architecture Diagram | Member 1 and Team |

These responsibilities are coordination proposals and must be reviewed by the team.

## 18. Next Infrastructure Milestone

Initial containerization was published in commit `925337c` on development. The subsequent health-check and clean-build milestone is recorded as commit `18dd7ee` in the progress tracker. Auth Docker integration and selected tests are verified; its commit and publication remain pending.

Remaining work:

1. Complete final Auth Docker Postman verification, documentation and secret review, then publish the Auth milestone on development.
2. Review and approve shared API, security, and version conventions.
3. Prepare and review the team-created Architecture Diagram.
4. Integrate business services and PostgreSQL as they become available.
5. Extend Compose health checks and readiness coordination to the remaining services; verify a clean build on another team member’s machine.
6. Verify successful Gateway routing, inter-service communication, security, and actual load balancing.
7. Verify the complete Docker Compose environment and system behavior.
8. Finalize architecture documentation and testing evidence.

Detailed task status is maintained in PROGRESS.md.

## 19. Related Documentation

| Document | Purpose |
|---|---|
| [README.md](../../README.md) | Project overview and startup instructions |
| [PROGRESS.md](../PROGRESS.md) | Team progress and individual contributions |
| [DEVELOPMENT_GUIDE.md](../DEVELOPMENT_GUIDE.md) | Development setup and workflow |
| [API_STANDARDS.md](../API_STANDARDS.md) | Shared API and security conventions |
| [SRS.md](../requirements/SRS.md) | Software Requirements Specification |
| docs/database/ | Database design and ERD |
| docs/api/ | Endpoint contracts and testing |
| docs/uml/ | UML diagrams |
| [AUTH_API.md](../api/AUTH_API.md) | Auth endpoint contracts |
| [AUTH_DATABASE.md](../database/AUTH_DATABASE.md) | Auth database schema |
| [OCL_CONSTRAINTS.md](../OCL_CONSTRAINTS.md) | Business-rule traceability and formal OCL review |

---

**Project:** University Course Registration System

**Architecture:** Microservices

**Architecture Owner:** Member 1

**Approval Status:** Draft — subject to team review.

This document must be updated when architectural decisions are approved or implementation changes occur.
