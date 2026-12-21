package qa.toolshop.backend;

import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import qa.toolshop.backend.db.DbClient;
import qa.toolshop.data.UserTestData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class UserDbTestBase extends LocalApiTestBase {
    protected String userEmail;
    protected String userId;
    protected String userToken;

    @BeforeMethod
    public void registerNewUserAndLogin() {

        Map<String, Object> user = UserTestData.newUser();
        userEmail = user.get("email").toString();

        // Register user
        Response registerResponse = api()
                .body(user)
                .post("/users/register");

        assertThat(registerResponse.statusCode())
                .as("Registration response is %s", registerResponse.asString())
                .isEqualTo(201);

        userId = registerResponse.jsonPath().getString("id");

        // Login user
        Response loginResponse = api()
                .body(Map.of(
                        "email", userEmail,
                        "password", UserTestData.PASSWORD
                ))
                .post("/users/login");

        assertThat(loginResponse.statusCode())
                .as("Login response is %s", loginResponse.asString())
                .isEqualTo(200);

        userToken = loginResponse.jsonPath().getString("access_token");
        assertThat(userToken).isNotBlank();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteTestUserDataFromDbAndResetVariables() throws Exception {
        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM users WHERE email = ?")) {
            statement.setString(1, userEmail);
            statement.executeUpdate();
        }
        userEmail = null;
        userId = null;
        userToken = null;
    }
}
