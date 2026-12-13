# UniFlow V2.1 — course management fixes

Based on the integrated V2 archive, not a new checkout. Copy the contents over the existing repository; retain `.git`, `.env`, and Docker volumes. Do not use `down -v`.

## Changes
- DELETE removes the course from the active catalog (soft delete) when no occupied seats, RESERVED reservations or enrollment records remain. RELEASED reservations are preserved. Existing grades and GPA can still resolve the course by ID. Archived course codes remain reserved; no restore endpoint is provided. Rejected requests must also be cancelled before deletion.
- Credit hours and semester may be updated when no active reservations, enrollment records or recorded grades remain. The service checks enrollment and grade dependencies using existing admin APIs via Eureka, forwarding the administrator JWT. It fails closed if a dependency cannot be checked. Other fields remain editable subject to existing validation. Schedule cannot be modified while seats are occupied.
- New courses cannot exceed 18 credits. Legacy courses with higher credit values can retain their existing value when changing unrelated fields or be corrected to 18 or less if no dependencies remain.
- Clearer course cards, date formatting, disabled restricted controls, and student-side schedule/credit checks. Server validation remains authoritative. Semester strings retain the V2 semantics; use consistent semester names. GPA formula is unchanged.
- Updated course service unit tests for the new behavior. Other services and their tests are retained; V2 enrollment tests may still need revision.

## Upgrade existing V2 installation (PowerShell)
From the original repository folder, with Docker Desktop running:

```powershell
docker compose -f compose.full.yaml stop frontend api-gateway auth-service course-service enrollment-service grade-service
docker compose -f compose.full.yaml up -d course-db
New-Item -ItemType Directory -Force .\database-backups
docker compose -f compose.full.yaml exec -T course-db sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" -f /tmp/course-v21.sql'
if ($LASTEXITCODE -ne 0) { throw "Backup failed" }
docker compose -f compose.full.yaml cp course-db:/tmp/course-v21.sql ./database-backups/course-v21.sql
if ($LASTEXITCODE -ne 0) { throw "Backup copy failed" }
Get-Content -Raw .\docs\database\course-archive-v21.sql | docker compose -f compose.full.yaml exec -T course-db sh -c 'psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
if ($LASTEXITCODE -ne 0) { throw "Migration failed" }
docker compose -f compose.full.yaml up --build -d
docker compose -f compose.full.yaml ps
```

If starting from V1, apply the earlier enrollment migration in UPGRADE_V2.md as well. A fresh database can use Hibernate schema creation. Keep backups out of Git.

## Acceptance tests
1. Create a course, request it as student, approve it as admin, then withdraw. With no remaining enrollments/grades, change credit hours and semester and save. Delete it; it should vanish from the catalog. Refresh and verify it remains absent.
2. Try deleting while a request exists or a seat is occupied: must reject. Cancel requests or complete withdrawal first.
3. Assign a grade, withdraw, and verify credit/semester editing is blocked. Archive the course and confirm GPA and historical grade display still work.
4. Try creating a 19-credit course; reject. Try a same-semester schedule overlap after approving a first course; reject. Adjacent lectures should be accepted.
5. Stop Grade Service or Enrollment Service and attempt a protected update; it must fail rather than bypass dependency checks.

## Verification and limitations
Source changes and static JSX syntax checks only; Docker, Maven and production Vite builds require local verification. Dependency reads across microservices are not a distributed transaction: concurrent course edits, grade writes and enrollment requests can race. Perform course maintenance when other users are not writing records. An archived course cannot reserve new seats; a concurrently created request may need cancellation. Existing data is not deleted by this upgrade. No database credentials or local `.env` are included.
