# System Architecture — University Course Registration System

**Version:** Draft 1.6

**Date:** December 7, 2026

**Status:** Infrastructure, Auth, Course, Enrollment and Grade
implemented and verified. Frontend integration,
final UML and team approval remain pending. AOP is implemented and verified.

## 1. Architecture Overview

The University Course Registration System follows
a Microservices Architecture.

The planned system consists of:

- React frontend.
- Spring Cloud API Gateway.
- Netflix Eureka Discovery Server.
- Four independent business microservices.
- PostgreSQL databases.

The architecture separates business responsibilities
into independent services to improve maintainability,
modularity and team collaboration.

The current verified deployment contains six containers:

- discovery-server
- api-gateway
- auth-service
- course-service
- enrollment-service

Grade Service is implemented. Frontend integration remains pending.

## 2. Logical Architecture

The frontend is intended to communicate with
the API Gateway through REST APIs.

The API Gateway routes requests to business microservices.

Eureka provides service registration and discovery.

Spring Cloud LoadBalancer resolves destination instances.

OpenFeign handles synchronous communication between
Enrollment, Auth and Course services.

Each business service owns its database.

### Architecture Diagram Requirements

The final architecture diagram must include:

- React Frontend.
- API Gateway.
- Eureka Discovery Server.
- Auth Service.
- Course Service.
- Enrollment Service.
- Grade Service.
- Independent PostgreSQL databases.
- Service ports.
- REST communication.
- Service registration and discovery.
- OpenFeign communication.
- Docker networking.

The final diagram must match the implementation
and distinguish completed components from planned ones.

## 3. Component Responsibilities

| Component | Responsibility |
|---|---|
| React Frontend | Student and administrator user interface |
| API Gateway | Client entry point, routing and load balancing |
| Eureka | Service registration and discovery |
| Auth Service | Authentication, authorization and student management |
| Course Service | Course catalog, capacity and seat reservations |
| Enrollment Service | Enrollment, withdrawal and enrollment management |
| Grade Service | Academic grade management |
| PostgreSQL | Persistent relational data storage |

## 4. Backend Repository Layout

