# Architecture

Receipt Journal is a feature-organized modular monolith: one Spring Boot deployment, one relational database, one browser application, and private local file storage. Feature boundaries are ordinary Java packages; there are no message brokers, separate services or paid integrations.

```mermaid
flowchart LR
    Browser[React + TypeScript<br/>MUI · Recharts · TanStack Query]
    Proxy[Vite dev proxy / Nginx]
    API[Spring Boot REST API<br/>Security · validation · feature services]
    DB[(PostgreSQL<br/>Flyway · JPA · NUMERIC money)]
    Files[(Private local file storage)]
    Browser -->|HTTPS in production<br/>Bearer access token| Proxy
    Proxy -->|/api| API
    API --> DB
    API --> Files
```

## Boundaries

- `auth`, `user`, `config`, `common`: session lifecycle, principals, authentication, public error handling and cross-cutting configuration.
- `account`, `category`, `transaction`: core finance records and atomic account-balance postings.
- `budget`, `goal`, `notification`: budget-period spending, goal contributions and deterministic threshold reminders.
- `receipt`, `document`: metadata, signature-validated uploads and authenticated private file access.
- `analytics`, `report`: database-backed cash-flow summaries and account-scoped CSV output.
- `audit`: append-only identifiers/actions for transaction/account mutations.
- `tax`: transparent rule-set status only; estimates stay disabled.

Every read of user-owned information is scoped using the authenticated user's UUID. Monetary postings use `BigDecimal`, a consistent two-decimal scale and PostgreSQL `NUMERIC(18,2)`. A Spring transaction protects a multi-account transfer, transaction edit/deletion reversal, goal contribution and its audit entry.

## Session lifecycle

Registration creates the user and that user's own categories. A BCrypt password is never used as a token or log field. Login returns a 15-minute signed JWT in the response and sets a random, 30-day, `HttpOnly`, `SameSite=Strict` refresh cookie. Only a SHA-256 hash of the refresh secret is stored. Refresh consumes/revokes its old secret and issues a new secret. Logout revokes the outstanding refresh secret.

The browser keeps the access token in memory, not browser storage. File content is never exposed from a static web directory. The API checks record ownership before it returns metadata, streams an upload, links a receipt, or deletes either.

## File storage boundary

`FileStorageService` and `DocumentStorageService` separate the receipt/document domain services from their local filesystem adapters. Random UUID storage keys, whitelisted extensions, normalized private paths and authenticated `Resource` responses keep user-provided filenames out of storage paths. This adapter may be replaced with private object storage without changing the domain API.

## Data flow and consistency

1. Bean Validation checks request shapes and limits.
2. The service verifies account/category/goal ownership and same-currency transfer rules.
3. A transaction writes the journal entry, posts the account-balance effects and records an audit event.
4. Analytics, budget progress and CSV reports read saved transactions; the demo dashboard contains no frontend fixture totals.
5. Refunds, transfers, investments, loan repayments and savings-goal contributions do not inflate ordinary consumption-spend or income totals.

## Local and deployment profiles

`dev` may seed one explicitly configured fictional demo user. Registered users do not receive example transactions. `prod` disables demo seeding, marks the refresh cookie secure and disables public Swagger pages. PostgreSQL schema changes are exclusively managed through Flyway (`ddl-auto: validate`).

See [DATABASE.md](./DATABASE.md), [API.md](./API.md) and [DEPLOYMENT.md](./DEPLOYMENT.md) for operational details.
