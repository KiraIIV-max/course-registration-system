# Enrollment Service

## Overview

The Enrollment Service is a business microservice within the
Course Registration System.

It manages student course enrollment, withdrawal, enrollment
retrieval, and communication with the Auth and Course services.

## Technology Stack

- Java 25
- Spring Boot 4.1.3
- Spring Cloud
- Spring Web MVC
- Spring Data JPA
- PostgreSQL
- Spring Security
- JWT Authentication
- OpenFeign
- Netflix Eureka Client
- Swagger / OpenAPI
- Maven
- Docker
- JUnit 5
- Mockito

## Service Configuration

| Property | Value |
|---|---|
| Service Name | enrollment-service |
| Service Port | 8083 |
| API Gateway Port | 8090 |
| Eureka Server Port | 8761 |
| Database | enrollment_db |
| Test Database | enrollment_test_db |
| Database Engine | PostgreSQL |
| Authentication | JWT Bearer Token |

## Architecture

The service follows a layered architecture:

Controller -> Service -> Repository -> PostgreSQL

External service communication is handled using OpenFeign.

### Main Components

- Controller: Exposes REST API endpoints.
- Service: Implements enrollment business rules.
- Transaction Service: Manages local database transactions.
- Repository: Handles database access.
- Entity: Represents enrollment records.
- DTO: Defines request and response structures.
- Mapper: Converts entities into response DTOs.
- Client: Communicates with external microservices.
- Config: Handles security and OpenAPI configuration.
- Exception: Provides centralized exception handling.

## Package Structure

```text
com.example.demo
|-- client
|   |-- AuthClient.java
|   `-- CourseClient.java
|-- config
|   |-- JwtConfig.java
|   |-- OpenApiConfig.java
|   `-- SecurityConfig.java
|-- controller
|   `-- EnrollController.java
|-- dto
|   |-- CourseAvailabilityResponse.java
|   |-- EnrollmentResponse.java
|   |-- EnrollRequest.java
|   `-- StudentProfileResponse.java
|-- entity
|   |-- Enrollment.java
|   `-- EnrollmentStatus.java
|-- exception
|   |-- ErrorResponse.java
|   `-- GlobalExceptionHandler.java
|-- mapper
|   `-- EnrollmentMapper.java
|-- repository
|   `-- EnrollmentRepository.java
|-- service
|   |-- EnrollmentService.java
|   `-- EnrollmentTransactionService.java
`-- DemoApplication.java
```

## Features

- Student course enrollment.
- Student course withdrawal.
- Administrator enrollment management.
- Student enrollment retrieval.
- Course enrollment retrieval.
- Student identity validation.
- Course capacity validation.
- Duplicate enrollment prevention.
- Idempotent seat reservation.
- Idempotent seat release.
- Role-based access control.
- Enrollment ownership validation.
- Centralized exception handling.
- Request validation.
- Database transaction management.
- Concurrent operation protection.
- Manual retry of incomplete operations.
- Swagger API documentation.
- Docker deployment.

## Enrollment Lifecycle

### PENDING

The enrollment record has been created, but the course seat
reservation has not yet been confirmed locally.

### ENROLLED

The course seat has been reserved successfully and the local
enrollment record has been confirmed.

### WITHDRAWING

The withdrawal operation has started, but seat release or
local enrollment removal has not yet been completed.

After successful seat release, the local enrollment record
is deleted.

## Enrollment Workflow

1. Receive an authenticated enrollment request.
2. Validate the requested course identifier.
3. Resolve and validate the student identity through Auth Service.
4. Create or retrieve an existing enrollment record.
5. Generate a reservation identifier for a new enrollment.
6. Acquire the required enrollment lock.
7. Request seat reservation from Course Service.
8. Confirm the enrollment after successful reservation.
9. Return the enrollment response.

Repeated successful enrollment requests do not reserve
additional seats.

## Withdrawal Workflow

1. Receive an authenticated withdrawal request.
2. Validate the student and course identifiers.
3. Find the existing enrollment record.
4. Change its status to WITHDRAWING.
5. Request seat release from Course Service.
6. Delete the local enrollment after successful seat release.
7. Return HTTP 204 No Content.

## REST API Endpoints

| Method | Endpoint | Role | Success |
|---|---|---|---|
| POST | /api/enrollments | STUDENT, ADMIN | 200 |
| DELETE | /api/enrollments/withdraw | STUDENT, ADMIN | 204 |
| GET | /api/enrollments/me | STUDENT | 200 |
| GET | /api/enrollments | ADMIN | 200 |
| GET | /api/enrollments/{enrollmentId} | Owner, ADMIN | 200 |
| GET | /api/enrollments/student/{studentId} | ADMIN | 200 |
| GET | /api/enrollments/course/{courseId} | ADMIN | 200 |

All enrollment endpoints require JWT authentication.

## Inter-Service Communication

### Auth Service

