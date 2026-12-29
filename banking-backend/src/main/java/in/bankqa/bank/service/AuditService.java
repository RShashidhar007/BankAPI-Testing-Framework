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
public class AuditService {
    private final AuditRepository audits;

    public AuditService(AuditRepository audits) {
        this.audits = audits;
    }

    public void add(long actor, String action, long target) {
        Audit a = new Audit();
        a.actorId = actor;
        a.action = action;
        a.targetId = target;
        audits.save(a);
    }

    public Listing<AuditView> list(Pageable page) {
        return Listing.of(audits.findAll(page).map(Views::audit));
    }
}
