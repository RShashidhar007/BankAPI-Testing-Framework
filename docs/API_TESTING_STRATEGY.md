# API testing strategy

## Boundaries

TestNG depends on REST Assured clients, POJOs and JDBC. It has no dependency on the backend JAR. The database module reuses those clients to prepare data and then opens independent SQL Server connections. New methods receive fresh synthetic identities. There are no test-order prerequisites. Create both sender and receiver before a transfer. A class obtains one admin session after local health and identity checks. Do not run two suites writing to the same database simultaneously, since global directory and audit tests examine newest entries.

RequestSpecificationFactory supplies a loopback base, JSON, exact decimal parsing, disabled redirects and timeouts. Only the Compose test container can opt into the backend service alias with BANKQA_COMPOSE=true. The response factory checks status and JSON content type. JsonSchemaValidator loads nine draft-04 schemas from the classpath. The test listener logs class, method and result without headers or tokens. Authentication body evidence is suppressed even on failure. Use the assertion trace and HTTP status to diagnose authentication failures.

## Oracles

| Risk | Setup and comparison |
|---|---|
| Access | Create distinct customer tokens. Read another owner's data or try an admin action. Expect 403. A missing or expired session returns 401. |
| Precision | Use decimal strings and BigDecimal comparisons. Test 0.01, one paisa above balance, scale three and credit overflow. |
| Partial write | Fill the destination to the decimal maximum. Transfer one unit. Check the 409 response, both persisted balances and absence of a committed request. |
| Concurrency | Release two local requests from a barrier. Assert exact response codes, ledger cardinality and sum of balances after both return. |
| Replay | Retry the original key and amount, then vary the amount. Verify original ID and one persisted debit. |
| Time | Run PerformanceTest independently, measure a warmed balance GET and compare with MAX_RESPONSE_MS. The measurement represents this run on this host only. |

Run classes individually with `./mvnw -Plive -pl api-automation -Dtest=TransferTest test`. The functional and performance groups are independent. The full run includes both. Set API_PORT, DB_PORT and MAX_RESPONSE_MS by Maven -D properties, then environment variables, then .env or qa.properties in descending precedence. A supplied BASE_URL overrides URL construction. Use the same SQL port as Compose.

## Cross-layer workflows

| ID | Steps | Oracle |
|---|---|---|
| E2E-01 | Register, login, open, admin deposit 100, check, withdraw 30 | HTTP and SQL show 70 with two movements. |
| E2E-02 | Create two owners, deposit 100, send 40 | 60 and 40, shared history ID and one SQL transfer. |
| E2E-03 | Try to withdraw 1 from empty account | INSUFFICIENT_FUNDS, zero balance and no debit. |
| E2E-04 | Send 10 of 40 twice with the same key | One receipt and debit, balances 30 and 10. |
| E2E-05 | Suspend a funded account, attempt debit, reactivate, retry | Rejection leaves 20, then 10 and ACTIVE in SQL. |

The detailed [matrix](outputs/bankqa/Requirement_Traceability_Matrix.xlsx) identifies the cases for each requirement. Re-run a rejected request with identical data only when the endpoint supports replay. Review cash history before any manual retry.
