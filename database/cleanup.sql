-- Supply exactly one 12 character run identifier printed by TestCleanup.
-- The default is deliberately inert. This batch is also a JDBC resource.
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME() <> 'BankQA_DB' THROW 50000,'Wrong database',1;
DECLARE @run varchar(100) = 'ENTER_RUN_ID';
IF LEN(@run) <> 12 OR @run LIKE '%[^0-9a-f]%' THROW 50001,'Invalid test run',1;
BEGIN TRANSACTION;
SELECT id INTO #TestUsers FROM Users
WHERE email LIKE 'qa-'+@run+'-____________@bankqa.test' AND LEN(email)=40;
SELECT id INTO #TestCustomers FROM Customers WHERE user_id IN (SELECT id FROM #TestUsers);
SELECT id INTO #TestAccounts FROM Accounts WHERE customer_id IN (SELECT id FROM #TestCustomers);
IF EXISTS (SELECT 1 FROM Transactions WHERE kind='TRANSFER' AND
  ((source_id IN (SELECT id FROM #TestAccounts) AND destination_id NOT IN (SELECT id FROM #TestAccounts))
  OR (destination_id IN (SELECT id FROM #TestAccounts) AND source_id NOT IN (SELECT id FROM #TestAccounts))))
  THROW 50002,'External transfer detected',1;
DELETE FROM Beneficiaries WHERE customer_id IN (SELECT id FROM #TestCustomers);
DELETE FROM TransferRequests WHERE user_id IN (SELECT id FROM #TestUsers);
DELETE FROM AuditLogs WHERE actor_id IN (SELECT id FROM #TestUsers)
 OR (action IN ('ACTIVE','INACTIVE') AND target_id IN (SELECT id FROM #TestAccounts))
 OR (action='DEPOSIT' AND target_id IN (SELECT id FROM Transactions WHERE destination_id IN (SELECT id FROM #TestAccounts)));
DELETE FROM Transactions WHERE source_id IN (SELECT id FROM #TestAccounts) OR destination_id IN (SELECT id FROM #TestAccounts);
DELETE FROM Accounts WHERE id IN (SELECT id FROM #TestAccounts);
DELETE FROM Customers WHERE id IN (SELECT id FROM #TestCustomers);
DELETE FROM UserRoles WHERE user_id IN (SELECT id FROM #TestUsers);
DELETE FROM Users WHERE id IN (SELECT id FROM #TestUsers);
COMMIT;
