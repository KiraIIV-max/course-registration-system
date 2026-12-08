# Auth Service - API Documentation

## 1. Introduction

This document describes the REST APIs provided by
the Auth Service in the Course Registration System.

The service provides authentication, authorization,
student registration, and student profile management.

## 2. Base URLs

API Gateway:

    http://localhost:8090

Direct Service URL (Development):

    http://localhost:8081

External business requests should use the API Gateway.

## 3. Authentication

Protected endpoints require a valid JWT access token.

HTTP Header:

    Authorization: Bearer <access_token>

Token type: Bearer

Token expiration: 3600 seconds

Supported roles:

- ADMIN
- STUDENT

## 4. Endpoint Summary

| Method | Endpoint | Access | Success Status |
|---|---|---|---|
| POST | /api/auth/register | Public | 201 |
| POST | /api/auth/login | Public | 200 |
| GET | /api/students/me | STUDENT | 200 |
| PUT | /api/students/me | STUDENT | 200 |
| GET | /api/students | ADMIN | 200 |
| GET | /api/students/{studentId} | ADMIN | 200 |
| PUT | /api/students/{studentId} | ADMIN | 200 |

## 5. Register Student

Method: POST

Endpoint: /api/auth/register

Access: Public

Description:

Creates a student account and its associated student
profile. Returns an authentication response containing
a JWT access token.

Request Body:

{
    "email": "student@university.com",
    "password": "Student@123",
    "studentNumber": "STU001",
    "fullName": "Test Student",
    "department": "Computer Science",
    "academicLevel": 3
}

Business Rules:

- Email must be valid and unique.
- Student number must be unique.
- Password must contain at least 8 characters.
- Password must not exceed 72 UTF-8 bytes.
- Academic level must be greater than zero.
- Registered accounts receive the STUDENT role.
- Passwords must be hashed before persistence.
- Account and profile creation occur in a transaction.

Response Status Codes:

- 201 Created
- 400 Bad Request
- 409 Conflict
- 500 Internal Server Error

## 6. User Login

Method: POST

Endpoint: /api/auth/login

Access: Public

Description:

Authenticates an existing user and returns a JWT
access token.

Request Body:

{
    "email": "student@university.com",
    "password": "Student@123"
}

Example Response:

{
    "accessToken": "<generated-jwt>",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
        "id": 1,
        "email": "student@university.com",
        "role": "STUDENT",
        "createdAt": "2026-12-04T12:00:00Z"
    }
}

Response Status Codes:

- 200 OK
- 400 Bad Request
- 401 Unauthorized
- 500 Internal Server Error

## 7. Get My Profile

Method: GET

Endpoint: /api/students/me

Required Role: STUDENT

Description:

Returns the authenticated student's own profile.

The user identity is extracted from the verified JWT.

Example Response:

{
    "id": 1,
    "userId": 1,
    "studentNumber": "STU001",
    "fullName": "Test Student",
    "department": "Computer Science",
    "academicLevel": 3
}

Response Status Codes:

- 200 OK
- 401 Unauthorized
- 403 Forbidden
- 404 Not Found

## 8. Update My Profile

Method: PUT

Endpoint: /api/students/me

Required Role: STUDENT

Description:

Allows a student to update their full name.

Department and academic level must remain unchanged.

Request Body:

{
    "fullName": "Updated Student",
    "department": "Computer Science",
    "academicLevel": 3
}

Business Rules:

- Students can only modify their own profiles.
- Students cannot change their department.
- Students cannot change their academic level.
- Student numbers cannot be modified through this API.

Response Status Codes:

- 200 OK
- 400 Bad Request
- 401 Unauthorized
- 403 Forbidden
- 404 Not Found

## 9. Get All Students

Method: GET

Endpoint: /api/students

Required Role: ADMIN

Description:

Returns a list of student profiles.

Response Status Codes:

- 200 OK
- 401 Unauthorized
- 403 Forbidden

## 10. Get Student By ID

Method: GET

Endpoint: /api/students/{studentId}

Required Role: ADMIN

Description:

Returns a specific student profile using its profile ID.

Path Parameter:

studentId: Long

Example:

    GET /api/students/1

Response Status Codes:

- 200 OK
- 400 Bad Request
- 401 Unauthorized
- 403 Forbidden
- 404 Not Found

## 11. Update Student Profile

Method: PUT

Endpoint: /api/students/{studentId}

Required Role: ADMIN

Description:

Allows administrators to modify a student's full name,
department, and academic level.

Request Body:

{
    "fullName": "Updated Student",
    "department": "Information Systems",
    "academicLevel": 4
}

Business Rules:

- Only administrators can perform this operation.
- The student profile must exist.
- Academic level must remain positive.
- Required fields cannot be empty.

Response Status Codes:

- 200 OK
- 400 Bad Request
- 401 Unauthorized
- 403 Forbidden
- 404 Not Found

## 12. Request Validation

| Field | Validation |
|---|---|
| email | Valid email, required, maximum 150 characters |
| password | Required, registration minimum 8 characters |
| studentNumber | Required, maximum 30 characters |
| fullName | Required, maximum 120 characters |
| department | Required, maximum 100 characters |
| academicLevel | Required, positive integer |

The registration password is additionally limited
to 72 UTF-8 bytes by the business layer.

## 13. Standard Error Response

Example:

{
    "timestamp": "2026-12-04T12:00:00Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "path": "/api/auth/register",
    "fieldErrors": {
        "email": "Invalid email address"
    }
}

The example illustrates the response structure.
Actual validation messages depend on the configured
validation annotations.

## 14. HTTP Status Codes

| Code | Description |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 400 | Invalid request |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Resource not found |
| 405 | HTTP method not supported |
| 409 | Duplicate resource or data conflict |
| 500 | Unexpected server error |
| 503 | Downstream service unavailable at Gateway |

## 15. Security Rules

- Registration and login are public.
- Student profile endpoints require STUDENT authority.
- Administrative endpoints require ADMIN authority.
- JWT signatures and expiration are validated.
- JWT issuer is validated.
- Password hashes are never returned in responses.
- Public registration cannot assign the ADMIN role.

## 16. Swagger Documentation

Swagger UI:

    http://localhost:8081/swagger-ui.html

OpenAPI Specification:

    http://localhost:8081/v3/api-docs

## 17. Postman Collection

Location:

    docs/api/postman/

The collection includes positive and negative API
test scenarios and JWT authentication.

Actual credentials and generated tokens must not
be included in committed environment files.