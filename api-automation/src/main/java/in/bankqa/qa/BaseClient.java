package in.bankqa.qa;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;

public class BaseClient {
    protected Response send(String method, String path, String token, Object body, String key) {
        var request = given().spec(RequestSpecificationFactory.make(token));
        if (body != null) request.body(body);
        if (key != null) request.header("Idempotency-Key", key);
        Response response =
                request.request(method, path.startsWith("/actuator") ? path : "/api/v1" + path);
        Evidence.http(method, path, body, response);
        return response;
    }

    public Response health() {
        return send("GET", "/actuator/health", null, null, null);
    }
}
