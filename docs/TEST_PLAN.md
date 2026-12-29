# BankAPI test plan

## Release decision

The QA reviewer should be able to trace a posted balance to its receipt, database rows and audit event. The highest risks are unauthorized movement, duplicate debit, lost updates and a partial transfer. Treat a reproducible occurrence of any of these as a release blocker. Verify validation, privacy, availability and usability before demonstrating the portfolio.

## Scope and ownership

| Layer | Performer | Evidence and decision |
|---|---|---|
| Services | Developer | JUnit, Mockito and JaCoCo verify calculations and validation paths. |
| Persistence | Developer and tester | Testcontainers exercises actual migrations, rollback and replay on SQL Server. |
| HTTP | Automation tester | TestNG and REST Assured cover role boundaries, schemas, business rules and errors. |
| Database | Automation tester | JDBC checks committed state independently and rolls back constraint probes. |
| Collection | Tester | Newman runs a signed-in two-customer journey. |
| Manual | Reviewer | Use the workbook to record observed results with evidence references. |

Real users, external targets, operational banking, destructive recovery tests and production load are out of scope.

## Execution sequence

1. Confirm Docker, Java 21, Node and the project ports. Generate local configuration using setup, then start. Check health, Swagger and the active migration. Verify only synthetic accounts are present.
2. Run the [smoke checklist](SMOKE_CHECKLIST.md). Record the environment, commit and UTC execution window. Start new test data for each manual case. Consult [API examples](API.md) and the ready-made collection for each path.
3. Run the full automated suite. Group results by class in Allure. Verify that skipped Testcontainers tests are explained. Use [database checks](DATABASE_CHECKLIST.md) to investigate unexpected results.
4. Review [regression](REGRESSION_CHECKLIST.md) after fixes. Rerun the failing case independently first, then the affected layer, then the whole suite.
5. Record the result and coverage using reports/summary.json and the manual status column. Preserve a redacted request, response and relevant SQL result for every reproducible defect.

## Exit and triage

Exit when all planned automated suites pass without unexplained skips, balance discrepancies are zero, and any open issues are disclosed with owner and impact. A complete manual sign-off additionally requires an observed result for every in-scope case. The initial workbook is intentionally unexecuted.

Critical means money or access integrity is compromised. Major means a core workflow is blocked. Minor means a limited behavior is incorrect. Trivial means a presentation issue. Prioritize by impact and reproducibility. Log only observed issues in [Defect Tracker](outputs/bankqa/Defect_Tracker.xlsx). Map the CSV Summary, Issue Type, Description and Priority to Jira and map optional evidence fields to local custom fields. Use Open, In progress, Fixed, Verified and Closed, or Reopened if retesting fails.
