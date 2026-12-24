package qa.toolshop.api.tests;

import io.qameta.allure.Description;
import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;
import qa.toolshop.api.UserApi;
import qa.toolshop.data.UserTestData;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class UserApiTest extends BaseApiTest {

    private final UserApi userApi = new UserApi(this::api);

    @Test
    @TmsLink("API-AUTH-001")
    @Description("smoke: registration --> login --> get user`s profile info")
    public void userRegisterSuccessfullyAndGetUserProfile() {
        // Act 1: registration
        Map<String, Object> user = UserTestData.newUser();
        Response registration = userApi.registerUser(user);

        assertThat(registration.statusCode())
                .as("Register response is: %s", registration.asString())
                .isEqualTo(201);
        assertThat(registration.jsonPath().getString("id")).isNotBlank();

        String email = registration.jsonPath().getString("email");
        assertThat(email).isNotBlank();

        // Act 2: login
        Response login = userApi.loginUser(email, UserTestData.PASSWORD);

        assertThat(login.statusCode())
                .as("Login response: %s", login.asString())
                .isEqualTo(200);
        String token = login.jsonPath().getString("access_token");
        assertThat(token).isNotBlank();

        // Act 3: get user profile info
        Response me = userApi.getUserProfileInfo(token);

        // Assert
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
    @TmsLink("API-AUTH-003")
    public void loginWithWrongPasswordReturns401() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();
        Response registration = userApi.registerUser(user);

        assertThat(registration.statusCode())
                .as("Registration response: %s", registration.asString())
                .isEqualTo(201);

        // Act
        Response login = userApi.loginUser(registration.jsonPath().getString("email"), "wrongPassword");

        // Assert
        assertThat(login.statusCode()).isEqualTo(401);
        assertThat(login.jsonPath().getString("error")).isEqualTo("Unauthorized");

    }

    @Test
    @TmsLink("API-AUTH-004")
    public void loginWithUppercaseEmailReturns200() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();
        Response registration = userApi.registerUser(user);
        assertThat(registration.statusCode()).isEqualTo(201);

        String email = registration.jsonPath().getString("email");
        assertThat(email).isNotBlank();

        String wrongEmail = email.toUpperCase(Locale.ROOT);

        // Act
        Response login = userApi.loginUser(wrongEmail, UserTestData.PASSWORD);

        // Assert
        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(login.jsonPath().getString("access_token")).isNotBlank();
    }

    @Test
    @TmsLink("API-AUTH-005")
    public void registrationWithForbiddenAgeYounger18Returns422() {
        // Arrange
        Map<String, Object> user = UserTestData.newUser();
        user.put("dob", LocalDate.now().minusYears(17).toString());

        // Act
        Response response = userApi.registerUser(user);

        // Assert
        assertThat(response.statusCode())
                .as("Registration response: %s", response.asString())
                .isEqualTo(422);
        assertThat(response.jsonPath().getList("dob")).isNotEmpty();
        assertThat(response.jsonPath().getString("dob[0]")).contains("18");
    }

    @Test
    @TmsLink("API-AUTH-006")
    public void loginWithUnknownEmailReturns401() {
        // Arrange
        String unknownEmail = UserTestData.newUser().get("email").toString();

        // Act
        Response response = userApi.loginUser(unknownEmail, "somePassword");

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
                .post("/users/register");

        // Assert
        assertThat(response.statusCode()).isEqualTo(422);
    }

    @Test
    @TmsLink("API-AUTH-008")
    public void loginWithEmptyBodyReturn401() {
        // Act
        Response response = api()
                .post("/users/login");

        // Assert
        assertThat(response.statusCode())
                .as("Login response: %s", response.asString())
                .isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("Invalid login request");
    }
}
