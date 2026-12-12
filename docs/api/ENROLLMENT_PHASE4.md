# Enrollment phase 4

All paths use gateway http://localhost:8090 and a bearer token.

| Method | Path | Role | Success |
|---|---|---|---|
| POST | /api/enrollments | STUDENT | 200, REQUESTED (no seat) |
| POST | /api/enrollments | ADMIN | 200, ENROLLED (direct registration) |
| GET | /api/enrollments/requests | ADMIN | 200, list of REQUESTED |
| POST | /api/enrollments/{id}/approve | ADMIN | 200, ENROLLED |
| POST | /api/enrollments/{id}/reject | ADMIN | 200, REJECTED |
| DELETE | /api/enrollments/withdraw?courseId=... | STUDENT | 204, cancel request or withdraw confirmed enrollment |
| DELETE | /api/enrollments/withdraw?courseId=...&studentId=... | ADMIN | 204 |

Student POST body: {"courseId": 1}. Admin POST body: {"studentId": 1, "courseId": 1}.
Approval/rejection have no body. Existing read endpoints are preserved. A student resubmits a rejected request with POST. PENDING is an internal seat-reservation recovery state, not an unapproved request.

Rules: maximum 18 credits per semester; semester comparison ignores case and surrounding spaces, missing semesters share one bucket. REQUESTED and REJECTED do not count toward the limit; ENROLLED, PENDING and WITHDRAWING count conservatively. Rules are validated at request and approval/direct registration. A timetable is optional and represents one weekly class. Same-semester, same-day overlapping intervals are forbidden; adjacent intervals are allowed. Registration start inclusive, end exclusive, Cairo timezone, no configured period means open. Capacity is checked by Course Service. An already issued reservation can be retried after the window closes. Existing PENDING records are resumed with the same UUID rather than treated as new requests. New course reservations enforce the window under the course row lock. Credits and semester cannot change after a course has reservation history.

Known limits: mutation methods serialize within one Enrollment Service instance, not across replicas. Course metadata reads and remote reservations are not one distributed transaction; administrators should not edit schedules/semester/credits during ongoing approvals. Failed or ambiguous remote reservations leave PENDING records for retry; automatic reconciliation is not implemented. Old JWTs are not revoked globally; Enrollment checks current administrator existence and active student state through Auth Service. An existing pending reservation may need recovery before withdrawal. Grades count only confirmed enrollments at creation, as before. This change intentionally alters student POST behavior; update existing tests and frontend integration accordingly.

## Upgrade
Run the migration against enrollment_db before starting the new Enrollment Service. Fresh databases created by the new Java mapping do not require the migration. The SQL is safe to rerun for the expected status constraint; it preserves all existing rows. Back up the database first.

## Deferred verification
Run the full Postman E2E collection after all services are updated. Include success and invalid paths for registration period, 18/19 credits, overlapping/adjacent schedules, request rejection/resubmission, approval retry, seat capacity, unauthorized access, disabled student, withdrawal and grading. Existing automated tests that expect immediate student enrollment must be revised. No Maven or Docker execution was performed by the package author.
