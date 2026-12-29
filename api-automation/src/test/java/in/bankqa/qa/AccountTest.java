package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class AccountTest extends BaseTest {
    @Test(groups = "functional", description = "API-027 BR-07 • Open INR account")
    public void openAccount() throws Exception {
        ok(accounts.open(person().token(), Map.of()), 201)
                .then()
                .body("status", equalTo("ACTIVE"), "currency", equalTo("INR"));
    }

    @Test(groups = "functional", description = "API-028 BR-07 • Retrieve account by ID")
    public void retrieve() throws Exception {
        var a = wallet();
        assertEquals(id(ok(accounts.get(a.token(), a.id()), 200)), a.id());
    }

    @Test(groups = "functional", description = "API-029 BR-07 • Start with zero")
    public void openingBalance() throws Exception {
        money(balance(wallet()), "0.00");
    }

    @Test(groups = "functional", description = "API-030 BR-07 • Isolate account list")
    public void listOnlyOwn() throws Exception {
        var a = wallet();
        wallet();
        ok(accounts.list(a.token(), ""), 200).then().body("items.id", contains((int) a.id()));
    }

    @Test(groups = "functional", description = "API-031 BR-07 • Handle nonnumeric account path")
    public void badId() throws Exception {
        error(accounts.get(person().token(), "abc"), 400);
    }

    @Test(groups = "functional", description = "API-032 BR-07 • Handle absent account")
    public void unknown() throws Exception {
        error(accounts.get(person().token(), UNKNOWN), 404);
    }

    @Test(groups = "functional", description = "API-033 BR-08 • Protect third-party account")
    public void otherAccount() throws Exception {
        error(accounts.get(person().token(), wallet().id()), 403);
    }

    @Test(groups = "functional", description = "API-034 BR-08 • Protect balance")
    public void otherBalance() throws Exception {
        error(accounts.balance(person().token(), wallet().id()), 403);
    }

    @Test(groups = "functional", description = "API-035 BR-09 • Restore suspended account")
    public void activate() throws Exception {
        var a = wallet();
        status(a, "INACTIVE");
        status(a, "ACTIVE");
        ok(accounts.get(a.token(), a.id()), 200).then().body("status", equalTo("ACTIVE"));
    }

    @Test(groups = "functional", description = "API-036 BR-09 • Suspend account")
    public void deactivate() throws Exception {
        var a = wallet();
        status(a, "INACTIVE");
        ok(accounts.get(a.token(), a.id()), 200).then().body("status", equalTo("INACTIVE"));
    }

    @Test(
            groups = "functional",
            description = "API-037 BR-07 • Prevent initial funding by customer")
    public void rejectBalance() throws Exception {
        error(accounts.open(person().token(), Map.of("balance", 100)), 400);
    }

    @Test(groups = "functional", description = "API-038 BR-07 • Issue distinct account numbers")
    public void uniqueNumber() throws Exception {
        var p = person();
        var a = ok(accounts.open(p.token(), null), 201);
        var b = ok(accounts.open(p.token(), null), 201);
        assertNotEquals(a.<String>path("accountNumber"), b.<String>path("accountNumber"));
    }

    @Test(groups = "functional", description = "API-039 BR-09 • Restrict account suspension")
    public void customerStatus() throws Exception {
        var a = wallet();
        error(ops.status(a.token(), a.id(), "INACTIVE"), 403);
    }

    @Test(groups = "functional", description = "API-040 BR-09 • Validate state transition")
    public void unknownStatus() throws Exception {
        error(ops.status(admin, wallet().id(), "CLOSED"), 400);
    }
}
