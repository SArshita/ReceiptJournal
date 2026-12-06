# Receipt Journal — Expense & Tax Tracker

**Spend mindfully. Save smarter.**

Receipt Journal is an India-first personal-finance journal for people who want a calmer view of their spending. Log transactions, keep your accounts and savings goals in one place, and store financial documents privately. Its dashboard and reports are calculated from each signed-in user's PostgreSQL records.

> **Scope note:** This repository implements a working, security-conscious foundation and the end-to-end workflows listed below. It does not claim that every feature in the original product brief is complete. The [build status](./BUILD_STATUS.md) and [known limitations](#known-limitations) identify what remains. Indian tax estimates are deliberately disabled while the rules are unverified.

## What works today

- Private account registration, BCrypt password storage, short-lived JWT access tokens, rotating one-time refresh tokens in HttpOnly/SameSite cookies, and logout revocation.
- User-scoped account and category creation, editing/archiving, balance-aware income, expense, refund, transfer, investment and loan-payment transaction posting, update and deletion.
- Monthly and weekly category or overall budgets, current-period spending calculations, and idempotent in-app budget threshold/overspend notices.
- Savings goals, initial savings, contributions and withdrawals with contribution history. Savings contributions do not create expenses.
- JPEG, PNG, WebP and PDF receipts with manually entered merchant, amount and purchase date; content-type and file-signature checks; private file access; duplicate hashes; transaction linking; authenticated download/deletion.
- A private financial-document vault with document type, financial-year, note and expiry metadata and the same authenticated upload/download protections.
- India-locale INR formatting, actual-transaction dashboard charts, month-to-month analytics, a transaction calendar, and an account-scoped CSV transaction statement.
- A responsive, pastel-led React dashboard, sign-in/up flows, resource forms, empty/loading states, light/dark appearance toggle, and mobile navigation.
- Flyway-managed PostgreSQL schema, per-user ownership checks, audit entries for account/transaction changes, a fictional development demo profile, OpenAPI/Swagger, health checks, Docker Compose and CI.

## Stack

| Area | Technologies |
|---|---|
| Web | React 19, TypeScript, Vite, Material UI, Lucide, Recharts, React Router, TanStack Query, Axios, React Hook Form, Zod |
| API | Java 21, Spring Boot 3.5, Spring MVC, Spring Security, Spring Data JPA, Hibernate, Bean Validation, Springdoc |
| Persistence | PostgreSQL 16, Flyway; `NUMERIC(18,2)` for money |
| Files | Private local storage behind storage interfaces |
| Verification | JUnit 5, Mockito, Testcontainers, Vitest, Testing Library, Playwright |

## Run locally with Docker

Requirements: Docker Desktop / Docker Compose v2.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open [http://localhost:3000](http://localhost:3000). The API Swagger UI is at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html); the API health check is [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health).

Local development defaults intentionally favor convenience: the `dev` Spring profile creates the demo user once, and Compose starts PostgreSQL with local-only credentials. Demo login:

- **Email:** `demo@receiptjournal.in`
- **Password:** `JournalDemo2026!`

The demo seed includes four INR accounts, default categories, six months of sample salary, expenses and investment transfers, two monthly budgets, and two savings goals. It runs only when the `dev` profile is active and demo data is enabled. Seeding is skipped if the configured demo email already exists; it does not backfill or reset an existing account.

You can change both in `.env`. Never use these local defaults for a public deployment. Do not mount or commit actual financial records.

## Run frontend and backend independently

Install Node.js 24 and Java 21 (or a newer JDK able to compile `--release 21`) and Maven 3.9+. Start PostgreSQL on port 5432, for example:

```powershell
docker compose up -d db
```

In a PowerShell window:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/receipt_journal"
$env:DATABASE_USERNAME = "receipt"
$env:DATABASE_PASSWORD = "receipt"
$env:FRONTEND_ORIGIN = "http://localhost:5173"
$env:SPRING_PROFILES_ACTIVE = "dev"
Set-Location backend
mvn spring-boot:run
```

The `dev` profile enables the demo seed by default. To set the demo account explicitly, set `DEMO_ENABLED=true`, `DEMO_EMAIL=demo@receiptjournal.in`, and `DEMO_PASSWORD=JournalDemo2026!` in the same PowerShell window before starting the backend. The seed is created only when that email is not already present.

In a second window:

```powershell
Set-Location frontend
npm ci
npm run dev
```

Open [http://localhost:5173](http://localhost:5173). Vite proxies `/api` to the backend on port 8080.

To run without the demo profile, omit `SPRING_PROFILES_ACTIVE=dev`; new accounts are never populated with fictional financial activity. Local uploads are stored under `backend/data/receipts` and `backend/data/documents`.

## Repository

```text
frontend/                     React app, features, tests and Nginx image
backend/                      Spring Boot modular-monolith API
  src/main/java/in/receiptjournal/
    account/ auth/ audit/ analytics/ budget/ category/
    config/ document/ goal/ notification/ receipt/
    report/ tax/ transaction/ user/ common/
  src/main/resources/db/      Versioned Flyway migrations
docs/                         Architecture, API, database, tax, design and deployment
.github/workflows/ci.yml      Frontend and backend CI
docker-compose.yml            PostgreSQL, API and web app
BUILD_STATUS.md               Implemented scope, checks and remaining work
```

## API overview

All private finance endpoints require an access token (`Authorization: Bearer …`). Refresh cookies are HTTP-only and rotated at `/api/auth/refresh`.

| Area | Main API |
|---|---|
| Session & profile | `/api/auth/{register,login,refresh,logout}`, `/api/profile` |
| Accounts & categories | `/api/accounts`, `/api/categories` |
| Transactions | `/api/transactions` |
| Budgets & reminders | `/api/budgets`, `/api/notifications` |
| Savings goals | `/api/goals`, `/api/goals/{id}/contributions` |
| Receipts | `/api/receipts` and authenticated `/api/receipts/{id}/file` |
| Document vault | `/api/documents` and authenticated `/api/documents/{id}/file` |
| Analytics & exports | `/api/analytics/overview`, `/api/reports/transactions.csv` |
| Tax safety status | `/api/tax/rule-set` |

See [docs/API.md](./docs/API.md) and the interactive Swagger page for request details.

## Tests

```powershell
Set-Location frontend
npm test
npm run build
npm run test:e2e
```

```powershell
Set-Location backend
mvn test
```

The backend suite includes transaction balance/transfer tests and a PostgreSQL Flyway/Testcontainers check. The migration test is automatically skipped when Docker is unavailable. Playwright downloads Chromium the first time it is run (`npx playwright install chromium`).

## Screenshots

No product screenshots are committed. To capture the dashboard, start Docker Compose, sign in with the local demo account, then use a desktop browser at `http://localhost:3000/dashboard`; capture a narrow viewport as well to show the mobile layout.

## Security notes

- JWT secrets, database credentials and deployment settings come from environment configuration.
- Passwords use BCrypt; refresh secrets are hashed before persistence and rotated on use.
- Financial and file endpoints scope database lookups to the authenticated user. Receipt and document file names on disk are generated UUIDs, not supplied paths.
- Uploads have a 10 MiB limit, MIME/extension/signature checks and per-user duplicate detection. Files require authenticated downloads.
- Production should set `SPRING_PROFILES_ACTIVE=prod`, provide a strong unique `JWT_SECRET`, set `COOKIE_SECURE=true`, and serve the app only over HTTPS.
- Restrict database and uploaded-file backups with the same care as the originals. See [docs/DEPLOYMENT.md](./docs/DEPLOYMENT.md).

## Indian tax limitations

The application currently presents Indian financial-year information and a versioned **UNVERIFIED** rule-set status. It does **not** estimate tax, decide regime eligibility, claim deduction limits, compute filing deadlines, or submit returns. No rate, deduction, rebate, or tax deadline is inferred. Verify any tax decision with the official Income Tax Department and a qualified professional. See [docs/TAX_RULES.md](./docs/TAX_RULES.md).

## Known limitations

- Recurring schedules, bills, subscriptions, calendar commitments and automated transaction generation are not implemented.
- Tax profiles, income/deduction/TDS records and verified regime/slab calculations are not implemented; estimate output is intentionally disabled.
- Receipt itemization, camera/drag-and-drop affordances, profile-photo upload, transaction CSV import/filter pagination/bulk actions and full receipt gallery previews are not implemented.
- Analytics are limited to actual monthly income/expense, category spending, savings, account balances and a CSV transaction export; Excel/PDF and expanded comparison reports are not yet available.
- Document expiry metadata is saved but has no scheduled reminder; document-to-tax linking is not implemented.
- Authentication does not yet include password-change/account-deletion flows or a distributed rate limiter.
- Local files are abstracted for replacement but S3-compatible storage, encryption at rest, backup automation and deployment-specific secret management are future work.

## License

MIT. See [LICENSE](./LICENSE).
