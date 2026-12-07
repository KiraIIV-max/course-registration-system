# Grade Service

## Overview

The Grade Service is the fourth business microservice
of the University Course Registration System.

It manages student academic grades and validates
confirmed enrollments before assigning grades.

## Technology Stack

- Java 25
- Spring Boot 4.1.3
- Spring Cloud 2025.1.5
- Spring Web MVC
- Spring Data JPA
- PostgreSQL 18.7
- Spring Security
- JWT Authentication
- OpenFeign
- Netflix Eureka
- Spring AOP
- AspectJ
- Swagger / OpenAPI
- Maven
- Docker
- JUnit
- Mockito

## Service Configuration

| Property | Value |
|---|---|
| Service Name | grade-service |
| Port | 8084 |
| Gateway Port | 8090 |
| Eureka Port | 8761 |
| Database | grade_db |
| Test Database | grade_test_db |
| Database User | grade_user |
| Authentication | JWT Bearer Token |

## Features

- Create academic grades.
- Update academic grades.
- Delete academic grades.
- Retrieve grades by identifier.
- Retrieve all grades.
- Retrieve grades by student.
- Retrieve grades by course.
- Retrieve authenticated student grades.
- Validate confirmed enrollments.
- Prevent duplicate grades.
- Validate numeric scores.
- Enforce student grade ownership.
- Implement role-based authorization.
- Handle concurrent grade updates.
- Provide centralized exception handling.
- Provide Swagger API documentation.
- Measure service execution time.
- Log service method execution.

## Package Structure

```text
com.courseregistration.grade
|-- GradeServiceApplication.java
|-- aspect
|   |-- LoggingAspect.java
|   `-- ExecutionTimeAspect.java
|-- client
|   |-- AuthClient.java
|   `-- EnrollmentClient.java
|-- config
|   |-- JwtConfig.java
|   |-- OpenApiConfig.java
|   `-- SecurityConfig.java
|-- controller
|   `-- GradeController.java
|-- dto
|   |-- CreateGradeRequest.java
|   |-- UpdateGradeRequest.java
|   |-- GradeResponse.java
|   |-- EnrollmentResponse.java
|   `-- StudentProfileResponse.java
|-- entity
|   `-- Grade.java
|-- exception
|   |-- ErrorResponse.java
|   `-- GlobalExceptionHandler.java
|-- mapper
|   `-- GradeMapper.java
|-- repository
|   `-- GradeRepository.java
`-- service
    `-- GradeService.java
```

## Architecture

The service follows a layered architecture:

Controller -> Service -> Repository -> PostgreSQL

OpenFeign clients handle communication with Auth Service
and Enrollment Service.

Netflix Eureka provides service discovery.

Spring AOP provides cross-cutting logging and
execution-time measurement.

## REST API

| Method | Endpoint | Role | Success |
|---|---|---|---|
| POST | /api/grades | ADMIN | 201 |
| PUT | /api/grades/{gradeId} | ADMIN | 200 |
| DELETE | /api/grades/{gradeId} | ADMIN | 204 |
| GET | /api/grades | ADMIN | 200 |
| GET | /api/grades/{gradeId} | ADMIN, Owner | 200 |
| GET | /api/grades/me | STUDENT | 200 |
| GET | /api/grades/student/{studentId} | ADMIN | 200 |
| GET | /api/grades/course/{courseId} | ADMIN | 200 |

All grade operations require JWT authentication.

## Business Rules

1. Grade scores must be between 0 and 100.
2. Scores support up to two decimal places.
3. Enrollment, student and course identifiers must be positive.
4. Only administrators can create, update or delete grades.
5. Students can retrieve only their own grades.
6. A grade requires a confirmed enrollment at creation time.
7. Each enrollment can have at most one grade record.
8. Student and course identifiers are obtained from
   the verified enrollment response.
9. Enrollment, student and course identifiers are immutable.
10. Concurrent grade updates use optimistic locking.

## Grade Creation Workflow

1. Validate the administrator JWT.
2. Validate enrollment identifier and score.
3. Check for an existing grade.
4. Retrieve the enrollment through OpenFeign.
5. Verify that the enrollment status is ENROLLED.
6. Validate the returned enrollment data.
7. Obtain the student and course identifiers.
8. Start a local database transaction.
9. Check for duplicate grades again.
10. Persist the grade.
11. Return HTTP 201 Created.

A database unique constraint provides final protection
against concurrent duplicate grade creation.

## Inter-Service Communication

### Auth Service

Service name: auth-service

Endpoint:

GET /api/students/me

Purpose:

Resolve the authenticated student's profile identifier.

The returned userId must match the JWT subject.

### Enrollment Service

Service name: enrollment-service

Endpoint:

GET /api/enrollments/{enrollmentId}

Purpose:

Verify the enrollment and retrieve its student identifier,
course identifier and processing status.

The original JWT is forwarded to downstream services.

No direct access to another service's database is used.

## Database

Database: grade_db

Table: grades

| Column | Description |
|---|---|
| id | Grade primary key |
| enrollment_id | Unique logical enrollment reference |
| student_id | Logical student profile reference |
| course_id | Logical course reference |
| score | Numeric academic score |
| created_at | Creation timestamp |
| updated_at | Last modification timestamp |
| version | Optimistic locking version |

Cross-service references are logical relationships,
not physical cross-database foreign keys.

## Security

The Grade Service uses stateless JWT authentication.

- JWT algorithm: HS256.
- JWT issuer: auth-service.
- Supported roles: ADMIN and STUDENT.
- Shared Base64 signing secret.
- Endpoint-level authorization.
- Service-layer authorization.
- Student ownership validation.

Passwords and signing secrets must not be committed
to version control.

## Aspect-Oriented Programming

### LoggingAspect

Advice: @Before

Logs the class and method name before execution of
public Grade Service business methods.

### ExecutionTimeAspect

Advice: @Around

Measures execution duration using System.nanoTime().

The original method is executed using proceed().

Execution duration is logged in milliseconds.

The timing information is recorded in a finally block,
including when the intercepted method throws an exception.

### Pointcut

```java
execution(public *
    com.courseregistration.grade.service..*(..))
