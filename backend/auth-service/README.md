# Auth Service

## 1. Overview

The Auth Service is a core microservice of the Course
Registration System. It handles user authentication,
authorization, student registration, and student profile
management.

The service is built using Spring Boot and follows a
layered architecture with a dedicated PostgreSQL database.

## 2. Responsibilities

- Student account registration.
- User authentication and login.
- Secure password hashing using BCrypt.
- JWT generation and validation.
- Role-based access control.
- Student profile management.
- Administrator account initialization.
- Request validation and exception handling.
- REST API documentation using Swagger.
- Service registration with Netflix Eureka.
- Integration with Spring Cloud API Gateway.

## 3. Technology Stack

| Technology | Version |
|---|---|
| Java (Local) | 25.0.1 |
| Java (Docker Runtime) | 25.0.5.1 |
| Spring Boot | 4.1.3 |
| Spring Cloud | 2025.1.5 |
| Spring Security | 7.1.3 |
| Hibernate ORM | 7.4.15.Final |
| PostgreSQL | 18.7 |
| Maven | 3.10.1 |
| Maven Wrapper | 3.3.4 |
| Springdoc OpenAPI | 3.2.1 |
| JUnit | 6.0.3 |
| Mockito | 5.23.0 |
| Docker Engine | 29.9.3 |
| Docker Compose | 5.7.0 |

## 4. Architecture

The service follows a layered architecture:

Client
  -> API Gateway
  -> Security Filter Chain
  -> Controller
  -> Service
  -> Repository
  -> PostgreSQL Database

Netflix Eureka provides service registration and
discovery.

## 5. Package Structure

| Package | Responsibility |
|---|---|
| config | Security and application configuration |
| controller | REST API endpoints |
| dto.request | Incoming request objects |
| dto.response | Outgoing response objects |
| entity | JPA database entities |
| exception | Custom exceptions and error handling |
| mapper | Entity-to-DTO conversion |
| repository | Database access |
| security | JWT and security error handling |
| service | Business logic |

## 6. User Roles

### STUDENT

- Register a new account.
- Login to the system.
- View personal student profile.
- Update personal full name.
- Access authorized student operations.

### ADMIN

- Login to the system.
- View all student profiles.
- View a specific student profile.
- Update student profile information.

Public registration cannot create administrator accounts.

## 7. REST API Endpoints

| Method | Endpoint | Role |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/students/me | STUDENT |
| PUT | /api/students/me | STUDENT |
| GET | /api/students | ADMIN |
| GET | /api/students/{studentId} | ADMIN |
| PUT | /api/students/{studentId} | ADMIN |

All external business requests should be sent through
the API Gateway.

## 8. Service Ports

| Component | Port |
|---|---|
| API Gateway | 8090 |
| Auth Service | 8081 |
| Eureka Server | 8761 |
| PostgreSQL | 5432 |

## 9. Database

Database name: auth_db

Tables:

- users
- student_profiles

The Auth Service owns its database and is responsible
for managing authentication and student profile data.

Other microservices must not access this database
directly.

## 10. Security

- BCrypt password hashing with strength 12.
- JWT-based stateless authentication.
- HS256 token signing.
- JWT expiration time of 3600 seconds.
- Role-based endpoint authorization.
- Method-level authorization.
- Request DTO validation.
- Centralized exception handling.
- Password hashes are excluded from API responses.
- Database credentials and JWT secrets are supplied
  through environment variables.

## 11. Environment Variables

| Variable | Description |
|---|---|
| DB_URL | PostgreSQL JDBC URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_SECRET | Base64-encoded JWT signing secret |
| EUREKA_URL | Eureka Server URL |
| EUREKA_INSTANCE_HOSTNAME | Registered service hostname |
| ADMIN_BOOTSTRAP_ENABLED | Enable initial admin creation |
| ADMIN_EMAIL | Initial admin email |
| ADMIN_PASSWORD | Initial admin password |

Secrets must never be committed to version control.

The JWT secret must decode to at least 32 bytes.

## 12. Local Database Setup

Create the development and testing databases using
PostgreSQL:

    CREATE DATABASE auth_db OWNER auth_user;
    CREATE DATABASE auth_test_db OWNER auth_user;