The Enrollment Service communicates with Auth Service using
OpenFeign and Eureka service discovery.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/students/me | Resolve authenticated student |
| GET | /api/students/{studentId} | Validate target student |

The original JWT is forwarded to Auth Service.

### Course Service

The Enrollment Service communicates with Course Service
to reserve and release course seats.

| Method | Endpoint |
|---|---|
| POST | /internal/courses/{courseId}/reserve/{reservationId} |
| POST | /internal/courses/{courseId}/release/{reservationId} |

Internal requests are authenticated using the
X-Internal-Api-Key header.

Internal course endpoints are not exposed through the
public API Gateway routes.

## Business Rules

1. Student identifiers must be positive.
2. Course identifiers must be positive.
3. The student must exist.
4. The course must exist for a new successful enrollment.
5. A new reservation requires an available course seat.
6. A student cannot have multiple enrollment records for
   the same course.
7. Repeated enrollment requests must not consume extra seats.
8. Students can only manage their own enrollments.
9. Administrators must specify the target student when
   enrolling or withdrawing on their behalf.
10. Pending enrollments cannot be withdrawn.
11. Enrollment confirmation requires successful seat reservation.
12. Enrollment removal requires successful seat release.
13. Failed operations may be retried using the existing
    reservation identifier.

## Database Design

Database name: enrollment_db

Main table: enrollments

| Column | Purpose |
|---|---|
| id | Enrollment primary key |
| student_id | Student profile identifier |
| course_id | Course identifier |
| reservation_id | Unique reservation identifier |
| status | Enrollment processing state |
| enrolled_at | Enrollment confirmation timestamp |
| created_at | Enrollment creation timestamp |
| version | Optimistic locking version |

The combination of student_id and course_id is unique.

The reservation_id is also unique.

Student and course identifiers are logical references to
records managed by other microservices.

Cross-database foreign keys are not used.

## Security

The service uses stateless JWT authentication.

Supported roles:

- ADMIN
- STUDENT

Student identity is resolved using Auth Service.

The authenticated user's identifier is not assumed to be
the same as the student profile identifier.

Administrative operations require the ADMIN role.

Student operations enforce enrollment ownership.

## Environment Variables

| Variable | Purpose |
|---|---|
| DB_URL | PostgreSQL connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_SECRET | Shared Base64 JWT signing secret |
| INTERNAL_API_KEY | Internal service authentication key |
| EUREKA_URL | Eureka server URL |
| EUREKA_INSTANCE_HOSTNAME | Service registration hostname |

Sensitive values must not be committed to Git.

The root .env file provides local Docker Compose
configuration and must remain excluded from version control.

## Running with Docker

From the project root:

```bash
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml -f compose.enrollment.yaml up -d --build
```

PostgreSQL must be running and the required databases,
database users, and environment variables must be configured.

## Health Check

```bash
curl http://localhost:8083/actuator/health
```

Expected status:

```json
{
  "status": "UP"
}
```

## Swagger Documentation

Swagger UI:

http://localhost:8083/swagger-ui/index.html

OpenAPI JSON:

http://localhost:8083/v3/api-docs

API Gateway:

http://localhost:8090

Use a valid JWT obtained from Auth Service to authorize
protected API operations.

## Automated Testing

The service contains unit, entity, and integration tests.

| Test Class | Passed Tests |
|---|---:|
| EnrollmentTest | 10 |
| EnrollmentServiceTest | 18 |
| EnrollmentIntegrationTest | 16 |
| Total | 44 |

Latest verified result:

- Tests: 44
- Failures: 0
- Errors: 0
- Skipped: 0

Integration tests use a separate PostgreSQL test database
and mocked external service clients.

Run the configured test suite from the project root:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-enrollment-tests.ps1"
```

## End-to-End Testing

Postman collection:

docs/api/postman/Enrollment_E2E.postman_collection.json

The collection tests communication between the API Gateway,
Auth Service, Course Service, and Enrollment Service.

Previously verified results:

- 27 requests
- 65 successful assertions
- 0 failed assertions
- 0 execution errors

## Known Limitations

- Incomplete enrollment and withdrawal operations require
  manual retries.
- Automatic recovery and background reconciliation are
  not implemented.
- Pending enrollments cannot currently be cancelled.
- Local database transactions do not provide a single
  atomic transaction across multiple microservices.
- Failed enrollment attempts may leave PENDING records.
- Courses with reservation history cannot be hard deleted.

## Related Documentation

- [Enrollment API](../../docs/api/ENROLLMENT_API.md)
- [Enrollment Database](../../docs/database/ENROLLMENT_DATABASE.md)
- [Course API](../../docs/api/COURSE_API.md)
- [Course Database](../../docs/database/COURSE_DATABASE.md)
- [Architecture](../../docs/architecture/ARCHITECTURE.md)
- [OCL Constraints](../../docs/OCL_CONSTRAINTS.md)
- [Project README](../../README.md)
