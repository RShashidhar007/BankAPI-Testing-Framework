# BankAPI final report

**R. Shashidhar** · [GitHub](https://github.com/RShashidhar007) · [Setup and API reference](README.md)

## Delivered

BankAPI contains **23 HTTP operations** in scope. Springdoc exposes 22 distinct method and path pairs under /api/v1 and Actuator supplies GET /actuator/health. The Postman collection exercises all 23. Documentation and framework endpoints are excluded from the application count.

The Java 21 application supports synthetic INR customers, BCrypt and JWT authentication, administrator controls, account status, funding, withdrawals, transfers, beneficiaries, pagination and audit history. SQL Server update locks and unique request mappings protect concurrent operations and transfer retries. Flyway version 1 successfully created the nine business tables in BankQA_DB.

Independent Maven modules exercise real HTTP and committed SQL state. The portfolio includes nine JSON schemas, 36 read-only SQL exercises, five combined workflows, 115 manual cases, a 20-requirement matrix, a two-entry defect tracker, checklists, Postman environments, Dockerfiles, a CI workflow and [interview preparation](docs/INTERVIEW_PREPARATION.md).

## Verified outcomes

| Suite | Tests | Passed | Failed | Skipped | Seconds |
|---|---:|---:|---:|---:|---:|
| JUnit service tests | 11 | 11 | 0 | 0 | 14.398 |
| SQL Server integration tests | 2 | 2 | 0 | 0 | 126.525 |
| REST Assured | 114 | 114 | 0 | 0 | 94.724 |
| JDBC and cross-layer workflows | 35 | 35 | 0 | 0 | 46.354 |
| **All Java cases** | **162** | **162** | **0** | **0** | **282.001** |

Newman passed **127 of 127 assertions** across 40 requests in 6.621 seconds. JaCoCo measured **59.67% line coverage** in the backend test JVM.

The JDBC suite includes **30 database tests plus five workflows**. The REST Assured count includes the separate latency check. All 162 automated Java cases executed. **115 manual cases remain unexecuted**. These totals combine the successful backend run and subsequent live rerun. The [execution summary](docs/TEST_EXECUTION_SUMMARY.md) includes failed attempts and per-class results.

| JaCoCo counter | Covered | Total | Coverage |
|---|---:|---:|---:|
| Lines | 219 | 367 | 59.67% |
| Instructions | 1,081 | 2,010 | 53.78% |
| Branches | 32 | 90 | 35.56% |

Coverage measures the backend's JUnit and Testcontainers JVM. The separately running Docker API is outside this measurement.

## Verification details

- Built the three Maven modules with Java 21 on Windows 11. Validated Compose including the optional test profile and built both Docker images.
- Confirmed SQL Server 2022 Developer build 16.0.4335.5 on host port 1434, Flyway success, Swagger UI and OpenAPI HTTP 200, and health UP. The existing Express service remained separate.
- Executed the sample SQL and all 36 query examples. In a reconciliation snapshot, total holdings and net funding were both INR 300000000000000802.02. Boundary tests deliberately use maximum decimal values.
- Independently executed a transfer replay inside the runner image and checked that its scoped cleanup left zero test users for the run. Verified the three Excel files by reopening, comparing cell data, inspecting frozen panes and filters, and reading them with Apache POI.
- Verified reporting formats, matching collection paths, links, archive contents and exclusion of generated credentials. See [saved evidence](reports/verified/summary.json).

## Problems found

QA-001 concerned stale database results after an upstream failure. QA-002 concerned a missing Docker build input. Both were fixed and independently verified. Seven timeout failures occurred during an additional run while the runner image was being prepared. The fresh live suites passed without changing their thresholds. See [history and diagnosis](docs/TEST_EXECUTION_SUMMARY.md).

## Reproduce

Install Docker Desktop with Linux containers, JDK 21 and Node.js with npm. From the extracted project in PowerShell run

```powershell
.\scripts\setup.ps1
.\scripts\start.ps1
.\scripts\run-tests.ps1
```

Linux equivalents are `bash scripts/setup.sh`, `bash scripts/start.sh` and `bash scripts/run-tests.sh`. The script includes report generation. To reproduce the final live rerun alone with Java 21 active, run `.\mvnw.cmd -B -ntp -Plive -pl api-automation,database-testing clean verify`, then `.\scripts\run-newman.ps1` and `.\scripts\generate-reports.ps1`.

## Remaining environment checks

The counts above describe local verification. See [GitHub Actions](https://github.com/RShashidhar007/BankAPI-Testing-Framework/actions/workflows/bankqa.yml) for the hosted result and artifacts for each commit. Windows PowerShell, the Git Bash wrapper and Linux containers were exercised. Native Linux host setup, SQL Server Express, IntelliJ and the Postman desktop UI were not independently tested. Import the verified collection as described in [Postman instructions](postman/README.md). Open the Excel files and record manual observations during a separate review. Keep synthetic data and secrets local. Limit simultaneous builds on memory-constrained hosts.

## Resume bullets

- Built a Java 21 and Spring Boot banking simulation with 22 REST operations, JWT role checks, atomic transfers and a nine-table SQL Server 2022 schema managed by Flyway.
- Automated 114 REST Assured and TestNG cases, 30 JDBC database checks and five end-to-end workflows, verifying balances, rollback, concurrent withdrawals and idempotent transfers.
- Executed 162 Java tests and 127 Newman assertions successfully in local verification, integrated Allure and JaCoCo reporting, and configured GitHub Actions for repeatable test runs.
