package in.bankqa.bank.exception;

public class BankError extends RuntimeException {
    public final int status;
    public final String code;

    public BankError(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static BankError missing() {
        return new BankError(404, "NOT_FOUND", "Resource not found");
    }

    public static BankError forbidden() {
        return new BankError(403, "FORBIDDEN", "Access denied");
    }

    public static BankError invalid(String detail) {
        return new BankError(400, "INVALID", detail);
    }

    public static BankError conflict(String detail) {
        return new BankError(409, "CONFLICT", detail);
    }
}
