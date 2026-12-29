# Database review

- [ ] Confirm BankQA_DB and SQL Server engine version in Q1. Check the port against .env.
- [ ] Check Q31 for successful migrations. Review foreign keys, uniqueness and check constraints in V1.
- [ ] Verify Q25 has no disabled constraints and Q27 returns decimal(19,2) for both columns.
- [ ] Register a synthetic user. Check Q4 and Q19 for correct ownership and role. Never export the hash column.
- [ ] Confirm Q7, Q8, Q17 and Q24 return no duplicate groups.
- [ ] Post a deposit, withdrawal and transfer. Check Q13 by account. Q14 and Q15 should be empty.
- [ ] Confirm a rejected movement produces no extra transaction, key or balance change.
- [ ] Compare Q20 and Q30 with the latest posting. Review Q23 for timestamps.
- [ ] Run Q35 with writes paused. Holdings must equal net external funding.
- [ ] Before optional cleanup, record the exact test run prefix and retain required evidence. Avoid external links to disposable accounts.