The auth_user database role must exist before creating
these databases.

Hibernate manages the development database schema.

The integration testing database uses create-drop
and must remain isolated from development data.

## 13. Run Locally

From the auth-service directory, configure the required
environment variables in Windows CMD:

    set "DB_USERNAME=auth_user"
    set "DB_PASSWORD=YOUR_PASSWORD"
    set "JWT_SECRET=YOUR_BASE64_SECRET"
    set "EUREKA_INSTANCE_HOSTNAME=host.docker.internal"
    set "ADMIN_BOOTSTRAP_ENABLED=false"

Start the service:

    mvnw.cmd spring-boot:run

The hostname above is intended for a locally running
Auth Service with the Gateway running inside Docker.

## 14. Run Using Docker

From the project root, configure the required database
credentials and JWT secret.

Build the Auth Service image:

    docker build -t course-registration/auth-service:0.0.1 backend/auth-service

Start the infrastructure and Auth Service:

    docker compose -f compose.yaml -f compose.auth.yaml up -d

Check container status:

    docker compose -f compose.yaml -f compose.auth.yaml ps

View service logs:

    docker logs --tail 100 auth-service

PostgreSQL currently runs on the Windows host.

The container connects to PostgreSQL using:

    jdbc:postgresql://host.docker.internal:5432/auth_db

The service registers with Eureka using the Docker
service hostname auth-service.

## 15. API Documentation

Swagger UI:

http://localhost:8081/swagger-ui.html

OpenAPI JSON:

http://localhost:8081/v3/api-docs

Eureka Dashboard:

http://localhost:8761

API Gateway:

http://localhost:8090

Health Check:

http://localhost:8081/actuator/health

## 16. Testing

### Unit Testing

AuthServiceTest: 8 tests passed.

StudentServiceTest: 8 tests passed.

Technologies:

- JUnit
- Mockito

### Integration Testing

AuthIntegrationTest: 12 tests passed.

Integration tests cover:

- Student registration.
- Duplicate email rejection.
- Duplicate student number rejection.
- Successful authentication.
- Invalid credentials.
- Missing JWT.
- Invalid JWT.
- Student profile retrieval.
- Student authorization restrictions.
- Administrator access.
- Invalid registration data.
- Forbidden student profile modifications.

Run all 28 selected automated tests:

    mvnw.cmd clean test -Dtest=AuthServiceTest,StudentServiceTest,AuthIntegrationTest

The testing database and database credentials must
be configured before running integration tests.

### Verified Test Results

| Test Suite | Passed | Failed |
|---|---|---|
| AuthServiceTest | 8 | 0 |
| StudentServiceTest | 8 | 0 |
| AuthIntegrationTest | 12 | 0 |
| Total | 28 | 0 |

## 17. Postman Testing

Postman files are stored in:

    docs/api/postman/

The collection includes positive and negative API
test scenarios.

Use the API Gateway base URL:

    http://localhost:8090

Administrator credentials must be configured locally.

The final collection run against the Docker deployment
must be recorded separately.

## 18. Docker Configuration

The Docker image uses:

- Multi-stage builds.
- Eclipse Temurin Java 25.
- Pinned base image digests.
- Maven Wrapper.
- Non-root runtime user.
- Actuator health checks.
- Docker service discovery.
- Environment-based configuration.

Image:

    course-registration/auth-service:0.0.1

## 19. Verified Deployment Status

- Docker image build: Successful.
- PostgreSQL connection: Successful.
- Eureka registration: Successful.
- Auth Service health check: UP.
- API Gateway routing: Successful.
- Unauthorized access rejection: Successful.
- Automated tests: 28 passed, 0 failed.

## 20. Development Notes

The current deployment uses a host-based PostgreSQL
database.

Hibernate schema update is intended for development.

Production deployment requires additional hardening,
database migrations, secret management, and security
review.

## 21. Related Documentation

- ../../docs/api/AUTH_API.md
- ../../docs/database/AUTH_DATABASE.md
- ../../docs/OCL_CONSTRAINTS.md
- ../../docs/architecture/ARCHITECTURE.md

## 22. Project Status

Auth Service core implementation and automated
testing are complete.

Final API collection verification, documentation
review, and repository integration remain part of
the project delivery process.