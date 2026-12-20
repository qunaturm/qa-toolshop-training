package qa.toolshop.api.tests;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import qa.toolshop.api.BaseApiTest;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductsApiTest extends BaseApiTest {

    //region Positive tests

    @Test
    public void productsShouldReturnNotEmptyList() {
        // Act
        Response response = api()
                .when()
                .get("/products");

        // Assert
        assertThat(response.statusCode())
                .as("Search response: %s", response.asString())
                .isEqualTo(200);
        assertThat(response.contentType()).contains("application/json");

        List<Map<String, Object>> products = response.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        Map<String, Object> product = products.getFirst();

        assertThat(response.jsonPath().getInt("total")).isPositive();
        assertThat(product.get("id").toString()).isNotBlank();
        assertThat(product.get("name").toString()).isNotBlank();
    }

    @Test
    public void getProductByIdReturns200() {
        // Arrange
        Response response = api()
                .when()
                .get("/products");

        assertThat(response.statusCode()).isEqualTo(200);

        List<Map<String, Object>> listOfProducts = response.jsonPath().getList("data");
        assertThat(listOfProducts).isNotEmpty();
        String productId = listOfProducts.getFirst().get("id").toString();
        assertThat(productId).isNotBlank();

        // Act
        Response prodByIdResp = api()
                .pathParam("id", productId)
                .get("/products/{id}");

        // Assert
        assertThat(prodByIdResp.statusCode())
                .as("Get product by id response: %s", prodByIdResp.asString())
                .isEqualTo(200);

        assertThat(prodByIdResp.jsonPath().getString("id")).isEqualTo(productId);
        assertThat(prodByIdResp.jsonPath().getString("name")).isNotBlank();
        assertThat(prodByIdResp.jsonPath().getMap("category").get("id").toString()).isNotBlank();
    }

    @Test
    public void searchProductsByBrand() {
        // Arrange
        Response brandsResponse = api()
                .get("/brands");

        assertThat(brandsResponse.statusCode())
                .as("Search by brand response: %s", brandsResponse.asString())
                .isEqualTo(200);
        assertThat(brandsResponse.jsonPath().getList("id")).isNotEmpty();

        String brandId = brandsResponse.jsonPath().getList("id").getFirst().toString();
        assertThat(brandId).isNotBlank();

        // Act
        Response searchResponse = api()
                .param("by_brand", brandId)
                .get("/products");

        // Assert
        assertThat(searchResponse.statusCode())
                .as("Search response: %s", searchResponse.asString())
                .isEqualTo(200);

        List<Map<String, Object>> products = searchResponse.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        Map<String, Object> product = products.getFirst();

        assertThat(product.get("id").toString()).isNotBlank();
        assertThat(product.get("name").toString()).isNotBlank();

        for (Map<String, Object> p : products) {
            if (p.get("brand") instanceof Map<?,?> brand) {
                System.out.println("p id: " + p.get("id") + ", p brand: " + p.get("brand"));
                assertThat(brand.get("id").toString()).isEqualTo(brandId);
            } else {
                throw new AssertionError("brand is not an object: " + p.get("brand"));
            }
        }
    }

    @Test
    public void getProductByCategory() {
        // Arrange
        Response categories = api()
                .get("/categories/tree");

        assertThat(categories.statusCode())
                .as("Get categories response: %s", categories.asString())
                .isEqualTo(200);

        List<String> subcategoryIdList = categories.jsonPath().getList("[0].sub_categories.id");
        assertThat(subcategoryIdList).isNotEmpty();
        String subcategoryId = subcategoryIdList.getFirst();
        assertThat(subcategoryId).isNotBlank();

        // Act
        Response searchResponse = api()
                .param("by_category", subcategoryId)
                .get("/products");

        // Assert
        assertThat(searchResponse.statusCode())
                .as("Search response: %s", searchResponse.asString())
                .isEqualTo(200);

        List<Map<String, Object>> products = searchResponse.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        assertThat(products.getFirst().get("id").toString()).isNotBlank();
        assertThat(products.getFirst().get("name").toString()).isNotBlank();

        for (Map<String, Object> p : products) {
            if (p.get("category") instanceof Map<?,?> category) {
                System.out.println("p id: " + p.get("id") + ", p name: " + p.get("name") + ", p category: " + p.get("category"));
                assertThat(category.get("id").toString()).isEqualTo(subcategoryId);
            } else {
                throw new AssertionError("category is not an object: " + p.get("category"));
            }
        }
    }

    @Test
    public void sortProductsByPriceAsc() {
        // Act
        Response sortResponse = api()
                .param("sort", "price,asc")
                .get("/products");

        // Assert
        assertThat(sortResponse.statusCode())
                .as("Products response: %s", sortResponse.asString())
                .isEqualTo(200);

        List<Map<String, Object>> products = sortResponse.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        List<Number> priceList = sortResponse.jsonPath().getList("data.price");

        if (priceList.size() >= 2)
        {
            for (int i = 1; i < priceList.size(); i++) {
                var current = priceList.get(i).doubleValue();
                var previous = priceList.get(i-1).doubleValue();
                assertThat(current)
                        .as("Price at index %d should be >= price at index %d", i, i - 1)
                        .isGreaterThanOrEqualTo(previous);
            }
        }
    }

    @Test
    public void sortProductsByPriceDesc() {
        // Act
        Response sortResponse = api()
                .param("sort", "price,desc")
                .get("/products");

        // Assert
        assertThat(sortResponse.statusCode())
                .as("Products response: %s", sortResponse.asString())
                .isEqualTo(200);

        List<Map<String, Object>> products = sortResponse.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        List<Number> priceList = sortResponse.jsonPath().getList("data.price");

        if (priceList.size() >= 2)
        {
            for (int i = 1; i < priceList.size(); i++) {
                var current = priceList.get(i).doubleValue();
                var previous = priceList.get(i-1).doubleValue();
                assertThat(current)
                        .as("Price at index %d should be <= price at index %d", i, i - 1)
                        .isLessThanOrEqualTo(previous);
            }
        }
    }

    @Test
    public void sortProductsByNameAsc() {
        // Act
        Response sortResponse = api()
                .param("sort", "name,asc")
                .get("/products");

        // Assert
        assertThat(sortResponse.statusCode())
                .as("Products response: %s", sortResponse.asString())
                .isEqualTo(200);

        List<Map<String, Object>> products = sortResponse.jsonPath().getList("data");
        assertThat(products).isNotEmpty();

        List<String> namesList = sortResponse.jsonPath().getList("data.name");
        List<String> controlList = new ArrayList<>(namesList);
        controlList.sort(Comparator.naturalOrder());

        assertThat(namesList).containsExactlyElementsOf(controlList);
    }

    @Test
    public void sortProductsByNameDesc() {
        // Act
        Response sortResponse = api()
                .param("sort", "name,desc")
                .get("/products");

        // Assert
        assertThat(sortResponse.statusCode())
                .as("Products response: %s", sortResponse.asString())
                .isEqualTo(200);

        List<String> namesList = sortResponse.jsonPath().getList("data.name");
        assertThat(namesList).isNotEmpty();

        List<String> controlList = new ArrayList<>(namesList);
        controlList.sort(Comparator.reverseOrder());

        assertThat(namesList).containsExactlyElementsOf(controlList);
    }

    @Test
    public void getProductsWithPriceInRange() {
        // Arrange
        double minPrice = 10;
        double maxPrice = 30;
        String betweenStr = String.format(
                Locale.ROOT,
                "price,%.2f,%.2f",
                minPrice,
                maxPrice
        );

        // Act
        Response filterResponse = api()
                .param("between", betweenStr)
                .get("/products");

        // Assert
        assertThat(filterResponse.statusCode())
                .as("Products response: %s", filterResponse.asString())
                .isEqualTo(200);

        List<Number> priceList = filterResponse.jsonPath().getList("data.price");
        assertThat(priceList).isNotEmpty();

        for (Number p : priceList) {
            assertThat(p.doubleValue()).isBetween(minPrice, maxPrice);
        }
    }

    @Test
    public void sortProductsByRent() {
        // Arrange
        boolean isRental = true;

        // Act
        Response filterResponse = api()
                .param("is_rental", isRental)
                .get("/products");

        // Assert
        assertThat(filterResponse.statusCode())
                .as("Products response: %s", filterResponse.asString())
                .isEqualTo(200);

        List<Boolean> rentalProducts = filterResponse.jsonPath().getList("data.is_rental");
        assertThat(rentalProducts).isNotEmpty();

        for (Boolean p : rentalProducts) {
            assertThat(p).isEqualTo(isRental);
        }
    }

    //endregion

    //region Negative tests
    @Test
    public void getProductByUnknownReturns404() {
        // Arrange
        String productId = "wrongId999";

        // Act
        Response prodByIdResp = api()
                .pathParam("id", productId)
                .get("/products/{id}");

        // Assert
        assertThat(prodByIdResp.statusCode())
                .as("Get product by id response: %s", prodByIdResp.asString())
                .isEqualTo(404);
        assertThat(prodByIdResp.jsonPath().getString("message")).isEqualTo("Requested item not found");
    }

    //endregion
}