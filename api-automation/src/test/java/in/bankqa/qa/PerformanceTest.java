package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class PerformanceTest extends BaseTest {
    @Test(groups = "performance", description = "API-114 BR-19 • Measure balance read time")
    public void localBalanceBudget() throws Exception {
        var a = funded("2");
        var r = ok(accounts.balance(a.token(), a.id()), 200);
        assertTrue(
                r.time() <= Long.parseLong(ConfigurationManager.get("MAX_RESPONSE_MS")),
                "Elapsed ms " + r.time());
    }
}
