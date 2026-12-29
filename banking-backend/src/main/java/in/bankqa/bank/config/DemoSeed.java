package in.bankqa.bank.config;

import in.bankqa.bank.service.IdentityService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
@Profile("qa")
public class DemoSeed {
    @Bean
    ApplicationRunner provision(
            IdentityService identity,
            @Value("${ADMIN_PASSWORD}") String admin,
            @Value("${DEMO_PASSWORD}") String customer) {
        return args -> identity.seed(admin, customer);
    }
}
