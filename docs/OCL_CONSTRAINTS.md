# Course Registration System - OCL Constraints

## 1. Introduction

Object Constraint Language (OCL) is used to describe
formal business rules and consistency constraints
that cannot be fully expressed using UML diagrams.

OCL constraints complement UML models and help
ensure that the implementation satisfies the
specified business requirements.

## 2. Constraint Types

### Invariant

A condition that must remain true for valid
instances of a class.

### Precondition

A condition that must hold before an operation
is executed.

### Postcondition

A condition that must hold after an operation
completes successfully.

## 3. Auth Service Constraints

### AUTH-01: Unique User Email

Type: Invariant

Context: User

Business Rule:

Every user must have a unique email address.

Implementation:

- UserRepository.existsByEmail()
- Database UNIQUE constraint
- Email normalization
- DuplicateResourceException

### AUTH-02: Unique Student Number

Type: Invariant

Context: StudentProfile

Business Rule:

Every student profile must have a unique student
number.

Implementation:

- StudentProfileRepository.existsByStudentNumber()
- Database UNIQUE constraint
- DuplicateResourceException

### AUTH-03: Positive Academic Level

Type: Invariant

Context: StudentProfile

Business Rule:

A student's academic level must be greater than zero.

Implementation:

- @Positive validation
- @NotNull validation
- Database CHECK constraint

### AUTH-04: Registered Student Role

Type: Postcondition

Context: AuthService.register()

Business Rule:

Every account created through public registration
must have the STUDENT role.

Implementation:

- AuthService registration logic
- Role.STUDENT
- Registration request does not accept a role field

### AUTH-05: Student Registration Requirements

Type: Precondition

Context: AuthService.register()

Business Rule:

Registration requires a valid email, an available
student number, a valid password, and valid
student profile information.

Implementation:

- Request DTO validation
- AuthService business validation
- Repository uniqueness checks

### AUTH-06: Student Profile Creation

Type: Postcondition

Context: AuthService.register()

Business Rule:

A successful student registration must create
a user account and an associated student profile.

Implementation:

- UserRepository.save()
- StudentProfileRepository.saveAndFlush()
- @Transactional

### AUTH-07: Preserve Student Department

Type: Postcondition

Context: StudentService.updateMyProfile()

Business Rule:

A student updating their own profile must not
change their department.

Implementation:

- Department comparison
- ForbiddenOperationException

### AUTH-08: Preserve Student Academic Level

Type: Postcondition

Context: StudentService.updateMyProfile()

Business Rule:

A student updating their own profile must not
change their academic level.

Implementation:

- Academic level comparison
- ForbiddenOperationException

### AUTH-09: Administrator Authorization

Type: Precondition

Context: Administrative Student Operations

Business Rule:

Only authenticated administrators are allowed
to retrieve all students or modify another
student's academic information.

Implementation:

- Spring Security
- JWT role claim
- ROLE_ADMIN authority
- @PreAuthorize

### AUTH-10: Password Requirements

Type: Precondition

Context: AuthService.register()

Business Rule:

The registration password must contain at least
8 characters and must not exceed 72 UTF-8 bytes.

Implementation:

- @NotBlank
- @Size
- AuthService password validation
- BusinessRuleException

## 4. Constraint Traceability

| ID | Type | Enforcement Layer |
|---|---|---|
| AUTH-01 | Invariant | Service and Database |
| AUTH-02 | Invariant | Service and Database |
| AUTH-03 | Invariant | Validation and Database |
| AUTH-04 | Postcondition | Service |
| AUTH-05 | Precondition | Validation and Service |
| AUTH-06 | Postcondition | Service and Transaction |
| AUTH-07 | Postcondition | Service |
| AUTH-08 | Postcondition | Service |
| AUTH-09 | Precondition | Security |
| AUTH-10 | Precondition | Validation and Service |

## 5. Verification

The Auth Service includes unit and integration
tests covering registration, authentication,
authorization, input validation, and business
rule enforcement.

Verified automated test results:

- Unit tests: 16 passed.
- Integration tests: 12 passed.
- Total: 28 passed.
- Failures: 0.
- Errors: 0.

## 6. Formal OCL Expressions

Formal OCL expressions must be written and reviewed
against the final UML Class Diagram.

Class names, attributes, association roles,
operation parameters, and return types must
match the final model.

