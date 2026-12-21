package qa.toolshop.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import qa.toolshop.config.TestConfig;

public abstract class BaseApiTest {
    @BeforeClass (alwaysRun = true)
    public void setUpApi() {
        RestAssured.baseURI = apiBaseUrl();
    }

    protected String apiBaseUrl() {
        return TestConfig.apiBaseUrl();
    }

    protected RequestSpecification api() {
        return RestAssured.given()
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON);
    }
}
