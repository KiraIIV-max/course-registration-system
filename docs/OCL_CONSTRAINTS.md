# Course Registration System - OCL Constraints

## 1. Introduction

Object Constraint Language (OCL) describes formal business
rules and consistency constraints that cannot be fully
expressed using UML diagrams alone.

The implemented business rules are enforced through
Java validation, service-layer logic, database constraints,
security and transaction management.

Formal expressions must be aligned with the final UML model.

## 2. Constraint Types

### Invariant

A condition that must remain true for valid instances
of a class.

### Precondition

A condition that must hold before an operation
is executed successfully.

### Postcondition

A condition that must hold after an operation
completes successfully.

## 3. Auth Service Constraints

### AUTH-01: Unique User Email

Type: Invariant

Context: User

Every user must have a unique normalized email address.

Implementation:

- UserRepository.existsByEmail()
- Database UNIQUE constraint
- Email normalization
- DuplicateResourceException

### AUTH-02: Unique Student Number

Type: Invariant

Context: StudentProfile

Every student profile must have a unique student number.

Implementation:

- StudentProfileRepository.existsByStudentNumber()
- Database UNIQUE constraint
- DuplicateResourceException

### AUTH-03: Positive Academic Level

Type: Invariant

Context: StudentProfile

A student's academic level must be greater than zero.

Implementation:

- @Positive
- @NotNull
- Database CHECK constraint

### AUTH-04: Registered Student Role

Type: Postcondition

Context: AuthService.register()

Every account created through public registration
must have the STUDENT role.

Implementation:

- AuthService registration logic
- Role.STUDENT
- Registration request does not accept a role field

### AUTH-05: Student Registration Requirements

Type: Precondition

Context: AuthService.register()

Registration requires a valid email, an available
student number, a valid password and valid
student profile information.

Implementation:

- Request DTO validation
- AuthService business validation
- Repository uniqueness checks

### AUTH-06: Student Profile Creation

Type: Postcondition

Context: AuthService.register()

A successful student registration must create
a user account and its associated student profile.

Implementation:

- UserRepository.save()
- StudentProfileRepository.saveAndFlush()
- @Transactional

### AUTH-07: Preserve Student Department

Type: Postcondition

Context: StudentService.updateMyProfile()

Students updating their own profiles cannot change
their departments.

Implementation:

- Department comparison
- ForbiddenOperationException

### AUTH-08: Preserve Student Academic Level

Type: Postcondition

Context: StudentService.updateMyProfile()

Students updating their own profiles cannot change
their academic levels.

Implementation:

- Academic level comparison
- ForbiddenOperationException

### AUTH-09: Administrator Authorization

Type: Precondition

Context: Administrative Student Operations

Only authenticated administrators may retrieve all
students or modify another student's academic information.

Implementation:

- Spring Security
- JWT role claim
- ROLE_ADMIN authority
- @PreAuthorize

### AUTH-10: Password Requirements

Type: Precondition

Context: AuthService.register()

Registration passwords must contain at least
8 characters and must not exceed 72 UTF-8 bytes.

Implementation:

- @NotBlank
- @Size
- AuthService password validation
- BusinessRuleException

## 4. Auth Constraint Traceability

| ID | Type | Enforcement |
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

## 5. Course Service Constraints

### COURSE-01: Unique Course Code

Type: Invariant

Every course must have a unique course code.

```ocl
context Course
inv UniqueCourseCode:
    Course.allInstances()->isUnique(c | c.courseCode)
```

Implementation:

- CourseService
- CourseRepository
- Database UNIQUE constraint

### COURSE-02: Positive Credit Hours

Type: Invariant

```ocl
context Course
inv PositiveCreditHours:
    self.creditHours > 0
```

Implementation:

- CreateCourseRequest
- UpdateCourseRequest
- CourseService
- Database constraints

### COURSE-03: Positive Capacity

Type: Invariant

```ocl
context Course
inv PositiveCapacity:
    self.capacity > 0
```

Implementation:

- Request validation
- CourseService
- Database constraints

### COURSE-04: Valid Occupied Seats

Type: Invariant

```ocl
context Course
inv ValidOccupiedSeats:
    self.seatsTaken >= 0 and
    self.seatsTaken <= self.capacity
```

Implementation:

- Course entity
- CourseService
- CourseReservationService
- Database CHECK constraint
- Pessimistic write locking

### COURSE-05: Available Seats Calculation