```text
backend/
|-- discovery-server/
|-- api-gateway/
|-- auth-service/
|-- course-service/
|-- enrollment-service/
`-- grade-service/
```

Each backend service is intended to be an independent
Spring Boot Maven application.

Implemented services contain their required source files,
configuration and Docker deployment files.

Additional project directories:

- frontend/
- docker/
- docs/
- .github/workflows/

## 5. Service Names and Ports

| Component | Application Name | Port | Status |
|---|---|---:|---|
| Eureka | discovery-server | 8761 | Verified |
| API Gateway | api-gateway | 8090 | Verified |
| Auth Service | auth-service | 8081 | Verified |
| Course Service | course-service | 8082 | Verified |
| Enrollment Service | enrollment-service | 8083 | Verified |
| Grade Service | grade-service | 8084 | Verified |
| PostgreSQL | Host database server | 5432 | Verified |
| React Frontend | frontend | 5173 | Planned |

## 6. Communication Design

### 6.1 Client-to-Service Communication

The API Gateway is the primary client entry point.

Base URL:

http://localhost:8090

Direct service ports are available for local diagnostics
and Swagger documentation.

External application clients should use the Gateway.

### 6.2 Gateway Routing

| Route ID | Path | Destination |
|---|---|---|
| auth-route | /api/auth/** | lb://auth-service |
| students-route | /api/students/** | lb://auth-service |
| course-route | /api/courses/** | lb://course-service |
| enrollment-route | /api/enrollments/** | lb://enrollment-service |
| grade-route | /api/grades/** | lb://grade-service |

The lb:// scheme enables service-name-based routing
through Spring Cloud LoadBalancer.

Incoming API paths are preserved.

Auth, Course and Enrollment routing has been exercised
through previous end-to-end testing.

Grade routing is implemented and verified through the Gateway.

Internal course reservation endpoints are not exposed
through the public Gateway routes.

### 6.3 Service Discovery

Netflix Eureka provides service registration and discovery.

Discovery Server configuration:

- Application name: discovery-server.
- Port: 8761.
- Self-registration: disabled.
- Registry fetching: disabled.

Dashboard:

http://localhost:8761

Registry:

http://localhost:8761/eureka/

The API Gateway and implemented business services use
Eureka service names for service resolution.

### 6.4 Inter-Service Communication

REST over HTTP and OpenFeign are used for synchronous
service-to-service communication.

| Calling Service | Destination | Purpose | Status |
|---|---|---|---|
| Enrollment | Auth | Resolve and validate student identity | Implemented |
| Enrollment | Course | Reserve course seat | Implemented |
| Enrollment | Course | Release course seat | Implemented |
| Grade | Enrollment | Verify confirmed enrollment | Implemented |

Enrollment AuthClient endpoints:

- GET /api/students/me
- GET /api/students/{studentId}

Enrollment CourseClient endpoints:

- POST /internal/courses/{courseId}/reserve/{reservationId}
- POST /internal/courses/{courseId}/release/{reservationId}

Auth requests forward the original JWT.

Course reservation requests use the X-Internal-Api-Key
header.

OpenFeign resolves service names through Eureka and
Spring Cloud LoadBalancer.

The current Enrollment configuration uses a connection
timeout of 5000 milliseconds and a read timeout of
10000 milliseconds.

Inter-service communication must avoid direct access
to another service's database.

### 6.5 Load Balancing

Spring Cloud LoadBalancer is included in the Gateway
and supports resolving service instances by name.

Actual distribution across multiple instances of the
same business service has not yet been verified.

Future verification:

1. Start multiple instances of one business service.
2. Configure distinct instance ports.
3. Register instances using the same service name.
4. Send repeated Gateway requests.
5. Verify distribution across registered instances.

## 7. Data Ownership

The implemented services follow a database-per-service
architecture.

| Service | Database | Owned Tables |
|---|---|---|
| Auth | auth_db | users, student_profiles |
| Course | course_db | courses, course_seat_reservations |
| Enrollment | enrollment_db | enrollments |
| Grade | grade_db | grades |

Isolated test databases:

- auth_test_db
- course_test_db
- enrollment_test_db

### Auth Data Model

The users table stores user identity, password hashes,
roles and creation timestamps.

The student_profiles table stores student numbers,
names, departments and academic levels.

Each student profile references a user through
a unique physical foreign key.

An administrator account does not require a student profile.

### Course Data Model

The courses table stores course information,
capacity and occupied seats.

The course_seat_reservations table stores reservation
identifiers, course references, states and timestamps.

Each reservation references one course through a
physical foreign key.

### Enrollment Data Model

The enrollments table stores:

- Enrollment identifier.
- Student profile identifier.
- Course identifier.
- Reservation identifier.
- Processing status.
- Enrollment timestamp.
- Creation timestamp.
- JPA version field.

Student, course and reservation identifiers are logical
cross-service references.

Cross-database physical foreign keys are not used.

### Database Architecture Rules

- Each service owns its database.
- Other services must communicate through APIs.
- Primary keys and unique constraints protect local records.
- Cross-service references use stable identifiers.
- Database credentials remain outside source control.
- Test databases must remain separate from development data.
- Production migrations remain pending review.

## 8. Critical Business Flows

### 8.1 Student Registration and Authentication

1. Client submits registration information through Gateway.
2. Auth Service validates the request.
3. Email and student-number uniqueness are checked.
4. Password is hashed using BCrypt.
5. STUDENT user and student profile are created in one transaction.
6. Registration returns HTTP 201 with authentication response.
7. Login verifies credentials and returns HTTP 200.
8. Protected operations validate JWT and role permissions.

Students may update their own full name.

Students cannot change their department or academic level.

Administrators manage student profile information.

### 8.2 Course Enrollment

1. Client sends an authenticated enrollment request.
2. Gateway forwards the request to Enrollment Service.
3. Enrollment Service validates the course identifier.
4. Student identity is verified through Auth Service.
5. A PENDING enrollment is created or retrieved.
6. A unique reservation identifier is retained.
7. Enrollment Service locks the local enrollment record.
8. Course Service receives an internal reservation request.
9. Course Service locks the course record.
10. Capacity and reservation state are validated.
11. The seat is reserved and the reservation is persisted.
12. Enrollment Service confirms the local enrollment.
13. HTTP 200 returns the enrollment response.

Repeated confirmed enrollment requests do not reserve
additional seats.

### 8.3 Course Withdrawal

1. Client submits an authenticated withdrawal request.
2. Enrollment Service validates ownership and identity.
3. The enrollment record is retrieved.
4. Status changes to WITHDRAWING.
5. Course Service receives the seat release request.
6. Course Service releases the seat if not already released.
7. Reservation history is preserved with RELEASED status.
8. Enrollment Service removes the local enrollment record.
9. HTTP 204 No Content is returned.

Incomplete withdrawal operations may be retried manually.

### 8.4 Grade Assignment

Planned workflow:

1. Authorized user submits a grade through Gateway.
2. Grade Service verifies permissions.
3. Grade Service verifies a confirmed enrollment.
4. The grade is validated against the approved grading scale.
5. Grade Service stores the valid result.
6. Grade Service returns an appropriate response.

The final grading rules and API contracts must match
the approved SRS.

Grade Service is included in the verified deployment.

## 9. Transaction and Consistency Strategy

### 9.1 Course Transactions

Course reservation and release operations are performed
inside local database transactions.

Pessimistic write locking serializes concurrent seat
modifications for the same course.

Persistent reservation records support idempotent
reservation and release operations.

### 9.2 Enrollment Transactions

Enrollment uses:

- Spring @Transactional.
- TransactionTemplate.
- Pessimistic write locking.
- JPA @Version.
- Unique database constraints.

The initial PENDING state is persisted before calling
the Course Service.

The enrollment is confirmed only after successful
seat reservation.

Withdrawal state is persisted before releasing the seat.

The local enrollment is deleted only after successful
seat release.

### 9.3 Failure Recovery

Communication failures may occur between service calls
and local transaction completion.

The current design preserves the reservation identifier
and processing state to support manual retry.

Supported states:

- PENDING.
- ENROLLED.
- WITHDRAWING.

The current implementation does not provide:

- A distributed ACID transaction.
- Automatic recovery.
- Scheduled reconciliation.
- Pending enrollment cancellation.

Cross-service consistency may temporarily be incomplete.

Local database locks are held during selected synchronous
remote operations. This can increase transaction duration
when a downstream service responds slowly.

These limitations must be considered in future
production-oriented improvements.

## 10. Security Architecture

### 10.1 Authentication

Auth Service provides:

- Student registration.
- Credential validation.
- BCrypt password hashing.
- JWT generation.
- User identity and role management.

Current JWT configuration:

- Algorithm: HS256.
- Issuer: auth-service.
- Token lifetime: 3600 seconds.
- Subject: User identifier.
- Claims: email and role.
- Signing secret: Base64-encoded secret of at least 32 bytes.

### 10.2 Authorization

Supported roles:

- STUDENT.
- ADMIN.

Auth, Course and Enrollment validate JWTs and enforce
their applicable role restrictions.

Enrollment additionally verifies student ownership.

The Gateway is not the sole JWT validation boundary.

### 10.3 Internal Authentication

Course reservation endpoints require:

X-Internal-Api-Key

The key is supplied through environment configuration.

Valid internal requests are assigned the
ROLE_INTERNAL_SERVICE authority.

Public users must not receive the internal API key.

Internal endpoints are excluded from public Gateway routes.

### 10.4 Security Requirements

- Never store plaintext passwords.
- Never expose password hashes through APIs.
- Never commit credentials or JWT signing secrets.
- Never commit internal API keys.
- Validate authentication tokens.
- Restrict access to private academic records.
- Avoid logging sensitive information.
- Configure an appropriate CORS policy.
- Review production key management and transport security.

CORS, JWT audience policy, key rotation strategy and
production security hardening remain subject to review.

## 11. Backend Layered Architecture

Business microservices follow:

Controller -> Service -> Repository -> Database

### Controller Layer

- Receives HTTP requests.
- Validates request DTOs.
- Delegates business operations.
- Returns HTTP responses.

### Service Layer

- Implements business logic.
- Enforces business rules.
- Coordinates transactions.
- Coordinates external service communication.

### Repository Layer

- Uses Spring Data JPA.
- Provides database access.
- Performs persistence operations.

### DTO and Mapper Layers

- Define request and response contracts.
- Support validation.
- Avoid direct exposure of persistence entities.
- Convert entities to response DTOs.

### Client Layer

- Defines OpenFeign clients.
- Encapsulates inter-service HTTP communication.

### Exception Handling

Application-level exceptions are handled through
@RestControllerAdvice.

Security-layer responses may use separate handlers.

Final error-response consistency across all services
remains subject to review.

## 12. Cross-Cutting Concerns

The project requires at least two Spring AOP aspects.

Planned aspects:

### Logging Aspect

Records selected application events and method execution
information using an appropriate advice such as @Before.

### Execution Time Aspect

Measures execution duration using @Around.

AOP implementation, pointcuts and execution evidence
remain pending.

Additional concerns:

- Input validation.
- Exception handling.
- Authentication and authorization.
- Swagger documentation.
- Health monitoring.
- Automated testing.

## 13. OCL and Business Rule Enforcement

The project requires at least five OCL constraints.

Implemented business rules cover:

- Unique user email.
- Unique student number.
- Positive academic level.
- Unique course code.
- Positive course capacity.
- Valid occupied seats.
- Reservation idempotency.
- Duplicate enrollment prevention.
- Enrollment ownership.
- Successful enrollment confirmation.
- Successful withdrawal.

Business-rule enforcement uses:

- Request validation.
- Service logic.
- Database constraints.
- Security.
- Transaction and concurrency controls.

Formal OCL expressions must be aligned with the
final UML Class Diagram.

See [OCL_CONSTRAINTS.md](../OCL_CONSTRAINTS.md).

## 14. Deployment Architecture

### 14.1 Current Deployment

Root Compose configuration files:

- compose.yaml
- compose.auth.yaml
- compose.course.yaml
- compose.enrollment.yaml

| Service | Docker Image | Published Port |
|---|---|---|
| discovery-server | course-registration/discovery-server:0.0.3 | 8761 |
| api-gateway | course-registration/api-gateway:0.0.3 | 8090 |
| auth-service | course-registration/auth-service:0.0.1 | 127.0.0.1:8081 |
| course-service | course-registration/course-service:0.0.1 | 127.0.0.1:8082 |
| enrollment-service | course-registration/enrollment-service:0.0.1 | 127.0.0.1:8083 |

PostgreSQL 18.7 runs outside Docker on the Windows host.

Business services connect to PostgreSQL through:

host.docker.internal:5432

The current configuration is a development topology,
not a production-hardened deployment.

### 14.2 Build Architecture

The implemented services use multi-stage Docker builds.

- Java 25 JDK builder.
- Maven Wrapper packaging.
- Java 25 JRE runtime.
- Packaged application JAR.
- curl-based health checks.
- .dockerignore excludes unnecessary build files.

Docker packaging skips Maven test execution.

Automated tests must be run separately.

Pinned Java base images:

- eclipse-temurin:25-jdk@sha256:ce2ef9d2d67a68de5e196d4de9d743327c44a10b57fe02ec39f572c652cacfd3
- eclipse-temurin:25-jre@sha256:4ed132f6832e9804b123e89a849a7b4502756ae64a4ee08ebab939d9d5d0a9fa

The curl package version is not pinned.

Pinned base images do not guarantee fully reproducible
package versions in later builds.

### 14.3 Docker Networking

Compose project:

course-registration-system

Shared bridge network:

course-registration-network

Generated network name:

course-registration-system_course-registration-network

Internal Eureka URL:

http://discovery-server:8761/eureka/

Container IP addresses must not be hardcoded.

### 14.4 Health Checks and Dependencies

| Service | Health Endpoint |
|---|---|
| Discovery | http://localhost:8761/actuator/health |
| Gateway | http://localhost:8090/actuator/health |
| Auth | http://localhost:8081/actuator/health |
| Course | http://localhost:8082/actuator/health |
| Enrollment | http://localhost:8083/actuator/health |

Common health-check configuration:

| Property | Value |
|---|---|
| Interval | 10 seconds |
| Timeout | 5 seconds |
| Retries | 5 |
| Start period | 40 seconds |

Compose coordinates startup using service_healthy
dependencies where configured.

Enrollment depends on healthy Discovery, Auth and Course
services.

Startup dependencies do not continuously enforce
downstream availability.

An unhealthy status alone does not automatically restart
a container.

### 14.5 Environment Configuration

The root .env file contains local runtime configuration.

The .env.example file provides a template.

Important variables:

- DB_USERNAME
- DB_PASSWORD
- COURSE_DB_USERNAME
- COURSE_DB_PASSWORD
- ENROLLMENT_DB_USERNAME
- ENROLLMENT_DB_PASSWORD
- JWT_SECRET
- INTERNAL_API_KEY

Actual values must not be committed.

The same JWT secret must be configured for Auth,
Course and Enrollment services.

The same internal API key must be configured for
Course and Enrollment services.

## 15. Technology Baseline

| Technology | Recorded Version or Choice |
|---|---|
| Java JDK | 25.0.1 |
| Spring Boot | 4.1.3 |
| Spring Cloud | 2025.1.5 |
| Maven | 3.10.1 |
| Infrastructure Maven Wrapper | 3.3.4 |
| PostgreSQL | 18.7 |
| Node.js | 22.16.0 |
| npm | 10.9.2 |
| Docker Engine | 29.8.0 |
| Docker Compose | 5.5.1 |
| Frontend | React + Vite |
| Discovery | Netflix Eureka |
| Gateway | Spring Cloud Gateway WebFlux |
| Load Balancing | Spring Cloud LoadBalancer |
| Service Communication | OpenFeign |
| ORM | Spring Data JPA and Hibernate |
| Security | Spring Security, JWT, BCrypt |
| AOP | Spring AOP |
| API Documentation | springdoc OpenAPI |

Docker Engine 29.9.3 and Compose 5.7.0 were also tested
locally before the current milestone.

The recorded team baseline remains subject to team approval.

## 16. Implemented Services

### Discovery Server

Directory: backend/discovery-server

Main class:

com.courseregistration.discovery.DiscoveryServerApplication

Implementation commit: 4b8cd1f

Verified:

- Local application startup.
- Eureka Dashboard.
- Docker build.
- Docker health checks.

### API Gateway

Directory: backend/api-gateway

Main class:

com.courseregistration.gateway.ApiGatewayApplication

Implementation commit: de72ed2

Verified:

- Local application startup.
- Eureka registration.
- Gateway health endpoint.
- Business-service routing exercised by E2E tests.

### Auth Service

Directory: backend/auth-service

Main class:

com.courseregistration.auth.AuthServiceApplication

Implementation commit: b24fbd2

Verified:

- Authentication and student management.
- JWT and BCrypt.
- PostgreSQL connectivity.
- Swagger.
- 28 selected automated tests.
- Docker deployment.

### Course Service

Directory: backend/course-service

Main class:

com.courseregistration.course.CourseServiceApplication

Baseline implementation commit: 5f91fb7

Verified:

- Course CRUD operations.
- Search and filtering.
- Capacity validation.
- Internal reservation APIs.
- Reservation idempotency.
- Concurrent capacity protection.
- Reservation history protection.
- 64 selected automated tests.
- Docker deployment.

Latest reservation changes are pending publication.

### Enrollment Service

Directory: backend/enrollment-service

Main class:

com.example.demo.DemoApplication

Baseline implementation commit: f2be209

Verified:

- Student enrollment and withdrawal.
- Student identity validation.
- Auth and Course OpenFeign communication.
- Enrollment ownership.
- JWT authorization.
- Persistent retry states.
- 44 selected automated tests.
- Docker deployment.
- Seven documented Swagger operations.

Latest integration changes are pending publication.

## 17. Deployment Verification

### Start the Implemented Services

Run from the project root after provisioning PostgreSQL
and configuring the root .env file.

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml config --quiet
```

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml up -d --build --wait
```

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml ps
```

