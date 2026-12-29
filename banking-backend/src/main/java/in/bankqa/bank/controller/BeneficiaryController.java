package in.bankqa.bank.controller;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.service.*;
import in.bankqa.bank.validation.Rules;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class BeneficiaryController {
    private final AccountService accounts;

    public BeneficiaryController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/beneficiaries")
    @SecurityRequirement(name = "bearer")
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryView postBeneficiaries(
            @AuthenticationPrincipal Principal user, @Valid @RequestBody Payee body) {
        return accounts.add(user.id(), body);
    }

    @GetMapping("/beneficiaries")
    @SecurityRequirement(name = "bearer")
    public Listing<BeneficiaryView> getBeneficiaries(
            @AuthenticationPrincipal Principal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {
        return accounts.payees(user.id(), Rules.page(page, size, sort));
    }

    @DeleteMapping("/beneficiaries/{id}")
    @SecurityRequirement(name = "bearer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBeneficiariesById(
            @AuthenticationPrincipal Principal user, @PathVariable long id) {
        accounts.remove(user.id(), id);
    }
}
