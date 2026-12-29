CREATE TABLE Roles (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 name varchar(16) NOT NULL UNIQUE CHECK (name IN ('CUSTOMER','ADMIN'))
);
INSERT INTO Roles(name) VALUES ('CUSTOMER'),('ADMIN');

CREATE TABLE Users (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 email varchar(254) COLLATE Latin1_General_100_CI_AS NOT NULL UNIQUE,
 password_hash varchar(100) NOT NULL
);
CREATE TABLE UserRoles (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 user_id bigint NOT NULL REFERENCES Users(id),
 role_id bigint NOT NULL REFERENCES Roles(id),
 PRIMARY KEY(user_id,role_id)
);
CREATE TABLE Customers (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 user_id bigint NOT NULL UNIQUE REFERENCES Users(id),
 full_name nvarchar(80) NOT NULL CHECK (LEN(TRIM(full_name)) >= 2)
);
CREATE TABLE Accounts (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 customer_id bigint NOT NULL REFERENCES Customers(id),
 account_number varchar(32) NOT NULL UNIQUE,
 balance decimal(19,2) NOT NULL DEFAULT 0 CHECK (balance>=0),
 status varchar(10) NOT NULL CHECK (status IN ('ACTIVE','INACTIVE'))
);
CREATE INDEX ix_owner ON Accounts(customer_id,id);
CREATE TABLE Transactions (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 source_id bigint REFERENCES Accounts(id),
 destination_id bigint REFERENCES Accounts(id),
 kind varchar(12) NOT NULL,
 amount decimal(19,2) NOT NULL CHECK (amount>0),
 status varchar(12) NOT NULL CHECK (status='POSTED'),
 CONSTRAINT ck_movement CHECK (
  (kind='DEPOSIT' AND source_id IS NULL AND destination_id IS NOT NULL) OR
  (kind='WITHDRAWAL' AND source_id IS NOT NULL AND destination_id IS NULL) OR
  (kind='TRANSFER' AND source_id IS NOT NULL AND destination_id IS NOT NULL AND source_id<>destination_id))
);
CREATE INDEX ix_debits ON Transactions(source_id,id) INCLUDE (amount);
CREATE INDEX ix_credits ON Transactions(destination_id,id) INCLUDE (amount);
CREATE TABLE Beneficiaries (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 customer_id bigint NOT NULL REFERENCES Customers(id),
 account_id bigint NOT NULL REFERENCES Accounts(id),
 nickname nvarchar(50) NOT NULL,
 UNIQUE(customer_id,account_id)
);
CREATE TABLE AuditLogs (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 actor_id bigint NOT NULL REFERENCES Users(id),
 action varchar(40) NOT NULL,
 target_id bigint NOT NULL
);
CREATE INDEX ix_actor ON AuditLogs(actor_id,id);
CREATE TABLE TransferRequests (
 created_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 updated_at datetime2(6) NOT NULL DEFAULT SYSUTCDATETIME(),
 id bigint IDENTITY PRIMARY KEY,
 user_id bigint NOT NULL REFERENCES Users(id),
 request_key varchar(80) COLLATE Latin1_General_100_BIN2 NOT NULL,
 transaction_id bigint NOT NULL UNIQUE REFERENCES Transactions(id),
 UNIQUE(user_id,request_key)
);
