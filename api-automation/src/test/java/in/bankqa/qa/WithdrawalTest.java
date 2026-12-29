package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import io.restassured.response.Response;

import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.*;

public class WithdrawalTest extends BaseTest {
    @Test(groups = "functional", description = "API-052 BR-13 • Withdraw available funds")
    public void post() throws Exception {
        var a = funded("10");
        ok(withdraw(a, "4"), 200)
                .then()
                .body("kind", equalTo("WITHDRAWAL"), "sourceId", equalTo((int) a.id()));
    }

    @Test(groups = "functional", description = "API-053 BR-11 • Reject zero debit")
    public void zero() throws Exception {
        error(withdraw(wallet(), "0"), 400);
    }

    @Test(groups = "functional", description = "API-054 BR-11 • Reject negative debit")
    public void negative() throws Exception {
        error(withdraw(wallet(), "-0.01"), 400);
    }

    @Test(groups = "functional", description = "API-055 BR-13 • Protect empty account")
    public void empty() throws Exception {
        error(withdraw(wallet(), "1"), 409).then().body("code", equalTo("INSUFFICIENT_FUNDS"));
    }

    @Test(groups = "functional", description = "API-056 BR-13 • Allow exact balance")
    public void exact() throws Exception {
        var a = funded("8.35");
        ok(withdraw(a, "8.35"), 200);
        money(balance(a), "0");
    }

    @Test(groups = "functional", description = "API-057 BR-13 • Prevent overdraft by one paisa")
    public void onePaisaOver() throws Exception {
        var a = funded("2");
        error(withdraw(a, "2.01"), 409);
        history(a, "").then().body("total", equalTo(1));
    }

    @Test(groups = "functional", description = "API-058 BR-13 • Reject absent account")
    public void missing() throws Exception {
        error(tx.withdraw(person().token(), new Cash(UNKNOWN, BigDecimal.ONE)), 404);
    }

    @Test(groups = "functional", description = "API-059 BR-09 • Block debit after suspension")
    public void inactive() throws Exception {
        var a = funded("12");
        status(a, "INACTIVE");
        error(withdraw(a, "2"), 409);
    }

    @Test(groups = "functional", description = "API-060 BR-13 • Calculate remaining balance")
    public void remainder() throws Exception {
        var a = funded("100");
        ok(withdraw(a, "19.99"), 200);
        money(balance(a), "80.01");
    }

    @Test(groups = "functional", description = "API-061 BR-13 • Preserve prior successful debit")
    public void afterFailure() throws Exception {
        var a = funded("8");
        ok(withdraw(a, "6"), 200);
        error(withdraw(a, "3"), 409);
        money(balance(a), "2");
    }

    @Test(groups = "functional", description = "API-062 BR-12 • Check withdrawal history")
    public void receipt() throws Exception {
        var a = funded("10");
        ok(withdraw(a, "2"), 200);
        history(a, "").then().body("items.kind", contains("WITHDRAWAL", "DEPOSIT"));
    }

    @Test(groups = "functional", description = "API-063 BR-08 • Reject third-party debit")
    public void wrongOwner() throws Exception {
        var a = funded("4");
        error(tx.withdraw(person().token(), cash(a, "1")), 403);
        money(balance(a), "4");
    }

    @Test(groups = "functional", description = "API-064 BR-16 • Serialize competing withdrawals")
    public void raceDebits() throws Exception {
        var a = funded("10");
        var rs = race(() -> withdraw(a, "7"), () -> withdraw(a, "7"));
        assertEquals(rs.stream().map(Response::statusCode).sorted().toList(), List.of(200, 409));
        money(balance(a), "3");
    }
}
