package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.*;

public class TransferTest extends BaseTest {
    @Test(groups = "functional", description = "API-065 BR-14 • Transfer to another customer")
    public void success() throws Exception {
        var a = funded("20");
        var b = wallet();
        ok(move(a, b, "7.50", key()), 200)
                .then()
                .body(
                        "sourceId",
                        equalTo((int) a.id()),
                        "destinationId",
                        equalTo((int) b.id()),
                        "kind",
                        equalTo("TRANSFER"));
    }

    @Test(groups = "functional", description = "API-066 BR-14 • Block transfer exceeding funds")
    public void insufficient() throws Exception {
        var b = wallet();
        error(move(funded("3"), b, "4", key()), 409)
                .then()
                .body("code", equalTo("INSUFFICIENT_FUNDS"));
        money(balance(b), "0");
    }

    @Test(groups = "functional", description = "API-067 BR-14 • Require existing sender")
    public void missingSource() throws Exception {
        error(
                tx.transfer(
                        person().token(),
                        new Transfer(UNKNOWN, wallet().id(), BigDecimal.ONE),
                        key()),
                404);
    }

    @Test(groups = "functional", description = "API-068 BR-14 • Require existing receiver")
    public void missingTarget() throws Exception {
        var a = funded("3");
        error(tx.transfer(a.token(), new Transfer(a.id(), UNKNOWN, BigDecimal.ONE), key()), 404);
        money(balance(a), "3");
    }

    @Test(groups = "functional", description = "API-069 BR-14 • Reject transfer to self")
    public void same() throws Exception {
        var a = funded("3");
        error(move(a, a, "1", key()), 400);
    }

    @Test(groups = "functional", description = "API-070 BR-11 • Reject negative transfer")
    public void negative() throws Exception {
        error(move(wallet(), wallet(), "-2", key()), 400);
    }

    @Test(groups = "functional", description = "API-071 BR-11 • Reject zero transfer")
    public void zero() throws Exception {
        error(move(wallet(), wallet(), "0", key()), 400);
    }

    @Test(groups = "functional", description = "API-072 BR-11 • Require transfer amount")
    public void missingAmount() throws Exception {
        var a = wallet();
        error(
                tx.transfer(
                        a.token(),
                        Map.of("sourceId", a.id(), "destinationId", wallet().id()),
                        key()),
                400);
    }

    @Test(groups = "functional", description = "API-073 BR-09 • Block suspended sender")
    public void inactiveSender() throws Exception {
        var a = funded("5");
        status(a, "INACTIVE");
        error(move(a, wallet(), "1", key()), 409);
    }

    @Test(groups = "functional", description = "API-074 BR-09 • Block suspended destination")
    public void inactiveReceiver() throws Exception {
        var b = wallet();
        status(b, "INACTIVE");
        error(move(funded("5"), b, "1", key()), 409);
    }

    @Test(groups = "functional", description = "API-075 BR-14 • Allow complete transfer")
    public void sender() throws Exception {
        var a = funded("5");
        ok(move(a, wallet(), "5", key()), 200);
        money(balance(a), "0");
    }

    @Test(groups = "functional", description = "API-076 BR-14 • Credit existing funds")
    public void receiver() throws Exception {
        var b = funded("3.25");
        ok(move(funded("5"), b, "2.75", key()), 200);
        money(balance(b), "6");
    }

    @Test(groups = "functional", description = "API-077 BR-14 • Conserve funds on return transfer")
    public void conserve() throws Exception {
        var a = funded("21");
        var b = funded("5");
        ok(move(a, b, "7", key()), 200);
        ok(move(b, a, "2", key()), 200);
        money(balance(a).add(balance(b)), "26");
    }

    @Test(groups = "functional", description = "API-078 BR-12 • Share one receipt across owners")
    public void bothHistories() throws Exception {
        var a = funded("2");
        var b = wallet();
        long id = id(ok(move(a, b, "1", key()), 200));
        for (var w : List.of(a, b))
            assertEquals(history(w, "").jsonPath().getLong("items[0].id"), id);
    }

    @Test(groups = "functional", description = "API-079 BR-14 • Reverse debit on credit overflow")
    public void rollback() throws Exception {
        var a = funded("2");
        var b = funded("99999999999999999.99");
        error(move(a, b, "1", key()), 409);
        money(balance(a), "2");
        money(balance(b), "99999999999999999.99");
        history(a, "").then().body("total", equalTo(1));
    }

    @Test(
            groups = "functional",
            description = "API-080 BR-15 • Prevent key reuse with changed amount")
    public void changedPayload() throws Exception {
        var a = funded("5");
        var b = wallet();
        var k = key();
        ok(move(a, b, "1", k), 200);
        error(move(a, b, "2", k), 409);
        money(balance(b), "1");
    }

    @Test(groups = "functional", description = "API-081 BR-15 • Reuse original transfer receipt")
    public void replay() throws Exception {
        var a = funded("4");
        var b = wallet();
        var k = key();
        long first = id(ok(move(a, b, "1.00", k), 200));
        assertEquals(id(ok(move(a, b, "1", k), 200)), first);
        money(balance(b), "1");
    }

    @Test(groups = "functional", description = "API-082 BR-15 • Require transfer key")
    public void noKey() throws Exception {
        error(move(funded("9"), wallet(), "1", null), 400);
    }

    @Test(groups = "functional", description = "API-083 BR-16 • Serialize simultaneous retries")
    public void duplicateRace() throws Exception {
        var a = funded("6");
        var b = wallet();
        var k = key();
        var rs = race(() -> move(a, b, "4", k), () -> move(a, b, "4", k));
        assertEquals(id(ok(rs.getFirst(), 200)), id(ok(rs.getLast(), 200)));
        money(balance(a), "2");
    }

    @Test(groups = "functional", description = "API-084 BR-16 • Avoid opposite-direction deadlock")
    public void opposite() throws Exception {
        var a = funded("10");
        var b = funded("10");
        for (var r : race(() -> move(a, b, "3", key()), () -> move(b, a, "2", key()))) ok(r, 200);
        money(balance(a), "9");
        money(balance(b), "11");
    }

    @Test(groups = "functional", description = "API-085 BR-08 • Enforce source ownership")
    public void stolenSource() throws Exception {
        var a = funded("2");
        var b = wallet();
        error(tx.transfer(b.token(), new Transfer(a.id(), b.id(), BigDecimal.ONE), key()), 403);
        money(balance(a), "2");
    }
}
