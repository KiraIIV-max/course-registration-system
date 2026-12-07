# Course Service API Documentation

## 1. Service Information

- Service Name: course-service
- Service Port: 8082
- API Gateway Port: 8090
- Database: course_db
- Test Database: course_test_db
- Authentication: JWT Bearer Token
- Internal Authentication: X-Internal-Api-Key

## 2. Base URL

Through API Gateway:

http://localhost:8090/api/courses

Direct service (development only):

http://localhost:8082/api/courses

## 3. Authentication

All public course endpoints require a valid JWT access token.

```http
Authorization: Bearer <access_token>
```

Supported roles:

- ADMIN
- STUDENT

Internal reservation endpoints use a separate internal API key.

```http
X-Internal-Api-Key: <internal_api_key>
```

The internal API key must never be exposed to frontend clients
or committed to Git.

## 4. Public API Endpoints

| Method | Endpoint | Role | Success |
|---|---|---|---|
| POST | /api/courses | ADMIN | 201 |
| GET | /api/courses | BOTH | 200 |
| GET | /api/courses/{courseId} | BOTH | 200 |
| PUT | /api/courses/{courseId} | ADMIN | 200 |
| DELETE | /api/courses/{courseId} | ADMIN | 204 |
| GET | /api/courses/{courseId}/availability | BOTH | 200 |

BOTH represents ADMIN and STUDENT.

## 5. Create and Update Request Example

```json
{
  "courseCode": "CS301",
  "title": "Software Engineering",
  "description": "Software development principles",
  "creditHours": 3,
  "capacity": 50,
  "instructorName": "Dr. Ahmed",
  "semester": "Fall 2026"
}
```

## 6. Course Response Example

```json
{
  "id": 1,
  "courseCode": "CS301",
  "title": "Software Engineering",
  "description": "Software development principles",
  "creditHours": 3,
  "capacity": 50,
  "seatsTaken": 0,
  "availableSeats": 50,
  "available": true,
  "instructorName": "Dr. Ahmed",
  "semester": "Fall 2026"
}
```

## 7. Search and Filtering

All query parameters are optional.

| Parameter | Type | Example |
|---|---|---|
| keyword | String | Software |
| semester | String | Fall 2026 |
| available | Boolean | true |
| creditHours | Integer | 3 |
| instructorName | String | Ahmed |

Combined search example:

```http
GET /api/courses?keyword=Software&available=true&creditHours=3
```

- Multiple filters are combined using AND.
- Text matching is case-insensitive.
- No matching courses returns an empty list.

## 8. Business Rules

- Course codes must be unique.
- Course codes are normalized.
- Credit hours must be positive.
- Course capacity must be positive.
- Occupied seats cannot be negative.
- Occupied seats cannot exceed capacity.
- Capacity cannot be reduced below occupied seats.
- Courses with occupied seats cannot be deleted.
- Courses with reservation history cannot be deleted.
- Concurrent seat reservations use pessimistic locking.
- Repeated reservation requests must not consume extra seats.
- Repeated release requests must not release additional seats.
- A released reservation identifier cannot be reused.
- Reservation identifiers must belong to the requested course.

## 9. Course Deletion

```http
DELETE /api/courses/{courseId}
```

Required role: ADMIN.

| Condition | HTTP Status |
|---|---|
| Course does not exist | 404 |
| Course has occupied seats | 400 |
| Course has reservation history | 409 |
| Course has no occupied seats or reservation history | 204 |

Reservation history is preserved even after all students
have withdrawn.

Example conflict message:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Cannot delete a course with reservation history"
}
```

## 10. Internal Reservation APIs

These endpoints are intended for service-to-service communication.

They are not exposed through the public API Gateway routes.

| Method | Endpoint | Authentication |
|---|---|---|
| POST | /internal/courses/{courseId}/reserve/{reservationId} | Internal API Key |
| POST | /internal/courses/{courseId}/release/{reservationId} | Internal API Key |

The Enrollment Service invokes these endpoints using
OpenFeign and Eureka service discovery.

### 10.1 Reserve Seat

```http
POST /internal/courses/10/reserve/550e8400-e29b-41d4-a716-446655440000
X-Internal-Api-Key: <internal_api_key>
```

No request body is required.

Successful response: HTTP 200 OK.

```json
{
  "courseId": 10,
  "courseCode": "CS301",
  "capacity": 50,
  "seatsTaken": 1,
  "availableSeats": 49,
  "available": true
}
```

Business rules:

- The course must exist.
- A new reservation requires an available seat.
- The reservation identifier must be a valid UUID.
- Repeating an existing RESERVED reservation returns
  successfully without increasing occupied seats.
- Reusing a RELEASED reservation returns HTTP 409.
- Using a reservation belonging to another course
  returns HTTP 409.

### 10.2 Release Seat

```http
POST /internal/courses/10/release/550e8400-e29b-41d4-a716-446655440000
X-Internal-Api-Key: <internal_api_key>
```

No request body is required.

Successful response: HTTP 200 OK.

```json
{
  "courseId": 10,
  "courseCode": "CS301",
  "capacity": 50,
  "seatsTaken": 0,
  "availableSeats": 50,
  "available": true
}
```

Business rules:

- The course must exist.
- The reservation must exist and belong to the course.
- The first successful release decreases occupied seats.
- Repeated release requests return successfully without
  decreasing occupied seats again.
- Released reservation records are retained.

### 10.3 Internal API Status Codes

| Status | Meaning |
|---|---|
| 200 | Reservation or release completed |
| 400 | Invalid parameter or UUID |
| 401 | Missing or invalid internal API key |
| 404 | Course or reservation not found |
| 409 | Capacity or reservation conflict |
| 500 | Unexpected internal server error |

## 11. Public HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Success |
| 201 | Created |
| 204 | Deleted successfully |
| 400 | Invalid request or business rule violation |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Course not found |
| 409 | Duplicate course, capacity or reservation history conflict |
| 500 | Internal server error |
| 503 | Service unavailable |

## 12. Concurrency and Idempotency

Course reservation and release operations use:

- Spring database transactions.
- Pessimistic write locking.
- Unique reservation identifiers.
- Persistent reservation states.

These mechanisms prevent concurrent overbooking
and repeated seat modifications for the same reservation.

Local database transactions do not provide distributed
ACID transactions across independent microservices.

## 13. Swagger Documentation

Swagger UI:

http://localhost:8082/swagger-ui.html

OpenAPI JSON:

http://localhost:8082/v3/api-docs

## 14. Automated Testing

| Test Class | Passed |
|---|---:|
| CourseServiceTest | 21 |
| CourseIntegrationTest | 12 |
| CourseSearchIntegrationTest | 12 |
| CourseReservationIntegrationTest | 19 |
| Total | 64 |

Latest verified results:

- Tests: 64
- Failures: 0
- Errors: 0
- Skipped: 0
- Docker runtime verification: Passed

Run the test suite from the project root:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\run-course-tests.ps1"
```

## 15. Integration Status

The Course Service is integrated with Enrollment Service.

Seat reservation and release have been verified through
automated tests and previous end-to-end Postman testing.

Postman collections:

- postman/Course-Service.postman_collection.json
- postman/Enrollment_E2E.postman_collection.json

## 16. Related Documentation

- [Course Database](../database/COURSE_DATABASE.md)
- [Enrollment API](ENROLLMENT_API.md)
- [Enrollment Database](../database/ENROLLMENT_DATABASE.md)
- [OCL Constraints](../OCL_CONSTRAINTS.md)
- [Architecture](../architecture/ARCHITECTURE.md)