This document currently provides business rule
definitions and implementation traceability.

The formal OCL expressions remain subject to
team completion and review.

## 7. Other Microservices

Additional constraints will be documented for:

- Course Service.
- Enrollment Service.
- Grade Service.

Each constraint must be linked to its corresponding
business requirement, UML model, implementation,
and verification scenario.
---

# Course Service OCL Constraints

## 1. Unique Course Code

Every course must have a unique course code.

```ocl
context Course
inv UniqueCourseCode:
    Course.allInstances()->isUnique(c | c.courseCode)
```

Implementation:
- CourseService
- CourseRepository
- PostgreSQL UNIQUE constraint

## 2. Positive Credit Hours

Course credit hours must be greater than zero.

```ocl
context Course
inv PositiveCreditHours:
    self.creditHours > 0
```

Implementation:
- CreateCourseRequest
- UpdateCourseRequest
- CourseService
- Database CHECK constraint

## 3. Positive Course Capacity

Course capacity must be greater than zero.

```ocl
context Course
inv PositiveCapacity:
    self.capacity > 0
```

Implementation:
- DTO validation
- CourseService
- Database CHECK constraint

## 4. Valid Occupied Seats

Occupied seats must remain between zero
and the maximum course capacity.

```ocl
context Course
inv ValidOccupiedSeats:
    self.seatsTaken >= 0 and
    self.seatsTaken <= self.capacity
```

Implementation:
- CourseService
- Course entity
- Database CHECK constraint

## 5. Available Seats Calculation

Available seats must equal course capacity
minus occupied seats.

```ocl
context Course
inv CorrectAvailableSeats:
    self.getAvailableSeats() =
        self.capacity - self.seatsTaken
```

Implementation:
- Course.getAvailableSeats()

## 6. Course Availability

A course is available when occupied seats
are less than its maximum capacity.

```ocl
context Course
inv CorrectAvailability:
    self.isAvailable() =
        (self.seatsTaken < self.capacity)
```

Implementation:
- Course.isAvailable()

## 7. Seat Reservation Contract

Preconditions:

- The course must exist.
- At least one seat must be available.

Postconditions:

- Occupied seats increase by one.
- Available seats decrease by one.
- Capacity remains unchanged.

Implementation:
- CourseService.reserveSeat()
- CourseRepository.findByIdForUpdate()
- Transaction management
- Pessimistic write locking

## 8. Seat Release Contract

Preconditions:

- The course must exist.
- Occupied seats must be greater than zero.

Postconditions:

- Occupied seats decrease by one.
- Available seats increase by one.
- Capacity remains unchanged.

Implementation:
- CourseService.releaseSeat()
- Transaction management
- Pessimistic write locking

## 9. Course Deletion Contract

Preconditions:

- The course must exist.
- Occupied seats must equal zero.

Postcondition:

- The course no longer exists in the database.

Implementation:
- CourseService.deleteCourse()

## 10. Course Capacity Update Contract

Preconditions:

- The course must exist.
- New capacity must be greater than zero.
- New capacity must not be less than occupied seats.

Postconditions:

- Capacity equals the requested capacity.
- Occupied seats remain unchanged.

Implementation:
- CourseService.updateCourse()

## 11. Verification Summary

| Business Rule | Implementation | Status |
|---------------|----------------|--------|
| Unique course code | Service and Database | Implemented |
| Positive credit hours | Validation and Database | Implemented |
| Positive capacity | Validation and Database | Implemented |
| Valid occupied seats | Service and Database | Implemented |
| Available seats calculation | Entity | Implemented |
| Course availability | Entity | Implemented |
| Prevent overbooking | Pessimistic locking | Tested |
| Seat reservation | Service | Tested |
| Seat release | Service | Tested |
| Course deletion protection | Service | Tested |
| Capacity update protection | Service | Tested |

## 12. Testing Summary

- Unit Tests: 20 passed
- Core Integration Tests: 12 passed
- Search Integration Tests: 12 passed
- Total: 44 passed
- Failures: 0
- Errors: 0

OCL constraints describe the business rules.

These rules are enforced through Java validation,
service-layer logic, database constraints and
transaction management.

Formal operation contracts must be aligned with
the final UML class diagram.

Enrollment Service integration remains pending.

---
