# Software Requirements Specification (SRS)

**Project:** University Course Registration System\
**Course:** Software Engineering II\
**Version:** Draft 1.1\
**Date:** December 4, 2026\
**Status:** Auth Service requirements aligned with verified implementation; full system requirements pending team and instructor review

## 1. Introduction

### 1.1 Purpose
This document describes the proposed functional and non-functional requirements of a web-based university course registration platform. It provides a common reference for design, implementation, and testing.

### 1.2 Scope
The platform will support authentication, course management, student enrollment, and grade management through a React frontend and Spring Boot microservices. This draft does not assume integration with an existing university student-information system.

### 1.3 Stakeholders and Actors
- **Student:** registers an account, logs in, views and updates permitted personal profile information, browses courses, enrolls, drops courses, and views personal records.
- **Administrator:** logs in, retrieves and updates student profiles, maintains courses, capacity, and authorized academic records.
- **Academic staff / instructor (proposed):** may enter grades if the team approves a separate role; otherwise grade permissions must be assigned explicitly to an existing role.
- **Development team:** builds, tests, deploys, and maintains the platform.

### 1.4 Terminology
- **Course:** an academic offering available for registration.
- **Enrollment:** a student's registration in a course.
- **Capacity:** maximum allowed active enrollments for a course.
- **JWT:** JSON Web Token used for authenticated requests.
- **OCL:** Object Constraint Language for expressing model constraints.

## 2. Product Description

### 2.1 Product Perspective
The proposed system is a standalone educational project using independent backend services behind an API Gateway. Eureka provides service discovery. Each business service owns its data; cross-service operations use defined APIs rather than direct database access.

### 2.2 Assumptions and Dependencies
- Users have unique identifiers and authenticated accounts.
- Courses have unique identifiers and defined capacities.
- An enrollment links a student and a course.
- The grading scale, enrollment deadlines, prerequisites, maximum course load, and academic term rules are **not finalized**.
- Availability and correctness of cross-service APIs are required for enrollment validation.

## 3. Functional Requirements

Existing requirement IDs are retained. New Auth requirements describe the current implementation and remain subject to team approval. Other service requirements remain proposed until verified.

### 3.1 Authentication and Authorization
| ID | Requirement | Priority |
|---|---|---|
| FR-AUTH-01 | The system shall authenticate registered users using credentials. | Must |
| FR-AUTH-02 | The system shall issue JWTs after successful authentication. | Must |
| FR-AUTH-03 | The system shall hash stored passwords using an appropriate secure algorithm such as BCrypt. | Must |
| FR-AUTH-04 | The system shall enforce role-based authorization for protected operations. | Must |
| FR-AUTH-05 | The system shall reject unauthenticated or unauthorized access to protected endpoints. | Must |
| FR-AUTH-06 | The system shall allow public student registration using email, password, student number, full name, department and academic level. | Must |
| FR-AUTH-07 | The system shall reject duplicate normalized email addresses and duplicate student numbers. | Must |
| FR-AUTH-08 | Successful public registration shall create a STUDENT account and its associated profile atomically and return a JWT. | Must |
| FR-AUTH-09 | Authenticated students shall be able to retrieve their own profile. | Must |
| FR-AUTH-10 | Authenticated students shall be able to update their own full name without changing department, academic level or student number. | Must |
| FR-AUTH-11 | Administrators shall be able to retrieve all student profiles and retrieve a profile by its profile ID. | Must |
| FR-AUTH-12 | Administrators shall be able to update student full name, department and academic level. | Must |
| FR-AUTH-13 | The system shall support explicitly enabled initial administrator provisioning using environment-based configuration, not public registration. | Must |
| FR-AUTH-14 | The system shall validate request fields and return structured error responses without exposing sensitive internal information. | Must |
| FR-AUTH-15 | The Auth Service shall validate JWT signatures, issuer and expiration and enforce the applicable STUDENT or ADMIN permissions. | Must |

