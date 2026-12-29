package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import org.testng.annotations.Test;

import java.util.*;

public class AuthenticationTest extends BaseTest {
    @Test(groups = "functional", description = "API-001 BR-01 • Create a customer")
    public void registration() throws Exception {
        ok(auth.register(fresh()), 201)
                .then()
                .body(
                        "fullName",
                        equalTo("Riya Test"),
                        "id",
                        greaterThan(0),
                        "userId",
                        greaterThan(0));
    }

    @Test(groups = "functional", description = "API-002 BR-01 • Reject case variants")
    public void duplicate() throws Exception {
        var d = fresh();
        ok(auth.register(d), 201);
        error(
                auth.register(
                        new Registration(d.email().toUpperCase(), d.password(), d.fullName())),
                409);
    }

    @Test(groups = "functional", description = "API-003 BR-01 • Reject malformed address")
    public void badEmail() throws Exception {
        var d = fresh();
        error(auth.register(new Registration("broken", d.password(), d.fullName())), 400);
    }

    @Test(groups = "functional", description = "API-004 BR-01 • Require email")
    public void emptyEmail() throws Exception {
        var d = fresh();
        error(auth.register(new Registration("", d.password(), d.fullName())), 400);
    }

    @Test(groups = "functional", description = "API-005 BR-02 • Require password")
    public void missingPassword() throws Exception {
        error(auth.register(Map.of("email", fresh().email(), "fullName", "QA User")), 400);
    }

    @Test(groups = "functional", description = "API-006 BR-02 • Enforce password classes")
    public void weakPassword() throws Exception {
        error(auth.register(new Registration(fresh().email(), "onlylowercase", "QA User")), 400);
    }

    @Test(groups = "functional", description = "API-007 BR-01 • Require registration content")
    public void emptyBody() throws Exception {
        error(auth.register(Map.of()), 400);
    }

    @Test(groups = "functional", description = "API-008 BR-03 • Reject supplied privileges")
    public void roleInjection() throws Exception {
        var d = fresh();
        error(
                auth.register(
                        Map.of(
                                "email",
                                d.email(),
                                "password",
                                d.password(),
                                "fullName",
                                d.fullName(),
                                "role",
                                "ADMIN")),
                400);
        error(auth.login(new Login(d.email(), d.password())), 401);
    }

    @Test(groups = "functional", description = "API-009 BR-03 • Authenticate valid customer")
    public void login() throws Exception {
        var d = fresh();
        ok(auth.register(d), 201);
        ok(auth.login(new Login(d.email(), d.password())), 200)
                .then()
                .body("user.role", equalTo("CUSTOMER"), "expiresIn", greaterThan(0));
    }

    @Test(groups = "functional", description = "API-010 BR-03 • Refuse incorrect password")
    public void wrongPassword() throws Exception {
        var d = fresh();
        ok(auth.register(d), 201);
        error(auth.login(new Login(d.email(), key())), 401)
                .then()
                .body("code", equalTo("CREDENTIALS"));
    }

    @Test(groups = "functional", description = "API-011 BR-03 • Require login fields")
    public void missingCredentials() throws Exception {
        error(auth.login(Map.of()), 400);
    }

    @Test(groups = "functional", description = "API-012 BR-03 • Read authenticated identity")
    public void authProfile() throws Exception {
        var p = person();
        var r = ok(auth.me(p.token()), 200);
        assertEquals(id(r), p.userId());
        assertEquals(r.<String>path("email"), p.email());
    }

    @Test(groups = "functional", description = "API-013 BR-03 • Require bearer token")
    public void noToken() throws Exception {
        error(auth.me(null), 401).then().body("code", equalTo("UNAUTHORIZED"));
    }

    @Test(groups = "functional", description = "API-014 BR-03 • Reject malformed token")
    public void invalidToken() throws Exception {
        error(auth.me("invalid"), 401).then().body("code", equalTo("UNAUTHORIZED"));
    }

    @Test(groups = "functional", description = "API-015 BR-03 • Enforce session expiry")
    public void expired() throws Exception {
        var secret =
                io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        ConfigurationManager.get("JWT_SECRET")
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var expired =
                io.jsonwebtoken.Jwts.builder()
                        .issuer("bankqa")
                        .subject("1")
                        .expiration(new Date(System.currentTimeMillis() - 60000))
                        .signWith(secret)
                        .compact();
        error(auth.me(expired), 401).then().body("code", equalTo("EXPIRED"));
    }
}
