> **Integrated UniFlow local setup:** see [START_HERE.md](START_HERE.md) for the full Docker stack, fresh PostgreSQL databases, generated credentials, frontend integration and acceptance checklist. The original team README follows.

# University Course Registration System

A microservices-based university course registration
platform built using Spring Boot, Spring Cloud,
PostgreSQL and React.

**Course:** Software Engineering II

**Architecture:** Microservices Architecture

**Project Status:** Active Development

**Active Branch:** development

**Last Updated:** December 7, 2026

## 1. Project Overview

The University Course Registration System is designed
to manage university courses, student enrollment,
authentication and academic grades.

The project demonstrates:

- Software engineering principles.
- Microservices Architecture.
- Distributed service communication.
- Secure authentication and authorization.
- Business-rule enforcement.
- Relational database management.
- Automated testing.
- Containerized deployment.
- Collaborative development.

## 2. Current Milestone

The following services are implemented and verified:

| Service | Status |
|---|---|
| Discovery Server | Implemented |
| API Gateway | Implemented |
| Auth Service | Implemented |
| Course Service | Implemented |
| Enrollment Service | Implemented |
| Grade Service | Implemented and verified |
| Frontend Integration | Pending |
| AOP | Implemented and verified |
| Final UML and ERD | Pending |

Current verified testing results:

- Auth Service: 28 automated tests passed.
- Course Service: 64 automated tests passed.
- Enrollment Service: 44 automated tests passed.
- Grade Service: 52 automated tests passed.
- Total selected automated tests: 188 passed.
- Previous Enrollment E2E: 27 requests and 65 assertions passed.
- Six Docker containers reported healthy.

See [Project Progress](docs/PROGRESS.md).

## 3. Project Objectives

- Build a modular university registration platform.
- Implement independent business microservices.
- Provide secure authentication and role-based authorization.
- Manage courses and academic information.
- Support student enrollment and withdrawal.
- Prevent duplicate enrollment and course overbooking.
- Implement service discovery and API routing.
- Support client-side load balancing.
- Apply Aspect-Oriented Programming.
- Document Object Constraint Language constraints.
- Document and test REST APIs.
- Containerize backend services.
- Support collaborative development using Git and GitHub.

## 4. Main Features

### Authentication and Authorization

Implemented:

- Student registration.
- User login.
- JWT authentication.
- BCrypt password hashing.
- ADMIN and STUDENT roles.
- Student profile management.
- Protected API endpoints.

### Course Management

Implemented:

- Create courses.
- Update course information.
- Delete unused courses.
- View courses.
- Search and filter courses.
- Manage capacity.
- Check available seats.
- Prevent capacity violations.
- Preserve reservation history.

### Enrollment Management

Implemented:

- Student course enrollment.
- Student course withdrawal.
- Student identity validation.
- Duplicate enrollment prevention.
- Course capacity validation.
- Enrollment ownership validation.
- Administrator enrollment management.
- Student enrollment retrieval.
- Course enrollment retrieval.
- Idempotent seat reservation.
- Idempotent seat release.
- Manual retry of incomplete operations.

Additional enrollment eligibility rules, if required,
remain subject to the approved SRS.

### Grade Management

Planned:

- Assign grades.
- Update grades.
- Retrieve student grades.
- Validate grade ranges.
- Verify confirmed enrollment before assigning grades.
- Calculate GPA, subject to approved requirements.

### Frontend

Planned integration:

- Login and registration pages.
- Student Dashboard.
- Administrator Dashboard.
- Student profile pages.
- Course listing and management.
- Enrollment management.
- Grade management.
- Role-based navigation.
- Responsive user interface.

## 5. System Architecture

The planned application consists of four business
microservices, an API Gateway, a Discovery Server,
a React frontend and PostgreSQL data storage.

| Component | Responsibility |
|---|---|
| React Frontend | User interface |
| API Gateway | Client entry point and routing |
| Eureka Discovery Server | Service registration and discovery |
| Auth Service | Authentication and student management |
| Course Service | Course catalog and seat capacity |
| Enrollment Service | Course enrollment and withdrawal |
| Grade Service | Grade management |
| PostgreSQL | Relational data persistence |

### Communication

- Clients communicate with the API Gateway.
- Gateway routes requests to business microservices.
- Eureka provides service registration and discovery.
- Spring Cloud LoadBalancer resolves service instances.
- OpenFeign supports synchronous service communication.
- Each business service owns its database.

### Implemented Service Communication

