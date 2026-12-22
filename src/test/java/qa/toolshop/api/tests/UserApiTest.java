package qa.toolshop.api.tests;

import io.qameta.allure.Description;
import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;
import qa.toolshop.data.UserTestData;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class UserApiTest extends BaseApiTest {

    @Test
    @TmsLink("API-AUTH-001")
    @Description("smoke: registration --> login --> get user`s profile info")
    public void userRegisterSuccessfullyAndGetUserProfile() {
        // Arrange 1: create unic user
        Map<String, Object> user = UserTestData.newUser();
        String email = (String) user.get("email");

        // Act 1: registration
        Response registration = api()
                .body(user)
                .post("/users/register");

        // Assert 1: user exists
        assertThat(registration.statusCode())
                .as("Registration response: %s", registration.asString())
                .isEqualTo(201);
        assertThat(registration.jsonPath().getString("id")).isNotBlank();
        assertThat(registration.jsonPath().getString("email")).isEqualTo(email);

        // Act 2: login
        Response login = api()
                .body(Map.of(
                        "email", email,
                        "password", UserTestData.PASSWORD
                ))
                .post("/users/login");

        // Assert 2: user is logged in
        assertThat(login.statusCode())
                .as("Login response: %s", login.asString())
                .isEqualTo(200);
        String token = login.jsonPath().getString("access_token");
        assertThat(token).isNotBlank();

        // Act 3: get user profile info
        Response me = api()
                .auth().oauth2(token)
                .get("/users/me");

        // Assert 3: информация о юзере получена, валидна
        assertThat(me.statusCode())
                .as("Get user profile response: %s", me.asString())
                .isEqualTo(200);
        assertThat(me.jsonPath().getString("email")).isEqualTo(email);
        assertThat(me.jsonPath().getString("first_name")).isEqualTo(user.get("first_name"));
    }

    @Test
    @TmsLink("API-AUTH-002")
    public void getUserInfoWithoutTokenReturns401() {
        // Act
        Response response = api()
                .get("/users/me");

        // Assert
        assertThat(response.statusCode())
                .as("Get user profile response: %s", response.asString())
                .isEqualTo(401);
        assertThat(response.jsonPath().getString("message")).isEqualTo("Unauthorized");
    }

    @Test
    @TmsLink("API-AUTH-005")
    public void registrationWithForbiddenAgeYounger18Returns422() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();
        user.put("dob", LocalDate.now().minusYears(17).toString());

        // Act
        Response response = api()
                .body(user)
                .post("/users/register");

        // Assert
        assertThat(response.statusCode())
                .as("Registration response: %s", response.asString())
                .isEqualTo(422);
        assertThat(response.jsonPath().getList("dob")).isNotEmpty();
        assertThat(response.jsonPath().getString("dob[0]")).contains("18");
    }

    @Test
    @TmsLink("API-AUTH-003")
    public void loginWithWrongPasswordReturns401() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();

        Response registration = api()
                .body(user)
                .post("/users/register");

        assertThat(registration.statusCode())
                .as("Registration response: %s", registration.asString())
                .isEqualTo(201);
        // Act
        Response login = api()
                .body(Map.of(
                        "email", user.get("email"),
                        "password", "wrongPass"
                ))
                .post("/users/login");

        // Assert
        assertThat(login.statusCode()).isEqualTo(401);
        assertThat(login.jsonPath().getString("error")).isEqualTo("Unauthorized");

    }

    @Test
    @TmsLink("API-AUTH-004")
    public void loginWithUppercaseEmailReturns200() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();

        Response registration = api()
                .body(user)
                .post("/users/register");
        assertThat(registration.statusCode()).isEqualTo(201);

        String wrongEmail = user.get("email").toString().toUpperCase(Locale.ROOT);

        // Act
        Response login = api()
                .body(Map.of(
                        "email", wrongEmail,
                        "password", UserTestData.PASSWORD
                ))
                .post("/users/login");

        // Assert
        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(login.jsonPath().getString("access_token")).isNotBlank();
    }

    @Test
    @TmsLink("API-AUTH-006")
    public void loginWithUnknownEmailReturns401() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();

        // Act
        Response response = api()
                .body(Map.of(
                        "email", user.get("email"),
                        "password", "somePassword"
                ))
                .post("/users/login");

        // Assert
        assertThat(response.statusCode())
                .as("Login response: %s", response.asString())
                .isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("Unauthorized");
    }

    @Test
    @TmsLink("API-AUTH-007")
    public void registrationWithEmptyBodyReturn422() {
        // Act
        Response response = api()
                .body("")
                .post("/users/register");

        // Assert
        assertThat(response.statusCode()).isEqualTo(422);
    }

    @Test
    @TmsLink("API-AUTH-008")
    public void loginWithEmptyBodyReturn401() {
        // Act
        Response response = api()
                .body("")
                .post("/users/login");

        // Assert
        assertThat(response.statusCode())
                .as("Login response: %s", response.asString())
                .isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("Invalid login request");
    }
}
