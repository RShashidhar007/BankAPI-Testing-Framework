package in.bankqa.bank.validation;

import static in.bankqa.bank.exception.BankError.*;

import org.springframework.data.domain.*;

import java.math.BigDecimal;

public final class Rules {
    private Rules() {}

    public static String name(String raw) {
        if (raw.strip().length() < 2 || raw.chars().anyMatch(Character::isISOControl))
            throw invalid("Provide a name with at least two visible characters");
        return raw.strip();
    }

    public static void amount(BigDecimal n) {
        if (n == null || n.signum() <= 0 || n.scale() > 2 || n.precision() - n.scale() > 17)
            throw invalid("Enter a positive INR amount with at most two decimal places");
    }

    public static Pageable page(int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100 || !sort.matches("(id|createdAt),(asc|desc)"))
            throw invalid("Use page >= 0, size 1 to 100 and id or createdAt with asc or desc");
        var parts = sort.split(",");
        var direction = Sort.Direction.fromString(parts[1]);
        return PageRequest.of(
                page,
                size,
                Sort.by(
                        direction,
                        parts[0].equals("id")
                                ? new String[] {"id"}
                                : new String[] {"createdAt", "id"}));
    }
}