### 3.2 Course Management
| ID | Requirement | Priority |
|---|---|---|
| FR-COURSE-01 | Students shall be able to view available courses. | Must |
| FR-COURSE-02 | Users shall be able to search and filter courses using supported criteria. | Should |
| FR-COURSE-03 | Authorized administrators shall be able to create and update courses. | Must |
| FR-COURSE-04 | Authorized administrators shall be able to set and update course capacity. | Must |
| FR-COURSE-05 | Course deletion shall respect constraints involving existing enrollments. | Must |

### 3.3 Enrollment Management
| ID | Requirement | Priority |
|---|---|---|
| FR-ENR-01 | Authenticated students shall be able to request enrollment in an available course. | Must |
| FR-ENR-02 | The system shall prevent duplicate active enrollment in the same course for the same student. | Must |
| FR-ENR-03 | The system shall prevent enrollment when course capacity is exhausted. | Must |
| FR-ENR-04 | Students shall be able to view their own enrollments. | Must |
| FR-ENR-05 | Students shall be able to drop courses when permitted by the approved enrollment policy. | Must |
| FR-ENR-06 | The system shall reject enrollment requests referencing unknown or ineligible records. | Must |

### 3.4 Grade Management
| ID | Requirement | Priority |
|---|---|---|
| FR-GRADE-01 | Authorized users shall be able to assign and update grades for valid enrollments. | Must |
| FR-GRADE-02 | Students shall be able to view only their own grades. | Must |
| FR-GRADE-03 | The system shall validate grades against an approved grading scale. | Must |
| FR-GRADE-04 | The system shall prevent unauthorized grade changes. | Must |

### 3.5 Platform and Documentation
| ID | Requirement | Priority |
|---|---|---|
| FR-PLAT-01 | Client requests shall enter backend services through the API Gateway. | Must |
| FR-PLAT-02 | Backend services shall register with or be discoverable through Eureka where applicable. | Must |
| FR-PLAT-03 | Applicable services shall expose documented REST API contracts. | Must |
| FR-PLAT-04 | The backend shall include logging and execution-time measurement aspects. | Must |

## 4. Business Rules

| ID | Proposed rule |
|---|---|
| BR-01 | A student cannot have two active enrollments in the same course. |
| BR-02 | Active enrollment count must not exceed course capacity. |
| BR-03 | Only authenticated students may initiate enrollment. |
| BR-04 | A student may access only their own private academic data unless explicitly authorized. |
| BR-05 | Grades must be within the approved grading scale. |
| BR-06 | Enrollment and grade operations must reference valid records. |
| BR-07 | User email addresses must be unique; registration and login normalize email by trimming and converting to lowercase. |
| BR-08 | Student numbers must be unique. |
| BR-09 | Academic level must be a positive integer. |
| BR-10 | Public registration must assign STUDENT, not ADMIN. |
| BR-11 | Successful registration must persist both user and student profile in one transaction. |
| BR-12 | A student may modify their own full name but must preserve department and academic level. |
| BR-13 | Only administrators may retrieve all student profiles or update another student's profile through administrative endpoints. |
| BR-14 | Registration passwords must be nonblank, at least eight characters and at most 72 UTF-8 bytes. |
| BR-15 | Initial administrator passwords must contain at least 12 characters and at most 72 UTF-8 bytes when administrator bootstrap is enabled. |

**Open policy decisions:** prerequisites, enrollment windows, maximum course load, repeat enrollments across terms, grade scale, deletion policy, and academic staff role.

## 5. Non-Functional Requirements