```

Neither aspect logs method arguments, JWT values,
passwords or academic grade contents.

Both aspects were verified in automated integration
tests and the Docker runtime.

## Environment Variables

| Variable | Purpose |
|---|---|
| DB_URL | PostgreSQL connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_SECRET | Shared JWT signing secret |
| EUREKA_URL | Eureka server URL |
| EUREKA_INSTANCE_HOSTNAME | Service registration hostname |

The Docker Compose overlay maps GRADE_DB_USERNAME
and GRADE_DB_PASSWORD from the root .env file.

## Running with Docker

From the repository root:

```cmd
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml -f compose.grade.yaml up -d --build --wait
```

Prerequisites:

- Docker Desktop is running.
- PostgreSQL is running on the host.
- Required databases and users are configured.
- The root .env file contains valid local configuration.

## Health Check

```cmd
curl http://localhost:8084/actuator/health
```

Expected status: UP.

## Swagger

Swagger UI:

http://localhost:8084/swagger-ui/index.html

OpenAPI JSON:

http://localhost:8084/v3/api-docs

Public API Gateway:

http://localhost:8090

Eight Grade API operations were verified in the
runtime OpenAPI specification.

## Automated Tests

| Test Class | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| GradeTest | 12 | 0 | 0 | 0 |
| GradeServiceTest | 20 | 0 | 0 | 0 |
| GradeIntegrationTest | 20 | 0 | 0 | 0 |
| Total | 52 | 0 | 0 | 0 |

Verified on December 7, 2026.

Total Maven execution time: 25.934 seconds.

Integration tests use grade_test_db and mocked
Auth and Enrollment clients.

Run from the repository root:

```cmd
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-grade-tests.ps1"
```

## End-to-End Testing

Postman collection:

docs/api/postman/Grade_E2E.postman_collection.json

Recorded run:

- Requests: 28.
- Total assertions: 52.
- Execution errors: 0.
- Duration: 16.817 seconds.
- Average response time: 508 milliseconds.

The visible assertion results passed.

The complete assertion breakdown should be retained
with the final testing evidence.

The collection exercises Auth, Course, Enrollment
and Grade services through the API Gateway.

## Deployment Verification

| Check | Result |
|---|---|
| Java compilation | Passed, 20 source files |
| Automated tests | 52 passed |
| Docker image build | Passed, 112.4 seconds |
| Container startup | Healthy, 21.7 seconds |
| Health endpoint | UP |
| Eureka registration | UP |
| Gateway without JWT | HTTP 401 |
| Swagger UI | HTTP 200 |
| OpenAPI JSON | HTTP 200 |
| Documented operations | 8 |
| AOP runtime execution | Verified |

## Known Limitations

- GPA calculation is not implemented.
- Letter-grade conversion is not implemented.
- Existing grades may remain after enrollment withdrawal.
- Grade creation and enrollment withdrawal are not
  coordinated through a distributed transaction.
- Final academic record retention rules require
  team approval.
- Database migrations and production hardening
  remain pending.
- Security-filter errors may have a different
  response format from application-level errors.

## Related Documentation

- [Grade API](../../docs/api/GRADE_API.md)
- [Grade Database](../../docs/database/GRADE_DATABASE.md)
- [AOP Documentation](../../docs/AOP.md)
- [Enrollment API](../../docs/api/ENROLLMENT_API.md)
- [Architecture](../../docs/architecture/ARCHITECTURE.md)
- [OCL Constraints](../../docs/OCL_CONSTRAINTS.md)
- [Project README](../../README.md)
