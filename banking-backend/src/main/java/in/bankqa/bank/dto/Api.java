package in.bankqa.bank.dto;

import jakarta.validation.constraints.*;

import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class Api {
    private Api() {}

    public record Register(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])[!-~]{10,72}$")
                    String password,
            @NotBlank @Size(min = 2, max = 80) String fullName) {}

    public record Login(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password) {}

    public record Profile(@NotBlank @Size(min = 2, max = 80) String fullName) {}

    public record ChangeStatus(@NotNull @Pattern(regexp = "ACTIVE|INACTIVE") String status) {}

    public record Cash(
            @NotNull @Positive Long accountId,
            @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount) {}

    public record Transfer(
            @NotNull @Positive Long sourceId,
            @NotNull @Positive Long destinationId,
            @NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal amount) {}

    public record Payee(
            @NotNull @Positive Long accountId, @NotBlank @Size(max = 50) String nickname) {}

    public record Principal(long id, String email, String role) {}

    public record Session(String token, long expiresIn, Principal user) {}

    public record CustomerView(long id, long userId, String fullName) {}

    public record AccountView(
            long id, String accountNumber, String status, BigDecimal balance, String currency) {}

    public record Balance(long accountId, BigDecimal balance, String currency) {}

    public record Receipt(
            long id,
            String kind,
            Long sourceId,
            Long destinationId,
            BigDecimal amount,
            String status,
            LocalDateTime createdAt) {}

    public record BeneficiaryView(long id, long accountId, String nickname) {}

    public record AuditView(
            long id, long actorId, String action, long targetId, LocalDateTime createdAt) {}

    public record Problem(int status, String code, String message) {}

    public record Listing<T>(List<T> items, long total, int page, int size) {
        public static <T> Listing<T> of(Page<T> results) {
            return new Listing<>(
                    results.getContent(),
                    results.getTotalElements(),
                    results.getNumber(),
                    results.getSize());
        }
    }
}
