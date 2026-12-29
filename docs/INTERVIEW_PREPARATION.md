# BankAPI interview guide

## 30-second introduction

I built a synthetic banking API and tested it at three levels. REST Assured checks what a customer sees. JDBC checks what SQL Server committed. JUnit and Mockito isolate the service rules. My favorite demonstration is a transfer retried after a lost response. I show the original receipt, the unchanged second balance and the single transfer row. That gives me a concrete way to explain idempotency and reconciliation.

## Two-minute explanation

I wanted to answer a practical QA question. If an API reports success, did the database move the correct amount exactly once? I designed a small Spring Boot application for synthetic INR accounts. Customers register, sign in, create accounts, make withdrawals and transfers, and save beneficiaries. Only the QA administrator can simulate a deposit or suspend an account. JWT identifies the caller and the service checks who owns each object.

I separated the application from its tests in Maven. My TestNG cases use REST Assured over HTTP, so they also exercise serialization, validation, security and routing. I use Hamcrest to compare values and JSON Schema to verify contracts. The JDBC module creates its own data through the API and then queries SQL Server directly. I can show a balance, a movement and an audit row for the same request.

Two cases illustrate why that separation matters. First I give two withdrawals a combined value greater than the available balance and start them together. Only one can succeed. Then I fill the destination to its decimal limit and attempt a transfer. The service debits the source before credit validation fails. I check that the original balances and ledger are intact after rollback.

I also created a Postman journey, a Newman runner, manual cases and a traceability matrix. Docker Compose starts SQL Server and the app. GitHub Actions is configured to run the same checks. My report separates test cases, Newman assertions, manual status and JaCoCo coverage, so I can describe exactly what I verified.

## Architecture and technology walkthrough

Follow the [three diagrams](ARCHITECTURE.md) while explaining these boundaries.

1. Java 21 supplies records, BigDecimal and concurrency primitives. Maven's reactor builds the application, independent QA library and database suite. The wrapper pins Maven. Git tracks migrations and tests together.
2. Spring Boot assembles the web server, Data JPA, Hibernate and Actuator. Spring Web binds requests to DTOs. Bean Validation rejects invalid input. Controller advice maps failures to safe Problem objects. Springdoc builds the OpenAPI contract for Swagger UI.
3. Spring Security runs a bearer filter. A successful BCrypt comparison allows JJWT to sign a session. The filter verifies the signature, issuer and expiry, then grants the role. An owner check in the service links the JWT user ID to the account's customer ID.
4. Spring Data repositories load the affected rows. SQL Server holds update locks inside the Spring transaction. Transfers lock the sender for key lookup and both accounts in ascending order. The service makes a debit, credit, movement, audit and key mapping. Failure rolls back the transaction. A unique constraint prevents duplicate mappings.
5. Flyway applies V1 before Hibernate starts. SQL Server stores exact decimals and checks foreign keys. JDBC opens a different connection and binds parameters in PreparedStatement. A rollback in the constraint tests protects fixtures even if an invalid write unexpectedly succeeds.
6. REST Assured builds requests from specifications, sends them to the real endpoint and returns a Response. TestNG manages fixtures, groups and result listeners. Hamcrest checks values and JSON Schema Validator checks required fields and types. Apache POI reads workbook rows for independent review.
7. Postman pre-request scripts create test values. Test scripts extract tokens and IDs into run-local variables. Newman executes the collection from Node and exports only safe assertion metadata. Allure displays the TestNG cases. JaCoCo reports instrumented backend coverage.
8. Docker Compose gives the backend a persistent local database, while Testcontainers starts a disposable SQL Server for integration tests. JUnit 5 and Mockito cover isolated behavior. GitHub Actions builds on push, pull request or manual dispatch, waits for readiness, runs the suites and retains evidence. Deployment to a public service is outside the workflow.

## Challenges to explain

- An early pair of simultaneous builds wrote the same JAR and one packaging task failed. Separate verification steps and a clean build removed that race.
- A test selector applied across the reactor searched the API module for database classes. Installing the shared QA library first allows a database-only run.
- Container startup can consume much more time than the assertions. Readiness polling and independent timing avoid reporting startup as API latency.
- Raw collection exports can include authentication state. The report writer retains status, paths, timings and assertion names only.

## 50 project questions

