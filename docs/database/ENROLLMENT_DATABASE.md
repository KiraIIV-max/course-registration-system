# Enrollment Service Database Documentation

## Overview

The Enrollment Service uses an independent PostgreSQL
database following the database-per-service architecture.

The database stores enrollment records and their processing
states.

## Database Information

| Property | Value |
|---|---|
| DBMS | PostgreSQL |
| Database | enrollment_db |
| Test Database | enrollment_test_db |
| Database User | enrollment_user |
| Database Port | 5432 |
| ORM | Spring Data JPA / Hibernate |

## Table: enrollments

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, generated identity |
| student_id | BIGINT | NOT NULL |
| course_id | BIGINT | NOT NULL |
| reservation_id | UUID | NOT NULL, UNIQUE |
| status | VARCHAR(20) | NOT NULL |
| enrolled_at | Timestamp with time zone | Nullable |
| created_at | Timestamp with time zone | NOT NULL |
| version | BIGINT | JPA version field |

The exact physical schema is managed by Hibernate and
should be inspected in PostgreSQL when required.

## Primary Key

id

Uniquely identifies each enrollment record.

## Unique Constraints

### Student and Course

UNIQUE (student_id, course_id)

Prevents duplicate enrollment records for the same
student and course.

### Reservation Identifier

UNIQUE (reservation_id)

Identifies a single seat reservation operation.

## Logical Relationships

| Source Column | Target Service | Target Entity |
|---|---|---|
| student_id | Auth Service | StudentProfile |
| course_id | Course Service | Course |
| reservation_id | Course Service | CourseSeatReservation |

These are logical cross-service relationships.

They are not physical foreign keys because each microservice
owns its independent database.

## Cardinality

- One student can have zero or many enrollments.
- One course can have zero or many enrollments.
- Each enrollment references exactly one student identifier.
- Each enrollment references exactly one course identifier.
- Each enrollment has exactly one reservation identifier.
- A pending enrollment may not yet have a corresponding
  CourseSeatReservation record.
- A released CourseSeatReservation may remain after its
  enrollment record has been deleted.

## Enrollment States

### PENDING

- Enrollment record exists locally.
- Reservation confirmation is incomplete.
- enrolled_at is initially null.
- The reservation identifier is preserved for retries.

### ENROLLED

- Course seat reservation succeeded.
- Local enrollment confirmation succeeded.
- enrolled_at contains the confirmation timestamp.

### WITHDRAWING

- Withdrawal has started.
- Seat release or local deletion is incomplete.
- The same reservation identifier is used during retries.

After successful withdrawal, the enrollment record is deleted.

## Related Course Service Table

The Course Service owns the course_seat_reservations table.

| Column | Purpose |
|---|---|
| reservation_id | Reservation primary key |
| course_id | Physical foreign key to courses |
| status | RESERVED or RELEASED |
| created_at | Reservation creation timestamp |
| released_at | Reservation release timestamp |

This table preserves reservation history and supports
idempotent reservation and release operations.

## Transaction Management

Local database transactions are managed using:

- Spring @Transactional
- TransactionTemplate
- Pessimistic write locking
- JPA @Version
- Database unique constraints

Enrollment creation is committed before the remote
reservation operation.

The existing enrollment record is locked while the
reservation operation is processed and locally confirmed.

Withdrawal state is persisted before the remote seat
release operation.

The enrollment record is removed only after successful
seat release.

## Data Consistency

The service uses persistent processing states and unique
reservation identifiers to support safe retries.

The Course Service prevents repeated requests from reserving
or releasing the same seat more than once.

This design does not implement a distributed ACID transaction.

Consistency across services may temporarily be incomplete
following communication failures.

Recovery currently requires manual retry.

## Database Connection

Local connection URL:

```text
jdbc:postgresql://localhost:5432/enrollment_db
```

Docker connection URL:

```text
jdbc:postgresql://host.docker.internal:5432/enrollment_db
```

Test connection URL:

```text
jdbc:postgresql://localhost:5432/enrollment_test_db
```

Credentials are supplied through environment variables.

## Useful Inspection Queries

List all enrollment records:

```sql
SELECT *
FROM enrollments
ORDER BY id;
```

Find enrollments for a student:

```sql
SELECT *
FROM enrollments
WHERE student_id = 5;
```

Find enrollments for a course:

```sql
SELECT *
FROM enrollments
WHERE course_id = 10;
```

Find incomplete operations:

```sql
SELECT *
FROM enrollments
WHERE status IN ('PENDING', 'WITHDRAWING');
```

Count enrollments by state:

```sql
SELECT status, COUNT(*) AS total
FROM enrollments
GROUP BY status;
```

Check for duplicate student-course combinations:

```sql
SELECT student_id, course_id, COUNT(*)
FROM enrollments
GROUP BY student_id, course_id
HAVING COUNT(*) > 1;
```

The expected result is zero rows.

## Database Security

- The Enrollment Service has its own database user.
- Database credentials are not stored in source code.
- The production and test databases are separate.
- The root .env file is excluded from Git.
- Cross-service data access is performed through APIs.

## Known Limitations

- Pending records may remain after failed enrollment attempts.
- Pending enrollment cancellation is not implemented.
- Automatic reconciliation is not implemented.
- Manual database deletion is not a safe recovery mechanism
  because a corresponding remote reservation may exist.
- Reservation history is preserved by the Course Service.

## Related Documentation

- [Enrollment API](../api/ENROLLMENT_API.md)
- [Course Database](COURSE_DATABASE.md)
- [Auth Database](AUTH_DATABASE.md)
- [Architecture](../architecture/ARCHITECTURE.md)
- [OCL Constraints](../OCL_CONSTRAINTS.md)
