# Course Service API Documentation

## 1. Service Information

- Service Name: course-service
- Service Port: 8082
- API Gateway Port: 8090
- Database: course_db
- Authentication: JWT Bearer Token

## 2. Base URL

Through API Gateway:

http://localhost:8090/api/courses

Direct service (development only):

http://localhost:8082/api/courses

## 3. Authentication

All course endpoints require a valid JWT access token.

Authorization: Bearer <access_token>

Supported roles:

- ADMIN
- STUDENT

## 4. API Endpoints

| Method | Endpoint | Role | Success |
|--------|----------|------|---------|
| POST | /api/courses | ADMIN | 201 |
| GET | /api/courses | BOTH | 200 |
| GET | /api/courses/{courseId} | BOTH | 200 |
| PUT | /api/courses/{courseId} | ADMIN | 200 |
| DELETE | /api/courses/{courseId} | ADMIN | 204 |
| GET | /api/courses/{courseId}/availability | BOTH | 200 |

## 5. Create and Update Request Example

{
  "courseCode": "CS301",
  "title": "Software Engineering",
  "description": "Software development principles",
  "creditHours": 3,
  "capacity": 50,
  "instructorName": "Dr. Ahmed",
  "semester": "Fall 2026"
}

## 6. Course Response Example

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

## 7. Search and Filtering

All query parameters are optional.

| Parameter | Type | Example |
|-----------|------|---------|
| keyword | String | Software |
| semester | String | Fall 2026 |
| available | Boolean | true |
| creditHours | Integer | 3 |
| instructorName | String | Ahmed |

Combined search example:

GET /api/courses?keyword=Software&available=true&creditHours=3

Multiple filters are combined using AND.

Text matching is case-insensitive.

No matching courses returns an empty list.

## 8. Business Rules

- Course codes must be unique.
- Credit hours must be positive.
- Course capacity must be positive.
- Occupied seats cannot be negative.
- Occupied seats cannot exceed capacity.
- Capacity cannot be reduced below occupied seats.
- Courses with occupied seats cannot be deleted.
- Concurrent seat reservations use pessimistic locking.

## 9. HTTP Status Codes

| Status | Meaning |
|--------|---------|
| 200 | Success |
| 201 | Created |
| 204 | Deleted successfully |
| 400 | Invalid request or business rule violation |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Course not found |
| 409 | Duplicate course or capacity conflict |
| 500 | Internal server error |
| 503 | Service unavailable |

## 10. Internal Operations

- reserveSeat(courseId)
- releaseSeat(courseId)

These operations are implemented internally.

REST integration with Enrollment Service is pending.

## 11. Swagger Documentation

http://localhost:8082/swagger-ui.html

OpenAPI JSON:

http://localhost:8082/v3/api-docs

## 12. Testing

- Unit Tests: 20 passed
- Core Integration Tests: 12 passed
- Search Integration Tests: 12 passed
- Total verified automated tests: 44
- Docker runtime verification: Passed