package in.bankqa.bank.service;

import static in.bankqa.bank.exception.BankError.*;

import in.bankqa.bank.dto.Api.*;
import in.bankqa.bank.entity.*;
import in.bankqa.bank.exception.BankError;
import in.bankqa.bank.mapper.Views;
import in.bankqa.bank.repository.*;
import in.bankqa.bank.security.Tokens;
import in.bankqa.bank.validation.Rules;

import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class IdentityService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final CustomerRepository customers;
    private final BCryptPasswordEncoder encoder;
    private final Tokens tokens;
    private final AuditService audit;

    public IdentityService(
            UserRepository users,
            RoleRepository roles,
            CustomerRepository customers,
            BCryptPasswordEncoder encoder,
            Tokens tokens,
            AuditService audit) {
        this.users = users;
        this.roles = roles;
        this.customers = customers;
        this.encoder = encoder;
        this.tokens = tokens;
        this.audit = audit;
    }

    public CustomerView register(Register input) {
        if ("admin@bankqa.test".equalsIgnoreCase(input.email()))
            throw conflict("Reserved QA address");
        String name = Rules.name(input.fullName());
        User user = create(input.email(), input.password(), "CUSTOMER");
        Customer c = new Customer();
        c.userId = user.id;
        c.fullName = name;
        customers.save(c);
        audit.add(user.id, "REGISTER", c.id);
        return Views.customer(c);
    }

    private User create(String email, String password, String role) {
        email = email.toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent()) throw conflict("Email already registered");
        User user = new User();
        user.email = email;
        user.passwordHash = encoder.encode(password);
        user.roles.add(roles.findByName(role));
        return users.save(user);
    }

    public void seed(String adminPassword, String customerPassword) {
        String admin = "admin@bankqa.test";
        if (users.findByEmail(admin).isEmpty()) create(admin, adminPassword, "ADMIN");
        String email = "demo@bankqa.test";
        if (users.findByEmail(email).isEmpty())
            register(new Register(email, customerPassword, "Asha Demo"));
    }

    public Session login(Login input) {
        BankError denied = new BankError(401, "CREDENTIALS", "Invalid credentials");
        User u =
                users.findByEmail(input.email().toLowerCase(Locale.ROOT)).orElseThrow(() -> denied);
        if (input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
                || !encoder.matches(input.password(), u.passwordHash)) throw denied;
        return tokens.issue(new Principal(u.id, u.email, u.roles.iterator().next().name));
    }

    public Customer own(long user) {
        return customers.findByUserId(user).orElseThrow(() -> missing());
    }

    public CustomerView update(long user, Profile data) {
        Customer c = own(user);
        c.fullName = Rules.name(data.fullName());
        audit.add(user, "PROFILE", c.id);
        return Views.customer(c);
    }

    public CustomerView customer(long id) {
        return Views.customer(customers.findById(id).orElseThrow(() -> missing()));
    }

    public Listing<CustomerView> list(Pageable page) {
        return Listing.of(customers.findAll(page).map(Views::customer));
    }
}
