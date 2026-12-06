# Database

The PostgreSQL schema is built by Flyway in `backend/src/main/resources/db/migration`. Hibernate validates mapped tables; it does not generate production schema. UUIDs identify users and user-owned records. Amounts use `NUMERIC(18,2)`, dates use timezone-aware timestamps, and schema checks reject negative account-credit limits, non-positive transactions, and invalid period/transaction types.

```mermaid
erDiagram
    APP_USERS ||--o{ REFRESH_TOKENS : rotates
    APP_USERS ||--o{ ACCOUNTS : owns
    APP_USERS ||--o{ CATEGORIES : defines
    APP_USERS ||--o{ TRANSACTIONS : records
    APP_USERS ||--o{ BUDGETS : plans
    APP_USERS ||--o{ SAVINGS_GOALS : saves
    APP_USERS ||--o{ RECEIPTS : stores
    APP_USERS ||--o{ FINANCIAL_DOCUMENTS : stores
    APP_USERS ||--o{ NOTIFICATIONS : receives
    APP_USERS ||--o{ AUDIT_LOGS : audits
    ACCOUNTS ||--o{ TRANSACTIONS : source
    ACCOUNTS o|--o{ TRANSACTIONS : destination
    CATEGORIES o|--o{ TRANSACTIONS : classifies
    CATEGORIES o|--o{ BUDGETS : limits
    SAVINGS_GOALS ||--o{ GOAL_CONTRIBUTIONS : tracks
    TRANSACTIONS o|--o{ RECEIPTS : links

    APP_USERS {
        uuid id PK
        varchar email UK
        varchar display_name
        varchar password_hash
        timestamptz created_at
    }
    REFRESH_TOKENS {
        uuid id PK
        uuid user_id FK
        char token_hash UK
        timestamptz expires_at
        timestamptz revoked_at
    }
    ACCOUNTS {
        uuid id PK
        uuid user_id FK
        varchar name
        varchar type
        char currency
        numeric balance
        numeric credit_limit
    }
    CATEGORIES {
        uuid id PK
        uuid user_id FK
        varchar name
        varchar type
        char color
        boolean archived
    }
    TRANSACTIONS {
        uuid id PK
        uuid user_id FK
        uuid account_id FK
        uuid destination_account_id FK
        uuid category_id FK
        varchar type
        numeric amount
        char currency
        varchar title
        timestamptz occurred_at
    }
    BUDGETS {
        uuid id PK
        uuid user_id FK
        uuid category_id FK
        numeric amount
        varchar period
        integer warning_threshold
    }
    SAVINGS_GOALS {
        uuid id PK
        uuid user_id FK
        numeric target_amount
        numeric saved_amount
        date target_date
    }
    GOAL_CONTRIBUTIONS {
        uuid id PK
        uuid goal_id FK
        numeric amount
        timestamptz contributed_at
    }
    RECEIPTS {
        uuid id PK
        uuid user_id FK
        uuid transaction_id FK
        uuid storage_key UK
        char file_hash
        numeric amount
        timestamptz purchased_at
    }
    FINANCIAL_DOCUMENTS {
        uuid id PK
        uuid user_id FK
        uuid storage_key UK
        varchar category
        varchar financial_year
        date expires_on
    }
    NOTIFICATIONS {
        uuid id PK
        uuid user_id FK
        varchar title
        varchar message
        boolean read
        char fingerprint
    }
    AUDIT_LOGS {
        uuid id PK
        uuid user_id FK
        varchar action
        varchar resource_type
        uuid resource_id
        timestamptz created_at
    }
```

## Important constraints and indexes

- Unique normalized account email and unique per-user category name/type.
- Partial account index for active user accounts; user/date transaction and receipt indexes; user/category budget and document indexes; user/time audit/notification indexes.
- Transactions require positive amounts. A transfer requires a distinct destination account; non-transfers cannot have one.
- File hashes are unique per user. Database notification fingerprints de-duplicate generated reminders.
- Goal-contribution ledger entries are non-zero; each contribution/withdrawal and running balance update commit together.
- Foreign keys cascade user deletion at the schema level; account balance history is retained until its owning user is removed.

## Transaction semantics

| Type | Source-account balance | Destination balance | Included in ordinary income / spend |
|---|---:|---:|---|
| Income | `+amount` | — | Income |
| Expense | `-amount` | — | Expense |
| Refund | `+amount` | — | Neither (kept separate from earnings/consumption) |
| Transfer | `-amount` | `+amount` | Neither |
| Investment contribution | `-amount` | — | Neither |
| Loan payment | `-amount` | — | Neither |

Credit-card opening balances represent liabilities as negative balances; a payment to the card may be represented as a same-currency transfer into that account. Reconcile accounts carefully when importing an existing history.
