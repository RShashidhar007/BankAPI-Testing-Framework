# Smoke checks

- [ ] SQL and backend containers are healthy. The init service completed successfully.
- [ ] GET /actuator/health returns UP and Swagger displays the routes.
- [ ] Register a fresh customer. Verify login, CUSTOMER role and profile.
- [ ] Open an ACTIVE account with zero balance. Attempt a customer deposit and expect 403.
- [ ] Log in as admin, credit INR 100, withdraw INR 20 as owner and confirm INR 80.
- [ ] Transfer INR 30 to a second account and replay the same key. Confirm one transfer and INR 50 plus INR 30.
- [ ] Reconcile the accounts in Q14. Check the receipt in both histories.
- [ ] Inspect evidence for redaction before sharing it.
