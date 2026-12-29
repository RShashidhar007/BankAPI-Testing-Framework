package in.bankqa.db;

import static in.bankqa.qa.DatabaseUtility.scalar;
import static in.bankqa.qa.TestDataFactory.*;

import static org.testng.Assert.*;

import in.bankqa.qa.*;

import io.restassured.response.Response;

import org.testng.annotations.Test;

import java.sql.*;
import java.util.*;

public class DatabaseTest extends BaseTest {
    private void dbMoney(Wallet w, String expected) {
        money(DatabaseUtility.balance(w.id()), expected);
    }

    // Even if a constraint unexpectedly accepts the write, leave no mutation behind.
    private void rejected(int code, String sql, Object... parameters) throws SQLException {
        try (var connection = DatabaseUtility.open()) {
            connection.setAutoCommit(false);
            try (var statement = DatabaseUtility.bind(connection, sql, parameters)) {
                var e = expectThrows(SQLException.class, statement::executeUpdate);
                assertEquals(e.getErrorCode(), code, sql);
                Evidence.log("SQL Server rejected " + sql + " with expected error " + code);
            } finally {
                connection.rollback();
            }
        }
    }

    @Test(description = "DB-01 BR-01 customerLink")
    public void customerLink() throws Exception {
        var p = person();
        assertEquals(
                scalar(
                        "SELECT u.email FROM Customers c JOIN Users u ON u.id=c.user_id WHERE"
                            + " c.id=?",
                        p.customerId()),
                p.email());
    }

    @Test(description = "DB-02 BR-07 accountLink")
    public void accountLink() throws Exception {
        var a = wallet();
        assertEquals(
                scalar("SELECT customer_id FROM Accounts WHERE id=?", a.id()),
                "" + a.owner().customerId());
    }

    @Test(description = "DB-03 BR-01 uniqueEmail")
    public void uniqueEmail() throws Exception {
        var p = person();
        rejected(
                2627,
                "INSERT INTO Users(email,password_hash) SELECT UPPER(email),password_hash FROM"
                    + " Users WHERE id=?",
                p.userId());
    }

    @Test(description = "DB-04 BR-07 uniqueNumber")
    public void uniqueNumber() throws Exception {
        var a = wallet();
        rejected(
                2627,
                "INSERT INTO Accounts(customer_id,account_number,status) SELECT"
                    + " customer_id,account_number,status FROM Accounts WHERE id=?",
                a.id());
    }

    @Test(description = "DB-05 BR-20 primaryKey")
    public void primaryKey() throws Exception {
        var p = person();
        rejected(
                2627,
                "INSERT INTO UserRoles(user_id,role_id) SELECT user_id,role_id FROM UserRoles WHERE"
                    + " user_id=?",
                p.userId());
    }

    @Test(description = "DB-06 BR-20 foreignKey")
    public void foreignKey() throws Exception {
        rejected(
                547,
                "INSERT INTO Customers(user_id,full_name) VALUES (?,?)",
                UNKNOWN,
                "Orphan Test");
    }

    @Test(description = "DB-07 BR-20 mandatoryName")
    public void mandatoryName() throws Exception {
        rejected(515, "UPDATE Customers SET full_name=NULL WHERE id=?", person().customerId());
    }

    @Test(description = "DB-08 BR-10 depositPersisted")
    public void depositPersisted() throws Exception {
        var a = funded("35.68");
        dbMoney(a, "35.68");
    }

    @Test(description = "DB-09 BR-13 withdrawalPersisted")
    public void withdrawalPersisted() throws Exception {
        var a = funded("35.68");
        ok(withdraw(a, "10.21"), 200);
        dbMoney(a, "25.47");
    }

    @Test(description = "DB-10 BR-14 senderDebit")
    public void senderDebit() throws Exception {
        var a = funded("20");
        ok(move(a, wallet(), "8", key()), 200);
        dbMoney(a, "12");
    }

