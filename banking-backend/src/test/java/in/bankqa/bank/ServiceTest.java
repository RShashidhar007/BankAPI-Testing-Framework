package in.bankqa.bank;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;
import in.bankqa.bank.exception.*;
import in.bankqa.bank.repository.*;
import in.bankqa.bank.security.Tokens;
import in.bankqa.bank.service.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ServiceTest {
    @Mock AccountRepository accounts;
    @Mock BeneficiaryRepository payees;
    @Mock MovementRepository movements;
    @Mock TransferRequestRepository requests;
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock CustomerRepository customers;
    @Mock IdentityService identity;
    @Mock AuditService audit;
    @Mock Tokens tokens;
    @InjectMocks AccountService accountService;
    @InjectMocks LedgerService ledger;
    Account a, b;

    private Account account(long id, String balance) {
        Account row = new Account();
        row.id = id;
        row.customerId = 9L;
        row.balance = new BigDecimal(balance);
        return row;
    }

    private void owner() {
        Customer c = new Customer();
        c.id = 9L;
        when(identity.own(1L)).thenReturn(c);
    }

    private void posting() {
        when(movements.save(any()))
                .thenAnswer(
                        call -> {
                            Movement m = call.getArgument(0);
                            m.id = 41L;
                            return m;
                        });
    }

    @BeforeEach
    void balances() {
        a = account(3, "15.10");
        b = account(2, "8.90");
    }

    @Test
    void registerNormalizesEmailHashesAndAssignsCustomer() {
        var bcrypt = new BCryptPasswordEncoder(4);
        var service = new IdentityService(users, roles, customers, bcrypt, tokens, audit);
        var customerRole = new Role();
        when(roles.findByName("CUSTOMER")).thenReturn(customerRole);
        when(users.save(any()))
                .thenAnswer(
                        i -> {
                            User u = i.getArgument(0);
                            u.id = 7L;
                            return u;
                        });
        when(customers.save(any()))
                .thenAnswer(
                        i -> {
                            Customer c = i.getArgument(0);
                            c.id = 6L;
                            return c;
                        });
        String password = UUID.randomUUID() + "Qa4";
        assertEquals(
                7,
                service.register(new Register("QA@bankqa.test", password, "Test User")).userId());
        verify(users)
                .save(
                        argThat(
                                u ->
                                        u.email.equals("qa@bankqa.test")
                                                && bcrypt.matches(password, u.passwordHash)
                                                && u.roles.equals(Set.of(customerRole))));
        verify(audit).add(7, "REGISTER", 6);
    }

    @Test
    void duplicateEmailStopsBeforeInsertion() {
        when(users.findByEmail(any())).thenReturn(Optional.of(new User()));
        var service = new IdentityService(users, roles, customers, null, tokens, audit);
        assertEquals(
                409,
                assertThrows(
                                BankError.class,
                                () ->
                                        service.register(
                                                new Register(
                                                        "taken@bankqa.test",
                                                        "unused",
                                                        "Taken User")))
                        .status);
        verify(users, never()).save(any());
    }

    @Test
    void newAccountHasZeroOpeningBalance() {
        owner();
        when(accounts.save(any()))
                .thenAnswer(
                        i -> {
                            Account row = i.getArgument(0);
                            row.id = 5L;
                            return row;
                        });
        var view = accountService.open(1);
        assertEquals("ACTIVE", view.status());
        assertEquals("INR", view.currency());
        assertEquals(new BigDecimal("0.00"), view.balance());
    }

    @Test
    void depositExactPaise() {
        posting();
        when(accounts.lock(3L)).thenReturn(Optional.of(a));
        assertEquals("DEPOSIT", ledger.deposit(7, new Cash(3L, new BigDecimal("0.11"))).kind());
        assertEquals(new BigDecimal("15.21"), a.balance);
    }

    @Test
    void withdrawalDebitsSource() {
        owner();
        posting();
        when(accounts.lock(3L)).thenReturn(Optional.of(a));
        assertEquals(3L, ledger.withdraw(1, new Cash(3L, new BigDecimal("6.80"))).sourceId());
        assertEquals(new BigDecimal("8.30"), a.balance);
    }

    @Test
    void insufficientFundsNeverPosts() {
        owner();
        when(accounts.lock(3L)).thenReturn(Optional.of(a));
        assertEquals(
                "INSUFFICIENT_FUNDS",
                assertThrows(
                                BankError.class,
                                () -> ledger.withdraw(1, new Cash(3L, new BigDecimal("15.11"))))
                        .code);
        verifyNoInteractions(movements, audit);
    }

    @Test
    void transferLocksInOrderAndMovesExactAmount() {
        owner();
        posting();
        when(accounts.lock(2L)).thenReturn(Optional.of(b));
        when(accounts.lock(3L)).thenReturn(Optional.of(a));
        ledger.transfer(1, "unit", new Transfer(3L, 2L, new BigDecimal("5.05")));
        InOrder locks = inOrder(accounts);
        locks.verify(accounts).lock(2L);
        locks.verify(accounts).lock(3L);
        assertEquals(new BigDecimal("10.05"), a.balance);
        assertEquals(new BigDecimal("13.95"), b.balance);
        verify(requests).save(argThat(r -> r.transactionId == 41L && r.requestKey.equals("unit")));
    }

    @Test
    void precisionFailurePrecedesLock() {
        assertThrows(
                BankError.class, () -> ledger.deposit(7, new Cash(3L, new BigDecimal("2.001"))));
        verifyNoInteractions(accounts);
    }

    @Test
    void selfTransferRejectedBeforePersistence() {
        assertThrows(
                BankError.class,
                () -> ledger.transfer(1, "x", new Transfer(2L, 2L, BigDecimal.ONE)));
        verifyNoInteractions(accounts, requests);
    }

    @Test
    void exceptionMapsToPublicProblem() {
        var response = new Errors().handle(BankError.forbidden());
        assertEquals(403, response.getStatusCode().value());
        assertEquals("FORBIDDEN", response.getBody().code());
    }

    @Test
    void expiredSessionCannotBeRead() {
        var issuer = new Tokens(UUID.randomUUID().toString(), -60);
        var session = issuer.issue(new Principal(2, "qa@bankqa.test", "CUSTOMER"));
        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> issuer.read(session.token()));
    }
}
