package in.bankqa.qa;

import static in.bankqa.qa.JsonSchemaValidator.verify;
import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class ContractTest extends BaseTest {
    @Test(groups = "functional", description = "API-103 BR-18 • Confirm database readiness")
    public void healthCheck() throws Exception {
        ok(auth.health(), 200).then().body("status", equalTo("UP"));
    }

    @Test(groups = "functional", description = "API-104 BR-18 • Validate sign-in contract")
    public void sessionSchema() throws Exception {
        var d = fresh();
        ok(auth.register(d), 201);
        verify(ok(auth.login(new Login(d.email(), d.password())), 200), "authentication");
    }

    @Test(groups = "functional", description = "API-105 BR-18 • Exclude private profile fields")
    public void customerSchema() throws Exception {
        verify(ok(customers.profile(person().token()), 200), "customer");
    }

    @Test(groups = "functional", description = "API-106 BR-18 • Validate account fields")
    public void accountSchema() throws Exception {
        var a = wallet();
        verify(ok(accounts.get(a.token(), a.id()), 200), "account");
    }

    @Test(groups = "functional", description = "API-107 BR-18 • Validate balance types")
    public void balanceSchema() throws Exception {
        var a = funded("9.80");
        verify(ok(accounts.balance(a.token(), a.id()), 200), "balance");
    }

    @Test(groups = "functional", description = "API-108 BR-18 • Allow nullable source")
    public void receiptSchema() throws Exception {
        verify(deposit(wallet(), "1"), "transaction");
    }

    @Test(groups = "functional", description = "API-109 BR-18 • Require both endpoints")
    public void transferSchema() throws Exception {
        verify(ok(move(funded("8"), wallet(), "2", key()), 200), "transfer");
    }

    @Test(groups = "functional", description = "API-110 BR-18 • Check beneficiary fields")
    public void payeeSchema() throws Exception {
        verify(ok(add(person(), wallet()), 201), "beneficiary");
    }

    @Test(groups = "functional", description = "API-111 BR-18 • Check problem envelope")
    public void errorSchema() throws Exception {
        verify(error(auth.me(null), 401), "error");
    }

    @Test(groups = "functional", description = "API-112 BR-18 • Check page fields")
    public void pageSchema() throws Exception {
        verify(ok(ops.customers(admin, ""), 200), "paginated");
    }

    @Test(groups = "functional", description = "API-113 BR-06 • Bound page size")
    public void oversize() throws Exception {
        error(accounts.list(person().token(), "?size=101"), 400);
    }
}