    @Test(description = "DB-11 BR-14 receiverCredit")
    public void receiverCredit() throws Exception {
        var b = funded("6");
        ok(move(funded("8"), b, "2.21", key()), 200);
        dbMoney(b, "8.21");
    }

    @Test(description = "DB-12 BR-12 historyReconciles")
    public void historyReconciles() throws Exception {
        var a = funded("21");
        ok(withdraw(a, "6"), 200);
        assertEquals(
                scalar(
                        "SELECT STRING_AGG(kind, ',') WITHIN GROUP (ORDER BY id) FROM Transactions"
                            + " WHERE source_id=? OR destination_id=?",
                        a.id(),
                        a.id()),
                "DEPOSIT,WITHDRAWAL");
    }

    @Test(description = "DB-13 BR-14 failedCreditRollback")
    public void failedCreditRollback() throws Exception {
        var a = funded("9");
        var b = funded("99999999999999999.99");
        var k = key();
        error(move(a, b, "2", k), 409);
        dbMoney(a, "9");
        dbMoney(b, "99999999999999999.99");
        assertEquals(scalar("SELECT COUNT(*) FROM TransferRequests WHERE request_key=?", k), "0");
    }

    @Test(description = "DB-14 BR-15 requestUniqueness")
    public void requestUniqueness() throws Exception {
        var a = funded("7");
        var b = wallet();
        var k = key();
        ok(move(a, b, "2", k), 200);
        rejected(
                2627,
                "INSERT INTO TransferRequests(user_id,request_key,transaction_id) SELECT ?,?,id"
                    + " FROM Transactions WHERE destination_id=? AND kind='DEPOSIT'",
                a.owner().userId(),
                k,
                a.id());
    }

    @Test(description = "DB-15 BR-09 statusStored")
    public void statusStored() throws Exception {
        var a = wallet();
        status(a, "INACTIVE");
        assertEquals(scalar("SELECT status FROM Accounts WHERE id=?", a.id()), "INACTIVE");
    }

    @Test(description = "DB-16 BR-05 depositAudit")
    public void depositAudit() throws Exception {
        var a = wallet();
        long id = id(deposit(a, "5"));
        assertEquals(
                scalar(
                        "SELECT u.email FROM AuditLogs l INNER JOIN Users u ON u.id=l.actor_id"
                            + " WHERE l.action='DEPOSIT' AND l.target_id=?",
                        id),
                "admin@bankqa.test");
    }

    @Test(description = "DB-17 BR-12 ledgerBalance")
    public void ledgerBalance() throws Exception {
        var a = funded("15");
        ok(withdraw(a, "6.33"), 200);
        ok(move(a, wallet(), "1.11", key()), 200);
        assertEquals(
                scalar(
                        "SELECT SUM(CASE WHEN destination_id=? THEN amount ELSE -amount END) FROM"
                            + " Transactions WHERE source_id=? OR destination_id=?",
                        a.id(),
                        a.id(),
                        a.id()),
                DatabaseUtility.balance(a.id()).toPlainString());
    }

    @Test(description = "DB-18 BR-20 protectReferencedCustomer")
    public void protectReferencedCustomer() throws Exception {
        var a = wallet();
        rejected(547, "DELETE FROM Customers WHERE id=?", a.owner().customerId());
    }

    @Test(description = "DB-19 BR-11 moneyScale")
    public void moneyScale() throws Exception {
        assertEquals(
                scalar(
                        "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE"
                            + " ((TABLE_NAME='Accounts' AND COLUMN_NAME='balance') OR"
                            + " (TABLE_NAME='Transactions' AND COLUMN_NAME='amount')) AND"
                            + " NUMERIC_PRECISION=19 AND NUMERIC_SCALE=2"),
                "2");
    }

    @Test(description = "DB-20 BR-20 updatedAt")
    public void updatedAt() throws Exception {
        var a = wallet();
        deposit(a, "1");
        assertEquals(
                scalar(
                        "SELECT COUNT(*) FROM Accounts WHERE id=? AND updated_at>created_at",
                        a.id()),
                "1");
    }