Type: Invariant

```ocl
context Course
inv CorrectAvailableSeats:
    self.getAvailableSeats() =
        self.capacity - self.seatsTaken
```

Implementation:

- Course.getAvailableSeats()

### COURSE-06: Course Availability

Type: Invariant

```ocl
context Course
inv CorrectAvailability:
    self.isAvailable() =
        (self.seatsTaken < self.capacity)
```

Implementation:

- Course.isAvailable()

### COURSE-07: Seat Reservation Contract

Type: Precondition and Postcondition

Preconditions for a new reservation:

- Course must exist.
- At least one seat must be available.
- Reservation identifier must be valid.
- The reservation identifier must not belong to another course.
- The reservation identifier must not represent a released reservation.

Postconditions for a new successful reservation:

- Occupied seats increase by one.
- Available seats decrease by one.
- Capacity remains unchanged.
- A RESERVED reservation record exists.

A repeated RESERVED reservation must not increase
occupied seats again.

Implementation:

- CourseReservationService.reserveSeat()
- CourseSeatReservationRepository
- CourseRepository.findByIdForUpdate()
- Transaction management
- Pessimistic write locking

### COURSE-08: Seat Release Contract

Type: Precondition and Postcondition

Preconditions:

- Course must exist.
- Reservation must exist and belong to the course.
- Occupied seats must be positive for a new release.

Postconditions for the first successful release:

- Occupied seats decrease by one.
- Available seats increase by one.
- Capacity remains unchanged.
- Reservation status becomes RELEASED.
- Release timestamp is recorded.

A repeated release must not decrease occupied seats again.

Implementation:

- CourseReservationService.releaseSeat()
- CourseSeatReservation.release()
- Transaction management
- Pessimistic write locking

### COURSE-09: Course Deletion Contract

Type: Precondition and Postcondition

Preconditions:

- Course must exist.
- Occupied seats must equal zero.
- No reservation history may exist.

Postcondition:

- The course no longer exists in the database.

Implementation:

- CourseService.deleteCourse()
- CourseSeatReservationRepository.existsByCourse_Id()
- Pessimistic write locking
- Foreign-key constraint

Expected rejection behavior:

- Occupied seats: HTTP 400.
- Reservation history: HTTP 409.

### COURSE-10: Capacity Update Contract

Type: Precondition and Postcondition

Preconditions:

- Course must exist.
- New capacity must be greater than zero.
- New capacity must not be below occupied seats.

Postconditions:

- Capacity equals the requested capacity.
- Occupied seats remain unchanged.

Implementation:

- CourseService.updateCourse()
- CourseCapacityException
- Transaction management

## 6. Course Reservation Constraints

### RES-01: Unique Reservation Identifier

Type: Invariant

Every reservation has a unique reservation identifier.

Implementation:

- CourseSeatReservation primary key
- UUID reservation identifier
- Database primary-key constraint

### RES-02: Reservation Ownership

Type: Invariant

Every reservation belongs to exactly one course.

Implementation:

- CourseSeatReservation.course
- @ManyToOne(optional = false)
- Non-null foreign key
- CourseReservationService ownership validation

### RES-03: Reservation State

Type: Invariant

Every reservation has one of the supported states:

- RESERVED
- RELEASED

Implementation:

- ReservationStatus enum
- Non-null status field

### RES-04: Released Reservation Protection

Type: Precondition

A RELEASED reservation identifier cannot be reused
to reserve another seat.

Implementation:

- CourseReservationService.reserveSeat()
- Reservation status validation
- HTTP 409 conflict

### RES-05: Idempotent Reservation

Type: Postcondition

Repeating a successful reservation for the same
course and reservation identifier does not increase
occupied seats again.

Implementation:

- Persistent reservation identifier
- Existing reservation lookup
- Pessimistic write locking
- CourseReservationService

### RES-06: Idempotent Release

Type: Postcondition

Repeating a successful release does not decrease
occupied seats again.

Implementation:

- ReservationStatus.RELEASED
- Existing reservation lookup
- CourseReservationService

### RES-07: Reservation History Preservation

Type: Postcondition

A successful seat release preserves the reservation
record with status RELEASED and its release timestamp.

Implementation:

- CourseSeatReservation.release()
- CourseSeatReservationRepository
- Course deletion protection

## 7. Enrollment Service Constraints

### ENR-01: Positive Student Identifier

Type: Invariant

Every enrollment references a positive student identifier.