1. **What problem does the project solve?** It checks that an API success corresponds to the correct committed banking records.
2. **Why use a simulation?** I can reproduce exact balances, errors and simultaneous requests with synthetic data.
3. **Where is the boundary of an API test?** The test sends HTTP and receives JSON. It never calls a backend service.
4. **Why use a multi-module build?** One Java version and dependency model serve three modules with independent responsibilities.
5. **What is a DTO?** It defines the request or response fields without exposing persistence objects.
6. **Where is validation performed?** Bean Validation checks input shape, services check invariants and SQL constraints enforce stored values.
7. **How do you keep passwords private?** BCrypt hashes them and the evidence filter excludes authentication payloads.
8. **What makes an email unique?** The service normalizes case and SQL Server enforces a case-insensitive unique column.
9. **Can a customer select ADMIN?** No. The registration DTO rejects extra fields and the service assigns CUSTOMER.
10. **What does the JWT represent?** A signed, expiring identity with user ID, email, issuer and role.
11. **When does the API return 401?** The session is missing, invalid or expired, or login credentials are incorrect.
12. **When does it return 403?** An authenticated principal lacks the role or ownership required for an operation.
13. **Who may simulate a deposit?** A QA administrator with a valid token.
14. **How does an account open?** The owner gets an ACTIVE account, a generated number and zero INR.
15. **What is the difference between ID and account number?** ID is the database key used in resource paths. The separately generated account number is unique.
16. **Why BigDecimal?** It represents decimal amounts exactly when constructed from decimal text.
17. **Why reject a third decimal?** Rounding would change the supplied amount without the caller's consent.
18. **How is an overdraft checked?** Read the locked balance, compare it to the withdrawal and reject insufficient funds.
19. **What happens to inactive accounts?** Owners may view them but new credits, debits and transfers are refused.
20. **What does a transfer receipt contain?** An ID, both account IDs, type, amount, status and UTC timestamp.
21. **How many rows represent one transfer?** One movement references both accounts, with a separate request mapping and audit entry.
22. **How do you verify both sides?** Compare both balances and both histories, then query the same transfer by ID.
23. **What does idempotency mean here?** Retrying an accepted key with the original payload returns its prior receipt.
24. **What happens when an amount changes under a used key?** The service responds with 409 and leaves the first transaction intact.
25. **What is a beneficiary?** An owner-specific nickname linked to an existing account.
26. **What happens when a beneficiary is removed?** Only the saved link disappears. The account and ledger remain.
27. **How is paging tested?** Create known records and compare page size, offset, total and returned IDs.
28. **How is sorting tested?** Compare order of known records in a controlled account or check monotonic IDs.
29. **What does an audit capture?** The acting user, action, target object ID and UTC timestamps.
30. **Why use Flyway?** A versioned migration produces the same tables and checks on a fresh database.
31. **Why avoid automatic schema updates?** Explicit migration history makes schema changes reproducible and reviewable.
32. **What is a primary key example?** UserRoles uses the pair of user_id and role_id.
33. **What is a foreign key example?** Accounts.customer_id must identify an existing customer.
34. **Why use JDBC separately?** It can expose an incorrect API response or a change that failed to persist.
35. **How are SQL injection risks reduced in tests?** Prepared statements bind values separately from SQL text.
36. **How does REST Assured help?** It builds reusable requests and supports fluent assertions and JSON extraction.
37. **What does Hamcrest contribute?** Readable checks for equality, collection membership, size and order.
38. **Why TestNG?** It groups functional and performance cases and provides setup hooks and listeners.
39. **What does a JSON Schema catch?** Missing properties, wrong data types and unexpected fields in a response.
40. **What does a schema miss?** A numeric balance can still be wrong. I calculate the expected result independently.
41. **How are tests isolated?** Each case creates new customers and accounts. Only the administrator session is reused per class.
42. **How do you run one workflow?** Use the database module with the WorkflowTest class after installing the QA client library.
43. **How does Newman use Postman data?** It runs the saved collection with an environment and iteration data, then records assertions.
44. **What is mocked?** Service unit tests use mock repositories and collaborators to isolate logic.
45. **What is integrated with Testcontainers?** The actual service, Spring transaction proxy, Hibernate, Flyway and SQL Server.
46. **What does JaCoCo measure?** Executed Java bytecode in the instrumented backend test JVM.
47. **What does Allure show?** Test names, status, duration, failures and redacted HTTP attachments.
48. **What did you measure for performance?** One local balance GET after setup against a configurable time budget.
49. **How are manual cases traced?** Each workbook row has a requirement ID and a matching automated case where applicable.
50. **How would you report a bug?** Reproduce with new data, record expected and observed results, classify impact and attach sanitized evidence.

