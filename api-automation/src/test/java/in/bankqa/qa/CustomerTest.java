package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class CustomerTest extends BaseTest {
    @Test(groups = "functional", description = "API-016 BR-04 • Read customer record")
    public void readOwn() throws Exception {
        var p = person();
        assertEquals(id(ok(customers.profile(p.token()), 200)), p.customerId());
    }

    @Test(groups = "functional", description = "API-017 BR-04 • Trim updated name")
    public void rename() throws Exception {
        ok(customers.update(person().token(), Map.of("fullName", "  Tara Sen  ")), 200)
                .then()
                .body("fullName", equalTo("Tara Sen"));
    }

    @Test(groups = "functional", description = "API-018 BR-04 • Enforce name length")
    public void tooLong() throws Exception {
        error(customers.update(person().token(), Map.of("fullName", "A".repeat(81))), 400);
    }

    @Test(groups = "functional", description = "API-019 BR-04 • Require a name")
    public void requiredName() throws Exception {
        error(customers.update(person().token(), Map.of()), 400);
    }

    @Test(groups = "functional", description = "API-020 BR-04 • Keep changes across reads")
    public void persist() throws Exception {
        var p = person();
        ok(customers.update(p.token(), Map.of("fullName", "Anu Demo")), 200);
        ok(customers.profile(p.token()), 200).then().body("fullName", equalTo("Anu Demo"));
    }

    @Test(groups = "functional", description = "API-021 BR-05 • List customers")
    public void adminList() throws Exception {
        var p = person();
        ok(ops.customers(admin, ""), 200).then().body("items.id", hasItem((int) p.customerId()));
    }

    @Test(groups = "functional", description = "API-022 BR-05 • Resolve specific customer")
    public void adminDetail() throws Exception {
        var p = person();
        assertEquals(
                ok(ops.customer(admin, p.customerId()), 200).jsonPath().getLong("userId"),
                p.userId());
    }

    @Test(groups = "functional", description = "API-023 BR-06 • Read second page")
    public void pagination() throws Exception {
        person();
        person();
        ok(ops.customers(admin, "?size=1&page=1"), 200)
                .then()
                .body("page", equalTo(1), "items", hasSize(1));
    }

    @Test(groups = "functional", description = "API-024 BR-06 • Read oldest customers first")
    public void sorting() throws Exception {
        person();
        person();
        var r = ok(ops.customers(admin, "?sort=id,asc&size=2"), 200);
        assertTrue(r.jsonPath().getLong("items[0].id") < r.jsonPath().getLong("items[1].id"));
    }

    @Test(groups = "functional", description = "API-025 BR-05 • Protect customer directory")
    public void denyAdmin() throws Exception {
        error(ops.customers(person().token(), ""), 403);
    }

    @Test(groups = "functional", description = "API-026 BR-06 • Disallow unknown sort fields")
    public void invalidSort() throws Exception {
        error(ops.customers(admin, "?sort=secret,asc"), 400);
    }
}
