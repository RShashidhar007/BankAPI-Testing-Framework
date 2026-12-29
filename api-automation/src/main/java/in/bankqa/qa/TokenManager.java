package in.bankqa.qa;

import static in.bankqa.qa.TestDataFactory.*;

public class TokenManager {
    private final AuthenticationClient client = new AuthenticationClient();

    public String login(String email, String password) {
        var response = client.login(new Login(email, password));
        response.then().spec(ResponseSpecificationFactory.json(200));
        return response.path("token");
    }

    public String admin() {
        return login("admin@bankqa.test", ConfigurationManager.get("ADMIN_PASSWORD"));
    }
}
