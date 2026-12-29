USE BankQA_DB;
GO
SET NOCOUNT ON;
-- Q1. Which database and server version are active?
SELECT DB_NAME() AS database_name, SERVERPROPERTY('ProductVersion') AS server_version;

-- Q2. Which accounts are inactive?
SELECT id, account_number FROM Accounts WHERE status='INACTIVE';

-- Q3. Which customers have no accounts?
SELECT c.id,c.full_name FROM Customers c LEFT JOIN Accounts a ON c.id=a.customer_id WHERE a.id IS NULL;

-- Q4. Who owns each account?
SELECT a.id,c.full_name,u.email FROM Accounts a INNER JOIN Customers c ON a.customer_id=c.id INNER JOIN Users u ON c.user_id=u.id;

-- Q5. How many accounts does each customer own?
SELECT customer_id,COUNT(*) AS accounts FROM Accounts GROUP BY customer_id;

-- Q6. Who has more than one account?
SELECT customer_id,COUNT(*) AS accounts FROM Accounts GROUP BY customer_id HAVING COUNT(*)>1;

-- Q7. Are normalized emails duplicated?
SELECT LOWER(email) AS email_key,COUNT(*) AS copies FROM Users GROUP BY LOWER(email) HAVING COUNT(*)>1;

-- Q8. Are account numbers duplicated?
SELECT account_number,COUNT(*) AS copies FROM Accounts GROUP BY account_number HAVING COUNT(*)>1;

-- Q9. Which balances exceed the mean?
SELECT id,balance FROM Accounts WHERE balance>(SELECT AVG(balance) FROM Accounts);

-- Q10. How much moved per operation type?
SELECT kind,SUM(amount) AS volume,COUNT_BIG(*) AS posts FROM Transactions GROUP BY kind;

-- Q11. Which customers hold the largest totals?
WITH totals AS (SELECT customer_id,SUM(balance) AS funds FROM Accounts GROUP BY customer_id) SELECT TOP (10) customer_id,funds,DENSE_RANK() OVER (ORDER BY funds DESC) AS position FROM totals ORDER BY funds DESC,customer_id;

-- Q12. What is each source account's latest debit?
WITH ranked AS (SELECT source_id,id,amount,ROW_NUMBER() OVER(PARTITION BY source_id ORDER BY id DESC) AS rn FROM Transactions WHERE source_id IS NOT NULL) SELECT * FROM ranked WHERE rn=1;

-- Q13. How can a ledger be reconstructed?
WITH legs AS (SELECT destination_id AS account_id,id,amount AS delta FROM Transactions WHERE destination_id IS NOT NULL UNION ALL SELECT source_id,id,-amount FROM Transactions WHERE source_id IS NOT NULL) SELECT account_id,id,SUM(delta) OVER(PARTITION BY account_id ORDER BY id ROWS UNBOUNDED PRECEDING) AS running_balance FROM legs ORDER BY account_id,id;

-- Q14. Which balances disagree with the ledger?
WITH legs AS (SELECT destination_id AS account_id,amount AS delta FROM Transactions WHERE destination_id IS NOT NULL UNION ALL SELECT source_id,-amount FROM Transactions WHERE source_id IS NOT NULL) SELECT a.id,a.balance,COALESCE(SUM(l.delta),0) AS expected FROM Accounts a LEFT JOIN legs l ON l.account_id=a.id GROUP BY a.id,a.balance HAVING a.balance<>COALESCE(SUM(l.delta),0);

-- Q15. Do transfers have exactly one request?
SELECT t.id,COUNT(r.id) AS matches FROM Transactions t LEFT JOIN TransferRequests r ON r.transaction_id=t.id WHERE t.kind='TRANSFER' GROUP BY t.id HAVING COUNT(r.id)<>1;

-- Q16. Are there negative balances?
SELECT id,balance FROM Accounts WHERE balance<0;

-- Q17. Are there duplicate sender keys?
SELECT user_id,request_key,COUNT(*) AS copies FROM TransferRequests GROUP BY user_id,request_key HAVING COUNT(*)>1;

-- Q18. Are any roles missing?
SELECT u.id FROM Users u WHERE NOT EXISTS(SELECT 1 FROM UserRoles r WHERE r.user_id=u.id);

-- Q19. What are the effective roles?
SELECT u.email,r.name FROM Users u JOIN UserRoles ur ON ur.user_id=u.id JOIN Roles r ON r.id=ur.role_id;

-- Q20. Which admin events were recorded?
SELECT TOP (30) l.* FROM AuditLogs l JOIN UserRoles ur ON l.actor_id=ur.user_id JOIN Roles r ON ur.role_id=r.id WHERE r.name='ADMIN' ORDER BY l.id DESC;

-- Q21. Are any persisted amounts invalid?
SELECT id FROM Transactions WHERE amount<=0 OR status<>'POSTED';

-- Q22. Are there orphaned accounts?
SELECT a.id FROM Accounts a LEFT JOIN Customers c ON c.id=a.customer_id WHERE c.id IS NULL;

-- Q23. Do any accounts have reversed timestamps?
SELECT id FROM Accounts WHERE updated_at<created_at;

-- Q24. Are beneficiaries duplicated?
SELECT customer_id,account_id,COUNT(*) AS copies FROM Beneficiaries GROUP BY customer_id,account_id HAVING COUNT(*)>1;

-- Q25. Which constraints are disabled?
SELECT name FROM sys.check_constraints WHERE is_disabled=1 UNION ALL SELECT name FROM sys.foreign_keys WHERE is_disabled=1;

-- Q26. Which accounts have never received credit?
SELECT a.id FROM Accounts a WHERE NOT EXISTS(SELECT 1 FROM Transactions t WHERE t.destination_id=a.id);

-- Q27. Which amount columns use decimal precision?
SELECT TABLE_NAME,COLUMN_NAME,NUMERIC_PRECISION,NUMERIC_SCALE FROM INFORMATION_SCHEMA.COLUMNS WHERE COLUMN_NAME IN ('amount','balance');

-- Q28. Are any transfers self-referential?
SELECT id FROM Transactions WHERE kind='TRANSFER' AND source_id=destination_id;

-- Q29. Is each transfer key associated with its actual sender?
SELECT r.id FROM TransferRequests r JOIN Transactions t ON r.transaction_id=t.id JOIN Accounts a ON a.id=t.source_id JOIN Customers c ON c.id=a.customer_id WHERE r.user_id<>c.user_id OR t.kind<>'TRANSFER';

-- Q30. Are any posted movements missing an audit event?
SELECT t.id FROM Transactions t LEFT JOIN AuditLogs l ON l.action=t.kind AND l.target_id=t.id WHERE l.id IS NULL;

-- Q31. Which migrations succeeded?
SELECT version,description,success FROM flyway_schema_history ORDER BY installed_rank;
