# BankAPI architecture

## Application architecture

```mermaid
flowchart LR
    C[Postman or HTTP client] --> S[Spring Security]
    S --> V[Controller and validation]
    V --> D[Service transaction]
    D --> J[JPA repositories]
    J --> SQL[(BankQA_DB)]
    F[Flyway] --> SQL
    D --> M[DTO mapper]
    M --> C
```

## Automation architecture

```mermaid
flowchart TD
    G[GitHub Actions or local scripts] --> T[TestNG]
    G --> N[Newman]
    G --> B[JUnit and Mockito]
    B --> TC[Testcontainers SQL Server]
    T --> R[REST Assured clients]
    N --> API[BankAPI over HTTP]
    R --> API
    T --> J[Prepared JDBC queries]
    API --> DB[(BankQA_DB)]
    J --> DB
    T --> A[Allure and TestNG reports]
    B --> K[JaCoCo]
    N --> H[Redacted HTML and JSON]
```

## Database ER diagram

```mermaid
erDiagram
    Users ||--o{ UserRoles : has
    Roles ||--o{ UserRoles : grants
    Users ||--o| Customers : identifies
    Customers ||--o{ Accounts : owns
    Accounts o|--o{ Transactions : debited
    Accounts o|--o{ Transactions : credited
    Customers ||--o{ Beneficiaries : saves
    Accounts ||--o{ Beneficiaries : points_to
    Users ||--o{ AuditLogs : acts
    Users ||--o{ TransferRequests : submits
    Transactions ||--o| TransferRequests : confirms
    Users {
        bigint id PK
        varchar email UK
        varchar password_hash
    }
    Roles {
        bigint id PK
        varchar name UK
    }
    UserRoles {
        bigint user_id PK,FK
        bigint role_id PK,FK
    }
    Customers {
        bigint id PK
        bigint user_id FK,UK
        nvarchar full_name
    }
    Accounts {
        bigint id PK
        bigint customer_id FK
        varchar account_number UK
        decimal balance
        varchar status
    }
    Transactions {
        bigint id PK
        bigint source_id FK
        bigint destination_id FK
        decimal amount
        varchar kind
        varchar status
    }
    Beneficiaries {
        bigint id PK
        bigint customer_id FK
        bigint account_id FK
        nvarchar nickname
    }
    AuditLogs {
        bigint id PK
        bigint actor_id FK
        varchar action
        bigint target_id
    }
    TransferRequests {
        bigint id PK
        bigint user_id FK
        varchar request_key
        bigint transaction_id UK,FK
    }
```

The user-to-customer link is optional because administrators have no customer profile. Deposits have no source, withdrawals have no destination, and transfers have both. Composite unique keys cover a customer's beneficiary account and a user's idempotency key. All nine tables carry UTC creation and update timestamps. Audit target IDs use the action to identify the referenced object. The actor is a foreign key.

All successful postings create a ledger row and an audit row in the same transaction. Failed attempts leave no posted row. The SQL scripts reconcile account balances independently from the ledger. The database module shares only the API test client library and reads the database with JDBC.
