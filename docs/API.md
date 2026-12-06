# REST API

Base path: `/api`. Private endpoints require `Authorization: Bearer <accessToken>`. The refresh secret is sent only in the `HttpOnly`, `SameSite=Strict` `RJ_REFRESH` cookie. JSON errors have a stable `message` field. Input validation failures return `400`; missing/foreign-owned records return a safe `404`.

When the backend is running in a development configuration, browse [`/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html) for the OpenAPI contract.

| Method | Path | Purpose |
|---|---|---|
| POST | `/auth/register` | Register a user; initialize personal categories. |
| POST | `/auth/login` | Verify a BCrypt password; return access token and set refresh cookie. |
| POST | `/auth/refresh` | Revoke/rotate a refresh cookie and issue a new access token. |
| POST | `/auth/logout` | Revoke refresh token and clear cookie. |
| GET / PATCH | `/profile` | Read or change the current profile name. |
| GET / POST | `/accounts` | List or create owned accounts. |
| PUT / DELETE | `/accounts/{id}` | Edit or archive an owned account. Deletion is deliberately archival. |
| GET / POST | `/categories` | List or create owned income/expense categories. |
| PUT / DELETE | `/categories/{id}` | Edit or archive an owned category. |
| GET / POST | `/transactions` | List or post income, expense, transfer, refund, investment or loan-payment entries. |
| PUT / DELETE | `/transactions/{id}` | Reverse/repost changes or delete an owned transaction. |
| GET / POST | `/budgets` | Calculate period-to-date spending and create a weekly/monthly budget. |
| PUT / DELETE | `/budgets/{id}` | Edit or delete an owned budget. |
| GET / POST | `/goals` | List or create savings goals. |
| PUT / DELETE | `/goals/{id}` | Update or archive an owned goal. |
| GET / POST | `/goals/{id}/contributions` | Read the contribution ledger or make a contribution/withdrawal (negative adjustment). |
| GET / POST | `/receipts` | List or upload receipt metadata and private file (`multipart/form-data`). |
| GET / DELETE | `/receipts/{id}/file` | Authenticate and download or remove a receipt file. |
| PUT / DELETE | `/receipts/{id}/transaction[/<transactionId>]` | Link or unlink a user's receipt and transaction. |
| GET / POST | `/documents` | List or upload private financial documents (`multipart/form-data`). |
| GET / DELETE | `/documents/{id}/file` | Authenticate and download or remove a document file. |
| GET | `/analytics/overview?month=YYYY-MM` | Calculate income, expenses, net savings, active balances and category series for the requested month, plus a six-month trend ending at that month. `month` is optional and defaults to the current month in `Asia/Kolkata`. |
| GET | `/reports/transactions.csv` | Download the caller's CSV statement; optional `from`/`to` ISO dates. |
| GET | `/notifications` | Evaluate and list actual budget-threshold reminders. |
| PATCH | `/notifications/{id}/read` | Mark an owned reminder as read. |
| DELETE | `/notifications/{id}` | Dismiss an owned reminder. |
| GET | `/tax/rule-set` | Return the selected India financial-year rule status; estimates remain disabled. |

## Transaction input

```json
{
  "type": "EXPENSE",
  "amount": "245.50",
  "currency": "INR",
  "title": "Lunch",
  "description": "Optional",
  "merchantName": "Cafe Example",
  "paymentMethod": "UPI",
  "accountId": "79cfc750-c129-48ac-b5d0-f63c53caf75b",
  "destinationAccountId": null,
  "categoryId": null,
  "occurredAt": "2026-11-02T12:15:00Z"
}
```

Amounts are two-decimal `BigDecimal` values; the API accepts JSON numbers or strings but clients should send decimal strings to avoid binary floating-point conversion. A transfer must have an owned, distinct, same-currency destination. Non-transfer types cannot supply a destination. Only true income and expenses are added to the dashboard's respective totals; transfers, refunds, investments and loan payments are excluded from those ordinary totals.

## Receipt/document multipart fields

Receipts use `file`, `merchant`, positive decimal-string `amount`, and ISO-8601 `purchasedAt` fields. Document uploads use `file`, `category`, and optional `financialYear`, `notes`, and `expiresOn` (`yyyy-MM-dd`). Both allow JPEG, PNG, WebP and PDF up to 10 MiB. Listing/search filters, itemized receipt rows and automated extraction are not provided.

## Status and limitation

This contract describes implemented API endpoints, not every route described in the original product specification. Refresh-token abuse rate limiting, password changes, account deletion and advanced report formats are not implemented yet.
