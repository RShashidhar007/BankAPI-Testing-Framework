# Software requirements specification

## Runtime boundary

Spring Boot runs on Java 21 and binds to port 8080 in Compose. The SQL Server 2022 database is BankQA_DB, exposed on host loopback port 1434 by default. Flyway owns schema changes. All simulated data remains in a dedicated persistent volume. The project starts from generated environment values and unchanged migrations.

## Interfaces and acceptance

| ID | Behavior | Business rules |
|---|---|---|
| S-01 | Normalize email to lower case, enforce required JSON fields, hash passwords, and issue JWT sessions with a default 1,800-second lifetime. | BR-01–03 |
| S-02 | Resolve ownership using authenticated user ID and linked customer. Only names are editable. Lists use bounded, deterministic pagination. | BR-04–08 |
| S-03 | Open active accounts at zero, restrict status changes and credits to the QA administrator, and reject unknown states. | BR-07–10 |
| S-04 | Use BigDecimal and decimal(19,2). Credits must fit, withdrawals must be covered, and fractions below one paisa are invalid. | BR-11–14 |
| S-05 | Serialize transfer keys per sender and acquire both account update locks in numerical order. Commit both balances, a receipt, audit and request together. | BR-12–16 |
| S-06 | Link payees by account ID. A deleted link cannot remove the account or its history. | BR-17 |
| S-07 | Return typed DTOs, standardized errors and DB-aware health. Record local latency separately from business assertions. | BR-18–19 |
| S-08 | Persist relationships, creation and modification times, uniqueness and numeric checks in SQL Server. | BR-20 |

## State and failure handling

An account supports ACTIVE to INACTIVE and the reverse. Reading history remains possible while inactive. A successful operation produces one POSTED transaction. A rejected operation produces no transaction. Spring rolls back unchecked exceptions. A committed transfer may be replayed after a state change because replay retrieves existing evidence. No replay guarantee applies to deposits or withdrawals.

The API accepts only synthetic identities. The embedded test administrator requires the qa profile. API clients never receive a stored password or hash. Request evidence excludes authorization headers and authentication bodies. The [HTTP contract](API.md) and [schema](../banking-backend/src/main/resources/db/migration/V1__bank.sql) define exact field names and values.
