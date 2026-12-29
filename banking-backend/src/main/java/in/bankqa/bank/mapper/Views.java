package in.bankqa.bank.mapper;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;

public final class Views {
    private Views() {}

    public static CustomerView customer(Customer c) {
        return new CustomerView(c.id, c.userId, c.fullName);
    }

    public static AccountView account(Account a) {
        return new AccountView(a.id, a.accountNumber, a.status, a.balance, "INR");
    }

    public static Receipt receipt(Movement m) {
        return new Receipt(
                m.id, m.kind, m.sourceId, m.destinationId, m.amount, m.status, m.createdAt);
    }

    public static BeneficiaryView payee(Beneficiary b) {
        return new BeneficiaryView(b.id, b.accountId, b.nickname);
    }

    public static AuditView audit(Audit a) {
        return new AuditView(a.id, a.actorId, a.action, a.targetId, a.createdAt);
    }
}
