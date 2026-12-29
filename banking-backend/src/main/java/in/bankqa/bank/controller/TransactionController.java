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
public class TransactionController {
    private final LedgerService ledger;

    public TransactionController(LedgerService ledger) {
        this.ledger = ledger;
    }

    @PostMapping("/transactions/deposit")
    @SecurityRequirement(name = "bearer")
    public Receipt postTransactionsDeposit(
            @AuthenticationPrincipal Principal user, @Valid @RequestBody Cash body) {
        return ledger.deposit(user.id(), body);
    }

    @PostMapping("/transactions/withdraw")
    @SecurityRequirement(name = "bearer")
    public Receipt postTransactionsWithdraw(
            @AuthenticationPrincipal Principal user, @Valid @RequestBody Cash body) {
        return ledger.withdraw(user.id(), body);
    }

    @PostMapping("/transactions/transfer")
    @SecurityRequirement(name = "bearer")
    public Receipt postTransactionsTransfer(
            @AuthenticationPrincipal Principal user,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody Transfer body) {
        return ledger.transfer(user.id(), key, body);
    }

    @GetMapping("/transactions/{id}")
    @SecurityRequirement(name = "bearer")
    public Receipt getTransactionsById(
            @AuthenticationPrincipal Principal user, @PathVariable long id) {
        return ledger.detail(user.id(), id);
    }

    @GetMapping("/accounts/{id}/transactions")
    @SecurityRequirement(name = "bearer")
    public Listing<Receipt> getAccountsByIdTransactions(
            @AuthenticationPrincipal Principal user,
            @PathVariable long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return ledger.history(user.id(), id, Rules.page(page, size, sort));
    }
}
