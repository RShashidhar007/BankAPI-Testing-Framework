package in.bankqa.qa;

import io.restassured.response.Response;

public final class JsonSchemaValidator {
    public static void verify(Response response, String schema) {
        response.then()
                .body(
                        io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath(
                                "schema/" + schema + ".json"));
    }

    private JsonSchemaValidator() {}
}