| ID | Category | Proposed requirement / verification |
|---|---|---|
| NFR-01 | Security | Protect credentials, JWT signing secrets, and database passwords; never commit them to Git. |
| NFR-02 | Security | Enforce authorization on backend service boundaries, not only in the frontend. |
| NFR-03 | Data integrity | Ensure capacity and duplicate-enrollment checks remain correct under concurrent requests. |
| NFR-04 | Maintainability | Separate services by business responsibility and document their API contracts. |
| NFR-05 | Testability | Add automated tests for core business rules and relevant integration paths. |
| NFR-06 | Observability | Record useful application errors and timings without exposing sensitive values. || NFR-07 | Usability | Provide understandable feedback for successful and rejected operations. |
| NFR-08 | Portability | Support the agreed team development environment and a planned Docker Compose setup. |
| NFR-09 | Performance | Define measurable response-time targets after establishing test data and hardware baseline. |
| NFR-10 | Reliability | Define service failure behavior and retry/time-out policies before integration testing. |
| NFR-11 | Security | Auth passwords shall be stored as BCrypt hashes with cost factor 12; API responses shall exclude password hashes. |
| NFR-12 | Security | Auth access tokens shall use HS256 with a Base64-configured secret of at least 32 decoded bytes, issuer auth-service and lifetime 3600 seconds. Shared signing strategy remains subject to team approval. |
| NFR-13 | Test isolation | Auth integration tests shall use auth_test_db rather than auth_db; create-drop is restricted to the test database. |
| NFR-14 | Deployability | The current Auth deployment shall build an image and start with Eureka and Gateway; all three containers shall report healthy and Auth shall return HTTP 200 with status UP. |
| NFR-15 | API consistency | Invalid input shall return HTTP 400, missing or invalid credentials/token HTTP 401, insufficient permissions HTTP 403, missing resources HTTP 404 and duplicates HTTP 409 where applicable. |

Numerical performance and availability targets are **TBD**, not approved commitments.

## 6. Proposed Use Cases

| ID | Use case | Primary actor | Expected result |
|---|---|---|---|
| UC-01 | Log in | Student / Administrator | Authenticated session/token or clear error |
| UC-02 | Browse and search courses | Student | Matching course list |
| UC-03 | Create/update course | Administrator | Valid course data saved |
| UC-04 | Enroll in course | Student | Enrollment created only if all rules pass |
| UC-05 | Drop course | Student | Enrollment updated if dropping is permitted |
| UC-06 | View enrollments | Student | Only own enrollment records returned |
| UC-07 | Assign/update grade | Authorized user | Valid grade stored for valid enrollment |
| UC-08 | View grades | Student | Only own grades returned |
| UC-09 | Register student account | Student | Account, profile and access token created |
| UC-10 | View own student profile | Student | Own profile returned |
| UC-11 | Update own student profile | Student | Full name updated; academic fields preserved |
| UC-12 | View student profiles | Administrator | List or selected student profile returned |
| UC-13 | Update student profile | Administrator | Permitted profile fields updated |

### 6.1 UC-04 — Enroll in Course
**Preconditions:** Student is authenticated; course exists; enrollment policy permits registration.\
**Main flow:** Student selects a course → system validates eligibility and duplicate enrollment → checks capacity → creates enrollment → returns confirmation.\
**Alternative flows:** Course missing, duplicate enrollment, capacity full, or policy violation → no enrollment created and a suitable error returned.\
**Postcondition:** On success, exactly one new active enrollment exists and capacity is not exceeded.

### 6.2 UC-01 — Log in
**Preconditions:** An existing account and submitted credentials.\
**Main flow:** Client submits email and password through the Gateway; Auth Service normalizes email, locates the user, verifies the BCrypt password and issues a JWT containing user identity and role.\
**Alternative flows:** Invalid input returns HTTP 400; invalid credentials return HTTP 401.\
**Postcondition:** A valid access token is returned on success; no token is issued on authentication failure.

### 6.3 UC-09 — Register Student Account
**Preconditions:** Required fields are valid; email and student number are available.\
**Main flow:** Client submits registration data; Auth Service validates and normalizes input, checks uniqueness, hashes the password, persists a STUDENT user and linked student profile in one transaction, and returns HTTP 201 with an access token.\
**Alternative flows:** Invalid data returns HTTP 400; duplicate email or student number returns HTTP 409.\
**Postcondition:** A successful registration creates one account and one linked profile; no ADMIN role is assigned.

