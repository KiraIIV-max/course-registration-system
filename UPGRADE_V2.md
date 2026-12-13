# UniFlow — December 13 frontend integration

Based on the supplied development ZIP. All backend Java files and Docker Compose files are unchanged. Existing design, campus images and falling leaves are retained. New screens use the existing styling. No mock records or credentials are included.

## Existing installation (Windows PowerShell)

1. In your existing Git repository, `git status` must be clean (commit or back up local modifications first). Run `git switch development`, then `git pull --ff-only origin development`. If the fast-forward fails, stop and reconcile the branches; do not force reset. Save your existing `.env` and keep your database volumes. If the remote advanced after the supplied ZIP, review differences before applying the frontend patch.
2. Extract the frontend patch ZIP elsewhere and copy its contents into your existing project root. The patch includes only changed/new frontend files and this guide. Alternatively use the complete integrated ZIP for a fresh installation.
3. For an existing database, stop applications and back up all four DBs before migration. Keep DB containers running:

```powershell
docker compose -f compose.full.yaml stop frontend api-gateway auth-service course-service enrollment-service grade-service
docker compose -f compose.full.yaml up -d auth-db course-db enrollment-db grade-db
```

Create portable backups with the container's actual database user (no passwords on command line). These files contain private data; keep them outside the repository.

```powershell
$backup = Join-Path $env:USERPROFILE ('uniflow-backup-' + (Get-Date -Format yyyyMMdd-HHmmss))
New-Item -ItemType Directory -Path $backup | Out-Null
foreach ($db in @('auth-db','course-db','enrollment-db','grade-db')) {
  docker compose -f compose.full.yaml exec -T $db sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Fc -f /tmp/uniflow.dump'
  if ($LASTEXITCODE -ne 0) { throw "Backup failed: $db" }
  $cid = docker compose -f compose.full.yaml ps -q $db
  docker cp "${cid}:/tmp/uniflow.dump" (Join-Path $backup "$db.dump")
  if ($LASTEXITCODE -ne 0) { throw "Backup copy failed: $db" }
}
```

Run the supplied migration **only for an existing enrollment database with the enrollments table**. Fresh databases do not require it.

```powershell
Get-Content -Raw .\docs\database\enrollment-status-v2.sql | docker compose -f compose.full.yaml exec -T enrollment-db sh -c 'psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

Check that psql reports COMMIT and no errors before continuing. If migration fails, stop and inspect the error. Do not delete volumes or regenerate credentials. Existing schema updates for other services are handled by the supplied Hibernate configuration; runtime verification is required.

```powershell
docker compose -f compose.full.yaml config --quiet
docker compose -f compose.full.yaml up --build -d
docker compose -f compose.full.yaml ps
```

Open http://localhost:5173; sign out and back in if using a previously saved session. Gateway remains http://localhost:8090.

## Feature locations

- Student Profile / Admin Account Security: change password (PUT /api/auth/change-password).
- Admin Administrators: list/create/delete (GET/POST /api/auth/admins; DELETE /api/auth/admins/{id}). Own account cannot be deleted.
- Admin Students: create student (POST /api/students), enable/disable (GET/PATCH /api/students/{id}/status); existing edit profile preserved.
- Admin Courses: create course as before, then use Schedule / period. PUT /api/courses/{id}/schedule and /registration-period are separate operations. Empty fields can clear schedule or period; the backend validates combinations. Cairo local time, not UTC. A course with enrolled students cannot have its schedule changed.
- Student Courses: request enrollment, resubmit a rejection, resume seat processing. Admin Enrollments: filter Awaiting approval and approve/reject, direct admin enrollment, retry processing, cancel unreserved requests or withdraw. Student Enrollments: view states, cancel or withdraw, retry as supported. REQUESTED is not PENDING; no seat is reserved until processing. Backend enforces 18 hours per semester, schedule conflicts, registration window and capacity. API errors are shown in toasts.
- Student Dashboard/Schedule: weekly confirmed courses and credit totals by semester; committed/processing credits and requested credits shown separately. Student Grades/Dashboard: actual cumulative GPA. Admin Grades: select student for GPA.
- No fabricated GPA, mock schedule, or notification service. Existing notifications remain absent.

## Verification checklist (local)

- Student request yields REQUESTED; seats unchanged. Admin approve yields ENROLLED and decrements available seats once. Rejection gives REJECTED; resubmission returns REQUESTED. Cancel requested/rejected record; withdraw confirmed record and check seat release. Retry PENDING safely.
- Create a course schedule and registration window; verify closed registration fails. Test same-semester overlap and adjacent lecture times. Test 18 hours accepted and 19 rejected; different semesters separate. Verify rules again during approval.
- Create admin, prevent self-delete, delete spare admin. Create student, disable, test sign-in rejection, enable and sign in. Test wrong/current/new password and re-login for both roles.
- Assign score only to confirmed enrollment, verify GPA changes and admin GPA lookup. Verify old records remain after upgrade. Test responsive layout, dark mode and leaf animation.

## Documentation status

The original sequence diagrams in the guide use an earlier baseline. Enrollment/withdrawal, login/account state, and GPA-related documentation need review. In particular student request and approval are separate operations; unreserved request cancellation does not release a seat. GPA is calculated by separate read endpoints, not assumed to be part of grade creation. Do not submit old diagrams as verified against the new backend. Original PDF and backend docs are retained as supplied. This guide supplements them.

## Verification limitations

React source transpilation/syntax checked, not a complete Vite build or live Docker run. npm offline install lacked cached packages; Docker unavailable in authoring environment. All backend files are preserved; no changes pushed to GitHub.
