package in.bankqa.qa;

import io.restassured.response.Response;

public class AccountClient extends BaseClient {
    public Response open(String t, Object body) {
        return send("POST", "/accounts", t, body, null);
    }

    public Response list(String t, String query) {
        return send("GET", "/accounts" + query, t, null, null);
    }

    public Response get(String t, Object id) {
        return send("GET", "/accounts/" + id, t, null, null);
    }

    public Response balance(String t, long id) {
        return send("GET", "/accounts/" + id + "/balance", t, null, null);
    }

    public Response history(String t, long id, String query) {
        return send("GET", "/accounts/" + id + "/transactions" + query, t, null, null);
    }
}
