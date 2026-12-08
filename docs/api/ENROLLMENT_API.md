# Enrollment Service API Documentation

## Base URLs

| Environment | URL |
|---|---|
| API Gateway | http://localhost:8090 |
| Direct Service | http://localhost:8083 |

## Authentication

All enrollment endpoints require a valid JWT.

```http
Authorization: Bearer <access_token>
```

Obtain the access token from Auth Service.

## Roles

| Role | Permissions |
|---|---|
| STUDENT | Manage and retrieve own enrollments |
| ADMIN | Manage student enrollments and retrieve all records |

## 1. Enroll Student

POST /api/enrollments

### Description

Enrolls a student in a course after validating the
student identity and reserving an available seat.

### Authorized Roles

- STUDENT
- ADMIN

### Student Request

```json
{
  "courseId": 10
}
```

### Admin Request

```json
{
  "studentId": 5,
  "courseId": 10
}
```

### Request Fields

| Field | Type | Required |
|---|---|---|
| studentId | Long | ADMIN only |
| courseId | Long | Yes |

All supplied identifiers must be positive.

### Successful Response

HTTP 200 OK

```json
{
  "id": 15,
  "studentId": 5,
  "courseId": 10,
  "status": "ENROLLED",
  "enrolledAt": "2026-12-06T22:30:00Z",
  "createdAt": "2026-12-06T22:29:59Z"
}
```

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollment completed or already confirmed |
| 400 | Invalid request |
| 401 | Invalid or missing authentication |
| 403 | Access denied |
| 404 | Student or course not found |
| 409 | Capacity or enrollment conflict |
| 502 | Invalid upstream response or internal authentication failure |
| 503 | Required service unavailable |

### Idempotency

A repeated request for an already confirmed enrollment
returns the existing enrollment without reserving another seat.

An incomplete enrollment is retried using its existing
reservation identifier.

## 2. Withdraw Student

DELETE /api/enrollments/withdraw

### Authorized Roles

- STUDENT
- ADMIN

### Student Request

```http
DELETE /api/enrollments/withdraw?courseId=10
```

### Admin Request

```http
DELETE /api/enrollments/withdraw?courseId=10&studentId=5
```

### Query Parameters

| Parameter | Type | Required |
|---|---|---|
| courseId | Long | Yes |
| studentId | Long | ADMIN only |

### Successful Response

HTTP 204 No Content

The response contains no body.

### Business Rules

- The enrollment must exist.
- Pending enrollments cannot be withdrawn.
- Course seat release must succeed before local deletion.
- Incomplete withdrawal operations can be retried.

### Status Codes

| Code | Description |
|---|---|
| 204 | Withdrawal completed |
| 400 | Invalid identifiers |
| 401 | Invalid or missing authentication |
| 403 | Access denied |
| 404 | Required resource not found |
| 409 | Enrollment or reservation conflict |
| 502 | Upstream response or authentication failure |
| 503 | Required service unavailable |

## 3. Get My Enrollments

GET /api/enrollments/me

### Authorized Role

STUDENT

### Description

Returns all enrollment records belonging to the
authenticated student.

Student identity is resolved through Auth Service.

### Successful Response

HTTP 200 OK

```json
[
  {
    "id": 15,
    "studentId": 5,
    "courseId": 10,
    "status": "ENROLLED",
    "enrolledAt": "2026-12-06T22:30:00Z",
    "createdAt": "2026-12-06T22:29:59Z"
  }
]
```

Returns an empty array when no enrollments exist.

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollments retrieved |
| 400 | Invalid resolved student identifier |
| 401 | Invalid or missing authentication |
| 403 | Access denied |
| 404 | Student profile not found |
| 503 | Auth Service unavailable |

## 4. Get All Enrollments

GET /api/enrollments

### Authorized Role

ADMIN

### Description

Returns all enrollment records, including PENDING,
ENROLLED, and WITHDRAWING records.

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollments retrieved |
| 401 | Invalid or missing authentication |
| 403 | Admin role required |

## 5. Get Enrollment by ID

GET /api/enrollments/{enrollmentId}

### Example

```http
GET /api/enrollments/15
```

### Authorized Roles

- ADMIN
- STUDENT who owns the enrollment

### Successful Response

HTTP 200 OK

Returns an EnrollmentResponse object.

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollment retrieved |
| 400 | Invalid identifier |
| 401 | Invalid or missing authentication |
| 403 | Access denied |
| 404 | Enrollment or student profile not found |
| 503 | Auth Service unavailable during student verification |

## 6. Get Enrollments by Student ID

GET /api/enrollments/student/{studentId}

### Example

```http
GET /api/enrollments/student/5
```

### Authorized Role

ADMIN

### Description

Returns enrollment records matching the supplied
student profile identifier.

Returns an empty array when no matching records exist.

This endpoint does not independently verify student existence.

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollments retrieved |
| 400 | Invalid student identifier |
| 401 | Invalid or missing authentication |
| 403 | Admin role required |

## 7. Get Enrollments by Course ID

GET /api/enrollments/course/{courseId}

### Example

```http
GET /api/enrollments/course/10
```

### Authorized Role

ADMIN

### Description

Returns enrollment records matching the supplied
course identifier.

Returns an empty array when no matching records exist.

This endpoint does not independently verify course existence.

### Status Codes

| Code | Description |
|---|---|
| 200 | Enrollments retrieved |
| 400 | Invalid course identifier |
| 401 | Invalid or missing authentication |
| 403 | Admin role required |

## Response Models

### EnrollmentResponse

| Field | Type | Description |
|---|---|---|
| id | Long | Enrollment identifier |
| studentId | Long | Student profile identifier |
| courseId | Long | Course identifier |
| status | Enum | Enrollment processing state |
| enrolledAt | Instant | Confirmation timestamp, nullable |
| createdAt | Instant | Creation timestamp |

### EnrollmentStatus

| Value | Description |
|---|---|
| PENDING | Reservation not confirmed locally |
| ENROLLED | Enrollment confirmed |
| WITHDRAWING | Withdrawal in progress |

## Error Response

Application-level errors are handled using
GlobalExceptionHandler.

Example:

```json
{
  "timestamp": "2026-12-06T22:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Course reservation conflict",
  "path": "/api/enrollments",
  "fieldErrors": {}
}
```

Authentication and authorization errors generated directly
by Spring Security may use a different response format.

## Internal Communication

The service communicates with Auth Service using the
authenticated user's JWT.

Course reservation and release requests use the
X-Internal-Api-Key header and a unique reservation identifier.

Internal endpoints must not be used as public client APIs.

## API Testing

Postman collection:

docs/api/postman/Enrollment_E2E.postman_collection.json

Swagger UI:

http://localhost:8083/swagger-ui/index.html

OpenAPI specification:

http://localhost:8083/v3/api-docs

All identifiers and timestamps shown in the request and
response examples are illustrative.
