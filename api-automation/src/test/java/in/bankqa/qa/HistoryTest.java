package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.*;

public class HistoryTest extends BaseTest {
    @Test(groups = "functional", description = "API-093 BR-12 • Separate accounts of one owner")
    public void historyScope() throws Exception {
        var a = funded("4");
        var b = open(a.owner());
        history(b, "").then().body("total", equalTo(0));
    }

    @Test(groups = "functional", description = "API-094 BR-12 • Read fresh history")
    public void emptyHistory() throws Exception {
        history(wallet(), "").then().body("items", empty(), "total", equalTo(0));
    }

    @Test(groups = "functional", description = "API-095 BR-06 • Page through movements")
    public void secondPage() throws Exception {
        var a = wallet();
        long first = id(deposit(a, "1"));
        deposit(a, "2");
        history(a, "?size=1&page=1")
                .then()
                .body("items.id", contains((int) first), "total", equalTo(2));
    }

    @Test(groups = "functional", description = "API-096 BR-06 • Sort chronologically")
    public void chronological() throws Exception {
        var a = wallet();
        var x = id(deposit(a, "1"));
        var y = id(deposit(a, "2"));
        history(a, "?sort=createdAt,asc").then().body("items.id", contains((int) x, (int) y));
    }

    @Test(groups = "functional", description = "API-097 BR-12 • Resolve receipt")
    public void detail() throws Exception {
        var a = wallet();
        var r = ok(tx.detail(a.token(), id(deposit(a, "15.35"))), 200);
        money(new BigDecimal(r.jsonPath().getString("amount")), "15.35");
        r.then().body("status", equalTo("POSTED"));
    }

    @Test(groups = "functional", description = "API-098 BR-12 • Reject absent transaction")
    public void unknownReceipt() throws Exception {
        error(tx.detail(person().token(), UNKNOWN), 404);
    }

    @Test(groups = "functional", description = "API-099 BR-08 • Restrict receipt details")
    public void protectDetail() throws Exception {
        var a = wallet();
        error(tx.detail(person().token(), id(deposit(a, "3"))), 403);
    }

    @Test(groups = "functional", description = "API-100 BR-08 • Restrict ledger history")
    public void protectHistory() throws Exception {
        error(accounts.history(person().token(), wallet().id(), ""), 403);
    }

    @Test(groups = "functional", description = "API-101 BR-05 • Find status change audit")
    public void audit() throws Exception {
        var a = wallet();
        status(a, "INACTIVE");
        ok(ops.audit(admin), 200)
                .then()
                .body(
                        "items[0].action",
                        equalTo("INACTIVE"),
                        "items[0].targetId",
                        equalTo((int) a.id()));
    }

    @Test(groups = "functional", description = "API-102 BR-05 • Review global ledger")
    public void adminLedger() throws Exception {
        var a = funded("4");
        var x = id(ok(move(a, wallet(), "2", key()), 200));
        assertEquals(ok(ops.ledger(admin), 200).jsonPath().getLong("items[0].id"), x);
    }
}
