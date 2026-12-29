# Running the BankAPI collection

1. Start the qa stack. Import BankAPI.postman_collection.json and one environment. Local uses localhost and Docker uses the published loopback address. The desktop client or desktop agent needs access to that address.
2. Set baseUrl to the published origin, including API_PORT. The collection uses a local-only guard. Set adminPassword in the local secret value from your generated .env. Keep the shared value empty. Never export the populated environment.
3. Use Collection Runner with all ten folders in their saved order and one iteration. Select bank-data.json or bank-data.csv. The reference dataset funds INR 100. The expected balance assertions use that fixture.
4. The authentication folder generates fresh namespaced emails and temporary passwords for A and B. Tokens, account IDs, receipt ID and the transfer key are local runner variables. Chained requests require that run context. Use a new complete run to reset it.
5. Check 40 requests, including the same-key retry, rejected overdraft, denied customer deposit and suspend/reactivate flow. A final balance of INR 45 for A follows the 100 deposit, 20 withdrawal, 30 transfer and 5 withdrawal. B holds 30.
6. From the project root run `npm run newman`, `.\scripts\run-newman.ps1` or `bash scripts/run-newman.sh`. The script uses .env without persisting the admin password in Postman. Open reports/newman.html or inspect reports/newman.json. The JSON is an allowlisted summary generated through Newman's Node API so raw credentials, tokens and request bodies stay out of the reports. Any failed assertion, missing request or collection error produces a nonzero exit.

After changing data, update the linked balance assertions to match. Keep all data synthetic. The saved collection is a sequential workflow. For independent execution by scenario use REST Assured.
