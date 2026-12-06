# Build status

## Implemented

- [x] Created the React/TypeScript/Vite consumer dashboard, landing page, authentication screens and responsive navigation.
- [x] Added authenticated frontend API access, in-memory access tokens, refresh-cookie renewal and session expiry handling.
- [x] Implemented Spring Boot authentication, BCrypt passwords, JWT access tokens and one-use hashed refresh-token rotation.
- [x] Added Flyway PostgreSQL migrations with users, refresh tokens, accounts, categories, transactions, budgets, savings goals/contributions, receipts, documents, notifications and audit-log tables.
- [x] Implemented user-scoped account/category CRUD and transaction create/update/delete with atomic balance postings for income, expenses, refunds, transfers, investments and loan payments.
- [x] Implemented current-week/month category and overall budget usage, goal contributions/withdrawals, and idempotent threshold/exceeded budget notifications.
- [x] Implemented authenticated local receipt/document file storage, type/signature/size validation, SHA-256 duplicate detection, linkage and private download/deletion.
- [x] Added real transaction-backed dashboard/analytics, calendar activity, account summaries and CSV statement exports.
- [x] Added dashboard month selection backed by month-filtered analytics, with regression coverage for month boundaries.
- [x] Seeded the complete set of 32 standard income and expense categories for new users and the development demo.
- [x] Added category-based transaction totals and aligned receipt/document layouts with dark-theme text and surface styles.
- [x] Added a development-profile-only fictional demo and visible tax-estimate safeguards.
- [x] Added unit/integration test sources, Dockerfiles, Docker Compose, a GitHub Actions workflow, API and product documentation.

## Verification

- Frontend production build: passed.
- Frontend unit tests: passed (4 tests across 2 files).
- Frontend Playwright public journey: passed (1 test).
- Frontend lint: passed with one React Hook Form / React Compiler compatibility warning.
- Spring Boot compile and tests: passed (6 tests, 0 failures; 1 PostgreSQL Testcontainers migration test skipped).
- PostgreSQL migrations in Testcontainers: configured; skipped because Docker is unavailable.
- Frontend production bundle: builds, but Vite reports a 1.1 MB JavaScript chunk that should be code-split.
- Docker Compose image build and live browser run: cannot run in the current environment because Docker Desktop is unavailable.

## Remaining work / genuine limits

- Add recurrence, subscription/bill reminders, full tax data entry and a verified rules/slabs calculation engine.
- Add transaction import, advanced search/filter pagination, bulk operations and PDF/XLSX exports.
- Add document expiry jobs, document-to-tax links, richer receipt metadata and more complete profile/preferences workflows.
- Add password change, account deletion, distributed authentication rate limiting and expanded authorization/API integration tests.
- Replace the dev/demo Compose defaults and local file backend for production deployment.