## 20 technical follow-ups

1. **What if two transfers use the same key on different source accounts owned by one user?** The sender row serializes key lookup. A different source conflicts with the saved payload.
2. **Could two users use the same key?** Yes. Uniqueness covers the user and key together.
3. **Why not rely on a pre-insert duplicate check alone?** Both sessions could read an absent key. A lock and database uniqueness close that race.
4. **Why lock accounts in ascending ID order?** Opposite transfers attempt the same first lock, reducing cyclic waits.
5. **Does ROWLOCK guarantee there will never be deadlocks?** No. Lock escalation and unrelated resources can still cause contention. A production system needs bounded retry and monitoring.
6. **Why does the overflow test prove more than insufficient funds?** The first account has already been debited in memory when destination validation throws.
7. **What proves actual SQL rollback rather than a mocked exception?** A service call crosses the transactional proxy and a new read checks committed balances, request rows and movements.
8. **What if one credit request times out?** Read history before retrying. Cash endpoints have no idempotency contract.
9. **Why use compareTo for money?** It treats 1.0 and 1.00 as the same value. equals also compares scale.
10. **Why use UNION ALL in reconciliation?** Identical ledger amounts on separate rows must both count.
11. **Why use a left join to test empty histories?** An inner join hides accounts without matched transactions.
12. **How do you prove a SQL write failed for the intended reason?** Assert the JDBC vendor error number and roll back the probe in a finally block.
13. **How do you avoid leaking tokens in Newman reports?** Export selected fields from executions and omit the raw requests, responses and environment.
14. **Why is the expired-token fixture local only?** It uses the disposable test signing secret. Real signing material must stay outside tests.
15. **Can role changes invalidate a token immediately?** This stateless implementation trusts signed claims until expiry. Immediate revocation needs additional state or version checks.
16. **How do you know concurrency requests overlap?** A barrier releases both workers together. The test verifies the outcome but cannot guarantee a particular SQL scheduling order.
17. **Can all tests run in parallel without changes?** Global newest-row assertions assume a single suite writer. Parallel workers would need isolated databases or scoped queries.
18. **Why might large aggregate totals appear?** Overflow cases fund accounts to the decimal boundary. The data is synthetic and remains until scoped cleanup.
19. **Why is a green test run different from complete coverage?** Passing assertions cover selected behaviors. Untested branches and unexecuted manual cases remain visible.
20. **What happens if Docker is unavailable?** JUnit service tests can run. Report the container cases as skipped and do not claim live verification until SQL Server is available.

## 15 SQL interview exercises

Use BankQA_DB. Each answer is executable in SQL Server Management Studio. For movement queries, pause writers and compare the results for your own new account IDs.

### 1. Which database and server version are active?

```sql
SELECT DB_NAME() AS database_name, SERVERPROPERTY('ProductVersion') AS server_version;
```

Confirm the catalog and engine before reviewing records.

### 2. Which accounts are inactive?

```sql
SELECT id, account_number FROM Accounts WHERE status='INACTIVE';
```

Suspended accounts retain their previous balances.

### 3. Which customers have no accounts?

```sql
SELECT c.id,c.full_name FROM Customers c LEFT JOIN Accounts a ON c.id=a.customer_id WHERE a.id IS NULL;
```

A missing match becomes NULL on the account side.

### 4. Who owns each account?

```sql
SELECT a.id,c.full_name,u.email FROM Accounts a INNER JOIN Customers c ON a.customer_id=c.id INNER JOIN Users u ON c.user_id=u.id;
```

The join follows the account to its customer and login.

### 5. How many accounts does each customer own?

```sql
SELECT customer_id,COUNT(*) AS accounts FROM Accounts GROUP BY customer_id;
```

Each group represents a customer who has opened an account.

### 6. Who has more than one account?

