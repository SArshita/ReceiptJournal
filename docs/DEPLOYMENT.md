# Deployment and local operations

## Docker Compose

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The `db` service persists PostgreSQL in `postgres_data`. The backend waits for a successful Postgres health check, runs Flyway before serving the API, persists private local uploads in `financial_files`, and exposes a Spring Actuator health endpoint. Nginx serves the Vite production build, proxies `/api` to Spring and falls back to `index.html` for client-side routes.

```powershell
docker compose ps
docker compose logs backend
docker compose down
```

`docker compose down` preserves named database and upload volumes. To remove local development data permanently, an operator must deliberately remove the named volumes after a verified backup.

## Production settings

Supply deployment secrets using your hosting platform's secret manager, not a committed `.env`. At minimum set:

- `SPRING_PROFILES_ACTIVE=prod` (disables demo data and Swagger UI).
- A unique, unpredictable `JWT_SECRET` of at least 32 bytes.
- Strong `POSTGRES_PASSWORD`, unique database credentials and least-privilege network access.
- `COOKIE_SECURE=true`, terminating TLS in the trusted ingress/proxy.
- Correct `FRONTEND_ORIGIN` and fixed deployment URLs.
- Restricted upload and database volume access, monitoring and tested encrypted backups.

Never expose the PostgreSQL port publicly. Ensure the proxy forwards only intended headers; configure Content Security Policy, HSTS and additional headers at the production ingress. The included Nginx headers are a local baseline, not a complete public-edge security policy.

## Independent development

Run a local PostgreSQL 16 database, then from `backend/` use Java 21/Maven 3.9+:

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/receipt_journal"
$env:DATABASE_USERNAME = "receipt"
$env:DATABASE_PASSWORD = "receipt"
$env:FRONTEND_ORIGIN = "http://localhost:5173"
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```

From `frontend/`, run `npm ci` and `npm run dev`. Vite proxies API requests to `http://localhost:8080`.

## Database and file backups

Back up relational data and private files as a consistent operational unit. Restrict backup access; finance data and receipts are sensitive.

```powershell
docker compose exec -T db pg_dump -U receipt -Fc receipt_journal > receipt-journal.dump
docker compose cp backend:/app/data ./receipt-journal-files-backup
```

For production, take a coordinated volume/snapshot backup or pause writes before copying the file volume; `docker compose cp` is a convenient local-dev example, not a guaranteed point-in-time consistency mechanism. Encrypt backups at rest and in transit, keep retention/restore procedures, and periodically test restore into a separate environment.

## CI

GitHub Actions runs frontend `npm ci`, unit tests, production build and a Playwright Chromium journey. A separate Java 21 job runs JUnit/Mockito and a PostgreSQL migration check using Testcontainers. The database test skips on machines with no Docker daemon; CI should provide one.

## Scaling and storage

The application is a modular monolith and local file storage is intentionally single-instance-friendly. A multi-instance deployment needs shared private object storage or a shared persistent volume, distributed throttling, secret rotation, monitoring, restore tests and an operational approach to recurring jobs before adding those features.