    @Test(description = "DB-21 BR-16 parallelDebits")
    public void parallelDebits() throws Exception {
        var a = funded("12");
        var results = race(() -> withdraw(a, "8"), () -> withdraw(a, "8"));
        assertEquals(
                results.stream().map(Response::statusCode).sorted().toList(), List.of(200, 409));
        dbMoney(a, "4");
        assertEquals(scalar("SELECT COUNT(*) FROM Transactions WHERE source_id=?", a.id()), "1");
    }

    @Test(description = "DB-22 BR-17 payeeLink")
    public void payeeLink() throws Exception {
        var p = person();
        var b = wallet();
        long id = id(ok(add(p, b), 201));
        assertEquals(
                scalar(
                        "SELECT nickname FROM Beneficiaries WHERE id=? AND account_id=? AND"
                            + " customer_id=?",
                        id,
                        b.id(),
                        p.customerId()),
                "Asha");
    }

    @Test(description = "DB-23 BR-04 profileStored")
    public void profileStored() throws Exception {
        var p = person();
        ok(customers.update(p.token(), Map.of("fullName", "Nila Demo")), 200);
        assertEquals(
                scalar("SELECT full_name FROM Customers WHERE user_id=?", p.userId()), "Nila Demo");
    }

    @Test(description = "DB-24 BR-13 balanceConstraint")
    public void balanceConstraint() throws Exception {
        var a = wallet();
        rejected(547, "UPDATE Accounts SET balance=-0.01 WHERE id=?", a.id());
        dbMoney(a, "0");
    }

    @Test(description = "DB-25 BR-14 totalFunds")
    public void totalFunds() throws Exception {
        var a = funded("17.32");
        var b = funded("3");
        ok(move(a, b, "3.21", key()), 200);
        assertEquals(
                scalar("SELECT SUM(balance) FROM Accounts WHERE id IN (?,?)", a.id(), b.id()),
                "20.32");
    }

    @Test(description = "DB-26 BR-02 bcryptStorage")
    public void bcryptStorage() throws Exception {
        var p = person();
        assertEquals(
                scalar(
                        "SELECT COUNT(*) FROM Users WHERE id=? AND LEN(password_hash)=60 AND"
                            + " LEFT(password_hash,3)='$2a'",
                        p.userId()),
                "1");
    }

    @Test(description = "DB-27 BR-03 roleAssignment")
    public void roleAssignment() throws Exception {
        assertEquals(
                scalar(
                        "SELECT STRING_AGG(r.name,',') FROM UserRoles ur JOIN Roles r ON"
                            + " r.id=ur.role_id WHERE ur.user_id=?",
                        person().userId()),
                "CUSTOMER");
    }

    @Test(description = "DB-28 BR-20 movementShape")
    public void movementShape() throws Exception {
        var a = wallet();
        rejected(
                547,
                "INSERT INTO Transactions(source_id,destination_id,kind,amount,status)"
                    + " VALUES(?,?,'TRANSFER',1,'POSTED')",
                a.id(),
                a.id());
    }

    @Test(description = "DB-29 BR-17 payeeRemoved")
    public void payeeRemoved() throws Exception {
        var p = person();
        var a = wallet();
        long id = id(ok(add(p, a), 201));
        payees.remove(p.token(), id).then().statusCode(204);
        assertEquals(scalar("SELECT COUNT(*) FROM Beneficiaries WHERE id=?", id), "0");
    }

    @Test(description = "DB-30 BR-16 concurrentTransfers")
    public void concurrentTransfers() throws Exception {
        var a = funded("9");
        var b = wallet();
        var c = wallet();
        var rs = race(() -> move(a, b, "7", key()), () -> move(a, c, "7", key()));
        assertEquals(rs.stream().map(Response::statusCode).sorted().toList(), List.of(200, 409));
        dbMoney(a, "2");
        money(DatabaseUtility.balance(b.id()).add(DatabaseUtility.balance(c.id())), "7");
    }
}
