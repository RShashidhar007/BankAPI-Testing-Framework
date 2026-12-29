# Regression checks

- [ ] Repeat smoke checks on fresh identities and rerun the full build.
- [ ] Retest email normalization, unknown fields, password limits and expired JWTs.
- [ ] Test cross-user profile, balance, history, receipt, beneficiary and admin permissions.
- [ ] Confirm page size limits, stable order and empty page behavior.
- [ ] Check deposit and withdrawal boundaries, precision, exact exhaustion and overflow.
- [ ] Verify inactive source and destination, same account, missing target and post-debit rollback.
- [ ] Exercise competing withdrawals, opposite transfers, simultaneous replay and changed payload.
- [ ] Review schema validation for all nine response shapes.
- [ ] Compare HTTP history and SQL ledger. Check audit actor and target.
- [ ] Review five workflows, Newman assertions, test failures, skips and JaCoCo scope.
- [ ] Recheck fixed defects and retain observed results separately from planned cases.
