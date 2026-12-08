# Course Service Database

## 1. Database Information

- DBMS: PostgreSQL 18.7
- Database: course_db
- Test Database: course_test_db
- Database User: course_user
- ORM: Hibernate / Spring Data JPA
- Schema: public

## 2. Courses Table

Table name: courses

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| course_code | VARCHAR(20) | Unique, Not Null |
| title | VARCHAR(150) | Not Null |
| description | TEXT | Nullable |
| credit_hours | INTEGER | Not Null, Positive |
| capacity | INTEGER | Not Null, Positive |
| seats_taken | INTEGER | Not Null |
| instructor_name | VARCHAR(120) | Nullable |
| semester | VARCHAR(30) | Nullable |

## 3. Database Constraints

The following rules are enforced through the database,
entity validation and service-layer business logic.

- course_code must be unique.
- credit_hours > 0.
- capacity > 0.
- seats_taken >= 0.
- seats_taken <= capacity.

## 4. Calculated Values

```text
availableSeats = capacity - seatsTaken

available = seatsTaken < capacity
```

These values are calculated by the application
and are not stored as separate database columns.

## 5. Course Seat Reservations Table

Table name: course_seat_reservations

This table stores seat reservation records and their states.

| Column | Data Type | Constraints |
|---|---|---|
| reservation_id | UUID | Primary Key, Not Null |
| course_id | BIGINT | Foreign Key, Not Null |
| status | VARCHAR(20) | Not Null |
| created_at | Timestamp with time zone | Not Null |
| released_at | Timestamp with time zone | Nullable |

The exact generated physical schema should be
verified in PostgreSQL when required.

## 6. Primary and Foreign Keys

### Courses

Primary Key:

```text
courses.id
```

### Course Seat Reservations

Primary Key:

```text
course_seat_reservations.reservation_id
```

Foreign Key:

```text
course_seat_reservations.course_id
    -> courses.id
```

The reservation identifier is immutable.

The associated course identifier is immutable.

## 7. Reservation States

| Status | Description |
|---|---|
| RESERVED | A seat has been reserved |
| RELEASED | The previously reserved seat has been released |

A new successful reservation creates a RESERVED record.

A successful release changes the existing record to RELEASED
and sets its release timestamp.

Released records are retained as reservation history.

A RELEASED reservation identifier cannot be reused.

## 8. Relationships and Cardinality

### Course to CourseSeatReservation

Relationship: One-to-Many.

- One course may have zero or many reservations.
- Each reservation belongs to exactly one course.
- This relationship uses a physical foreign key.

The JPA relationship is represented by:

```text
CourseSeatReservation -> Course

@ManyToOne(fetch = LAZY, optional = false)
```

### Enrollment to CourseSeatReservation

The Enrollment Service stores a unique reservation_id
that logically references CourseSeatReservation.

This relationship crosses independent databases.

No physical cross-database foreign key is used.

A pending enrollment may not have a matching reservation.

A released reservation may remain after the corresponding
enrollment record has been deleted.

## 9. Transaction Management

Course creation, updates, deletion, seat reservation
and seat release use database transactions.

Pessimistic write locking protects concurrent changes
to the same course.

### Reservation Transaction

1. Validate course and reservation identifiers.
2. Lock the course record.
3. Check whether the reservation identifier already exists.
4. Validate reservation ownership and state.
5. Validate available capacity for a new reservation.
6. Create the reservation record.
7. Increase occupied seats.
8. Commit the transaction.

A repeated RESERVED reservation does not increase
occupied seats again.

### Release Transaction

1. Validate identifiers.
2. Lock the course record.
3. Retrieve and validate the reservation.
4. Return successfully if it was already released.
5. Mark the reservation as RELEASED.
6. Decrease occupied seats.
7. Commit the transaction.

## 10. Course Deletion Protection

A course may be deleted only when:

- Occupied seats equal zero.
- No reservation history exists.

Courses with occupied seats are rejected with HTTP 400.

Courses with reservation history are rejected with HTTP 409.

This rule preserves reservation history and prevents
foreign-key constraint violations.

## 11. Database Isolation

The Course Service owns its database.

Other microservices must not access course_db directly.

Cross-service communication uses service APIs.

The Enrollment Service communicates with Course Service
through internal reservation and release APIs.

The system follows a database-per-service architecture.

## 12. Database Configuration

Local connection:

```text
jdbc:postgresql://localhost:5432/course_db
```

Docker connection:

```text
jdbc:postgresql://host.docker.internal:5432/course_db
```

Test connection:

```text
jdbc:postgresql://localhost:5432/course_test_db
```

Database credentials are supplied through environment variables.

The root .env file must remain excluded from Git.

## 13. Useful Inspection Queries

List all courses:

```sql
SELECT *
FROM courses
ORDER BY id;
```

List reservation history:

```sql
SELECT *
FROM course_seat_reservations
ORDER BY created_at;
```

Find reservations belonging to a course:

```sql
SELECT *
FROM course_seat_reservations
WHERE course_id = 10;
```

List active reservations:

```sql
SELECT *
FROM course_seat_reservations
WHERE status = 'RESERVED';
```

List released reservations:

```sql
SELECT *
FROM course_seat_reservations
WHERE status = 'RELEASED';
```

Check course capacity violations:

```sql
SELECT *
FROM courses
WHERE seats_taken < 0
   OR seats_taken > capacity
   OR capacity <= 0;
```

Expected result: zero rows.

Compare occupied seats with recorded active reservations:

```sql
SELECT
    c.id,
    c.course_code,
    c.seats_taken,
    COUNT(r.reservation_id) AS active_reservations
FROM courses c
LEFT JOIN course_seat_reservations r
    ON r.course_id = c.id
   AND r.status = 'RESERVED'
GROUP BY
    c.id,
    c.course_code,
    c.seats_taken
HAVING c.seats_taken <> COUNT(r.reservation_id);
```

This query is a diagnostic check.

Differences require investigation because legacy internal
seat operations or historical test data may exist.

Records must not be modified manually without understanding
their corresponding enrollment and reservation states.

## 14. Testing

Integration tests use course_test_db.

Hibernate create-drop is enabled for the test profile.

The default application profile uses ddl-auto: update.

The test database must remain separate from the application
database.

Latest verified automated test results:

| Test Class | Passed |
|---|---:|
| CourseServiceTest | 21 |
| CourseIntegrationTest | 12 |
| CourseSearchIntegrationTest | 12 |
| CourseReservationIntegrationTest | 19 |
| Total | 64 |

Failures: 0

Errors: 0

Skipped: 0

## 15. Known Limitations

- Released reservations are retained indefinitely.
- Courses with reservation history cannot be hard deleted.
- Automatic cross-service reconciliation is not implemented.
- Local transactions do not provide distributed atomicity.
- Production database migrations remain pending.

## 16. Related Documentation

- [Course API](../api/COURSE_API.md)
- [Enrollment Database](ENROLLMENT_DATABASE.md)
- [Enrollment API](../api/ENROLLMENT_API.md)
- [Architecture](../architecture/ARCHITECTURE.md)
- [OCL Constraints](../OCL_CONSTRAINTS.md)