### 6.4 UC-10 — View Own Student Profile
**Preconditions:** Valid JWT with STUDENT role.\
**Main flow:** Auth Service verifies the token, obtains the user ID from its subject, retrieves the associated profile and returns HTTP 200.\
**Alternative flows:** Missing/invalid token returns HTTP 401; wrong role returns HTTP 403; missing profile returns HTTP 404.\
**Postcondition:** Only the authenticated student's profile is returned; data is unchanged.

### 6.5 UC-11 — Update Own Student Profile
**Preconditions:** Valid STUDENT JWT and valid profile update fields.\
**Main flow:** Auth Service retrieves the caller's profile, checks that department and academic level are unchanged, updates the full name and returns HTTP 200.\
**Alternative flows:** Invalid input returns HTTP 400; missing/invalid token returns HTTP 401; wrong role or attempted academic-field modification returns HTTP 403; missing profile returns HTTP 404.\
**Postcondition:** Full name is updated; department, academic level, student number and ownership remain unchanged.

### 6.6 UC-12 — View Student Profiles
**Preconditions:** Valid ADMIN JWT.\
**Main flow:** Administrator requests all profiles or a profile by its student profile ID; Auth Service checks authorization and returns the requested data.\
**Alternative flows:** Missing/invalid token returns HTTP 401; wrong role returns HTTP 403; unknown profile ID returns HTTP 404.\
**Postcondition:** Authorized profile data is returned without modifying records or exposing password hashes.

### 6.7 UC-13 — Update Student Profile
**Preconditions:** Valid ADMIN JWT, existing target profile and valid update fields.\
**Main flow:** Administrator submits full name, department and academic level; Auth Service validates permission and fields, retrieves the target and persists the update.\
**Alternative flows:** Invalid input returns HTTP 400; missing/invalid token returns HTTP 401; wrong role returns HTTP 403; unknown profile returns HTTP 404.\
**Postcondition:** Permitted fields are updated; identity and student number remain unchanged.

## 7. External Interfaces

- **Frontend:** React + Vite web application, communicating over HTTP(S).
- **Backend:** REST APIs exposed through Spring Cloud Gateway.
- **Discovery:** Eureka Server; implemented locally on port `8761`.
- **Persistence:** PostgreSQL, with service-owned data boundaries.
- **API documentation:** OpenAPI/Swagger UI implemented for Auth Service; remaining business services planned.

### 7.1 Current Auth API Contract

Gateway base URL: `http://localhost:8090`

| Method | Path | Access | Success |
|---|---|---|---|
| POST | `/api/auth/register` | Public | 201 |
| POST | `/api/auth/login` | Public | 200 |
| GET | `/api/students/me` | STUDENT | 200 |
| PUT | `/api/students/me` | STUDENT | 200 |
| GET | `/api/students` | ADMIN | 200 |
| GET | `/api/students/{studentId}` | ADMIN | 200 |
| PUT | `/api/students/{studentId}` | ADMIN | 200 |

Registration fields: email (maximum 150 characters), password, studentNumber (maximum 30), fullName (maximum 120), department (maximum 100), academicLevel (positive integer). Required text fields must not be blank. Login accepts email and password. Profile updates accept fullName, department and academicLevel. Protected endpoints use `Authorization: Bearer <access_token>`. The JWT subject identifies the user account; administrative studentId identifies the student profile, not necessarily the user account ID.

### 7.2 Verified Development Deployment

| Component | Port | Status |
|---|---:|---|
| Discovery Server | 8761 | Healthy |
| API Gateway | 8090 | Healthy |
| Auth Service | 8081 | Healthy; loopback-only published development port |
| PostgreSQL | 5432 | Host database connected |
| Course Service | 8082 | Planned |
| Enrollment Service | 8083 | Planned |
| Grade Service | 8084 | Planned |
| React Frontend | 5173 | Planned |

