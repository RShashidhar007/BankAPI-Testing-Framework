package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class BeneficiaryTest extends BaseTest {
    @Test(groups = "functional", description = "API-086 BR-17 • Save a payee")
    public void create() throws Exception {
        var b = wallet();
        ok(add(person(), b), 201)
                .then()
                .body("nickname", equalTo("Asha"), "accountId", equalTo((int) b.id()));
    }

    @Test(groups = "functional", description = "API-087 BR-17 • List only saved payees")
    public void list() throws Exception {
        var p = person();
        long saved = id(ok(add(p, wallet()), 201));
        ok(payees.list(p.token()), 200).then().body("items.id", contains((int) saved));
    }

    @Test(groups = "functional", description = "API-088 BR-17 • Reject duplicate payee")
    public void duplicate() throws Exception {
        var p = person();
        var b = wallet();
        ok(add(p, b), 201);
        error(add(p, b), 409);
    }

    @Test(groups = "functional", description = "API-089 BR-17 • Validate payee account")
    public void invalid() throws Exception {
        error(payees.add(person().token(), Map.of("accountId", UNKNOWN, "nickname", "ABC")), 404);
    }

    @Test(groups = "functional", description = "API-090 BR-17 • Delete a payee")
    public void remove() throws Exception {
        var p = person();
        var id = id(ok(add(p, wallet()), 201));
        payees.remove(p.token(), id).then().statusCode(204);
        ok(payees.list(p.token()), 200).then().body("total", equalTo(0));
    }

    @Test(groups = "functional", description = "API-091 BR-17 • Delete absent payee")
    public void missing() throws Exception {
        error(payees.remove(person().token(), UNKNOWN), 404);
    }

    @Test(groups = "functional", description = "API-092 BR-08 • Protect another user's payee")
    public void protect() throws Exception {
        var p = person();
        var id = id(ok(add(p, wallet()), 201));
        error(payees.remove(person().token(), id), 403);
        ok(payees.list(p.token()), 200).then().body("total", equalTo(1));
    }
}
