# Course Service Database

## 1. Database Information

- DBMS: PostgreSQL 18.7
- Database: course_db
- Test Database: course_test_db
- Database User: course_user
- ORM: Hibernate / Spring Data JPA
- Schema: public

## 2. Courses Table

| Column | Data Type | Constraints |
|--------|-----------|-------------|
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

- course_code must be unique.
- credit_hours > 0.
- capacity > 0.
- seats_taken >= 0.
- seats_taken <= capacity.

## 4. Calculated Values

availableSeats = capacity - seatsTaken

available = seatsTaken < capacity

These values are calculated by the application
and are not stored as separate database columns.

## 5. Transaction Management

Course creation, updates, deletion, seat reservation
and seat release use database transactions.

Pessimistic write locking protects concurrent
seat reservation operations.

## 6. Database Isolation

The Course Service owns its database.

Other microservices must not access course_db directly.

Cross-service communication must use service APIs.

Enrollment Service integration is pending.

## 7. Database Configuration

Local connection:

jdbc:postgresql://localhost:5432/course_db

Docker connection:

jdbc:postgresql://host.docker.internal:5432/course_db

Database credentials are supplied through
environment variables.

## 8. Testing

Integration tests use course_test_db.

Hibernate create-drop is enabled for the test profile.

The default application profile uses ddl-auto: update.

The test database must remain separate from
the application database.