Implementation:

- EnrollRequest validation
- EnrollmentService identity validation

### ENR-02: Positive Course Identifier

Type: Invariant

Every enrollment references a positive course identifier.

Implementation:

- EnrollRequest validation
- EnrollmentService.validateId()

### ENR-03: Unique Student-Course Enrollment

Type: Invariant

A student cannot have multiple enrollment records
for the same course.

Implementation:

- UNIQUE (student_id, course_id)
- EnrollmentRepository
- EnrollmentTransactionService
- Concurrent duplicate handling

### ENR-04: Unique Reservation Identifier

Type: Invariant

Each enrollment has a unique reservation identifier.

Implementation:

- Enrollment.reservationId
- UUID generation
- Database UNIQUE constraint

### ENR-05: Student Identity Validation

Type: Precondition

An enrollment or withdrawal request must reference
a valid student profile resolved through Auth Service.

Implementation:

- AuthClient.getMyProfile()
- AuthClient.getStudentById()
- EnrollmentService.resolveStudentId()

### ENR-06: Student Enrollment Ownership

Type: Precondition

A STUDENT may manage only their own enrollments.

Implementation:

- JWT role claim
- Auth Service student profile lookup
- EnrollmentService ownership checks
- HTTP 403 rejection

### ENR-07: Administrator Enrollment Management

Type: Precondition

An ADMIN must provide a valid target student identifier
when enrolling or withdrawing on behalf of a student.

Implementation:

- EnrollmentService.resolveStudentId()
- AuthClient.getStudentById()
- Identifier validation

### ENR-08: Successful Enrollment Confirmation

Type: Postcondition

After successful enrollment:

- The local enrollment status is ENROLLED.
- The corresponding seat reservation succeeded.
- The enrollment confirmation timestamp is recorded.
- The same student-course pair remains unique.

Implementation:

- CourseClient.reserveSeat()
- EnrollmentTransactionService.confirmEnrollment()
- Enrollment.confirmEnrollment()

### ENR-09: Idempotent Enrollment

Type: Postcondition

Repeating an already successful enrollment request
returns the existing enrollment without reserving
an additional seat.

Implementation:

- Existing enrollment lookup
- EnrollmentStatus.ENROLLED
- Stable reservation identifier

### ENR-10: Withdrawal Eligibility

Type: Precondition

The enrollment must exist and must not be PENDING.

An existing WITHDRAWING operation may be retried.

Implementation:

- EnrollmentTransactionService.startWithdrawal()
- EnrollmentStatus validation
- HTTP 404 and HTTP 409 responses

### ENR-11: Successful Withdrawal

Type: Postcondition

After a successful withdrawal:

- The corresponding seat has been released.
- The enrollment record no longer exists.
- The reservation history remains in Course Service.

Implementation:

- CourseClient.releaseSeat()
- EnrollmentTransactionService.completeWithdrawal()
- Local database transaction

### ENR-12: Confirmed Enrollment Timestamp

Type: Invariant

Confirmed and withdrawing enrollments must have
an enrollment confirmation timestamp.

Implementation:

- Enrollment.confirmEnrollment()
- Enrollment.startWithdrawal()
- Controlled state transitions

### ENR-13: Stable Reservation Identity

Type: Invariant

An enrollment's reservation identifier does not change
throughout its lifecycle.

Implementation:

- Immutable reservation field mapping
- UUID generation at enrollment creation
- Persistent retry mechanism

### ENR-14: Valid Enrollment Lifecycle

Type: Precondition and Postcondition

Supported state transitions:

PENDING -> ENROLLED -> WITHDRAWING -> Deleted

Retry operations may resume PENDING or WITHDRAWING
records using the existing reservation identifier.

Implementation:

- EnrollmentStatus enum
- Enrollment entity methods
- EnrollmentTransactionService
- EnrollmentService

## 8. Constraint Verification

| Business Rule | Enforcement | Verification |
|---|---|---|
| Unique user email | Auth Service and Database | Tested |
| Unique student number | Auth Service and Database | Tested |
| Positive academic level | Validation and Database | Tested |
| Registration role | AuthService | Tested |
| Student profile protection | Security and Service | Tested |
| Unique course code | Course Service and Database | Tested |
| Positive course capacity | Validation and Service | Tested |
| Valid occupied seats | Service and Database | Tested |
| Prevent concurrent overbooking | Pessimistic locking | Tested |
| Reservation idempotency | Reservation records | Tested |
| Release idempotency | Reservation status | Tested |
| Course deletion protection | CourseService | Tested |
| Preserve reservation history | Course Service | Tested |
| Duplicate enrollment prevention | Enrollment Service and Database | Tested |
| Student enrollment ownership | Security and Service | Tested |
| Enrollment retry | Enrollment Service | Tested |
| Successful seat release | Cross-service communication | Tested |
| Enrollment withdrawal | Enrollment Service | Tested |

