USE BankQA_DB;
GO
SET NOCOUNT ON;
-- Q32. What was the daily movement volume?
SELECT CAST(created_at AS date) AS utc_day,kind,COUNT(*) AS posts,SUM(amount) AS volume FROM Transactions GROUP BY CAST(created_at AS date),kind ORDER BY utc_day DESC;

-- Q33. How much is held by status?
SELECT status,COUNT(*) AS accounts,SUM(balance) AS total,MIN(balance) AS smallest,MAX(balance) AS largest FROM Accounts GROUP BY status;

-- Q34. Which beneficiaries are inactive?
SELECT b.customer_id,b.nickname,a.account_number FROM Beneficiaries b JOIN Accounts a ON b.account_id=a.id WHERE a.status='INACTIVE';

-- Q35. Does total money equal external credits less withdrawals?
SELECT (SELECT SUM(balance) FROM Accounts) AS holdings, SUM(CASE kind WHEN 'DEPOSIT' THEN amount WHEN 'WITHDRAWAL' THEN -amount ELSE 0 END) AS net_funding FROM Transactions;

-- Q36. How many changes did each actor make today?
SELECT actor_id,action,COUNT(*) AS events FROM AuditLogs WHERE created_at>=CONVERT(date,SYSUTCDATETIME()) GROUP BY actor_id,action ORDER BY events DESC;
