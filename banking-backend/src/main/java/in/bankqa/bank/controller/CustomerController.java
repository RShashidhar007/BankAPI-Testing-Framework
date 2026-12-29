package in.bankqa.bank.controller;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.mapper.Views;
import in.bankqa.bank.service.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class CustomerController {
    private final IdentityService identity;

    public CustomerController(IdentityService identity) {
        this.identity = identity;
    }

    @GetMapping("/customers/me")
    @SecurityRequirement(name = "bearer")
    public CustomerView getCustomersMe(@AuthenticationPrincipal Principal user) {
        return Views.customer(identity.own(user.id()));
    }

    @PutMapping("/customers/me")
    @SecurityRequirement(name = "bearer")
    public CustomerView putCustomersMe(
            @AuthenticationPrincipal Principal user, @Valid @RequestBody Profile body) {
        return identity.update(user.id(), body);
    }
}
