package in.bankqa.bank.controller;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.exception.BankError;
import in.bankqa.bank.mapper.Views;
import in.bankqa.bank.service.*;
import in.bankqa.bank.validation.Rules;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/accounts")
    @SecurityRequirement(name = "bearer")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountView postAccounts(
            @AuthenticationPrincipal Principal user,
            @RequestBody(required = false) java.util.Map<String, Object> fields) {
        if (fields != null && !fields.isEmpty())
            throw BankError.invalid("Accounts open with zero balance");
        return accounts.open(user.id());
    }

    @GetMapping("/accounts")
    @SecurityRequirement(name = "bearer")
    public Listing<AccountView> getAccounts(
            @AuthenticationPrincipal Principal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return accounts.list(user.id(), Rules.page(page, size, sort));
    }

    @GetMapping("/accounts/{id}")
    @SecurityRequirement(name = "bearer")
    public AccountView getAccountsById(
            @AuthenticationPrincipal Principal user, @PathVariable long id) {
        return Views.account(accounts.own(user.id(), id));
    }

    @GetMapping("/accounts/{id}/balance")
    @SecurityRequirement(name = "bearer")
    public Balance getAccountsByIdBalance(
            @AuthenticationPrincipal Principal user, @PathVariable long id) {
        return new Balance(id, accounts.own(user.id(), id).balance, "INR");
    }
}
