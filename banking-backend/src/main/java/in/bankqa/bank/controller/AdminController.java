package in.bankqa.bank.controller;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.service.*;
import in.bankqa.bank.validation.Rules;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AdminController {
    private final IdentityService identity;
    private final AccountService accounts;
    private final LedgerService ledger;
    private final AuditService audit;

    public AdminController(
            IdentityService identity,
            AccountService accounts,
            LedgerService ledger,
            AuditService audit) {
        this.identity = identity;
        this.accounts = accounts;
        this.ledger = ledger;
        this.audit = audit;
    }

    @GetMapping("/admin/customers")
    @SecurityRequirement(name = "bearer")
    public Listing<CustomerView> getAdminCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return identity.list(Rules.page(page, size, sort));
    }

    @GetMapping("/admin/customers/{id}")
    @SecurityRequirement(name = "bearer")
    public CustomerView getAdminCustomersById(@PathVariable long id) {
        return identity.customer(id);
    }

    @PatchMapping("/admin/accounts/{id}/status")
    @SecurityRequirement(name = "bearer")
    public AccountView patchAdminAccountsByIdStatus(
            @AuthenticationPrincipal Principal user,
            @PathVariable long id,
            @Valid @RequestBody ChangeStatus body) {
        return accounts.status(user.id(), id, body);
    }

    @GetMapping("/admin/transactions")
    @SecurityRequirement(name = "bearer")
    public Listing<Receipt> getAdminTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return ledger.list(Rules.page(page, size, sort));
    }

    @GetMapping("/admin/audit-logs")
    @SecurityRequirement(name = "bearer")
    public Listing<AuditView> getAdminAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return audit.list(Rules.page(page, size, sort));
    }
}
