package in.bankqa.qa;

import io.restassured.response.Response;

public class AuthenticationClient extends BaseClient {
    public Response register(Object data) {
        return send("POST", "/auth/register", null, data, null);
    }

    public Response login(Object data) {
        return send("POST", "/auth/login", null, data, null);
    }

    public Response me(String token) {
        return send("GET", "/auth/me", token, null, null);
    }
}
