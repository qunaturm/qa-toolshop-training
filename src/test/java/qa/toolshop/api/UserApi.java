package qa.toolshop.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;
import java.util.function.Supplier;

public final class UserApi {
    private final Supplier<RequestSpecification> requestSpecificationSupplier;

    public UserApi(Supplier<RequestSpecification> requestSpecificationSupplier) {
        this.requestSpecificationSupplier = requestSpecificationSupplier;
    }

    public Response registerUser(Map<String, Object> user) {
        return requestSpecificationSupplier.get()
                .body(user)
                .post("/users/register");
    }

    public Response loginUser(String email, String password) {
        return requestSpecificationSupplier.get()
                .body(Map.of(
                        "email", email,
                        "password", password
                ))
                .post("/users/login");
    }

    public Response getUserProfileInfo(String access_token) {
        return requestSpecificationSupplier.get()
                .auth().oauth2(access_token)
                .get("/users/me");
    }
}
