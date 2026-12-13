# UniFlow V2.2 — Responsive frontend

Based on the complete V2.1 archive. Backend, migrations, API contracts, Docker configuration and autumn animation are unchanged.

- Mobile/tablet navigation drawer below 1024px; backdrop, Escape and close button; body scrolling locked while open.
- Mobile header retains course search and theme switch.
- Course cards, action buttons, forms and dashboard grids adapt to viewport width.
- Shared data tables show labeled record cards below 768px; desktop/tablet tables retain local horizontal scrolling.
- Auth forms and date/time inputs fit narrow screens; long strings wrap.

Install the patch at the repository root, then run `docker compose -f compose.full.yaml up -d --build --no-deps frontend`. No new database migration is required if V2.1 is already running.

Verification: CSS parsed and all JS/JSX transpilation syntax checks passed. Chromium representative static HTML layout fixture passed page-width checks in light and dark themes at 320, 375, 390, 480, 768, 820, 1024, 1280 and 1440 pixels. This fixture is not the live React app; production build and actual page interactions still require verification. Test both account roles, login/registration, tables and CRUD forms, navigation drawer, theme, orientation changes and real device touch controls. Tablet/desktop tables may scroll within their own containers.
