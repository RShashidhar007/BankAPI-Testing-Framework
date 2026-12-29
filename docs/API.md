# HTTP contract

Use the local base URL from .env, normally http://127.0.0.1:8080. The interactive [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html) reads [OpenAPI JSON](http://127.0.0.1:8080/v3/api-docs). Paths below exclude the documentation endpoints.

| Method | Path | Access | Body | Success |
|---|---|---|---|---|
| POST | `/api/v1/auth/register` | Public | Register | 201 `CustomerView` |
| POST | `/api/v1/auth/login` | Public | Login | 200 `Session` |
| GET | `/api/v1/auth/me` | Signed in | — | 200 `Principal` |
| GET | `/api/v1/customers/me` | Customer | — | 200 `CustomerView` |
| PUT | `/api/v1/customers/me` | Customer | Profile | 200 `CustomerView` |
| GET | `/api/v1/admin/customers` | Admin | — | 200 `Listing<CustomerView>` |
| GET | `/api/v1/admin/customers/{id}` | Admin | — | 200 `CustomerView` |
| POST | `/api/v1/accounts` | Customer | Empty | 201 `AccountView` |
| GET | `/api/v1/accounts` | Customer | — | 200 `Listing<AccountView>` |
| GET | `/api/v1/accounts/{id}` | Customer | — | 200 `AccountView` |
| GET | `/api/v1/accounts/{id}/balance` | Customer | — | 200 `Balance` |
| PATCH | `/api/v1/admin/accounts/{id}/status` | Admin | ChangeStatus | 200 `AccountView` |
| POST | `/api/v1/transactions/deposit` | Admin | Cash | 200 `Receipt` |
| POST | `/api/v1/transactions/withdraw` | Customer | Cash | 200 `Receipt` |
| POST | `/api/v1/transactions/transfer` | Customer | Transfer | 200 `Receipt` |
| GET | `/api/v1/transactions/{id}` | Customer | — | 200 `Receipt` |
| GET | `/api/v1/accounts/{id}/transactions` | Customer | — | 200 `Listing<Receipt>` |
| POST | `/api/v1/beneficiaries` | Customer | Payee | 201 `BeneficiaryView` |
| GET | `/api/v1/beneficiaries` | Customer | — | 200 `Listing<BeneficiaryView>` |
| DELETE | `/api/v1/beneficiaries/{id}` | Customer | — | 204 `void` |
| GET | `/api/v1/admin/transactions` | Admin | — | 200 `Listing<Receipt>` |
| GET | `/api/v1/admin/audit-logs` | Admin | — | 200 `Listing<AuditView>` |
| GET | `/actuator/health` | Public | — | 200 Health |

## Authentication flow

1. Generate a unique synthetic email and a password meeting BR-02. Send JSON with Content-Type application/json. Registration returns a customer profile. Supplying a role or another unknown field fails validation.
2. Login returns a signed JWT, lifetime in seconds and user identity. Use `Authorization: Bearer <token>` on protected operations. In Swagger's Authorize dialog paste only the token. The server verifies signature, issuer and expiry before checking the role and object ownership. Use login again after 401. No refresh tokens or logout state are stored.
3. The qa profile creates admin@bankqa.test and demo@bankqa.test from ADMIN_PASSWORD and DEMO_PASSWORD on their first startup. Retain the .env for the lifetime of the volume. An admin may fund accounts and change state. Use a customer session for other non-admin actions.
4. Send a fresh `Idempotency-Key: tara-payment-1` on a new transfer. Use 1–80 letters, digits, underscores or hyphens. Repeat the same key, accounts and numeric amount to retrieve the first receipt. A successful key remains reserved for that user. A failed attempt does not consume a key.

## Example JSON inputs

Use the same locally generated value for both occurrences of {{freshPassword}}. All identifiers below illustrate a possible run. Replace them with actual response IDs. Empty accepts no body or an empty JSON object.

| Body | Example |
|---|---|
| `Register` | `{"email":"tara-1@bankqa.test","password":"{{freshPassword}}","fullName":"Tara Sen"}` |
| `Login` | `{"email":"tara-1@bankqa.test","password":"{{freshPassword}}"}` |
| `Profile` | `{"fullName":"Tara Dev"}` |
| `Empty` | `{}` |
| `ChangeStatus` | `{"status":"INACTIVE"}` |
| `Cash` | `{"accountId":11,"amount":50.25}` |
| `Transfer` | `{"sourceId":11,"destinationId":12,"amount":10.25}` |
| `Payee` | `{"accountId":12,"nickname":"Riya"}` |

## Example responses

| Type | Example |
|---|---|
| `Principal` | `{"id":8,"email":"tara-1@bankqa.test","role":"CUSTOMER"}` |
| `Session` | `{"token":"[redacted]","expiresIn":1800,"user":{"id":8,"email":"tara-1@bankqa.test","role":"CUSTOMER"}}` |
| `CustomerView` | `{"id":7,"userId":8,"fullName":"Tara Sen"}` |
| `AccountView` | `{"id":11,"accountNumber":"fdcc60de11bf425384767303efe06e27","status":"ACTIVE","balance":0,"currency":"INR"}` |
| `Balance` | `{"accountId":11,"balance":40,"currency":"INR"}` |
| `Receipt` | `{"id":15,"kind":"TRANSFER","sourceId":11,"destinationId":12,"amount":10.25,"status":"POSTED","createdAt":"2026-03-09T12:05:27.120561"}` |
| `BeneficiaryView` | `{"id":9,"accountId":12,"nickname":"Riya"}` |
| `AuditView` | `{"id":38,"actorId":8,"action":"TRANSFER","targetId":15,"createdAt":"2026-03-09T12:05:27.121211"}` |
| `Health` | `{"status":"UP"}` |
| `Problem` | `{"status":409,"code":"INSUFFICIENT_FUNDS","message":"Insufficient funds"}` |
| `Listing<CustomerView>` | `{"items":[{"id":7,"userId":8,"fullName":"Tara Sen"}],"total":1,"page":0,"size":20}` |

A deposit receipt has kind DEPOSIT with sourceId null. A withdrawal has kind WITHDRAWAL with destinationId null. Amounts are numeric INR values with up to two decimal places. Timestamps represent UTC. A successful DELETE returns 204 with no body. Lists accept `?page=0&size=20&sort=id,desc`. Use id or createdAt, then asc or desc. The maximum page size is 100.

| HTTP | Meaning and caller action |
|---|---|
|400|Check JSON shape, required fields, name length, amount scale, sort field and transfer key.|
|401|Supply fresh login credentials or renew the bearer token. EXPIRED identifies a signed but expired token.|
|403|Use the owner or appropriate role. Only the two participants may view a transfer.|
|404|Check the account, transaction, beneficiary or customer ID.|
|409|Resolve a duplicate, insufficient funds, inactive account, balance overflow or conflicting key.|
|500|Record the operation, time and response code. Reconcile before retrying a cash operation.|

The [Postman collection](../postman/BankAPI.postman_collection.json) supplies executable examples for every path. Use [verification queries](../database/verification.sql) to compare persisted values.
