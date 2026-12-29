package in.bankqa.qa;

import java.math.BigDecimal;
import java.util.UUID;

public final class TestDataFactory {
    public record Registration(String email, String password, String fullName) {}

    public record Login(String email, String password) {}

    public record Cash(long accountId, BigDecimal amount) {}

    public record Transfer(long sourceId, long destinationId, BigDecimal amount) {}

    public record Person(long userId, long customerId, String email, String token) {}

    public record Wallet(Person owner, long id) {
        public String token() {
            return owner.token();
        }
    }

    public record Profile(long id, long userId, String fullName) {}

    public static String key() {
        return UUID.randomUUID().toString();
    }

    public static Registration fresh() {
        return new Registration(
                "qa-" + TestCleanup.run + "-" + key().substring(0, 12) + "@bankqa.test",
                "Qa9" + key(),
                "Riya Test");
    }

    private TestDataFactory() {}
}
