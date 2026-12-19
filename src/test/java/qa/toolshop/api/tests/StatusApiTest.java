package qa.toolshop.api.tests;

import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;


public class StatusApiTest extends BaseApiTest {

    @Test
    public void statusShouldReturn200() {
        Response response = api()
                .when()
                .get("/status");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.contentType()).contains("application/json");
        assertThat(response.jsonPath().getString("app_name")).isNotBlank();
        assertThat(response.jsonPath().getString("version")).isNotBlank();
    }
}
