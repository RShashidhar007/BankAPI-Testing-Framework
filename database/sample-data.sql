-- Run only after the qa profile has created the demo user.
IF DB_NAME()<>'BankQA_DB' THROW 50000,'Wrong database',1;
SET XACT_ABORT ON;
BEGIN TRANSACTION;
DECLARE @customer bigint=(SELECT c.id FROM Customers c JOIN Users u ON u.id=c.user_id WHERE u.email='demo@bankqa.test');
IF @customer IS NULL THROW 50001,'Start with profile qa first',1;
IF NOT EXISTS(SELECT 1 FROM Accounts WITH (UPDLOCK,HOLDLOCK) WHERE account_number='DEMO0001')
BEGIN
 INSERT INTO Accounts (customer_id,account_number,balance,status) VALUES (@customer,'DEMO0001',0,'ACTIVE');
 DECLARE @id bigint=SCOPE_IDENTITY();
 INSERT INTO AuditLogs(actor_id,action,target_id) SELECT user_id,'OPEN',@id FROM Customers WHERE id=@customer;
END;
COMMIT;