### Health Verification

```cmd
curl http://localhost:8761/actuator/health
curl http://localhost:8090/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

Expected health status: UP.

### Gateway Security Verification

```cmd
curl -i http://localhost:8090/api/students/me
curl -i http://localhost:8090/api/courses
curl -i http://localhost:8090/api/enrollments
```

Without a valid JWT, protected endpoints should reject
the requests.

### Historical Infrastructure Milestones

November 26, 2026:

- Clean infrastructure Docker build: 143.6 seconds.
- Eureka and Gateway reported healthy.
- Eureka registry lookup succeeded.
- Gateway registration returned HTTP 204.
- Course routing returned HTTP 503 when its destination
  was not running.

December 4, 2026:

- Auth Service Docker deployment verified.
- Host PostgreSQL connectivity verified.
- Eureka registration returned HTTP 204.
- Auth registry lookup returned HTTP 200.
- Gateway protected route returned HTTP 401.
- Initial HTTP 503 resolved on retry.
- Registry propagation delay was suspected but not proven.

December 7, 2026:

- Course regression suite: 64 passed.
- Course Docker rebuild: 89.0 seconds.
- Course container startup and health check: 57.1 seconds.
- Five containers reported healthy.
- Enrollment regression suite: 44 passed.
- Enrollment Docker rebuild: 97.5 seconds.
- Enrollment startup and health check: 67.6 seconds.
- Enrollment health endpoint returned UP.
- Enrollment Swagger and OpenAPI returned HTTP 200.
- Seven Enrollment API operations were listed successfully.

### Automated Test Summary

| Service | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Auth | 28 | 0 | 0 | 0 |
| Course | 64 | 0 | 0 | 0 |
| Enrollment | 44 | 0 | 0 | 0 |
| Grade | 52 | 0 | 0 | 0 |
| Total | 188 | 0 | 0 | 0 |

These are selected test-suite results, not a count of
every possible Maven test in the repository.

### End-to-End Testing

Previous verified Enrollment Postman results:

- Requests: 27.
- Successful assertions: 65.
- Failed assertions: 0.
- Execution errors: 0.

The collection exercises communication through Gateway,
Auth, Course and Enrollment services.

The final rerun was reported completed, but its detailed
results have not been independently reviewed.

## 18. Architecture Decisions Requiring Approval

| Decision | Responsible Members |
|---|---|
| Final user roles and permissions | Member 2 and Team |
| JWT and key-management strategy | Members 1 and 2 |
| API contracts | Backend Members |
| Enrollment consistency and recovery | Members 3 and 4 |
| Grade relationships | Members 4 and 5 |
| Database migrations | Backend Members |
| Internal authentication | Members 1 and 2 |
| Timeout and retry policies | Backend Members |
| CORS | Members 1, 2 and 6 |
| Deployment topology | Member 1 |
| Final Architecture Diagram | Member 1 and Team |

These assignments describe coordination responsibilities,
not verified individual authorship.

## 19. Remaining Work

- Grade Service completed and verified.
- Two AOP aspects implemented and verified.
- Complete frontend integration.
- Verify multi-instance load distribution.
- Review production security configuration.
- Complete final ERD and UML diagrams.
- Align formal OCL expressions with the UML model.
- Verify the environment on another team member's machine.
- Complete final system testing.
- Review and publish current implementation changes.
- Prepare the final project report.

## 20. Related Documentation

- [Project README](../../README.md)
- [Progress Tracker](../PROGRESS.md)
- [Development Guide](../DEVELOPMENT_GUIDE.md)
- [API Standards](../API_STANDARDS.md)
- [SRS](../requirements/SRS.md)
- [Auth API](../api/AUTH_API.md)
- [Course API](../api/COURSE_API.md)
- [Enrollment API](../api/ENROLLMENT_API.md)
- [Auth Database](../database/AUTH_DATABASE.md)
- [Course Database](../database/COURSE_DATABASE.md)
- [Enrollment Database](../database/ENROLLMENT_DATABASE.md)
- [OCL Constraints](../OCL_CONSTRAINTS.md)

---

**Project:** University Course Registration System

**Architecture:** Microservices

**Architecture Owner:** Member 1

**Approval Status:** Draft — subject to team review.

## Grade Service Integration Milestone

Verified on December 7, 2026.

### Service Configuration

| Property | Value |
|---|---|
| Service Name | grade-service |
| Port | 8084 |
| Database | grade_db |
| Test Database | grade_test_db |
| Database User | grade_user |
| Docker Image | course-registration/grade-service:0.0.1 |

### Inter-Service Communication

| Source | Destination | Purpose |
|---|---|---|
| Grade | Enrollment | Verify confirmed enrollment |
| Grade | Auth | Resolve student identity |

Communication uses OpenFeign and Eureka.
The original JWT is forwarded to downstream services.

### Data Ownership

Grade Service owns the grades table.
Enrollment, student and course identifiers are logical references.
No cross-database physical foreign keys are used.

### Transaction Management

- TransactionTemplate manages grade creation.
- Transactional methods manage updates and deletion.
- JPA Version protects concurrent modifications.
- A unique enrollment identifier prevents duplicate grades.

### Security

- JWT authentication using HS256.
- ADMIN grade management.
- STUDENT grade ownership validation.

### AOP

- LoggingAspect uses Before advice.
- ExecutionTimeAspect uses Around advice.
- Class-based Spring proxies intercept public service methods.

### Deployment

- Compose overlay: compose.grade.yaml.
- PostgreSQL runs on the Windows host.
- Grade Service uses the shared Docker network.
- Discovery, Auth and Enrollment are startup dependencies.

### Verification

- Grade automated tests: 52 passed.
- Total backend automated tests: 188 passed.
- Docker build: 112.4 seconds.
- Container startup: 21.7 seconds.
- Six containers reported healthy.
- Eureka registration: UP.
- Health endpoint: UP.
- Unauthorized Gateway request: HTTP 401.
- Swagger and OpenAPI: HTTP 200.
- Grade API operations: 8.
- Both AOP aspects verified.

### Consistency Limitations

Grade creation validates a confirmed enrollment before saving.
Existing grades may remain after enrollment withdrawal.
Distributed atomicity is not implemented.

See [AOP Documentation](../AOP.md).
