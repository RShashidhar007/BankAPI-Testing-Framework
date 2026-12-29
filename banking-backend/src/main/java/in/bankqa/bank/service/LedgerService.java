package in.bankqa.bank.service;

import static in.bankqa.bank.exception.BankError.*;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;
import in.bankqa.bank.exception.BankError;
import in.bankqa.bank.mapper.Views;
import in.bankqa.bank.repository.*;
import in.bankqa.bank.validation.Rules;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class LedgerService {
    private final AccountRepository accounts;
    private final MovementRepository movements;
    private final TransferRequestRepository requests;
    private final UserRepository users;
    private final IdentityService identity;
    private final AuditService audit;

    public LedgerService(
            AccountRepository accounts,
            MovementRepository movements,
            TransferRequestRepository requests,
            UserRepository users,
            IdentityService identity,
            AuditService audit) {
        this.accounts = accounts;
        this.movements = movements;
        this.requests = requests;
        this.users = users;
        this.identity = identity;
        this.audit = audit;
    }

    private Account active(long id) {
        Account a = accounts.lock(id).orElseThrow(() -> missing());
        if (!a.status.equals("ACTIVE")) throw conflict("Inactive account");
        return a;
    }

    private void credit(Account account, BigDecimal amount) {
        var result = account.balance.add(amount);
        if (result.compareTo(new BigDecimal("99999999999999999.99")) > 0)
            throw conflict("Balance limit exceeded");
        account.balance = result;
    }

    private void debit(long user, Account source, BigDecimal amount) {
        if (!identity.own(user).id.equals(source.customerId)) throw forbidden();
        if (source.balance.compareTo(amount) < 0)
            throw new BankError(409, "INSUFFICIENT_FUNDS", "Insufficient funds");
        source.balance = source.balance.subtract(amount);
    }

    private Receipt post(long user, String kind, Long from, Long to, BigDecimal amount) {
        Movement m = new Movement();
        m.kind = kind;
        m.sourceId = from;
        m.destinationId = to;
        m.amount = amount.setScale(2);
        movements.save(m);
        audit.add(user, kind, m.id);
        return Views.receipt(m);
    }

    public Receipt deposit(long admin, Cash input) {
        Rules.amount(input.amount());
        credit(active(input.accountId()), input.amount());
        return post(admin, "DEPOSIT", null, input.accountId(), input.amount());
    }

    public Receipt withdraw(long user, Cash input) {
        Rules.amount(input.amount());
        debit(user, active(input.accountId()), input.amount());
        return post(user, "WITHDRAWAL", input.accountId(), null, input.amount());
    }

    public Receipt transfer(long user, String key, Transfer t) {
        Rules.amount(t.amount());
        if (key == null || !key.matches("[a-zA-Z0-9_-]{1,80}"))
            throw invalid("Supply a valid Idempotency-Key");
        if (t.sourceId().equals(t.destinationId())) throw invalid("Select different accounts");

        // Serialize this sender's key namespace, including first use on different source accounts.
        users.lockSender(user);
        var existing = requests.findByUserIdAndRequestKey(user, key);
        if (existing.isPresent()) {
            Movement m = movements.findById(existing.get().transactionId).orElseThrow();
            if (!m.sourceId.equals(t.sourceId())
                    || !m.destinationId.equals(t.destinationId())
                    || m.amount.compareTo(t.amount()) != 0)
                throw conflict("Key already used with different data");
            return Views.receipt(m);
        }
        // Lock both rows in ascending order even for transfers in opposite directions.
        Account low = active(Math.min(t.sourceId(), t.destinationId()));
        Account high = active(Math.max(t.sourceId(), t.destinationId()));
        boolean ascending = t.sourceId() < t.destinationId();
        debit(user, ascending ? low : high, t.amount());
        credit(ascending ? high : low, t.amount());
        var receipt = post(user, "TRANSFER", t.sourceId(), t.destinationId(), t.amount());
        TransferRequest request = new TransferRequest();
        request.userId = user;
        request.requestKey = key;
        request.transactionId = receipt.id();
        requests.save(request);
        return receipt;
    }

    public Receipt detail(long user, long id) {
        Movement m = movements.findById(id).orElseThrow(() -> missing());
        long customer = identity.own(user).id;
        if (!belongs(m.sourceId, customer) && !belongs(m.destinationId, customer))
            throw forbidden();
        return Views.receipt(m);
    }

    private boolean belongs(Long id, long customer) {
        return id != null && accounts.findById(id).orElseThrow().customerId == customer;
    }

    public Listing<Receipt> history(long user, long id, Pageable page) {
        Account a = accounts.findById(id).orElseThrow(() -> missing());
        if (!identity.own(user).id.equals(a.customerId)) throw forbidden();
        return Listing.of(
                movements.findBySourceIdOrDestinationId(id, id, page).map(Views::receipt));
    }

    public Listing<Receipt> list(Pageable page) {
        return Listing.of(movements.findAll(page).map(Views::receipt));
    }
}