```sql
SELECT customer_id,COUNT(*) AS accounts FROM Accounts GROUP BY customer_id HAVING COUNT(*)>1;
```

HAVING filters groups after counting.

### 7. Are normalized emails duplicated?

```sql
SELECT LOWER(email) AS email_key,COUNT(*) AS copies FROM Users GROUP BY LOWER(email) HAVING COUNT(*)>1;
```

Any row identifies an email collision.

### 8. Are account numbers duplicated?

```sql
SELECT account_number,COUNT(*) AS copies FROM Accounts GROUP BY account_number HAVING COUNT(*)>1;
```

Any row violates the account number rule.

### 9. Which balances exceed the mean?

```sql
SELECT id,balance FROM Accounts WHERE balance>(SELECT AVG(balance) FROM Accounts);
```

The scalar subquery supplies one overall mean.

### 10. How much moved per operation type?

```sql
SELECT kind,SUM(amount) AS volume,COUNT_BIG(*) AS posts FROM Transactions GROUP BY kind;
```

Transfer volume counts each movement once.

### 11. Which customers hold the largest totals?

```sql
WITH totals AS (SELECT customer_id,SUM(balance) AS funds FROM Accounts GROUP BY customer_id) SELECT TOP (10) customer_id,funds,DENSE_RANK() OVER (ORDER BY funds DESC) AS position FROM totals ORDER BY funds DESC,customer_id;
```

Equal totals receive the same rank.

### 12. What is each source account's latest debit?

```sql
WITH ranked AS (SELECT source_id,id,amount,ROW_NUMBER() OVER(PARTITION BY source_id ORDER BY id DESC) AS rn FROM Transactions WHERE source_id IS NOT NULL) SELECT * FROM ranked WHERE rn=1;
```

The first descending row is the newest debit for that source.

### 13. How can a ledger be reconstructed?

```sql
WITH legs AS (SELECT destination_id AS account_id,id,amount AS delta FROM Transactions WHERE destination_id IS NOT NULL UNION ALL SELECT source_id,id,-amount FROM Transactions WHERE source_id IS NOT NULL) SELECT account_id,id,SUM(delta) OVER(PARTITION BY account_id ORDER BY id ROWS UNBOUNDED PRECEDING) AS running_balance FROM legs ORDER BY account_id,id;
```

Each transfer contributes both a negative and a positive leg.

### 14. Which balances disagree with the ledger?

```sql
WITH legs AS (SELECT destination_id AS account_id,amount AS delta FROM Transactions WHERE destination_id IS NOT NULL UNION ALL SELECT source_id,-amount FROM Transactions WHERE source_id IS NOT NULL) SELECT a.id,a.balance,COALESCE(SUM(l.delta),0) AS expected FROM Accounts a LEFT JOIN legs l ON l.account_id=a.id GROUP BY a.id,a.balance HAVING a.balance<>COALESCE(SUM(l.delta),0);
```

An empty result means all stored balances reconcile.

### 15. Do transfers have exactly one request?

```sql
SELECT t.id,COUNT(r.id) AS matches FROM Transactions t LEFT JOIN TransferRequests r ON r.transaction_id=t.id WHERE t.kind='TRANSFER' GROUP BY t.id HAVING COUNT(r.id)<>1;
```

Every transfer should have exactly one persisted mapping.

## Interview demonstration

1. Before the interview, run setup, start and run-tests from the README. Leave the services running and save the result summary. Keep .env and the Postman console off-screen.
2. Show the Maven modules and the HTTP/JDBC boundary. Open health and Swagger. Point out the admin-only deposit.
3. Run the full Postman collection. Show customer A at INR 100 after credit, 80 after withdrawal and 50 after transfer.
4. Open the replay assertion. Compare receipt IDs and the receiver's INR 30. Show that the next suspended debit fails. Explain why the final balance changes to 45 only after reactivation.
5. In SSMS run Q13 for the ledger and Q14 for mismatches. Show the actual transfer key mapping without displaying authentication data.
6. Open TransferTest. Explain the two-worker barrier, expected outcomes, and the limitations of a single concurrency run.
7. Show the corresponding case and requirement in Excel, then show Allure and the coverage report. Point out that manual execution requires separate evidence.
8. Close with one improvement, such as cash-operation replay protection, and explain how you would test it. Stop the stack after the demonstration with the documented stop script.
