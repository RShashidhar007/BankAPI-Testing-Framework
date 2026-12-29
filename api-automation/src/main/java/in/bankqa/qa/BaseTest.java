package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import io.restassured.response.Response;

import org.testng.annotations.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

public abstract class BaseTest {
    protected final AuthenticationClient auth = new AuthenticationClient();
    protected final TokenManager tokens = new TokenManager();
    protected final AccountClient accounts = new AccountClient();
    protected final CustomerClient customers = new CustomerClient();
    protected final TransactionClient tx = new TransactionClient();
    protected final BeneficiaryClient payees = new BeneficiaryClient();
    protected final AdminClient ops = new AdminClient();
    protected String admin;
    protected static final long UNKNOWN = 9000000000000000000L;

    @BeforeClass(alwaysRun = true)
    public void localSimulation() {
        auth.health().then().statusCode(200).body("status", equalTo("UP"));
        admin = tokens.admin();
        auth.me(admin)
                .then()
                .statusCode(200)
                .body("role", equalTo("ADMIN"), "email", equalTo("admin@bankqa.test"));
    }

    @AfterSuite(alwaysRun = true)
    public void finish() throws Exception {
        TestCleanup.finish();
    }

    protected Response ok(Response r, int expected) {
        r.then().spec(ResponseSpecificationFactory.json(expected));
        return r;
    }

    protected Response error(Response r, int status) {
        ok(r, status)
                .then()
                .body(
                        "status",
                        equalTo(status),
                        "code",
                        not(emptyString()),
                        "message",
                        not(emptyString()));
        return r;
    }

    protected long id(Response r) {
        return r.jsonPath().getLong("id");
    }

    protected Person person() {
        var data = fresh();
        var p = ok(auth.register(data), 201).as(Profile.class);
        return new Person(
                p.userId(), p.id(), data.email(), tokens.login(data.email(), data.password()));
    }

    protected Wallet open(Person p) {
        return new Wallet(p, id(ok(accounts.open(p.token(), Map.of()), 201)));
    }

    protected Wallet wallet() {
        return open(person());
    }

    protected Cash cash(Wallet w, String n) {
        return new Cash(w.id(), new BigDecimal(n));
    }

    protected Wallet funded(String amount) {
        var w = wallet();
        deposit(w, amount);
        return w;
    }

    protected Response deposit(Wallet w, String n) {
        return ok(tx.deposit(admin, cash(w, n)), 200);
    }

    protected Response withdraw(Wallet w, String n) {
        return tx.withdraw(w.token(), cash(w, n));
    }

    protected Response move(Wallet a, Wallet b, String n, String key) {
        return tx.transfer(a.token(), new Transfer(a.id(), b.id(), new BigDecimal(n)), key);
    }

    protected void status(Wallet w, String status) {
        ok(ops.status(admin, w.id(), status), 200).then().body("status", equalTo(status));
    }

    protected BigDecimal balance(Wallet w) {
        return new BigDecimal(
                ok(accounts.balance(w.token(), w.id()), 200).jsonPath().getString("balance"));
    }

    protected void money(BigDecimal actual, String expected) {
        assertEquals(
                actual.compareTo(new BigDecimal(expected)),
                0,
                "Actual INR " + actual + ", expected " + expected);
    }

    protected Response history(Wallet w, String query) {
        return ok(accounts.history(w.token(), w.id(), query), 200);
    }

    protected Response add(Person p, Wallet w) {
        return payees.add(p.token(), Map.of("accountId", w.id(), "nickname", "Asha"));
    }

    protected List<Response> race(Supplier<Response> left, Supplier<Response> right)
            throws Exception {
        var gate = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var one =
                    pool.submit(
                            () -> {
                                gate.await(5, TimeUnit.SECONDS);
                                return left.get();
                            });
            var two =
                    pool.submit(
                            () -> {
                                gate.await(5, TimeUnit.SECONDS);
                                return right.get();
                            });
            return List.of(one.get(35, TimeUnit.SECONDS), two.get(35, TimeUnit.SECONDS));
        }
    }
}
