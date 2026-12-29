package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.*;

public class DepositTest extends BaseTest {
    @Test(groups = "functional", description = "API-041 BR-10 • Post an admin credit")
    public void post() throws Exception {
        var a = wallet();
        deposit(a, "25.20")
                .then()
                .body("kind", equalTo("DEPOSIT"), "destinationId", equalTo((int) a.id()));
    }

    @Test(groups = "functional", description = "API-042 BR-11 • Reject zero credit")
    public void zero() throws Exception {
        error(tx.deposit(admin, cash(wallet(), "0")), 400);
    }

    @Test(groups = "functional", description = "API-043 BR-11 • Reject negative credit")
    public void negative() throws Exception {
        error(tx.deposit(admin, cash(wallet(), "-5")), 400);
    }

    @Test(groups = "functional", description = "API-044 BR-11 • Require deposit amount")
    public void absent() throws Exception {
        error(tx.deposit(admin, Map.of("accountId", wallet().id())), 400);
    }

    @Test(groups = "functional", description = "API-045 BR-10 • Check deposit destination")
    public void unknown() throws Exception {
        error(tx.deposit(admin, new Cash(UNKNOWN, BigDecimal.ONE)), 404);
    }

    @Test(groups = "functional", description = "API-046 BR-09 • Block credit on inactive account")
    public void inactive() throws Exception {
        var a = wallet();
        status(a, "INACTIVE");
        error(tx.deposit(admin, cash(a, "5")), 409);
        money(balance(a), "0");
    }

    @Test(groups = "functional", description = "API-047 BR-11 • Reject fractional paise")
    public void precision() throws Exception {
        error(tx.deposit(admin, cash(wallet(), "1.001")), 400);
    }

    @Test(groups = "functional", description = "API-048 BR-10 • Add successive credits")
    public void cumulative() throws Exception {
        var a = funded("0.10");
        deposit(a, "0.20");
        money(balance(a), "0.30");
    }

    @Test(groups = "functional", description = "API-049 BR-12 • Find deposit in history")
    public void record() throws Exception {
        var a = wallet();
        var r = deposit(a, "9");
        assertEquals(history(a, "").jsonPath().getLong("items[0].id"), id(r));
    }

    @Test(groups = "functional", description = "API-050 BR-10 • Restrict simulated deposits")
    public void customerDenied() throws Exception {
        var a = wallet();
        error(tx.deposit(a.token(), cash(a, "5")), 403);
        money(balance(a), "0");
    }

    @Test(groups = "functional", description = "API-051 BR-11 • Guard maximum balance")
    public void limit() throws Exception {
        var a = funded("99999999999999999.99");
        error(tx.deposit(admin, cash(a, "0.01")), 409);
    }
}