Auth owns `auth_db`, including `users` and `student_profiles`, and uses the separate `auth_test_db` for integration tests. The current Compose overlay connects to host PostgreSQL; final database containerization and remaining API contracts are pending. Swagger UI is available locally at `http://localhost:8081/swagger-ui.html`. Business clients must use the Gateway.

See [Auth API](../api/AUTH_API.md), [Auth database](../database/AUTH_DATABASE.md) and [Architecture](../architecture/ARCHITECTURE.md). Production ports and remaining service schemas remain to be finalized.

## 8. Verification and Traceability

- Map each `FR-*` requirement to one or more API, unit, or integration tests.
- Validate `BR-01` and `BR-02` with positive, negative, and concurrent-enrollment tests.
- Validate `FR-GRADE-02` and `FR-AUTH-04` with cross-user authorization tests.
- Keep UML use cases, class models, and OCL constraints consistent with approved requirements.
- Review changes to requirements before implementing dependent services.

### 8.1 Auth Verification Evidence (December 4, 2026)

| Test suite | Passed | Failures | Errors |
|---|---:|---:|---:|
| AuthServiceTest | 8 | 0 | 0 |
| StudentServiceTest | 8 | 0 | 0 |
| AuthIntegrationTest | 12 | 0 | 0 |
| Total selected tests | 28 | 0 | 0 |

The selected Maven test run completed successfully in 26.954 seconds. This is not a claim that the unrestricted Maven test suite has been verified.

| Requirement group | Verification evidence / remaining work |
|---|---|
| FR-AUTH-01–05, FR-AUTH-15 | Login, invalid credentials, missing/invalid tokens and role restrictions tested; expiration-specific testing remains unverified. |
| FR-AUTH-06–08 | Registration, duplicate email/student number and password hashing tested; explicit rollback-failure test remains pending. |
| FR-AUTH-09–10 | Own profile access and permitted/restricted changes covered by selected tests. |
| FR-AUTH-11–12 | Administrative access and profile service operations covered by selected tests; final Docker API collection pending. |
| FR-AUTH-13 | Bootstrap implemented; final dedicated verification pending. |
| FR-AUTH-14 | Invalid registration and authorization errors verified; complete error matrix pending. |
| FR-PLAT-01–03 | Auth health HTTP 200, Eureka registration HTTP 204, registry lookup HTTP 200 and Gateway protected request HTTP 401 without token verified; other services pending. |
| FR-PLAT-04 | AOP implementation and verification pending. |
| NFR-13–14 | Isolated test database and three healthy containers verified. |

Final Postman collection execution through the Docker Gateway, cross-service integration, concurrent enrollment tests, formal OCL expressions, UML/ERD consistency and complete system testing remain pending. The current evidence establishes Auth functionality and initial deployment, not full system acceptance.

## 9. Open Questions for Team Approval

1. Is there a separate Instructor/Academic Staff role, or are administrators responsible for grades?
2. What is the exact grading scale?
3. Are course offerings associated with semesters/sections, or just courses?
4. Are prerequisites, enrollment deadlines, and maximum course loads required?
5. What happens to enrollments and grades when a course is deleted?
6. What measurable performance and availability targets are realistic for the course project?
7. Confirm the required UML diagrams, at least five formal OCL constraints and architectural deliverables against the official course guidelines.
8. Approve the Auth permission contract and decide whether a separate instructor role is needed.
9. Agree on JWT signing/validation across services, internal authorization, CORS, timeouts and retry policies.
10. Agree on final database provisioning, migration strategy and deployment topology.

---

**Document ownership:** Project team. **Approval status:** Draft 1.1; current Auth implementation documented, remaining requirements and policy decisions subject to team and instructor review.
