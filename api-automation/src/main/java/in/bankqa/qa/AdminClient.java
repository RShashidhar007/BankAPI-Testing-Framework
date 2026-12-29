package in.bankqa.qa;

import io.restassured.response.Response;

import java.util.Map;

public class AdminClient extends BaseClient {
    public Response customers(String t, String query) {
        return send("GET", "/admin/customers" + query, t, null, null);
    }

    public Response customer(String t, long id) {
        return send("GET", "/admin/customers/" + id, t, null, null);
    }

    public Response status(String t, long id, String status) {
        return send(
                "PATCH", "/admin/accounts/" + id + "/status", t, Map.of("status", status), null);
    }

    public Response ledger(String t) {
        return send("GET", "/admin/transactions", t, null, null);
    }

    public Response audit(String t) {
        return send("GET", "/admin/audit-logs", t, null, null);
    }
}
