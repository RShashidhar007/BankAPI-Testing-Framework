package in.bankqa.qa;

import io.restassured.response.Response;

public class CustomerClient extends BaseClient {
    public Response profile(String t) {
        return send("GET", "/customers/me", t, null, null);
    }

    public Response update(String t, Object data) {
        return send("PUT", "/customers/me", t, data, null);
    }
}
