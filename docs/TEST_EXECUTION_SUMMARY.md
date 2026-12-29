# Test execution summary

On 28 December 2026, local verification ran on Windows 11, Java 21, Maven Wrapper 3.9.11 and Docker Desktop with SQL Server 2022 Developer 16.0.4335.5. The totals combine the successful backend verification with the subsequent clean live-suite rerun and refreshed Newman results.

| Suite | Tests | Passed | Failed | Skipped | Seconds |
|---|---:|---:|---:|---:|---:|
| JUnit service tests | 11 | 11 | 0 | 0 | 14.398 |
| SQL Server integration tests | 2 | 2 | 0 | 0 | 126.525 |
| REST Assured | 114 | 114 | 0 | 0 | 94.724 |
| JDBC and cross-layer workflows | 35 | 35 | 0 | 0 | 46.354 |
| **All Java cases** | **162** | **162** | **0** | **0** | **282.001** |

Newman passed **127 of 127 assertions** across 40 requests in 6.621 seconds. JaCoCo measured **59.67% line coverage** in the backend test JVM.

## How the totals were measured

- The HTTP suite includes 113 functional cases and one performance case. The performance request took 21 ms against a configured local limit of 3,000 ms. This single observation describes the local host.
- The database suite contains 30 JDBC cases plus five HTTP-to-SQL workflows. Allure reports the 149 TestNG cases. JUnit reports 11 service cases and two integration cases. The independent Docker replay exercise repeated API-081 and contributes no extra case.
- The Java duration adds Surefire suite times, including Testcontainers startup and excluding Maven build overhead. Newman measures its own collection duration. Assertions and requests are separate measures.
- The final evidence contains no failed or skipped Java tests. Newman recorded no failed or pending checks. All 115 manual cases remain **Not Executed** with blank observations.

## TestNG breakdown

| Test class | Passed | Failed | Skipped |
|---|---:|---:|---:|
| AccountTest | 14 | 0 | 0 |
| AuthenticationTest | 15 | 0 | 0 |
| BeneficiaryTest | 7 | 0 | 0 |
| ContractTest | 11 | 0 | 0 |
| CustomerTest | 11 | 0 | 0 |
| DepositTest | 11 | 0 | 0 |
| HistoryTest | 10 | 0 | 0 |
| PerformanceTest | 1 | 0 | 0 |
| TransferTest | 21 | 0 | 0 |
| WithdrawalTest | 13 | 0 | 0 |
| DatabaseTest | 30 | 0 | 0 |
| WorkflowTest | 5 | 0 | 0 |

## Evidence and interpretation

JaCoCo recorded 219 of 367 lines, 32 of 90 branches and 1,081 of 2,010 instructions. HTTP tests run against a separately packaged application outside the instrumented JVM.

View the [Allure report](../reports/verified/allure.html), [API cases](../reports/verified/api-automation.html), [database cases](../reports/verified/database-testing.html), [replay evidence](../reports/verified/replay-evidence.txt), [Newman report](../reports/verified/newman.html), [coverage CSV](../reports/verified/jacoco.csv) or [machine-readable summary](../reports/verified/summary.json). Open downloaded HTML locally.

## Run history and defects

The first live API run passed 114 cases. A later full script invocation passed its backend tests, then recorded 107 passes and seven [customer timeouts](../reports/verified/prior-timeouts.txt). Docker was extracting the optional runner image at the same time. Maven skipped downstream database execution and the command returned failure. The final live verification ran after the competing work finished, retaining the original 20-second socket timeout.

| ID | Observation | Fix and evidence |
|---|---|---|
| QA-001 | The aggregate included 35 prior database results after Maven skipped that module. | Clean all modules before verification. In a separate reactor copy, the pre-run clean removed four previous XML results. [Regression evidence](../reports/verified/report-regression.txt) |
| QA-002 | Building the optional tests image failed because the build context excluded database/cleanup.sql. | Include the database directory. A rebuilt container passed the isolated replay case and cleanup left zero rows for its user prefix. [Runner evidence](../reports/verified/runner-check.txt) |

Both issues appear in the [defect tracker](outputs/bankqa/Defect_Tracker.xlsx). During development, an overlapping packaging command also encountered an empty JAR. A clean, serialized backend build passed. No unresolved application defect was reproduced in the final suite.
