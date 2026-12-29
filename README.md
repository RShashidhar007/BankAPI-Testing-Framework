# BankAPI - Banking API Automation and Database Testing Framework

![Java](https://img.shields.io/badge/Java-21-173753) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.8-357143) ![SQL Server](https://img.shields.io/badge/SQL_Server-2022-8F3445) ![REST Assured](https://img.shields.io/badge/REST_Assured-TestNG-186B71) ![Docker](https://img.shields.io/badge/Docker-Compose-146DAE)

**[R. Shashidhar](https://github.com/RShashidhar007)** · QA automation portfolio · [Execution report](FINAL_REPORT.md) · [Interview guide](docs/INTERVIEW_PREPARATION.md)

If a transfer succeeds but its response is lost, what happens when the client retries? BankAPI lets you send both requests, compare receipt IDs, read both balances and prove in SQL Server that exactly one transfer was posted.

This local, synthetic INR banking simulation covers registration, JWT login, profile management, accounts, admin-only funding, withdrawals, transfers, payees, transaction histories and audit review. It has **22 application operations plus health**. The Spring Boot backend and REST Assured clients share no implementation classes.

## Verified results

| Suite | Tests | Passed | Failed | Skipped | Seconds |
|---|---:|---:|---:|---:|---:|
| JUnit service tests | 11 | 11 | 0 | 0 | 14.398 |
| SQL Server integration tests | 2 | 2 | 0 | 0 | 126.525 |
| REST Assured | 114 | 114 | 0 | 0 | 94.724 |
| JDBC and cross-layer workflows | 35 | 35 | 0 | 0 | 46.354 |
| **All Java cases** | **162** | **162** | **0** | **0** | **282.001** |

Newman passed **127 of 127 assertions** across 40 requests in 6.621 seconds. JaCoCo measured **59.67% line coverage** in the backend test JVM.

These totals combine the successful backend verification and a clean live-suite rerun. The execution history includes the earlier timeout failures. Download the project and open the [portable Allure report](reports/verified/allure.html) locally to review the TestNG cases.

Read the [execution summary](docs/TEST_EXECUTION_SUMMARY.md) for timings and [measured JSON](reports/verified/summary.json) for raw counts. The 115 manual cases remain **Not Executed**. The full Java test count includes the five workflows once.

## Quick start

Use Windows 11 with Docker Desktop in Linux container mode, or a Linux host with Docker Engine and Compose v2. Install JDK 21, Node.js 22 or 24 with npm, and Git. Set JAVA_HOME and PATH to JDK 21. The PowerShell scripts detect the Oracle JDK 21 link if installed. Maven 3.9.11 is bootstrapped by the wrapper. The first run needs internet access for packages and container images. Allow enough Docker memory for two SQL Server instances during integration tests. Starting containers accepts Microsoft's SQL Server Developer terms for development and testing.

From the extracted project root in PowerShell run

```powershell
.\scripts\setup.ps1
.\scripts\start.ps1
.\scripts\run-tests.ps1
```

On Linux or Git Bash with Java 21 active run

```bash
bash scripts/setup.sh
bash scripts/start.sh
bash scripts/run-tests.sh
```

Setup creates a private .env with fresh secrets only when absent. Start packages the backend, starts SQL Server, creates BankQA_DB if needed and waits for the app. Run-tests executes JUnit, Testcontainers where available, REST Assured, JDBC, Newman and report generation. SQL startup can take several minutes. Check `docker compose ps` or `docker compose logs --tail 40 backend` to diagnose a slow start.

Open [health](http://127.0.0.1:8080/actuator/health), [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html) and [OpenAPI JSON](http://127.0.0.1:8080/v3/api-docs). Stop using `.\scripts\stop.ps1` or `bash scripts/stop.sh`. Stopping preserves the database. Keep the same .env for its lifetime. Regenerating credentials does not change existing accounts.

## Configuration, Docker and SQL Server

| Setting | Default or source | Purpose |
|---|---|---|
| API_PORT | 8080 | Loopback HTTP port |
| DB_PORT | 1434 | Published SQL Server port. Container traffic stays on 1433. |
| DB_PASSWORD | Generated | Local SQL Server Developer login used exclusively for this lab |
| ADMIN_PASSWORD | Generated | admin@bankqa.test in the qa profile |
| DEMO_PASSWORD | Generated | demo@bankqa.test in the qa profile |
| JWT_SECRET | Generated | Disposable signing secret for local QA and the expiry fixture |
| MAX_RESPONSE_MS | 3000 | Budget for the separate local balance timing test |
| BASE_URL | Derived from API_PORT | Optional local HTTP origin override for Java and Newman |

The published database does not use host port 1433. In SSMS select `127.0.0.1,1434`, SQL Server Authentication, login `sa`, the generated DB_PASSWORD and trust the local container certificate. Select BankQA_DB and run [Q14](database/verification.sql) to look for mismatches. Consult [database instructions](database/README.md) for the optional sample account and scoped cleanup. The project never drops a database or removes a persistent volume automatically.

For a separately provisioned SQL Server Express lab, explicitly connect to that dedicated instance, run [init.sql](database/init.sql) once, enable TCP, and set DB_HOST, DB_PORT, DB_USER and DB_PASSWORD for the backend. Use 127.0.0.1 for the separate JDBC tests. Grant schema migration and data access within the dedicated database. Do not run these scripts on an unrelated instance. Verification here used SQL Server 2022 Developer in Docker. Express was not tested.

To operate Compose manually after setup, package the JAR first. The optional container runner executes only the external TestNG modules.

```bash
./mvnw -pl banking-backend -DskipTests package
docker compose config --quiet
docker compose up -d --build backend
node scripts/tasks.cjs ready
docker compose --profile test run --build --rm tests
docker compose stop
```

## IntelliJ IDEA

Open the root pom.xml as a Maven project. Choose JDK 21 for the project, importer and Maven runner. Select the wrapper and reload. To debug locally with a container database, start just SQL using `docker compose up -d sql` then `docker compose run --rm init`. Run BankApplication with the qa profile and load .env as environment variables. Stop the Compose backend before binding a local JVM to its port. The application reads SERVER_PORT for a local JVM, so align it with API_PORT if customized. For direct TestNG runs set the working directory to the module. Use Maven for complete listeners and report paths.

## Authentication and sample request

Supply a valid new email, name and generated password in Swagger or [Postman](postman/README.md). Login as a customer, click Authorize and paste the JWT alone. Create two accounts and use the admin token for a simulated deposit. Return to the owner token to send funds. Use the IDs from the responses.

```http
POST /api/v1/transactions/transfer HTTP/1.1
Content-Type: application/json
Authorization: Bearer <customer-token>
Idempotency-Key: tara-payment-1

{"sourceId":11,"destinationId":12,"amount":10.25}
```

An example 200 response follows.

```json
{"id":15,"kind":"TRANSFER","sourceId":11,"destinationId":12,"amount":10.25,"status":"POSTED","createdAt":"2026-03-09T12:05:27.120561"}
```

Replay the same request. Compare the ID and both balances. Reuse the key with a different amount and expect 409. [API examples](docs/API.md) describe every body, status, data type and error.

## API reference

| Method | Path | Access | Body | Success |
|---|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register | 201 `CustomerView` |
| POST | `/api/v1/auth/login` | Public | Login | 200 `Session` |
| GET | `/api/v1/auth/me` | Signed in | — | 200 `Principal` |
| GET | `/api/v1/customers/me` | Customer | — | 200 `CustomerView` |
| PUT | `/api/v1/customers/me` | Customer | Profile | 200 `CustomerView` |
| GET | `/api/v1/admin/customers` | Admin | — | 200 `Listing<CustomerView>` |
| GET | `/api/v1/admin/customers/{id}` | Admin | — | 200 `CustomerView` |
| POST | `/api/v1/accounts` | Customer | Empty | 201 `AccountView` |
| GET | `/api/v1/accounts` | Customer | — | 200 `Listing<AccountView>` |
| GET | `/api/v1/accounts/{id}` | Customer | — | 200 `AccountView` |
| GET | `/api/v1/accounts/{id}/balance` | Customer | — | 200 `Balance` |
| PATCH | `/api/v1/admin/accounts/{id}/status` | Admin | ChangeStatus | 200 `AccountView` |
| POST | `/api/v1/transactions/deposit` | Admin | Cash | 200 `Receipt` |
| POST | `/api/v1/transactions/withdraw` | Customer | Cash | 200 `Receipt` |
| POST | `/api/v1/transactions/transfer` | Customer | Transfer | 200 `Receipt` |
| GET | `/api/v1/transactions/{id}` | Customer | — | 200 `Receipt` |
| GET | `/api/v1/accounts/{id}/transactions` | Customer | — | 200 `Listing<Receipt>` |
| POST | `/api/v1/beneficiaries` | Customer | Payee | 201 `BeneficiaryView` |
| GET | `/api/v1/beneficiaries` | Customer | — | 200 `Listing<BeneficiaryView>` |
| DELETE | `/api/v1/beneficiaries/{id}` | Customer | — | 204 `void` |
| GET | `/api/v1/admin/transactions` | Admin | — | 200 `Listing<Receipt>` |
| GET | `/api/v1/admin/audit-logs` | Admin | — | 200 `Listing<AuditView>` |
| GET | `/actuator/health` | Public | — | 200 Health |

## Run selected checks

Use `.\mvnw.cmd` on Windows in place of `./mvnw`. Run live suites against this project's local QA instance only. Maven without the live profile skips external tests. The default backend verify may start an isolated Testcontainers database. Use a single writer suite at a time.

```bash
./mvnw -B -ntp clean verify
./mvnw -pl banking-backend -Dtest=ServiceTest test
./mvnw -Plive -pl api-automation -Dgroups=functional test
./mvnw -Plive -pl api-automation -Dgroups=performance -DMAX_RESPONSE_MS=3000 test
./mvnw -pl api-automation -am install -DskipTests
./mvnw -Plive -pl database-testing test
./mvnw -Plive -pl database-testing -Dtest=WorkflowTest test
./mvnw -Plive -pl api-automation,database-testing clean verify
npm run newman
```

For Postman, import the [collection](postman/BankAPI.postman_collection.json) and a local environment. Set the private adminPassword value, select the JSON data file and run all folders in order. See [Postman instructions](postman/README.md).

## Reports and CI

Run `.\scripts\generate-reports.ps1` or `bash scripts/generate-reports.sh` after all suites. Open the following from the repository root.

| Evidence | Location or command |
|---|---|
| Combined counts and timings | `reports/summary.json` |
| Allure | `npx --no-install allure open reports/allure` |
| TestNG | `api-automation/target/surefire-reports/index.html` and `database-testing/target/surefire-reports/index.html` |
| Backend line and branch coverage | `banking-backend/target/site/jacoco/index.html` |
| Newman | `reports/newman.html` and `reports/newman.json` |
| Requests, durations and database assertions | Each external module's `target/evidence.log` |

The [GitHub Actions workflow](.github/workflows/bankqa.yml) runs on pushes, pull requests and manual dispatch. It caches Maven and npm packages, initializes SQL Server, builds and tests the backend, verifies readiness, runs external suites, uploads logs and reports even on failures, then removes temporary containers on the hosted runner. Failed test commands fail the job. No production deployment is configured.

## Project layout

```text
banking-backend/   Spring Boot, Flyway, JUnit, Mockito and Testcontainers
api-automation/    Shared HTTP clients, schemas, TestNG suites and data readers
database-testing/  JDBC assertions and five cross-layer workflows
database/          Initialization, sample data, cleanup and 36 SQL queries
postman/           Collection, environments and data
docs/              Requirements, diagrams, test plan, Excel and interview guide
scripts/           Windows and Linux entry points with shared Node orchestration
reports/           Selected evidence and fresh local reports
.github/workflows/ CI configuration
.mvn/wrapper/      Maven distribution settings
```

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

## QA materials

Start with [requirements](docs/BUSINESS_REQUIREMENTS.md), [SRS](docs/SOFTWARE_REQUIREMENTS.md), [test plan](docs/TEST_PLAN.md) and [API strategy](docs/API_TESTING_STRATEGY.md). Review [manual cases](docs/outputs/bankqa/Manual_Test_Cases.xlsx), [traceability](docs/outputs/bankqa/Requirement_Traceability_Matrix.xlsx), [defect tracker](docs/outputs/bankqa/Defect_Tracker.xlsx) and [Jira template](docs/Jira_Defects.csv). Checklists cover [smoke](docs/SMOKE_CHECKLIST.md), [regression](docs/REGRESSION_CHECKLIST.md) and [database](docs/DATABASE_CHECKLIST.md) testing.

## Limitations and next steps

This synthetic lab uses a privileged SQL login and a trusted local certificate. Keep it on loopback and never use real customer details or secrets. The local timing check provides one measurement, without a production SLA. Beneficiaries are optional. Only transfers have replay protection. Test data remains for investigation unless the scoped cleanup option is selected. Potential extensions include least-privilege runtime and migration logins, immediate session revocation, pagination under concurrent changes and replay protection for cash endpoints.

[MIT license](LICENSE)
