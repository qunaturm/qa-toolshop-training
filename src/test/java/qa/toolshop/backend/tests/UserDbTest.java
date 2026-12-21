package qa.toolshop.backend.tests;

import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;
import qa.toolshop.backend.db.DbClient;
import qa.toolshop.config.TestConfig;
import qa.toolshop.data.UserTestData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import static org.assertj.core.api.Assertions.assertThat;

public class UserDbTest extends BaseApiTest {

    private static String createdEmail;

    @BeforeMethod
    public void resetEmailValue() {
        createdEmail = null;
    }

    @AfterMethod
    public void deleteCreatedUser() throws Exception {
        if (createdEmail == null || createdEmail.isBlank()) {
            return;
        }

        try (Connection connection = DbClient.getConnection();
        PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM users WHERE email = ?")) {
            statement.setString(1, createdEmail);
            statement.executeQuery();
        }
    }

    private static final String SELECT_USER_BY_EMAIL = """
            SELECT email, first_name, last_name, role, password, failed_login_attempts
            FROM users
            WHERE email = ?
            """;

    @Test
    @Description("User was registered by API and record stores in local DB")
    public void registeredUserShouldBeExistInDb() throws Exception {

        // Arrange
        assertThat(TestConfig.apiBaseUrl())
                .as("DB tests use local API")
                .isEqualTo("http://localhost:8091");

        Map<String, Object> user = UserTestData.newUser();
        String email = user.get("email").toString();
        createdEmail = email;

        // Act API
        Response registrationResponse = api()
                .body(user)
                .post("/users/register");

        // Assert API
        assertThat(registrationResponse.statusCode())
                .as("Registration response is: %s", registrationResponse.asString())
                .isEqualTo(201);

        // Assert DB
        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_EMAIL)) {
                 statement.setString(1, email);
                 try (ResultSet resultSet = statement.executeQuery()) {
                     assertThat(resultSet.next())
                             .as("User with email %s should exist in database", email)
                             .isTrue();

                     assertThat(resultSet.getString("email")).isEqualTo(email);
                     assertThat(resultSet.getString("first_name")).isEqualTo(user.get("first_name"));
                     assertThat(resultSet.getString("last_name")).isEqualTo(user.get("last_name"));
                     assertThat(resultSet.getString("role")).isEqualTo("user");

                     assertThat(resultSet.getString("password"))
                             .isNotBlank()
                             .isNotEqualTo(user.get("password"));
                     assertThat(resultSet.getInt("failed_login_attempts")).isZero();
                 }
            }
    }

    @Test
    @Description("User was registered by API and record stores in local DB. 2 failed login attempts")
    public void failedLoginAttemptsResetsAfterLogin() throws Exception {
        // Arrange
        assertThat(TestConfig.apiBaseUrl())
                .as("DB tests use local API")
                .isEqualTo("http://localhost:8091");

        Map<String, Object> user = UserTestData.newUser();
        String email = user.get("email").toString();
        createdEmail = email;

        Response registrationResponse = api()
                .body(user)
                .post("/users/register");

        assertThat(registrationResponse.statusCode())
                .as("Registration response is: %s", registrationResponse.asString())
                .isEqualTo(201);

        // Act:
        int failedAttemptCounter = 2;
        for (int i = 0; i < failedAttemptCounter; ++i) {
            Response responseLoginFailed = api()
                    .body(Map.of(
                            "email", email,
                            "password", "wrongPassword"))
                    .post("/users/login");

            assertThat(responseLoginFailed.statusCode())
                    .as("Failed login, attempt number is %d, response is: %s", i, responseLoginFailed.asString())
                    .isEqualTo(401);
        }

        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_EMAIL)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                assertThat(resultSet.next())
                        .as("User with %s email exists in DB", email)
                        .isTrue();
                assertThat(resultSet.getInt("failed_login_attempts")).isEqualTo(failedAttemptCounter);
            }
        }

        // Assert
        Response successfulLoginResponse = api()
                .body(Map.of(
                        "email", email,
                        "password", UserTestData.PASSWORD
                ))
                .post("/users/login");

        assertThat(successfulLoginResponse.statusCode())
                .as("Successfully login response is: %s", successfulLoginResponse.asString())
                .isEqualTo(200);

        try (Connection connection = DbClient.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_EMAIL)) {
                 statement.setString(1, email);
                 try (ResultSet resultSet = statement.executeQuery()) {
                     assertThat(resultSet.next())
                             .isTrue();
                     assertThat(resultSet.getInt("failed_login_attempts"))
                             .as("Expected 0, result is: %s", resultSet.getString("failed_login_attempts"))
                             .isZero();
                 }
        }

    }
}
