> **December update:** For the new backend and existing database migration, follow [UPGRADE_V2.md](UPGRADE_V2.md). The older instructions below describe the initial integration and may not reflect new enrollment, GPA and schedule functionality.

# UniFlow — integrated local project

Backend: supplied December development ZIP, Java source preserved unchanged. Frontend: supplied local RAR, retaining campus assets, styling, theme and original 25-leaf background animation. That RAR does not contain the interactive pile; its original falling animation is intentionally retained.

## Windows / Docker Desktop
1. Extract the folder. Open PowerShell in its root, start Docker Desktop (Linux containers).
2. Run `powershell -ExecutionPolicy Bypass -File .\setup-local.ps1` once. Enter an admin email. The script creates unique PostgreSQL passwords, Base64 JWT secret, internal key, and administrator password in `.env`. Do not commit or share `.env`.
3. Run `docker compose -f compose.full.yaml config --quiet` then `docker compose -f compose.full.yaml up --build -d`.
4. Run `docker compose -f compose.full.yaml ps` and wait for healthy backend services. Eureka discovery registration can take additional time. Open http://localhost:5173. Gateway is http://localhost:8090, Eureka http://localhost:8761.
5. Sign in using ADMIN_EMAIL and ADMIN_PASSWORD in `.env`. Register a separate student through the registration page. After initial admin creation you may set ADMIN_BOOTSTRAP_ENABLED=false and recreate auth-service; the database retains the account.
6. Stop with `docker compose -f compose.full.yaml down` (keeps database volumes). Do not use `down -v` unless deliberately deleting all stored data.

Four independent PostgreSQL containers initialize databases and roles; Hibernate creates/updates tables. These are fresh databases, not copies of your teammates' existing rows. Existing individual compose files remain unchanged for host PostgreSQL users; do not mix those with the full file.

## Frontend development (optional)
Start only the backend with `docker compose -f compose.full.yaml up --build -d grade-service api-gateway` (dependencies start automatically). Stop the containerized frontend if running. In `frontend`, run `npm ci` then `npm run dev`. Vite forwards `/api` to localhost:8090. For a production build run `npm run build`. No mock API mode. Do not set VITE_API_BASE_URL to a host-only URL without `/api` and CORS configuration.

## Integration details
- Login/register use actual AuthResponse accessToken and user role; student profile retrieved separately using `/students/me`. JWT in localStorage for local demo; 401 clears session. Server authorization remains authoritative. No refresh token endpoint.
- Student profile ID is distinct from JWT user ID. Admin enrollment uses profile ID; grade creation uses confirmed enrollment ID. Withdrawal sends DELETE query parameters and handles 204. PENDING/WITHDRAWING retries call the same public operation; backend manages reservation UUID.
- Admin can create/update/delete courses and grades, view/update students, enroll/withdraw students. Student can browse, enroll, withdraw, view numeric grades and update own profile.
- Dashboard derived from real lists. Removed fake GPA, calendar, notifications, deadlines, analytics/settings, hardcoded demo login. No invented letter grade policy. No unsupported schedule data. No client-side internal service key.
- PDF sequence guide in docs/uml: instructions for diagrams, not finished diagrams. It identifies baseline development/d6587f0; actual source used for integration is the uploaded development archive, not independently verified as that Git commit.

## Acceptance test (run locally)
- Admin login; student registration; duplicate email/number rejected; wrong password rejected; student cannot open admin routes or access admin APIs.
- Admin creates course with capacity 1; student enrolls; check status and seat count; duplicate retry does not increment; second student cannot enroll if full.
- Admin assigns score to ENROLLED row, updates it; student sees new score; duplicate rejected. Grade delete works. Withdraw student; course seat available again; existing grade is not automatically deleted. Course deletion with reservation history should return conflict.
- Update student profile and reload; verify persistence. Restart Docker without deleting volumes; verify records remain. Test dark mode and mobile navigation.

## Verification limitation
Source contracts reviewed statically; full Docker runtime and frontend build must be verified locally. Docker is unavailable in the authoring environment and npm packages were not fully cached. No GitHub upload performed.
