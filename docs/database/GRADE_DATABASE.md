# Grade Service Database Documentation

## 1. Database Information

| Property | Value |
|---|---|
| DBMS | PostgreSQL 18.7 |
| Database | grade_db |
| Test Database | grade_test_db |
| Database User | grade_user |
| Port | 5432 |
| Schema | public |
| ORM | Spring Data JPA / Hibernate |

## 2. Grades Table

Table name: grades

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, generated identity |
| enrollment_id | BIGINT | NOT NULL, UNIQUE |
| student_id | BIGINT | NOT NULL |
| course_id | BIGINT | NOT NULL |
| score | NUMERIC(5,2) | NOT NULL, 0 to 100 |
| created_at | Timestamp with time zone | NOT NULL |
| updated_at | Timestamp with time zone | NOT NULL |
| version | BIGINT | Optimistic locking version |

The table definition represents the implemented JPA model.

The exact Hibernate-generated physical schema should
be inspected using PostgreSQL.

## 3. Primary Key

grades.id

The primary key uniquely identifies a grade.

## 4. Unique Constraint

Constraint name:

uk_grade_enrollment

Constraint:

```sql
UNIQUE (enrollment_id)
```

Each enrollment may have at most one grade record.

The database constraint protects against concurrent
duplicate grade creation.

## 5. Check Constraint

The Grade entity declares the following score constraint:

```sql
CHECK (score >= 0 AND score <= 100)
```

Score range and decimal precision are also validated
by request DTOs, service logic and entity methods.

## 6. Logical Relationships

| Grade Attribute | Target Service | Target Entity |
|---|---|---|
| enrollment_id | Enrollment | Enrollment |
| student_id | Auth | StudentProfile |
| course_id | Course | Course |

These references cross independent service databases.

They are not physical foreign keys.

## 7. Cardinality

- One student may have zero or many grades.
- One course may have zero or many grades.
- One enrollment may have zero or one grade.
- Each grade stores one enrollment identifier.
- Each grade stores one student identifier.
- Each grade stores one course identifier.

A confirmed enrollment must exist when creating a grade.

An existing grade may remain after the enrollment
record is removed by withdrawal.

Therefore, the current implementation does not enforce
permanent referential integrity across databases.

## 8. Immutable Attributes

The following attributes cannot be updated through
the current grade update operation:

- enrollment_id
- student_id
- course_id
- created_at

The numeric score can be updated.

updated_at records the modification timestamp.

## 9. Optimistic Locking

The version field is managed using JPA @Version.

Optimistic locking detects conflicting updates
to the same grade record.

Concurrent modification conflicts are mapped
to HTTP 409 Conflict.

## 10. Transaction Management

Grade creation verifies the enrollment through
Enrollment Service before opening the local
write transaction.

TransactionTemplate manages the local creation transaction.

Grade updates and deletion use @Transactional.

Duplicate prevention uses:

- Repository existence checks.
- Database unique constraint.
- Local transaction management.

The system does not provide a distributed ACID
transaction across service databases.

## 11. Database Configuration

Local URL:

```text
jdbc:postgresql://localhost:5432/grade_db
```

Docker URL:

```text
jdbc:postgresql://host.docker.internal:5432/grade_db
```

Test URL:

```text
jdbc:postgresql://localhost:5432/grade_test_db
```

Credentials are provided through environment variables.

## 12. Schema Management

Development profile:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Test profile:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

The create-drop configuration must only be used
with the isolated test database.

Production migration management remains pending.

## 13. Inspection Queries

List all grades:

```sql
SELECT *
FROM grades
ORDER BY id;
```

Find grades by student:

```sql
SELECT *
FROM grades
WHERE student_id = 5;
```

Find grades by course:

```sql
SELECT *
FROM grades
WHERE course_id = 20;
```

Find a grade by enrollment:

```sql
SELECT *
FROM grades
WHERE enrollment_id = 15;
```

Check duplicate grade records:

```sql
SELECT enrollment_id, COUNT(*)
FROM grades
GROUP BY enrollment_id
HAVING COUNT(*) > 1;
```

Expected result: zero rows.

Check invalid scores:

```sql
SELECT *
FROM grades
WHERE score < 0 OR score > 100;
```

Expected result: zero rows.

Calculate average course score:

```sql
SELECT
    course_id,
    AVG(score) AS average_score
FROM grades
GROUP BY course_id;
```

This query is a database inspection example,
not an implemented GPA feature.

## 14. Database Security

- Grade Service uses an independent database role.
- Database credentials are externalized.
- Public database access is revoked.
- Test and development databases are separated.
- Other service databases are accessed through APIs.
- The actual .env file is excluded from Git.

## 15. Verification

Verified on December 7, 2026:

- grade_db connection successful.
- grade_test_db connection successful.
- PostgreSQL version 18.7.
- Hibernate initialization successful.
- Dockerized service health UP.
- All 52 selected automated tests passed.

## 16. Known Limitations

- Cross-service references do not use physical foreign keys.
- Grades may remain after enrollment withdrawal.
- Distributed transaction coordination is not implemented.
- Academic history retention rules require final approval.
- Production database migrations remain pending.

## 17. Related Documentation

- [Grade API](../api/GRADE_API.md)
- [Auth Database](AUTH_DATABASE.md)
- [Course Database](COURSE_DATABASE.md)
- [Enrollment Database](ENROLLMENT_DATABASE.md)
- [Architecture](../architecture/ARCHITECTURE.md)
- [OCL Constraints](../OCL_CONSTRAINTS.md)
