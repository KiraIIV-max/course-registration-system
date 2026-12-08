# Auth Service - Database Documentation

## 1. Overview

The Auth Service uses PostgreSQL as its relational
database management system.

It follows the database-per-service architecture
principle.

Database name: auth_db

Database owner: auth_user

Database engine: PostgreSQL 18.7

Default schema: public

ORM: Hibernate

Persistence framework: Spring Data JPA

## 2. Database Responsibilities

The database stores:

- User accounts.
- Hashed passwords.
- User roles.
- Account creation timestamps.
- Student profile information.

## 3. Tables

The Auth Service contains two main tables:

- users
- student_profiles

## 4. Table: users

Purpose:

Stores authentication credentials and user roles.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| email | VARCHAR(150) | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| role | VARCHAR(20) | NOT NULL, CHECK |
| created_at | TIMESTAMP(6) WITH TIME ZONE | NOT NULL |

### Primary Key

id

### Unique Constraint

email

### Role Constraint

Allowed values:

- ADMIN
- STUDENT

### Security

Passwords are hashed using BCrypt before being stored.

Plain-text passwords must never be persisted.

## 5. Table: student_profiles

Purpose:

Stores academic and personal information associated
with student accounts.

| Column | Data Type | Constraints |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| user_id | BIGINT | Foreign Key, UNIQUE, NOT NULL |
| student_number | VARCHAR(30) | UNIQUE, NOT NULL |
| full_name | VARCHAR(120) | NOT NULL |
| department | VARCHAR(100) | NOT NULL |
| academic_level | INTEGER | NOT NULL, CHECK > 0 |

### Primary Key

id

### Foreign Key

student_profiles.user_id references users.id.

### Unique Constraints

- user_id
- student_number

### Check Constraint

academic_level > 0

## 6. Entity Relationship

User to StudentProfile:

One-to-One relationship.

A User may have zero or one StudentProfile.

A StudentProfile must reference exactly one User.

The registration workflow creates one profile for
each newly registered STUDENT.

Administrator initialization does not create a
StudentProfile.

The database foreign key and unique constraint
enforce the structural relationship.

The STUDENT role requirement is enforced by the
application registration workflow, not by a
cross-table database constraint.

## 7. JPA Entity Mapping

User entity:

- @Entity
- @Table
- @Id
- @GeneratedValue
- @Column
- @Enumerated
- @PrePersist

StudentProfile entity:

- @Entity
- @Table
- @Id
- @GeneratedValue
- @OneToOne
- @JoinColumn
- Database check constraint

StudentProfile is the owning side of the relationship
through the user_id foreign key.

The relationship uses lazy loading.

## 8. Repository Layer

### UserRepository

Extends JpaRepository.

Responsibilities:

- Retrieve users by email.
- Check whether an email already exists.
- Save user accounts.

### StudentProfileRepository

Extends JpaRepository.

Responsibilities:

- Retrieve student profiles.
- Retrieve profiles by user ID.
- Retrieve profiles by student number.
- Check student number uniqueness.
- Save student profile information.

## 9. Data Integrity

The service enforces integrity at multiple levels.

### Request Validation

Validates required fields and input formats.

### Service Layer

Enforces business rules before persistence.

### Database Layer

Enforces:

- Primary keys.
- Foreign keys.
- Unique constraints.
- NOT NULL constraints.
- Check constraints.

## 10. Transaction Management

Student registration is transactional.

User account creation and student profile creation
belong to the same transaction.

If an operation fails and the transaction is rolled
back, partial registration data should not remain.

Transaction management is implemented using
Spring's @Transactional annotation.

## 11. Database Setup

Create the development database:

    CREATE DATABASE auth_db OWNER auth_user;

Create the testing database:

    CREATE DATABASE auth_test_db OWNER auth_user;

The auth_user role must exist before executing these
statements.

## 12. Database Connection

Local development:

    jdbc:postgresql://localhost:5432/auth_db

Docker deployment:

    jdbc:postgresql://host.docker.internal:5432/auth_db

Integration testing:

    jdbc:postgresql://localhost:5432/auth_test_db

Database credentials are supplied using environment
variables.

## 13. Schema Management

Development database:

    spring.jpa.hibernate.ddl-auto=update

Integration testing database:

    spring.jpa.hibernate.ddl-auto=create-drop

The create-drop configuration must never be used
against the development or production database.

Production deployments should use controlled
database migrations.

## 14. Database Isolation

Other microservices must not directly access
the Auth Service database.

Student identifiers may be referenced logically
by other microservices.

Cross-service communication should use service APIs.

Physical foreign keys are limited to tables owned
by the same service.

## 15. Database Security

- Dedicated database user.
- Environment-based credentials.
- BCrypt password hashing.
- No plain-text password persistence.
- No database credentials committed to GitHub.
- Separate development and testing databases.

## 16. Verified Database Status

- PostgreSQL connection established successfully.
- Hibernate entity mappings initialized successfully.
- Development database schema created.
- Integration testing database configured.
- Database connection from Docker verified.
- All 12 integration tests passed.

## 17. Future Improvements

- Versioned database migrations.
- Production database backups.
- Stronger database credential management.
- Database monitoring.
- Automated database provisioning.