## 9. Automated Testing Summary

| Service | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Auth Service | 28 | 0 | 0 | 0 |
| Course Service | 64 | 0 | 0 | 0 |
| Enrollment Service | 44 | 0 | 0 | 0 |
| Grade Service | 52 | 0 | 0 | 0 |
| Total | 188 | 0 | 0 | 0 |

These results represent the selected automated test suites.

Previous Enrollment end-to-end verification:

- Requests: 27
- Successful assertions: 65
- Failed assertions: 0
- Execution errors: 0

## 10. Distributed Consistency Limitations

Course and Enrollment services own independent databases.

Local transactions do not guarantee a distributed
ACID transaction across both services.

A failed communication attempt may leave an enrollment
in PENDING or WITHDRAWING state.

The reservation identifier is retained to support manual retry.

Automatic reconciliation and pending cancellation are
not currently implemented.

Constraints involving multiple services must distinguish
successful completed operations from temporary
intermediate processing states.

## 11. Formal OCL Review

The Course invariants include draft formal OCL expressions.

The remaining constraints currently provide business-rule
definitions and implementation traceability.

Formal expressions for Auth, Reservation, Enrollment
and Grade operations must be reviewed against the
final UML Class Diagram.

Class names, attributes, association roles, operation
parameters and return types must match the final model.

OCL expressions are not executed by a separate OCL engine
in the current implementation.

## 12. Remaining Constraints

Grade Service constraints have been implemented
and team review.

Expected constraint areas include:

- Valid grade range.
- Valid confirmed enrollment.
- Unique grade per enrollment, if approved.
- Authorized grade modification.
- GPA calculation, if approved.

## 13. Related Documentation

- [Course API](api/COURSE_API.md)
- [Course Database](database/COURSE_DATABASE.md)
- [Enrollment API](api/ENROLLMENT_API.md)
- [Enrollment Database](database/ENROLLMENT_DATABASE.md)
- [Auth API](api/AUTH_API.md)
- [Auth Database](database/AUTH_DATABASE.md)
- [Architecture](architecture/ARCHITECTURE.md)

## Grade Service Constraints

Formal expressions require alignment with the final UML model.

### GRADE-01: Valid Score

Type: Invariant.

```ocl
context Grade
inv ValidScore:
    self.score >= 0 and self.score <= 100
```

Enforced by request validation, GradeService, Grade and database CHECK.

### GRADE-02: Unique Grade per Enrollment

Type: Invariant.

```ocl
context Grade
inv UniqueEnrollmentGrade:
    Grade.allInstances()->isUnique(g | g.enrollmentId)
```

Enforced by repository checks and database UNIQUE constraint.

### GRADE-03: Positive Identifiers

Type: Invariant.

```ocl
context Grade
inv PositiveIdentifiers:
    self.enrollmentId > 0 and
    self.studentId > 0 and
    self.courseId > 0
```

Enforced by entity construction and service validation.

### GRADE-04: Confirmed Enrollment

Type: Precondition.

Grade creation requires an enrollment with ENROLLED status.

Enforced by EnrollmentClient and GradeService.

### GRADE-05: Administrator Authorization

Type: Precondition.

Only ADMIN users can create, update or delete grades.

Enforced by Spring Security and GradeService.

### GRADE-06: Student Ownership

Type: Precondition.

Students may retrieve only their own academic grades.

Enforced by AuthClient and ownership validation.

### GRADE-07: Preserve References

Type: Postcondition.

Updating a score preserves enrollmentId, studentId and courseId.

### GRADE-08: Successful Creation

Type: Postcondition.

The grade exists and its identifiers match the verified enrollment.

### GRADE-09: Successful Deletion

Type: Postcondition.

The grade no longer exists. Associated resources are not deleted.

### Verification

All 52 selected Grade Service automated tests passed.
The total verified backend test count is 188.

The formal OCL expressions are drafts, not OCL engine results.
Confirmed enrollment is validated at grade creation time.
