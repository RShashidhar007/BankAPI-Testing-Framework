package in.bankqa.bank;

import static org.junit.jupiter.api.Assertions.*;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;
import in.bankqa.bank.exception.*;
import in.bankqa.bank.repository.*;
import in.bankqa.bank.service.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.testcontainers.containers.MSSQLServerContainer;
import org.testcontainers.junit.jupiter.*;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.util.UUID;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class SqlServerIntegrationTest {
    @Container
    static final MSSQLServerContainer<?> db =
            new MSSQLServerContainer<>("mcr.microsoft.com/mssql/server:2022-latest")
                    .acceptLicense()
                    .withPassword("Qa9" + UUID.randomUUID());

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry config) throws Exception {
        try (var connection =
                        DriverManager.getConnection(
                                db.getJdbcUrl(), db.getUsername(), db.getPassword());
                var create = connection.prepareStatement("CREATE DATABASE BankQA_DB")) {
            create.execute();
        }
        config.add(
                "spring.datasource.url",
                () -> db.getJdbcUrl() + ";databaseName=BankQA_DB;trustServerCertificate=true");
        config.add("spring.datasource.username", db::getUsername);
        config.add("spring.datasource.password", db::getPassword);
        config.add("bank.secret", () -> UUID.randomUUID().toString());
    }

    @Autowired IdentityService identity;
    @Autowired AccountService accounts;
    @Autowired LedgerService ledger;
    @Autowired JdbcTemplate sql;

    @Test
    void creditOverflowRollsBackDebitAndKey() {
        var user = customer();
        long a = accounts.open(user).id(), b = accounts.open(user).id();
        ledger.deposit(user, new Cash(a, BigDecimal.TEN));
        ledger.deposit(user, new Cash(b, new BigDecimal("99999999999999999.99")));
        assertThrows(
                BankError.class,
                () -> ledger.transfer(user, "overflow", new Transfer(a, b, BigDecimal.ONE)));
        assertEquals(new BigDecimal("10.00"), accounts.own(user, a).balance);
        assertEquals(
                0,
                sql.queryForObject(
                        "SELECT COUNT(*) FROM Transactions WHERE source_id=?", Integer.class, a));
        assertEquals(
                0,
                sql.queryForObject(
                        "SELECT COUNT(*) FROM TransferRequests WHERE user_id=?",
                        Integer.class,
                        user));
    }

    @Test
    void replayReturnsDurableReceipt() {
        var user = customer();
        long a = accounts.open(user).id(), b = accounts.open(user).id();
        ledger.deposit(user, new Cash(a, BigDecimal.TEN));
        Transfer t = new Transfer(a, b, BigDecimal.ONE);
        long first = ledger.transfer(user, "same", t).id();
        assertEquals(first, ledger.transfer(user, "same", t).id());
        assertEquals(new BigDecimal("9.00"), accounts.own(user, a).balance);
        assertEquals(new BigDecimal("1.00"), accounts.own(user, b).balance);
    }

    private long customer() {
        return identity.register(
                        new Register(
                                UUID.randomUUID() + "@bankqa.test",
                                "Qa9" + UUID.randomUUID(),
                                "Test Customer"))
                .userId();
    }
}
