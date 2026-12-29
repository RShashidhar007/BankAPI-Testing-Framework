package in.bankqa.qa;

import io.restassured.response.Response;

public class TransactionClient extends BaseClient {
    public Response deposit(String t, Object cash) {
        return send("POST", "/transactions/deposit", t, cash, null);
    }

    public Response withdraw(String t, Object cash) {
        return send("POST", "/transactions/withdraw", t, cash, null);
    }

    public Response transfer(String t, Object data, String key) {
        return send("POST", "/transactions/transfer", t, data, key);
    }

    public Response detail(String t, long id) {
        return send("GET", "/transactions/" + id, t, null, null);
    }
}
