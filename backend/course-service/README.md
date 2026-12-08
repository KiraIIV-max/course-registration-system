# Course Service

Course management microservice for the
Course Registration System.

## Technology Stack

- Java 25
- Spring Boot 4.1.3
- Spring Cloud 2025.1.5
- Maven 3.10.1
- PostgreSQL 18.7
- Spring Data JPA
- Spring Security and JWT
- Netflix Eureka
- Swagger / OpenAPI
- Docker
- JUnit and Mockito

## Features

- Course CRUD operations
- Search by course title and code
- Dynamic filtering
- Course availability
- Capacity management
- Internal seat reservation and release
- Concurrent reservation protection
- Role-based authorization
- Input validation
- Global exception handling

## Ports

| Service | Port |
|---------|------|
| Discovery Server | 8761 |
| API Gateway | 8090 |
| Auth Service | 8081 |
| Course Service | 8082 |
| PostgreSQL | 5432 |

## Database

- Application database: course_db
- Test database: course_test_db
- Database user: course_user

Credentials are provided through environment variables.

## Environment Variables

- COURSE_DB_USERNAME
- COURSE_DB_PASSWORD
- JWT_SECRET

The JWT secret must match the Auth Service configuration.

## Run with Docker

From the project root:

```bash
docker compose -f compose.yaml -f compose.auth.yaml -f compose.course.yaml up -d --build
```

## API Endpoints

| Method | Endpoint | Role |
|--------|----------|------|
| POST | /api/courses | ADMIN |
| GET | /api/courses | BOTH |
| GET | /api/courses/{courseId} | BOTH |
| PUT | /api/courses/{courseId} | ADMIN |
| DELETE | /api/courses/{courseId} | ADMIN |
| GET | /api/courses/{courseId}/availability | BOTH |

All course endpoints require JWT authentication.

## Search and Filtering

Supported query parameters:

- keyword
- semester
- available
- creditHours
- instructorName

Example:

GET /api/courses?keyword=Software&available=true

## Testing

| Test Suite | Passed |
|------------|--------|
| Unit Tests | 20 |
| Core Integration Tests | 12 |
| Search Integration Tests | 12 |
| Total | 44 |

Failures: 0

Errors: 0

Run the targeted test suites from the project root:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-course-tests.ps1"
```

## Documentation

- [API Documentation](../../docs/api/COURSE_API.md)
- [Database Documentation](../../docs/database/COURSE_DATABASE.md)
- [OCL Constraints](../../docs/OCL_CONSTRAINTS.md)

## Service URLs

- Health: http://localhost:8082/actuator/health
- Swagger: http://localhost:8082/swagger-ui.html
- OpenAPI: http://localhost:8082/v3/api-docs
- Gateway: http://localhost:8090/api/courses
- Eureka: http://localhost:8761

## Integration Status

Course management is implemented and tested.

Seat reservation and release are implemented internally.

Enrollment Service integration remains pending.