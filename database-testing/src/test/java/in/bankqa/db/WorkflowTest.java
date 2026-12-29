package in.bankqa.db;

import static in.bankqa.qa.DatabaseUtility.scalar;
import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.equalTo;
import static org.testng.Assert.*;

import in.bankqa.qa.*;

import org.testng.annotations.Test;

import java.sql.*;
import java.util.*;

public class WorkflowTest extends BaseTest {
    private void both(Wallet w, String expected) {
        money(balance(w), expected);
        money(DatabaseUtility.balance(w.id()), expected);
    }

    @Test(description = "E2E-01 BR-10 cashCycle")
    public void cashCycle() throws Exception {
        var a = wallet();
        deposit(a, "100");
        money(balance(a), "100");
        ok(withdraw(a, "30"), 200);
        both(a, "70");
        assertEquals(
                scalar(
                        "SELECT COUNT(*) FROM Transactions WHERE source_id=? OR destination_id=?",
                        a.id(),
                        a.id()),
                "2");
    }

    @Test(description = "E2E-02 BR-14 customerTransfer")
    public void customerTransfer() throws Exception {
        var a = funded("100");
        var b = wallet();
        long id = id(ok(move(a, b, "40", key()), 200));
        both(a, "60");
        both(b, "40");
        for (var w : List.of(a, b))
            assertEquals(history(w, "").jsonPath().getLong("items[0].id"), id);
        assertEquals(
                scalar(
                        "SELECT COUNT(*) FROM Transactions WHERE id=? AND source_id=? AND"
                            + " destination_id=? AND amount=40",
                        id,
                        a.id(),
                        b.id()),
                "1");
    }

    @Test(description = "E2E-03 BR-13 declinedWithdrawal")
    public void declinedWithdrawal() throws Exception {
        var a = wallet();
        error(withdraw(a, "1"), 409).then().body("code", equalTo("INSUFFICIENT_FUNDS"));
        both(a, "0");
        assertEquals(scalar("SELECT COUNT(*) FROM Transactions WHERE source_id=?", a.id()), "0");
    }

    @Test(description = "E2E-04 BR-15 exactReplay")
    public void exactReplay() throws Exception {
        var a = funded("40");
        var b = wallet();
        var k = key();
        var id = id(ok(move(a, b, "10", k), 200));
        assertEquals(id(ok(move(a, b, "10", k), 200)), id);
        both(a, "30");
        both(b, "10");
        assertEquals(scalar("SELECT COUNT(*) FROM Transactions WHERE source_id=?", a.id()), "1");
        assertEquals(
                scalar(
                        "SELECT transaction_id FROM TransferRequests WHERE user_id=? AND"
                            + " request_key=?",
                        a.owner().userId(),
                        k),
                "" + id);
    }

    @Test(description = "E2E-05 BR-09 suspendResume")
    public void suspendResume() throws Exception {
        var a = funded("20");
        status(a, "INACTIVE");
        error(withdraw(a, "10"), 409);
        both(a, "20");
        status(a, "ACTIVE");
        ok(withdraw(a, "10"), 200);
        both(a, "10");
        assertEquals(scalar("SELECT status FROM Accounts WHERE id=?", a.id()), "ACTIVE");
    }
}
