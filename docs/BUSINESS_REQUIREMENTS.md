# Business requirements

A QA trainee needs a repeatable way to prove that a customer-facing balance, an HTTP receipt and SQL Server records agree. A synthetic customer manages accounts and payees. A test administrator supplies funds and investigates transactions. All balances start at zero. This exercise excludes real transfers, interest, identity checks, card data and payment networks.

| ID | Acceptance criterion |
|---|---|
| BR-01 | Register a customer with a mandatory name and a unique case-insensitive valid email address. |
| BR-02 | Require 10 to 72 printable non-space ASCII password characters including upper case, lower case and a digit. Store only a BCrypt hash. |
| BR-03 | Issue expiring signed tokens for valid logins. Public registration creates only CUSTOMER. Provision ADMIN only in the qa profile. |
| BR-04 | Allow customers to read and update only their own name. Trim it and require 2 to 80 characters. |
| BR-05 | Allow only administrators to browse customers, all receipts and audit events. Record successful mutations with actor and target. |
| BR-06 | Use zero-based pages, 1 to 100 items and deterministic ascending or descending id or createdAt order. |
| BR-07 | Open accounts with unique numbers, ACTIVE status and zero INR. Reject supplied opening balances. |
| BR-08 | Restrict protected objects to owners. Either transfer participant can view that receipt. Only the owner may debit an account. |
| BR-09 | Only admins may activate or suspend accounts. Block all new movements involving inactive accounts. |
| BR-10 | Only admins may simulate deposits. Add the exact amount to the selected account. |
| BR-11 | Use positive INR amounts with at most 17 integer digits and two fractional digits. Reject overflow and never round input. |
| BR-12 | Post one immutable receipt per success. Show debits and credits in the corresponding histories and no receipt for failures. |
| BR-13 | Allow withdrawal up to the available balance and preserve a nonnegative balance on rejection. |
| BR-14 | Move funds atomically between two different existing accounts. Conserve their total or roll back every change. |
| BR-15 | Require a sender-scoped transfer key. Return the original receipt on identical replay and reject changed payloads. |
| BR-16 | Serialize conflicting debits and retries, including concurrent requests, without overdrafts or duplicate credits. |
| BR-17 | Allow owners to list, add and remove distinct beneficiary accounts. Require a nickname and an existing account. |
| BR-18 | Return typed JSON, documented HTTP statuses and safe error messages. Publish a database-aware health check and OpenAPI document. |
| BR-19 | Measure local balance response latency separately using a configurable budget in milliseconds. |
| BR-20 | Enforce relational keys, required values, UTC timestamps and movement shape in SQL Server. |

The [traceability matrix](outputs/bankqa/Requirement_Traceability_Matrix.xlsx) maps each requirement to its manual, API, JDBC and workflow checks.
