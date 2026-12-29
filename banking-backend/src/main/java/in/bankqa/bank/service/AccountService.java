package in.bankqa.bank.service;

import static in.bankqa.bank.exception.BankError.*;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;
import in.bankqa.bank.mapper.Views;
import in.bankqa.bank.repository.*;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class AccountService {
    private final AccountRepository accounts;
    private final BeneficiaryRepository beneficiaries;
    private final IdentityService identity;
    private final AuditService audit;

    public AccountService(
            AccountRepository accounts,
            BeneficiaryRepository beneficiaries,
            IdentityService identity,
            AuditService audit) {
        this.accounts = accounts;
        this.beneficiaries = beneficiaries;
        this.identity = identity;
        this.audit = audit;
    }

    public AccountView open(long user) {
        Account a = new Account();
        a.accountNumber = UUID.randomUUID().toString().replace("-", "");
        a.customerId = identity.own(user).id;
        accounts.save(a);
        audit.add(user, "OPEN", a.id);
        return Views.account(a);
    }

    public Account get(long id) {
        return accounts.findById(id).orElseThrow(() -> missing());
    }

    public Account own(long user, long id) {
        Account a = get(id);
        if (!a.customerId.equals(identity.own(user).id)) throw forbidden();
        return a;
    }

    public Listing<AccountView> list(long user, Pageable page) {
        return Listing.of(
                accounts.findByCustomerId(identity.own(user).id, page).map(Views::account));
    }

    public AccountView status(long admin, long id, ChangeStatus status) {
        Account a = accounts.lock(id).orElseThrow(() -> missing());
        a.status = status.status();
        audit.add(admin, a.status, a.id);
        return Views.account(a);
    }

    public BeneficiaryView add(long user, Payee input) {
        Beneficiary b = new Beneficiary();
        b.customerId = identity.own(user).id;
        b.accountId = get(input.accountId()).id;
        b.nickname = input.nickname().strip();
        beneficiaries.save(b);
        audit.add(user, "ADD_PAYEE", b.id);
        return Views.payee(b);
    }

    public Listing<BeneficiaryView> payees(long user, Pageable page) {
        return Listing.of(
                beneficiaries.findByCustomerId(identity.own(user).id, page).map(Views::payee));
    }

    public void remove(long user, long id) {
        var b = beneficiaries.findById(id).orElseThrow(() -> missing());
        if (!b.customerId.equals(identity.own(user).id)) throw forbidden();
        beneficiaries.delete(b);
        audit.add(user, "REMOVE_PAYEE", id);
    }
}
