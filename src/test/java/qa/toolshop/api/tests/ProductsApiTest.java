package qa.toolshop.api.tests;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductsApiTest extends BaseApiTest {

    @Test
    public void productsShouldReturnNotEmptyList() {
        Response response = api()
                .when()
                .get("/products");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.contentType()).contains("application/json");

        List<Map<String, Object>> products = response.jsonPath().getList("data");
        assertThat(products).isNotEmpty();
        assertThat(response.jsonPath().getInt("total")).isPositive();
        Map<String, Object> product = products.getFirst();
        assertThat(product.get("id").toString()).isNotBlank();
        assertThat(product.get("name").toString()).isNotBlank();
        }
    }