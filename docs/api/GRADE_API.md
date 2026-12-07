# Grade Service API Documentation

## 1. Base URLs

| Environment | URL |
|---|---|
| API Gateway | http://localhost:8090 |
| Direct Service | http://localhost:8084 |

Base endpoint:

/api/grades

## 2. Authentication

All grade endpoints require a valid JWT.

```http
Authorization: Bearer <access_token>
```

Supported roles:

- ADMIN
- STUDENT

## 3. Endpoint Summary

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

## 4. Create Grade

POST /api/grades

Required role: ADMIN.

### Request

```json
{
  "enrollmentId": 15,
  "score": 85.50
}
```

### Validation

| Field | Type | Rules |
|---|---|---|
| enrollmentId | Long | Required, positive |
| score | BigDecimal | Required, 0 to 100, up to two decimal places |

The enrollment must exist and have ENROLLED status.

The student and course identifiers are resolved
from Enrollment Service.

### Successful Response

HTTP 201 Created.

```json
{
  "id": 10,
  "enrollmentId": 15,
  "studentId": 5,
  "courseId": 20,
  "score": 85.50,
  "createdAt": "2026-12-07T05:57:35Z",
  "updatedAt": "2026-12-07T05:57:35Z"
}
```

### Status Codes

| Code | Description |
|---|---|
| 201 | Grade created |
| 400 | Invalid request |
| 401 | Authentication required |
| 403 | Administrator access required |
| 404 | Enrollment not found |
| 409 | Duplicate grade or invalid enrollment state |
| 502 | Invalid Enrollment Service response |
| 503 | Enrollment Service unavailable |

## 5. Update Grade

PUT /api/grades/{gradeId}

Required role: ADMIN.

Example:

PUT /api/grades/10

### Request

```json
{
  "score": 95.50
}
```

### Successful Response

HTTP 200 OK.

Returns the updated GradeResponse object.

The enrollment, student and course identifiers
remain unchanged.

### Status Codes

| Code | Description |
|---|---|
| 200 | Grade updated |
| 400 | Invalid identifier or score |
| 401 | Authentication required |
| 403 | Access denied |
| 404 | Grade not found |
| 409 | Concurrent update conflict |

## 6. Delete Grade

DELETE /api/grades/{gradeId}

Required role: ADMIN.

Example:

DELETE /api/grades/10

### Successful Response

HTTP 204 No Content.

No response body is returned.

### Status Codes

| Code | Description |
|---|---|
| 204 | Grade deleted |
| 400 | Invalid identifier |
| 401 | Authentication required |
| 403 | Access denied |
| 404 | Grade not found |
| 409 | Concurrent modification conflict |

Deleting a grade does not delete its enrollment,
student or course.

## 7. Get All Grades

GET /api/grades

Required role: ADMIN.

### Successful Response

HTTP 200 OK.

Returns an array of GradeResponse objects.

Returns an empty array when no grades exist.

### Status Codes

| Code | Description |
|---|---|
| 200 | Grades retrieved |
| 401 | Authentication required |
| 403 | Administrator access required |

## 8. Get Grade by ID

GET /api/grades/{gradeId}

Required role:

- ADMIN
- STUDENT who owns the grade

### Successful Response

HTTP 200 OK.

Returns one GradeResponse object.

### Status Codes

| Code | Description |
|---|---|
| 200 | Grade retrieved |
| 400 | Invalid grade identifier |
| 401 | Authentication required |
| 403 | Access denied |
| 404 | Grade or student profile not found |
| 502 | Invalid Auth Service response |
| 503 | Auth Service unavailable |

## 9. Get My Grades

GET /api/grades/me

Required role: STUDENT.

The student identifier is resolved through Auth Service.

### Successful Response

HTTP 200 OK.

```json
[
  {
    "id": 10,
    "enrollmentId": 15,
    "studentId": 5,
    "courseId": 20,
    "score": 95.50,
    "createdAt": "2026-12-07T05:57:35Z",
    "updatedAt": "2026-12-07T05:57:38Z"
  }
]
```

### Status Codes

| Code | Description |
|---|---|
| 200 | Student grades retrieved |
| 401 | Authentication required |
| 403 | Student access required |
| 404 | Student profile not found |
| 502 | Invalid Auth Service response |
| 503 | Auth Service unavailable |

## 10. Get Grades by Student

GET /api/grades/student/{studentId}

Required role: ADMIN.

Example:

GET /api/grades/student/5

Returns an array of grades matching the supplied
student profile identifier.

Returns an empty array if no matching grades exist.

This endpoint does not independently validate
student existence.

### Status Codes

| Code | Description |
|---|---|
| 200 | Grades retrieved |
| 400 | Invalid student identifier |
| 401 | Authentication required |
| 403 | Administrator access required |

## 11. Get Grades by Course

GET /api/grades/course/{courseId}

Required role: ADMIN.

Example:

GET /api/grades/course/20

Returns an array of grades matching the course identifier.

Returns an empty array when no matching grades exist.

This endpoint does not independently validate
course existence.

### Status Codes

| Code | Description |
|---|---|
| 200 | Grades retrieved |
| 400 | Invalid course identifier |
| 401 | Authentication required |
| 403 | Administrator access required |

## 12. Response Model

### GradeResponse

| Field | Type |
|---|---|
| id | Long |
| enrollmentId | Long |
| studentId | Long |
| courseId | Long |
| score | BigDecimal |
| createdAt | Instant |
| updatedAt | Instant |

All identifiers and timestamps shown in examples
are illustrative.

## 13. Error Response

Application-level error example:

```json
{
  "timestamp": "2026-12-07T05:57:38Z",
  "status": 409,
  "error": "Conflict",
  "message": "A grade already exists for this enrollment",
  "path": "/api/grades",
  "fieldErrors": {}
}
```

Validation errors may include field-specific messages.

Spring Security may return authentication or authorization
errors without the application-level JSON response body.

Unexpected application errors may return HTTP 500.

## 14. Inter-Service APIs

| Service | Method | Endpoint |
|---|---|---|
| Auth | GET | /api/students/me |
| Enrollment | GET | /api/enrollments/{enrollmentId} |

Communication uses OpenFeign and Eureka.

The original JWT is forwarded to downstream services.

## 15. Swagger Verification

Swagger UI:

http://localhost:8084/swagger-ui/index.html

OpenAPI specification:

http://localhost:8084/v3/api-docs

Runtime verification on December 7, 2026:

- Swagger UI: HTTP 200.
- OpenAPI JSON: HTTP 200.
- Documented operations: 8.

## 16. Testing

Automated tests:

- Entity tests: 12.
- Service unit tests: 20.
- Integration tests: 20.
- Total passed: 52.

Postman collection:

postman/Grade_E2E.postman_collection.json

Recorded E2E run:

- Requests: 28.
- Assertions: 52.
- Execution errors: 0.
- Duration: 16.817 seconds.
- Average response time: 508 ms.

## 17. Related Documentation

- [Grade Database](../database/GRADE_DATABASE.md)
- [Enrollment API](ENROLLMENT_API.md)
- [Auth API](AUTH_API.md)
- [AOP](../AOP.md)
- [Architecture](../architecture/ARCHITECTURE.md)