| Source | Destination | Purpose |
|---|---|---|
| Enrollment | Auth | Student identity validation |
| Enrollment | Course | Reserve course seats |
| Enrollment | Course | Release course seats |

Grade-to-Enrollment communication is implemented and verified.

See [Architecture Documentation](docs/architecture/ARCHITECTURE.md).

## 6. Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 25 LTS | Backend programming language |
| Spring Boot | Application framework |
| Spring Cloud Gateway WebFlux | API Gateway |
| Netflix Eureka | Service discovery |
| OpenFeign | Inter-service communication |
| Spring Cloud LoadBalancer | Client-side load balancing |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL | Relational database |
| Jakarta Bean Validation | Request validation |
| Spring AOP | Logging and execution-time measurement |
| Maven | Build and dependency management |
| JUnit | Automated testing |
| Mockito | Dependency mocking |
| springdoc OpenAPI | API documentation |
| Flyway | Proposed database migrations |

### Frontend

| Technology | Purpose |
|---|---|
| React | User interface development |
| Vite | Frontend build tooling |
| JavaScript | Frontend programming |
| HTML | Page structure |
| CSS | Responsive styling |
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
| Infrastructure Maven Wrapper | 3.3.4 |
| Spring Boot | 4.1.3 |
| Spring Cloud | 2025.1.5 |
| PostgreSQL | 18.7 |
| Node.js | 22.16.0 |
| npm | 10.9.2 |
| Docker Engine | 29.8.0 |
| Docker Compose | 5.5.1 |
| Git | 2.49.0 |

The recorded team baseline remains subject to approval.

Docker Engine 29.9.3 and Compose 5.7.0 were also tested
locally during infrastructure development.

## 7. Repository Structure

```text
course-registration-system/
|-- backend/
|   |-- discovery-server/
|   |-- api-gateway/
|   |-- auth-service/
|   |   `-- README.md
|   |-- course-service/
|   |   `-- README.md
|   |-- enrollment-service/
|   |   `-- README.md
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
|   |   |-- AUTH_DATABASE.md
|   |   |-- COURSE_DATABASE.md
|   |   `-- ENROLLMENT_DATABASE.md
|   |-- api/
|   |   |-- AUTH_API.md
|   |   |-- COURSE_API.md
|   |   |-- ENROLLMENT_API.md
|   |   `-- postman/
|   |-- API_STANDARDS.md
|   |-- DEVELOPMENT_GUIDE.md
|   |-- OCL_CONSTRAINTS.md
|   `-- PROGRESS.md
|-- .github/
|   `-- workflows/
|-- compose.yaml
|-- compose.auth.yaml
|-- compose.course.yaml
|-- compose.enrollment.yaml
|-- check-database-credentials.ps1
|-- check-jwt-config.ps1
|-- run-course-tests.ps1
|-- run-enrollment-tests.ps1
|-- .env.example
|-- .editorconfig
|-- .gitignore
`-- README.md
```

Some directories contain placeholders for
remaining implementations and diagrams.

## 8. Service Names and Ports

| Component | Application Name | Port |
|---|---|---:|
| Eureka | discovery-server | 8761 |
| API Gateway | api-gateway | 8090 |
| Auth Service | auth-service | 8081 |
| Course Service | course-service | 8082 |
| Enrollment Service | enrollment-service | 8083 |
| Grade Service | grade-service | 8084 |
| PostgreSQL | Host database | 5432 |
| React Frontend | frontend | 5173 |

The Grade Service port is verified. The frontend port remains planned.

The remaining listed ports have been used in the
verified development environment.

## 9. API Gateway and Routing

Gateway Base URL:

http://localhost:8090

