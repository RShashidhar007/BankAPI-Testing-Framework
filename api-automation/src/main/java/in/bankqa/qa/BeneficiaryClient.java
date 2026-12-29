package in.bankqa.qa;

import io.restassured.response.Response;

public class BeneficiaryClient extends BaseClient {
    public Response add(String t, Object data) {
        return send("POST", "/beneficiaries", t, data, null);
    }

    public Response list(String t) {
        return send("GET", "/beneficiaries", t, null, null);
    }

    public Response remove(String t, long id) {
        return send("DELETE", "/beneficiaries/" + id, t, null, null);
    }
}
