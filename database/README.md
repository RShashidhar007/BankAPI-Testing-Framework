# BankQA_DB

Compose mounts this directory read-only. Its init service runs init.sql only against the project's SQL Server. Spring Boot executes [V1](../banking-backend/src/main/resources/db/migration/V1__bank.sql) via Flyway before JPA starts. Hibernate never creates the schema. Run verification.sql in SSMS and compare Q14 and Q35 after a test run. Q7, Q8, Q14–18 and Q21–25 should normally be empty. Q26 may include unfunded accounts. Q29 and Q30 also identify discrepancies.

The qa profile provisions the admin and demo identities once. For a repeatable example run sample-data.sql in BankQA_DB after startup. It creates one zero-balance demo account if absent. Supply credentials through the environment, never in SQL files. For command line use in the project root, substitute the chosen script name in this command.

```sh
docker compose exec -T sql bash -c 'SQLCMDPASSWORD="$MSSQL_SA_PASSWORD" /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -C -b -d BankQA_DB -i /scripts/verification.sql'
```

Cleanup is opt-in. Review the test IDs, copy cleanup.sql to a query window connected to BankQA_DB and replace ENTER_RUN_ID with exactly the 12 lowercase hexadecimal characters printed by TestCleanup. Run as one batch in a fresh connection. A name mismatch, cross-run transfer or foreign key conflict aborts cleanup. The script never targets demo accounts or Newman data. It makes no attempt to reset identity values. Java suites accept `-Dcleanup=true` to do the same for their own fresh run. Keep normal runs for reconciliation.