| API Path | Destination |
|---|---|
| /api/auth/** | lb://auth-service |
| /api/students/** | lb://auth-service |
| /api/courses/** | lb://course-service |
| /api/enrollments/** | lb://enrollment-service |
| /api/grades/** | lb://grade-service |

The Gateway uses Eureka service discovery.

Internal reservation endpoints are not exposed through
public Gateway routes.

### Auth API

| Method | Endpoint | Role | Success |
|---|---|---|---:|
| POST | /api/auth/register | Public | 201 |
| POST | /api/auth/login | Public | 200 |
| GET | /api/students/me | STUDENT | 200 |
| PUT | /api/students/me | STUDENT | 200 |
| GET | /api/students | ADMIN | 200 |
| GET | /api/students/{studentId} | ADMIN | 200 |
| PUT | /api/students/{studentId} | ADMIN | 200 |

### Course API

| Method | Endpoint | Role | Success |
|---|---|---|---:|
| POST | /api/courses | ADMIN | 201 |
| GET | /api/courses | BOTH | 200 |
| GET | /api/courses/{courseId} | BOTH | 200 |
| PUT | /api/courses/{courseId} | ADMIN | 200 |
| DELETE | /api/courses/{courseId} | ADMIN | 204 |
| GET | /api/courses/{courseId}/availability | BOTH | 200 |

### Enrollment API

| Method | Endpoint | Role | Success |
|---|---|---|---:|
| POST | /api/enrollments | BOTH | 200 |
| DELETE | /api/enrollments/withdraw | BOTH | 204 |
| GET | /api/enrollments/me | STUDENT | 200 |
| GET | /api/enrollments | ADMIN | 200 |
| GET | /api/enrollments/{enrollmentId} | Owner, ADMIN | 200 |
| GET | /api/enrollments/student/{studentId} | ADMIN | 200 |
| GET | /api/enrollments/course/{courseId} | ADMIN | 200 |

BOTH means ADMIN and STUDENT, subject to ownership
and other business rules.

## 10. User Roles

### STUDENT

- Register and log in.
- Retrieve personal profile.
- Update personal full name.
- View courses.
- Enroll in available courses.
- Withdraw from enrolled courses.
- Retrieve personal enrollments.
- Retrieve grades when Grade Service is implemented.

Students cannot modify their department or academic level.

Students cannot manage another student's enrollments.

### ADMIN

- Manage student profiles.
- Update academic information.
- Create and update courses.
- Delete courses according to deletion rules.
- Manage course capacity.
- Manage student enrollments.
- Retrieve enrollment records.
- Assign and update grades when implemented.

Public registration creates STUDENT accounts only.

## 11. Business Rules

Implemented rules include:

1. User email must be unique.
2. Student number must be unique.
3. Academic level must be positive.
4. Registration passwords must satisfy validation rules.
5. Course code must be unique.
6. Course capacity and credit hours must be positive.
7. Occupied seats must remain within capacity.
8. Capacity cannot be reduced below occupied seats.
9. Duplicate student-course enrollment is prohibited.
10. Students can manage only their own enrollments.
11. Successful enrollment requires successful seat reservation.
12. Successful withdrawal requires successful seat release.
13. Repeated reservation requests must not consume extra seats.
14. Repeated release requests must not release extra seats.
15. Courses with occupied seats cannot be deleted.
16. Courses with reservation history cannot be deleted.

Grade score validation and confirmed enrollment verification are implemented.

### OCL

The project requires invariants, preconditions and
postconditions.

Business-rule definitions and implementation traceability
are documented in:

[OCL Constraints](docs/OCL_CONSTRAINTS.md)

Formal expressions must be reviewed against the final UML.

## 12. Security Architecture

The implemented services use:

- Spring Security.
- Stateless JWT authentication.
- BCrypt password hashing.
- Role-based authorization.
- Resource ownership validation.
- Request DTO validation.
- Application-level exception handling.
- Environment-based configuration.
- Internal service authentication.

Auth uses BCrypt strength 12 and HS256 JWTs.

JWT configuration:

- Issuer: auth-service.
- Lifetime: 3600 seconds.
- Subject: User identifier.
- Claims: email and role.
- Secret: Base64-encoded key of at least 32 bytes.

Auth, Course and Enrollment use the same signing secret.

Course reservation endpoints require an internal API key.

The internal API key is shared only between the services
that require it.

Actual passwords, signing secrets, API keys and tokens
must never be committed to Git.

See [API Standards](docs/API_STANDARDS.md).

## 13. Database Architecture

Each implemented business microservice owns an
independent PostgreSQL database.

| Service | Development Database | Test Database | Database User |
|---|---|---|---|
| Auth | auth_db | auth_test_db | auth_user |
| Course | course_db | course_test_db | course_user |
| Enrollment | enrollment_db | enrollment_test_db | enrollment_user |
| Grade | grade_db | grade_test_db | grade_user |

### Owned Tables

| Service | Tables |
|---|---|
| Auth | users, student_profiles |
| Course | courses, course_seat_reservations |
| Enrollment | enrollments |

### Database Guidelines

- Use primary keys and appropriate unique constraints.
- Prevent invalid records.
- Use transactions where required.
- Avoid direct access to another service's database.
- Use logical references between independent services.
- Store database credentials outside source control.
- Keep test and development databases separate.

PostgreSQL currently runs on the Windows host.

Dockerized services connect using host.docker.internal.

Development uses Hibernate schema update.

Isolated integration test databases use create-drop.

Never apply create-drop to development or production data.

Production migrations remain pending review.

## 14. API Documentation

| Service | Swagger UI | OpenAPI JSON |
|---|---|---|
| Auth | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| Course | http://localhost:8082/swagger-ui.html | http://localhost:8082/v3/api-docs |
| Enrollment | http://localhost:8083/swagger-ui/index.html | http://localhost:8083/v3/api-docs |

The Enrollment OpenAPI specification contains seven
documented operations.

Use a valid JWT to authorize protected requests.

## 15. Automated Testing

### Latest Verified Test Results

| Service | Test Class | Passed |
|---|---|---:|
| Auth | AuthServiceTest | 8 |
| Auth | StudentServiceTest | 8 |
| Auth | AuthIntegrationTest | 12 |
| Course | CourseServiceTest | 21 |
| Course | CourseIntegrationTest | 12 |
| Course | CourseSearchIntegrationTest | 12 |
| Course | CourseReservationIntegrationTest | 19 |
| Enrollment | EnrollmentTest | 10 |
| Enrollment | EnrollmentServiceTest | 18 |
| Enrollment | EnrollmentIntegrationTest | 16 |
| Total | Selected test suites | 136 |

Failures: 0

Errors: 0

Skipped: 0

These results represent selected verified test suites,
not unrestricted Maven testing of the entire repository.

### Auth Tests

Configure the required test database and environment
variables first.

From backend/auth-service:

```cmd
mvnw.cmd clean test -Dtest=AuthServiceTest,StudentServiceTest,AuthIntegrationTest
```

### Course Tests

From the repository root:

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-course-tests.ps1"
```

### Enrollment Tests

From the repository root:

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-enrollment-tests.ps1"
```

The Course and Enrollment scripts configure isolated
test environments and prompt for database passwords.

### End-to-End Testing

Postman collections are stored in:

docs/api/postman/

Available collections:

- Auth-Service.postman_collection.json
- Course-Service.postman_collection.json
- Enrollment_E2E.postman_collection.json

Previous verified Enrollment E2E results:

- Requests: 27.
- Successful assertions: 65.
- Failed assertions: 0.
- Execution errors: 0.

The E2E collection uses Gateway, Auth, Course and
Enrollment services.

Configure administrator credentials locally.

Do not publish real credentials or generated tokens.

## 16. Local Development Setup

### Prerequisites

- Java JDK 25.
- Apache Maven.
- PostgreSQL.
- Node.js and npm.
- Docker Desktop.
- Git.
- VS Code.

### Clone Repository

```cmd
git clone -b development https://github.com/KiraIIV-max/course-registration-system.git
cd course-registration-system
```

### Verify Environment

```cmd
java -version
javac -version
mvn -version
node -v
npm -v
git --version
docker --version
docker compose version
psql --version
```

Maven must use JDK 25.

### Windows Java and Maven Configuration

If required, configure the current CMD session:

```cmd
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "MAVEN_HOME=C:\apache-maven-3.10.1"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
```

Adjust installation paths according to the local machine.

### Database Setup

Provision the required databases and database users
before starting the business services.

See:

- [Auth Database](docs/database/AUTH_DATABASE.md)
- [Course Database](docs/database/COURSE_DATABASE.md)
- [Enrollment Database](docs/database/ENROLLMENT_DATABASE.md)

### Environment Setup

Create a local .env file from .env.example if one
does not already exist.

Configure:

| Variable | Purpose |
|---|---|
| DB_USERNAME | Auth database username |
| DB_PASSWORD | Auth database password |
| COURSE_DB_USERNAME | Course database username |
| COURSE_DB_PASSWORD | Course database password |
| ENROLLMENT_DB_USERNAME | Enrollment database username |
| ENROLLMENT_DB_PASSWORD | Enrollment database password |
| JWT_SECRET | Shared Base64 signing secret |
| INTERNAL_API_KEY | Internal service authentication |

Use securely generated local credentials.

A new installation requires a valid administrator account
for administrative operations. Follow the Auth Service
bootstrap configuration and disable bootstrap after use.

Never overwrite an existing configured .env file with
the empty template.

## 17. Docker Deployment

### Current Docker Configuration

| Service | Image | Published Port |
|---|---|---|
| Discovery Server | course-registration/discovery-server:0.0.3 | 8761 |
| API Gateway | course-registration/api-gateway:0.0.3 | 8090 |
| Auth Service | course-registration/auth-service:0.0.1 | 127.0.0.1:8081 |
| Course Service | course-registration/course-service:0.0.1 | 127.0.0.1:8082 |
| Enrollment Service | course-registration/enrollment-service:0.0.1 | 127.0.0.1:8083 |

### Start the Implemented Backend

Start Docker Desktop in Linux container mode.

Ensure PostgreSQL is running and the root .env file
is configured.

Run from the project root:

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml config --quiet
```

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml up -d --build --wait
```

### Check Containers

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

Expected status:

```json
{
  "status": "UP"
}
```

Health checks may return additional fields.

### Eureka Dashboard

http://localhost:8761

### Verify Database Credentials

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\check-database-credentials.ps1"
```

### Verify JWT Configuration

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\check-jwt-config.ps1"
```

Diagnostic scripts must not expose actual secrets.

### Stop the Implemented Backend

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml stop
```

### Rebuild an Individual Service

Example:

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml build enrollment-service
```

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml up -d --no-deps --force-recreate --wait enrollment-service
```

### Multi-Stage Builds

Dockerfiles use a Java 25 JDK builder and a Java 25
JRE runtime.

Pinned Java base images:

- eclipse-temurin:25-jdk@sha256:ce2ef9d2d67a68de5e196d4de9d743327c44a10b57fe02ec39f572c652cacfd3
- eclipse-temurin:25-jre@sha256:4ed132f6832e9804b123e89a849a7b4502756ae64a4ee08ebab939d9d5d0a9fa

Tests are skipped during Docker packaging and must
be run separately.

Services communicate over the shared bridge network.

Internal Eureka URL:

http://discovery-server:8761/eureka/

PostgreSQL host:

host.docker.internal

The current deployment is intended for development,
not production.

## 18. Alternative Local Infrastructure Startup

Do not run local applications and Docker containers
on the same ports simultaneously.

Start Discovery Server in a separate terminal:

```cmd
cd backend\discovery-server
mvn clean verify
mvn spring-boot:run
```

Start Gateway from the repository root in another terminal:

```cmd
cd backend\api-gateway
mvn clean verify
mvn spring-boot:run
```

Business services require their respective database,
JWT and internal communication configuration.

See individual service README files.

Stop locally running applications using Ctrl + C.

## 19. Aspect-Oriented Programming

The project requires at least two AOP aspects.

Planned implementation:

### Logging Aspect

Records selected method execution and application events.

### Execution Time Aspect

Measures method duration using @Around.

Pointcuts, advice types and execution evidence must
be documented.

Both AOP aspects are implemented and verified.

Sensitive information must never be written to logs.

## 20. Known Limitations


- Full frontend integration remains pending.

- Automatic enrollment recovery is not implemented.
- Pending enrollment cancellation is not implemented.
- Local transactions do not provide distributed ACID transactions.
- Incomplete enrollment operations require manual retry.
- Courses with reservation history cannot be hard deleted.
- Multi-instance load distribution remains unverified.
- Production database migrations remain pending.
- Production security and deployment hardening remain pending.
- Final UML and ERD require team review.
- Complete system testing remains pending.

## 21. Git Workflow

| Branch | Purpose |
|---|---|
| main | Stable reviewed milestones |
| development | Active development and integration |

Before starting new work on a clean working tree:

```cmd
git switch development
git pull --ff-only origin development
git status
```

### Contribution Guidelines

- Coordinate task ownership.
- Avoid overwriting team contributions.
- Test changes before committing.
- Use meaningful commit messages.
- Never commit credentials.
- Never commit generated build output.
- Update relevant documentation.
- Record contributions in PROGRESS.md.
- Resolve conflicts without discarding another member's work.
- Do not force-push the shared branch.
- Merge reviewed milestones into main through Pull Requests.

### Example Commit Messages

```text
feat(auth): implement login endpoint
feat(course): add course management
fix(enrollment): prevent duplicate enrollment
test(grade): add grade validation tests
docs: update API documentation
chore: configure Docker environment
```

## 22. Team Responsibilities

| Member | Assigned Responsibility |
|---|---|
| Member 1 | Infrastructure and Integration |
| Member 2 | Authentication and Students |
| Member 3 | Course Management |
| Member 4 | Enrollment Management |
| Member 5 | Grades and AOP |
| Member 6 | Frontend and Documentation |

These are assigned responsibilities, not a claim
of individual authorship.

Actual contributions and commit identifiers must be
confirmed by team members.

## 23. Project Documentation

| Document | Purpose |
|---|---|
| [Progress Tracker](docs/PROGRESS.md) | Project and team progress |
| [Development Guide](docs/DEVELOPMENT_GUIDE.md) | Development setup and workflow |
| [API Standards](docs/API_STANDARDS.md) | Shared API and security conventions |
| [SRS](docs/requirements/SRS.md) | Software Requirements Specification |
| [Architecture](docs/architecture/ARCHITECTURE.md) | System architecture |
| [OCL Constraints](docs/OCL_CONSTRAINTS.md) | Business rules and OCL |
| [Auth README](backend/auth-service/README.md) | Authentication service |
| [Course README](backend/course-service/README.md) | Course service |
| [Enrollment README](backend/enrollment-service/README.md) | Enrollment service |
| [Auth API](docs/api/AUTH_API.md) | Auth endpoint contracts |
| [Course API](docs/api/COURSE_API.md) | Course endpoint contracts |
| [Enrollment API](docs/api/ENROLLMENT_API.md) | Enrollment endpoint contracts |
| [Auth Database](docs/database/AUTH_DATABASE.md) | Auth database schema |
| [Course Database](docs/database/COURSE_DATABASE.md) | Course database schema |
| [Enrollment Database](docs/database/ENROLLMENT_DATABASE.md) | Enrollment database schema |

## 24. Remaining Project Deliverables

- Grade Service completed and verified.
- Two required AOP aspects implemented and verified.
- Complete frontend integration.
- Complete UML diagrams and ERD.
- Review formal OCL expressions.
- Review and finalize the SRS.
- Verify complete Docker deployment.
- Verify multi-instance load distribution.
- Complete final integration testing.
- Prepare the final project report.
- Record actual team contributions.
- Complete final project review.
- Merge the approved release into main.

---

**Project:** University Course Registration System

**Course:** Software Engineering II

**Status:** Active Development

## Grade Service and AOP Completion Milestone

Verified on December 7, 2026.

All four business microservices are implemented.

| Service | Port | Automated Tests Passed |
|---|---:|---:|
| Auth | 8081 | 28 |
| Course | 8082 | 64 |
| Enrollment | 8083 | 44 |
| Grade | 8084 | 52 |
| Total | | 188 |

Failures: 0. Errors: 0. Skipped: 0.

### Grade API

| Method | Endpoint | Role | Success |
|---|---|---|---:|
| POST | /api/grades | ADMIN | 201 |
| PUT | /api/grades/{gradeId} | ADMIN | 200 |
| DELETE | /api/grades/{gradeId} | ADMIN | 204 |
| GET | /api/grades | ADMIN | 200 |
| GET | /api/grades/{gradeId} | ADMIN, Owner | 200 |
| GET | /api/grades/me | STUDENT | 200 |
| GET | /api/grades/student/{studentId} | ADMIN | 200 |
| GET | /api/grades/course/{courseId} | ADMIN | 200 |

### Grade Database

- Database: grade_db.
- Test database: grade_test_db.
- Database user: grade_user.
- Owned table: grades.
- Environment variables: GRADE_DB_USERNAME and GRADE_DB_PASSWORD.

### Complete Backend Deployment

Six Docker containers were verified as healthy.

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml -f compose.grade.yaml up -d --build --wait
```

### Grade Swagger

- http://localhost:8084/swagger-ui/index.html
- http://localhost:8084/v3/api-docs

### Grade Automated Testing

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-grade-tests.ps1"
```

### Grade End-to-End Testing

- Requests: 28.
- Total assertions: 52.
- Execution errors: 0.
- Duration: 16.817 seconds.
- Average response time: 508 ms.
- Complete assertion breakdown requires final evidence review.

### AOP

- LoggingAspect: @Before.
- ExecutionTimeAspect: @Around.
- Both aspects verified through integration tests and Docker logs.

### Related Documentation

- [Grade Service](backend/grade-service/README.md)
- [Grade API](docs/api/GRADE_API.md)
- [Grade Database](docs/database/GRADE_DATABASE.md)
- [AOP](docs/AOP.md)
- [Grade Postman Collection](docs/api/postman/Grade_E2E.postman_collection.json)

### Known Limitations

- GPA and letter-grade conversion are not implemented.
- Grades may remain after enrollment withdrawal.
- Distributed transaction coordination is not implemented.

### Remaining Deliverables

- Frontend integration.
- ERD and UML diagrams.
- Formal OCL review.
- Multi-instance load distribution testing.
- Final system acceptance testing.
- Final report and approved release.
