package in.bankqa.qa;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.*;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecificationFactory {
    public static RequestSpecification make(String token) {
        var config =
                RestAssuredConfig.config()
                        .redirect(RedirectConfig.redirectConfig().followRedirects(false))
                        .jsonConfig(
                                JsonConfig.jsonConfig()
                                        .numberReturnType(NumberReturnType.BIG_DECIMAL))
                        .httpClient(
                                HttpClientConfig.httpClientConfig()
                                        .setParam("http.connection.timeout", 5000)
                                        .setParam("http.socket.timeout", 20000));
        var spec =
                new RequestSpecBuilder()
                        .setBaseUri(ConfigurationManager.url())
                        .setConfig(config)
                        .setContentType(ContentType.JSON)
                        .setAccept(ContentType.JSON);
        if (token != null) spec.addHeader("Authorization", "Bearer " + token);
        return spec.build();
    }

    private RequestSpecificationFactory() {}
}
