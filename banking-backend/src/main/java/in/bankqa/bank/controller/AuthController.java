package in.bankqa.bank.controller;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.service.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private final IdentityService identity;

    public AuthController(IdentityService identity) {
        this.identity = identity;
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerView postAuthRegister(@Valid @RequestBody Register body) {
        return identity.register(body);
    }

    @PostMapping("/auth/login")
    public Session postAuthLogin(@Valid @RequestBody Login body) {
        return identity.login(body);
    }

    @GetMapping("/auth/me")
    @SecurityRequirement(name = "bearer")
    public Principal getAuthMe(@AuthenticationPrincipal Principal user) {
        return user;
    }
}
